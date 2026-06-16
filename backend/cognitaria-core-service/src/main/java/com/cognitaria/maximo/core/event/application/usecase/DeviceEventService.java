package com.cognitaria.maximo.core.event.application.usecase;

import com.cognitaria.maximo.core.event.domain.model.DeviceEvent;
import com.cognitaria.maximo.core.event.infrastructure.persistence.jpa.repository.DeviceEventRepository;
import com.cognitaria.maximo.core.learning.application.usecase.EventLearningRecorder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeviceEventService {
    private static final Logger log = LoggerFactory.getLogger(DeviceEventService.class);

    private final DeviceEventRepository events;
    private final ObjectMapper objectMapper;
    private final EventLearningRecorder learningRecorder;

    public DeviceEventService(
            DeviceEventRepository events,
            ObjectMapper objectMapper,
            EventLearningRecorder learningRecorder) {
        this.events = events;
        this.objectMapper = objectMapper;
        this.learningRecorder = learningRecorder;
    }

    public DeviceEvent receiveEvent(ReceiveDeviceEvent command) {
        Map<String, Object> payloadMap = new LinkedHashMap<>();
        payloadMap.put("value", command.value());
        payloadMap.put("raw", command.payload() == null ? Map.of() : command.payload());
        String payload = writeJson(payloadMap);
        String metadata = writeJson(command.metadata() == null ? Map.of() : command.metadata());
        DeviceEvent saved = events.save(new DeviceEvent(
                command.deviceId(),
                command.eventType(),
                payload,
                command.value(),
                defaultValue(command.source(), "ESP32"),
                defaultValue(command.category(), "SENSOR"),
                metadata,
                command.occurredAt()));
        try {
            learningRecorder.recordEvent(saved.getDeviceId(), saved.getEventType());
        } catch (RuntimeException ex) {
            log.warn("Learning capture failed for device event type={} deviceId={}",
                    saved.getEventType(), saved.getDeviceId(), ex);
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public List<DeviceEvent> listEvents(String deviceId, String eventType) {
        if (deviceId != null && !deviceId.isBlank() && eventType != null && !eventType.isBlank()) {
            return events.findByDeviceIdAndEventTypeOrderByOccurredAtDesc(deviceId, eventType);
        }
        if (deviceId != null && !deviceId.isBlank()) {
            return events.findByDeviceIdOrderByOccurredAtDesc(deviceId);
        }
        if (eventType != null && !eventType.isBlank()) {
            return events.findByEventTypeOrderByOccurredAtDesc(eventType);
        }
        return events.findAllByOrderByOccurredAtDesc(PageRequest.of(0, 100));
    }

    @Transactional(readOnly = true)
    public List<DeviceEvent> latestEvents(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 200));
        return events.findAllByOrderByOccurredAtDesc(PageRequest.of(0, safeLimit));
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Invalid event JSON payload", ex);
        }
    }

    private String defaultValue(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    public record ReceiveDeviceEvent(
            String deviceId,
            String eventType,
            Double value,
            Instant occurredAt,
            Map<String, Object> payload,
            Map<String, Object> metadata,
            String source,
            String category) {
    }
}

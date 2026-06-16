package com.cognitaria.maximo.core.event.web.controller;

import com.cognitaria.maximo.core.event.application.usecase.DeviceEventService;
import com.cognitaria.maximo.core.event.domain.model.DeviceEvent;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/events")
public class DeviceEventController {

    private final DeviceEventService eventService;

    public DeviceEventController(DeviceEventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<DeviceEvent> receiveEvent(@Valid @RequestBody ReceiveDeviceEventRequest request) {
        DeviceEvent event = eventService.receiveEvent(new DeviceEventService.ReceiveDeviceEvent(
                request.deviceId(),
                request.eventType(),
                request.value(),
                request.occurredAt(),
                request.payload(),
                request.metadata(),
                request.source(),
                request.category()));
        return ResponseEntity.created(URI.create("/api/v1/events/" + event.getId())).body(event);
    }

    @GetMapping
    public List<DeviceEvent> listEvents(@RequestParam(required = false) String deviceId, @RequestParam(required = false) String eventType) {
        return eventService.listEvents(deviceId, eventType);
    }

    @GetMapping("/latest")
    public List<DeviceEvent> latestEvents(@RequestParam(defaultValue = "20") int limit) {
        return eventService.latestEvents(limit);
    }

    public record ReceiveDeviceEventRequest(
            @NotBlank String deviceId,
            @NotBlank String eventType,
            Double value,
            Long timestamp,
            Instant occurredAt,
            Map<String, Object> payload,
            Map<String, Object> metadata,
            String source,
            String category) {

        public Instant occurredAt() {
            if (occurredAt != null) {
                return occurredAt;
            }
            return timestamp == null ? Instant.now() : Instant.ofEpochSecond(timestamp);
        }
    }
}

package com.cognitaria.maximo.core.learning.infrastructure.adapter;

import com.cognitaria.maximo.core.event.infrastructure.persistence.jpa.repository.DeviceEventRepository;
import com.cognitaria.maximo.core.learning.application.usecase.EventEvidencePort;
import org.springframework.stereotype.Component;

@Component
public class DeviceEventEvidenceAdapter implements EventEvidencePort {
    private final DeviceEventRepository events;

    public DeviceEventEvidenceAdapter(DeviceEventRepository events) {
        this.events = events;
    }

    @Override
    public long count(String deviceId, String eventType) {
        return events.countByDeviceIdAndEventType(deviceId, eventType);
    }
}

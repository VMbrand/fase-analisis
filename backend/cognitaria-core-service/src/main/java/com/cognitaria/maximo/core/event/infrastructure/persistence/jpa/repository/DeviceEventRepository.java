package com.cognitaria.maximo.core.event.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.event.domain.model.DeviceEvent;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceEventRepository extends JpaRepository<DeviceEvent, Long> {
    long countByDeviceIdAndEventType(String deviceId, String eventType);
    List<DeviceEvent> findByDeviceIdOrderByOccurredAtDesc(String deviceId);
    List<DeviceEvent> findByEventTypeOrderByOccurredAtDesc(String eventType);
    List<DeviceEvent> findByDeviceIdAndEventTypeOrderByOccurredAtDesc(String deviceId, String eventType);
    List<DeviceEvent> findAllByOrderByOccurredAtDesc(Pageable pageable);
}

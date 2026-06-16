package com.cognitaria.maximo.core.device.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.device.domain.model.DeviceHealth;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceHealthRepository extends JpaRepository<DeviceHealth, Long> {
    Optional<DeviceHealth> findFirstByDeviceIdOrderByCheckedAtDesc(String deviceId);
}

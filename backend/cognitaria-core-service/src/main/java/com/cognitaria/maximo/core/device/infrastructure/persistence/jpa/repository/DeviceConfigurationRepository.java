package com.cognitaria.maximo.core.device.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.device.domain.model.DeviceConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceConfigurationRepository extends JpaRepository<DeviceConfiguration, Long> {
}

package com.cognitaria.maximo.core.device.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.device.domain.model.DeviceFirmware;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceFirmwareRepository extends JpaRepository<DeviceFirmware, Long> {
}

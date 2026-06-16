package com.cognitaria.maximo.core.device.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.device.domain.model.Device;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceRepository extends JpaRepository<Device, String> {
}

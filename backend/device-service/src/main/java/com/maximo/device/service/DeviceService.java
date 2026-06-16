package com.maximo.device.service;

import com.maximo.device.dto.DeviceDTO;
import com.maximo.device.entity.Device;
import com.maximo.device.repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Service: DeviceService
 * Gestión de dispositivos IoT
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DeviceService {

    private final DeviceRepository deviceRepository;

    /**
     * Registrar nuevo dispositivo
     */
    public Device registerDevice(DeviceDTO deviceDTO, Long userId) {
        log.info("Registering device: {} (type: {}) for user: {}", 
            deviceDTO.getDeviceId(), deviceDTO.getDeviceType(), userId);

        // Verificar que no exista ya
        if (deviceRepository.existsById(deviceDTO.getDeviceId())) {
            throw new DeviceAlreadyExistsException(deviceDTO.getDeviceId());
        }

        Device device = Device.builder()
            .deviceId(deviceDTO.getDeviceId())
            .userId(userId)
            .name(deviceDTO.getName())
            .deviceType(deviceDTO.getDeviceType())
            .location(deviceDTO.getLocation())
            .status(Device.DeviceStatus.INACTIVE)
            .firmwareVersion(deviceDTO.getFirmwareVersion())
            .metadata(deviceDTO.getMetadata())
            .build();

        Device savedDevice = deviceRepository.save(device);
        log.info("Device registered successfully: {}", savedDevice.getDeviceId());

        return savedDevice;
    }

    /**
     * Obtener dispositivo por ID (con seguridad de usuario)
     */
    @Transactional(readOnly = true)
    public Device getDevice(String deviceId, Long userId) {
        return deviceRepository.findByDeviceIdAndUserId(deviceId, userId)
            .orElseThrow(() -> new DeviceNotFoundException(deviceId));
    }

    /**
     * Obtener todos los dispositivos del usuario
     */
    @Transactional(readOnly = true)
    public List<Device> getUserDevices(Long userId) {
        log.debug("Fetching devices for user: {}", userId);
        return deviceRepository.findByUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(userId);
    }

    /**
     * Obtener dispositivos activos del usuario
     */
    @Transactional(readOnly = true)
    public List<Device> getActiveUserDevices(Long userId) {
        return deviceRepository.findActiveDevicesByUserId(userId);
    }

    /**
     * Actualizar dispositivo
     */
    public Device updateDevice(String deviceId, DeviceDTO deviceDTO, Long userId) {
        log.info("Updating device: {}", deviceId);

        Device device = getDevice(deviceId, userId);

        if (deviceDTO.getName() != null) device.setName(deviceDTO.getName());
        if (deviceDTO.getLocation() != null) device.setLocation(deviceDTO.getLocation());
        if (deviceDTO.getFirmwareVersion() != null) device.setFirmwareVersion(deviceDTO.getFirmwareVersion());
        if (deviceDTO.getMetadata() != null) device.setMetadata(deviceDTO.getMetadata());

        Device updatedDevice = deviceRepository.save(device);
        log.info("Device updated: {}", deviceId);

        return updatedDevice;
    }

    /**
     * Actualizar status del dispositivo
     */
    public Device updateDeviceStatus(String deviceId, String status, Long userId) {
        log.info("Updating device status: {} -> {}", deviceId, status);

        Device device = getDevice(deviceId, userId);

        try {
            device.setStatus(Device.DeviceStatus.valueOf(status.toUpperCase()));
            Device updatedDevice = deviceRepository.save(device);
            log.info("Device status updated: {}", deviceId);
            return updatedDevice;
        } catch (IllegalArgumentException ex) {
            throw new IllegalStatusException(status);
        }
    }

    /**
     * Registrar heartbeat del dispositivo
     */
    public void recordHeartbeat(String deviceId) {
        deviceRepository.findById(deviceId).ifPresent(device -> {
            device.setLastHeartbeat(Instant.now());
            device.setLastSeen(Instant.now());
            
            // Si estaba inactivo, cambiar a activo
            if (device.getStatus() == Device.DeviceStatus.INACTIVE) {
                device.setStatus(Device.DeviceStatus.ACTIVE);
            }
            
            deviceRepository.save(device);
        });
    }

    /**
     * Registrar última actividad (evento recibido)
     */
    public void recordActivity(String deviceId) {
        recordHeartbeat(deviceId);
    }

    /**
     * Eliminar (soft delete) dispositivo
     */
    public void deleteDevice(String deviceId, Long userId) {
        log.info("Deleting device: {}", deviceId);

        Device device = getDevice(deviceId, userId);
        device.setDeletedAt(Instant.now());
        deviceRepository.save(device);

        log.info("Device deleted: {}", deviceId);
    }

    /**
     * Obtener health status del dispositivo
     */
    @Transactional(readOnly = true)
    public HealthStatus getHealthStatus(String deviceId, Long userId) {
        Device device = getDevice(deviceId, userId);

        return HealthStatus.builder()
            .deviceId(device.getDeviceId())
            .status(device.isOnline() ? "online" : "offline")
            .lastSeen(device.getLastSeen())
            .lastHeartbeat(device.getLastHeartbeat())
            .isOnline(device.isOnline())
            .deviceStatus(device.getStatus().toString())
            .build();
    }

    /**
     * Excepciones custom
     */
    public static class DeviceNotFoundException extends RuntimeException {
        public DeviceNotFoundException(String deviceId) {
            super("Device not found: " + deviceId);
        }
    }

    public static class DeviceAlreadyExistsException extends RuntimeException {
        public DeviceAlreadyExistsException(String deviceId) {
            super("Device already exists: " + deviceId);
        }
    }

    public static class IllegalStatusException extends RuntimeException {
        public IllegalStatusException(String status) {
            super("Invalid status: " + status);
        }
    }

    /**
     * DTO para health status
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    @lombok.Builder
    public static class HealthStatus {
        private String deviceId;
        private String status;
        private Instant lastSeen;
        private Instant lastHeartbeat;
        private Boolean isOnline;
        private String deviceStatus;
    }
}

package com.cognitaria.maximo.core.device.application.usecase;

import com.cognitaria.maximo.core.device.domain.model.Device;
import com.cognitaria.maximo.core.device.domain.model.DeviceHealth;
import com.cognitaria.maximo.core.device.domain.model.DeviceStatus;
import com.cognitaria.maximo.core.device.infrastructure.persistence.jpa.repository.DeviceHealthRepository;
import com.cognitaria.maximo.core.device.infrastructure.persistence.jpa.repository.DeviceRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeviceService {

    private final DeviceRepository devices;
    private final DeviceHealthRepository health;

    public DeviceService(DeviceRepository devices, DeviceHealthRepository health) {
        this.devices = devices;
        this.health = health;
    }

    public Device registerDevice(RegisterDevice command) {
        return devices.save(new Device(command.deviceId(), command.name(), command.deviceType(), command.location(), command.firmwareVersion()));
    }

    @Transactional(readOnly = true)
    public List<Device> listDevices() {
        return devices.findAll();
    }

    public Device updateStatus(String deviceId, DeviceStatus status) {
        Device device = devices.findById(deviceId).orElseThrow(() -> new IllegalArgumentException("Device not found: " + deviceId));
        device.updateStatus(status);
        return devices.save(device);
    }

    public DeviceHealth registerHealthCheck(RegisterHealthCheck command) {
        String status = command.status() == null || command.status().isBlank() ? "OK" : command.status();
        return health.save(new DeviceHealth(command.deviceId(), command.batteryLevel(), command.wifiRssi(), command.freeHeap(), status, command.checkedAt()));
    }

    @Transactional(readOnly = true)
    public DeviceDetail getDeviceDetail(String deviceId) {
        Device device = devices.findById(deviceId).orElseThrow(() -> new IllegalArgumentException("Device not found: " + deviceId));
        return new DeviceDetail(device, health.findFirstByDeviceIdOrderByCheckedAtDesc(deviceId).orElse(null));
    }

    public record RegisterDevice(String deviceId, String name, String deviceType, String location, String firmwareVersion) {
    }

    public record RegisterHealthCheck(String deviceId, Integer batteryLevel, Integer wifiRssi, Long freeHeap, String status, Instant checkedAt) {
    }

    public record DeviceDetail(Device device, DeviceHealth latestHealth) {
    }
}

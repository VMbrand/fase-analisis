package com.cognitaria.maximo.core.device.web.controller;

import com.cognitaria.maximo.core.device.application.usecase.DeviceService;
import com.cognitaria.maximo.core.device.domain.model.Device;
import com.cognitaria.maximo.core.device.domain.model.DeviceHealth;
import com.cognitaria.maximo.core.device.domain.model.DeviceStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/devices")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @PostMapping
    public ResponseEntity<Device> registerDevice(@Valid @RequestBody RegisterDeviceRequest request) {
        Device device = deviceService.registerDevice(new DeviceService.RegisterDevice(
                request.deviceId(), request.name(), request.deviceType(), request.location(), request.firmwareVersion()));
        return ResponseEntity.created(URI.create("/api/v1/devices/" + device.getDeviceId())).body(device);
    }

    @GetMapping
    public List<Device> listDevices() {
        return deviceService.listDevices();
    }

    @PutMapping("/{deviceId}/status")
    public Device updateStatus(@PathVariable String deviceId, @Valid @RequestBody UpdateStatusRequest request) {
        return deviceService.updateStatus(deviceId, request.status());
    }

    @PostMapping("/{deviceId}/health")
    public ResponseEntity<DeviceHealth> registerHealthCheck(@PathVariable String deviceId, @Valid @RequestBody RegisterHealthRequest request) {
        DeviceHealth health = deviceService.registerHealthCheck(new DeviceService.RegisterHealthCheck(
                deviceId, request.batteryLevel(), request.wifiRssi(), request.freeHeap(), request.status(), request.checkedAt()));
        return ResponseEntity.created(URI.create("/api/v1/devices/" + deviceId + "/health/" + health.getId())).body(health);
    }

    @GetMapping("/{deviceId}")
    public DeviceService.DeviceDetail getDeviceDetail(@PathVariable String deviceId) {
        return deviceService.getDeviceDetail(deviceId);
    }

    public record RegisterDeviceRequest(@NotBlank String deviceId, @NotBlank String name, @NotBlank String deviceType, String location, String firmwareVersion) {
    }

    public record UpdateStatusRequest(@NotNull DeviceStatus status) {
    }

    public record RegisterHealthRequest(Integer batteryLevel, Integer wifiRssi, Long freeHeap, String status, Instant checkedAt) {
    }
}

package com.cognitaria.maximo.core.device.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "core_devices", indexes = {
    @Index(name = "idx_core_devices_device_id", columnList = "device_id", unique = true),
    @Index(name = "idx_core_devices_created_at", columnList = "created_at")
})
public class Device {
    @Id
    @Column(name = "device_id", nullable = false, length = 80)
    private String deviceId;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 80)
    private String deviceType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private DeviceStatus status;

    @Column(length = 120)
    private String firmwareVersion;

    @Column(length = 180)
    private String location;

    private Instant lastSeenAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Device() {
    }

    public Device(String deviceId, String name, String deviceType, String location, String firmwareVersion) {
        this.deviceId = deviceId;
        this.name = name;
        this.deviceType = deviceType;
        this.location = location;
        this.firmwareVersion = firmwareVersion;
        this.status = DeviceStatus.BOOT;
        this.createdAt = Instant.now();
    }

    public void updateStatus(DeviceStatus status) {
        this.status = status;
        this.lastSeenAt = Instant.now();
    }

    public String getDeviceId() { return deviceId; }
    public String getName() { return name; }
    public String getDeviceType() { return deviceType; }
    public DeviceStatus getStatus() { return status; }
    public String getFirmwareVersion() { return firmwareVersion; }
    public String getLocation() { return location; }
    public Instant getLastSeenAt() { return lastSeenAt; }
    public Instant getCreatedAt() { return createdAt; }
}

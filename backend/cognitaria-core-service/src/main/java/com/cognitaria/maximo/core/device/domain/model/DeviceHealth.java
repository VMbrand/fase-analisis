package com.cognitaria.maximo.core.device.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "core_device_health", indexes = {
    @Index(name = "idx_device_health_device_id", columnList = "device_id"),
    @Index(name = "idx_device_health_created_at", columnList = "created_at")
})
public class DeviceHealth {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_id", nullable = false, length = 80)
    private String deviceId;

    private Integer batteryLevel;
    @Column(name = "wifi_rssi")
    private Integer rssi;
    private Long freeHeap;
    private Long uptimeMs;

    private Instant checkedAt;

    @Column(name = "status", nullable = false, length = 40)
    private String healthStatus;

    @Column(columnDefinition = "TEXT")
    private String detailsJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected DeviceHealth() {
    }

    public DeviceHealth(String deviceId, Integer batteryLevel, Integer rssi, Long freeHeap, String healthStatus, Instant checkedAt) {
        this.deviceId = deviceId;
        this.batteryLevel = batteryLevel;
        this.rssi = rssi;
        this.freeHeap = freeHeap;
        this.healthStatus = healthStatus == null || healthStatus.isBlank() ? "OK" : healthStatus;
        this.checkedAt = checkedAt == null ? Instant.now() : checkedAt;
        this.createdAt = Instant.now();
    }

    public DeviceHealth(String deviceId, Integer batteryLevel, Integer rssi, Long freeHeap, Long uptimeMs, String healthStatus, String detailsJson) {
        this.deviceId = deviceId;
        this.batteryLevel = batteryLevel;
        this.rssi = rssi;
        this.freeHeap = freeHeap;
        this.uptimeMs = uptimeMs;
        this.healthStatus = healthStatus == null || healthStatus.isBlank() ? "OK" : healthStatus;
        this.detailsJson = detailsJson;
        this.checkedAt = Instant.now();
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getDeviceId() { return deviceId; }
    public Integer getBatteryLevel() { return batteryLevel; }
    public Integer getRssi() { return rssi; }
    public Long getFreeHeap() { return freeHeap; }
    public Long getUptimeMs() { return uptimeMs; }
    public Instant getCheckedAt() { return checkedAt; }
    public String getHealthStatus() { return healthStatus; }
    public String getDetailsJson() { return detailsJson; }
    public Instant getCreatedAt() { return createdAt; }
}

package com.cognitaria.maximo.core.device.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "core_device_configurations", indexes = {
    @Index(name = "idx_device_config_device_id", columnList = "device_id"),
    @Index(name = "idx_device_config_created_at", columnList = "created_at")
})
public class DeviceConfiguration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_id", nullable = false, length = 80)
    private String deviceId;

    @Column(name = "config_json", nullable = false, columnDefinition = "TEXT")
    private String configurationJson;

    @Column(nullable = false, length = 40)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected DeviceConfiguration() {
    }

    public DeviceConfiguration(String deviceId, String configurationJson) {
        this.deviceId = deviceId;
        this.configurationJson = configurationJson;
        this.status = "ACTIVE";
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getDeviceId() { return deviceId; }
    public String getConfigurationJson() { return configurationJson; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}

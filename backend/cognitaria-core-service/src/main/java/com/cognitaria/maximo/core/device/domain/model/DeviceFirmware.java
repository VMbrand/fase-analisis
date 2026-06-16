package com.cognitaria.maximo.core.device.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "core_device_firmware", indexes = {
    @Index(name = "idx_device_firmware_device_id", columnList = "device_id"),
    @Index(name = "idx_device_firmware_created_at", columnList = "created_at")
})
public class DeviceFirmware {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_id", nullable = false, length = 80)
    private String deviceId;

    @Column(nullable = false, length = 80)
    private String version;

    @Column(length = 500)
    private String artifactUri;

    @Column(nullable = false, length = 40)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected DeviceFirmware() {
    }

    public DeviceFirmware(String deviceId, String version, String artifactUri, String status) {
        this.deviceId = deviceId;
        this.version = version;
        this.artifactUri = artifactUri;
        this.status = status == null || status.isBlank() ? "REGISTERED" : status;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getDeviceId() { return deviceId; }
    public String getVersion() { return version; }
    public String getArtifactUri() { return artifactUri; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}

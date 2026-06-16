package com.maximo.device.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

/**
 * Entity: Device
 * Representa un dispositivo IoT en el sistema
 */
@Entity
@Table(name = "devices", indexes = {
    @Index(name = "idx_userId", columnList = "userId"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_lastSeen", columnList = "lastSeen"),
    @Index(name = "idx_deviceType", columnList = "deviceType")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Device {

    @Id
    @Column(name = "deviceId", length = 32)
    private String deviceId;

    @Column(name = "userId", nullable = false)
    private Long userId;

    @Column(name = "deviceType", nullable = false, length = 50)
    private String deviceType;  // "clap_detector", "relay_switch", "temp_sensor"

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 255)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceStatus status;

    @Column(name = "firmwareVersion", length = 50)
    private String firmwareVersion;

    @Column(columnDefinition = "JSON")
    private String metadata;

    @Column(name = "lastSeen")
    private Instant lastSeen;

    @Column(name = "lastHeartbeat")
    private Instant lastHeartbeat;

    @Column(name = "createdAt", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updatedAt", nullable = false)
    private Instant updatedAt;

    @Column(name = "deletedAt")
    private Instant deletedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
        if (status == null) status = DeviceStatus.INACTIVE;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public boolean isActive() {
        return status == DeviceStatus.ACTIVE && deletedAt == null;
    }

    public boolean isOnline() {
        if (lastHeartbeat == null) return false;
        // Online si heartbeat fue hace menos de 5 minutos
        return Instant.now().getEpochSecond() - lastHeartbeat.getEpochSecond() < 300;
    }

    public enum DeviceStatus {
        ACTIVE,      // Registrado y activo
        INACTIVE,    // Registrado pero no activo
        ERROR,       // En estado de error
        MAINTENANCE  // En mantenimiento
    }
}

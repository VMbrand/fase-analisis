package com.maximo.shared.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

/**
 * Entity: Device (IoT Device Registry)
 * Representa un dispositivo físico (ESP32, sensor, etc)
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
    @Column(length = 32)
    private String deviceId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 50)
    private String deviceType;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 255)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceStatus status;

    @Column(length = 50)
    private String firmwareVersion;

    @Column(columnDefinition = "JSON")
    private String metadata;

    @Column(name = "lastSeen")
    private Instant lastSeen;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @Column(name = "deletedAt")
    private Instant deletedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public enum DeviceStatus {
        ACTIVE, INACTIVE, ERROR, MAINTENANCE
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public boolean isOnline() {
        return lastSeen != null && 
               lastSeen.isAfter(Instant.now().minusSeconds(300)); // 5 minutos
    }
}

package com.maximo.shared.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Entity: Event (Event Sourcing)
 * Representa un evento atómico en el sistema
 */
@Entity
@Table(name = "events", indexes = {
    @Index(name = "idx_deviceId", columnList = "deviceId"),
    @Index(name = "idx_eventType", columnList = "eventType"),
    @Index(name = "idx_createdAt", columnList = "createdAt"),
    @Index(name = "idx_device_type_created", columnList = "deviceId,eventType,createdAt")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {

    @Id
    @Column(length = 50)
    private String eventId;

    @Column(nullable = false, length = 32)
    private String deviceId;

    @Column(nullable = false, length = 100)
    private String eventType;

    @Column(columnDefinition = "JSON", nullable = false)
    private String payload;

    @Column(columnDefinition = "JSON")
    private String metadata;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(insertable = false, updatable = false)
    private Instant processedAt;

    @Version
    private Integer version;

    @Column(name = "deletedAt")
    private Instant deletedAt;

    public boolean isDeleted() {
        return deletedAt != null;
    }
}

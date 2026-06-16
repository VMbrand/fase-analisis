package com.maximo.automation.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

/**
 * Entity: AutomationRule
 * 
 * Estructura:
 * {
 *   "name": "Turn on LED when clap detected",
 *   "condition": {
 *     "eventType": "sound.clap_detected",
 *     "deviceId": "esp32_01",
 *     "expression": "payload.confidence > 0.8"
 *   },
 *   "action": {
 *     "type": "relay_control",
 *     "deviceId": "relay_01",
 *     "state": "on",
 *     "duration": 5000
 *   }
 * }
 */
@Entity
@Table(name = "automation_rules", indexes = {
    @Index(name = "idx_userId", columnList = "userId"),
    @Index(name = "idx_enabled", columnList = "enabled"),
    @Index(name = "idx_priority", columnList = "priority")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AutomationRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ruleId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "conditionJson", columnDefinition = "JSON", nullable = false)
    private String condition;

    @Column(name = "actionJson", columnDefinition = "JSON", nullable = false)
    private String action;

    @Column(nullable = false)
    private Boolean enabled;

    @Column(nullable = false)
    private Integer priority;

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
        if (enabled == null) enabled = true;
        if (priority == null) priority = 100;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public boolean isActive() {
        return enabled && !isDeleted();
    }
}

package com.cognitaria.maximo.core.event.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "core_device_events", indexes = {
    @Index(name = "idx_device_events_device_id", columnList = "device_id"),
    @Index(name = "idx_device_events_event_type", columnList = "event_type"),
    @Index(name = "idx_device_events_created_at", columnList = "created_at")
})
public class DeviceEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_id", nullable = false, length = 80)
    private String deviceId;

    @Column(name = "event_type", nullable = false, length = 120)
    private String eventType;

    @Column(name = "numeric_value")
    private Double value;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private EventSource source;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private EventCategory category;

    @Column(name = "payload", columnDefinition = "TEXT")
    private String payloadJson;

    @Column(columnDefinition = "TEXT")
    private String metadataJson;

    private Instant occurredAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected DeviceEvent() {
    }

    public DeviceEvent(String deviceId, String eventType, String payloadJson, Double value, String source, String category, String metadataJson, Instant occurredAt) {
        this.deviceId = deviceId;
        this.eventType = new EventType(eventType).value();
        this.payloadJson = payloadJson;
        this.value = value;
        this.source = parseSource(source);
        this.category = parseCategory(category);
        this.metadataJson = metadataJson;
        this.occurredAt = occurredAt == null ? Instant.now() : occurredAt;
        this.createdAt = Instant.now();
    }

    public DeviceEvent(String deviceId, EventType eventType, EventSource source, EventCategory category, String payloadJson, String metadataJson, Instant occurredAt) {
        this.deviceId = deviceId;
        this.eventType = eventType.value();
        this.source = source == null ? EventSource.UNKNOWN : source;
        this.category = category == null ? EventCategory.UNKNOWN : category;
        this.payloadJson = payloadJson;
        this.metadataJson = metadataJson;
        this.occurredAt = occurredAt == null ? Instant.now() : occurredAt;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getDeviceId() { return deviceId; }
    public String getEventType() { return eventType; }
    public Double getValue() { return value; }
    public EventSource getSource() { return source; }
    public EventCategory getCategory() { return category; }
    public String getPayloadJson() { return payloadJson; }
    public String getMetadataJson() { return metadataJson; }
    public Instant getOccurredAt() { return occurredAt; }
    public Instant getCreatedAt() { return createdAt; }

    private EventSource parseSource(String value) {
        try {
            return value == null || value.isBlank() ? EventSource.UNKNOWN : EventSource.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return EventSource.UNKNOWN;
        }
    }

    private EventCategory parseCategory(String value) {
        try {
            return value == null || value.isBlank() ? EventCategory.UNKNOWN : EventCategory.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return EventCategory.UNKNOWN;
        }
    }
}

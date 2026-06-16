package com.cognitaria.maximo.core.validation.domain.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "core_pilot_metrics", indexes = {
    @Index(name = "idx_validation_metric_pilot_id", columnList = "pilot_id"),
    @Index(name = "idx_validation_metric_created_at", columnList = "created_at")
})
public class PilotMetric {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pilot_id", nullable = false)
    private Long pilotId;

    @Column(nullable = false, length = 120)
    private String metricName;

    private BigDecimal metricValue;

    @Column(name = "metric_unit", length = 40)
    private String unit;

    private Instant measuredAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PilotMetric() {
    }

    public PilotMetric(Long pilotId, String metricName, BigDecimal metricValue, String metricUnit, Instant measuredAt) {
        this.pilotId = pilotId;
        this.metricName = metricName;
        this.metricValue = metricValue;
        this.unit = metricUnit;
        this.measuredAt = measuredAt == null ? Instant.now() : measuredAt;
        this.createdAt = Instant.now();
    }

    public PilotMetric(Long pilotId, String metricName, BigDecimal metricValue, String unit, String notes) {
        this.pilotId = pilotId;
        this.metricName = metricName;
        this.metricValue = metricValue;
        this.unit = unit;
        this.notes = notes;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getPilotId() { return pilotId; }
    public String getMetricName() { return metricName; }
    public BigDecimal getMetricValue() { return metricValue; }
    public String getUnit() { return unit; }
    public Instant getMeasuredAt() { return measuredAt; }
    public String getNotes() { return notes; }
    public Instant getCreatedAt() { return createdAt; }
}

package com.cognitaria.maximo.core.validation.domain.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "core_opportunities", indexes = {
    @Index(name = "idx_validation_opportunity_customer_id", columnList = "customer_id"),
    @Index(name = "idx_validation_opportunity_created_at", columnList = "created_at")
})
public class Opportunity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private BigDecimal estimatedValue;

    @Column(name = "status", nullable = false, length = 40)
    private String stage;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Opportunity() {
    }

    public Opportunity(Long customerId, String title, String description, BigDecimal estimatedValue, String stage) {
        this.customerId = customerId;
        this.title = title;
        this.description = description;
        this.estimatedValue = estimatedValue;
        this.stage = stage == null || stage.isBlank() ? "OPEN" : stage;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public BigDecimal getEstimatedValue() { return estimatedValue; }
    public String getStage() { return stage; }
    public Instant getCreatedAt() { return createdAt; }
}

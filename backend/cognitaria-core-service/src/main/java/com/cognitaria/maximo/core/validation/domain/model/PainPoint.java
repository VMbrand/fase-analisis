package com.cognitaria.maximo.core.validation.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "core_pain_points", indexes = {
    @Index(name = "idx_validation_pain_customer_id", columnList = "customer_id"),
    @Index(name = "idx_validation_pain_created_at", columnList = "created_at")
})
public class PainPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "interview_id")
    private Long interviewId;

    @Column(nullable = false, length = 120)
    private String category;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 40)
    private String severity;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PainPoint() {
    }

    public PainPoint(Long customerId, Long interviewId, String category, String description, String severity) {
        this.customerId = customerId;
        this.interviewId = interviewId;
        this.category = category;
        this.description = description;
        this.severity = severity == null || severity.isBlank() ? "MEDIUM" : severity;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public Long getInterviewId() { return interviewId; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getSeverity() { return severity; }
    public Instant getCreatedAt() { return createdAt; }
}

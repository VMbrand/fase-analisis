package com.cognitaria.maximo.core.validation.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "core_validation_evidence", indexes = {
    @Index(name = "idx_validation_evidence_customer_id", columnList = "customer_id"),
    @Index(name = "idx_validation_evidence_pilot_id", columnList = "pilot_id"),
    @Index(name = "idx_validation_evidence_created_at", columnList = "created_at")
})
public class ValidationEvidence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "pilot_id")
    private Long pilotId;

    @Column(nullable = false, length = 80)
    private String evidenceType;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(length = 500)
    private String uri;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ValidationEvidence() {
    }

    public ValidationEvidence(Long customerId, Long pilotId, String evidenceType, String title, String uri, String notes) {
        this.customerId = customerId;
        this.pilotId = pilotId;
        this.evidenceType = evidenceType;
        this.title = title;
        this.uri = uri;
        this.notes = notes;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public Long getPilotId() { return pilotId; }
    public String getEvidenceType() { return evidenceType; }
    public String getTitle() { return title; }
    public String getUri() { return uri; }
    public String getNotes() { return notes; }
    public Instant getCreatedAt() { return createdAt; }
}

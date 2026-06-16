package com.cognitaria.maximo.core.validation.domain.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "core_letters_of_intent", indexes = {
    @Index(name = "idx_validation_loi_customer_id", columnList = "customer_id"),
    @Index(name = "idx_validation_loi_created_at", columnList = "created_at")
})
public class LetterOfIntent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(length = 80)
    private String status;

    @Column(columnDefinition = "TEXT")
    private String scopeSummary;

    private BigDecimal estimatedValue;

    private LocalDate signedAt;

    @Column(length = 500)
    private String evidenceUri;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected LetterOfIntent() {
    }

    public LetterOfIntent(Long customerId, String title, String scopeSummary, BigDecimal estimatedValue, String evidenceUri, String status) {
        this.customerId = customerId;
        this.title = title;
        this.scopeSummary = scopeSummary;
        this.estimatedValue = estimatedValue;
        this.evidenceUri = evidenceUri;
        this.status = status == null || status.isBlank() ? "DRAFT" : status;
        this.createdAt = Instant.now();
    }

    public LetterOfIntent(Long customerId, String title, String status, LocalDate signedAt, String evidenceUri) {
        this.customerId = customerId;
        this.title = title;
        this.status = status == null || status.isBlank() ? "DRAFT" : status;
        this.signedAt = signedAt;
        this.evidenceUri = evidenceUri;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getTitle() { return title; }
    public String getStatus() { return status; }
    public String getScopeSummary() { return scopeSummary; }
    public BigDecimal getEstimatedValue() { return estimatedValue; }
    public LocalDate getSignedAt() { return signedAt; }
    public String getEvidenceUri() { return evidenceUri; }
    public Instant getCreatedAt() { return createdAt; }
}

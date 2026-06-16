package com.cognitaria.maximo.core.knowledge.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "core_decision_records", indexes = {
    @Index(name = "idx_decision_records_created_at", columnList = "created_at")
})
public class DecisionRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String decision;

    @Column(columnDefinition = "TEXT")
    private String rationale;

    @Column(name = "status", length = 120)
    private String owner;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected DecisionRecord() {
    }

    public DecisionRecord(String title, String decision, String rationale, String owner) {
        this.title = title;
        this.decision = decision;
        this.rationale = rationale;
        this.owner = owner;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDecision() { return decision; }
    public String getRationale() { return rationale; }
    public String getOwner() { return owner; }
    public Instant getCreatedAt() { return createdAt; }
}

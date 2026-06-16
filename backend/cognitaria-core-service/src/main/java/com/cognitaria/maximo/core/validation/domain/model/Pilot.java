package com.cognitaria.maximo.core.validation.domain.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "core_pilots", indexes = {
    @Index(name = "idx_validation_pilots_customer_id", columnList = "customer_id"),
    @Index(name = "idx_validation_pilots_created_at", columnList = "created_at")
})
public class Pilot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(length = 120)
    private String vertical;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String objective;

    @Column(columnDefinition = "TEXT")
    private String successCriteria;

    @Column(nullable = false, length = 40)
    private String status;

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Pilot() {
    }

    public Pilot(Long customerId, String name, String vertical, String objective, String successCriteria, LocalDate startDate, LocalDate endDate, String status) {
        this.customerId = customerId;
        this.name = name;
        this.vertical = vertical;
        this.objective = objective;
        this.successCriteria = successCriteria;
        this.status = status == null || status.isBlank() ? "PLANNED" : status;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdAt = Instant.now();
    }

    public Pilot(Long customerId, String name, String objective, String successCriteria, String status, LocalDate startDate, LocalDate endDate) {
        this.customerId = customerId;
        this.name = name;
        this.objective = objective;
        this.successCriteria = successCriteria;
        this.status = status == null || status.isBlank() ? "PLANNED" : status;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getVertical() { return vertical; }
    public String getObjective() { return objective; }
    public String getSuccessCriteria() { return successCriteria; }
    public String getStatus() { return status; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public Instant getCreatedAt() { return createdAt; }
}

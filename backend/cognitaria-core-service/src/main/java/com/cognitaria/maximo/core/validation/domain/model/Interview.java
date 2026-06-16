package com.cognitaria.maximo.core.validation.domain.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "core_interviews", indexes = {
    @Index(name = "idx_validation_interviews_customer_id", columnList = "customer_id"),
    @Index(name = "idx_validation_interviews_created_at", columnList = "created_at")
})
public class Interview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(length = 120)
    private String interviewer;

    @Column(length = 120)
    private String channel;

    @Column(length = 120)
    private String segment;

    private LocalDate interviewDate;

    @Column(name = "problem_summary", nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Interview() {
    }

    public Interview(Long customerId, String interviewer, LocalDate interviewDate, String segment, String problemSummary, String notes) {
        this.customerId = customerId;
        this.interviewer = interviewer;
        this.interviewDate = interviewDate;
        this.segment = segment;
        this.summary = problemSummary;
        this.notes = notes;
        this.createdAt = Instant.now();
    }

    public Interview(Long customerId, String interviewer, String channel, LocalDate interviewDate, String summary, String notes) {
        this.customerId = customerId;
        this.interviewer = interviewer;
        this.channel = channel;
        this.interviewDate = interviewDate;
        this.summary = summary;
        this.notes = notes;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getInterviewer() { return interviewer; }
    public String getChannel() { return channel; }
    public String getSegment() { return segment; }
    public LocalDate getInterviewDate() { return interviewDate; }
    public String getSummary() { return summary; }
    public String getNotes() { return notes; }
    public Instant getCreatedAt() { return createdAt; }
}

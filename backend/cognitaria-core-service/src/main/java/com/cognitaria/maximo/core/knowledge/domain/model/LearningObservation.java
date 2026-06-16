package com.cognitaria.maximo.core.knowledge.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "core_learning_observations", indexes = {
    @Index(name = "idx_learning_observations_category", columnList = "category"),
    @Index(name = "idx_learning_observations_created_at", columnList = "created_at")
})
public class LearningObservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 60)
    private LearningCategory category;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(length = 120)
    private String source;

    private Double confidence;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected LearningObservation() {
    }

    public LearningObservation(LearningCategory category, String title, String content, String source, Double confidence) {
        this.category = category == null ? LearningCategory.OTHER : category;
        this.title = title;
        this.content = content;
        this.source = source;
        this.confidence = confidence == null ? 0.5 : confidence;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public LearningCategory getCategory() { return category; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getSource() { return source; }
    public Double getConfidence() { return confidence; }
    public Instant getCreatedAt() { return createdAt; }
}

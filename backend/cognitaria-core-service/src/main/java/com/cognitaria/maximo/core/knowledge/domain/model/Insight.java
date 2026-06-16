package com.cognitaria.maximo.core.knowledge.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "core_insights", indexes = {
    @Index(name = "idx_insights_category", columnList = "category"),
    @Index(name = "idx_insights_created_at", columnList = "created_at")
})
public class Insight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 60)
    private LearningCategory category;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String recommendedAction;

    @Column(length = 80)
    private String impact;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Insight() {
    }

    public Insight(String title, String summary, String impact) {
        this.category = LearningCategory.OTHER;
        this.title = title;
        this.summary = summary;
        this.impact = impact;
        this.createdAt = Instant.now();
    }

    public Insight(LearningCategory category, String title, String summary, String recommendedAction) {
        this.category = category == null ? LearningCategory.OTHER : category;
        this.title = title;
        this.summary = summary;
        this.recommendedAction = recommendedAction;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public LearningCategory getCategory() { return category; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public String getRecommendedAction() { return recommendedAction; }
    public String getImpact() { return impact; }
    public Instant getCreatedAt() { return createdAt; }
}

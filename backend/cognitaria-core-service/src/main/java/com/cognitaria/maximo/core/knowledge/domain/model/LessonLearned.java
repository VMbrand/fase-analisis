package com.cognitaria.maximo.core.knowledge.domain.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "core_lessons_learned", indexes = {
    @Index(name = "idx_lessons_category", columnList = "category"),
    @Index(name = "idx_lessons_created_at", columnList = "created_at")
})
public class LessonLearned {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 60)
    private LearningCategory category;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String lesson;

    @Column(columnDefinition = "TEXT")
    private String nextStep;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected LessonLearned() {
    }

    public LessonLearned(String title, String lesson, String nextStep) {
        this.category = LearningCategory.OTHER;
        this.title = title;
        this.lesson = lesson;
        this.nextStep = nextStep;
        this.createdAt = Instant.now();
    }

    public LessonLearned(LearningCategory category, String title, String lesson, String nextStep) {
        this.category = category == null ? LearningCategory.OTHER : category;
        this.title = title;
        this.lesson = lesson;
        this.nextStep = nextStep;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public LearningCategory getCategory() { return category; }
    public String getTitle() { return title; }
    public String getLesson() { return lesson; }
    public String getNextStep() { return nextStep; }
    public Instant getCreatedAt() { return createdAt; }
}

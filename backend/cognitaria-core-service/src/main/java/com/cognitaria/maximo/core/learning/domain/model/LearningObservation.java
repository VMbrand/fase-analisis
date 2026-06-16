package com.cognitaria.maximo.core.learning.domain.model;

import com.cognitaria.maximo.core.learning.domain.enums.ConfidenceLevel;
import com.cognitaria.maximo.core.learning.domain.enums.ImpactLevel;
import com.cognitaria.maximo.core.learning.domain.enums.LearningStatus;
import com.cognitaria.maximo.core.learning.domain.enums.SourceType;
import java.time.Instant;

public record LearningObservation(
        Long id,
        SourceType sourceType,
        String sourceId,
        String category,
        String title,
        String description,
        ConfidenceLevel confidenceLevel,
        ImpactLevel impactLevel,
        LearningStatus status,
        Instant createdAt,
        Instant validatedAt,
        String validatedBy) {

    public LearningObservation validate(String reviewer, Instant now) {
        if (reviewer == null || reviewer.isBlank()) {
            throw new IllegalArgumentException("validatedBy is required");
        }
        if (status == LearningStatus.DISCARDED || status == LearningStatus.CONVERTED_TO_ACTION) {
            throw new IllegalArgumentException("Observation cannot be validated from status " + status);
        }
        return new LearningObservation(id, sourceType, sourceId, category, title, description,
                confidenceLevel, impactLevel, LearningStatus.VALIDATED, createdAt, now, reviewer.trim());
    }
}

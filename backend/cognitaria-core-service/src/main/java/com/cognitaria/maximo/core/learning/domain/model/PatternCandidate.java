package com.cognitaria.maximo.core.learning.domain.model;

import com.cognitaria.maximo.core.learning.domain.enums.LearningStatus;
import java.time.Instant;

public record PatternCandidate(
        Long id,
        String patternType,
        String description,
        long evidenceCount,
        double confidenceScore,
        Instant firstDetectedAt,
        Instant lastDetectedAt,
        LearningStatus status) {

    public PatternCandidate refresh(long count, double confidence, Instant now) {
        return new PatternCandidate(id, patternType, description, count, confidence,
                firstDetectedAt, now, status);
    }
}

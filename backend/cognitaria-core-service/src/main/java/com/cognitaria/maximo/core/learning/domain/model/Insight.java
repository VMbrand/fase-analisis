package com.cognitaria.maximo.core.learning.domain.model;

import com.cognitaria.maximo.core.learning.domain.enums.ConfidenceLevel;
import com.cognitaria.maximo.core.learning.domain.enums.LearningStatus;
import java.time.Instant;

public record Insight(
        Long id,
        String title,
        String description,
        String evidence,
        ConfidenceLevel confidenceLevel,
        String relatedDomain,
        Instant createdAt,
        LearningStatus status) {
}

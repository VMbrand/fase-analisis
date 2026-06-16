package com.cognitaria.maximo.core.learning.domain.model;

import com.cognitaria.maximo.core.learning.domain.enums.SourceType;
import java.time.Instant;

public record LearningSource(
        Long id,
        SourceType type,
        String referenceId,
        String originService,
        Instant createdAt) {
}

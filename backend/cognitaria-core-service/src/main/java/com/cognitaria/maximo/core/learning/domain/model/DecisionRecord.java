package com.cognitaria.maximo.core.learning.domain.model;

import java.time.Instant;

public record DecisionRecord(
        Long id,
        String decision,
        String reason,
        String evidence,
        String expectedImpact,
        String result,
        Instant createdAt,
        Instant reviewedAt) {
}

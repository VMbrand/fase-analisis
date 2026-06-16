package com.cognitaria.maximo.core.learning.domain.model;

import java.time.Instant;

public record FeatureRecord(
        Long id,
        String featureName,
        String featureType,
        String value,
        String sourceId,
        Instant calculatedAt) {
}

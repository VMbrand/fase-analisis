package com.cognitaria.maximo.core.learning.domain.model;

import java.time.Instant;

public record DatasetRecord(
        Long id,
        String datasetType,
        String source,
        boolean anonymized,
        String version,
        Instant createdAt) {
}

package com.cognitaria.maximo.core.learning.domain.model;

import java.time.Instant;

public record ModelExperiment(
        Long id,
        String modelName,
        String objective,
        String datasetVersion,
        String metrics,
        String result,
        String status,
        Instant createdAt) {
}

package com.cognitaria.maximo.core.learning.domain.model;

import java.time.Instant;

public record FeedbackEntry(
        Long id,
        Long customerId,
        Long pilotId,
        String source,
        String message,
        String sentiment,
        String category,
        Integer intensity,
        Instant createdAt) {
}

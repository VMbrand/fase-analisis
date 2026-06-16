package com.cognitaria.maximo.core.sharedkernel.value;

import com.cognitaria.maximo.core.sharedkernel.domain.ValueObject;

import java.util.Objects;
import java.util.UUID;

public record CorrelationId(String value) implements ValueObject {

    public CorrelationId {
        Objects.requireNonNull(value, "value is required");
        if (value.isBlank()) {
            throw new IllegalArgumentException("CorrelationId cannot be blank");
        }
    }

    public static CorrelationId newId() {
        return new CorrelationId(UUID.randomUUID().toString());
    }
}

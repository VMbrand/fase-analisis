package com.cognitaria.maximo.core.event.domain.model;

public final class EventType {
    private final String value;

    public EventType(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("eventType is required");
        }
        this.value = value.trim().toLowerCase();
    }

    public String value() {
        return value;
    }
}

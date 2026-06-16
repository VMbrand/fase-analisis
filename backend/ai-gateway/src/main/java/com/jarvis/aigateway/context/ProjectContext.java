package com.jarvis.aigateway.context;

import lombok.Builder;

import java.time.Instant;
import java.util.Map;

@Builder
public record ProjectContext(
    Instant loadedAt,
    Map<String, String> documents
) {
    public String compactSummary() {
        return "Context documents loaded: " + documents.keySet();
    }
}

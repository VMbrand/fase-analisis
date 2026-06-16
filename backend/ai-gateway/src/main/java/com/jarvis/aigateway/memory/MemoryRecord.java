package com.jarvis.aigateway.memory;

import lombok.Builder;

import java.time.Instant;
import java.util.Map;

@Builder
public record MemoryRecord(
    String id,
    String sessionId,
    String type,
    String category,
    String content,
    Map<String, Object> metadata,
    Instant createdAt
) {}

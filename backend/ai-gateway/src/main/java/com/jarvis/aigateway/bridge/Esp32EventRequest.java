package com.jarvis.aigateway.bridge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public record Esp32EventRequest(
    @NotBlank @Pattern(regexp = "1\\.0") String schemaVersion,
    @NotBlank @Size(max = 50) String eventId,
    @NotBlank @Pattern(regexp = "^[a-z0-9_]{1,32}$") String deviceId,
    @NotBlank @Size(max = 50) String firmwareVersion,
    @NotBlank @Pattern(regexp = "^[a-z]+\\.[a-z_]+$") String eventType,
    @NotBlank @Size(max = 50) String source,
    @NotNull Map<String, Object> payload,
    Map<String, Object> metadata,
    Instant timestamp
) {
    public Map<String, Object> asMap() {
        Map<String, Object> value = new LinkedHashMap<>();
        value.put("schemaVersion", schemaVersion);
        value.put("eventId", eventId);
        value.put("deviceId", deviceId);
        value.put("firmwareVersion", firmwareVersion);
        value.put("eventType", eventType);
        value.put("source", source);
        value.put("payload", payload);
        value.put("metadata", metadata == null ? Map.of() : metadata);
        if (timestamp != null) {
            value.put("timestamp", timestamp);
        }
        return value;
    }
}

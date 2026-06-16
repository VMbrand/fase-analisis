package com.jarvis.aigateway.bridge;

import lombok.Builder;

import java.time.Instant;
import java.util.Map;

@Builder
public record Esp32DeviceState(
    String deviceId,
    String firmwareVersion,
    String schemaVersion,
    String status,
    String transport,
    Instant lastSeen,
    Instant lastHeartbeat,
    Instant lastEventAt,
    String lastEventType,
    String lastMessage,
    String lastTranscript,
    String lastAiResponse,
    String lastError,
    String mode,
    String traceId,
    String sttProvider,
    Integer rssi,
    Integer freeHeap,
    Boolean audioCapable,
    Map<String, Object> lastAudioSummary,
    Map<String, Object> metadata
) {}

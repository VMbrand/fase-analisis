package com.jarvis.aigateway.stt;

import lombok.Builder;

@Builder
public record SpeechToTextRequest(
    String traceId,
    String deviceId,
    String filename,
    String contentType,
    byte[] audioBytes
) {}

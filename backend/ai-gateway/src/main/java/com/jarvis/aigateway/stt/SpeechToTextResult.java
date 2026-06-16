package com.jarvis.aigateway.stt;

import lombok.Builder;

import java.util.List;

@Builder
public record SpeechToTextResult(
    String provider,
    String transcript,
    boolean mock,
    String error,
    List<String> attemptedProviders
) {}

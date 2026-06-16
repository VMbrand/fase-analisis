package com.jarvis.aigateway.provider;

import lombok.Builder;

import java.util.Map;

@Builder
public record AiProviderRequest(
    String message,
    String model,
    String systemPrompt,
    Map<String, Object> context
) {}

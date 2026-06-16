package com.jarvis.aigateway.provider;

import lombok.Builder;

@Builder
public record AiProviderResponse(
    String provider,
    String model,
    String content,
    String reasoning
) {}

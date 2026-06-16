package com.jarvis.aigateway.provider;

public interface AiProvider {
    String name();

    default boolean configured() {
        return available();
    }

    boolean available();

    default String model() {
        return null;
    }

    default java.util.Map<String, Object> diagnostics() {
        return java.util.Map.of();
    }

    AiProviderResponse complete(AiProviderRequest request);
}

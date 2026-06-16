package com.maximo.ai.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Google Gemini Client
 * Interfaz hacia Google Gemini (Bard API)
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class GeminiClient implements LlmClient {

    @Value("${ai.providers.gemini.api-key:}")
    private String apiKey;

    @Value("${ai.providers.gemini.base-url:https://generativelanguage.googleapis.com/v1beta/models}")
    private String baseUrl;

    private final WebClient.Builder webClientBuilder;

    @Override
    public String getName() {
        return "gemini";
    }

    @Override
    public boolean isAvailable() {
        return apiKey != null && !apiKey.isEmpty();
    }

    /**
     * Llamar a Gemini API
     */
    public Mono<String> query(String prompt, String model) {
        log.info("Calling Gemini API - model: {}", model);

        if (!isAvailable()) {
            return Mono.error(new IllegalStateException("Gemini API key not configured"));
        }

        // TODO: Implementar en MVP#3
        return Mono.just("Gemini response mock");
    }

    @Override
    public Mono<String> queryStreaming(String prompt, String model) {
        log.info("Calling Gemini API with streaming - model: {}", model);

        // TODO: Implementar streaming en MVP#3
        return Mono.just("Gemini streaming mock");
    }
}

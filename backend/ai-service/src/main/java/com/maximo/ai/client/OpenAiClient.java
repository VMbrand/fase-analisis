package com.maximo.ai.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * OpenAI Client
 * Interfaz hacia OpenAI GPT-4, GPT-3.5, etc
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OpenAiClient implements LlmClient {

    @Value("${ai.providers.openai.api-key:}")
    private String apiKey;

    @Value("${ai.providers.openai.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    private final WebClient.Builder webClientBuilder;

    @Override
    public String getName() {
        return "openai";
    }

    @Override
    public boolean isAvailable() {
        return apiKey != null && !apiKey.isEmpty();
    }

    /**
     * Llamar a OpenAI API
     */
    public Mono<String> query(String prompt, String model) {
        log.info("Calling OpenAI API - model: {}", model);

        if (!isAvailable()) {
            return Mono.error(new IllegalStateException("OpenAI API key not configured"));
        }

        // TODO: Implementar en MVP#3
        // Construir request JSON
        // POST /v1/chat/completions
        // Parsear respuesta
        
        return Mono.just("OpenAI response mock");
    }

    /**
     * Llamar con streaming
     */
    public Mono<String> queryStreaming(String prompt, String model) {
        log.info("Calling OpenAI API with streaming - model: {}", model);

        // TODO: Implementar streaming en MVP#3
        return Mono.just("OpenAI streaming mock");
    }
}

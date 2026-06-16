package com.maximo.ai.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Ollama Client
 * Interfaz hacia Ollama (LLM local)
 * 
 * Ollama permite ejecutar modelos como:
 * - Llama 2
 * - Mistral
 * - Neural Chat
 * - Phi
 * - Local sin necesidad de API keys
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OllamaClient implements LlmClient {

    @Value("${ai.providers.ollama.base-url:http://localhost:11434}")
    private String baseUrl;

    @Value("${ai.providers.ollama.enabled:false}")
    private boolean enabled;

    private final WebClient.Builder webClientBuilder;

    @Override
    public String getName() {
        return "ollama";
    }

    @Override
    public boolean isAvailable() {
        return enabled;
    }

    /**
     * Llamar a Ollama API local
     */
    public Mono<String> query(String prompt, String model) {
        log.info("Calling Ollama API - model: {}, baseUrl: {}", model, baseUrl);

        if (!isAvailable()) {
            return Mono.error(new IllegalStateException("Ollama is not enabled"));
        }

        // TODO: Implementar en MVP#3
        // POST /api/generate
        // Body: {"model": "llama2", "prompt": "..."}
        
        return Mono.just("Ollama response mock");
    }

    @Override
    public Mono<String> queryStreaming(String prompt, String model) {
        log.info("Calling Ollama API with streaming - model: {}", model);

        // TODO: Implementar streaming en MVP#3
        return Mono.just("Ollama streaming mock");
    }
}

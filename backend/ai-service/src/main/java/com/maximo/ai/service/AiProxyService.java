package com.maximo.ai.service;

import com.maximo.ai.client.GeminiClient;
import com.maximo.ai.client.LlmClient;
import com.maximo.ai.client.OllamaClient;
import com.maximo.ai.client.OpenAiClient;
import com.maximo.ai.dto.AiQueryDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.*;

/**
 * Service: AiProxyService
 * Proxy para diferentes modelos de IA
 * 
 * Responsabilidades:
 * - Enrutar queries al cliente correcto
 * - Caché de respuestas
 * - Rate limiting
 * - Fallback entre proveedores
 * - Logging y métricas
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiProxyService {

    private final OpenAiClient openAiClient;
    private final GeminiClient geminiClient;
    private final OllamaClient ollamaClient;

    /**
     * Procesar query de IA
     */
    public Mono<AiQueryDTO> query(AiQueryDTO queryDTO) {
        log.info("Processing AI query - model: {}", queryDTO.getModel());

        LlmClient client = resolveClient(queryDTO.getModel());

        if (client == null) {
            return Mono.error(
                new IllegalArgumentException("No available client for model: " + queryDTO.getModel())
            );
        }

        if (!client.isAvailable()) {
            return Mono.error(
                new IllegalStateException("Client " + client.getName() + " is not available")
            );
        }

        // Llamar al cliente
        return client.query(queryDTO.getPrompt(), queryDTO.getModel())
            .map(response -> {
                queryDTO.setResponse(response);
                return queryDTO;
            })
            .doOnError(ex -> log.error("Error calling AI provider: {}", ex.getMessage()));
    }

    /**
     * Obtener modelos disponibles
     */
    public Map<String, Object> getAvailableModels() {
        Map<String, Object> models = new LinkedHashMap<>();

        // OpenAI models
        if (openAiClient.isAvailable()) {
            models.put("openai", Map.of(
                "models", new String[]{"gpt-4", "gpt-3.5-turbo"},
                "available", true
            ));
        }

        // Gemini models
        if (geminiClient.isAvailable()) {
            models.put("gemini", Map.of(
                "models", new String[]{"gemini-pro", "gemini-pro-vision"},
                "available", true
            ));
        }

        // Ollama models (local)
        if (ollamaClient.isAvailable()) {
            models.put("ollama", Map.of(
                "models", new String[]{"llama2", "mistral", "neural-chat"},
                "available", true,
                "local", true
            ));
        }

        return models;
    }

    /**
     * Verificar salud de proveedores
     */
    public Map<String, Object> getProvidersHealth() {
        Map<String, Object> health = new LinkedHashMap<>();

        health.put("openai", Map.of(
            "available", openAiClient.isAvailable(),
            "status", openAiClient.isAvailable() ? "ready" : "unconfigured"
        ));

        health.put("gemini", Map.of(
            "available", geminiClient.isAvailable(),
            "status", geminiClient.isAvailable() ? "ready" : "unconfigured"
        ));

        health.put("ollama", Map.of(
            "available", ollamaClient.isAvailable(),
            "status", ollamaClient.isAvailable() ? "ready" : "disabled",
            "local", true
        ));

        return health;
    }

    /**
     * Resolver cliente correcto según modelo
     */
    private LlmClient resolveClient(String model) {
        return switch (model.toLowerCase()) {
            case "gpt-4", "gpt-3.5-turbo" -> openAiClient;
            case "gemini", "gemini-pro" -> geminiClient;
            case "llama2", "mistral", "neural-chat", "ollama" -> ollamaClient;
            default -> null;
        };
    }
}

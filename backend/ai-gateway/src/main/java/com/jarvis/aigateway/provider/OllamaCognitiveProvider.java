package com.jarvis.aigateway.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class OllamaCognitiveProvider implements AiProvider {
    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

    @Value("${jarvis.ai.ollama.enabled:false}")
    private boolean enabled;

    @Value("${jarvis.ai.ollama.base-url:http://localhost:11434}")
    private String baseUrl;

    @Value("${jarvis.ai.ollama.model:llama3.1}")
    private String configuredModel;

    @Value("${jarvis.ai.timeout-ms:60000}")
    private long timeoutMs;

    @Value("${jarvis.ai.ollama.max-output-tokens:256}")
    private int maxOutputTokens;

    @Value("${jarvis.ai.ollama.context-chars:4000}")
    private int contextChars;

    @Override
    public String name() {
        return "ollama";
    }

    @Override
    public boolean available() {
        return enabled;
    }

    @Override
    public boolean configured() {
        return enabled;
    }

    @Override
    public String model() {
        return configuredModel;
    }

    @Override
    public Map<String, Object> diagnostics() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("model", configuredModel);
        status.put("baseUrl", baseUrl);

        if (!enabled) {
            status.put("available", false);
            status.put("message", "Ollama provider is disabled. Set OLLAMA_ENABLED=true.");
            return status;
        }

        try {
            JsonNode tags = webClientBuilder
                .baseUrl(baseUrl)
                .build()
                .get()
                .uri("/api/tags")
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block(Duration.ofMillis(Math.min(timeoutMs, 2500)));

            boolean modelFound = hasModel(tags, configuredModel);
            status.put("available", modelFound);
            status.put("modelAvailable", modelFound);
            if (!modelFound) {
                status.put("message", "Ollama is running but model is not downloaded. Run: ollama pull " + configuredModel);
            }
        } catch (Exception ex) {
            status.put("available", false);
            status.put("message", "Ollama is not reachable from AI Gateway. Check Ollama and OLLAMA_BASE_URL=" + baseUrl);
            status.put("error", ex.getMessage());
        }

        return status;
    }

    @Override
    public AiProviderResponse complete(AiProviderRequest request) {
        if (!available()) {
            throw new IllegalStateException("Ollama provider is not enabled");
        }

        String model = request.model() == null || request.model().isBlank()
            ? configuredModel
            : request.model();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model);
        payload.put("stream", false);
        payload.put("options", Map.of(
            "num_predict", maxOutputTokens,
            "temperature", 0.2
        ));
        payload.put("messages", List.of(
            Map.of("role", "system", "content", buildInstructions(request)),
            Map.of("role", "user", "content", request.message())
        ));

        log.info("Calling Ollama API - model: {}, baseUrl: {}", model, baseUrl);

        JsonNode response = webClientBuilder
            .baseUrl(baseUrl)
            .defaultHeader("Content-Type", "application/json")
            .build()
            .post()
            .uri("/api/chat")
            .bodyValue(payload)
            .retrieve()
            .onStatus(
                status -> status.is4xxClientError() || status.is5xxServerError(),
                clientResponse -> clientResponse.bodyToMono(String.class)
                    .defaultIfEmpty("")
                    .flatMap(body -> Mono.error(new IllegalStateException(describeOllamaError(body, model))))
            )
            .bodyToMono(JsonNode.class)
            .block(Duration.ofMillis(timeoutMs));

        return AiProviderResponse.builder()
            .provider(name())
            .model(model)
            .content(extractText(response))
            .reasoning("Respuesta generada por Ollama local.")
            .build();
    }

    private boolean hasModel(JsonNode tags, String model) {
        if (tags == null || model == null || model.isBlank()) {
            return false;
        }
        JsonNode models = tags.path("models");
        if (!models.isArray()) {
            return false;
        }
        for (JsonNode item : models) {
            String name = item.path("name").asText("");
            String modelName = item.path("model").asText("");
            if (matchesModel(name, model) || matchesModel(modelName, model)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesModel(String actual, String expected) {
        if (actual == null || expected == null) {
            return false;
        }
        return actual.equals(expected) || actual.equals(expected + ":latest");
    }

    private String describeOllamaError(String body, String model) {
        String detail = body == null || body.isBlank() ? "empty error body" : body;
        if (detail.toLowerCase().contains("not found") || detail.toLowerCase().contains("pull")) {
            return "Ollama model is not available. Run: ollama pull " + model + ". Detail: " + detail;
        }
        return "Ollama API error. Verify Ollama is running, model " + model
            + " is downloaded, and Docker can reach " + baseUrl + ". Detail: " + detail;
    }

    private String buildInstructions(AiProviderRequest request) {
        String contextJson;
        try {
            contextJson = objectMapper.writeValueAsString(request.context());
        } catch (Exception ex) {
            contextJson = String.valueOf(request.context());
        }

        return """
            Eres Maximo, el agente de Cognitaria.
            Responde en espanol, claro, breve y util.
            El sistema integra ESP32, backend local, eventos, herramientas seguras, memoria y una plataforma visual.
            La IA no ejecuta hardware directamente: propone, el backend valida y el usuario controla.
            Usa conversationHistory para mantener continuidad.
            Usa toolResults como datos verificados; no inventes resultados.
            Si falta informacion real, dilo como pendiente o simulado.

            Contexto operacional JSON:
            %s
            """.formatted(safeText(contextJson));
    }

    private String extractText(JsonNode response) {
        if (response == null) {
            throw new IllegalStateException("Ollama returned an empty response");
        }

        JsonNode message = response.path("message").path("content");
        if (message.isTextual() && !message.asText().isBlank()) {
            return message.asText();
        }

        JsonNode generated = response.get("response");
        if (generated != null && generated.isTextual() && !generated.asText().isBlank()) {
            return generated.asText();
        }

        throw new IllegalStateException("Ollama response did not include text output");
    }

    private String safeText(String value) {
        if (value == null || value.isBlank()) {
            return "Sin contexto principal cargado.";
        }
        int limit = Math.max(200, contextChars);
        return value.length() <= limit ? value : value.substring(0, limit);
    }
}

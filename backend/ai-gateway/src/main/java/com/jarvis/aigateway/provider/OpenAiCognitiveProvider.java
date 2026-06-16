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
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class OpenAiCognitiveProvider implements AiProvider {
    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

    @Value("${jarvis.ai.openai.api-key:}")
    private String apiKey;

    @Value("${jarvis.ai.openai.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    @Value("${jarvis.ai.openai.model:gpt-5-mini}")
    private String configuredModel;

    @Value("${jarvis.ai.openai.max-output-tokens:900}")
    private int maxOutputTokens;

    @Value("${jarvis.ai.timeout-ms:30000}")
    private long timeoutMs;

    @Override
    public String name() {
        return "openai";
    }

    @Override
    public boolean available() {
        return apiKey != null && !apiKey.isBlank();
    }

    @Override
    public boolean configured() {
        return apiKey != null && !apiKey.isBlank();
    }

    @Override
    public String model() {
        return configuredModel;
    }

    @Override
    public Map<String, Object> diagnostics() {
        return Map.of(
            "model", configuredModel,
            "baseUrl", baseUrl,
            "available", available(),
            "message", available()
                ? "OpenAI API key is configured. Runtime quota/billing is validated on chat requests."
                : "OPENAI_API_KEY is not configured."
        );
    }

    @Override
    public AiProviderResponse complete(AiProviderRequest request) {
        if (!available()) {
            throw new IllegalStateException("OpenAI API key is not configured");
        }

        String model = request.model() == null || request.model().isBlank()
            ? configuredModel
            : request.model();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model);
        payload.put("instructions", buildInstructions(request));
        payload.put("input", request.message());
        payload.put("max_output_tokens", maxOutputTokens);

        log.info("Calling OpenAI Responses API - model: {}", model);

        JsonNode response = webClientBuilder
            .baseUrl(baseUrl)
            .defaultHeader("Authorization", "Bearer " + apiKey)
            .defaultHeader("Content-Type", "application/json")
            .build()
            .post()
            .uri("/responses")
            .bodyValue(payload)
            .retrieve()
            .onStatus(
                status -> status.is4xxClientError() || status.is5xxServerError(),
                clientResponse -> clientResponse.bodyToMono(String.class)
                    .defaultIfEmpty("")
                    .flatMap(body -> Mono.error(new IllegalStateException(describeOpenAiError(body))))
            )
            .bodyToMono(JsonNode.class)
            .block(Duration.ofMillis(timeoutMs));

        return AiProviderResponse.builder()
            .provider(name())
            .model(model)
            .content(extractText(response))
            .reasoning("Respuesta generada por OpenAI Responses API.")
            .build();
    }

    private String describeOpenAiError(String body) {
        String detail = body == null || body.isBlank() ? "empty error body" : body;
        if (detail.contains("insufficient_quota")) {
            return "OpenAI insufficient_quota: API key is valid, but the project/account has no available quota or billing credits. Continue with Ollama local or update OpenAI billing. Detail: " + detail;
        }
        if (detail.contains("invalid_api_key")) {
            return "OpenAI invalid_api_key: verify OPENAI_API_KEY in .env. Detail: " + detail;
        }
        if (detail.contains("model_not_found")) {
            return "OpenAI model_not_found: verify OPENAI_MODEL=" + configuredModel + ". Detail: " + detail;
        }
        return "OpenAI API error: " + detail;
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
            Responde en espanol, de forma clara, breve y util.
            Usa el contexto del proyecto para explicar quien eres, que puedes hacer y el estado del sistema.
            Usa conversationHistory para mantener continuidad sin inventar recuerdos.
            Usa toolResults solamente como datos verificados por el backend.
            Si una accion ya fue preparada por herramientas del gateway, mencionala como resultado del sistema, no como suposicion.
            No inventes hardware, endpoints ni capacidades que no aparezcan en el contexto.

            Contexto principal:
            %s

            Contexto operacional JSON:
            %s
            """.formatted(safeText(request.systemPrompt()), contextJson);
    }

    private String extractText(JsonNode response) {
        if (response == null) {
            throw new IllegalStateException("OpenAI returned an empty response");
        }

        JsonNode outputText = response.get("output_text");
        if (outputText != null && outputText.isTextual() && !outputText.asText().isBlank()) {
            return outputText.asText();
        }

        StringBuilder text = new StringBuilder();
        JsonNode output = response.get("output");
        if (output != null && output.isArray()) {
            for (JsonNode item : output) {
                JsonNode content = item.get("content");
                if (content == null || !content.isArray()) {
                    continue;
                }
                for (JsonNode part : content) {
                    JsonNode partText = part.get("text");
                    if (partText != null && partText.isTextual()) {
                        if (text.length() > 0) {
                            text.append("\n");
                        }
                        text.append(partText.asText());
                    }
                }
            }
        }

        if (text.length() == 0) {
            throw new IllegalStateException("OpenAI response did not include text output");
        }

        return text.toString();
    }

    private String safeText(String value) {
        if (value == null || value.isBlank()) {
            return "Sin contexto principal cargado.";
        }
        return value.length() <= 12000 ? value : value.substring(0, 12000);
    }
}

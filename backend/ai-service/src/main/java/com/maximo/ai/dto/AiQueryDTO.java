package com.maximo.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO: AiQueryDTO
 * 
 * Estructura para consultas a modelos de IA
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiQueryDTO {

    @JsonProperty("model")
    private String model; // "gpt-4", "gemini", "llama2", etc

    @JsonProperty("prompt")
    private String prompt;

    @JsonProperty("temperature")
    @Builder.Default
    private Double temperature = 0.7;

    @JsonProperty("max_tokens")
    @Builder.Default
    private Integer maxTokens = 500;

    @JsonProperty("system_prompt")
    private String systemPrompt;

    @JsonProperty("context")
    private String context; // Contexto adicional

    @JsonProperty("response")
    private String response; // Respuesta (solo en response)
}

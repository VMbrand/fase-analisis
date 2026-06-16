package com.jarvis.aigateway.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiChatRequest {
    @NotBlank
    private String message;

    @Builder.Default
    private String sessionId = "default";

    @Builder.Default
    private Long userId = 1L;

    @Builder.Default
    private String inputType = "text";

    @Builder.Default
    private String role = "OPERATOR";

    private String provider;

    private String model;

    private Map<String, Object> metadata;
}

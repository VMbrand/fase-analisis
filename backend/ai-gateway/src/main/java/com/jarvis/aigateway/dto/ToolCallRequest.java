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
public class ToolCallRequest {
    @NotBlank
    private String name;

    private Map<String, Object> arguments;

    @Builder.Default
    private String role = "OPERATOR";

    @Builder.Default
    private boolean confirmed = false;
}

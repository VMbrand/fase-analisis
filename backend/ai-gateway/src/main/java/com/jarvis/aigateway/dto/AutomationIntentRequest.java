package com.jarvis.aigateway.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutomationIntentRequest {
    @NotBlank
    private String intent;

    @Builder.Default
    private Long userId = 1L;

    @Builder.Default
    private String role = "OPERATOR";

    @Builder.Default
    private boolean dryRun = true;
}

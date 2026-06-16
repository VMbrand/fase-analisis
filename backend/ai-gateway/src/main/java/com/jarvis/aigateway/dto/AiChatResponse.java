package com.jarvis.aigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiChatResponse {
    private String response;
    private String provider;
    private String model;
    private List<String> attemptedProviders;
    private List<ToolExecutionResult> actionsTaken;
    private List<AutomationIntentResponse> automationsCreated;
    private Map<String, Object> contextLoaded;
    private boolean memoryUpdated;
    private List<String> suggestions;
}

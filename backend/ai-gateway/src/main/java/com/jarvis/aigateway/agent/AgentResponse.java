package com.jarvis.aigateway.agent;

import com.jarvis.aigateway.dto.ToolExecutionResult;

import java.util.List;

public record AgentResponse(
    String answer,
    String status,
    String provider,
    String model,
    List<ToolExecutionResult> toolExecutions,
    List<String> suggestions,
    String correlationId
) {
}

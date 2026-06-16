package com.jarvis.aigateway.agent;

import java.util.List;

public record AgentRequest(
    String conversationId,
    Long userId,
    String message,
    String deviceId,
    List<String> allowedTools,
    List<AgentConversationMessage> history,
    String correlationId
) {
}

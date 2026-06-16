package com.jarvis.aigateway.agent;

public record AgentConversationMessage(
    String role,
    String content
) {
}

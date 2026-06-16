package com.jarvis.aigateway.conversation;

import java.time.Instant;

public record ConversationMessageResponse(
    String id,
    String conversationId,
    MessageRole role,
    String content,
    MessageStatus status,
    String provider,
    String model,
    Long latencyMs,
    String errorCode,
    Instant createdAt
) {
    static ConversationMessageResponse from(ChatMessage message) {
        return new ConversationMessageResponse(
            message.getId(),
            message.getConversationId(),
            message.getRole(),
            message.getContent(),
            message.getStatus(),
            message.getProvider(),
            message.getModel(),
            message.getLatencyMs(),
            message.getErrorCode(),
            message.getCreatedAt()
        );
    }
}

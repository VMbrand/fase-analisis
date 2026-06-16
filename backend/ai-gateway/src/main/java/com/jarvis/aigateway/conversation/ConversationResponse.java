package com.jarvis.aigateway.conversation;

import java.time.Instant;
import java.util.List;

public record ConversationResponse(
    String id,
    String title,
    ConversationStatus status,
    Instant createdAt,
    Instant updatedAt,
    Instant archivedAt,
    List<ConversationMessageResponse> messages
) {
    static ConversationResponse summary(ChatConversation conversation) {
        return from(conversation, List.of());
    }

    static ConversationResponse from(ChatConversation conversation, List<ChatMessage> messages) {
        return new ConversationResponse(
            conversation.getId(),
            conversation.getTitle(),
            conversation.getStatus(),
            conversation.getCreatedAt(),
            conversation.getUpdatedAt(),
            conversation.getArchivedAt(),
            messages.stream().map(ConversationMessageResponse::from).toList()
        );
    }
}

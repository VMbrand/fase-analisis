package com.jarvis.aigateway.conversation;

public record SendConversationMessageResponse(
    ConversationMessageResponse userMessage,
    ConversationMessageResponse assistantMessage,
    String traceId,
    boolean replayed
) {
}

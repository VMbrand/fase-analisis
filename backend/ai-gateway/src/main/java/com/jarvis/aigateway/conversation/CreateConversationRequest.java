package com.jarvis.aigateway.conversation;

import jakarta.validation.constraints.Size;

public record CreateConversationRequest(
    @Size(max = 160) String title
) {
}

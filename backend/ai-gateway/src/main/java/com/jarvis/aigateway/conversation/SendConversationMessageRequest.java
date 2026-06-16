package com.jarvis.aigateway.conversation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendConversationMessageRequest(
    @NotBlank @Size(max = 8000) String content,
    @NotBlank @Size(max = 100) String idempotencyKey,
    @Size(max = 80) String deviceId
) {
}

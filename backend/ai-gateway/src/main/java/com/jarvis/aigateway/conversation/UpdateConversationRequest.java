package com.jarvis.aigateway.conversation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateConversationRequest(
    @NotBlank @Size(max = 160) String title
) {
}

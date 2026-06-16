package com.jarvis.aigateway.conversation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
public class ConversationController {
    private final ConversationService conversationService;

    @PostMapping
    public ResponseEntity<ConversationResponse> create(
        @RequestHeader(name = "X-User-Id", defaultValue = "1") Long userId,
        @Valid @RequestBody(required = false) CreateConversationRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(conversationService.create(userId, request));
    }

    @GetMapping
    public List<ConversationResponse> list(
        @RequestHeader(name = "X-User-Id", defaultValue = "1") Long userId
    ) {
        return conversationService.list(userId);
    }

    @GetMapping("/{conversationId}")
    public ConversationResponse get(
        @RequestHeader(name = "X-User-Id", defaultValue = "1") Long userId,
        @PathVariable String conversationId
    ) {
        return conversationService.get(userId, conversationId);
    }

    @PatchMapping("/{conversationId}")
    public ConversationResponse update(
        @RequestHeader(name = "X-User-Id", defaultValue = "1") Long userId,
        @PathVariable String conversationId,
        @Valid @RequestBody UpdateConversationRequest request
    ) {
        return conversationService.update(userId, conversationId, request);
    }

    @DeleteMapping("/{conversationId}")
    public ResponseEntity<Void> archive(
        @RequestHeader(name = "X-User-Id", defaultValue = "1") Long userId,
        @PathVariable String conversationId
    ) {
        conversationService.archive(userId, conversationId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{conversationId}/messages")
    public List<ConversationMessageResponse> messages(
        @RequestHeader(name = "X-User-Id", defaultValue = "1") Long userId,
        @PathVariable String conversationId
    ) {
        return conversationService.messages(userId, conversationId);
    }

    @PostMapping("/{conversationId}/messages")
    public SendConversationMessageResponse send(
        @RequestHeader(name = "X-User-Id", defaultValue = "1") Long userId,
        @PathVariable String conversationId,
        @Valid @RequestBody SendConversationMessageRequest request
    ) {
        return conversationService.send(userId, conversationId, request);
    }
}

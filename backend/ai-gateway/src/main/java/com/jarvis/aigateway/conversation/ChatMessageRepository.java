package com.jarvis.aigateway.conversation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {
    List<ChatMessage> findAllByConversationIdOrderByCreatedAtAsc(String conversationId);

    Optional<ChatMessage> findByConversationIdAndIdempotencyKey(String conversationId, String idempotencyKey);
}

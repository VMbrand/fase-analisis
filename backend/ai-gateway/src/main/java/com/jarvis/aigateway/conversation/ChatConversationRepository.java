package com.jarvis.aigateway.conversation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatConversationRepository extends JpaRepository<ChatConversation, String> {
    List<ChatConversation> findAllByUserIdAndArchivedAtIsNullOrderByUpdatedAtDesc(Long userId);

    Optional<ChatConversation> findByIdAndUserId(String id, Long userId);
}

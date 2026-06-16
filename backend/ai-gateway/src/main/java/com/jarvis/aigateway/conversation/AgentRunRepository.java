package com.jarvis.aigateway.conversation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AgentRunRepository extends JpaRepository<AgentRun, String> {
    Optional<AgentRun> findByUserMessageId(String userMessageId);
}

package com.jarvis.aigateway.conversation;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentToolCallRepository extends JpaRepository<AgentToolCall, String> {
}

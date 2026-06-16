package com.jarvis.aigateway.conversation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "agent_runs", indexes = {
    @Index(name = "idx_agent_runs_conversation_created", columnList = "conversation_id,created_at"),
    @Index(name = "idx_agent_runs_user_message", columnList = "user_message_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentRun {
    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "conversation_id", nullable = false, length = 36)
    private String conversationId;

    @Column(name = "user_message_id", nullable = false, length = 36)
    private String userMessageId;

    @Column(name = "assistant_message_id", length = 36)
    private String assistantMessageId;

    @Column(length = 40)
    private String provider;

    @Column(length = 120)
    private String model;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AgentRunStatus status;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "trace_id", nullable = false, length = 64)
    private String traceId;

    @Column(name = "error_code", length = 80)
    private String errorCode;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @PrePersist
    void onCreate() {
        createdAt = createdAt == null ? Instant.now() : createdAt;
        status = status == null ? AgentRunStatus.RUNNING : status;
    }
}

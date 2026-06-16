-- =============================================================================
-- COGNITARIA - Durable chat conversations
-- =============================================================================

USE maximo_db;

CREATE TABLE IF NOT EXISTS chat_conversations (
    id VARCHAR(36) PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    archived_at TIMESTAMP(6) NULL,

    CONSTRAINT fk_chat_conversations_user
        FOREIGN KEY (user_id) REFERENCES users(userId),
    INDEX idx_chat_conversations_user_updated (user_id, updated_at),
    INDEX idx_chat_conversations_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS chat_messages (
    id VARCHAR(36) PRIMARY KEY,
    conversation_id VARCHAR(36) NOT NULL,
    role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    provider VARCHAR(40),
    model VARCHAR(120),
    latency_ms BIGINT,
    error_code VARCHAR(80),
    idempotency_key VARCHAR(100),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_chat_messages_conversation
        FOREIGN KEY (conversation_id) REFERENCES chat_conversations(id),
    UNIQUE KEY uk_chat_messages_conversation_idempotency (conversation_id, idempotency_key),
    INDEX idx_chat_messages_conversation_created (conversation_id, created_at),
    INDEX idx_chat_messages_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS agent_runs (
    id VARCHAR(36) PRIMARY KEY,
    conversation_id VARCHAR(36) NOT NULL,
    user_message_id VARCHAR(36) NOT NULL,
    assistant_message_id VARCHAR(36),
    provider VARCHAR(40),
    model VARCHAR(120),
    status VARCHAR(20) NOT NULL,
    duration_ms BIGINT,
    trace_id VARCHAR(64) NOT NULL,
    error_code VARCHAR(80),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    completed_at TIMESTAMP(6) NULL,

    CONSTRAINT fk_agent_runs_conversation
        FOREIGN KEY (conversation_id) REFERENCES chat_conversations(id),
    CONSTRAINT fk_agent_runs_user_message
        FOREIGN KEY (user_message_id) REFERENCES chat_messages(id),
    CONSTRAINT fk_agent_runs_assistant_message
        FOREIGN KEY (assistant_message_id) REFERENCES chat_messages(id),
    UNIQUE KEY uk_agent_runs_user_message (user_message_id),
    UNIQUE KEY uk_agent_runs_trace_id (trace_id),
    INDEX idx_agent_runs_conversation_created (conversation_id, created_at),
    INDEX idx_agent_runs_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS agent_tool_calls (
    id VARCHAR(36) PRIMARY KEY,
    agent_run_id VARCHAR(36) NOT NULL,
    tool_name VARCHAR(120) NOT NULL,
    request_payload JSON,
    response_payload JSON,
    status VARCHAR(30) NOT NULL,
    duration_ms BIGINT,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_agent_tool_calls_run
        FOREIGN KEY (agent_run_id) REFERENCES agent_runs(id),
    INDEX idx_agent_tool_calls_run_created (agent_run_id, created_at),
    INDEX idx_agent_tool_calls_tool_created (tool_name, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS chat_feedback (
    id VARCHAR(36) PRIMARY KEY,
    message_id VARCHAR(36) NOT NULL,
    user_id BIGINT NOT NULL,
    rating SMALLINT NOT NULL,
    reason VARCHAR(500),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT fk_chat_feedback_message
        FOREIGN KEY (message_id) REFERENCES chat_messages(id),
    CONSTRAINT fk_chat_feedback_user
        FOREIGN KEY (user_id) REFERENCES users(userId),
    CONSTRAINT chk_chat_feedback_rating CHECK (rating BETWEEN -1 AND 1),
    UNIQUE KEY uk_chat_feedback_message_user (message_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

COMMIT;

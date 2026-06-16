-- =============================================================================
-- JARVIS MVP#2 - AI Cognitive Layer Schema
-- =============================================================================

USE maximo_db;

CREATE TABLE IF NOT EXISTS ai_memory_long_term (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    memoryId VARCHAR(64) UNIQUE NOT NULL,
    sessionId VARCHAR(64),
    userId BIGINT NOT NULL,
    memoryType ENUM('DECISION', 'INSIGHT', 'PATTERN', 'LEARNING', 'FAILURE') NOT NULL,
    category VARCHAR(100),
    priority ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    content JSON NOT NULL,
    context JSON,
    reasoning TEXT,
    outcome VARCHAR(50),
    effectivenessScore FLOAT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    accessedAt TIMESTAMP NULL,
    expiresAt TIMESTAMP NULL,
    relatedMemoryIds JSON,

    INDEX idx_user_type (userId, memoryType),
    INDEX idx_category (category),
    INDEX idx_created (createdAt),
    INDEX idx_priority (priority),
    INDEX idx_effectiveness (effectivenessScore DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ai_decisions (
    decisionId VARCHAR(64) PRIMARY KEY,
    sessionId VARCHAR(64),
    userId BIGINT NOT NULL,
    inputType VARCHAR(30) NOT NULL,
    intent TEXT,
    reasoning TEXT,
    riskLevel ENUM('LOW', 'MEDIUM', 'HIGH', 'BLOCKED') DEFAULT 'LOW',
    status ENUM('PROPOSED', 'APPROVED', 'EXECUTED', 'REJECTED', 'FAILED') DEFAULT 'PROPOSED',
    proposedActions JSON,
    executedActions JSON,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    executedAt TIMESTAMP NULL,

    INDEX idx_user_created (userId, createdAt),
    INDEX idx_status (status),
    INDEX idx_risk (riskLevel)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ai_tool_audit_log (
    auditId BIGINT PRIMARY KEY AUTO_INCREMENT,
    decisionId VARCHAR(64),
    userId BIGINT,
    toolName VARCHAR(100) NOT NULL,
    arguments JSON,
    permissionResult ENUM('ALLOWED', 'DENIED', 'CONFIRMATION_REQUIRED') NOT NULL,
    result JSON,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_tool_created (toolName, createdAt),
    INDEX idx_user_created (userId, createdAt),
    INDEX idx_decision (decisionId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ai_context_snapshots (
    snapshotId BIGINT PRIMARY KEY AUTO_INCREMENT,
    source VARCHAR(100) NOT NULL,
    contentHash VARCHAR(128) NOT NULL,
    content JSON NOT NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_source_created (source, createdAt),
    UNIQUE KEY uk_source_hash (source, contentHash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

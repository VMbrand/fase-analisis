-- =============================================================================
-- COGNITARIA LEARNING ENGINE (CLE)
-- MySQL 8.0+
--
-- Physical table names use cle_* because the legacy schema already owns
-- learning_observations, ml_datasets and ml_features with incompatible shapes.
-- =============================================================================

USE maximo_db;

CREATE TABLE IF NOT EXISTS cle_learning_observations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    source_type VARCHAR(40) NOT NULL,
    source_id VARCHAR(160) NOT NULL,
    category VARCHAR(120) NOT NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT NOT NULL,
    confidence_level VARCHAR(20) NOT NULL,
    impact_level VARCHAR(20) NOT NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'CAPTURED',
    created_at TIMESTAMP(6) NOT NULL,
    validated_at TIMESTAMP(6) NULL,
    validated_by VARCHAR(160) NULL,
    INDEX idx_cle_observation_source_type (source_type),
    INDEX idx_cle_observation_source_id (source_id),
    INDEX idx_cle_observation_category (category),
    INDEX idx_cle_observation_status (status),
    INDEX idx_cle_observation_created_at (created_at),
    INDEX idx_cle_observation_confidence (confidence_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cle_learning_sources (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type VARCHAR(40) NOT NULL,
    reference_id VARCHAR(160) NOT NULL,
    origin_service VARCHAR(120) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    INDEX idx_cle_source_type (type),
    INDEX idx_cle_source_reference (reference_id),
    INDEX idx_cle_source_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cle_insights (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(180) NOT NULL,
    description TEXT NOT NULL,
    evidence TEXT NOT NULL,
    confidence_level VARCHAR(20) NOT NULL,
    related_domain VARCHAR(120) NOT NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'REVIEW_PENDING',
    created_at TIMESTAMP(6) NOT NULL,
    INDEX idx_cle_insight_status (status),
    INDEX idx_cle_insight_created_at (created_at),
    INDEX idx_cle_insight_confidence (confidence_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cle_decision_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    decision TEXT NOT NULL,
    reason TEXT NOT NULL,
    evidence TEXT NOT NULL,
    expected_impact VARCHAR(1000),
    result TEXT,
    created_at TIMESTAMP(6) NOT NULL,
    reviewed_at TIMESTAMP(6) NULL,
    INDEX idx_cle_decision_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cle_feedback_entries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NULL,
    pilot_id BIGINT NULL,
    source VARCHAR(120) NOT NULL,
    message TEXT NOT NULL,
    sentiment VARCHAR(40) NOT NULL DEFAULT 'UNCLASSIFIED',
    category VARCHAR(120) NOT NULL,
    intensity INT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    INDEX idx_cle_feedback_customer_id (customer_id),
    INDEX idx_cle_feedback_pilot_id (pilot_id),
    INDEX idx_cle_feedback_category (category),
    INDEX idx_cle_feedback_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cle_pattern_candidates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    pattern_type VARCHAR(120) NOT NULL,
    description VARCHAR(500) NOT NULL,
    evidence_count BIGINT NOT NULL,
    confidence_score DECIMAL(6,5) NOT NULL,
    first_detected_at TIMESTAMP(6) NOT NULL,
    last_detected_at TIMESTAMP(6) NOT NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'REVIEW_PENDING',
    UNIQUE KEY uk_cle_pattern_identity (pattern_type, description),
    INDEX idx_cle_pattern_status (status),
    INDEX idx_cle_pattern_last_detected (last_detected_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cle_recommendation_candidates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(180) NOT NULL,
    description TEXT NOT NULL,
    recommendation_type VARCHAR(120) NOT NULL,
    reason TEXT NOT NULL,
    evidence TEXT NOT NULL,
    risk_level VARCHAR(20) NOT NULL,
    requires_human_approval BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(40) NOT NULL DEFAULT 'PENDING_REVIEW',
    created_at TIMESTAMP(6) NOT NULL,
    reviewed_at TIMESTAMP(6) NULL,
    reviewed_by VARCHAR(160) NULL,
    INDEX idx_cle_recommendation_status (status),
    INDEX idx_cle_recommendation_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cle_dataset_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    dataset_type VARCHAR(120) NOT NULL,
    source VARCHAR(500) NOT NULL,
    anonymized BOOLEAN NOT NULL DEFAULT FALSE,
    version VARCHAR(80) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    UNIQUE KEY uk_cle_dataset_type_version (dataset_type, version),
    INDEX idx_cle_dataset_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cle_feature_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    feature_name VARCHAR(180) NOT NULL,
    feature_type VARCHAR(80) NOT NULL,
    value TEXT NOT NULL,
    source_id VARCHAR(160) NOT NULL,
    calculated_at TIMESTAMP(6) NOT NULL,
    INDEX idx_cle_feature_source_id (source_id),
    INDEX idx_cle_feature_calculated_at (calculated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cle_model_experiments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    model_name VARCHAR(180) NOT NULL,
    objective TEXT NOT NULL,
    dataset_version VARCHAR(80) NOT NULL,
    metrics TEXT,
    result TEXT,
    status VARCHAR(40) NOT NULL DEFAULT 'PLANNED',
    created_at TIMESTAMP(6) NOT NULL,
    INDEX idx_cle_experiment_status (status),
    INDEX idx_cle_experiment_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

COMMIT;

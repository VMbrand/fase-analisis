-- =============================================================================
-- COGNITARIA / MAXIMO CORE - Core Foundation Schema
-- MySQL 8.0+
--
-- Non destructive extension for the new cognitaria-core-service foundation.
-- Tables use the core_* prefix to avoid collisions with existing MVP tables.
-- =============================================================================

USE maximo_db;

CREATE TABLE IF NOT EXISTS core_potential_customers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(180) NOT NULL,
    contact_name VARCHAR(120),
    email VARCHAR(180),
    phone VARCHAR(80),
    segment VARCHAR(120),
    city VARCHAR(120),
    status VARCHAR(40) NOT NULL DEFAULT 'DISCOVERY',
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_customers_status (status),
    INDEX idx_core_customers_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_interviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    interviewer VARCHAR(120),
    channel VARCHAR(120),
    interview_date DATE,
    segment VARCHAR(160) NOT NULL,
    problem_summary TEXT NOT NULL,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_interviews_customer_id (customer_id),
    INDEX idx_core_interviews_created_at (created_at),
    CONSTRAINT fk_core_interviews_customer FOREIGN KEY (customer_id) REFERENCES core_potential_customers(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_pain_points (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    interview_id BIGINT,
    category VARCHAR(120) NOT NULL,
    description TEXT NOT NULL,
    severity VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_pain_customer_id (customer_id),
    INDEX idx_core_pain_created_at (created_at),
    CONSTRAINT fk_core_pain_customer FOREIGN KEY (customer_id) REFERENCES core_potential_customers(id),
    CONSTRAINT fk_core_pain_interview FOREIGN KEY (interview_id) REFERENCES core_interviews(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_opportunities (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT,
    estimated_value DECIMAL(14,2),
    status VARCHAR(40) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_opportunities_customer_id (customer_id),
    INDEX idx_core_opportunities_created_at (created_at),
    CONSTRAINT fk_core_opportunities_customer FOREIGN KEY (customer_id) REFERENCES core_potential_customers(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_letters_of_intent (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    scope_summary TEXT,
    estimated_value DECIMAL(14,2),
    evidence_uri VARCHAR(500),
    status VARCHAR(40) NOT NULL DEFAULT 'DRAFT',
    signed_at DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_letters_customer_id (customer_id),
    INDEX idx_core_letters_created_at (created_at),
    CONSTRAINT fk_core_letters_customer FOREIGN KEY (customer_id) REFERENCES core_potential_customers(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_pilots (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    vertical VARCHAR(120) NOT NULL,
    objective TEXT NOT NULL,
    success_criteria TEXT,
    start_date DATE,
    end_date DATE,
    status VARCHAR(40) NOT NULL DEFAULT 'PLANNED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_pilots_customer_id (customer_id),
    INDEX idx_core_pilots_created_at (created_at),
    CONSTRAINT fk_core_pilots_customer FOREIGN KEY (customer_id) REFERENCES core_potential_customers(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_pilot_metrics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    pilot_id BIGINT NOT NULL,
    metric_name VARCHAR(120) NOT NULL,
    metric_value DECIMAL(14,4) NOT NULL,
    metric_unit VARCHAR(40),
    measured_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_metrics_pilot_id (pilot_id),
    INDEX idx_core_metrics_created_at (created_at),
    CONSTRAINT fk_core_metrics_pilot FOREIGN KEY (pilot_id) REFERENCES core_pilots(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_validation_evidence (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT,
    pilot_id BIGINT,
    evidence_type VARCHAR(80) NOT NULL,
    title VARCHAR(180) NOT NULL,
    uri VARCHAR(500),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_evidence_customer_id (customer_id),
    INDEX idx_core_evidence_pilot_id (pilot_id),
    INDEX idx_core_evidence_created_at (created_at),
    CONSTRAINT fk_core_evidence_customer FOREIGN KEY (customer_id) REFERENCES core_potential_customers(id),
    CONSTRAINT fk_core_evidence_pilot FOREIGN KEY (pilot_id) REFERENCES core_pilots(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_devices (
    device_id VARCHAR(80) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    device_type VARCHAR(80) NOT NULL,
    location VARCHAR(160),
    status VARCHAR(40) NOT NULL DEFAULT 'BOOT',
    firmware_version VARCHAR(60),
    last_seen_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_devices_status (status),
    INDEX idx_core_devices_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_device_configurations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    device_id VARCHAR(80) NOT NULL,
    config_json TEXT NOT NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_config_device_id (device_id),
    CONSTRAINT fk_core_config_device FOREIGN KEY (device_id) REFERENCES core_devices(device_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_device_health (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    device_id VARCHAR(80) NOT NULL,
    battery_level INT,
    wifi_rssi INT,
    free_heap BIGINT,
    uptime_ms BIGINT,
    status VARCHAR(40) NOT NULL DEFAULT 'OK',
    details_json TEXT,
    checked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_health_device_id (device_id),
    INDEX idx_core_health_created_at (created_at),
    CONSTRAINT fk_core_health_device FOREIGN KEY (device_id) REFERENCES core_devices(device_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_device_firmware (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    device_id VARCHAR(80),
    version VARCHAR(80) NOT NULL,
    artifact_uri VARCHAR(500),
    status VARCHAR(40) NOT NULL DEFAULT 'REGISTERED',
    release_notes TEXT,
    active BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_core_firmware_version (version),
    INDEX idx_core_firmware_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_device_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    device_id VARCHAR(80) NOT NULL,
    event_type VARCHAR(120) NOT NULL,
    payload TEXT NOT NULL,
    numeric_value DOUBLE,
    source VARCHAR(40) NOT NULL DEFAULT 'ESP32',
    category VARCHAR(40) NOT NULL DEFAULT 'SENSOR',
    metadata_json TEXT,
    occurred_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_events_device_id (device_id),
    INDEX idx_core_events_event_type (event_type),
    INDEX idx_core_events_created_at (created_at),
    INDEX idx_core_events_device_time (device_id, occurred_at),
    CONSTRAINT fk_core_events_device FOREIGN KEY (device_id) REFERENCES core_devices(device_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_learning_observations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(60) NOT NULL,
    title VARCHAR(180) NOT NULL,
    content TEXT NOT NULL,
    source VARCHAR(120),
    confidence DOUBLE DEFAULT 0.5,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_observations_category (category),
    INDEX idx_core_observations_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_decision_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(180) NOT NULL,
    decision TEXT NOT NULL,
    rationale TEXT,
    status VARCHAR(40) DEFAULT 'PROPOSED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_decisions_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_insights (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(60) NOT NULL DEFAULT 'OTHER',
    title VARCHAR(180) NOT NULL,
    summary TEXT NOT NULL,
    recommended_action TEXT,
    impact VARCHAR(40) NOT NULL DEFAULT 'MEDIUM',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_insights_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS core_lessons_learned (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(60) NOT NULL DEFAULT 'OTHER',
    title VARCHAR(180) NOT NULL,
    lesson TEXT NOT NULL,
    source VARCHAR(120),
    next_step TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_core_lessons_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

COMMIT;

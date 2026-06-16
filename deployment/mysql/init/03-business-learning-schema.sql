-- =============================================================================
-- COGNITARIA / MAXIMO CORE - Business, Evidence and Learning Schema
-- MySQL 8.0+
--
-- Execution order:
-- 1. schema.sql
-- 2. 02-ai-mvp2-schema.sql
-- 3. 03-business-learning-schema.sql
--
-- This file extends the current MVP without destructive changes. It assumes
-- that core tables users and devices already exist.
-- =============================================================================

USE maximo_db;

-- =============================================================================
-- 1. ORGANIZATIONS - Clientes, hogares, talleres, consultorios y uso interno
-- =============================================================================

CREATE TABLE IF NOT EXISTS organizations (
    organizationId BIGINT PRIMARY KEY AUTO_INCREMENT,
    organizationType ENUM('HOME', 'WORKSHOP', 'CLINIC', 'SME', 'INTERNAL') NOT NULL,
    name VARCHAR(255) NOT NULL,
    legalName VARCHAR(255),
    taxId VARCHAR(80),
    city VARCHAR(120),
    region VARCHAR(120),
    country VARCHAR(80) DEFAULT 'CO',
    industry VARCHAR(120),
    status ENUM('prospect', 'pilot', 'active', 'inactive', 'rejected') DEFAULT 'prospect',
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'CONFIDENTIAL',
    dataClassificationNotes TEXT,
    anonymizationKey VARCHAR(128),
    metadata JSON,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    UNIQUE KEY uk_organizations_anonymizationKey (anonymizationKey),
    INDEX idx_org_type_status (organizationType, status),
    INDEX idx_city (city),
    INDEX idx_privacyLevel (privacyLevel),
    INDEX idx_createdAt (createdAt),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS customer_contacts (
    contactId BIGINT PRIMARY KEY AUTO_INCREMENT,
    organizationId BIGINT NOT NULL,
    fullName VARCHAR(255) NOT NULL,
    role VARCHAR(120),
    email VARCHAR(255),
    phone VARCHAR(80),
    preferredChannel ENUM('email', 'phone', 'whatsapp', 'in_person') DEFAULT 'whatsapp',
    consentToContact BOOLEAN DEFAULT FALSE,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'CONFIDENTIAL',
    anonymizationKey VARCHAR(128),
    notes TEXT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (organizationId) REFERENCES organizations(organizationId) ON DELETE CASCADE,
    UNIQUE KEY uk_contacts_anonymizationKey (anonymizationKey),
    INDEX idx_org_contact (organizationId),
    INDEX idx_email (email),
    INDEX idx_privacyLevel (privacyLevel),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS data_consents (
    consentId BIGINT PRIMARY KEY AUTO_INCREMENT,
    organizationId BIGINT NOT NULL,
    contactId BIGINT,
    consentType ENUM('CONTACT', 'PILOT', 'IOT_EVENTS', 'AI_PROCESSING', 'ANONYMIZED_LEARNING') NOT NULL,
    granted BOOLEAN NOT NULL DEFAULT FALSE,
    purpose TEXT NOT NULL,
    dataScope JSON,
    evidenceUri VARCHAR(500),
    grantedAt TIMESTAMP NULL,
    revokedAt TIMESTAMP NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (organizationId) REFERENCES organizations(organizationId) ON DELETE CASCADE,
    FOREIGN KEY (contactId) REFERENCES customer_contacts(contactId) ON DELETE SET NULL,
    INDEX idx_org_consent (organizationId, consentType),
    INDEX idx_contact_consent (contactId, consentType),
    INDEX idx_granted (granted),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 2. MARKET VALIDATION - Entrevistas, pilotos y dolores del cliente
-- =============================================================================

CREATE TABLE IF NOT EXISTS customer_interviews (
    interviewId BIGINT PRIMARY KEY AUTO_INCREMENT,
    organizationId BIGINT NOT NULL,
    contactId BIGINT,
    segment ENUM('HOME', 'TALLER', 'CARE', 'BUSINESS') NOT NULL,
    problemSummary TEXT NOT NULL,
    currentWorkflow TEXT,
    desiredOutcome TEXT,
    willingnessToPay DECIMAL(12,2),
    currency CHAR(3) DEFAULT 'COP',
    privacyConcerns TEXT,
    rawNotes TEXT,
    sanitizedNotes TEXT,
    interviewer VARCHAR(255),
    interviewDate DATE,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'CONFIDENTIAL',
    usableForAnonymizedLearning BOOLEAN DEFAULT FALSE,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (organizationId) REFERENCES organizations(organizationId) ON DELETE CASCADE,
    FOREIGN KEY (contactId) REFERENCES customer_contacts(contactId) ON DELETE SET NULL,
    INDEX idx_segment_date (segment, interviewDate),
    INDEX idx_org_interview (organizationId),
    INDEX idx_contact_interview (contactId),
    INDEX idx_privacy_learning (privacyLevel, usableForAnonymizedLearning),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pain_points (
    painPointId BIGINT PRIMARY KEY AUTO_INCREMENT,
    organizationId BIGINT NOT NULL,
    interviewId BIGINT,
    category VARCHAR(120) NOT NULL,
    description TEXT NOT NULL,
    sanitizedDescription TEXT,
    severity ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    frequency ENUM('RARE', 'OCCASIONAL', 'FREQUENT', 'DAILY') DEFAULT 'OCCASIONAL',
    monetizable BOOLEAN DEFAULT FALSE,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'CONFIDENTIAL',
    usableForAnonymizedLearning BOOLEAN DEFAULT FALSE,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (organizationId) REFERENCES organizations(organizationId) ON DELETE CASCADE,
    FOREIGN KEY (interviewId) REFERENCES customer_interviews(interviewId) ON DELETE SET NULL,
    INDEX idx_category_severity (category, severity),
    INDEX idx_org_pain (organizationId),
    INDEX idx_learning (usableForAnonymizedLearning),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pilot_projects (
    pilotId BIGINT PRIMARY KEY AUTO_INCREMENT,
    organizationId BIGINT NOT NULL,
    vertical ENUM('HOME', 'TALLER', 'CARE', 'BUSINESS') NOT NULL,
    objective TEXT NOT NULL,
    successCriteria JSON NOT NULL,
    installedDeviceId VARCHAR(32),
    localServerType VARCHAR(120),
    status ENUM('planned', 'active', 'completed', 'paused', 'cancelled') DEFAULT 'planned',
    startDate DATE,
    endDate DATE,
    resultSummary TEXT,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'CONFIDENTIAL',
    usableForAnonymizedLearning BOOLEAN DEFAULT FALSE,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (organizationId) REFERENCES organizations(organizationId) ON DELETE CASCADE,
    FOREIGN KEY (installedDeviceId) REFERENCES devices(deviceId) ON DELETE SET NULL,
    INDEX idx_vertical_status (vertical, status),
    INDEX idx_org_pilot (organizationId),
    INDEX idx_installedDeviceId (installedDeviceId),
    INDEX idx_startDate (startDate),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pilot_metrics (
    metricId BIGINT PRIMARY KEY AUTO_INCREMENT,
    pilotId BIGINT NOT NULL,
    metricName VARCHAR(120) NOT NULL,
    metricValue DECIMAL(14,4),
    metricUnit VARCHAR(50),
    evidence JSON,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    measuredAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (pilotId) REFERENCES pilot_projects(pilotId) ON DELETE CASCADE,
    INDEX idx_pilot_metric (pilotId, metricName),
    INDEX idx_measuredAt (measuredAt),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 3. PROJECT EVIDENCE AND KNOWLEDGE - Soporte documental y aprendizaje interno
-- =============================================================================

CREATE TABLE IF NOT EXISTS project_evidence (
    evidenceId BIGINT PRIMARY KEY AUTO_INCREMENT,
    evidenceType ENUM('PHOTO', 'VIDEO', 'QUOTE', 'DOCUMENT', 'DEMO_LOG', 'ARCHITECTURE', 'CONTRACT', 'LETTER_OF_INTENT') NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    relatedEntityType VARCHAR(80),
    relatedEntityId VARCHAR(120),
    uri VARCHAR(500),
    checksum VARCHAR(128),
    status ENUM('draft', 'validated', 'submitted', 'archived') DEFAULT 'draft',
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    INDEX idx_evidence_type_status (evidenceType, status),
    INDEX idx_related (relatedEntityType, relatedEntityId),
    INDEX idx_privacyLevel (privacyLevel),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS knowledge_items (
    knowledgeId BIGINT PRIMARY KEY AUTO_INCREMENT,
    knowledgeType ENUM('TECHNICAL_DECISION', 'BUSINESS_LEARNING', 'CUSTOMER_PATTERN', 'SECURITY_RULE', 'INSTALLATION_NOTE', 'FAILURE_LESSON') NOT NULL,
    title VARCHAR(255) NOT NULL,
    content JSON NOT NULL,
    tags JSON,
    source VARCHAR(120),
    confidence DECIMAL(5,4) DEFAULT 0.5000,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    usableForAnonymizedLearning BOOLEAN DEFAULT FALSE,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    INDEX idx_knowledge_type (knowledgeType),
    INDEX idx_source (source),
    INDEX idx_confidence (confidence),
    INDEX idx_privacy_learning (privacyLevel, usableForAnonymizedLearning),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS incident_reports (
    incidentId BIGINT PRIMARY KEY AUTO_INCREMENT,
    organizationId BIGINT,
    deviceId VARCHAR(32),
    severity ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    rootCause TEXT,
    resolution TEXT,
    status ENUM('open', 'investigating', 'resolved', 'closed') DEFAULT 'open',
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    usableForAnonymizedLearning BOOLEAN DEFAULT FALSE,
    reportedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolvedAt TIMESTAMP NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (organizationId) REFERENCES organizations(organizationId) ON DELETE SET NULL,
    FOREIGN KEY (deviceId) REFERENCES devices(deviceId) ON DELETE SET NULL,
    INDEX idx_incident_status (status),
    INDEX idx_severity (severity),
    INDEX idx_device (deviceId),
    INDEX idx_org_incident (organizationId),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 4. FEEDBACK AND LEARNING - Preparacion para analitica y Machine Learning
-- =============================================================================

CREATE TABLE IF NOT EXISTS feedback_events (
    feedbackId BIGINT PRIMARY KEY AUTO_INCREMENT,
    organizationId BIGINT,
    userId BIGINT,
    sourceType ENUM('DASHBOARD', 'DEVICE', 'SUPPORT', 'INTERVIEW', 'AI_SUGGESTION', 'PILOT') NOT NULL,
    sourceEntityType VARCHAR(80),
    sourceEntityId VARCHAR(120),
    rating TINYINT,
    comment TEXT,
    sanitizedComment TEXT,
    actionTaken TEXT,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    usableForAnonymizedLearning BOOLEAN DEFAULT FALSE,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (organizationId) REFERENCES organizations(organizationId) ON DELETE SET NULL,
    FOREIGN KEY (userId) REFERENCES users(userId) ON DELETE SET NULL,
    INDEX idx_feedback_source (sourceType),
    INDEX idx_org_feedback (organizationId),
    INDEX idx_user_feedback (userId),
    INDEX idx_createdAt (createdAt),
    INDEX idx_learning (usableForAnonymizedLearning),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS learning_observations (
    observationId BIGINT PRIMARY KEY AUTO_INCREMENT,
    organizationId BIGINT,
    sourceEntityType VARCHAR(80) NOT NULL,
    sourceEntityId VARCHAR(120) NOT NULL,
    observationType ENUM('PATTERN', 'FAILURE', 'REQUEST', 'PREFERENCE', 'RISK', 'OPPORTUNITY') NOT NULL,
    content JSON NOT NULL,
    sanitizedContent JSON,
    confidence DECIMAL(5,4) DEFAULT 0.5000,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    usableForAnonymizedLearning BOOLEAN DEFAULT FALSE,
    reviewed BOOLEAN DEFAULT FALSE,
    reviewedByUserId BIGINT,
    reviewedAt TIMESTAMP NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (organizationId) REFERENCES organizations(organizationId) ON DELETE SET NULL,
    FOREIGN KEY (reviewedByUserId) REFERENCES users(userId) ON DELETE SET NULL,
    INDEX idx_observation_type (observationType),
    INDEX idx_source_entity (sourceEntityType, sourceEntityId),
    INDEX idx_reviewed (reviewed),
    INDEX idx_privacy_learning (privacyLevel, usableForAnonymizedLearning),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ml_datasets (
    datasetId BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(180) NOT NULL,
    purpose TEXT NOT NULL,
    sourceTables JSON NOT NULL,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    anonymizationStatus ENUM('NOT_REQUIRED', 'PENDING', 'ANONYMIZED', 'BLOCKED') DEFAULT 'PENDING',
    anonymizationMethod VARCHAR(180),
    version VARCHAR(50) NOT NULL,
    rowCount BIGINT,
    schemaHash VARCHAR(128),
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    UNIQUE KEY uk_dataset_version (name, version),
    INDEX idx_anonymization (anonymizationStatus),
    INDEX idx_privacyLevel (privacyLevel),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ml_features (
    featureId BIGINT PRIMARY KEY AUTO_INCREMENT,
    datasetId BIGINT,
    featureName VARCHAR(180) NOT NULL,
    featureType ENUM('NUMERIC', 'CATEGORICAL', 'TEXT', 'BOOLEAN', 'TIMESTAMP', 'JSON') NOT NULL,
    description TEXT,
    calculationLogic TEXT,
    sourcePrivacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (datasetId) REFERENCES ml_datasets(datasetId) ON DELETE SET NULL,
    INDEX idx_dataset_feature (datasetId, featureName),
    INDEX idx_feature_name (featureName),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS model_registry (
    modelId BIGINT PRIMARY KEY AUTO_INCREMENT,
    modelName VARCHAR(180) NOT NULL,
    modelType ENUM('RULE_BASED', 'CLASSIFIER', 'REGRESSOR', 'RECOMMENDER', 'LLM_TOOL_AGENT') NOT NULL,
    provider ENUM('LOCAL', 'OPENAI', 'GEMINI', 'OLLAMA', 'DEEPSEEK', 'LLAMA', 'QWEN', 'OTHER') DEFAULT 'LOCAL',
    version VARCHAR(50) NOT NULL,
    datasetId BIGINT,
    status ENUM('planned', 'training', 'testing', 'approved', 'retired') DEFAULT 'planned',
    riskLevel ENUM('LOW', 'MEDIUM', 'HIGH', 'BLOCKED') DEFAULT 'LOW',
    approvedByUserId BIGINT,
    approvedAt TIMESTAMP NULL,
    notes TEXT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (datasetId) REFERENCES ml_datasets(datasetId) ON DELETE SET NULL,
    FOREIGN KEY (approvedByUserId) REFERENCES users(userId) ON DELETE SET NULL,
    UNIQUE KEY uk_model_version (modelName, version),
    INDEX idx_model_status (status),
    INDEX idx_provider (provider),
    INDEX idx_riskLevel (riskLevel),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS model_evaluations (
    evaluationId BIGINT PRIMARY KEY AUTO_INCREMENT,
    modelId BIGINT NOT NULL,
    metricName VARCHAR(120) NOT NULL,
    metricValue DECIMAL(14,6),
    evaluationContext JSON,
    approvedForUse BOOLEAN DEFAULT FALSE,
    evaluatedByUserId BIGINT,
    evaluatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (modelId) REFERENCES model_registry(modelId) ON DELETE CASCADE,
    FOREIGN KEY (evaluatedByUserId) REFERENCES users(userId) ON DELETE SET NULL,
    INDEX idx_model_metric (modelId, metricName),
    INDEX idx_approved (approvedForUse),
    INDEX idx_evaluatedAt (evaluatedAt),
    INDEX idx_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 5. PRESENTATION READ MODEL - Metricas utiles para Fondo Emprender
-- =============================================================================

CREATE OR REPLACE VIEW fondo_emprender_metrics_view AS
SELECT
    (SELECT COUNT(*) FROM organizations WHERE deletedAt IS NULL) AS totalOrganizations,
    (SELECT COUNT(*) FROM organizations WHERE status = 'prospect' AND deletedAt IS NULL) AS prospectOrganizations,
    (SELECT COUNT(*) FROM pilot_projects WHERE status IN ('planned', 'active') AND deletedAt IS NULL) AS activeOrPlannedPilots,
    (SELECT COUNT(*) FROM customer_interviews WHERE deletedAt IS NULL) AS totalInterviews,
    (SELECT COUNT(*) FROM project_evidence WHERE status IN ('validated', 'submitted') AND deletedAt IS NULL) AS validatedEvidenceItems,
    (SELECT COUNT(*) FROM devices WHERE deletedAt IS NULL) AS registeredDevices,
    (SELECT COUNT(*) FROM feedback_events WHERE deletedAt IS NULL) AS feedbackItems,
    (SELECT COUNT(*) FROM ml_datasets WHERE anonymizationStatus = 'ANONYMIZED' AND deletedAt IS NULL) AS anonymizedDatasets;

-- =============================================================================
-- FIN BUSINESS LEARNING SCHEMA
-- =============================================================================

COMMIT;

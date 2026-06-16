-- =============================================================================
-- COGNITARIA / MAXIMO CORE - Feature Store Schema
-- MySQL 8.0+
--
-- Execution order:
-- 1. schema.sql
-- 2. 02-ai-mvp2-schema.sql
-- 3. 03-business-learning-schema.sql
-- 4. 04-feature-store-schema.sql
--
-- This file prepares data for future supervised Machine Learning models.
-- It does not define, train or approve models.
-- =============================================================================

USE maximo_db;

-- =============================================================================
-- 1. FEATURE CATEGORIES AND DEFINITIONS
-- =============================================================================

CREATE TABLE IF NOT EXISTS fs_feature_categories (
    categoryId BIGINT PRIMARY KEY AUTO_INCREMENT,
    categoryCode ENUM('OPERATIONAL', 'COMMERCIAL', 'BEHAVIORAL', 'IOT', 'AUTOMATION') NOT NULL,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    ownerRole VARCHAR(120),
    status ENUM('active', 'retired') DEFAULT 'active',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    UNIQUE KEY uk_fs_feature_categories_code (categoryCode),
    INDEX idx_fs_feature_categories_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS fs_feature_definitions (
    featureId BIGINT PRIMARY KEY AUTO_INCREMENT,
    categoryId BIGINT NOT NULL,
    legacyMlFeatureId BIGINT,
    featureCode VARCHAR(180) NOT NULL,
    featureName VARCHAR(180) NOT NULL,
    description TEXT,
    entityType ENUM('USER', 'ORGANIZATION', 'DEVICE', 'AUTOMATION_RULE', 'PILOT', 'INCIDENT') NOT NULL,
    valueType ENUM('NUMERIC', 'CATEGORICAL', 'TEXT', 'BOOLEAN', 'TIMESTAMP', 'JSON') NOT NULL,
    aggregationWindow VARCHAR(50) DEFAULT 'point_in_time',
    granularity ENUM('event', 'hourly', 'daily', 'weekly', 'monthly', 'on_change') DEFAULT 'daily',
    sourceTables JSON NOT NULL,
    calculationLogic TEXT NOT NULL,
    defaultValue JSON,
    nullHandling VARCHAR(180),
    pointInTimeSafe BOOLEAN DEFAULT TRUE,
    leakageRisk ENUM('LOW', 'MEDIUM', 'HIGH', 'BLOCKED') DEFAULT 'LOW',
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    dataConsentRequired BOOLEAN DEFAULT FALSE,
    usableForSupervisedLearning BOOLEAN DEFAULT FALSE,
    owner VARCHAR(180),
    status ENUM('draft', 'active', 'paused', 'retired') DEFAULT 'draft',
    currentVersion VARCHAR(50) DEFAULT '1.0.0',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (categoryId) REFERENCES fs_feature_categories(categoryId) ON DELETE RESTRICT,
    FOREIGN KEY (legacyMlFeatureId) REFERENCES ml_features(featureId) ON DELETE SET NULL,
    UNIQUE KEY uk_fs_feature_code (featureCode),
    INDEX idx_fs_feature_category (categoryId),
    INDEX idx_fs_feature_entity (entityType),
    INDEX idx_fs_feature_status (status),
    INDEX idx_fs_feature_privacy_ml (privacyLevel, usableForSupervisedLearning),
    INDEX idx_fs_feature_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS fs_feature_versions (
    featureVersionId BIGINT PRIMARY KEY AUTO_INCREMENT,
    featureId BIGINT NOT NULL,
    version VARCHAR(50) NOT NULL,
    calculationHash VARCHAR(128) NOT NULL,
    sourceSchemaHash VARCHAR(128),
    changeReason TEXT,
    effectiveFrom TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    effectiveTo TIMESTAMP NULL,
    status ENUM('draft', 'active', 'retired') DEFAULT 'active',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (featureId) REFERENCES fs_feature_definitions(featureId) ON DELETE CASCADE,
    UNIQUE KEY uk_fs_feature_version (featureId, version),
    INDEX idx_fs_feature_versions_status (status),
    INDEX idx_fs_feature_versions_effective (effectiveFrom, effectiveTo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS fs_feature_recalculation_policies (
    policyId BIGINT PRIMARY KEY AUTO_INCREMENT,
    featureId BIGINT NOT NULL,
    triggerType ENUM('SCHEDULED', 'SOURCE_EVENT', 'SOURCE_CHANGE', 'FORMULA_CHANGE', 'CONSENT_CHANGE', 'MANUAL') NOT NULL,
    scheduleExpression VARCHAR(120),
    sourceEntityType VARCHAR(80),
    sourceEventType VARCHAR(120),
    freshnessTargetMinutes INT,
    backfillAllowed BOOLEAN DEFAULT TRUE,
    status ENUM('active', 'paused', 'retired') DEFAULT 'active',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (featureId) REFERENCES fs_feature_definitions(featureId) ON DELETE CASCADE,
    INDEX idx_fs_recalc_feature (featureId),
    INDEX idx_fs_recalc_trigger (triggerType),
    INDEX idx_fs_recalc_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 2. FEATURE VALUES, JOBS AND LINEAGE
-- =============================================================================

CREATE TABLE IF NOT EXISTS fs_generation_jobs (
    jobId BIGINT PRIMARY KEY AUTO_INCREMENT,
    jobType ENUM('FEATURE_RECALCULATION', 'DATASET_MATERIALIZATION', 'BACKFILL', 'QUALITY_CHECK') NOT NULL,
    requestedByUserId BIGINT,
    featureId BIGINT,
    datasetDefinitionId BIGINT,
    status ENUM('queued', 'running', 'success', 'failed', 'cancelled') DEFAULT 'queued',
    parameters JSON,
    startedAt TIMESTAMP NULL,
    finishedAt TIMESTAMP NULL,
    errorMessage TEXT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (requestedByUserId) REFERENCES users(userId) ON DELETE SET NULL,
    FOREIGN KEY (featureId) REFERENCES fs_feature_definitions(featureId) ON DELETE SET NULL,
    INDEX idx_fs_jobs_type_status (jobType, status),
    INDEX idx_fs_jobs_feature (featureId),
    INDEX idx_fs_jobs_dataset (datasetDefinitionId),
    INDEX idx_fs_jobs_createdAt (createdAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS fs_feature_values (
    valueId BIGINT PRIMARY KEY AUTO_INCREMENT,
    featureId BIGINT NOT NULL,
    featureVersionId BIGINT NOT NULL,
    entityType ENUM('USER', 'ORGANIZATION', 'DEVICE', 'AUTOMATION_RULE', 'PILOT', 'INCIDENT') NOT NULL,
    entityId VARCHAR(120) NOT NULL,
    numericValue DECIMAL(18,6),
    stringValue VARCHAR(500),
    booleanValue BOOLEAN,
    timestampValue TIMESTAMP NULL,
    jsonValue JSON,
    featureTimestamp TIMESTAMP NOT NULL,
    windowStart TIMESTAMP NULL,
    windowEnd TIMESTAMP NULL,
    computedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    generationJobId BIGINT,
    sourceHash VARCHAR(128),
    qualityStatus ENUM('unknown', 'passed', 'warning', 'failed') DEFAULT 'unknown',
    qualityNotes TEXT,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (featureId) REFERENCES fs_feature_definitions(featureId) ON DELETE CASCADE,
    FOREIGN KEY (featureVersionId) REFERENCES fs_feature_versions(featureVersionId) ON DELETE CASCADE,
    FOREIGN KEY (generationJobId) REFERENCES fs_generation_jobs(jobId) ON DELETE SET NULL,
    UNIQUE KEY uk_fs_feature_entity_time (featureId, featureVersionId, entityType, entityId, featureTimestamp),
    INDEX idx_fs_values_entity_time (entityType, entityId, featureTimestamp),
    INDEX idx_fs_values_feature_time (featureId, featureTimestamp),
    INDEX idx_fs_values_window (windowStart, windowEnd),
    INDEX idx_fs_values_quality (qualityStatus),
    INDEX idx_fs_values_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS fs_feature_lineage_edges (
    lineageId BIGINT PRIMARY KEY AUTO_INCREMENT,
    featureId BIGINT NOT NULL,
    featureVersionId BIGINT,
    sourceEntityType VARCHAR(80) NOT NULL,
    sourceEntityId VARCHAR(120),
    sourceTable VARCHAR(120),
    sourceColumn VARCHAR(120),
    transformationType ENUM('DIRECT', 'AGGREGATION', 'DERIVED', 'ANONYMIZED', 'JOINED', 'FILTERED') NOT NULL,
    transformationDescription TEXT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (featureId) REFERENCES fs_feature_definitions(featureId) ON DELETE CASCADE,
    FOREIGN KEY (featureVersionId) REFERENCES fs_feature_versions(featureVersionId) ON DELETE SET NULL,
    INDEX idx_fs_lineage_feature (featureId),
    INDEX idx_fs_lineage_source (sourceEntityType, sourceEntityId),
    INDEX idx_fs_lineage_table (sourceTable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 3. DATASET DEFINITIONS AND MATERIALIZATIONS
-- =============================================================================

CREATE TABLE IF NOT EXISTS fs_dataset_definitions (
    datasetDefinitionId BIGINT PRIMARY KEY AUTO_INCREMENT,
    legacyMlDatasetId BIGINT,
    datasetCode VARCHAR(180) NOT NULL,
    name VARCHAR(180) NOT NULL,
    description TEXT,
    baseEntityType ENUM('USER', 'ORGANIZATION', 'DEVICE', 'AUTOMATION_RULE', 'PILOT', 'INCIDENT') NOT NULL,
    purpose ENUM('ANALYTICS', 'SUPERVISED_ML_PREPARATION', 'EVALUATION', 'MONITORING') NOT NULL,
    labelPlanned BOOLEAN DEFAULT FALSE,
    labelDefinition TEXT,
    cutoffPolicy TEXT,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    anonymizationStatus ENUM('NOT_REQUIRED', 'PENDING', 'ANONYMIZED', 'BLOCKED') DEFAULT 'PENDING',
    status ENUM('draft', 'active', 'paused', 'retired') DEFAULT 'draft',
    currentVersion VARCHAR(50) DEFAULT '2026.06.1',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (legacyMlDatasetId) REFERENCES ml_datasets(datasetId) ON DELETE SET NULL,
    UNIQUE KEY uk_fs_dataset_code (datasetCode),
    INDEX idx_fs_dataset_base (baseEntityType),
    INDEX idx_fs_dataset_status (status),
    INDEX idx_fs_dataset_anonymization (anonymizationStatus),
    INDEX idx_fs_dataset_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS fs_dataset_features (
    datasetFeatureId BIGINT PRIMARY KEY AUTO_INCREMENT,
    datasetDefinitionId BIGINT NOT NULL,
    featureId BIGINT NOT NULL,
    required BOOLEAN DEFAULT TRUE,
    defaultValue JSON,
    includeVersion VARCHAR(50),
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (datasetDefinitionId) REFERENCES fs_dataset_definitions(datasetDefinitionId) ON DELETE CASCADE,
    FOREIGN KEY (featureId) REFERENCES fs_feature_definitions(featureId) ON DELETE RESTRICT,
    UNIQUE KEY uk_fs_dataset_feature (datasetDefinitionId, featureId),
    INDEX idx_fs_dataset_features_feature (featureId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS fs_dataset_materializations (
    materializationId BIGINT PRIMARY KEY AUTO_INCREMENT,
    datasetDefinitionId BIGINT NOT NULL,
    version VARCHAR(50) NOT NULL,
    generationJobId BIGINT,
    cutoffTime TIMESTAMP NOT NULL,
    timeWindowStart TIMESTAMP NULL,
    timeWindowEnd TIMESTAMP NULL,
    rowCount BIGINT,
    schemaHash VARCHAR(128),
    datasetHash VARCHAR(128),
    storageUri VARCHAR(500),
    status ENUM('draft', 'materialized', 'validated', 'blocked', 'archived') DEFAULT 'draft',
    qualitySummary JSON,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (datasetDefinitionId) REFERENCES fs_dataset_definitions(datasetDefinitionId) ON DELETE CASCADE,
    FOREIGN KEY (generationJobId) REFERENCES fs_generation_jobs(jobId) ON DELETE SET NULL,
    UNIQUE KEY uk_fs_dataset_materialization_version (datasetDefinitionId, version),
    INDEX idx_fs_materialization_status (status),
    INDEX idx_fs_materialization_cutoff (cutoffTime)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 4. READ VIEWS
-- =============================================================================

CREATE OR REPLACE VIEW fs_active_feature_catalog_view AS
SELECT
    fd.featureId,
    fc.categoryCode,
    fd.featureCode,
    fd.featureName,
    fd.entityType,
    fd.valueType,
    fd.aggregationWindow,
    fd.granularity,
    fd.currentVersion,
    fd.pointInTimeSafe,
    fd.leakageRisk,
    fd.privacyLevel,
    fd.dataConsentRequired,
    fd.usableForSupervisedLearning,
    fd.status
FROM fs_feature_definitions fd
JOIN fs_feature_categories fc ON fd.categoryId = fc.categoryId
WHERE fd.deletedAt IS NULL
  AND fd.status IN ('draft', 'active', 'paused');

CREATE OR REPLACE VIEW fs_dataset_feature_catalog_view AS
SELECT
    ds.datasetCode,
    ds.name AS datasetName,
    ds.baseEntityType,
    ds.purpose,
    ds.currentVersion AS datasetVersion,
    fc.categoryCode,
    fd.featureCode,
    fd.currentVersion AS featureVersion,
    fd.entityType AS featureEntityType,
    fd.valueType,
    df.required,
    ds.anonymizationStatus,
    ds.status AS datasetStatus
FROM fs_dataset_definitions ds
JOIN fs_dataset_features df ON ds.datasetDefinitionId = df.datasetDefinitionId
JOIN fs_feature_definitions fd ON df.featureId = fd.featureId
JOIN fs_feature_categories fc ON fd.categoryId = fc.categoryId
WHERE ds.deletedAt IS NULL
  AND fd.deletedAt IS NULL;

-- =============================================================================
-- 5. SEED FEATURE CATEGORIES
-- =============================================================================

INSERT INTO fs_feature_categories (categoryCode, name, description, ownerRole)
VALUES
    ('OPERATIONAL', 'Operational features', 'User, audit, platform and internal operation variables.', 'CTO'),
    ('COMMERCIAL', 'Commercial features', 'Customer, pipeline, interviews, pilots and traction variables.', 'Estratega Comercial'),
    ('BEHAVIORAL', 'Behavioral features', 'Feedback, preferences, acceptance and human behavior variables.', 'Product Manager'),
    ('IOT', 'IoT features', 'Device telemetry, health, event frequency and hardware behavior variables.', 'Arquitecto IoT'),
    ('AUTOMATION', 'Automation features', 'Rule usage, reliability, complexity and automation coverage variables.', 'Arquitecto de IA')
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    description = VALUES(description),
    ownerRole = VALUES(ownerRole);

-- =============================================================================
-- 6. SEED INITIAL FEATURE DEFINITIONS
-- =============================================================================

INSERT INTO fs_feature_definitions (
    categoryId, featureCode, featureName, description, entityType, valueType,
    aggregationWindow, granularity, sourceTables, calculationLogic, nullHandling,
    pointInTimeSafe, leakageRisk, privacyLevel, dataConsentRequired,
    usableForSupervisedLearning, owner, status, currentVersion
)
SELECT categoryId, 'device_events_24h', 'Device events in 24h',
       'Count of events generated by a device in the previous 24 hours.',
       'DEVICE', 'NUMERIC', '24h', 'hourly',
       JSON_ARRAY('events'),
       'COUNT(events.eventId) WHERE events.deviceId = entityId AND events.createdAt BETWEEN windowStart AND windowEnd',
       'Use 0 when no events exist in the window.',
       TRUE, 'LOW', 'INTERNAL', FALSE, TRUE, 'Arquitecto IoT', 'active', '1.0.0'
FROM fs_feature_categories WHERE categoryCode = 'IOT'
ON DUPLICATE KEY UPDATE updatedAt = CURRENT_TIMESTAMP;

INSERT INTO fs_feature_definitions (
    categoryId, featureCode, featureName, description, entityType, valueType,
    aggregationWindow, granularity, sourceTables, calculationLogic, nullHandling,
    pointInTimeSafe, leakageRisk, privacyLevel, dataConsentRequired,
    usableForSupervisedLearning, owner, status, currentVersion
)
SELECT categoryId, 'device_last_seen_minutes', 'Device last seen minutes',
       'Minutes elapsed since the device lastSeen timestamp.',
       'DEVICE', 'NUMERIC', 'point_in_time', 'hourly',
       JSON_ARRAY('devices'),
       'TIMESTAMPDIFF(MINUTE, devices.lastSeen, featureTimestamp)',
       'Use NULL if lastSeen is missing.',
       TRUE, 'LOW', 'INTERNAL', FALSE, TRUE, 'Arquitecto IoT', 'active', '1.0.0'
FROM fs_feature_categories WHERE categoryCode = 'IOT'
ON DUPLICATE KEY UPDATE updatedAt = CURRENT_TIMESTAMP;

INSERT INTO fs_feature_definitions (
    categoryId, featureCode, featureName, description, entityType, valueType,
    aggregationWindow, granularity, sourceTables, calculationLogic, nullHandling,
    pointInTimeSafe, leakageRisk, privacyLevel, dataConsentRequired,
    usableForSupervisedLearning, owner, status, currentVersion
)
SELECT categoryId, 'device_error_event_count_7d', 'Device error event count 7d',
       'Count of error-like incidents or device error events in the previous 7 days.',
       'DEVICE', 'NUMERIC', '7d', 'daily',
       JSON_ARRAY('events', 'incident_reports'),
       'COUNT(error events and incidents linked to deviceId) in 7 day window.',
       'Use 0 when no errors exist in the window.',
       TRUE, 'LOW', 'INTERNAL', FALSE, TRUE, 'Arquitecto IoT', 'active', '1.0.0'
FROM fs_feature_categories WHERE categoryCode = 'IOT'
ON DUPLICATE KEY UPDATE updatedAt = CURRENT_TIMESTAMP;

INSERT INTO fs_feature_definitions (
    categoryId, featureCode, featureName, description, entityType, valueType,
    aggregationWindow, granularity, sourceTables, calculationLogic, nullHandling,
    pointInTimeSafe, leakageRisk, privacyLevel, dataConsentRequired,
    usableForSupervisedLearning, owner, status, currentVersion
)
SELECT categoryId, 'rule_execution_success_rate_7d', 'Rule execution success rate 7d',
       'Successful rule executions divided by total executions in the previous 7 days.',
       'AUTOMATION_RULE', 'NUMERIC', '7d', 'daily',
       JSON_ARRAY('rule_executions'),
       'SUM(status = success) / COUNT(*) for ruleId in 7 day window.',
       'Use NULL when there are no executions.',
       TRUE, 'LOW', 'INTERNAL', FALSE, TRUE, 'Arquitecto de IA', 'active', '1.0.0'
FROM fs_feature_categories WHERE categoryCode = 'AUTOMATION'
ON DUPLICATE KEY UPDATE updatedAt = CURRENT_TIMESTAMP;

INSERT INTO fs_feature_definitions (
    categoryId, featureCode, featureName, description, entityType, valueType,
    aggregationWindow, granularity, sourceTables, calculationLogic, nullHandling,
    pointInTimeSafe, leakageRisk, privacyLevel, dataConsentRequired,
    usableForSupervisedLearning, owner, status, currentVersion
)
SELECT categoryId, 'rule_execution_failure_count_7d', 'Rule execution failure count 7d',
       'Failed rule executions in the previous 7 days.',
       'AUTOMATION_RULE', 'NUMERIC', '7d', 'daily',
       JSON_ARRAY('rule_executions'),
       'COUNT(*) WHERE status = failed for ruleId in 7 day window.',
       'Use 0 when there are no failures.',
       TRUE, 'LOW', 'INTERNAL', FALSE, TRUE, 'Arquitecto de IA', 'active', '1.0.0'
FROM fs_feature_categories WHERE categoryCode = 'AUTOMATION'
ON DUPLICATE KEY UPDATE updatedAt = CURRENT_TIMESTAMP;

INSERT INTO fs_feature_definitions (
    categoryId, featureCode, featureName, description, entityType, valueType,
    aggregationWindow, granularity, sourceTables, calculationLogic, nullHandling,
    pointInTimeSafe, leakageRisk, privacyLevel, dataConsentRequired,
    usableForSupervisedLearning, owner, status, currentVersion
)
SELECT categoryId, 'rule_complexity_score', 'Rule complexity score',
       'Heuristic score based on condition JSON size, action JSON size and priority.',
       'AUTOMATION_RULE', 'NUMERIC', 'point_in_time', 'on_change',
       JSON_ARRAY('automation_rules'),
       'Weighted score from JSON_LENGTH(conditionJson), JSON_LENGTH(actionJson) and priority.',
       'Use 0 for empty rule definition.',
       TRUE, 'LOW', 'INTERNAL', FALSE, TRUE, 'Arquitecto de IA', 'active', '1.0.0'
FROM fs_feature_categories WHERE categoryCode = 'AUTOMATION'
ON DUPLICATE KEY UPDATE updatedAt = CURRENT_TIMESTAMP;

INSERT INTO fs_feature_definitions (
    categoryId, featureCode, featureName, description, entityType, valueType,
    aggregationWindow, granularity, sourceTables, calculationLogic, nullHandling,
    pointInTimeSafe, leakageRisk, privacyLevel, dataConsentRequired,
    usableForSupervisedLearning, owner, status, currentVersion
)
SELECT categoryId, 'feedback_avg_rating_30d', 'Feedback average rating 30d',
       'Average feedback rating for an organization in the previous 30 days.',
       'ORGANIZATION', 'NUMERIC', '30d', 'daily',
       JSON_ARRAY('feedback_events'),
       'AVG(rating) WHERE organizationId = entityId AND createdAt in 30 day window.',
       'Use NULL when no feedback exists.',
       TRUE, 'MEDIUM', 'CONFIDENTIAL', TRUE, TRUE, 'Product Manager', 'active', '1.0.0'
FROM fs_feature_categories WHERE categoryCode = 'BEHAVIORAL'
ON DUPLICATE KEY UPDATE updatedAt = CURRENT_TIMESTAMP;

INSERT INTO fs_feature_definitions (
    categoryId, featureCode, featureName, description, entityType, valueType,
    aggregationWindow, granularity, sourceTables, calculationLogic, nullHandling,
    pointInTimeSafe, leakageRisk, privacyLevel, dataConsentRequired,
    usableForSupervisedLearning, owner, status, currentVersion
)
SELECT categoryId, 'feedback_negative_count_30d', 'Negative feedback count 30d',
       'Count of feedback records with rating <= 2 in the previous 30 days.',
       'ORGANIZATION', 'NUMERIC', '30d', 'daily',
       JSON_ARRAY('feedback_events'),
       'COUNT(*) WHERE organizationId = entityId AND rating <= 2 AND createdAt in 30 day window.',
       'Use 0 when no negative feedback exists.',
       TRUE, 'MEDIUM', 'CONFIDENTIAL', TRUE, TRUE, 'Product Manager', 'active', '1.0.0'
FROM fs_feature_categories WHERE categoryCode = 'BEHAVIORAL'
ON DUPLICATE KEY UPDATE updatedAt = CURRENT_TIMESTAMP;

INSERT INTO fs_feature_definitions (
    categoryId, featureCode, featureName, description, entityType, valueType,
    aggregationWindow, granularity, sourceTables, calculationLogic, nullHandling,
    pointInTimeSafe, leakageRisk, privacyLevel, dataConsentRequired,
    usableForSupervisedLearning, owner, status, currentVersion
)
SELECT categoryId, 'interview_count_total', 'Interview count total',
       'Total customer interviews registered for an organization.',
       'ORGANIZATION', 'NUMERIC', 'historical', 'on_change',
       JSON_ARRAY('customer_interviews'),
       'COUNT(customer_interviews.interviewId) WHERE organizationId = entityId.',
       'Use 0 when no interviews exist.',
       TRUE, 'MEDIUM', 'CONFIDENTIAL', TRUE, TRUE, 'Product Manager', 'active', '1.0.0'
FROM fs_feature_categories WHERE categoryCode = 'COMMERCIAL'
ON DUPLICATE KEY UPDATE updatedAt = CURRENT_TIMESTAMP;

INSERT INTO fs_feature_definitions (
    categoryId, featureCode, featureName, description, entityType, valueType,
    aggregationWindow, granularity, sourceTables, calculationLogic, nullHandling,
    pointInTimeSafe, leakageRisk, privacyLevel, dataConsentRequired,
    usableForSupervisedLearning, owner, status, currentVersion
)
SELECT categoryId, 'pain_point_high_count', 'High pain point count',
       'Count of high or critical pain points for an organization.',
       'ORGANIZATION', 'NUMERIC', 'historical', 'on_change',
       JSON_ARRAY('pain_points'),
       'COUNT(*) WHERE organizationId = entityId AND severity IN (HIGH, CRITICAL).',
       'Use 0 when no high pain points exist.',
       TRUE, 'MEDIUM', 'CONFIDENTIAL', TRUE, TRUE, 'Product Manager', 'active', '1.0.0'
FROM fs_feature_categories WHERE categoryCode = 'COMMERCIAL'
ON DUPLICATE KEY UPDATE updatedAt = CURRENT_TIMESTAMP;

INSERT INTO fs_feature_definitions (
    categoryId, featureCode, featureName, description, entityType, valueType,
    aggregationWindow, granularity, sourceTables, calculationLogic, nullHandling,
    pointInTimeSafe, leakageRisk, privacyLevel, dataConsentRequired,
    usableForSupervisedLearning, owner, status, currentVersion
)
SELECT categoryId, 'pilot_success_ratio', 'Pilot success ratio',
       'Completed successful pilots divided by total completed pilots for an organization.',
       'ORGANIZATION', 'NUMERIC', 'historical', 'daily',
       JSON_ARRAY('pilot_projects', 'pilot_metrics'),
       'Successful completed pilots / completed pilots, based on status and success criteria evidence.',
       'Use NULL when no completed pilots exist.',
       TRUE, 'MEDIUM', 'CONFIDENTIAL', TRUE, TRUE, 'Product Manager', 'active', '1.0.0'
FROM fs_feature_categories WHERE categoryCode = 'COMMERCIAL'
ON DUPLICATE KEY UPDATE updatedAt = CURRENT_TIMESTAMP;

INSERT INTO fs_feature_definitions (
    categoryId, featureCode, featureName, description, entityType, valueType,
    aggregationWindow, granularity, sourceTables, calculationLogic, nullHandling,
    pointInTimeSafe, leakageRisk, privacyLevel, dataConsentRequired,
    usableForSupervisedLearning, owner, status, currentVersion
)
SELECT categoryId, 'audit_change_count_7d', 'Audit change count 7d',
       'Count of auditable changes made by a user in the previous 7 days.',
       'USER', 'NUMERIC', '7d', 'daily',
       JSON_ARRAY('audit_logs'),
       'COUNT(audit_logs.logId) WHERE userId = entityId AND createdAt in 7 day window.',
       'Use 0 when no audit changes exist.',
       TRUE, 'LOW', 'INTERNAL', FALSE, TRUE, 'CTO', 'active', '1.0.0'
FROM fs_feature_categories WHERE categoryCode = 'OPERATIONAL'
ON DUPLICATE KEY UPDATE updatedAt = CURRENT_TIMESTAMP;

-- =============================================================================
-- 7. SEED FEATURE VERSIONS AND RECALCULATION POLICIES
-- =============================================================================

INSERT INTO fs_feature_versions (
    featureId, version, calculationHash, sourceSchemaHash, changeReason, status
)
SELECT
    featureId,
    currentVersion,
    SHA2(CONCAT(featureCode, '|', calculationLogic, '|', aggregationWindow), 256),
    SHA2(CAST(sourceTables AS CHAR), 256),
    'Initial feature definition for Cognitaria Feature Store.',
    'active'
FROM fs_feature_definitions
ON DUPLICATE KEY UPDATE
    calculationHash = VALUES(calculationHash),
    sourceSchemaHash = VALUES(sourceSchemaHash),
    status = VALUES(status);

INSERT INTO fs_feature_recalculation_policies (
    featureId, triggerType, scheduleExpression, freshnessTargetMinutes, backfillAllowed, status
)
SELECT featureId,
       CASE
           WHEN granularity = 'hourly' THEN 'SCHEDULED'
           WHEN granularity = 'daily' THEN 'SCHEDULED'
           WHEN granularity = 'weekly' THEN 'SCHEDULED'
           WHEN granularity = 'on_change' THEN 'SOURCE_CHANGE'
           ELSE 'SCHEDULED'
       END,
       CASE
           WHEN granularity = 'hourly' THEN 'hourly'
           WHEN granularity = 'daily' THEN 'daily'
           WHEN granularity = 'weekly' THEN 'weekly'
           WHEN granularity = 'on_change' THEN NULL
           ELSE 'daily'
       END,
       CASE
           WHEN granularity = 'hourly' THEN 60
           WHEN granularity = 'daily' THEN 1440
           WHEN granularity = 'weekly' THEN 10080
           WHEN granularity = 'on_change' THEN 60
           ELSE 1440
       END,
       TRUE,
       'active'
FROM fs_feature_definitions fd
WHERE NOT EXISTS (
    SELECT 1 FROM fs_feature_recalculation_policies p
    WHERE p.featureId = fd.featureId
);

-- =============================================================================
-- 8. SEED DATASET DEFINITIONS AND DATASET-FEATURE LINKS
-- =============================================================================

INSERT INTO fs_dataset_definitions (
    datasetCode, name, description, baseEntityType, purpose, labelPlanned,
    labelDefinition, cutoffPolicy, privacyLevel, anonymizationStatus, status, currentVersion
)
VALUES
    ('ds_customer_adoption_v1', 'Customer adoption preparation dataset',
     'Feature set for future supervised customer adoption models. No model is defined by this dataset.',
     'ORGANIZATION', 'SUPERVISED_ML_PREPARATION', TRUE,
     'Future label example: customer becomes active or expands usage after pilot. Label must be defined in a later IA document.',
     'Only include features with featureTimestamp <= cutoffTime.',
     'CONFIDENTIAL', 'PENDING', 'draft', '2026.06.1'),
    ('ds_device_health_v1', 'Device health preparation dataset',
     'Feature set for future supervised device health and failure prediction models. No model is defined by this dataset.',
     'DEVICE', 'SUPERVISED_ML_PREPARATION', TRUE,
     'Future label example: device enters error or maintenance status after cutoff. Label must be defined later.',
     'Only include IoT features computed before cutoffTime.',
     'INTERNAL', 'PENDING', 'draft', '2026.06.1'),
    ('ds_automation_reliability_v1', 'Automation reliability preparation dataset',
     'Feature set for future supervised automation reliability models. No model is defined by this dataset.',
     'AUTOMATION_RULE', 'SUPERVISED_ML_PREPARATION', TRUE,
     'Future label example: rule has repeated failures after cutoff. Label must be defined later.',
     'Only include rule features computed before cutoffTime.',
     'INTERNAL', 'PENDING', 'draft', '2026.06.1')
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    description = VALUES(description),
    updatedAt = CURRENT_TIMESTAMP;

INSERT INTO fs_dataset_features (datasetDefinitionId, featureId, required, includeVersion)
SELECT ds.datasetDefinitionId, fd.featureId, TRUE, fd.currentVersion
FROM fs_dataset_definitions ds
JOIN fs_feature_definitions fd ON fd.featureCode IN (
    'feedback_avg_rating_30d',
    'feedback_negative_count_30d',
    'interview_count_total',
    'pain_point_high_count',
    'pilot_success_ratio'
)
WHERE ds.datasetCode = 'ds_customer_adoption_v1'
ON DUPLICATE KEY UPDATE includeVersion = VALUES(includeVersion);

INSERT INTO fs_dataset_features (datasetDefinitionId, featureId, required, includeVersion)
SELECT ds.datasetDefinitionId, fd.featureId, TRUE, fd.currentVersion
FROM fs_dataset_definitions ds
JOIN fs_feature_definitions fd ON fd.featureCode IN (
    'device_events_24h',
    'device_last_seen_minutes',
    'device_error_event_count_7d'
)
WHERE ds.datasetCode = 'ds_device_health_v1'
ON DUPLICATE KEY UPDATE includeVersion = VALUES(includeVersion);

INSERT INTO fs_dataset_features (datasetDefinitionId, featureId, required, includeVersion)
SELECT ds.datasetDefinitionId, fd.featureId, TRUE, fd.currentVersion
FROM fs_dataset_definitions ds
JOIN fs_feature_definitions fd ON fd.featureCode IN (
    'rule_execution_success_rate_7d',
    'rule_execution_failure_count_7d',
    'rule_complexity_score'
)
WHERE ds.datasetCode = 'ds_automation_reliability_v1'
ON DUPLICATE KEY UPDATE includeVersion = VALUES(includeVersion);

-- =============================================================================
-- FIN FEATURE STORE SCHEMA
-- =============================================================================

COMMIT;

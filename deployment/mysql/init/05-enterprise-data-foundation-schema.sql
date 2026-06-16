-- =============================================================================
-- COGNITARIA / MAXIMO CORE - Enterprise Data Foundation Schema
-- MySQL 8.0+
--
-- Execution order:
-- 1. schema.sql
-- 2. 02-ai-mvp2-schema.sql
-- 3. 03-business-learning-schema.sql
-- 4. 04-feature-store-schema.sql
-- 5. 05-enterprise-data-foundation-schema.sql
--
-- This file completes the enterprise data foundation with catalogs, tags,
-- semantic links, metrics, lineage, versioning, outbox and governance.
-- =============================================================================

USE maximo_db;

-- =============================================================================
-- 1. ENTERPRISE CATALOGS
-- =============================================================================

CREATE TABLE IF NOT EXISTS cat_data_domains (
    domainCode VARCHAR(50) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    status ENUM('active', 'retired') DEFAULT 'active',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_cat_data_domains_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cat_entity_types (
    entityType VARCHAR(80) PRIMARY KEY,
    domainCode VARCHAR(50) NOT NULL,
    tableName VARCHAR(120),
    aggregateRoot BOOLEAN DEFAULT FALSE,
    description TEXT,
    status ENUM('active', 'retired') DEFAULT 'active',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (domainCode) REFERENCES cat_data_domains(domainCode) ON DELETE RESTRICT,
    INDEX idx_cat_entity_domain (domainCode),
    INDEX idx_cat_entity_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cat_privacy_levels (
    privacyLevel VARCHAR(30) PRIMARY KEY,
    riskRank TINYINT NOT NULL,
    description TEXT,
    requiresConsent BOOLEAN DEFAULT FALSE,
    blocksExternalAi BOOLEAN DEFAULT FALSE,
    status ENUM('active', 'retired') DEFAULT 'active',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_cat_privacy_rank (riskRank),
    INDEX idx_cat_privacy_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cat_lifecycle_statuses (
    statusCode VARCHAR(50) PRIMARY KEY,
    domainCode VARCHAR(50),
    name VARCHAR(120) NOT NULL,
    terminal BOOLEAN DEFAULT FALSE,
    description TEXT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (domainCode) REFERENCES cat_data_domains(domainCode) ON DELETE SET NULL,
    INDEX idx_cat_lifecycle_domain (domainCode),
    INDEX idx_cat_lifecycle_terminal (terminal)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 2. COMMERCIAL COMPLETION - LETTERS OF INTENT
-- =============================================================================

CREATE TABLE IF NOT EXISTS letters_of_intent (
    letterId BIGINT PRIMARY KEY AUTO_INCREMENT,
    organizationId BIGINT NOT NULL,
    contactId BIGINT,
    evidenceId BIGINT,
    title VARCHAR(255) NOT NULL,
    scopeSummary TEXT,
    estimatedValue DECIMAL(14,2),
    currency CHAR(3) DEFAULT 'COP',
    status ENUM('draft', 'sent', 'signed', 'expired', 'rejected', 'archived') DEFAULT 'draft',
    signedAt TIMESTAMP NULL,
    expiresAt TIMESTAMP NULL,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'CONFIDENTIAL',
    usableForAnonymizedLearning BOOLEAN DEFAULT FALSE,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (organizationId) REFERENCES organizations(organizationId) ON DELETE CASCADE,
    FOREIGN KEY (contactId) REFERENCES customer_contacts(contactId) ON DELETE SET NULL,
    FOREIGN KEY (evidenceId) REFERENCES project_evidence(evidenceId) ON DELETE SET NULL,
    INDEX idx_letters_org_status (organizationId, status),
    INDEX idx_letters_contact (contactId),
    INDEX idx_letters_evidence (evidenceId),
    INDEX idx_letters_signedAt (signedAt),
    INDEX idx_letters_expiresAt (expiresAt),
    INDEX idx_letters_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 3. GOVERNED TAGGING
-- =============================================================================

CREATE TABLE IF NOT EXISTS tag_namespaces (
    namespaceCode VARCHAR(60) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    description TEXT,
    ownerRole VARCHAR(120),
    status ENUM('active', 'retired') DEFAULT 'active',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_tag_namespaces_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tags (
    tagId BIGINT PRIMARY KEY AUTO_INCREMENT,
    namespaceCode VARCHAR(60) NOT NULL,
    tagCode VARCHAR(120) NOT NULL,
    displayName VARCHAR(180) NOT NULL,
    description TEXT,
    status ENUM('active', 'retired') DEFAULT 'active',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (namespaceCode) REFERENCES tag_namespaces(namespaceCode) ON DELETE RESTRICT,
    UNIQUE KEY uk_tags_namespace_code (namespaceCode, tagCode),
    INDEX idx_tags_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tag_aliases (
    aliasId BIGINT PRIMARY KEY AUTO_INCREMENT,
    tagId BIGINT NOT NULL,
    aliasCode VARCHAR(120) NOT NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (tagId) REFERENCES tags(tagId) ON DELETE CASCADE,
    UNIQUE KEY uk_tag_alias (aliasCode),
    INDEX idx_tag_alias_tag (tagId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS entity_tags (
    entityTagId BIGINT PRIMARY KEY AUTO_INCREMENT,
    entityType VARCHAR(80) NOT NULL,
    entityId VARCHAR(120) NOT NULL,
    tagId BIGINT NOT NULL,
    namespaceCode VARCHAR(60) NOT NULL,
    tagCode VARCHAR(120) NOT NULL,
    source ENUM('user', 'system', 'import', 'rule') DEFAULT 'user',
    confidence DECIMAL(5,4),
    createdByUserId BIGINT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (tagId) REFERENCES tags(tagId) ON DELETE CASCADE,
    FOREIGN KEY (createdByUserId) REFERENCES users(userId) ON DELETE SET NULL,
    UNIQUE KEY uk_entity_tag (entityType, entityId, tagId),
    INDEX idx_entity_tags_entity (entityType, entityId),
    INDEX idx_entity_tags_tag (tagId),
    INDEX idx_entity_tags_namespace_code (namespaceCode, tagCode),
    INDEX idx_entity_tags_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 4. COGNITIVE SEMANTIC LINKS
-- =============================================================================

CREATE TABLE IF NOT EXISTS knowledge_links (
    linkId BIGINT PRIMARY KEY AUTO_INCREMENT,
    sourceEntityType VARCHAR(80) NOT NULL,
    sourceEntityId VARCHAR(120) NOT NULL,
    targetEntityType VARCHAR(80) NOT NULL,
    targetEntityId VARCHAR(120) NOT NULL,
    relationshipType ENUM('supports', 'contradicts', 'derived_from', 'caused_by', 'resolved_by', 'similar_to', 'blocks', 'requires_consent', 'evaluates', 'improves') NOT NULL,
    strength DECIMAL(5,4) DEFAULT 0.5000,
    evidenceId BIGINT,
    notes TEXT,
    createdByUserId BIGINT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (evidenceId) REFERENCES project_evidence(evidenceId) ON DELETE SET NULL,
    FOREIGN KEY (createdByUserId) REFERENCES users(userId) ON DELETE SET NULL,
    INDEX idx_knowledge_links_source (sourceEntityType, sourceEntityId),
    INDEX idx_knowledge_links_target (targetEntityType, targetEntityId),
    INDEX idx_knowledge_links_relationship (relationshipType),
    INDEX idx_knowledge_links_evidence (evidenceId),
    INDEX idx_knowledge_links_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 5. ANALYTICAL METRICS AND SNAPSHOTS
-- =============================================================================

CREATE TABLE IF NOT EXISTS metric_definitions (
    metricDefinitionId BIGINT PRIMARY KEY AUTO_INCREMENT,
    metricCode VARCHAR(120) NOT NULL,
    name VARCHAR(180) NOT NULL,
    description TEXT,
    domainCode VARCHAR(50) NOT NULL,
    entityType VARCHAR(80),
    valueType ENUM('NUMERIC', 'CATEGORICAL', 'BOOLEAN', 'JSON') DEFAULT 'NUMERIC',
    unit VARCHAR(50),
    calculationLogic TEXT NOT NULL,
    sourceTables JSON,
    ownerRole VARCHAR(120),
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    status ENUM('draft', 'active', 'paused', 'retired') DEFAULT 'draft',
    currentVersion VARCHAR(50) DEFAULT '1.0.0',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (domainCode) REFERENCES cat_data_domains(domainCode) ON DELETE RESTRICT,
    UNIQUE KEY uk_metric_code (metricCode),
    INDEX idx_metric_domain (domainCode),
    INDEX idx_metric_entity (entityType),
    INDEX idx_metric_status (status),
    INDEX idx_metric_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS metric_values (
    metricValueId BIGINT PRIMARY KEY AUTO_INCREMENT,
    metricDefinitionId BIGINT NOT NULL,
    metricCode VARCHAR(120) NOT NULL,
    entityType VARCHAR(80),
    entityId VARCHAR(120),
    numericValue DECIMAL(18,6),
    stringValue VARCHAR(500),
    booleanValue BOOLEAN,
    jsonValue JSON,
    periodStart TIMESTAMP NOT NULL,
    periodEnd TIMESTAMP NOT NULL,
    calculatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    sourceHash VARCHAR(128),
    qualityStatus ENUM('unknown', 'passed', 'warning', 'failed') DEFAULT 'unknown',
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    deletedAt TIMESTAMP NULL,

    FOREIGN KEY (metricDefinitionId) REFERENCES metric_definitions(metricDefinitionId) ON DELETE CASCADE,
    UNIQUE KEY uk_metric_entity_period (metricDefinitionId, entityType, entityId, periodStart, periodEnd),
    INDEX idx_metric_values_code_period (metricCode, periodStart, periodEnd),
    INDEX idx_metric_values_entity_period (entityType, entityId, periodStart),
    INDEX idx_metric_values_quality (qualityStatus),
    INDEX idx_metric_values_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS analytics_snapshots (
    snapshotId BIGINT PRIMARY KEY AUTO_INCREMENT,
    snapshotType VARCHAR(120) NOT NULL,
    entityType VARCHAR(80),
    entityId VARCHAR(120),
    snapshotDate DATE NOT NULL,
    snapshotPayload JSON NOT NULL,
    sourceHash VARCHAR(128),
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,

    UNIQUE KEY uk_analytics_snapshot (snapshotType, entityType, entityId, snapshotDate),
    INDEX idx_analytics_snapshot_type_date (snapshotType, snapshotDate),
    INDEX idx_analytics_snapshot_entity_date (entityType, entityId, snapshotDate),
    INDEX idx_analytics_snapshot_deletedAt (deletedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 6. LINEAGE, QUALITY AND RETENTION
-- =============================================================================

CREATE TABLE IF NOT EXISTS data_lineage_edges (
    lineageEdgeId BIGINT PRIMARY KEY AUTO_INCREMENT,
    sourceEntityType VARCHAR(80) NOT NULL,
    sourceEntityId VARCHAR(120),
    sourceTable VARCHAR(120),
    targetEntityType VARCHAR(80) NOT NULL,
    targetEntityId VARCHAR(120),
    targetTable VARCHAR(120),
    lineageType ENUM('copied_to', 'aggregated_to', 'derived_to', 'anonymized_to', 'materialized_to', 'exported_to') NOT NULL,
    transformationDescription TEXT,
    transformationHash VARCHAR(128),
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_lineage_source (sourceEntityType, sourceEntityId),
    INDEX idx_lineage_target (targetEntityType, targetEntityId),
    INDEX idx_lineage_tables (sourceTable, targetTable),
    INDEX idx_lineage_type (lineageType)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS data_quality_checks (
    qualityCheckId BIGINT PRIMARY KEY AUTO_INCREMENT,
    checkCode VARCHAR(120) NOT NULL,
    entityType VARCHAR(80) NOT NULL,
    entityId VARCHAR(120),
    tableName VARCHAR(120),
    severity ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    status ENUM('passed', 'warning', 'failed', 'skipped') NOT NULL,
    result JSON,
    checkedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_quality_entity (entityType, entityId),
    INDEX idx_quality_check_time (checkCode, checkedAt),
    INDEX idx_quality_status (status),
    INDEX idx_quality_table (tableName)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS data_retention_policies (
    retentionPolicyId BIGINT PRIMARY KEY AUTO_INCREMENT,
    entityType VARCHAR(80) NOT NULL,
    tableName VARCHAR(120) NOT NULL,
    privacyLevel ENUM('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'SENSITIVE') DEFAULT 'INTERNAL',
    retentionDays INT NOT NULL,
    action ENUM('retain', 'archive', 'anonymize', 'delete') NOT NULL,
    legalBasis TEXT,
    status ENUM('active', 'paused', 'retired') DEFAULT 'active',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    UNIQUE KEY uk_retention_entity_privacy (entityType, privacyLevel),
    INDEX idx_retention_table (tableName),
    INDEX idx_retention_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 7. VERSIONING AND DOMAIN OUTBOX
-- =============================================================================

CREATE TABLE IF NOT EXISTS entity_version_history (
    versionHistoryId BIGINT PRIMARY KEY AUTO_INCREMENT,
    entityType VARCHAR(80) NOT NULL,
    entityId VARCHAR(120) NOT NULL,
    version INT NOT NULL,
    entityHash VARCHAR(128) NOT NULL,
    snapshot JSON NOT NULL,
    changedByUserId BIGINT,
    changeReason TEXT,
    correlationId VARCHAR(120),
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (changedByUserId) REFERENCES users(userId) ON DELETE SET NULL,
    UNIQUE KEY uk_entity_version (entityType, entityId, version),
    INDEX idx_entity_version_entity (entityType, entityId),
    INDEX idx_entity_version_correlation (correlationId),
    INDEX idx_entity_version_createdAt (createdAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS domain_outbox_events (
    outboxEventId BIGINT PRIMARY KEY AUTO_INCREMENT,
    eventId VARCHAR(120) NOT NULL,
    aggregateType VARCHAR(120) NOT NULL,
    aggregateId VARCHAR(120) NOT NULL,
    eventType VARCHAR(120) NOT NULL,
    eventVersion INT DEFAULT 1,
    payload JSON NOT NULL,
    metadata JSON,
    correlationId VARCHAR(120),
    occurredAt TIMESTAMP NOT NULL,
    availableAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    publishedAt TIMESTAMP NULL,
    status ENUM('pending', 'published', 'failed', 'discarded') DEFAULT 'pending',
    retryCount INT DEFAULT 0,
    errorMessage TEXT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    UNIQUE KEY uk_outbox_eventId (eventId),
    INDEX idx_outbox_status_available (status, availableAt),
    INDEX idx_outbox_aggregate (aggregateType, aggregateId),
    INDEX idx_outbox_event_type_time (eventType, occurredAt),
    INDEX idx_outbox_correlation (correlationId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 8. ENTERPRISE READ VIEWS
-- =============================================================================

CREATE OR REPLACE VIEW enterprise_data_inventory_view AS
SELECT
    et.entityType,
    et.domainCode,
    et.tableName,
    et.aggregateRoot,
    et.status
FROM cat_entity_types et;

CREATE OR REPLACE VIEW customer_360_traceability_view AS
SELECT
    o.organizationId,
    o.name,
    o.organizationType,
    o.status,
    COUNT(DISTINCT ci.interviewId) AS interviewCount,
    COUNT(DISTINCT pp.pilotId) AS pilotCount,
    COUNT(DISTINCT loi.letterId) AS letterOfIntentCount,
    COUNT(DISTINCT fe.feedbackId) AS feedbackCount,
    COUNT(DISTINCT lo.observationId) AS learningObservationCount
FROM organizations o
LEFT JOIN customer_interviews ci ON o.organizationId = ci.organizationId AND ci.deletedAt IS NULL
LEFT JOIN pilot_projects pp ON o.organizationId = pp.organizationId AND pp.deletedAt IS NULL
LEFT JOIN letters_of_intent loi ON o.organizationId = loi.organizationId AND loi.deletedAt IS NULL
LEFT JOIN feedback_events fe ON o.organizationId = fe.organizationId AND fe.deletedAt IS NULL
LEFT JOIN learning_observations lo ON o.organizationId = lo.organizationId AND lo.deletedAt IS NULL
WHERE o.deletedAt IS NULL
GROUP BY o.organizationId, o.name, o.organizationType, o.status;

-- =============================================================================
-- 9. SEED CATALOGS
-- =============================================================================

INSERT INTO cat_data_domains (domainCode, name, description)
VALUES
    ('OPERATIONAL', 'Datos operacionales', 'Usuarios, dispositivos, eventos, reglas, ejecuciones y auditoria operacional.'),
    ('COMMERCIAL', 'Datos comerciales', 'Clientes, contactos, entrevistas, pilotos, cartas de intencion y evidencias.'),
    ('COGNITIVE', 'Datos cognitivos', 'Feedback, observaciones, aprendizajes, conocimiento, incidencias y relaciones semanticas.'),
    ('ANALYTICAL', 'Datos analiticos', 'Features, datasets, metricas, snapshots, linaje y calidad de datos.')
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    description = VALUES(description);

INSERT INTO cat_privacy_levels (privacyLevel, riskRank, description, requiresConsent, blocksExternalAi)
VALUES
    ('PUBLIC', 1, 'Informacion publicable.', FALSE, FALSE),
    ('INTERNAL', 2, 'Informacion interna de Cognitaria.', FALSE, FALSE),
    ('CONFIDENTIAL', 3, 'Informacion de cliente o negocio con acceso restringido.', TRUE, TRUE),
    ('SENSITIVE', 4, 'Informacion sensible con controles reforzados.', TRUE, TRUE)
ON DUPLICATE KEY UPDATE
    riskRank = VALUES(riskRank),
    description = VALUES(description),
    requiresConsent = VALUES(requiresConsent),
    blocksExternalAi = VALUES(blocksExternalAi);

INSERT INTO cat_entity_types (entityType, domainCode, tableName, aggregateRoot, description)
VALUES
    ('USER', 'OPERATIONAL', 'users', TRUE, 'Usuario del sistema.'),
    ('DEVICE', 'OPERATIONAL', 'devices', TRUE, 'Dispositivo fisico o virtual.'),
    ('EVENT', 'OPERATIONAL', 'events', TRUE, 'Evento append-only.'),
    ('AUTOMATION_RULE', 'OPERATIONAL', 'automation_rules', TRUE, 'Regla de automatizacion.'),
    ('ORGANIZATION', 'COMMERCIAL', 'organizations', TRUE, 'Cliente, prospecto u organizacion interna.'),
    ('CUSTOMER_CONTACT', 'COMMERCIAL', 'customer_contacts', FALSE, 'Contacto de cliente.'),
    ('INTERVIEW', 'COMMERCIAL', 'customer_interviews', TRUE, 'Entrevista de validacion.'),
    ('PILOT', 'COMMERCIAL', 'pilot_projects', TRUE, 'Piloto comercial o tecnico.'),
    ('LETTER_OF_INTENT', 'COMMERCIAL', 'letters_of_intent', TRUE, 'Carta de intencion.'),
    ('EVIDENCE', 'COMMERCIAL', 'project_evidence', TRUE, 'Evidencia documental.'),
    ('FEEDBACK', 'COGNITIVE', 'feedback_events', TRUE, 'Feedback humano o de cliente.'),
    ('LEARNING_OBSERVATION', 'COGNITIVE', 'learning_observations', TRUE, 'Observacion de aprendizaje.'),
    ('KNOWLEDGE_ITEM', 'COGNITIVE', 'knowledge_items', TRUE, 'Item de conocimiento.'),
    ('INCIDENT', 'COGNITIVE', 'incident_reports', TRUE, 'Incidencia operacional o de cliente.'),
    ('FEATURE', 'ANALYTICAL', 'fs_feature_definitions', TRUE, 'Definicion de feature.'),
    ('METRIC', 'ANALYTICAL', 'metric_definitions', TRUE, 'Definicion de metrica.')
ON DUPLICATE KEY UPDATE
    domainCode = VALUES(domainCode),
    tableName = VALUES(tableName),
    aggregateRoot = VALUES(aggregateRoot),
    description = VALUES(description);

INSERT INTO tag_namespaces (namespaceCode, name, description, ownerRole)
VALUES
    ('vertical', 'Vertical', 'Segmento o industria.', 'Estratega Comercial'),
    ('producto', 'Producto', 'Producto o modulo Cognitaria.', 'Product Manager'),
    ('modulo', 'Modulo', 'Modulo funcional de Maximo Core.', 'CTO'),
    ('riesgo', 'Riesgo', 'Riesgos de privacidad, seguridad, adopcion o tecnologia.', 'Arquitecto Empresarial'),
    ('ia', 'IA', 'Clasificacion de uso para analitica e IA futura.', 'Arquitecto de IA'),
    ('evidencia', 'Evidencia', 'Tipo y estado de evidencias.', 'Arquitecto Empresarial')
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    description = VALUES(description),
    ownerRole = VALUES(ownerRole);

INSERT INTO tags (namespaceCode, tagCode, displayName, description)
VALUES
    ('ia', 'no-train', 'No entrenar', 'Dato bloqueado para entrenamiento o uso IA.'),
    ('ia', 'dataset-candidate', 'Candidato a dataset', 'Dato candidato para dataset gobernado.'),
    ('ia', 'human-reviewed', 'Revisado por humano', 'Dato revisado antes de uso analitico o IA.'),
    ('riesgo', 'privacidad', 'Privacidad', 'Riesgo de privacidad o datos personales.'),
    ('riesgo', 'seguridad', 'Seguridad', 'Riesgo de seguridad.'),
    ('vertical', 'hogar', 'Hogar', 'Vertical hogares.'),
    ('vertical', 'taller', 'Taller', 'Vertical talleres.'),
    ('vertical', 'pyme', 'Pyme', 'Vertical pequenas y medianas empresas.')
ON DUPLICATE KEY UPDATE
    displayName = VALUES(displayName),
    description = VALUES(description);

INSERT INTO data_retention_policies (entityType, tableName, privacyLevel, retentionDays, action, legalBasis)
VALUES
    ('EVENT', 'events', 'INTERNAL', 365, 'archive', 'Retencion operacional de eventos recientes; historico largo va a Data Warehouse.'),
    ('AUDIT', 'audit_logs', 'INTERNAL', 2555, 'archive', 'Auditoria operacional de largo plazo.'),
    ('CUSTOMER_CONTACT', 'customer_contacts', 'CONFIDENTIAL', 1825, 'anonymize', 'Datos personales sujetos a consentimiento y finalidad.'),
    ('FEEDBACK', 'feedback_events', 'CONFIDENTIAL', 1095, 'anonymize', 'Feedback de cliente debe anonimizarse para analitica.'),
    ('FEATURE_VALUE', 'fs_feature_values', 'INTERNAL', 730, 'archive', 'Valores historicos de features migran a warehouse.')
ON DUPLICATE KEY UPDATE
    retentionDays = VALUES(retentionDays),
    action = VALUES(action),
    legalBasis = VALUES(legalBasis);

-- =============================================================================
-- FIN ENTERPRISE DATA FOUNDATION SCHEMA
-- =============================================================================

COMMIT;

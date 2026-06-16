-- =============================================================================
-- PROYECTO MÁXIMO - Database Schema
-- MySQL 8.0+ with Event Sourcing support
-- =============================================================================

USE maximo_db;

-- =============================================================================
-- 1. USUARIOS (Authentication & RBAC)
-- =============================================================================

CREATE TABLE IF NOT EXISTS users (
    userId BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    passwordHash VARCHAR(255) NOT NULL,
    fullName VARCHAR(255),
    status ENUM('active', 'inactive', 'banned') DEFAULT 'active',
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,
    
    INDEX idx_email (email),
    INDEX idx_status (status),
    INDEX idx_createdAt (createdAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 2. DISPOSITIVOS (IoT Device Registry)
-- =============================================================================

CREATE TABLE IF NOT EXISTS devices (
    deviceId VARCHAR(32) PRIMARY KEY,
    userId BIGINT NOT NULL,
    deviceType VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    status ENUM('active', 'inactive', 'error', 'maintenance') DEFAULT 'active',
    firmwareVersion VARCHAR(50),
    metadata JSON,
    lastSeen TIMESTAMP NULL,
    lastHeartbeat TIMESTAMP NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,
    
    FOREIGN KEY (userId) REFERENCES users(userId) ON DELETE CASCADE,
    INDEX idx_userId (userId),
    INDEX idx_status (status),
    INDEX idx_lastSeen (lastSeen),
    INDEX idx_lastHeartbeat (lastHeartbeat),
    INDEX idx_deviceType (deviceType),
    INDEX idx_createdAt (createdAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 3. EVENTOS (Event Sourcing - Core Entity)
-- =============================================================================

CREATE TABLE IF NOT EXISTS events (
    eventId VARCHAR(50) PRIMARY KEY,
    deviceId VARCHAR(32) NOT NULL,
    eventType VARCHAR(100) NOT NULL,
    payload JSON NOT NULL,
    metadata JSON,
    processedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    createdAt TIMESTAMP NOT NULL,
    version INT DEFAULT 1,
    deletedAt TIMESTAMP NULL,
    
    FOREIGN KEY (deviceId) REFERENCES devices(deviceId) ON DELETE CASCADE,
    INDEX idx_deviceId (deviceId),
    INDEX idx_eventType (eventType),
    INDEX idx_createdAt (createdAt),
    INDEX idx_processedAt (processedAt),
    INDEX idx_device_type_created (deviceId, eventType, createdAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 4. EVENT SNAPSHOTS (Optimización de lectura)
-- =============================================================================

CREATE TABLE IF NOT EXISTS event_snapshots (
    snapshotId BIGINT PRIMARY KEY AUTO_INCREMENT,
    deviceId VARCHAR(32) NOT NULL,
    state JSON NOT NULL,
    eventIdUpTo VARCHAR(50),
    version INT NOT NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (deviceId) REFERENCES devices(deviceId) ON DELETE CASCADE,
    UNIQUE KEY uk_device_version (deviceId, version),
    INDEX idx_deviceId (deviceId),
    INDEX idx_createdAt (createdAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 5. REGLAS DE AUTOMATIZACIÓN (Automation Rules)
-- =============================================================================

CREATE TABLE IF NOT EXISTS automation_rules (
    ruleId BIGINT PRIMARY KEY AUTO_INCREMENT,
    userId BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    conditionJson JSON NOT NULL,
    actionJson JSON NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    priority INT DEFAULT 100,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deletedAt TIMESTAMP NULL,
    
    FOREIGN KEY (userId) REFERENCES users(userId) ON DELETE CASCADE,
    INDEX idx_userId (userId),
    INDEX idx_enabled (enabled),
    INDEX idx_priority (priority),
    INDEX idx_createdAt (createdAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 6. EJECUCIONES DE REGLAS (Rule Execution Log)
-- =============================================================================

CREATE TABLE IF NOT EXISTS rule_executions (
    executionId BIGINT PRIMARY KEY AUTO_INCREMENT,
    ruleId BIGINT NOT NULL,
    eventId VARCHAR(50) NOT NULL,
    status ENUM('success', 'failed', 'skipped') DEFAULT 'success',
    result JSON,
    errorMessage TEXT,
    executedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (ruleId) REFERENCES automation_rules(ruleId) ON DELETE CASCADE,
    FOREIGN KEY (eventId) REFERENCES events(eventId) ON DELETE CASCADE,
    INDEX idx_ruleId (ruleId),
    INDEX idx_eventId (eventId),
    INDEX idx_status (status),
    INDEX idx_executedAt (executedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 7. TOKENS API (Device & User Authentication)
-- =============================================================================

CREATE TABLE IF NOT EXISTS api_tokens (
    tokenId BIGINT PRIMARY KEY AUTO_INCREMENT,
    userId BIGINT NOT NULL,
    token VARCHAR(255) UNIQUE NOT NULL,
    tokenHash VARCHAR(255) NOT NULL,
    name VARCHAR(100),
    scopes TEXT,
    expiresAt TIMESTAMP NULL,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    lastUsedAt TIMESTAMP NULL,
    deletedAt TIMESTAMP NULL,
    
    FOREIGN KEY (userId) REFERENCES users(userId) ON DELETE CASCADE,
    INDEX idx_tokenHash (tokenHash),
    INDEX idx_userId (userId),
    INDEX idx_expiresAt (expiresAt),
    INDEX idx_createdAt (createdAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 8. LOGS DE AUDITORÍA (Audit Trail)
-- =============================================================================

CREATE TABLE IF NOT EXISTS audit_logs (
    logId BIGINT PRIMARY KEY AUTO_INCREMENT,
    userId BIGINT,
    entityType VARCHAR(50),
    entityId VARCHAR(255),
    action VARCHAR(50),
    changes JSON,
    ipAddress VARCHAR(50),
    userAgent TEXT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (userId) REFERENCES users(userId) ON DELETE SET NULL,
    INDEX idx_userId (userId),
    INDEX idx_createdAt (createdAt),
    INDEX idx_entityType_entityId (entityType, entityId),
    INDEX idx_action (action)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 9. DATA SEED - Usuarios de prueba
-- =============================================================================

INSERT INTO users (email, passwordHash, fullName, status)
VALUES 
    ('admin@maximo.dev', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36DRj4T4', 'Admin User', 'active'),
    ('user@maximo.dev', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36DRj4T4', 'Test User', 'active')
ON DUPLICATE KEY UPDATE email=email;

-- =============================================================================
-- 10. DATA SEED - Dispositivos de prueba
-- =============================================================================

INSERT INTO devices (deviceId, userId, deviceType, name, location, status, firmwareVersion)
VALUES
    ('esp32_01', 1, 'clap_detector', 'Clap Detector Living Room', 'living_room', 'active', '1.0.0'),
    ('esp32_02', 1, 'motion_sensor', 'Motion Sensor Bedroom', 'bedroom', 'active', '1.0.0'),
    ('esp32_03', 1, 'temperature', 'Temperature Sensor Kitchen', 'kitchen', 'inactive', '0.9.0')
ON DUPLICATE KEY UPDATE deviceId=deviceId;

-- =============================================================================
-- 11. DATA SEED - API Tokens
-- =============================================================================
-- No API tokens are seeded by default. Create device credentials through a
-- controlled local script or secrets manager before connecting real hardware.

-- =============================================================================
-- STORED PROCEDURES (Utilities)
-- =============================================================================

-- Get events con paginación eficiente
DELIMITER //

CREATE PROCEDURE GetEventsByDevice(
    IN p_deviceId VARCHAR(32),
    IN p_limit INT,
    IN p_offset INT
)
BEGIN
    SELECT 
        eventId,
        deviceId,
        eventType,
        payload,
        metadata,
        createdAt,
        processedAt
    FROM events
    WHERE deviceId = p_deviceId
      AND deletedAt IS NULL
    ORDER BY createdAt DESC
    LIMIT p_limit OFFSET p_offset;
END //

-- Get device status (online/offline)
CREATE PROCEDURE GetDeviceStatus(
    IN p_deviceId VARCHAR(32)
)
BEGIN
    SELECT 
        d.deviceId,
        d.name,
        d.status,
        d.lastSeen,
        IF(d.lastSeen > DATE_SUB(NOW(), INTERVAL 5 MINUTE), 'online', 'offline') as isOnline,
        COUNT(e.eventId) as eventCount,
        MAX(e.createdAt) as lastEventAt
    FROM devices d
    LEFT JOIN events e ON d.deviceId = e.deviceId
    WHERE d.deviceId = p_deviceId
    GROUP BY d.deviceId;
END //

DELIMITER ;

-- =============================================================================
-- VIEWS (Proyecciones de lectura)
-- =============================================================================

CREATE OR REPLACE VIEW device_status_view AS
SELECT 
    d.deviceId,
    d.name,
    d.location,
    d.status,
    d.lastSeen,
    IF(d.lastSeen > DATE_SUB(NOW(), INTERVAL 5 MINUTE), 'online', 'offline') as isOnline,
    COUNT(e.eventId) as totalEvents,
    MAX(e.createdAt) as lastEventAt,
    SUM(CASE WHEN e.createdAt > DATE_SUB(NOW(), INTERVAL 1 HOUR) THEN 1 ELSE 0 END) as eventsLastHour
FROM devices d
LEFT JOIN events e ON d.deviceId = e.deviceId
GROUP BY d.deviceId;

-- =============================================================================
-- INDEXES ADICIONALES (Performance tuning)
-- =============================================================================

CREATE INDEX idx_events_device_time ON events(deviceId, createdAt DESC);
CREATE INDEX idx_events_type_time ON events(eventType, createdAt DESC);

-- =============================================================================
-- FIN SCHEMA
-- =============================================================================

COMMIT;

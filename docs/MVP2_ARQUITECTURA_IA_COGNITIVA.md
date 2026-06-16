# MVP#2: JARVIS - Arquitectura de Capa Cognitiva de IA

**Fecha**: Mayo 28, 2026  
**Versión**: 1.0 - Arquitectura Estratégica  
**Estado**: Diseño Preliminar (Pre-Implementación)

---

## 📋 TABLA DE CONTENIDOS

1. [Visión General](#visión-general)
2. [Principios Fundamentales](#principios-fundamentales)
3. [Arquitectura de Alto Nivel](#arquitectura-de-alto-nivel)
4. [Capas del Sistema](#capas-del-sistema)
5. [AI Gateway - Núcleo](#ai-gateway-núcleo)
6. [Context Layer](#context-layer)
7. [Memory Layer](#memory-layer)
8. [Tool Layer](#tool-layer)
9. [MCP Implementation](#mcp-implementation)
10. [Multi-Modal Integration](#multi-modal-integration)
11. [Security & RBAC](#security--rbac)
12. [Automatizaciones Cognitivas](#automatizaciones-cognitivas)
13. [APIs & Contratos](#apis--contratos)
14. [Estructura de Carpetas](#estructura-de-carpetas)
15. [Roadmap Detallado](#roadmap-detallado)
16. [Riesgos & Mitigaciones](#riesgos--mitigaciones)

---

## VISIÓN GENERAL

### El Problema
MVP#1 tiene **eventos y automatización**, pero **sin inteligencia**. Las reglas son estáticas: "Si temperatura > 30, activa ventilador". Funciona, pero no piensa.

### La Solución: MVP#2
Integrar una **IA cognitiva** como capa central que:

- **Entiende** el estado del sistema en tiempo real
- **Consulta** sensores, eventos y historial
- **Analiza** patrones y anomalías
- **Decide** automáticamente qué acciones ejecutar
- **Aprende** del historial para mejorar decisiones
- **Comunica** en lenguaje natural sus acciones

### Diferencia Crítica
```
MVP#1 (Estático)
"Si temperatura > 30 → enciende ventilador"

MVP#2 (Cognitivo)
Usuario: "Mantén la temperatura cómoda"
IA: "Entendido. Monitoreando. Temperatura actual 28°C. 
     Si sube a 30°C, activaré ventilador. 
     Según historial, en 15 min sube 2°C. 
     Preactivaré a las 14:55 para anticiparme."
```

---

## PRINCIPIOS FUNDAMENTALES

### 1. **Agnóstico a Proveedor de IA**
- No depender de OpenAI exclusivamente
- Soportar: OpenAI, GPT-5, Gemini, Claude, Ollama, DeepSeek, Llama, Qwen
- Estrategia: **Adapter Pattern** para cada proveedor

### 2. **Capa Cognitiva Independiente**
- IA como servicio separado (microservicio)
- Integración mediante APIs REST + gRPC
- No incrustada en cada servicio

### 3. **Desacoplamiento Total del Hardware**
- Tools agnósticas (interfaces, no implementaciones)
- Hardware específico detrás de capa de abstracción
- ESP32 es **implementación**, no requisito

### 4. **Contexto Disponible Automáticamente**
- IA carga sin intervención manual
- `/context` folder con toda la info del proyecto
- Self-describing APIs

### 5. **Decisiones Controladas y Auditadas**
- RBAC para permisos de IA
- Validación antes de ejecutar acciones peligrosas
- Audit log completo de cada decisión

### 6. **Multi-Modal por Diseño**
- Texto, Audio, Imagen, Eventos convergen en mismo pipeline
- No agregar multimodalidad después
- Arquitectura preparada desde hoy

---

## ARQUITECTURA DE ALTO NIVEL

```mermaid
graph TB
    subgraph "User Interface Layer"
        TEXT["📝 Texto"]
        AUDIO["🎤 Audio"]
        IMAGE["📸 Imagen"]
        DASHBOARD["📊 Dashboard"]
    end

    subgraph "AI Cognitive Layer"
        GATEWAY["🧠 AI Gateway<br/>(Multi-Proveedor)"]
        ORCHESTRATOR["🎯 AI Orchestrator<br/>(Decisión & Flujo)"]
        REASONER["💭 Reasoning Engine<br/>(SpEL Avanzado)"]
    end

    subgraph "Context & Memory"
        CONTEXT["📚 Context Layer<br/>(Project State)"]
        MEMORY["🧠 Memory System<br/>(Short/Long Term)"]
    end

    subgraph "Tool Abstraction Layer"
        TOOLS["🔧 Tool Layer<br/>(Desacoplada)"]
        MCP["🔌 MCP Server<br/>(Normalización)"]
    end

    subgraph "Backend Services"
        DEVICE["📱 Device Service"]
        EVENT["⚡ Event Service"]
        AUTOMATION["⚙️ Automation Service"]
        SENSOR["📡 Sensor Data"]
    end

    subgraph "Persistence Layer"
        MYSQL["🗄️ MySQL<br/>(Memory + History)"]
        REDIS["⚡ Redis<br/>(Cache + STM)"]
    end

    TEXT --> GATEWAY
    AUDIO --> GATEWAY
    IMAGE --> GATEWAY
    DASHBOARD --> GATEWAY

    GATEWAY --> ORCHESTRATOR
    ORCHESTRATOR --> REASONER

    REASONER --> CONTEXT
    REASONER --> MEMORY
    REASONER --> TOOLS

    TOOLS --> MCP
    MCP --> DEVICE
    MCP --> EVENT
    MCP --> AUTOMATION
    MCP --> SENSOR

    CONTEXT --> MYSQL
    MEMORY --> MYSQL
    MEMORY --> REDIS

    DEVICE --> MYSQL
    EVENT --> MYSQL
    AUTOMATION --> MYSQL

    style GATEWAY fill:#ff6b6b
    style ORCHESTRATOR fill:#ff8c42
    style REASONER fill:#ffd93d
    style TOOLS fill:#6bcf7f
    style MCP fill:#4d96ff
```

---

## CAPAS DEL SISTEMA

### 1. **User Interface Layer**
Punto de entrada múltiple para IA:

| Canal | Proveedor | Procesamiento | Salida |
|-------|-----------|---------------|--------|
| Texto | DirectX | JSON REST | Directo al Gateway |
| Audio | Azure Speech to Text | WAV → Transcripción | AL Gateway como texto |
| Imagen | Azure Vision / OpenAI Vision | PNG/JPG → Descripción | AL Gateway como contexto |
| Eventos | Event Bus | JSON Events | AL Gateway como datos |
| Dashboard | React WebSocket | UI → Acciones | AL Gateway como comandos |

### 2. **AI Cognitive Layer** ⭐
El corazón del MVP#2:

#### a) **AI Gateway** (Puerto 8087)
```
Responsabilidades:
- Enrutar a proveedor correcto
- Normalizar requests/responses
- Rate limiting y caching
- Timeout handling
- Fallback entre proveedores
```

#### b) **AI Orchestrator**
```
Responsabilidades:
- Determinar flujo de decisión
- Coordinación entre herramientas
- Manejo de contexto dinámico
- Validación de acciones antes de ejecutar
```

#### c) **Reasoning Engine**
```
Responsabilidades:
- Ejecutar lógica condicional avanzada
- Analizar patrones en datos
- Generar automatizaciones
- Explicar decisiones (explainability)
```

### 3. **Context & Memory Layer**
Sistema dual de información:

**Context Layer**: Estado estático/semi-estático
- Arquitectura actual
- APIs disponibles
- Hardware mapeado
- Contratos conocidos

**Memory Layer**: Información dinámica
- Short Term: Conversación actual (Redis)
- Long Term: Historial persistente (MySQL)
- Project Memory: Decisiones anteriores
- Event Memory: Patrón de eventos

### 4. **Tool Abstraction Layer**
Herramientas desacopladas del hardware:

```
Tool (Interfaz)
    ↓
MCP Adapter (Normalización)
    ↓
Backend Service (Implementación)
    ↓
Hardware (ESP32, Relay, LED, etc)
```

### 5. **Backend Services** (MVP#1)
Servicios existentes que IA utiliza:
- Device Service (estado dispositivos)
- Event Service (historial eventos)
- Automation Service (crear reglas)

---

## AI GATEWAY - NÚCLEO

### Diseño Multi-Proveedor

```java
// AIGateway.java - Enrutador inteligente
public class AIGateway {
    private Map<AIProvider, AIClient> providers;
    
    public AIResponse process(AIRequest request) {
        AIProvider selected = selectProvider(request);
        
        return providers.get(selected)
            .sendRequest(request)
            .map(this::normalizeResponse)
            .onErrorFallback(nextProvider);
    }
}
```

### Soportar Múltiples Proveedores

| Proveedor | Implementación | Latencia | Costo | Características |
|-----------|---------------|----------|-------|-----------------|
| OpenAI | API REST | 0.5-2s | $$ | Generación texto, Vision (GPT-4V) |
| Gemini | API REST | 0.3-1s | $ | Multimodal nativo, Video |
| Claude | API REST | 0.5-2s | $$ | Razonamiento profundo, Context 200K |
| Ollama | Local | <100ms | Gratis | Privado, Latencia baja |
| DeepSeek | API REST | 0.3-1s | $ | Eficiente, Open Source compatible |
| Llama 2 | Local/API | 0.2-1s | Gratis | Open Source, Customizable |

### Estrategia de Selección Automática

```mermaid
graph TD
    REQUEST["Incoming Request"]
    CHECK1{"Requiere Visión?"}
    CHECK2{"Privado Requerido?"}
    CHECK3{"Presupuesto Disponible?"}
    
    CHECK1 -->|Sí| GEMINI["→ Gemini"]
    CHECK1 -->|No| CHECK2
    
    CHECK2 -->|Sí| OLLAMA["→ Ollama Local"]
    CHECK2 -->|No| CHECK3
    
    CHECK3 -->|Bajo| DEEPSEEK["→ DeepSeek"]
    CHECK3 -->|Alto| OPENAI["→ OpenAI"]
    
    style GEMINI fill:#4285f4
    style OLLAMA fill:#00d000
    style DEEPSEEK fill:#ff6b6b
    style OPENAI fill:#10a37f
```

### Configuración (YAML)

```yaml
# config/ai-providers.yml
ai:
  gateway:
    port: 8087
    timeout: 30s
    cache: true
    cache-ttl: 5m
    
  providers:
    openai:
      enabled: true
      api-key: ${OPENAI_API_KEY}
      model: gpt-4-turbo
      temperature: 0.7
      max-tokens: 4096
      priority: 2
      
    gemini:
      enabled: true
      api-key: ${GEMINI_API_KEY}
      model: gemini-pro-vision
      temperature: 0.7
      priority: 1
      
    ollama:
      enabled: true
      endpoint: http://localhost:11434
      model: mistral
      temperature: 0.5
      priority: 0
      fallback-enabled: true
      
    claude:
      enabled: false
      api-key: ${CLAUDE_API_KEY}
      model: claude-3-opus
      temperature: 0.7
      priority: 3

  reasoning:
    engine: spel-advanced
    max-iterations: 10
    timeout: 60s
    
  security:
    rate-limit: 100/min
    max-tokens-per-day: 1000000
    allowed-actions: [READ, ANALYZE, CREATE_AUTOMATION]
    dangerous-actions: [DELETE_DEVICE, DISABLE_SAFETY, MODIFY_MEMORY]
```

---

## CONTEXT LAYER

### Propósito
IA carga automáticamente toda la información necesaria sin consultar manualmente cada servicio.

### Estructura de Carpeta `/context`

```
context/
├── project_context.md         # Descripción general, objetivos, visión
├── architecture.md             # Diagramas, componentes, relaciones
├── hardware_map.md             # Dispositivos, pines, capacidades
├── api_contracts.md            # Endpoints, schemas, contratos
├── current_state.md            # Estado actual del sistema (dinámico)
├── memory.md                   # Sistema de memoria (instrucciones)
├── roadmap.md                  # MVP roadmap y próximos pasos
├── security_policies.md        # RBAC, permisos, límites
├── event_schema.md             # Tipos de eventos soportados
└── tool_definitions.json       # Definición formal de tools
```

### Contenido Detallado

#### `project_context.md`
```markdown
# JARVIS - Project Context

## Overview
JARVIS es un sistema IoT inteligente que integra sensores de proximidad,
detección de claps, temperatura y permite automatización basada en reglas.

## Objetivos MVP#1 (✅ Completado)
- [x] Event sourcing
- [x] Device management
- [x] Static automation rules
- [x] AI proxy (mock)
- [x] Event simulation

## Objetivos MVP#2 (🚀 En Desarrollo)
- [ ] AI Cognitive Layer
- [ ] Multi-modal input
- [ ] Natural language rule creation
- [ ] Smart automation
- [ ] Context persistence

## Objetivo Final
Sistema domótico inteligente que entiende la intención del usuario
y ejecuta acciones anticipadas sin programación explícita.

## Team
- Architecture: [Usuario]
- Hardware: ESP32-based
- Backend: Spring Boot + Java 21
- Database: MySQL 8.0
- AI: Multi-provider (OpenAI, Gemini, Ollama)
```

#### `architecture.md`
```markdown
# System Architecture

## Microservices
1. **Event Service** (8082) - Event sourcing
2. **Device Service** (8081) - Device management
3. **Automation Service** (8083) - Rule engine
4. **AI Service** (8085) - AI proxy (MVP#1)
5. **AI Gateway** (8087) - AI Cognitive Layer (MVP#2) ⭐
6. **Nginx Gateway** (8080) - API Gateway
7. **User Service** (8084) - Auth & User management

## Data Flow
```
User Input
  ↓
Nginx Gateway (8080)
  ↓
AI Gateway (8087) ⭐
  ↓
Tool Layer (MCP)
  ↓
Backend Services (8081-8085)
  ↓
MySQL + Redis
  ↓
Hardware (ESP32)
```

## Communication
- REST: Synchronous request/response
- Spring Events: Async pub/sub
- MCP: Tool standardization
- WebSocket: Real-time updates (future)
```

#### `hardware_map.md`
```markdown
# Hardware Mapping

## ESP32 DevKit v1
- Clap Detection: ADC-pin 36 (sensitive)
- Motion: GPIO 13 (PIR sensor)
- Temperature: I2C (DHT22)
- Relay: GPIO 5 (device control)
- LED Status: GPIO 2 (RGB)
- Button: GPIO 0 (reset/control)

## Capabilities
- WiFi: 802.11 b/g/n
- BLE: 4.2
- Max current: 160mA
- Operating temp: 0-40°C

## Constraints
- Memory: 320KB
- Storage: 4MB
- Latency: 100-500ms to cloud
- Battery: USB-powered (no battery in MVP#1)

## Future Hardware
- Distance sensor (HC-SR04): GPIO 12/14
- Humidity: I2C secondary
- Light sensor: ADC-pin 35
```

#### `api_contracts.md`
```markdown
# API Contracts

## Event Service API
```json
{
  "POST /api/v1/events": {
    "request": {
      "eventId": "evt_1234567890_abc123",
      "deviceId": "esp32_01",
      "eventType": "sound.clap_detected",
      "payload": {
        "confidence": 0.95,
        "frequency": 450
      },
      "metadata": {
        "source": "esp32_firmware",
        "timestamp": "2026-05-28T14:30:00Z"
      }
    },
    "response": {
      "eventId": "evt_1234567890_abc123",
      "status": "recorded",
      "processedBy": ["automation_service"]
    }
  }
}
```

(... más endpoints documentados)
```

#### `current_state.md` (Generado Dinámicamente)
```markdown
# Current System State

Generated: 2026-05-28T14:30:00Z

## Active Devices
- esp32_01: ONLINE, Temperature 24.5°C, Last seen 2s ago
- esp32_02: OFFLINE, Last seen 5m ago

## Recent Events (Last Hour)
- sound.clap_detected: 12 events, confidence avg 0.87
- motion.detected: 5 events
- temperature.changed: 3 events

## Active Automations
- Rule 1: "If temperature > 30, activate fan" - Last executed: 2h ago
- Rule 2: "If clap detected 3x, turn on lights" - Never executed

## System Health
- Event Service: ✅ Healthy
- Device Service: ✅ Healthy
- Automation Service: ✅ Healthy
- Database: ✅ Healthy (45GB/100GB)
```

#### `tool_definitions.json`
```json
{
  "tools": [
    {
      "name": "read_temperature",
      "description": "Read current temperature from DHT22 sensor",
      "parameters": {
        "device_id": "esp32_01",
        "unit": "celsius|fahrenheit"
      },
      "returns": {
        "temperature": 24.5,
        "unit": "celsius",
        "timestamp": "2026-05-28T14:30:00Z"
      },
      "permissions": ["SENSOR_READ"],
      "dangerous": false
    },
    {
      "name": "turn_on_relay",
      "description": "Activate relay connected to device",
      "parameters": {
        "device_id": "esp32_01",
        "relay_id": "relay_01",
        "duration_ms": 5000
      },
      "returns": {
        "success": true,
        "relay_state": "ON",
        "timestamp": "2026-05-28T14:30:00Z"
      },
      "permissions": ["RELAY_CONTROL"],
      "dangerous": true,
      "requires_confirmation": true
    }
  ]
}
```

---

## MEMORY LAYER

### Diseño de Sistema de Memoria

```mermaid
graph TB
    INPUT["Entrada de IA"]
    
    STM["🟢 Short Term Memory<br/>Redis | 1 hora"]
    LTM["🟠 Long Term Memory<br/>MySQL | Persistente"]
    PM["🟡 Project Memory<br/>Archivos | Estático"]
    EM["🔴 Event Memory<br/>MySQL | Events table"]
    
    INPUT --> STM
    STM -.->|Overflow| LTM
    
    INPUT --> PM
    INPUT --> EM
    
    QUERY["Consulta IA"]
    QUERY --> STM
    QUERY --> LTM
    QUERY --> PM
    QUERY --> EM
    
    RESPONSE["Respuesta Enriquecida"]
    
    STM --> RESPONSE
    LTM --> RESPONSE
    PM --> RESPONSE
    EM --> RESPONSE
    
    style STM fill:#90EE90
    style LTM fill:#FFB347
    style PM fill:#FFFFE0
    style EM fill:#FF6B6B
```

### 1. Short Term Memory (STM)
**Almacenamiento**: Redis
**TTL**: 1 hora
**Contenido**: Conversación actual, decisiones recientes, contexto de ejecución

```redis
# Estructura
stm:session:{session_id}:conversation = [
  {
    "role": "user",
    "content": "Mantén la temperatura cómoda",
    "timestamp": "2026-05-28T14:30:00Z"
  },
  {
    "role": "assistant",
    "content": "Entendido. Monitorearé la temperatura...",
    "timestamp": "2026-05-28T14:30:05Z"
  }
]

stm:session:{session_id}:decisions = [
  {
    "action": "activate_fan",
    "reason": "Temperature reached 31.2°C",
    "timestamp": "2026-05-28T14:35:00Z",
    "result": "success"
  }
]

stm:session:{session_id}:context = {
  "current_temp": 28.5,
  "target_temp": 24,
  "fan_status": "ON",
  "estimated_time_to_target": 300
}
```

### 2. Long Term Memory (LTM)
**Almacenamiento**: MySQL
**Tabla**: `ai_memory_long_term`
**Retención**: Indefinida (con rotación opcional)

```sql
CREATE TABLE ai_memory_long_term (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    memory_id VARCHAR(64) UNIQUE,
    session_id VARCHAR(64),
    user_id BIGINT,
    
    -- Metadata
    event_type ENUM('DECISION', 'LEARNING', 'PATTERN', 'INSIGHT'),
    category VARCHAR(50),
    
    -- Content
    content JSON,
    context JSON,
    outcome VARCHAR(50),
    
    -- Timestamps
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    accessed_at TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Index
    INDEX (user_id, event_type, created_at)
) PARTITION BY RANGE(YEAR(created_at)) (
    PARTITION p2026 VALUES LESS THAN (2027),
    PARTITION p2027 VALUES LESS THAN (2028),
    PARTITION p_future VALUES LESS THAN MAXVALUE
);

-- Ejemplo de decisión guardada
INSERT INTO ai_memory_long_term (
    memory_id, user_id, event_type, category, content, outcome
) VALUES (
    'mem_mem_2026052814300001',
    1,
    'DECISION',
    'climate_control',
    '{
        "trigger": "temperature_threshold_reached",
        "condition": "temp > 30",
        "action": "activate_fan",
        "duration": 300000,
        "reason": "User requested comfort maintenance"
    }',
    'SUCCESSFUL'
);
```

### 3. Project Memory (PM)
**Almacenamiento**: Archivos en `/context`
**Formato**: Markdown + JSON
**Actualización**: Manual + Auto (cuando cambia arquitectura)

- Estático por diseño
- Usado como referencia inicial
- Cargado al inicio del AI Gateway
- Generado automáticamente por CI/CD

### 4. Event Memory (EM)
**Almacenamiento**: MySQL `events` table (MVP#1)
**Retención**: Indefinida
**Propósito**: Análisis de patrones a largo plazo

```sql
-- Consulta ejemplo: Patrón de claps por hora
SELECT 
    HOUR(created_at) as hour,
    COUNT(*) as clap_count,
    AVG(JSON_EXTRACT(payload, '$.confidence')) as avg_confidence
FROM events
WHERE device_id = 'esp32_01'
    AND event_type = 'sound.clap_detected'
    AND created_at > DATE_SUB(NOW(), INTERVAL 30 DAY)
GROUP BY HOUR(created_at)
ORDER BY clap_count DESC;

-- Patrón: Más claps entre 10-12 (usuario probando)
-- Acción IA: No registrar automatizaciones durante esas horas
```

### Actualización y Consulta

```java
// AIMemoryService.java
public class AIMemoryService {
    
    // Guardar en STM (conversación actual)
    public void recordShortTermMemory(String sessionId, String role, String content) {
        redisClient.pushToList(
            "stm:session:" + sessionId + ":conversation",
            new Message(role, content, Instant.now())
        );
    }
    
    // Guardar en LTM (decisión importante)
    public void recordLongTermMemory(long userId, AIDecision decision) {
        mysqlClient.insert("ai_memory_long_term", new LongTermMemory(
            generateMemoryId(),
            userId,
            "DECISION",
            decision.getCategory(),
            decision.getContent(),
            decision.getOutcome()
        ));
    }
    
    // Consultar STM + LTM + EM para contexto
    public AIContext getEnrichedContext(String sessionId, long userId) {
        AIContext context = new AIContext();
        
        // STM: Conversación actual
        context.setConversation(
            redisClient.getList("stm:session:" + sessionId + ":conversation")
        );
        
        // LTM: Decisiones similares previas
        context.setPreviousDecisions(
            mysqlClient.queryLTM(userId, "DECISION", 7) // últimos 7 días
        );
        
        // EM: Patrones de eventos
        context.setEventPatterns(
            mysqlClient.queryEventPatterns(userId, 30) // últimos 30 días
        );
        
        return context;
    }
}
```

---

## TOOL LAYER

### Principio de Diseño
Herramientas **agnósticas al hardware**, diseñadas como **interfaces** no implementaciones.

### Tool Categories

#### 1. **Sensor Reading Tools**
```java
// Tool Interface (agnóstico)
@ToolDefinition(name = "read_temperature")
public interface TemperatureSensorTool {
    double readTemperature(String deviceId, String unit);
    SensorMetadata getMetadata();
    boolean isAvailable();
}

// Implementación ESP32 (específica)
@Component
public class ESP32TemperatureTool implements TemperatureSensorTool {
    @Override
    public double readTemperature(String deviceId, String unit) {
        // HTTP call a Device Service
        return deviceService.getDeviceMetric(deviceId, "temperature", unit);
    }
}

// Implementación MQTT (futura)
@Component
public class MQTTTemperatureTool implements TemperatureSensorTool {
    @Override
    public double readTemperature(String deviceId, String unit) {
        // Consultar MQTT broker
        return mqttClient.readLatestValue(deviceId + "/temperature");
    }
}
```

#### 2. **Actuator Control Tools**
```java
@ToolDefinition(name = "activate_relay")
public interface RelayControlTool {
    void activateRelay(String deviceId, String relayId, long durationMs);
    void deactivateRelay(String deviceId, String relayId);
    RelayStatus getStatus(String deviceId, String relayId);
}

@ToolDefinition(name = "turn_on_led")
public interface LEDControlTool {
    void turnOn(String deviceId, String ledId, String color);
    void turnOff(String deviceId, String ledId);
    void blink(String deviceId, String ledId, long intervalMs);
}

@ToolDefinition(name = "display_oled")
public interface OLEDDisplayTool {
    void display(String deviceId, String text, DisplayMode mode);
    void clearDisplay(String deviceId);
    void drawChart(String deviceId, ChartData data);
}
```

#### 3. **Event & State Tools**
```java
@ToolDefinition(name = "get_last_events")
public interface EventQueryTool {
    List<Event> getLastEvents(String deviceId, int limit, Duration timeWindow);
    EventStatistics getEventStatistics(String deviceId, String eventType);
    List<Event> queryEvents(EventFilter filter);
}

@ToolDefinition(name = "get_system_status")
public interface SystemStatusTool {
    SystemStatus getOverallStatus();
    DeviceStatus getDeviceStatus(String deviceId);
    ServiceHealth getServiceHealth();
}

@ToolDefinition(name = "get_device_history")
public interface HistoryTool {
    List<StateChange> getDeviceHistory(String deviceId, Duration timeWindow);
    AnomalyReport detectAnomalies(String deviceId);
    List<Pattern> identifyPatterns(String deviceId, String eventType);
}
```

#### 4. **Automation Management Tools**
```java
@ToolDefinition(name = "create_automation")
public interface AutomationCreationTool {
    String createAutomation(String ruleName, String condition, String action);
    void updateAutomation(String automationId, String newRule);
    void deleteAutomation(String automationId);
    List<Automation> listAutomations(String deviceId);
}

@ToolDefinition(name = "test_automation")
public interface AutomationTestTool {
    TestResult testCondition(String condition, SimulatedData data);
    TestResult dryRun(String automationId);
}
```

#### 5. **Data Analysis Tools**
```java
@ToolDefinition(name = "analyze_trends")
public interface TrendAnalysisTool {
    TrendReport analyzeTrend(String deviceId, String metric, Duration period);
    Forecast forecast(String metric, int forecastHours);
    Correlation findCorrelations(List<String> metrics);
}

@ToolDefinition(name = "generate_insights")
public interface InsightsTool {
    List<Insight> generateInsights(String deviceId);
    List<Recommendation> generateRecommendations(SystemState state);
}
```

### Tool Registry & Discovery

```java
// AIToolRegistry.java
@Component
public class AIToolRegistry {
    private Map<String, ToolDefinition> tools;
    
    @PostConstruct
    public void initialize() {
        // Auto-discover y registrar todos los tools
        registerTool(temperatureSensorTool);
        registerTool(relayControlTool);
        registerTool(ledControlTool);
        registerTool(eventQueryTool);
        registerTool(systemStatusTool);
        // ... etc
    }
    
    public List<ToolDefinition> getAvailableTools(UserContext user) {
        return tools.values().stream()
            .filter(tool -> user.hasPermission(tool.getRequiredPermissions()))
            .collect(Collectors.toList());
    }
    
    public String generateToolsPrompt(UserContext user) {
        // Genera prompt con definiciones de tools para la IA
        return tools.values().stream()
            .filter(t -> user.hasPermission(t.getRequiredPermissions()))
            .map(t -> t.toMarkdownSpec())
            .collect(Collectors.joining("\n"));
    }
}
```

---

## MCP IMPLEMENTATION

### ¿Por qué MCP?

**MCP (Model Context Protocol)** es ideal porque:

1. **Estándar de Facto**: Soportado por Claude, otros modelos compatibles
2. **Agnóstico**: No depende de proveedor específico
3. **Composable**: Tools, Resources, Prompts en un estándar
4. **Seguro**: RBAC, validación integrada
5. **Eficiente**: Caching, batching de requests

### Arquitectura MCP Propuesta

```mermaid
graph LR
    AI["🧠 AI Model<br/>(OpenAI/Gemini/Claude)"]
    MCP_CLIENT["📡 MCP Client<br/>(en AI Gateway)"]
    MCP_SERVER["🔌 MCP Server<br/>(JARVIS)"]
    
    TOOLS["🔧 Tools Endpoint"]
    RESOURCES["📚 Resources Endpoint"]
    PROMPTS["📝 Prompts Endpoint"]
    
    AI <-->|stdio/HTTP| MCP_CLIENT
    MCP_CLIENT <-->|stdio/HTTP| MCP_SERVER
    
    MCP_SERVER -->|Expone| TOOLS
    MCP_SERVER -->|Expone| RESOURCES
    MCP_SERVER -->|Expone| PROMPTS
    
    TOOLS --> TOOL_IMPL["Tool Layer<br/>(Implementaciones)"]
    RESOURCES --> CONTEXT["Context Layer<br/>(Archivos)"]
    PROMPTS --> SYSTEM_PROMPTS["System Prompts"]
    
    style AI fill:#10a37f
    style MCP_CLIENT fill:#4d96ff
    style MCP_SERVER fill:#ff6b6b
    style TOOLS fill:#6bcf7f
    style RESOURCES fill:#ffd93d
    style PROMPTS fill:#ff8c42
```

### Estructura MCP Server

```
mcp-server/
├── src/
│   └── main/
│       └── java/
│           └── com/jarvis/mcp/
│               ├── MCPServer.java              # Servidor principal
│               ├── MCPHandler.java             # Procesador de requests
│               ├── tools/
│               │   ├── ToolRegistry.java       # Registry de tools
│               │   ├── ToolExecutor.java       # Ejecución de tools
│               │   └── ToolDefinitions.java    # Definiciones JSON
│               ├── resources/
│               │   ├── ResourceProvider.java   # Proveedor de resources
│               │   ├── ContextResourceProvider.java
│               │   └── ProjectResourceProvider.java
│               ├── prompts/
│               │   ├── PromptProvider.java     # Proveedor de prompts
│               │   └── SystemPrompts.java      # Prompts del sistema
│               └── security/
│                   ├── MCPAuthenticator.java
│                   └── ToolPermissionValidator.java
├── docker-compose.yml                          # Contenedor MCP
├── pom.xml
└── README.md
```

### MCP Tools Specification

```json
{
  "jsonrpc": "2.0",
  "method": "tools/list",
  "result": {
    "tools": [
      {
        "name": "read_temperature",
        "description": "Read current temperature from sensor",
        "inputSchema": {
          "type": "object",
          "properties": {
            "device_id": {
              "type": "string",
              "description": "Target device ID"
            },
            "unit": {
              "type": "string",
              "enum": ["celsius", "fahrenheit"],
              "default": "celsius"
            }
          },
          "required": ["device_id"]
        }
      },
      {
        "name": "activate_relay",
        "description": "Activate relay (DANGEROUS - requires confirmation)",
        "inputSchema": {
          "type": "object",
          "properties": {
            "device_id": {"type": "string"},
            "relay_id": {"type": "string"},
            "duration_ms": {"type": "integer"}
          },
          "required": ["device_id", "relay_id"]
        },
        "permissions": ["RELAY_CONTROL"],
        "requires_confirmation": true
      },
      {
        "name": "create_automation",
        "description": "Create new automation rule from natural language",
        "inputSchema": {
          "type": "object",
          "properties": {
            "rule_name": {"type": "string"},
            "condition": {"type": "string"},
            "action": {"type": "string"}
          },
          "required": ["rule_name", "condition", "action"]
        },
        "permissions": ["AUTOMATION_CREATE"]
      }
    ]
  }
}
```

### MCP Resources Specification

```json
{
  "jsonrpc": "2.0",
  "method": "resources/list",
  "result": {
    "resources": [
      {
        "uri": "context://project_context",
        "name": "Project Context",
        "mimeType": "text/markdown",
        "description": "Overall project description and goals"
      },
      {
        "uri": "context://architecture",
        "name": "System Architecture",
        "mimeType": "text/markdown",
        "description": "Architecture diagrams and components"
      },
      {
        "uri": "context://current_state",
        "name": "Current System State",
        "mimeType": "application/json",
        "description": "Real-time system status (auto-updated)"
      },
      {
        "uri": "context://hardware_map",
        "name": "Hardware Mapping",
        "mimeType": "text/markdown",
        "description": "Pinout and hardware specifications"
      },
      {
        "uri": "history://events",
        "name": "Recent Events History",
        "mimeType": "application/json",
        "description": "Last 100 events with analysis"
      },
      {
        "uri": "memory://long_term",
        "name": "Long Term Memory",
        "mimeType": "application/json",
        "description": "Previous decisions and learning"
      }
    ]
  }
}
```

### MCP Prompts Specification

```json
{
  "jsonrpc": "2.0",
  "method": "prompts/list",
  "result": {
    "prompts": [
      {
        "name": "system_instructions",
        "description": "Core system prompt for JARVIS AI",
        "arguments": []
      },
      {
        "name": "analyze_device_status",
        "description": "Analyze device status and recommend actions",
        "arguments": [
          {"name": "device_id", "description": "Device to analyze"}
        ]
      },
      {
        "name": "create_automation_from_intent",
        "description": "Convert user intent to automation rule",
        "arguments": [
          {"name": "user_intent", "description": "What user wants"}
        ]
      },
      {
        "name": "detect_anomalies",
        "description": "Analyze events for anomalies",
        "arguments": [
          {"name": "time_window", "description": "How far back to analyze"}
        ]
      }
    ]
  }
}
```

### System Prompt (MCP)

```
You are JARVIS, an intelligent home automation system.

## Context
- Project: Smart home with ESP32 devices, event sourcing, automation rules
- Architecture: Microservices-based with AI cognitive layer
- Your role: Understand user intent, analyze system state, execute actions

## Capabilities
You have access to:
- Real-time sensor data
- Event history and patterns
- Device status
- Previous decisions (memory)
- Tool execution (read sensors, control devices, create automations)

## Constraints
- You CANNOT execute dangerous actions without explicit confirmation
- You MUST explain your reasoning
- You SHOULD learn from previous decisions
- You SHOULD anticipate user needs based on patterns

## How to Use Tools
1. Analyze the situation
2. Check current state using available tools
3. Form a decision with reasoning
4. If action is needed, call appropriate tool
5. Log decision in memory for future learning

## Example Workflow
User: "Mantén la temperatura cómoda"
→ Check current temperature (read_temperature)
→ Analyze temperature trend (analyze_trends)
→ If > 28°C, activate cooling (activate_relay)
→ Set automation rule (create_automation)
→ Report decision to user
```

### Implementación MCP Server (Código)

```java
// MCPServer.java
@SpringBootApplication
public class MCPServer {
    
    @Value("${mcp.port:9000}")
    private int port;
    
    @Value("${mcp.transport:stdio}")
    private String transport;
    
    @Bean
    public MCPHandler mcpHandler(
        ToolRegistry toolRegistry,
        ResourceProvider resourceProvider,
        PromptProvider promptProvider,
        ToolExecutor executor
    ) {
        return new MCPHandler(toolRegistry, resourceProvider, promptProvider, executor);
    }
    
    @Bean
    public MCPTransport mcpTransport() {
        if ("http".equals(transport)) {
            return new HTTPMCPTransport(port);
        } else {
            return new StdioMCPTransport();
        }
    }
}

// MCPHandler.java
@Component
public class MCPHandler {
    
    @Autowired private ToolRegistry toolRegistry;
    @Autowired private ResourceProvider resourceProvider;
    @Autowired private PromptProvider promptProvider;
    @Autowired private ToolExecutor executor;
    
    public MCPResponse handleRequest(MCPRequest request) {
        switch (request.getMethod()) {
            case "tools/list":
                return handleToolsList();
            
            case "tools/call":
                return handleToolCall(request);
            
            case "resources/list":
                return handleResourcesList();
            
            case "resources/read":
                return handleResourceRead(request);
            
            case "prompts/list":
                return handlePromptsList();
            
            case "prompts/get":
                return handlePromptGet(request);
            
            default:
                return MCPResponse.error("Unknown method: " + request.getMethod());
        }
    }
    
    private MCPResponse handleToolsList() {
        return MCPResponse.success(toolRegistry.getAllTools());
    }
    
    private MCPResponse handleToolCall(MCPRequest request) {
        String toolName = request.getParam("name");
        Map<String, Object> arguments = request.getParam("arguments");
        
        // Validar permisos
        if (!hasPermission(toolName)) {
            return MCPResponse.error("Permission denied for tool: " + toolName);
        }
        
        // Ejecutar tool
        Object result = executor.execute(toolName, arguments);
        
        return MCPResponse.success(result);
    }
    
    private MCPResponse handleResourcesList() {
        return MCPResponse.success(resourceProvider.listResources());
    }
    
    private MCPResponse handleResourceRead(MCPRequest request) {
        String uri = request.getParam("uri");
        String content = resourceProvider.readResource(uri);
        
        return MCPResponse.success(Map.of(
            "uri", uri,
            "content", content
        ));
    }
}
```

---

## MULTI-MODAL INTEGRATION

### Flujo Multimodal

```mermaid
graph TB
    TEXT["📝 Text Input"]
    AUDIO["🎤 Audio Input"]
    IMAGE["📸 Image Input"]
    EVENTS["⚡ Event Stream"]
    
    STT["🎤→📝 Speech to Text<br/>(Azure Speech API)"]
    VISION["📸→📝 Vision Analysis<br/>(OpenAI Vision/Gemini)"]
    EVENT_NLU["⚡→📝 Event Description<br/>(Pattern Extraction)"]
    
    AUDIO --> STT
    IMAGE --> VISION
    EVENTS --> EVENT_NLU
    
    TEXT --> CONSOLIDATE["Consolidate to Text"]
    STT --> CONSOLIDATE
    VISION --> CONSOLIDATE
    EVENT_NLU --> CONSOLIDATE
    
    CONSOLIDATE --> AI_GATEWAY["🧠 AI Gateway<br/>(Single Entry Point)"]
    
    AI_GATEWAY --> REASONING["💭 Reasoning Engine"]
    REASONING --> TOOLS["🔧 Tool Execution"]
    TOOLS --> ACTION["✅ System Action"]
    
    ACTION --> RESPONSE["📤 Response"]
    RESPONSE --> TEXT_OUT["📝 Text Response"]
    RESPONSE --> AUDIO_OUT["🎤 Voice Response<br/>(Future: MVP#3)"]
    RESPONSE --> VISUAL_OUT["📊 Visual Response<br/>(Dashboard/OLED)"]
```

### 1. Text Input (MVP#2)
```java
// TextInputHandler.java
@RestController
@RequestMapping("/api/v1/ai/input/text")
public class TextInputHandler {
    
    @PostMapping
    public AIResponse handleTextInput(@RequestBody TextInputRequest request) {
        String userText = request.getText();
        String sessionId = request.getSessionId();
        
        // Procesar directamente al AI Gateway
        return aiGateway.process(
            AIRequest.builder()
                .sessionId(sessionId)
                .input(userText)
                .inputType(InputType.TEXT)
                .metadata(request.getMetadata())
                .build()
        );
    }
}

// Ejemplo
POST /api/v1/ai/input/text
{
  "text": "Mantén la temperatura cómoda",
  "sessionId": "session_12345"
}

Response:
{
  "understanding": "User wants automatic temperature control",
  "currentState": {
    "temperature": 28.5,
    "targetTemperature": 24
  },
  "plannedAction": "Activate fan and create automation rule",
  "automationCreated": "temp_comfort_automation",
  "message": "Entendido. He activado el ventilador y creado una regla..."
}
```

### 2. Audio Input (MVP#3 - Preparado en MVP#2)
```java
// AudioInputHandler.java
@RestController
@RequestMapping("/api/v1/ai/input/audio")
public class AudioInputHandler {
    
    @PostMapping(consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public AIResponse handleAudioInput(
        @RequestBody byte[] audioData,
        @RequestParam String language,
        @RequestParam String sessionId
    ) {
        // 1. Speech to Text
        String transcript = speechService.transcribeAudio(audioData, language);
        
        // 2. Process as text
        AIRequest request = AIRequest.builder()
            .sessionId(sessionId)
            .input(transcript)
            .inputType(InputType.TEXT) // Convertido a texto
            .metadata(Map.of(
                "originalInputType", "AUDIO",
                "language", language,
                "confidence", speechService.getConfidence()
            ))
            .build();
        
        // 3. Generate voice response
        AIResponse response = aiGateway.process(request);
        
        // 4. Text to Speech
        byte[] audioResponse = speechService.synthesizeAudio(
            response.getMessage(),
            language
        );
        
        response.setAudioResponse(audioResponse);
        return response;
    }
}
```

### 3. Image Input (MVP#3 - Preparado en MVP#2)
```java
// ImageInputHandler.java
@RestController
@RequestMapping("/api/v1/ai/input/image")
public class ImageInputHandler {
    
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AIResponse handleImageInput(
        @RequestParam MultipartFile image,
        @RequestParam String query,
        @RequestParam String sessionId
    ) {
        // 1. Vision Analysis
        String imageDescription = visionService.analyzeImage(image);
        
        // 2. Combine with query
        String combinedInput = String.format(
            "Image context: %s\nUser query: %s",
            imageDescription,
            query
        );
        
        // 3. Process
        AIRequest request = AIRequest.builder()
            .sessionId(sessionId)
            .input(combinedInput)
            .inputType(InputType.TEXT) // Procesado como contexto
            .metadata(Map.of(
                "originalInputType", "IMAGE",
                "imageUrl", imageDescription,
                "imageAnalysis", imageDescription
            ))
            .build();
        
        return aiGateway.process(request);
    }
}
```

### 4. Event Stream Input (MVP#2)
```java
// EventStreamInputHandler.java
@Component
public class EventStreamInputHandler {
    
    @EventListener
    public void handleEventCreatedEvent(EventCreatedEvent event) {
        // Cuando hay un evento nuevo, considerarlo como input para IA
        
        String eventDescription = String.format(
            "Evento: %s en dispositivo %s con valor %s",
            event.getEventType(),
            event.getDeviceId(),
            event.getPayload()
        );
        
        // Determinar si es interesante para IA
        if (shouldProcessEvent(event)) {
            AIRequest request = AIRequest.builder()
                .sessionId("system_" + event.getEventId())
                .input(eventDescription)
                .inputType(InputType.EVENT)
                .metadata(Map.of(
                    "eventId", event.getEventId(),
                    "deviceId", event.getDeviceId(),
                    "timestamp", event.getTimestamp()
                ))
                .isSystemTriggered(true)
                .build();
            
            // Procesar asincronamente
            aiGatewayAsync.process(request);
        }
    }
    
    private boolean shouldProcessEvent(EventCreatedEvent event) {
        // Filtrar eventos que merecen análisis de IA
        return event.getEventType().equals("temperature.changed")
            || event.getEventType().equals("motion.detected")
            || event.getEventType().equals("sound.clap_detected");
    }
}
```

---

## SECURITY & RBAC

### Modelo de Seguridad

```yaml
# config/security-model.yml
roles:
  admin:
    permissions:
      - SENSOR_READ_ALL
      - RELAY_CONTROL_ALL
      - AUTOMATION_MANAGE_ALL
      - AI_CONFIG
      - DELETE_DEVICE
      - MEMORY_PURGE
    
  user:
    permissions:
      - SENSOR_READ_OWN
      - RELAY_CONTROL_OWN
      - AUTOMATION_MANAGE_OWN
      - AI_CHAT
      - CREATE_AUTOMATION
    
  viewer:
    permissions:
      - SENSOR_READ_OWN
      - AUTOMATION_VIEW_OWN
      - AI_CHAT_LIMITED  # Sin acceso a tools peligrosos

dangerous_actions:
  - name: DELETE_DEVICE
    requires: admin
    requires_confirmation: true
    audit_log: true
    
  - name: RELAY_CONTROL
    requires: user+
    requires_confirmation: false
    audit_log: true
    rate_limit: 100/hour
    
  - name: MODIFY_MEMORY
    requires: admin
    requires_confirmation: true
    audit_log: true
    
  - name: DISABLE_SAFETY
    requires: admin
    requires_confirmation: true
    audit_log: true

action_limits:
  relay_activation:
    max_duration: 3600000  # 1 hora
    max_per_hour: 100
  automation_creation:
    max_per_day: 50
    max_conditions: 5
  ai_tool_calls:
    max_per_minute: 30
    max_per_day: 1000
```

### Implementación RBAC

```java
// AIActionValidator.java
@Component
public class AIActionValidator {
    
    public ValidationResult validateAction(
        String action,
        UserContext user,
        Map<String, Object> parameters
    ) {
        // 1. Check permission
        if (!user.hasPermission(action)) {
            return ValidationResult.denied("Permission denied");
        }
        
        // 2. Check dangerous action
        if (isDangerousAction(action)) {
            if (!confirmationProvided(parameters)) {
                return ValidationResult.requiresConfirmation(action);
            }
        }
        
        // 3. Check rate limits
        if (isRateLimited(user, action)) {
            return ValidationResult.denied("Rate limit exceeded");
        }
        
        // 4. Check action-specific validations
        ValidationResult specific = validateActionSpecific(action, parameters);
        if (!specific.isValid()) {
            return specific;
        }
        
        return ValidationResult.approved();
    }
    
    private boolean isDangerousAction(String action) {
        return Arrays.asList(
            "DELETE_DEVICE",
            "DISABLE_SAFETY",
            "MODIFY_MEMORY",
            "RELAY_CONTROL"
        ).contains(action);
    }
    
    private ValidationResult validateActionSpecific(String action, Map<String, Object> params) {
        switch (action) {
            case "RELAY_CONTROL":
                long duration = ((Number) params.get("duration_ms")).longValue();
                if (duration > 3600000) {
                    return ValidationResult.denied("Duration exceeds maximum (1 hour)");
                }
                return ValidationResult.approved();
                
            case "CREATE_AUTOMATION":
                String condition = (String) params.get("condition");
                if (condition.length() > 500) {
                    return ValidationResult.denied("Condition too complex");
                }
                return ValidationResult.approved();
                
            default:
                return ValidationResult.approved();
        }
    }
}

// AuditLogger.java
@Component
public class AuditLogger {
    
    public void logAIAction(
        String action,
        UserContext user,
        Map<String, Object> parameters,
        ActionResult result
    ) {
        auditRepository.save(AuditLog.builder()
            .timestamp(Instant.now())
            .userId(user.getId())
            .action(action)
            .parameters(JSON.stringify(parameters))
            .result(result.getStatus())
            .resultMessage(result.getMessage())
            .ipAddress(user.getIpAddress())
            .userAgent(user.getUserAgent())
            .build()
        );
    }
}
```

---

## AUTOMATIZACIONES COGNITIVAS

### Flujo: Natural Language → Executable Rule

```mermaid
graph LR
    NL["Natural Language<br/>Usuario: 'Si la temp sube,<br/>enciende el ventilador'"]
    
    INTENT["🎯 Intent Extraction<br/>(NLU)"]
    ENTITIES["🏷️ Entity Recognition<br/>(Device, Sensor, Action)"]
    CONDITION["⚖️ Condition Parsing<br/>(temp > threshold)"]
    ACTION["⚡ Action Mapping<br/>(relay_01 ON)"]
    
    VALIDATION["✓ Validation<br/>(Safety checks)"]
    DSL["📝 DSL Compilation<br/>(SpEL Expression)"]
    REGISTER["💾 Register Rule<br/>(Automation Service)"]
    
    NL --> INTENT
    NL --> ENTITIES
    
    INTENT --> CONDITION
    ENTITIES --> CONDITION
    
    CONDITION --> ACTION
    ACTION --> VALIDATION
    
    VALIDATION -->|Valid| DSL
    VALIDATION -->|Invalid| FEEDBACK["❌ Request Clarification"]
    
    DSL --> REGISTER
    REGISTER --> SUCCESS["✅ Rule Created<br/>ID: auto_123"]
    
    style INTENT fill:#6bcf7f
    style ENTITIES fill:#6bcf7f
    style CONDITION fill:#4d96ff
    style ACTION fill:#4d96ff
    style VALIDATION fill:#ffd93d
    style DSL fill:#ff8c42
    style REGISTER fill:#ff6b6b
```

### Implementación

```java
// NaturalLanguageAutomationEngine.java
@Component
public class NaturalLanguageAutomationEngine {
    
    public AutomationCreationResult createFromNaturalLanguage(String userIntent) {
        try {
            // 1. NLU - Extraer intención
            Intent intent = nlUModel.extract(userIntent);
            
            // 2. Entity Recognition - Identificar dispositivos y sensores
            List<Entity> entities = entityRecognizer.recognize(userIntent);
            
            // 3. Condition Parsing
            String condition = parseCondition(userIntent, entities);
            
            // 4. Action Mapping
            String action = mapAction(userIntent, entities);
            
            // 5. Safety Validation
            ValidationResult validation = validateRule(condition, action, entities);
            if (!validation.isValid()) {
                return AutomationCreationResult.requiresClarification(validation.getMessage());
            }
            
            // 6. Compile to SpEL
            String spelExpression = compileToSpEL(condition, action);
            
            // 7. Register
            Automation automation = automationService.createAutomation(
                generateRuleName(userIntent),
                condition,
                action,
                spelExpression
            );
            
            return AutomationCreationResult.success(automation);
            
        } catch (Exception e) {
            return AutomationCreationResult.failure(e.getMessage());
        }
    }
    
    private String parseCondition(String userIntent, List<Entity> entities) {
        // Ejemplos de transformaciones
        String normalized = userIntent
            .replace("mayor que", ">")
            .replace("menor que", "<")
            .replace("igual a", "==")
            .replace("supera", ">")
            .replace("excede", ">");
        
        // Mapear sensores a variables
        for (Entity entity : entities) {
            if (entity.getType() == EntityType.SENSOR) {
                normalized = normalized.replace(
                    entity.getValue(),
                    "payload." + entity.getMappedField()
                );
            }
        }
        
        return normalized;
    }
    
    private String mapAction(String userIntent, List<Entity> entities) {
        // Identificar acciones (enciende, apaga, activa, desactiva)
        if (userIntent.matches(".*enciende.*|.*activa.*|.*prende.*")) {
            Entity device = findEntity(entities, EntityType.DEVICE);
            return "activate_" + device.getMappedId();
        } else if (userIntent.matches(".*apaga.*|.*desactiva.*")) {
            Entity device = findEntity(entities, EntityType.DEVICE);
            return "deactivate_" + device.getMappedId();
        }
        throw new IllegalArgumentException("Action not recognized");
    }
    
    private String compileToSpEL(String condition, String action) {
        // Compile a Spring Expression Language
        // Ejemplo: "temperature > 30" → "#payload.temperature > 30"
        return "#payload." + condition;
    }
}

// Ejemplo de uso
POST /api/v1/ai/automation/create-from-intent
{
  "intent": "Si la temperatura supera 30 grados, enciende el ventilador"
}

Response:
{
  "success": true,
  "automation": {
    "id": "auto_20260528_143000_001",
    "name": "Temperature-controlled ventilator",
    "condition": "#payload.temperature > 30",
    "action": "activate_relay_ventilator",
    "createdAt": "2026-05-28T14:30:00Z",
    "status": "ACTIVE"
  },
  "explanation": "He creado una regla que activará el ventilador automáticamente cuando la temperatura supere los 30 grados."
}
```

---

## APIs & CONTRATOS

### AI Gateway REST API

```yaml
# OpenAPI Specification (tools/ai-gateway/openapi.yaml)
openapi: 3.0.0
info:
  title: JARVIS AI Cognitive Gateway
  version: 2.0.0
  description: AI layer for home automation

servers:
  - url: http://localhost:8087/api/v1

paths:
  /ai/chat:
    post:
      summary: Chat with JARVIS AI
      requestBody:
        required: true
        content:
          application/json:
            schema:
              type: object
              properties:
                message:
                  type: string
                  example: "Mantén la temperatura cómoda"
                session_id:
                  type: string
                context:
                  type: object
      responses:
        '200':
          description: AI response
          content:
            application/json:
              schema:
                type: object
                properties:
                  response:
                    type: string
                  reasoning:
                    type: string
                  actions_taken:
                    type: array
                  memory_updated:
                    type: boolean
                  next_suggestions:
                    type: array
  
  /ai/automation/create-from-intent:
    post:
      summary: Create automation from natural language
      requestBody:
        required: true
        content:
          application/json:
            schema:
              type: object
              properties:
                intent:
                  type: string
                  example: "Si sube la temperatura, activa el ventilador"
      responses:
        '201':
          description: Automation created
  
  /ai/analyze/device:
    post:
      summary: Analyze device status
      requestBody:
        required: true
        content:
          application/json:
            schema:
              type: object
              properties:
                device_id:
                  type: string
      responses:
        '200':
          description: Analysis results
  
  /ai/memory/query:
    post:
      summary: Query AI memory
      requestBody:
        required: true
        content:
          application/json:
            schema:
              type: object
              properties:
                query:
                  type: string
                memory_type:
                  type: string
                  enum: [STM, LTM, PROJECT, EVENT]
      responses:
        '200':
          description: Memory results
  
  /ai/tools/available:
    get:
      summary: List available tools
      responses:
        '200':
          description: Tool list
```

---

## ESTRUCTURA DE CARPETAS

```
Proyecto Maximo/MPV/
├── backend/
│   ├── shared/                          (Código compartido)
│   ├── event-service/
│   ├── device-service/
│   ├── automation-service/
│   ├── ai-service/                      (MVP#1 - AI proxy)
│   ├── user-service/                    (MVP#2)
│   │   ├── src/main/java/
│   │   ├── pom.xml
│   │   └── Dockerfile
│   ├── ai-gateway/                      ⭐ MVP#2 - AI GATEWAY COGNITIVA
│   │   ├── src/main/java/com/jarvis/ai_gateway/
│   │   │   ├── AIGatewayApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── ChatController.java
│   │   │   │   ├── AutomationController.java
│   │   │   │   └── AnalysisController.java
│   │   │   ├── service/
│   │   │   │   ├── AIGatewayService.java
│   │   │   │   ├── AIOrchestrator.java
│   │   │   │   ├── ReasoningEngine.java
│   │   │   │   └── NaturalLanguageAutomationEngine.java
│   │   │   ├── providers/
│   │   │   │   ├── AIProvider.java (interface)
│   │   │   │   ├── OpenAIProvider.java
│   │   │   │   ├── GeminiProvider.java
│   │   │   │   ├── ClaudeProvider.java
│   │   │   │   ├── OllamaProvider.java
│   │   │   │   └── ProviderSelector.java
│   │   │   ├── tools/
│   │   │   │   ├── ToolRegistry.java
│   │   │   │   ├── ToolExecutor.java
│   │   │   │   ├── ToolDefinitions.java
│   │   │   │   └── definitions/
│   │   │   │       ├── SensorTools.java
│   │   │   │       ├── ActuatorTools.java
│   │   │   │       ├── EventTools.java
│   │   │   │       └── AutomationTools.java
│   │   │   ├── memory/
│   │   │   │   ├── MemoryService.java
│   │   │   │   ├── ShortTermMemory.java (Redis)
│   │   │   │   ├── LongTermMemory.java (MySQL)
│   │   │   │   └── ProjectMemory.java (Files)
│   │   │   ├── context/
│   │   │   │   ├── ContextProvider.java
│   │   │   │   ├── ContextLoader.java
│   │   │   │   └── ContextRefresher.java
│   │   │   ├── security/
│   │   │   │   ├── AIActionValidator.java
│   │   │   │   ├── RBAC.java
│   │   │   │   └── AuditLogger.java
│   │   │   ├── mcp/
│   │   │   │   ├── MCPServer.java
│   │   │   │   ├── MCPHandler.java
│   │   │   │   ├── ToolRegistry.java (MCP)
│   │   │   │   ├── ResourceProvider.java (MCP)
│   │   │   │   └── PromptProvider.java (MCP)
│   │   │   └── input/
│   │   │       ├── TextInputHandler.java
│   │   │       ├── AudioInputHandler.java (MVP#3)
│   │   │       ├── ImageInputHandler.java (MVP#3)
│   │   │       └── EventStreamHandler.java
│   │   ├── resources/
│   │   │   ├── application.yml
│   │   │   ├── ai-providers.yml
│   │   │   ├── security-model.yml
│   │   │   └── prompts/
│   │   │       ├── system.prompt
│   │   │       ├── reasoning.prompt
│   │   │       └── automation.prompt
│   │   ├── pom.xml
│   │   ├── Dockerfile
│   │   └── README.md
│   └── mcp-server/                      ⭐ MVP#2 - MCP SERVER
│       ├── src/main/java/com/jarvis/mcp/
│       │   ├── MCPServer.java
│       │   ├── MCPHandler.java
│       │   ├── tools/
│       │   │   ├── ToolRegistry.java
│       │   │   ├── ToolExecutor.java
│       │   │   └── ToolDefinitions.java
│       │   ├── resources/
│       │   │   ├── ResourceProvider.java
│       │   │   ├── ContextResourceProvider.java
│       │   │   └── HistoryResourceProvider.java
│       │   ├── prompts/
│       │   │   ├── PromptProvider.java
│       │   │   └── SystemPrompts.java
│       │   └── security/
│       │       ├── MCPAuthenticator.java
│       │       └── ToolPermissionValidator.java
│       ├── pom.xml
│       ├── Dockerfile
│       └── README.md
│
├── tools/
│   ├── simulator/
│   └── dev-tools/
│
├── context/                             ⭐ PROJECT CONTEXT LAYER
│   ├── project_context.md
│   ├── architecture.md
│   ├── hardware_map.md
│   ├── api_contracts.md
│   ├── current_state.md (dinámico)
│   ├── memory.md
│   ├── roadmap.md
│   ├── security_policies.md
│   ├── event_schema.md
│   └── tool_definitions.json
│
├── docs/
│   ├── MVP2_ARQUITECTURA_IA_COGNITIVA.md (este archivo)
│   ├── API_CONTRACTS.md
│   ├── DEPLOYMENT_GUIDE.md
│   └── TROUBLESHOOTING.md
│
├── deployment/
│   ├── docker-compose.yml (actualizado con AI Gateway + MCP)
│   ├── kubernetes/
│   └── terraform/
│
└── README.md (actualizado)
```

---

## ROADMAP DETALLADO

### MVP#2 - AI Cognitive Layer (6-8 semanas)

#### Fase 1: Foundation (Semanas 1-2)
- [ ] AI Gateway scaffold (Spring Boot service en puerto 8087)
- [ ] Multi-provider adapter pattern (OpenAI, Gemini, Ollama)
- [ ] Context Layer: Crear `/context` carpeta con archivos
- [ ] Memory Layer: Redis STM + MySQL LTM básico
- [ ] Tool Registry: Estructura base de tools

#### Fase 2: Core Implementation (Semanas 3-4)
- [ ] AI Gateway completa: Enrutamiento, caching, fallback
- [ ] Tool Layer: Implementar 15+ tools (sensores, actuadores, eventos)
- [ ] Memory System: STM + LTM fully functional
- [ ] Security: RBAC, validation, audit logging
- [ ] Natural Language Automation: NLU + SpEL compiler

#### Fase 3: MCP & Integration (Semanas 5-6)
- [ ] MCP Server scaffold
- [ ] MCP Tools definition
- [ ] MCP Resources (context files)
- [ ] MCP Prompts (system instructions)
- [ ] Integration testing with Claude / Other models

#### Fase 4: Multi-Modal Preparation (Semanas 7-8)
- [ ] Text input fully working
- [ ] Audio handler scaffold (sin integración STT aún)
- [ ] Image handler scaffold (sin integración Vision aún)
- [ ] Event stream integration
- [ ] Testing y documentación

#### MVP#2 Deliverables
1. ✅ AI Gateway (puerto 8087) fully functional
2. ✅ Context Layer with all project information
3. ✅ Memory System (STM + LTM)
4. ✅ 15+ Tools desacopladas del hardware
5. ✅ MCP Server completa
6. ✅ Natural Language Automation
7. ✅ Security & RBAC
8. ✅ REST APIs documentadas
9. ✅ Documentación arquitectónica completa

---

### MVP#3 - Multi-Modal & Advanced Features (8-10 semanas, Futuro)
- [ ] Azure Speech to Text (audio input)
- [ ] Azure Vision (image input)
- [ ] Text to Speech (voice response)
- [ ] Real-time WebSocket updates
- [ ] Advanced pattern recognition
- [ ] Predictive automation

---

### MVP#4 - Hardware Advanced & Scale (Futuro)
- [ ] MQTT broker integration
- [ ] Multiple ESP32 support
- [ ] Cloud sync (Firebase/Azure)
- [ ] Mobile app
- [ ] Advanced energy management

---

## RIESGOS & MITIGACIONES

| Riesgo | Probabilidad | Impacto | Mitigación |
|--------|-------------|--------|-----------|
| Dependencia de proveedor IA | Alta | Crítico | Patrón Adapter multi-proveedor desde inicio |
| Costos API IA sin control | Media | Alto | Rate limiting, caching, fallback a Ollama local |
| IA toma decisiones inseguras | Alta | Crítico | Validación rigurosa, audit log, RBAC, confirmations |
| Latencia de IA inaceptable | Media | Alto | Caching, modelo local (Ollama), batch processing |
| Desacoplamiento difícil | Media | Medio | Tool abstraction layer clara, testing extensive |
| Context explosion (demasiada info) | Media | Medio | Selective context loading, summarization |
| Memory corruption | Baja | Crítico | Backup, versioning, consistency checks |
| Security breach | Baja | Crítico | RBAC, encryption, audit trail, secrets management |

---

## PRÓXIMOS PASOS INMEDIATOS

### 1. Validación de Arquitectura (1 día)
- [ ] Revisar diseño con equipo técnico
- [ ] Ajustar si es necesario
- [ ] Confirmar stack technologies

### 2. Setup MVP#2 Scaffold (3 días)
- [ ] Crear repos y estructura de carpetas
- [ ] Configurar CI/CD
- [ ] Setup dev environments

### 3. Implementar AI Gateway (5 días)
- [ ] Spring Boot service básico
- [ ] Multi-provider adapter (start con OpenAI)
- [ ] REST endpoints (chat, automation, analysis)

### 4. Context Layer (3 días)
- [ ] Crear `/context` carpeta
- [ ] Generar documentación inicial
- [ ] Loader y refresh logic

### 5. Tool Layer Foundation (5 días)
- [ ] Define tool interfaces
- [ ] Implementar 5 sensores tools
- [ ] Implementar 5 actuadores tools

### 6. Memory System (5 días)
- [ ] Redis integration (STM)
- [ ] MySQL schema (LTM)
- [ ] MemoryService

### 7. Testing & Integration (5 días)
- [ ] Unit tests
- [ ] Integration tests
- [ ] End-to-end scenarios

---

## CONCLUSIÓN

Este MVP#2 transforma JARVIS de un sistema **reactivo** a un sistema **cognitivo**.

En lugar de:
```
Usuario: "Enciende el ventilador"
Sistema: ON/OFF
```

Ahora:
```
Usuario: "Mantén la temperatura cómoda"
IA: "Analizando... temperatura 28.5°C, tendencia +0.5°C/min,
    activaré ventilador anticipadamente a los 29.5°C.
    Además, he creado una automatización inteligente que aprende
    de tus preferencias. Mañana podré anticiparme mejor."
```

La arquitectura está diseñada para:
- ✅ Ser agnóstica a proveedor
- ✅ Ser agnóstica a hardware
- ✅ Ser segura y auditada
- ✅ Ser escalable y mantenible
- ✅ Soportar múltiples modalidades
- ✅ Estar lista para futuras expansiones

**Estado**: 🟢 Arquitectura lista para implementación

---

**Documentos de Referencia**
- MVP1_STATUS.md (Estado actual - 100% completo)
- MULTI_ENVIRONMENT_ARCHITECTURE.md (Design existente)
- tools/simulator/README.md (Event simulator guide)

**Siguiente**: Implementar Phase 1 del Roadmap

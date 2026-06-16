# ARCHITECTURE.md - Diseño Arquitectónico Completo

## 📐 Visión General de la Arquitectura

```
┌────────────────────────────────────────────────────────────────────┐
│                        PRESENTATION LAYER                         │
│  React Dashboard (Web) + React Native (Mobile - futuro)          │
│  WebSocket real-time + REST API consumers                        │
└─────────────────┬──────────────────────────────────────────────────┘
                  │ REST + WebSocket
┌─────────────────▼──────────────────────────────────────────────────┐
│                        API GATEWAY LAYER                           │
│  Load Balancer + Rate Limiting + Auth Middleware                 │
│  OpenAPI 3.0 validation + Request/Response logging               │
└─────────────────┬──────────────────────────────────────────────────┘
                  │ JSON/HTTP
┌─────────────────▼──────────────────────────────────────────────────┐
│                      MICROSERVICES LAYER                           │
│                                                                    │
│  ┌──────────────────┐  ┌──────────────────┐  ┌─────────────────┐ │
│  │  Device Service  │  │  Event Service   │  │ Automation Svc  │ │
│  │  • Register      │  │  • Persist       │  │  • Rules        │ │
│  │  • Status        │  │  • Query         │  │  • Evaluate     │ │
│  │  • Health        │  │  • Snapshot      │  │  • Execute      │ │
│  └──────────────────┘  └──────────────────┘  └─────────────────┘ │
│                                                                    │
│  ┌──────────────────┐  ┌──────────────────┐                       │
│  │   User Service   │  │   AI Service     │                       │
│  │  • Auth          │  │  • OpenAI proxy  │                       │
│  │  • RBAC          │  │  • Gemini proxy  │                       │
│  │  • Profile       │  │  • Ollama proxy  │                       │
│  └──────────────────┘  └──────────────────┘                       │
│                                                                    │
│  Shared Libraries:                                                │
│  • Domain entities + DTOs                                         │
│  • Event bus (Spring Events)                                      │
│  • Security (Spring Security)                                     │
│  • Common exceptions + utilities                                  │
└─────────────────┬──────────────────────────────────────────────────┘
                  │ SQL
┌─────────────────▼──────────────────────────────────────────────────┐
│                        DATA LAYER                                   │
│  MySQL 8.0+ with:                                                 │
│  • Event Sourcing tables                                          │
│  • Event snapshots                                                │
│  • Partitioned events table (by year)                             │
│  • Full-text search indexes                                       │
│  • RBAC + Audit logging                                           │
└─────────────────┬──────────────────────────────────────────────────┘
                  │ WiFi/MQTT
┌─────────────────▼──────────────────────────────────────────────────┐
│                    HARDWARE/IOT LAYER                              │
│  ESP32 DevKit V1 with:                                            │
│  • Sensor drivers (clap, motion, temp, etc)                       │
│  • GPIO management                                                │
│  • WiFi management                                                │
│  • HTTP client (MVP#1) → MQTT client (MVP#2)                      │
│  • Event JSON serialization                                       │
│  • OTA firmware updates (futuro)                                  │
└────────────────────────────────────────────────────────────────────┘
```

## 🔄 Flujo de Datos (Event Flow)

### 1. Detección (ESP32)

```
Sensor interrupt
  ↓
ADC/GPIO reading
  ↓
Signal processing (clap detection, etc)
  ↓
JSON Event construction
  ↓
Queue local en RAM (circular buffer 100 events max)
```

**Payload JSON:**
```json
{
  "eventId": "evt_1715000000_001",
  "deviceId": "esp32_01",
  "deviceType": "clap_detector",
  "eventType": "sound.clap_detected",
  "payload": {
    "frequency": 500,
    "amplitude": 0.85,
    "confidence": 0.92
  },
  "metadata": {
    "location": "living_room",
    "tags": ["audio", "sensor"],
    "batteryLevel": 85,
    "signalStrength": -45
  },
  "timestamp": "2026-05-28T14:35:00Z"
}
```

### 2. Transmisión (WiFi → Backend)

```
JSON serialized
  ↓
HTTP POST /api/v1/events
  Header: Authorization: Bearer <API_KEY>
  Header: Content-Type: application/json
  ↓
TLS 1.3 encrypted (MVP#2)
  ↓
Event Service HTTP endpoint
```

**Retry logic en ESP32:**
- Retry inmediato: 3 intentos cada 1 segundo
- Retry exponencial: 5 intentos con backoff (2s, 4s, 8s...)
- Fallback a MQTT si está configurado (MVP#2)

### 3. Procesamiento (Backend)

```
EventController recibe JSON
  ↓
@Validated + Schema validation (JSON Schema)
  ↓
EventValidator.validate()
  ↓
EventService.processEvent()
  │
  ├─ 1. Persiste en BD
  │  └─ EventRepository.save()
  │
  ├─ 2. Publica evento interno
  │  └─ ApplicationEventPublisher.publishEvent(EventReceivedEvent)
  │
  └─ 3. Emite broadcast WebSocket
     └─ SimpMessagingTemplate.convertAndSend()
```

### 4. Evaluación Reglas (Automation Service)

```
EventReceivedEvent listener activado
  ↓
AutomationRuleService.evaluateRulesForEvent(event)
  ↓
Para cada regla habilitada:
  ├─ ConditionEvaluator.evaluate(rule.condition, event)
  │  └─ SpEL (Spring Expression Language)
  │
  ├─ SI condición = true
  │  └─ ActionExecutor.execute(rule.action)
  │     ├─ Control GPIO (relay)
  │     ├─ Llamada a AI Service
  │     ├─ Trigger otra automatización
  │     └─ Registra ejecución
  │
  └─ Publica RuleTriggeredEvent
```

### 5. Visualización (Dashboard)

```
WebSocket connection: /ws/events
  ↓
EventBroadcaster emite en tiempo real
  ↓
React component actualiza UI
  ├─ Event list (última 100)
  ├─ Charts y estadísticas
  ├─ Device status
  └─ Automation triggers
```

## 🏛️ Patrones Arquitectónicos

### 1. Domain-Driven Design (DDD)

```
Domain (core business logic)
  ├─ Entities: Event, Device, User, AutomationRule
  ├─ Value Objects: EventId, DeviceId, Timestamp
  ├─ Aggregates: DeviceAggregate, EventAggregate
  └─ Domain Services: EventProcessingService

Application (use cases)
  ├─ Commands: CreateEventCommand, RegisterDeviceCommand
  ├─ Queries: GetEventsByDeviceQuery
  └─ Events: EventReceivedEvent, DeviceRegisteredEvent

Infrastructure (persistence + external services)
  ├─ Repositories: EventRepository, DeviceRepository
  ├─ External APIs: OpenAiClient, OllamaClient
  └─ Config: SecurityConfig, DatabaseConfig
```

### 2. Event Sourcing (Preparado)

```
En lugar de guardar solo estado final:
┌─────────────────────────────────┐
│ Events table (append-only log)  │
├─────────────────────────────────┤
│ event_id  | device_id | payload │
│ evt_0001  | esp32_01  | {...}   │
│ evt_0002  | esp32_02  | {...}   │
│ evt_0003  | esp32_01  | {...}   │
└─────────────────────────────────┘
         ↓
┌─────────────────────────────────┐
│ Event Snapshots (optimización)  │
├─────────────────────────────────┤
│ snapshot_id | device_id | state │
│ snap_0001   | esp32_01  | {...} │
└─────────────────────────────────┘
```

Ventajas:
- Audit trail completo
- Proyecciones múltiples
- Reconstrucción de estado

### 3. CQRS Ready

```
Command Side (writes)
├─ EventService.create(event)
├─ DeviceService.register(device)
└─ Persisten en DB → Publican eventos

Query Side (reads)
├─ EventQueryService.findByDevice()
├─ EventQueryService.findByDateRange()
└─ Leen de snapshots/cache
```

Futuro: Separar BD de escritura (eventos) y lectura (snapshots).

### 4. Saga Pattern (Futuro - MVP#3)

```
Automatización compleja requiere múltiples servicios:

CreateAutomationCommand
  ↓
Saga Orchestrator
  ├─ Step 1: Validate rule (Automation Service)
  ├─ Step 2: Register rule (Rule Repository)
  ├─ Step 3: Notify AI Service (si requiere IA)
  └─ Step 4: Broadcast WebSocket update
```

### 5. Circuit Breaker (Futuro)

```
Externa API (OpenAI) no disponible?

closed ──error──→ open ──timeout──→ half-open
                   ↓
            [rechaza requests]
```

## 🔐 Seguridad

### Capas de Autenticación

```
1. Device Authentication (ESP32 → Backend)
   ├─ API Key en header Authorization
   ├─ Validado en DeviceAuthenticationFilter
   └─ Rate limiting por API Key

2. User Authentication (Dashboard → Backend)
   ├─ OAuth2 (futuro)
   ├─ JWT tokens
   └─ RBAC (Admin, User, Guest)

3. Service-to-Service (Microservicios)
   ├─ JWT con claims de servicio
   ├─ mTLS (futuro)
   └─ Circuit breaker para fallos
```

### Validación en Capas

```
Controller Layer
  ├─ @Validated annotations
  ├─ Bean Validation
  └─ Header validation

Service Layer
  ├─ Business logic validation
  ├─ State validation
  └─ Permission checks

Data Layer
  ├─ Database constraints
  ├─ Unique indexes
  └─ Foreign keys
```

## 📊 Patrones de Datos

### Event Storage

```sql
-- Escritura de eventos
INSERT INTO events 
  (eventId, deviceId, eventType, payload, createdAt)
VALUES
  ('evt_...', 'esp32_01', 'sound.clap_detected', '{...}', NOW())

-- Query eficiente
SELECT * FROM events 
WHERE deviceId = 'esp32_01' 
  AND eventType = 'sound.clap_detected'
  AND createdAt BETWEEN ? AND ?
LIMIT 100
OFFSET 0
```

### Device Registry

```
Cada dispositivo tiene:
- deviceId (PK)
- userId (FK) - propietario
- lastSeen - para detectar online/offline
- metadata JSON - configuración flexible
- capabilities - array de features soportados
```

## 🚀 Escalabilidad

### Horizontal Scaling (MVP#2+)

```
Load Balancer
  ├─ Device Service Instance 1
  ├─ Device Service Instance 2
  ├─ Event Service Instance 1
  ├─ Event Service Instance 2
  └─ Automation Service Instance 1

Shared MySQL cluster (replicación)
Cache layer (Redis - futuro)
```

### Vertical Scaling (BD)

```
Partitioning:
  events_2024 → 2024-01-01 to 2024-12-31
  events_2025 → 2025-01-01 to 2025-12-31
  events_2026 → 2026-01-01 to 2026-12-31

Archiving:
  events_cold → histórico sin índices full
  events_hot → últimos 3 meses con todos los índices
```

## 🔌 Extensibilidad

### Agregar nuevo tipo de sensor (MVP)

```
1. Firmware ESP32:
   - Nuevo header file: temperature_sensor.h
   - Nuevo evento type: "temperature.reading"

2. Backend:
   - Automático: JSON validation por schema
   - Controller acepta cualquier eventType

3. Dashboard:
   - Nuevo card type: TemperatureChart
   - Se auto-registra por eventType
```

### Agregar nueva automatización (MVP)

```
1. Dashboard crea rule JSON
2. POST /api/v1/automation-rules
3. Backend valida conditions + actions
4. Guarda en BD y carga en memoria
5. Próximos eventos evaluados contra nueva regla
```

### Agregar nuevo LLM (MVP#3)

```
1. AI Service:
   - Nuevo client: DeepSeekClient implements LlmClient
   - Configuración en application.yml

2. Automation Service:
   - Action type: "ai.generate_response"
   - Puede usar cualquier LLM disponible

3. Automático:
   - Sin cambios en otras capas
```

## 📡 Protocolos de Comunicación

### MVP #1 - HTTP Polling

```
ESP32 cada 1-5 segundos:
POST /api/v1/events
  Authorization: Bearer api_key_esp32_01
  Content-Type: application/json
  Body: {...event JSON...}

Response 201 Created:
  {
    "eventId": "evt_...",
    "createdAt": "2026-05-28T14:35:00Z",
    "status": "processed"
  }
```

### MVP #2 - MQTT (Preparado)

```
Device publica en:
  devices/esp32_01/events/clap_detected

Backend se suscribe a:
  devices/+/events/#

Ventajas:
- Push vs Pull
- QoS garantizado
- Más eficiente en batería
```

### MVP #3 - WebSocket (Dashboard)

```
Dashboard se conecta:
  ws://backend:8080/ws/events

Backend broadcast:
  /topic/events
  /topic/devices
  /topic/automation

Cliente escucha y actualiza UI real-time
```

## 🧪 Testing Strategy

### Unit Tests (Spring + JUnit 5)

```java
class EventServiceTest {
    @Test
    void shouldCreateValidEvent() {
        // AAA pattern
        // Arrange
        Event event = new Event(...);
        // Act
        eventService.create(event);
        // Assert
        assertThat(event.getEventId()).isNotNull();
    }
}
```

### Integration Tests (TestContainers)

```java
@Testcontainers
@SpringBootTest
class EventServiceIntegrationTest {
    @Container
    static MySQLContainer mysql = 
        new MySQLContainer<>("mysql:8.0");
    
    // Tests contra BD real
}
```

### E2E Tests (ESP32 simulator)

```
1. Simula ESP32 publicando eventos
2. Verifica persistencia en BD
3. Verifica broadcasts WebSocket
4. Verifica ejecución de reglas
```

## 📈 Observabilidad

### Logging

```java
// Estructurado con Logback
@Slf4j
class EventService {
    public void processEvent(Event event) {
        log.info("Processing event", 
            kv("eventId", event.getId()),
            kv("deviceId", event.getDeviceId()),
            kv("eventType", event.getEventType())
        );
    }
}
```

### Métricas (Actuator + Micrometer)

```
- http.server.requests (latency)
- jvm.memory.usage (heap pressure)
- db.query.time (SQL performance)
- events.processed.total (throughput)
- devices.online.count (device health)
```

### Trazabilidad (Sleuth + MDC)

```
[trace-id: abc123] [span-id: def456] 
EventService processing event evt_001
  → EventRepository.save()
  → ApplicationEventPublisher.publishEvent()
```

---

**Próximo:** Ver [API_CONTRACTS.md](./API_CONTRACTS.md) para especificación OpenAPI

# System Architecture

**Versión**: 2.0 (MVP#2 Design)  
**Diagrama Actualizado**: 28 Mayo 2026

---

## 📐 Topología de Microservicios

```
┌─────────────────────────────────────────────────────────────────┐
│                     User Interface Layer                        │
│  Text Input │ Audio Input │ Image Input │ Events │ Dashboard   │
└────────────────────────┬────────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────────┐
│                                                                 │
│                    Nginx Gateway (8080)                         │
│              (Load Balancer, Auth, Rate Limiting)              │
│                                                                 │
└────────────────────────┬────────────────────────────────────────┘
                         │
        ┌────────────────┼────────────────┐
        │                │                │
        ▼                ▼                ▼
   ┌─────────┐      ┌──────────┐    ┌───────────┐
   │ User    │      │ AI       │    │ Auth      │
   │ Service │      │ Gateway  │    │ Service   │
   │(8084)   │      │(8087)⭐  │    │(future)   │
   └─────────┘      └──────────┘    └───────────┘
        │                │                │
        └────────────────┼────────────────┘
                         │
   ┌─────────────────────┼──────────────────────┐
   │                     │                      │
   ▼                     ▼                      ▼
┌─────────────┐   ┌──────────────┐   ┌──────────────────┐
│ Device      │   │ Automation   │   │ Event Service    │
│ Service     │   │ Service      │   │                  │
│(8081)       │   │(8083)        │   │(8082)            │
└──────┬──────┘   └──────┬───────┘   └────────┬─────────┘
       │                 │                    │
       │    Spring Events (Async Pub/Sub)     │
       │              (Local Only)             │
       │                                       │
       └───────────────┬──────────────────────┘
                       │
                       ▼
        ┌──────────────────────────────┐
        │   MySQL 8.0 + Redis 7.0      │
        │   - devices table            │
        │   - events table (sourced)   │
        │   - automations table        │
        │   - ai_memory_long_term      │
        │   - audit_logs               │
        └──────────────────────────────┘
                       │
                       ▼
        ┌──────────────────────────────┐
        │    Hardware & Sensors        │
        │   - ESP32 (WiFi)             │
        │   - Relay (5V)               │
        │   - LED RGB                  │
        │   - Buttons                  │
        │   - DHT22 (Temp/Humid)       │
        └──────────────────────────────┘
```

---

## 🧠 AI Cognitive Layer (MVP#2)

### Arquitectura Interna del AI Gateway

```
┌───────────────────────────────────────────────────────────────┐
│                     AI Gateway (8087)                          │
├───────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  Request Router & Pre-processor                      │   │
│  │  - Normalize input (text, audio, image, events)      │   │
│  │  - Load context automatically                        │   │
│  │  - Check cache                                       │   │
│  └──────────────┬───────────────────────────────────────┘   │
│                 │                                            │
│  ┌──────────────▼───────────────────────────────────────┐   │
│  │  AI Orchestrator                                     │   │
│  │  - Select provider (OpenAI, Gemini, Ollama, etc)    │   │
│  │  - Manage conversation flow                         │   │
│  │  - Coordinate with tools                            │   │
│  └──────────────┬───────────────────────────────────────┘   │
│                 │                                            │
│  ┌──────────────▼───────────────────────────────────────┐   │
│  │  Reasoning Engine                                    │   │
│  │  - Analyze current state                            │   │
│  │  - Evaluate conditions (SpEL)                       │   │
│  │  - Generate automation rules                        │   │
│  │  - Explain decisions (explainability)               │   │
│  └──────────────┬───────────────────────────────────────┘   │
│                 │                                            │
│  ┌──────────────▼───────────────────────────────────────┐   │
│  │  AI Providers (Multi-Provider Adapter)              │   │
│  │  ┌─────────────┬─────────────┬──────────┐           │   │
│  │  │OpenAI (GPT) │ Gemini      │Claude    │           │   │
│  │  ├─────────────┼─────────────┼──────────┤           │   │
│  │  │Ollama(local)│DeepSeek     │Llama     │           │   │
│  │  └─────────────┴─────────────┴──────────┘           │   │
│  └──────────────┬───────────────────────────────────────┘   │
│                 │                                            │
│  ┌──────────────▼───────────────────────────────────────┐   │
│  │  Tool Execution Layer                               │   │
│  │  - Sensor tools (read_temperature, etc)             │   │
│  │  - Actuator tools (turn_on_led, etc)                │   │
│  │  - Event tools (get_last_events, etc)               │   │
│  │  - Automation tools (create_automation, etc)        │   │
│  └──────────────┬───────────────────────────────────────┘   │
│                 │                                            │
│  ┌──────────────▼───────────────────────────────────────┐   │
│  │  Memory & Context                                   │   │
│  │  ┌─────────────┬──────────────┬──────────┐          │   │
│  │  │STM (Redis)  │LTM (MySQL)   │PM(Files) │          │   │
│  │  └─────────────┴──────────────┴──────────┘          │   │
│  └────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  Security & Audit                                    │   │
│  │  - RBAC validation                                   │   │
│  │  - Dangerous action detection                        │   │
│  │  - Action confirmation flow                         │   │
│  │  - Audit logging                                    │   │
│  └──────────────────────────────────────────────────────┘   │
│                                                             │
└───────────────────────────────────────────────────────────┘
```

---

## 🔌 MCP Server Integration

```
┌──────────────────────────────────────────────────────┐
│          MCP Server (Port 9000)                       │
├──────────────────────────────────────────────────────┤
│                                                      │
│  MCP Tools Endpoint                                 │
│  ├─ read_temperature()                              │
│  ├─ turn_on_relay()                                 │
│  ├─ get_last_events()                               │
│  ├─ create_automation()                             │
│  └─ ... 10+ más tools                               │
│                                                      │
│  MCP Resources Endpoint                             │
│  ├─ context://project_context                       │
│  ├─ context://architecture                          │
│  ├─ context://current_state                         │
│  ├─ history://events                                │
│  └─ memory://long_term                              │
│                                                      │
│  MCP Prompts Endpoint                               │
│  ├─ system_instructions                             │
│  ├─ analyze_device_status                           │
│  ├─ create_automation_from_intent                   │
│  └─ detect_anomalies                                │
│                                                      │
└──────────────────────────────────────────────────────┘
         ▲
         │ stdio / HTTP
         │
    ┌────┴─────────────────────┐
    │   External AI Models      │
    │   (Claude, GPT-5, etc)    │
    └───────────────────────────┘
```

---

## 📡 Communication Patterns

### Síncrono (REST)
```
Client
  ├─ POST /api/v1/ai/chat → AI Gateway
  ├─ GET /api/v1/devices → Device Service
  ├─ POST /api/v1/automations → Automation Service
  └─ GET /api/v1/events → Event Service
```

### Asíncrono (Spring Events)
```
Event Service
  ├─ publish: EventCreatedEvent
      ├─ listener: AutomationService (evalúa reglas)
      ├─ listener: AIService (análisis asincrónico)
      └─ listener: Device Service (metadata update)
```

### WebSocket (Futuro MVP#3)
```
Client (Browser)
  ├─ ws://localhost:8080/api/v1/stream/events
  ├─ ws://localhost:8080/api/v1/stream/devices
  └─ ws://localhost:8080/api/v1/stream/ai-status
```

---

## 🗄️ Data Flow Ejemplos

### Caso 1: Usuario solicita comodidad climática

```
1. Usuario (texto): "Mantén la temperatura cómoda"
2. AI Gateway recibe
3. AI Orchestrator carga contexto:
   - current_state.md (temp actual: 28.5°C)
   - hardware_map.md (DHT22 presente)
   - history (patrones temperatura)
4. Reasoning Engine decide:
   - Target temperature: 24°C (preferencia usuario)
   - Action: Activate fan
   - Automation: Create rule "temp > 29° → fan"
5. Tool Execution:
   - read_temperature() → 28.5°C
   - activate_relay(fan, 5min)
   - create_automation(condition, action)
6. Memory Update:
   - STM: Conversación registrada
   - LTM: Decisión guardada
7. Response: "Activé el ventilador y crearé una automatización..."
```

### Caso 2: Evento sorprendente

```
1. ESP32 envía evento: "temperature=35.2°C"
2. Event Service recibe y publica EventCreatedEvent
3. AI Service (escucha asincronía) nota anomalía
4. AI Gateway activado automáticamente
5. Reasoning: "Temperatura crítica"
6. Actions:
   - Activate all fans
   - Alert user
   - Log anomaly
7. Update memory con insight
```

---

## ⚡ Puertos & Servicios

| Puerto | Servicio | Propósito | Estado |
|--------|----------|----------|--------|
| 8080 | Nginx Gateway | API Gateway | ✅ MVP#1 |
| 8081 | Device Service | Device Management | ✅ MVP#1 |
| 8082 | Event Service | Event Sourcing | ✅ MVP#1 |
| 8083 | Automation Service | Rule Engine | ✅ MVP#1 |
| 8084 | User Service | Auth & Users | ⬜ MVP#2 |
| 8085 | AI Service | AI Proxy (legacy) | ✅ MVP#1 |
| 8087 | AI Gateway | AI Cognitive Layer ⭐ | 🚀 MVP#2 |
| 9000 | MCP Server | Tool Normalization | 🚀 MVP#2 |
| 3306 | MySQL | Persistence | ✅ MVP#1 |
| 6379 | Redis | Cache & STM | ✅ MVP#1 |
| 8086 | phpMyAdmin | DB Admin | ✅ MVP#1 |
| 11434 | Ollama | Local LLM | ⬜ Optional |

---

## 🔄 Deployment Architecture

### Development (Local)
```
Docker Compose:
├─ MySQL (3306)
├─ Redis (6379)
├─ Nginx (8080)
├─ Device Service (8081)
├─ Event Service (8082)
├─ Automation Service (8083)
├─ AI Gateway (8087) ← NEW
├─ MCP Server (9000) ← NEW
└─ phpMyAdmin (8086)

Single server, all on localhost
```

### Production (Future)
```
Kubernetes Cluster:
├─ MySQL (external managed)
├─ Redis (cluster)
├─ Nginx Ingress
├─ Services (microservices)
├─ AI Gateway (replicas)
├─ MCP Server (sidecar)
└─ Prometheus + Grafana (monitoring)
```

---

## 🔐 Security Model

```
┌─────────────────────────────────────────┐
│   User Authentication (JWT)             │
│   User Service (8084)                   │
├─────────────────────────────────────────┤
│   Token Validation (Nginx Gateway)      │
├─────────────────────────────────────────┤
│   RBAC Check (Each Service)             │
│   ├─ Admin                              │
│   ├─ User                               │
│   └─ Viewer                             │
├─────────────────────────────────────────┤
│   AI Action Validation                  │
│   ├─ Permission check                   │
│   ├─ Dangerous action confirmation      │
│   ├─ Rate limit                         │
│   └─ Audit log                          │
├─────────────────────────────────────────┤
│   Tool Execution (MCP)                  │
│   ├─ Input validation                   │
│   ├─ Output sanitization                │
│   └─ Error handling                     │
└─────────────────────────────────────────┘
```

---

## 📊 Escalabilidad

### Horizontal Scaling
- Services are stateless (except cache)
- Redis is optional (fallback to memory)
- Database uses connection pooling
- Nginx handles load balancing

### Vertical Scaling
- Java 21 optimized for low memory
- Spring Boot 3.3 performance
- MySQL partitioning by year
- Tool caching reduces API calls

### Performance Targets
- AI Gateway: < 2s p95
- Tool execution: < 500ms
- Event processing: < 100ms
- Database query: < 50ms

---

**Documento Tipo**: Architecture Reference  
**Última Actualización**: 2026-05-28  
**Siguiente Paso**: Implementar AI Gateway (Semana 1)

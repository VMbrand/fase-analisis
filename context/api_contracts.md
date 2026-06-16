# API Contracts

**Versión**: 2.0 (MVP#2 Design)  
**Última Actualización**: 28 Mayo 2026  
**Formato**: REST + MCP

---

## 📋 Índice de Servicios

| Servicio | Puerto | Documentación |
|----------|--------|---------------|
| Nginx Gateway | 8080 | Below |
| Device Service | 8081 | Below |
| Event Service | 8082 | Below |
| Automation Service | 8083 | Below |
| User Service | 8084 | Below (MVP#2) |
| AI Service | 8085 | Exists (MVP#1) |
| **AI Gateway** ⭐ | 8087 | MVP#2 |
| **MCP Server** | 9000 | MVP#2 |

---

## 🧠 AI Gateway (8087) - NUEVO MVP#2

### POST /api/v1/ai/chat
Chat interactivo con IA cognitiva.

```json
REQUEST:
{
  "message": "string",          // User input
  "session_id": "string",       // Conversation context
  "user_id": "number",          // Auth context
  "input_type": "text",         // INPUT_TYPE
  "metadata": {
    "source": "dashboard|cli|voice|api",
    "language": "es|en",
    "timezone": "America/Mexico_City"
  }
}

RESPONSE (200 OK):
{
  "response": "string",           // AI response text
  "reasoning": "string",          // Explanation of thinking
  "actions_taken": [
    {
      "action": "activate_relay",
      "parameters": {"relay_id": "fan", "duration": 300000},
      "result": "SUCCESS"
    }
  ],
  "automations_created": [
    {
      "automation_id": "auto_20260528_143000",
      "name": "Temperature-controlled fan",
      "condition": "#payload.temperature > 30",
      "action": "activate_relay_fan"
    }
  ],
  "context_loaded": {
    "devices_count": 1,
    "last_events": 5,
    "memory_retrieved": true
  },
  "memory_updated": true,
  "suggestions": [
    "Would you like to see temperature history?",
    "I can create more automations based on your patterns"
  ]
}
```

### POST /api/v1/ai/automation/create-from-intent
Crear automatización desde lenguaje natural.

```json
REQUEST:
{
  "intent": "Si la temperatura supera 30 grados, enciende el ventilador",
  "user_id": "number"
}

RESPONSE (201 CREATED):
{
  "success": true,
  "automation": {
    "id": "auto_20260528_143000_001",
    "name": "Temperature-controlled ventilator",
    "condition": "#payload.temperature > 30",
    "action": "activate_relay_ventilator",
    "parsed_intent": {
      "trigger_type": "threshold",
      "sensor": "temperature",
      "operator": ">",
      "value": 30,
      "device": "ventilator"
    },
    "created_at": "2026-05-28T14:30:00Z",
    "status": "ACTIVE"
  },
  "explanation": "He creado una regla que activará el ventilador automáticamente..."
}
```

### POST /api/v1/ai/analyze/device
Analizar estado de dispositivo y recomendar acciones.

```json
REQUEST:
{
  "device_id": "esp32_01",
  "analysis_type": "full|health|performance|anomalies",
  "time_window": "24h"
}

RESPONSE (200 OK):
{
  "device_id": "esp32_01",
  "status": "HEALTHY",
  "analysis": {
    "health_score": 95,
    "temperature_trend": "increasing",
    "motion_pattern": "normal",
    "battery_level": 100,
    "last_seen": "1 second ago"
  },
  "anomalies_detected": [],
  "recommendations": [
    "Consider increasing automation sensitivity (detected clear patterns)"
  ],
  "events_summary": {
    "claps": {"count": 45, "avg_confidence": 0.88},
    "motion": {"count": 12, "avg_duration": 180000},
    "temperature": {"min": 23.1, "max": 28.5, "avg": 25.8}
  }
}
```

### GET /api/v1/ai/memory/query
Consultar sistema de memoria.

```json
REQUEST (Query params):
?memory_type=STM|LTM|PROJECT|EVENT
&query=last 5 decisions
&limit=10

RESPONSE (200 OK):
{
  "memory_type": "LTM",
  "query": "last 5 decisions",
  "results": [
    {
      "timestamp": "2026-05-28T12:00:00Z",
      "decision": "activate_relay",
      "reasoning": "Temperature exceeded threshold",
      "outcome": "SUCCESS",
      "memory_id": "mem_20260528_120000"
    }
  ],
  "count": 5,
  "total_available": 120
}
```

### GET /api/v1/ai/tools/available
Listar herramientas disponibles.

```json
RESPONSE (200 OK):
{
  "tools": [
    {
      "name": "read_temperature",
      "description": "Read current temperature from sensor",
      "parameters": [
        {"name": "device_id", "type": "string", "required": true},
        {"name": "unit", "type": "string", "enum": ["celsius", "fahrenheit"]}
      ],
      "permissions_required": ["SENSOR_READ"],
      "dangerous": false
    },
    {
      "name": "activate_relay",
      "description": "Activate relay connected to device",
      "parameters": [
        {"name": "device_id", "type": "string", "required": true},
        {"name": "relay_id", "type": "string", "required": true},
        {"name": "duration_ms", "type": "integer"}
      ],
      "permissions_required": ["RELAY_CONTROL"],
      "dangerous": true,
      "requires_confirmation": true
    }
  ],
  "total": 15
}
```

---

## 🔌 MCP Server (9000)

### MCP Tools Protocol

```json
{
  "jsonrpc": "2.0",
  "method": "tools/call",
  "params": {
    "name": "read_temperature",
    "arguments": {
      "device_id": "esp32_01"
    }
  },
  "id": 1
}

RESPONSE:
{
  "jsonrpc": "2.0",
  "result": {
    "temperature": 24.5,
    "unit": "celsius",
    "timestamp": "2026-05-28T14:30:00Z",
    "sensor_status": "HEALTHY"
  },
  "id": 1
}
```

### MCP Resources Protocol

```json
{
  "jsonrpc": "2.0",
  "method": "resources/read",
  "params": {
    "uri": "context://current_state"
  },
  "id": 2
}

RESPONSE:
{
  "jsonrpc": "2.0",
  "result": {
    "contents": [
      {
        "uri": "context://current_state",
        "mimeType": "application/json",
        "text": "{\"devices\": [{\"id\": \"esp32_01\", ...}]}"
      }
    ]
  },
  "id": 2
}
```

---

## 👤 User Service (8084) - MVP#2

### POST /api/v1/auth/register
Registrar nuevo usuario.

```json
REQUEST:
{
  "username": "manuel",
  "email": "manuel@example.com",
  "password": "securePassword123",
  "name": "Manuel Pérez"
}

RESPONSE (201 CREATED):
{
  "user_id": 1,
  "username": "manuel",
  "email": "manuel@example.com",
  "created_at": "2026-05-28T14:30:00Z",
  "token": "eyJhbGciOiJIUzI1NiIs..."
}
```

### POST /api/v1/auth/login
Autenticar usuario.

```json
REQUEST:
{
  "username": "manuel",
  "password": "securePassword123"
}

RESPONSE (200 OK):
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "expires_in": 86400,
  "user": {"user_id": 1, "username": "manuel"}
}
```

---

## 📱 Device Service (8081) - MVP#1

### GET /api/v1/devices
Listar dispositivos del usuario.

```json
RESPONSE (200 OK):
{
  "devices": [
    {
      "device_id": "esp32_01",
      "name": "Sala Principal",
      "device_type": "clap_detector",
      "status": "ACTIVE",
      "is_online": true,
      "last_heartbeat": "2026-05-28T14:30:00Z",
      "firmware_version": "1.0.0",
      "metadata": {
        "location": "Living Room",
        "battery_level": 100,
        "signal_strength": -45
      }
    }
  ],
  "count": 1
}
```

### POST /api/v1/devices/{deviceId}/heartbeat
Registrar latido del dispositivo.

```json
REQUEST: {}

RESPONSE (200 OK):
{
  "device_id": "esp32_01",
  "last_heartbeat": "2026-05-28T14:30:00Z",
  "status": "HEALTHY"
}
```

---

## ⚡ Event Service (8082) - MVP#1

### POST /api/v1/events
Registrar nuevo evento.

```json
REQUEST:
{
  "event_id": "evt_1234567890_abc123",
  "device_id": "esp32_01",
  "event_type": "sound.clap_detected",
  "payload": {
    "confidence": 0.95,
    "frequency": 450,
    "amplitude": 0.8
  },
  "metadata": {
    "source": "esp32_firmware",
    "timestamp": "2026-05-28T14:30:00Z",
    "battery_level": 100,
    "signal_strength": -45
  }
}

RESPONSE (201 CREATED):
{
  "event_id": "evt_1234567890_abc123",
  "status": "RECORDED",
  "processed_by": ["automation_service", "ai_service"],
  "timestamp": "2026-05-28T14:30:00Z"
}
```

### GET /api/v1/events
Consultar eventos.

```json
REQUEST:
GET /api/v1/events?device_id=esp32_01&event_type=sound.clap_detected&limit=50

RESPONSE (200 OK):
{
  "events": [
    {
      "event_id": "evt_1234567890_abc123",
      "device_id": "esp32_01",
      "event_type": "sound.clap_detected",
      "payload": {...},
      "created_at": "2026-05-28T14:30:00Z"
    }
  ],
  "total": 150,
  "limit": 50,
  "offset": 0
}
```

---

## ⚙️ Automation Service (8083) - MVP#1

### GET /api/v1/automations
Listar reglas de automatización.

```json
RESPONSE (200 OK):
{
  "automations": [
    {
      "automation_id": "auto_001",
      "name": "Turn on lights when clap detected",
      "condition": "#payload.confidence > 0.8",
      "action": "activate_relay",
      "action_parameters": {"relay_id": "lights"},
      "status": "ACTIVE",
      "created_at": "2026-05-28T14:30:00Z",
      "last_triggered": "2026-05-28T14:29:00Z",
      "trigger_count": 45
    }
  ],
  "count": 1
}
```

### POST /api/v1/automations
Crear nueva regla.

```json
REQUEST:
{
  "name": "Temperature-controlled fan",
  "condition": "#payload.temperature > 30",
  "action": "activate_relay",
  "action_parameters": {"relay_id": "fan", "duration": 300000}
}

RESPONSE (201 CREATED):
{
  "automation_id": "auto_002",
  "name": "Temperature-controlled fan",
  "status": "ACTIVE",
  "created_at": "2026-05-28T14:30:00Z"
}
```

---

## 🔐 Error Responses

### 400 Bad Request
```json
{
  "error": "INVALID_REQUEST",
  "message": "Missing required field: device_id",
  "timestamp": "2026-05-28T14:30:00Z"
}
```

### 401 Unauthorized
```json
{
  "error": "UNAUTHORIZED",
  "message": "Invalid or expired token",
  "timestamp": "2026-05-28T14:30:00Z"
}
```

### 403 Forbidden
```json
{
  "error": "PERMISSION_DENIED",
  "message": "User does not have permission to access this resource",
  "timestamp": "2026-05-28T14:30:00Z"
}
```

### 500 Internal Server Error
```json
{
  "error": "INTERNAL_ERROR",
  "message": "Database connection failed",
  "request_id": "req_20260528_143000_abc123",
  "timestamp": "2026-05-28T14:30:00Z"
}
```

---

## 🔑 Authentication

### Bearer Token
```
Header: Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

JWT Payload:
{
  "sub": "1",
  "username": "manuel",
  "iat": 1234567890,
  "exp": 1234654290,
  "permissions": ["SENSOR_READ", "RELAY_CONTROL", "AUTOMATION_CREATE"]
}
```

### API Key (Tools)
```
Header: X-API-Key: sim_cli_key

Used for:
- Event simulator
- MCP server
- Service-to-service calls
```

---

**Documento Tipo**: API Reference  
**Audiencia**: Backend developers, frontend developers, integrators  
**Formato**: OpenAPI 3.0 (Swagger)  
**Swagger UI**: http://localhost:8080/swagger-ui.html

# INTEGRACIÓN CON INTELIGENCIA ARTIFICIAL - Roadmap Detallado

## 🧠 Visión: Del MVP al Sistema Cognitivo

```
MVP#1 (Mayo 2026)           MVP#2 (Agosto 2026)        MVP#3 (Noviembre 2026)      MVP#4 (2027)
└─ Eventos reactivos        └─ Eventos + preparación   └─ Eventos + IA             └─ Sistema autónomo
   └─ Reglas simples           └─ Llamadas IA mock        └─ IA integrada              └─ Auto-learning
      └─ GPIO control             └─ MQTT ready             └─ Multi-LLM                 └─ Predictivo
         └─ Dashboard             └─ Event sourcing         └─ Automatización             └─ Inteligente
```

---

## 🔗 Arquitectura de Integración IA

### 1. MVP#1 - Estructura Base (ACTUAL)

```
Event → Automation Rule → Action
  ↓           ↓            ↓
JSON      SpEL eval     GPIO/log
          [condition]
```

**Ejemplo de regla MVP#1:**
```json
{
  "name": "Turn on light when clap detected",
  "condition": {
    "eventType": "sound.clap_detected",
    "expression": "#payload.confidence > 0.8"
  },
  "action": {
    "type": "relay_control",
    "deviceId": "relay_01",
    "state": "on",
    "duration": 5000
  }
}
```

---

### 2. MVP#2 - Preparación para IA (Q3 2026)

```
Event → Automation Rule → Action
  ↓           ↓            ├─ GPIO/log
JSON      SpEL eval       └─ AI Service (sin respuesta)
          [condition]         ↓
                           [Mock response]
```

**Changes in MVP#2:**

a) **Action Executor soporta `ai_query`:**
```java
// ActionExecutor.java
case "ai_query" -> executeAiQuery(actionNode, event);

private String executeAiQuery(JsonNode actionNode, Event event) {
    String model = actionNode.path("model").asText();
    String prompt = actionNode.path("prompt").asText();
    
    // TODAVÍA NO: Actual API call
    // Por ahora: Mock response
    return "AI query enqueued"; // Se guarda para MVP#3
}
```

b) **AI Service scaffolding (sin credenciales):**
```
ai-service/
├── controller/ → POST /api/v1/ai/query
├── client/
│   ├── OpenAiClient.java    ← Sin API key
│   ├── GeminiClient.java    ← Sin API key
│   └── OllamaClient.java    ← Disabled
└── service/ → Routing básico
```

c) **Preparar estructura MQTT:**
```
// ESP32 firmware ready para MQTT
#ifdef MQTT_ENABLED
  client.publish("devices/esp32_01/events/clap", json);
#else
  http.POST("/api/v1/events", json);  // HTTP fallback
#endif
```

---

### 3. MVP#3 - IA Integrada (Q4 2026)

```
Event → Automation Rule → Action
  ↓           ↓            ├─ GPIO/log
JSON      SpEL eval       └─ AI Service ✅ (CON respuesta)
          [condition]         ├─ OpenAI
                              ├─ Gemini
                              └─ Ollama
                                 ↓
                              [Respuesta real]
                                 ↓
                              Almacenar + Ejecutar
```

**Changes in MVP#3:**

a) **Credenciales en variables de entorno:**
```bash
# .env
OPENAI_API_KEY=sk-...
GEMINI_API_KEY=AIza...
OLLAMA_ENABLED=true
OLLAMA_BASE_URL=http://localhost:11434
```

b) **OpenAI Client implementado:**
```java
@Override
public Mono<String> query(String prompt, String model) {
    return webClientBuilder.build()
        .post()
        .uri(baseUrl + "/chat/completions")
        .header("Authorization", "Bearer " + apiKey)
        .bodyValue(new ChatCompletionRequest(
            model,
            new Message("user", prompt)
        ))
        .retrieve()
        .bodyToMono(ChatCompletionResponse.class)
        .map(res -> res.getChoices().get(0).getMessage().getContent());
}
```

c) **Reglas con IA real:**
```json
{
  "name": "Analizar patrón de sonido",
  "condition": {
    "eventType": "sound.clap_detected",
    "expression": "#payload.confidence > 0.85 && #metadata.batteryLevel > 20"
  },
  "action": {
    "type": "ai_query",
    "model": "gpt-4",
    "prompt": "El usuario está aplaudiendo. Frecuencia: {payload.frequency}Hz, Amplitud: {payload.amplitude}. ¿Qué patrón detectas?",
    "temperature": 0.3,
    "max_tokens": 100,
    "store_result": true
  }
}
```

d) **Fallback inteligente:**
```
Intenta OpenAI
  → Timeout/Error? → Intenta Gemini
    → Timeout/Error? → Intenta Ollama
      → Timeout/Error? → Log error + guardar en queue
```

---

## 🤖 Tipos de Acciones IA

### Tipo 1: Simple Query

```json
{
  "type": "ai_query",
  "model": "gpt-4",
  "prompt": "¿Qué significa este sonido? {payload}"
}
```

**Response flow:**
```
AI Service retorna: "Es un aplauso con patrón X"
                         ↓
                  Guardar en RuleExecution
                         ↓
                  Publicar en WebSocket
                         ↓
                  Dashboard muestra respuesta
```

### Tipo 2: Query + Context

```json
{
  "type": "ai_query",
  "model": "gemini",
  "system_prompt": "Eres un asistente domótico. Controlas luces, calefacción y puertas.",
  "prompt": "El usuario acaba de aplaudir 3 veces. Historial: {context.last_5_events}. ¿Qué acción recomendarías?",
  "context": "SELECT payload FROM events WHERE deviceId = {device.id} LIMIT 5"
}
```

### Tipo 3: Query + Decision

```json
{
  "type": "ai_query",
  "model": "gpt-4",
  "prompt": "¿Debería encender la luz? Hora: {context.hour}, Luminosidad: {context.brightness}%",
  "temperature": 0.2,  // Más determinístico
  "expected_output": "yes|no",
  "on_response": {
    "yes": { "type": "relay_control", "deviceId": "light_01", "state": "on" },
    "no": { "type": "log", "message": "Luz no necesaria" }
  }
}
```

---

## 📊 Arquitectura Detallada: Event → AI → Action

### Secuencia de ejecución:

```
1. DETECCIÓN (ESP32)
   └─ Detecta clap
   └─ Crea JSON event
   └─ Envía HTTP POST

2. RECEPCIÓN (Event Service)
   └─ Valida JSON schema
   └─ Persiste en BD
   └─ Publica EventCreatedEvent
   └─ Responde 201 Created

3. ESCUCHA (Automation Service - Listener)
   └─ Recibe EventCreatedEvent
   └─ Carga todas las reglas activas
   └─ Para cada regla: evalúa condición

4. EVALUACIÓN (RuleEvaluationEngine)
   └─ SpEL: evaluateExpression(condition, event)
   │  └─ payload.confidence > 0.8? → true/false
   │
   └─ Si TRUE: procede a acción
   └─ Si FALSE: registra como SKIPPED

5. EJECUCIÓN (ActionExecutor)
   ├─ Si type="relay_control"
   │  └─ Controla GPIO inmediatamente
   │
   ├─ Si type="ai_query"
   │  └─ Sustituye variables en prompt
   │  └─ Llama a AI Service
   │
   └─ Si type="webhook"
      └─ POST a URL externa

6. AI SERVICE (MVP#3)
   ├─ Recibe query
   ├─ Resuelve cliente: gpt-4 → OpenAi Client
   ├─ Construye request
   ├─ POST https://api.openai.com/v1/chat/completions
   ├─ Obtiene response
   ├─ Retorna text
   └─ Registra en logs

7. POST-PROCESAMIENTO (ActionExecutor)
   ├─ Obtiene respuesta de IA
   ├─ Si on_response definido:
   │  ├─ Parsea respuesta
   │  └─ Ejecuta acción correspondiente
   └─ Registra RuleExecution

8. ALMACENAMIENTO (BD)
   └─ RuleExecution {
        ruleId: 1,
        eventId: "evt_...",
        status: "SUCCESS",
        result: "{response from AI}",
        executedAt: NOW()
      }

9. BROADCAST (WebSocket)
   └─ Envía RuleTriggeredEvent a /topic/automation
   └─ Dashboard recibe actualización en tiempo real

10. VISUALIZACIÓN (React Dashboard)
    └─ Renderiza resultado en RuleHistory
    └─ Muestra respuesta de IA
```

---

## 💾 Modelo de datos para IA

### Nueva tabla: `ai_interactions`

```sql
CREATE TABLE ai_interactions (
    interactionId BIGINT PRIMARY KEY AUTO_INCREMENT,
    ruleExecutionId BIGINT,
    model VARCHAR(50),          -- "gpt-4", "gemini", "llama2"
    prompt TEXT,
    response TEXT,
    tokens_used INT,
    cost_estimate DECIMAL(10,6), -- Tracking de costos
    latency_ms INT,
    status ENUM('success','timeout','error','rate_limited'),
    executedAt TIMESTAMP,
    FOREIGN KEY (ruleExecutionId) REFERENCES rule_executions(executionId)
);
```

---

## 🔐 Gestión de Credenciales

### MVP#3: Almacenamiento seguro

```bash
# Opción 1: Variables de entorno (desarrollo)
export OPENAI_API_KEY=sk-...
docker-compose up

# Opción 2: .env file (desarrollo local)
cat > .env << EOF
OPENAI_API_KEY=sk-...
GEMINI_API_KEY=AIza...
EOF
docker compose --env-file .env up

# Opción 3: Azure Key Vault (producción)
# ai-service/config/KeyVaultConfig.java
@Configuration
public class KeyVaultConfig {
    
    @Value("${azure.keyvault.uri}")
    private String keyVaultUri;
    
    @Bean
    public SecretClient secretClient() {
        return new SecretClientBuilder()
            .vaultUrl(keyVaultUri)
            .credential(new DefaultAzureCredentialBuilder().build())
            .buildClient();
    }
}
```

---

## 🚀 Ejemplo Completo: MVP#3 Production

### 1. Configurar credenciales

```bash
# 1. Obtener API keys de:
# - OpenAI: https://platform.openai.com/api-keys
# - Google: https://ai.google.dev/
# - Ollama: http://localhost:11434 (local)

# 2. Guardar en .env
OPENAI_API_KEY=sk-proj-...
GEMINI_API_KEY=AIza...
OLLAMA_ENABLED=true
OLLAMA_BASE_URL=http://ollama:11434

# 3. Levantar stack
docker-compose --env-file .env up -d
```

### 2. Crear regla con IA

```bash
curl -X POST http://localhost:8080/api/v1/automation-rules \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer user_token" \
  -d '{
    "name": "Smart Light Controller",
    "description": "Usa IA para decidir si encender luz",
    "condition": {
      "eventType": "sound.clap_detected",
      "expression": "#payload.confidence > 0.85"
    },
    "action": {
      "type": "ai_query",
      "model": "gpt-4",
      "prompt": "El usuario ha aplaudido con confianza {payload.confidence}. Hora actual: {context.time}. ¿Debería encender la luz del living room?",
      "temperature": 0.3,
      "expected_output": "yes|no",
      "on_response": {
        "yes": {
          "type": "relay_control",
          "deviceId": "light_living",
          "state": "on",
          "duration": 600000
        },
        "no": {
          "type": "log",
          "message": "Luz no requerida según IA"
        }
      }
    },
    "enabled": true,
    "priority": 10
  }'
```

### 3. Trigger automático

```bash
# Enviar evento desde ESP32
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer esp32_01_key" \
  -d '{
    "eventId": "evt_1234567890_abc",
    "deviceId": "esp32_01",
    "eventType": "sound.clap_detected",
    "payload": {
      "frequency": 500,
      "amplitude": 0.92,
      "confidence": 0.95
    },
    "timestamp": "2026-05-28T15:30:00Z"
  }'

# FLUJO AUTOMÁTICO:
# 1. Event Service recibe
# 2. Automation Service escucha
# 3. Evalúa: confidence (0.95) > 0.85 ✓
# 4. Ejecuta action: "ai_query"
# 5. AI Service llama OpenAI
# 6. Recibe: "yes"
# 7. Ejecuta relay_control
# 8. Luz se enciende
# 9. Dashboard actualiza en tiempo real
```

### 4. Ver resultados en dashboard

```
URL: http://localhost:3000

Sección: Automation Rules
├── Smart Light Controller [ENABLED]
│   ├── Last execution: 2 minutes ago
│   ├── Status: SUCCESS
│   ├── AI Model used: gpt-4
│   ├── Prompt: "El usuario ha aplaudido..."
│   ├── AI Response: "yes"
│   ├── Action Executed: relay_control (light_living → on)
│   └── History: [ver últimas 10 ejecuciones]
```

---

## 📈 Evolución MVP#4: Sistema Autónomo

```
MVP#4 (2027) - Autonomous Cognitive System

Event Stream
    ↓
Multi-Agent System
├─ Perception Agent
│  └─ Analiza eventos en tiempo real
├─ Planning Agent
│  └─ Planifica acciones futuras
├─ Memory Agent
│  └─ Guarda patrones de usuario
└─ Learning Agent
   └─ Mejora decisiones con tiempo
        ↓
    Respuestas predictivas
    Sin necesidad de reglas explícitas
```

---

## 🎓 Resumen: Ruta hacia IA

| Aspecto | MVP#1 | MVP#2 | MVP#3 | MVP#4 |
|---------|-------|-------|-------|-------|
| **Eventos** | JSON básico | Event sourcing | Indexados | Context-aware |
| **Reglas** | SpEL simple | SpEL + mock IA | SpEL + IA real | Auto-generated |
| **Modelos** | N/A | Mocks | GPT-4, Gemini, Ollama | Fine-tuned |
| **Decisiones** | Determinísticas | Manuales | IA-assisted | IA-led |
| **Aprendizaje** | None | None | Manual feedback | Automatic |
| **Autonomía** | 0% | 0% | 30% | 100% |

---

**Próxima fase:** Implementar Device Service para completar MVP#1

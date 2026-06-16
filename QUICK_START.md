# QUICK START - Proyecto Máximo MVP#1

## ⚡ Inicio en 5 minutos

### Requisitos previos

```bash
# 1. Docker Desktop (con docker-compose)
# 2. Java 21 JDK
# 3. Node.js 18+
# 4. VS Code (opcional)

# Verificar instalación
docker --version          # Docker version 4.0+
docker-compose --version # Docker Compose 2.0+
java -version            # openjdk 21
node --version           # v18+
```

### Arrancar el sistema completo

```bash
# 1. Clonar/navegar al proyecto
cd "c:/Users/Manuel/Desktop/Proyecto Maximo/MPV"

# 2. Levantar stack Docker
docker-compose up -d

# 3. Esperar 30 segundos a que se inicialice BD
sleep 30

# 4. Verificar servicios
docker-compose ps

# 5. Ver logs (opcional)
docker-compose logs -f event-service
```

### Verificar que todo funciona

```bash
# 1. Health check de servicios
curl http://localhost:8082/actuator/health     # Event Service
curl http://localhost:8083/actuator/health     # Automation Service
curl http://localhost:8085/actuator/health     # AI Service

# 2. OpenAPI Swagger UI
# Event Service:     http://localhost:8080/swagger-ui.html
# Device Service:    http://localhost:8080/swagger-ui.html (cuando esté completado)
# Automation Service: http://localhost:8080/swagger-ui.html

# 3. phpmyadmin para ver BD
# URL: http://localhost:8086
# Usuario: maximo_user
# Contraseña: maximo_password
```

---

## 📁 Estructura del Proyecto

```
c:\Users\Manuel\Desktop\Proyecto Maximo\MPV\
│
├── README.md                           ✓ Documento principal
├── docker-compose.yml                 ✓ Stack Docker completo
│
├── docs/
│   ├── ARCHITECTURE.md                ✓ Arquitectura detallada
│   ├── API_CONTRACTS.md              (TODO: OpenAPI spec)
│   ├── IMPLEMENTATION_GUIDE.md        ✓ Pasos de implementación
│   ├── AI_INTEGRATION_ROADMAP.md      ✓ Integración con IA
│   └── DATABASE.md                   (TODO: Schema detallado)
│
├── backend/
│   ├── pom.xml                        ✓ Parent POM
│   │
│   ├── shared/
│   │   ├── pom.xml                   ✓
│   │   └── src/main/java/com/maximo/shared/
│   │       ├── domain/
│   │       │   ├── Event.java        ✓
│   │       │   └── Device.java       ✓
│   │       └── dto/
│   │           └── EventDTO.java     ✓
│   │
│   ├── event-service/
│   │   ├── pom.xml                   ✓
│   │   ├── src/main/java/com/maximo/event/
│   │   │   ├── EventServiceApplication.java    ✓
│   │   │   ├── controller/
│   │   │   │   └── EventController.java        ✓
│   │   │   ├── service/
│   │   │   │   ├── EventService.java           ✓
│   │   │   │   └── EventValidator.java         ✓
│   │   │   └── repository/
│   │   │       └── EventRepository.java        ✓
│   │   └── src/main/resources/
│   │       └── application.yml                 ✓
│   │
│   ├── automation-service/
│   │   ├── pom.xml                   ✓
│   │   ├── src/main/java/com/maximo/automation/
│   │   │   ├── AutomationServiceApplication.java ✓
│   │   │   ├── controller/
│   │   │   │   └── AutomationRuleController.java ✓
│   │   │   ├── service/
│   │   │   │   └── AutomationRuleService.java    ✓
│   │   │   ├── engine/
│   │   │   │   ├── RuleEvaluationEngine.java     ✓
│   │   │   │   └── ActionExecutor.java           ✓
│   │   │   ├── entity/
│   │   │   │   ├── AutomationRule.java           ✓
│   │   │   │   └── RuleExecution.java            ✓
│   │   │   └── listener/
│   │   │       └── EventReceivedListener.java    ✓
│   │   └── src/main/resources/
│   │       └── application.yml                   ✓
│   │
│   ├── ai-service/
│   │   ├── pom.xml                   ✓
│   │   ├── src/main/java/com/maximo/ai/
│   │   │   ├── AiServiceApplication.java         ✓
│   │   │   ├── controller/
│   │   │   │   └── AiController.java             ✓
│   │   │   ├── client/
│   │   │   │   ├── LlmClient.java                ✓
│   │   │   │   ├── OpenAiClient.java             ✓
│   │   │   │   ├── GeminiClient.java             ✓
│   │   │   │   └── OllamaClient.java             ✓
│   │   │   ├── service/
│   │   │   │   └── AiProxyService.java           ✓
│   │   │   └── dto/
│   │   │       └── AiQueryDTO.java               ✓
│   │   └── src/main/resources/
│   │       └── application.yml                   ✓
│   │
│   ├── device-service/               (TODO - CRÍTICO)
│   │   ├── pom.xml
│   │   └── src/main/java/com/maximo/device/
│   │
│   └── user-service/                 (TODO)
│       ├── pom.xml
│       └── src/main/java/com/maximo/user/
│
├── esp32/
│   └── firmware/
│       ├── platformio.ini             ✓
│       └── src/
│           └── main.cpp               ✓
│
├── frontend/
│   └── dashboard/
│       ├── package.json               ✓ (template)
│       ├── tsconfig.json              (TODO)
│       ├── vite.config.ts             (TODO)
│       └── src/
│           ├── main.tsx               (TODO)
│           ├── pages/                 (TODO)
│           ├── components/            (TODO)
│           ├── services/              (TODO)
│           └── types/                 (TODO)
│
└── deployment/
    ├── mysql/
    │   ├── init/
    │   │   └── schema.sql             ✓
    │   └── my.cnf                     (TODO)
    └── nginx/
        └── nginx.conf                 (TODO)
```

---

## 🔧 Compilar Backend

```bash
cd backend

# Compilar todo (todos los módulos)
mvn clean package -DskipTests

# Compilar específico
mvn clean package -pl event-service -DskipTests
mvn clean package -pl automation-service -DskipTests
mvn clean package -pl ai-service -DskipTests

# Con tests (más lento)
mvn clean package
```

---

## 🧪 Pruebas Básicas

### 1. Crear evento (desde ESP32 simulado)

```bash
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer esp32_01_key_abc123def456" \
  -d '{
    "eventId": "evt_'$(date +%s)'_001",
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
      "batteryLevel": 100,
      "signalStrength": -45
    },
    "timestamp": "'$(date -u +%Y-%m-%dT%H:%M:%SZ)'",
    "source": "esp32_firmware_v1.0"
  }'

# Response esperado:
# HTTP 201 Created
# {
#   "eventId": "evt_1715000000_001",
#   "createdAt": "2026-05-28T15:30:00Z",
#   "status": "processed"
# }
```

### 2. Obtener eventos del dispositivo

```bash
curl http://localhost:8080/api/v1/events?deviceId=esp32_01 \
  -H "Authorization: Bearer esp32_01_key_abc123def456"

# Response:
# {
#   "data": [
#     { eventId, deviceId, eventType, payload, createdAt },
#     ...
#   ],
#   "pagination": { total, limit, offset }
# }
```

### 3. Crear regla de automatización

```bash
curl -X POST http://localhost:8080/api/v1/automation-rules \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer user_token" \
  -d '{
    "name": "Test Rule",
    "condition": "{\"eventType\": \"sound.clap_detected\", \"expression\": \"#payload.confidence > 0.8\"}",
    "action": "{\"type\": \"log\", \"message\": \"Clap detected!\"}",
    "enabled": true,
    "priority": 100
  }'

# Cuando se envíe evento → automáticamente se ejecutará esta regla
```

### 4. Listar reglas

```bash
curl http://localhost:8080/api/v1/automation-rules \
  -H "Authorization: Bearer user_token"
```

---

## 🎯 Próximo Paso: Device Service

**Esta es la TAREA CRÍTICA para completar MVP#1**

```bash
# 1. Crear estructura
mkdir -p backend/device-service/src/main/java/com/maximo/device

# 2. Copiar template pom.xml
cp backend/event-service/pom.xml backend/device-service/

# 3. Crear archivos clave (ver IMPLEMENTATION_GUIDE.md)
# - DeviceServiceApplication.java
# - DeviceController.java (CRUD)
# - DeviceService.java
# - DeviceRepository.java
# - DeviceDTO.java
# - application.yml

# 4. Integrar con Event Service
# - Cuando evento es recibido: actualizar device.lastSeen

# 5. Probar
mvn clean package -pl device-service
# Debería levantar en puerto 8081
```

**Estimación:** 3-4 horas

---

## 📊 Qué está funcionando ahora

✅ **Event Service MVP#1:**
- POST /api/v1/events (recibe eventos ESP32)
- GET /api/v1/events (lista eventos)
- Persistencia en BD

✅ **Automation Service MVP#1:**
- POST /api/v1/automation-rules (crear regla)
- GET /api/v1/automation-rules (listar reglas)
- SpEL evaluation engine
- Escucha automática de eventos
- Action executor (GPIO, log)

✅ **AI Service MVP#1:**
- Estructura completa
- 3 clientes preparados (OpenAI, Gemini, Ollama)
- Endpoints de query

✅ **ESP32 Firmware MVP#1:**
- Detección de clap
- HTTP POST de eventos
- Retry logic

❌ **Qué falta para MVP#1 funcional:**
1. **Device Service** - Registro de dispositivos
2. **User Service** - Autenticación
3. **Frontend Dashboard** - React UI
4. **Nginx Config** - API Gateway
5. **Testing** - Unit & integration tests

---

## 🌐 Puertos de Servicios

```
3000  → Frontend (React Dashboard)
3306  → MySQL Database
8080  → API Gateway (Nginx)
8081  → Device Service (cuando esté listo)
8082  → Event Service ✓
8083  → Automation Service ✓
8084  → User Service (cuando esté listo)
8085  → AI Service ✓
8086  → phpMyAdmin
```

---

## 🐛 Troubleshooting

### Services no levanta

```bash
# Ver logs
docker-compose logs -f event-service

# Verificar conexión BD
curl http://localhost:3306
# Si responde "error", BD está corriendo

# Reiniciar todo
docker-compose down -v
docker-compose up -d
sleep 30
```

### BD corrupta

```bash
# Resetear BD
docker-compose down -v
docker-compose up -d mysql
sleep 30
docker-compose up -d
```

### Evento no se procesa

```bash
# 1. Verificar Event Service logs
docker logs proyecto-maximo-event-service

# 2. Verificar Automation Service logs
docker logs proyecto-maximo-automation-service

# 3. Verificar BD
mysql -h localhost -u maximo_user -p maximo_db
SELECT * FROM events;
SELECT * FROM automation_rules;
```

---

## 📚 Documentación relacionada

- [ARCHITECTURE.md](./docs/ARCHITECTURE.md) - Diseño profundo
- [IMPLEMENTATION_GUIDE.md](./docs/IMPLEMENTATION_GUIDE.md) - Cómo implementar
- [AI_INTEGRATION_ROADMAP.md](./docs/AI_INTEGRATION_ROADMAP.md) - Roadmap IA
- [README.md](./README.md) - Visión general

---

## 🚀 Próximos comandos recomendados

```bash
# 1. Compilar backend completo
cd backend && mvn clean package -DskipTests

# 2. Enviar varios eventos de prueba
for i in {1..5}; do
  curl -X POST http://localhost:8080/api/v1/events \
    -H "Content-Type: application/json" \
    -H "Authorization: Bearer esp32_01_key_abc123def456" \
    -d "{...}" # (ver ejemplo arriba)
  sleep 1
done

# 3. Ver eventos en BD
mysql -h localhost -u maximo_user -pmaximo_password -e "SELECT * FROM maximo_db.events LIMIT 5;"

# 4. Comenzar a implementar Device Service
# (Ver IMPLEMENTATION_GUIDE.md para detalles)
```

---

**¿Qué sigue?** Ver [IMPLEMENTATION_GUIDE.md](./docs/IMPLEMENTATION_GUIDE.md) para Device Service
# QUICK START - JARVIS MVP #2 local

Este es el flujo recomendado para conversar con JARVIS y probar la plataforma local.

## 1. Crear `.env`

En la raiz del proyecto:

```env
OPENAI_API_KEY=sk-...
OPENAI_MODEL=gpt-5-mini

OLLAMA_ENABLED=false
OLLAMA_BASE_URL=http://host.docker.internal:11434
OLLAMA_MODEL=llama3.1

ESP32_API_KEY=cambia_esta_clave_local
JARVIS_ESP32_DEVICE_ID=esp32_01
JARVIS_DEVICE_AUTH_REQUIRED=true
```

Si no configuras OpenAI ni Ollama, el sistema usa `mock fallback` y lo muestra claramente.

## 2. Levantar AI Gateway

```powershell
cd "C:\Users\Manuel\Desktop\Proyecto Maximo\MPV"
docker compose -f deployment\docker-compose.yml --env-file .env up --build ai-gateway
```

Health:

```powershell
curl http://localhost:8087/actuator/health
```

## 3. Abrir consola visual

```powershell
.\tools\jarvis-console\start-console.ps1
```

Abrir:

```text
http://localhost:8091
```

## 4. Probar chat

Desde la UI o CLI:

```powershell
python tools\jarvis-chat\chat.py
```

Mensajes utiles:

```text
Hola, quien eres?
Que puedes hacer con Proyecto Maximo?
Consulta el estado del sistema
Muestrame eventos recientes
Que sabes del ESP32?
```

## 5. Probar ESP32 sin hardware

```powershell
$headers = @{ "X-Device-Id"="esp32_01"; "X-Device-Key"="cambia_esta_clave_local" }
$body = @{
  schemaVersion="1.0"
  firmwareVersion="0.1.0"
  deviceId="esp32_01"
  eventType="user.message"
  payload=@{ message="Hola JARVIS desde ESP32" }
  metadata=@{ source="esp32"; transport="http" }
} | ConvertTo-Json -Depth 10

Invoke-RestMethod `
  -Uri http://localhost:8087/api/v1/bridge/esp32/message `
  -Method Post `
  -Headers $headers `
  -ContentType "application/json" `
  -Body $body
```

Documentacion completa: [docs/JARVIS_LOCAL_PLATFORM.md](./docs/JARVIS_LOCAL_PLATFORM.md)

---

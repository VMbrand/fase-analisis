# Evidence - ESP32 Button to Event Service to MySQL

Fecha de referencia: 4 de junio de 2026.

Objetivo: evidenciar el primer flujo completo sin voz y sin IA.

```text
ESP32
  -> WiFi
  -> Backend local / AI Gateway bridge
  -> Event Service
  -> MySQL
```

Evento disparado por boton fisico:

```text
user.attention_started
```

Nombre funcional solicitado:

```text
attention_started
```

Se usa `user.attention_started` porque el `EventValidator` actual exige formato `category.action`.

---

## 1. Alcance implementado

Archivo modificado:

```text
esp32/firmware/src/main.cpp
```

Cambios:

- El boton fisico en `GPIO 33` ya no inicia grabacion de voz.
- El boton envia un evento JSON `user.attention_started`.
- El firmware no inicializa microfono I2S ni speaker I2S en `setup()`.
- El flujo activo no usa STT, IA, OpenAI, Ollama ni audio.
- El evento se envia al backend por HTTP.
- El backend bridge reenvia el evento a `event-service`.
- `event-service` persiste en MySQL mediante la tabla `events`.

Firmware:

```text
0.4.0-attention
```

---

## 2. Endpoint usado por ESP32

Base URL actual:

```text
http://192.168.137.1:8087
```

Path:

```text
POST /api/v1/bridge/esp32/events
```

URL final:

```text
http://192.168.137.1:8087/api/v1/bridge/esp32/events
```

Justificacion:

- El ESP32 habla con el backend local.
- El backend bridge valida headers del dispositivo.
- El bridge reenvia el payload al Event Service.
- El Event Service persiste el evento en MySQL.

Ruta interna:

```text
ESP32
  -> ai-gateway :8087 /api/v1/bridge/esp32/events
  -> BackendHttpClient.postEvent()
  -> event-service :8082 /api/v1/events
  -> EventService.createEvent()
  -> EventRepository.save()
  -> MySQL maximo_db.events
```

---

## 3. Payload enviado

Payload construido por firmware:

```json
{
  "schemaVersion": "1.0",
  "firmwareVersion": "0.4.0-attention",
  "deviceId": "esp32_01",
  "deviceType": "maximo_node_v1",
  "eventType": "user.attention_started",
  "source": "esp32",
  "payload": {
    "action": "attention_started",
    "input": "physical_button",
    "buttonPin": 33,
    "uptimeMs": 123456,
    "freeHeap": 123456,
    "rssi": -55,
    "state": "SENDING"
  },
  "metadata": {
    "transport": "http",
    "flow": "esp32_wifi_backend_eventservice_mysql",
    "trigger": "physical_button",
    "voiceEnabled": false,
    "aiEnabled": false,
    "gatewayBaseUrl": "http://192.168.137.1:8087",
    "firmwareMode": "attention_button_v1"
  }
}
```

Nota:

- `timestamp` no se envia desde ESP32 en esta fase.
- `EventService` asigna `createdAt = Instant.now()` si no llega `timestamp`.

---

## 4. Headers enviados

El firmware agrega:

```text
Content-Type: application/json
X-Device-Id: esp32_01
```

Si existe `ESP32_API_KEY_VALUE`, tambien agrega:

```text
Authorization: Bearer <api-key>
X-Device-Key: <api-key>
```

Regla de seguridad:

- No imprimir API key.
- No imprimir password WiFi.
- No enviar credenciales WiFi al backend.

---

## 5. Respuesta esperada

Respuesta esperada del bridge cuando Event Service esta disponible:

```json
{
  "accepted": true,
  "mode": "real-backend",
  "eventType": "user.attention_started",
  "backend": {
    "mode": "real",
    "created": true,
    "response": {
      "eventId": "evt_...",
      "deviceId": "esp32_01",
      "eventType": "user.attention_started",
      "status": "processed"
    },
    "source": "http://localhost:8082/api/v1/events"
  }
}
```

Respuesta degradada si el bridge recibe pero Event Service no esta disponible:

```json
{
  "accepted": false,
  "mode": "bridge-only",
  "eventType": "user.attention_started",
  "message": "ESP32 event was received by AI Gateway, but Event Service is unavailable"
}
```

Para considerar el flujo completo, debe verse `mode = real-backend`.

---

## 6. Verificacion por API

Consultar ultimos eventos por dispositivo:

```powershell
Invoke-RestMethod "http://localhost:8082/api/v1/events?deviceId=esp32_01&page=0&size=10&sort=createdAt,desc"
```

Resultado esperado:

- Debe existir un item con:
  - `deviceId = esp32_01`
  - `eventType = user.attention_started`
  - `payload` con `action = attention_started`
  - `metadata` con `voiceEnabled = false`
  - `metadata` con `aiEnabled = false`

---

## 7. Verificacion por MySQL

Consulta:

```sql
SELECT
  eventId,
  deviceId,
  eventType,
  payload,
  metadata,
  createdAt,
  processedAt
FROM events
WHERE deviceId = 'esp32_01'
  AND eventType = 'user.attention_started'
ORDER BY createdAt DESC
LIMIT 10;
```

Resultado esperado:

```text
eventType = user.attention_started
payload.action = attention_started
payload.input = physical_button
metadata.flow = esp32_wifi_backend_eventservice_mysql
metadata.voiceEnabled = false
metadata.aiEnabled = false
```

---

## 8. Prueba manual sin ESP32

Esta prueba valida backend, Event Service y MySQL sin hardware.

```powershell
$body = @{
  schemaVersion = "1.0"
  firmwareVersion = "0.4.0-attention"
  deviceId = "esp32_01"
  deviceType = "maximo_node_v1"
  eventType = "user.attention_started"
  source = "esp32"
  payload = @{
    action = "attention_started"
    input = "manual_api_test"
    buttonPin = 33
    uptimeMs = 1
    freeHeap = 1
    rssi = -50
    state = "SENDING"
  }
  metadata = @{
    transport = "http"
    flow = "manual_backend_eventservice_mysql"
    trigger = "manual_api_test"
    voiceEnabled = $false
    aiEnabled = $false
    firmwareMode = "attention_button_v1"
  }
} | ConvertTo-Json -Depth 5

Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8087/api/v1/bridge/esp32/events" `
  -ContentType "application/json" `
  -Body $body
```

Si `ai-gateway` exige API key, agregar:

```powershell
-Headers @{
  "X-Device-Id" = "esp32_01"
  "X-Device-Key" = "<ESP32_API_KEY>"
}
```

---

## 9. Prueba directa del Event Service

Esta prueba salta el bridge y valida solo Event Service + MySQL.

```powershell
$body = @{
  deviceId = "esp32_01"
  deviceType = "maximo_node_v1"
  eventType = "user.attention_started"
  source = "esp32"
  payload = @{
    action = "attention_started"
    input = "direct_event_service_test"
  }
  metadata = @{
    transport = "http"
    flow = "direct_eventservice_mysql"
    voiceEnabled = $false
    aiEnabled = $false
  }
} | ConvertTo-Json -Depth 5

Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8082/api/v1/events" `
  -ContentType "application/json" `
  -Body $body
```

---

## 10. Criterios de aceptacion

El flujo queda aceptado si:

- Al presionar el boton fisico se dispara un POST HTTP.
- El evento enviado es `user.attention_started`.
- El payload contiene `action = attention_started`.
- El firmware no inicializa ni usa voz.
- El firmware no llama IA.
- El bridge responde `mode = real-backend`.
- `event-service` responde `status = processed`.
- MySQL contiene el evento en `events`.

---

## 11. Estado de verificacion local

Verificaciones intentadas en la sesion de implementacion:

```text
pio run
platformio run
GET http://localhost:8082/actuator/health
GET http://localhost:8087/actuator/health
docker ps
```

Resultado:

```text
PlatformIO no esta instalado en el entorno actual.
event-service :8082 no respondio dentro del timeout local.
ai-gateway :8087 no respondio dentro del timeout local.
Docker Desktop / Docker API no esta disponible en la sesion actual.
```

Por tanto, la validacion end-to-end fisica queda pendiente hasta levantar:

```text
MySQL
event-service
ai-gateway
```

Comando recomendado cuando el entorno este activo:

```powershell
docker compose up mysql event-service ai-gateway
```

Luego ejecutar la prueba manual del punto 8 o presionar el boton fisico del ESP32.

---

## 12. Evidencia visual recomendada

Para Fondo Emprender y demo tecnica, grabar:

1. ESP32 encendido con OLED mostrando `Maximo Node`.
2. Presion del boton fisico.
3. OLED mostrando `Atencion enviada`.
4. Consola serial mostrando `POST .../api/v1/bridge/esp32/events`.
5. Respuesta HTTP 200.
6. Consulta API o MySQL mostrando `user.attention_started`.

---

## 13. Limitaciones actuales

- El firmware sigue siendo monolitico en `main.cpp`; la modularizacion PlatformIO esta disenada, no aplicada.
- El evento se envia por HTTP; MQTT queda para una fase posterior.
- No hay cola offline persistente todavia.
- El bridge depende de que `event-service` este levantado para completar el flujo.
- El `timestamp` lo asigna backend.
- La compilacion PlatformIO no fue ejecutada en esta sesion porque `pio` no esta instalado.

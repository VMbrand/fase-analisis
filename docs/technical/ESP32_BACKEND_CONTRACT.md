# ESP32 BACKEND CONTRACT

**Proyecto:** Maximo Node / Maximo Core  
**Firmware auditado:** `0.4.0-attention`  
**Fecha de corte:** 2026-06-13  
**Prioridad:** P0  
**Estado global:** PARCIAL

## 1. Alcance y responsabilidades

Este contrato conecta Maximo Node con el backend sin convertir al ESP32 en cliente de IA ni fuente de verdad.

- El ESP32 detecta hechos físicos y emite eventos.
- `ai-gateway` actúa hoy como bridge/adaptador.
- `event-service` persiste eventos y es su fuente canónica.
- `device-service` persiste heartbeat y es fuente canónica de dispositivos.
- El ESP32 no envía datos personales sensibles.
- El ESP32 no llama proveedores de IA.
- El ESP32 no envía audio en el MVP.
- El código de audio inactivo se mantiene aislado y documentado como fuera de alcance.

## 2. Ruta actual y ruta objetivo

| Flujo | Ruta | Estado |
|---|---|---|
| Evento desde firmware | `POST /api/v1/bridge/esp32/events` | EXISTENTE |
| Heartbeat desde firmware | `POST /api/v1/bridge/esp32/heartbeat` | EXISTENTE, no durable |
| Bridge a eventos | `POST /api/v1/events` | EXISTENTE/PARCIAL |
| Bridge a heartbeat durable | `POST /api/v1/devices/{deviceId}/heartbeat` | FALTANTE EN EL FLUJO |
| Audio | `POST /api/v1/bridge/esp32/audio` | EXISTE EN BACKEND, NO MVP |

El endpoint público del dispositivo puede continuar temporalmente en el bridge. El contrato canónico interno para eventos es `/api/v1/events`.

### Contradicción de formato detectada

El ejemplo funcional simplificado:

```json
{
  "deviceId": "maximo_node_01",
  "eventType": "user.attention_started",
  "source": "physical_button",
  "timestamp": 1715000000,
  "payload": {
    "value": 1
  }
}
```

no es aceptado tal cual por el bridge actual: faltan `schemaVersion`, `eventId` y `firmwareVersion`, y su DTO espera un `Instant` ISO-8601 en vez de epoch numérico. La decisión contractual es conservar el envelope completo en el canal ESP32 y normalizar timestamps a ISO-8601 UTC. El adaptador puede aceptar epoch en una futura versión compatible, pero no debe documentarse como existente.

El heartbeat simplificado con `firmwareVersion`, `wifiRssi` y `uptimeSeconds` dentro de `payload` sí se conserva como modelo lógico; el bridge traduce los nombres reales actuales `rssi` y `uptimeMs`.

## 3. Envelope de evento

**Responsable:** `ai-gateway` bridge para validación/adaptación; `event-service` para persistencia.  
**Consumidor:** bridge y posteriormente gateway IoT.  
**Headers requeridos actuales:**

```http
Content-Type: application/json
X-Device-Id: esp32_01
Authorization: Bearer <device-key>
X-Correlation-Id: <uuid>
```

`X-Device-Key` es aceptado por el bridge, pero el firmware actual usa `Authorization`. `X-Firmware-Version` puede agregarse después; no sustituye el campo del payload.

**Request real compatible:**

```json
{
  "schemaVersion": "1.0",
  "eventId": "evt_1715000000_ab12cd34",
  "deviceId": "esp32_01",
  "firmwareVersion": "0.4.0-attention",
  "eventType": "user.attention_started",
  "source": "esp32",
  "timestamp": "2026-06-13T15:00:00Z",
  "payload": {
    "action": "attention_started",
    "input": "physical_button",
    "buttonPin": 4,
    "uptimeMs": 120000,
    "freeHeap": 218400,
    "rssi": -62,
    "state": "ONLINE",
    "sequence": 14
  },
  "metadata": {
    "transport": "wifi",
    "trigger": "physical_button",
    "voiceEnabled": false,
    "aiEnabled": false,
    "firmwareMode": "attention"
  }
}
```

El firmware actual puede omitir `timestamp`; el bridge debe asignar `receivedAt` UTC y conservar que el tiempo fue inferido. Cuando el reloj del dispositivo sea confiable, enviará ISO-8601 UTC.

## 4. Contrato `user.attention_started`

**Nombre:** Attention Started Event  
**Prioridad:** P0  
**Estado:** EXISTENTE  
**Endpoint:** `POST /api/v1/bridge/esp32/events`  
**Método:** POST  
**Tabla:** `events`  
**Entidad:** Event

**Validaciones:**

- `schemaVersion` igual a `1.0`.
- `eventId` no vacío y <= 50.
- `deviceId` cumple `^[a-z0-9_]{1,32}$`.
- `eventType` igual a `user.attention_started`.
- `X-Device-Id` coincide con `deviceId`.
- `payload.input` igual a `physical_button` en firmware actual.
- `sequence` no negativo.
- Payload y metadata dentro del límite que defina la API.

**Respuesta objetivo:**

```json
{
  "accepted": true,
  "eventId": "evt_1715000000_ab12cd34",
  "receivedAt": "2026-06-13T15:00:01Z",
  "mode": "real-backend",
  "eventType": "user.attention_started",
  "correlationId": "c2d43d2e-40d4-4a55-aaba-c861f8f8fa63"
}
```

**Códigos objetivo:** 201/202 aceptado durablemente; 200 solo para replay idempotente; 400 validación; 401 credencial; 409 conflicto; 502/503 backend no durable.

**Errores esperados:** identidad de dispositivo inconsistente, schema no soportado, evento duplicado divergente, event-service no disponible.

**Riesgo actual:** el bridge puede responder HTTP 200 con `accepted:false` cuando falla `event-service`. Esto debe corregirse durante la implementación P0.

**Fase:** 1.

## 5. Contrato `device.heartbeat`

**Nombre:** Device Heartbeat  
**Prioridad:** P0  
**Estado:** PARCIAL  
**Endpoint actual:** `POST /api/v1/bridge/esp32/heartbeat`  
**Destino durable objetivo:** `POST /api/v1/devices/{deviceId}/heartbeat`  
**Tabla:** `devices.lastHeartbeat`, `devices.lastSeen`  
**Entidad:** Device

```json
{
  "schemaVersion": "1.0",
  "eventId": "evt_1715000000_hb12cd34",
  "deviceId": "esp32_01",
  "firmwareVersion": "0.4.0-attention",
  "eventType": "device.heartbeat",
  "source": "firmware",
  "timestamp": "2026-06-13T15:00:00Z",
  "payload": {
    "firmwareVersion": "0.4.0-attention",
    "wifiRssi": -62,
    "uptimeSeconds": 120,
    "freeHeap": 218400,
    "state": "ONLINE",
    "sequence": 15
  },
  "metadata": {
    "transport": "wifi",
    "networkMode": "station",
    "audioCapable": false,
    "voiceEnabled": false,
    "aiEnabled": false,
    "firmwareMode": "attention"
  }
}
```

El payload anterior es el contrato normalizado. El firmware actual usa `uptimeMs` y `rssi`; el bridge debe mapearlos a `uptimeSeconds` y `wifiRssi` sin perder el original si se necesita auditoría.

**Respuesta objetivo:**

```json
{
  "accepted": true,
  "deviceId": "esp32_01",
  "lastHeartbeat": "2026-06-13T15:00:01Z",
  "isOnline": true,
  "correlationId": "c2d43d2e-40d4-4a55-aaba-c861f8f8fa63"
}
```

**Validaciones:** dispositivo registrado, credencial válida, versión de firmware no vacía, RSSI entre -120 y 0 cuando exista, uptime no negativo, idempotencia por `eventId`.

**Códigos objetivo:** 202/200, 400, 401, 404, 409, 503.

**Riesgos actuales:**

- El bridge guarda el último heartbeat en memoria; se pierde al reiniciar.
- `device-service` no falla si el dispositivo no existe.
- El bridge no actualiza actualmente la tabla `devices`.
- `isOnline` se calcula con una ventana fija de cinco minutos.

**Fase:** 1, antes de declarar dashboard de dispositivos como real.

## 6. Estados del nodo

Los estados obligatorios de firmware son:

| Estado | Evento permitido | Comportamiento backend |
|---|---|---|
| `BOOT` | heartbeat inicial opcional | registrar inicio, no declarar online todavía |
| `WIFI_CONFIG` | telemetría local limitada | no generar alerta de caída |
| `WIFI_CONNECTING` | reintentos | registrar estado si hay conectividad |
| `ONLINE` | heartbeat y eventos | estado operativo |
| `OFFLINE_RETRY` | cola local | reintentar con backoff e idempotencia |
| `FACTORY_RESET` | evento administrativo futuro | requerir reprovisionamiento |

El estado del firmware no sustituye el estado administrativo de `device-service`. El backend calcula conectividad con heartbeat y conserva el estado reportado como telemetría.

## 7. Idempotencia, orden y reintentos

- `eventId` se genera una vez y se reutiliza en cada reintento.
- Reintento con mismo contenido: éxito idempotente.
- Mismo `eventId` con contenido diferente: `409 CONFLICT`.
- El firmware usa backoff con jitter y cola local acotada.
- El backend no presupone entrega ordenada.
- `sequence` ayuda a detectar huecos, pero no es clave primaria.
- El acuse solo confirma persistencia durable; no confirma automatización ni aprendizaje.

## 8. Seguridad

- Credencial única por dispositivo; no una clave global en producción.
- Rotación y revocación futuras mediante provisioning.
- TLS obligatorio fuera de desarrollo.
- Separar credenciales de dispositivo, usuario y servicio.
- No almacenar claves en repositorio ni imprimirlas en logs.
- Aplicar límites de tamaño, frecuencia y replay.
- `deviceId` no es secreto y no autentica por sí solo.

## 9. Persistencia y fuentes canónicas

| Dato | Fuente canónica | Tratamiento |
|---|---|---|
| Evento físico | `events` | Conservar |
| Inventario y heartbeat | `devices` | Conservar |
| Estado temporal del bridge | Memoria del `ai-gateway` | No canónico |
| `core_device_events` | Core no integrado | No usar para MVP |
| `core_device_health` | Core no integrado | Migrar/archivar tras ADR |

## 10. Observabilidad

Mínimos P0:

- `correlationId`, `eventId`, `deviceId`, resultado y latencia.
- Métricas de eventos aceptados, rechazados, reintentos y atraso.
- Último heartbeat durable.
- Nunca registrar credenciales ni payload de audio.
- Alertar por tasa de rechazo y dispositivos sin heartbeat.

## 11. Contratos fuera de MVP

- Audio, voz y streaming.
- Llamadas directas a IA.
- Ejecución de actuadores desde recomendaciones.
- MQTT público y provisioning masivo.
- OTA remota.

Estos temas requieren contratos P3 y análisis de seguridad independiente.

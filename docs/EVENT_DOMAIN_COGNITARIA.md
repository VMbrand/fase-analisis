# Event Domain - Cognitaria / Maximo Core

Fecha de referencia: 3 de junio de 2026.

Objetivo: definir el dominio de eventos para capturar cualquier evento fisico o digital dentro de Cognitaria, incluyendo sensores, botones, relays, sistema, usuarios, automatizaciones e integraciones.

Este dominio es la base de trazabilidad, automatizacion, auditoria, analitica y aprendizaje futuro.

---

## 1. Principio arquitectonico

Todo cambio relevante del sistema debe poder expresarse como evento.

Un evento representa algo que ya ocurrio:

- Un sensor midio temperatura.
- Un boton fue presionado.
- Un relay cambio de estado.
- Un usuario ejecuto una accion.
- Una automatizacion fue evaluada.
- Una integracion recibio datos externos.
- Un servicio del sistema fallo o se recupero.

Regla central:

```text
El evento no ejecuta la accion.
El evento registra que algo ocurrio.
Los servicios posteriores deciden que hacer con esa informacion.
```

Esto mantiene el sistema desacoplado y preparado para HTTP, MQTT, WebSocket, microservicios, agentes IA y analitica.

---

## 2. Modelo conceptual

```text
Event
  -> EventType
  -> EventSource
  -> EventCategory
  -> EventMetadata
  -> Payload
```

### Event

Entidad principal append-only. Es el registro inmutable de un hecho fisico o digital.

Campos minimos:

| Campo | Tipo | Obligatorio | Descripcion |
| --- | --- | --- | --- |
| `eventId` | string | Si | Identificador unico. Recomendado: ULID o UUID v7. |
| `tenantId` | string | Futuro | Cliente/organizacion propietaria del evento. |
| `eventType` | string | Si | Nombre semantico del evento. Ej: `sensor.temperature.measured`. |
| `eventCategory` | string | Si | Clasificacion funcional. Ej: `TELEMETRY`. |
| `source` | object | Si | Origen fisico o digital del evento. |
| `payload` | object | Si | Datos especificos del evento. |
| `metadata` | object | Si | Trazabilidad, seguridad, versionado y contexto. |
| `occurredAt` | timestamp | Si | Momento real en que ocurrio el evento. |
| `receivedAt` | timestamp | Si | Momento en que backend recibio el evento. |
| `processedAt` | timestamp | No | Momento en que fue procesado. |
| `schemaVersion` | string | Si | Version del contrato del evento. |

Contrato recomendado:

```json
{
  "eventId": "evt_01J0Z4N9Q7M9N3R0E4K2V1P8AX",
  "tenantId": "org_001",
  "eventType": "sensor.temperature.measured",
  "eventCategory": "TELEMETRY",
  "schemaVersion": "1.0",
  "source": {
    "sourceType": "HARDWARE_DEVICE",
    "sourceId": "esp32_01",
    "gatewayId": "edge_001",
    "deviceType": "esp32_devkit_v1"
  },
  "payload": {
    "temperature": 28.4,
    "humidity": 61.2,
    "unit": "celsius"
  },
  "metadata": {
    "traceId": "trc_01J0Z4N9Q7M9N3R0E4K2V1P8AX",
    "correlationId": "cor_01J0Z4N8WRST",
    "causationId": null,
    "producer": "firmware",
    "producerVersion": "0.3.0",
    "transport": "HTTP",
    "priority": "NORMAL",
    "privacyLevel": "INTERNAL",
    "quality": {
      "confidence": 0.98,
      "signalStrength": -61,
      "batteryLevel": null
    }
  },
  "occurredAt": "2026-06-03T20:15:30Z",
  "receivedAt": "2026-06-03T20:15:31Z"
}
```

---

## 3. EventType

`EventType` define semanticamente que ocurrio.

Convencion:

```text
domain.entity_or_signal.action
```

Ejemplos:

- `sensor.temperature.measured`
- `button.physical.pressed`
- `relay.state.changed`
- `system.health.reported`
- `user.session.started`
- `automation.rule.evaluated`
- `integration.webhook.received`

Reglas:

- Usar minusculas.
- Separar niveles con punto.
- No usar espacios.
- No incluir valores dinamicos en el nombre.
- No cambiar el significado de un `eventType` existente.
- Si cambia el payload de forma incompatible, subir `schemaVersion`.

### Catalogo inicial

#### Sensores

| EventType | Categoria | Payload minimo |
| --- | --- | --- |
| `sensor.temperature.measured` | `TELEMETRY` | `temperature`, `unit` |
| `sensor.humidity.measured` | `TELEMETRY` | `humidity`, `unit` |
| `sensor.motion.detected` | `TELEMETRY` | `motionDetected`, `confidence` |
| `sensor.distance.measured` | `TELEMETRY` | `distance`, `unit` |
| `sensor.sound.clap_detected` | `TELEMETRY` | `confidence`, `amplitude` |
| `sensor.audio.captured` | `MEDIA` | `durationMs`, `format`, `sizeBytes` |

#### Botones

| EventType | Categoria | Payload minimo |
| --- | --- | --- |
| `button.physical.pressed` | `USER_ACTION` | `buttonId`, `pressType`, `durationMs` |
| `button.physical.released` | `USER_ACTION` | `buttonId` |
| `button.virtual.pressed` | `USER_ACTION` | `buttonId`, `screen` |

#### Relays y actuadores

| EventType | Categoria | Payload minimo |
| --- | --- | --- |
| `relay.state.changed` | `STATE_CHANGE` | `relayId`, `previousState`, `newState` |
| `relay.command.requested` | `COMMAND` | `relayId`, `desiredState` |
| `relay.command.executed` | `ACTUATION` | `relayId`, `result` |
| `actuator.output.changed` | `STATE_CHANGE` | `actuatorId`, `outputType`, `value` |

#### Dispositivo y edge

| EventType | Categoria | Payload minimo |
| --- | --- | --- |
| `device.booted` | `LIFECYCLE` | `firmwareVersion`, `bootReason` |
| `device.heartbeat.received` | `SYSTEM_HEALTH` | `uptimeMs`, `signalStrength` |
| `device.status.changed` | `STATE_CHANGE` | `previousStatus`, `newStatus` |
| `device.wifi_config.started` | `LIFECYCLE` | `mode` |
| `device.wifi.connected` | `LIFECYCLE` | `ssidHash`, `rssi` |
| `device.wifi.failed` | `FAILURE` | `reason`, `retryCount` |
| `edge.gateway.online` | `SYSTEM_HEALTH` | `gatewayId` |
| `edge.gateway.offline` | `SYSTEM_HEALTH` | `gatewayId`, `reason` |

#### Sistema

| EventType | Categoria | Payload minimo |
| --- | --- | --- |
| `system.service.started` | `LIFECYCLE` | `serviceName`, `version` |
| `system.service.stopped` | `LIFECYCLE` | `serviceName`, `reason` |
| `system.health.reported` | `SYSTEM_HEALTH` | `status`, `checks` |
| `system.error.occurred` | `FAILURE` | `errorCode`, `message` |
| `system.backup.completed` | `OPERATIONS` | `backupId`, `status` |

#### Usuario

| EventType | Categoria | Payload minimo |
| --- | --- | --- |
| `user.session.started` | `USER_ACTION` | `userId`, `channel` |
| `user.session.ended` | `USER_ACTION` | `userId`, `durationMs` |
| `user.command.submitted` | `USER_ACTION` | `commandType`, `channel` |
| `user.feedback.submitted` | `FEEDBACK` | `rating`, `sourceType` |
| `user.preference.changed` | `STATE_CHANGE` | `preferenceKey` |

#### Automatizacion

| EventType | Categoria | Payload minimo |
| --- | --- | --- |
| `automation.rule.created` | `AUTOMATION` | `ruleId`, `name` |
| `automation.rule.evaluated` | `AUTOMATION` | `ruleId`, `matched` |
| `automation.action.proposed` | `AUTOMATION` | `actionType`, `riskLevel` |
| `automation.action.approved` | `AUTOMATION` | `actionId`, `approvedBy` |
| `automation.action.executed` | `AUTOMATION` | `actionId`, `result` |
| `automation.action.failed` | `FAILURE` | `actionId`, `errorCode` |

#### Integraciones

| EventType | Categoria | Payload minimo |
| --- | --- | --- |
| `integration.webhook.received` | `INTEGRATION` | `provider`, `webhookType` |
| `integration.api.requested` | `INTEGRATION` | `provider`, `endpoint` |
| `integration.api.completed` | `INTEGRATION` | `provider`, `statusCode` |
| `integration.api.failed` | `FAILURE` | `provider`, `errorCode` |

#### IA futura

| EventType | Categoria | Payload minimo |
| --- | --- | --- |
| `ai.intent.detected` | `AI_DECISION` | `intent`, `confidence` |
| `ai.suggestion.created` | `AI_DECISION` | `suggestionType`, `riskLevel` |
| `ai.suggestion.accepted` | `FEEDBACK` | `suggestionId` |
| `ai.suggestion.rejected` | `FEEDBACK` | `suggestionId`, `reason` |
| `ai.tool.requested` | `AI_DECISION` | `toolName`, `riskLevel` |
| `ai.tool.executed` | `AUDIT` | `toolName`, `result` |

---

## 4. EventSource

`EventSource` define de donde viene el evento.

Campos:

| Campo | Descripcion |
| --- | --- |
| `sourceType` | Tipo general de origen. |
| `sourceId` | Identificador estable del origen. |
| `gatewayId` | Gateway local si aplica. |
| `deviceType` | Tipo fisico o digital. |
| `serviceName` | Servicio productor si aplica. |
| `channel` | HTTP, MQTT, WS, DASHBOARD, MOBILE, SCHEDULER. |

Tipos permitidos:

| sourceType | Uso |
| --- | --- |
| `HARDWARE_DEVICE` | ESP32, sensores, actuadores. |
| `EDGE_GATEWAY` | Servidor local o gateway local. |
| `BACKEND_SERVICE` | Microservicios Spring Boot. |
| `WEB_APP` | Dashboard web. |
| `MOBILE_APP` | App movil futura. |
| `AI_GATEWAY` | Capa cognitiva. |
| `AUTOMATION_ENGINE` | Motor de reglas. |
| `INTEGRATION` | API externa o webhook. |
| `SIMULATOR` | Simulador de eventos. |
| `SYSTEM_SCHEDULER` | Tareas programadas. |

---

## 5. EventCategory

`EventCategory` permite clasificar eventos por funcion, no por origen.

| Categoria | Descripcion | Ejemplo |
| --- | --- | --- |
| `TELEMETRY` | Medicion fisica o lectura de sensor. | `sensor.temperature.measured` |
| `USER_ACTION` | Accion humana directa. | `button.physical.pressed` |
| `COMMAND` | Orden solicitada. | `relay.command.requested` |
| `ACTUATION` | Accion fisica ejecutada. | `relay.command.executed` |
| `STATE_CHANGE` | Cambio de estado. | `relay.state.changed` |
| `LIFECYCLE` | Arranque, apagado, registro, configuracion. | `device.booted` |
| `SYSTEM_HEALTH` | Estado operativo. | `device.heartbeat.received` |
| `AUTOMATION` | Evaluacion o ejecucion de reglas. | `automation.rule.evaluated` |
| `INTEGRATION` | Interaccion con servicios externos. | `integration.webhook.received` |
| `AI_DECISION` | Sugerencia o decision IA no necesariamente ejecutada. | `ai.suggestion.created` |
| `AUDIT` | Evidencia de accion sensible. | `ai.tool.executed` |
| `SECURITY` | Seguridad, permisos, rate limits. | `security.policy.violated` |
| `FEEDBACK` | Retroalimentacion humana. | `user.feedback.submitted` |
| `FAILURE` | Error, falla o degradacion. | `system.error.occurred` |
| `MEDIA` | Audio, imagen o archivos capturados. | `sensor.audio.captured` |
| `OPERATIONS` | Operacion interna. | `system.backup.completed` |

---

## 6. EventMetadata

`EventMetadata` no debe guardar el dato principal del evento. Debe guardar informacion transversal para auditoria, trazabilidad, seguridad y calidad.

Campos recomendados:

| Campo | Descripcion |
| --- | --- |
| `traceId` | Traza tecnica de la solicitud. |
| `correlationId` | Agrupa eventos relacionados a un mismo flujo. |
| `causationId` | Evento o comando que causo este evento. |
| `producer` | Firmware, backend, dashboard, automation, ai_gateway. |
| `producerVersion` | Version del productor. |
| `transport` | HTTP, MQTT, WebSocket, internal_event, scheduler. |
| `priority` | LOW, NORMAL, HIGH, CRITICAL. |
| `privacyLevel` | PUBLIC, INTERNAL, CONFIDENTIAL, SENSITIVE. |
| `securityContext` | Usuario, rol, scopes, decision de permisos. |
| `quality` | Confianza, RSSI, bateria, latencia, duplicado. |
| `geo` | Ubicacion aproximada si aplica y si esta autorizada. |
| `retentionPolicy` | Politica de retencion. |
| `tags` | Etiquetas para analitica. |

Ejemplo:

```json
{
  "traceId": "trc_01J0Z4N9Q7M9N3R0E4K2V1P8AX",
  "correlationId": "cor_wifi_setup_001",
  "causationId": "evt_previous_id",
  "producer": "firmware",
  "producerVersion": "0.3.0",
  "transport": "HTTP",
  "priority": "NORMAL",
  "privacyLevel": "INTERNAL",
  "securityContext": {
    "authType": "DEVICE_API_KEY",
    "scope": "events:write"
  },
  "quality": {
    "confidence": 0.92,
    "rssi": -64,
    "latencyMs": 180,
    "duplicate": false
  },
  "retentionPolicy": "HOT_90_DAYS_ARCHIVE_5_YEARS",
  "tags": ["pilot", "home", "esp32"]
}
```

---

## 7. Taxonomia completa

Taxonomia por dominio:

```text
sensor.*
button.*
relay.*
actuator.*
device.*
edge.*
system.*
user.*
automation.*
integration.*
ai.*
security.*
business.*
```

Taxonomia por fuente:

```text
HARDWARE_DEVICE
EDGE_GATEWAY
BACKEND_SERVICE
WEB_APP
MOBILE_APP
AI_GATEWAY
AUTOMATION_ENGINE
INTEGRATION
SIMULATOR
SYSTEM_SCHEDULER
```

Taxonomia por categoria:

```text
TELEMETRY
USER_ACTION
COMMAND
ACTUATION
STATE_CHANGE
LIFECYCLE
SYSTEM_HEALTH
AUTOMATION
INTEGRATION
AI_DECISION
AUDIT
SECURITY
FEEDBACK
FAILURE
MEDIA
OPERATIONS
```

Taxonomia por privacidad:

```text
PUBLIC
INTERNAL
CONFIDENTIAL
SENSITIVE
```

Taxonomia por criticidad:

```text
LOW
NORMAL
HIGH
CRITICAL
```

---

## 8. Clasificacion

Cada evento debe clasificarse al menos por:

1. Tipo: `eventType`.
2. Categoria: `eventCategory`.
3. Fuente: `source.sourceType`.
4. Privacidad: `metadata.privacyLevel`.
5. Criticidad: `metadata.priority`.
6. Version: `schemaVersion`.

### Matriz de decisiones

| Evento | Privacidad | Retencion | IA externa permitida |
| --- | --- | --- | --- |
| Temperatura | INTERNAL | Alta | Si, anonimizado |
| Heartbeat | INTERNAL | Media | Si, agregado |
| Boton fisico | CONFIDENTIAL | Alta | Solo anonimizado |
| Audio | SENSITIVE | Controlada | No sin autorizacion |
| Nota clinica | SENSITIVE | Controlada | No sin autorizacion expresa |
| Auditoria de permisos | CONFIDENTIAL | Alta | No |
| Feedback comercial | CONFIDENTIAL | Media | Solo anonimizado |

---

## 9. Versionado

### Versionado de contrato

Campo obligatorio:

```json
"schemaVersion": "1.0"
```

Reglas:

- Cambios compatibles mantienen version mayor:
  - agregar campo opcional,
  - agregar metadata opcional,
  - ampliar catalogo de valores sin romper consumidores.
- Cambios incompatibles suben version mayor:
  - eliminar campo,
  - cambiar tipo,
  - cambiar significado de un campo,
  - hacer obligatorio un campo antes opcional.

### Versionado por tipo de evento

Cada `eventType` debe tener contrato propio:

```text
sensor.temperature.measured@1.0
sensor.temperature.measured@1.1
sensor.temperature.measured@2.0
```

Recomendacion: almacenar `schemaVersion` en la fila del evento, no depender solo del codigo actual.

### Compatibilidad

Los consumidores deben ser tolerantes:

- Ignorar campos desconocidos.
- Validar campos obligatorios.
- Rechazar eventos sin `eventType`, `source`, `payload`, `occurredAt` o `schemaVersion`.
- Registrar eventos rechazados como `system.event.rejected`.

---

## 10. Trazabilidad

Para reconstruir flujos completos se usan:

| Campo | Funcion |
| --- | --- |
| `eventId` | Identifica el hecho. |
| `traceId` | Sigue una solicitud tecnica. |
| `correlationId` | Agrupa proceso completo. |
| `causationId` | Indica que evento o comando causo el actual. |
| `sourceId` | Identifica origen. |
| `tenantId` | Aisla cliente/organizacion. |
| `userId` | Identifica usuario si aplica. |
| `deviceId` | Identifica dispositivo si aplica. |
| `gatewayId` | Identifica servidor local si aplica. |

Ejemplo de flujo:

```text
button.physical.pressed
  correlationId = cor_123
  eventId = evt_001

automation.rule.evaluated
  correlationId = cor_123
  causationId = evt_001
  eventId = evt_002

relay.command.requested
  correlationId = cor_123
  causationId = evt_002
  eventId = evt_003

relay.command.executed
  correlationId = cor_123
  causationId = evt_003
  eventId = evt_004
```

---

## 11. Almacenamiento de millones de eventos

### Problema

Una tabla `events` simple funciona para MVP, pero millones de eventos pueden degradar:

- inserts,
- consultas por fecha,
- consultas por dispositivo,
- dashboards,
- automatizaciones,
- retencion historica,
- backups.

### Estrategia recomendada

#### 1. Append-only real

No actualizar eventos historicos salvo campos estrictamente operativos como `processedAt`.

No usar `deletedAt` para eventos operativos normales. Para correcciones, crear eventos compensatorios:

- `system.event.corrected`
- `system.event.invalidated`

#### 2. Particionamiento por tiempo

Particionar por `occurredAt` o `createdAt`.

MVP:

```text
events_2026
events_2027
```

Produccion:

```text
events_2026_01
events_2026_02
events_2026_03
```

En MySQL 8:

- particion por rango temporal,
- evitar llaves unicas que no incluyan la columna de particion si MySQL lo exige,
- planear migracion antes de alto volumen.

#### 3. Indices compuestos, no indices excesivos

Indices base:

```sql
idx_tenant_occurred        (tenantId, occurredAt)
idx_device_occurred        (deviceId, occurredAt)
idx_type_occurred          (eventType, occurredAt)
idx_category_occurred      (eventCategory, occurredAt)
idx_source_occurred        (sourceType, sourceId, occurredAt)
idx_correlation            (correlationId)
```

Regla: no indexar cada campo del payload JSON. Si un campo JSON se consulta mucho, crear columna generada e indexarla.

Ejemplo:

```sql
temperature DECIMAL(6,2)
  GENERATED ALWAYS AS (JSON_EXTRACT(payload, '$.temperature')) STORED
```

#### 4. Separar escritura de lectura

La tabla `events` debe optimizarse para escritura.

Para dashboards, crear proyecciones:

- `device_latest_state`
- `event_daily_counts`
- `automation_rule_stats`
- `sensor_hourly_metrics`
- `system_health_summary`

Esto evita consultar millones de filas para cada pantalla.

#### 5. Keyset pagination

Evitar:

```sql
LIMIT 100 OFFSET 500000
```

Usar:

```sql
WHERE occurredAt < :lastSeenOccurredAt
ORDER BY occurredAt DESC
LIMIT 100
```

O combinar:

```sql
WHERE (occurredAt, eventId) < (:lastOccurredAt, :lastEventId)
ORDER BY occurredAt DESC, eventId DESC
LIMIT 100
```

#### 6. Batch ingestion

Para ESP32 y edge:

- Permitir envio individual en MVP.
- Agregar endpoint batch para produccion:

```text
POST /api/v1/events/batch
```

El servidor local puede acumular eventos cuando no hay internet y sincronizar por lotes.

#### 7. Hot, warm, cold storage

| Capa | Retencion | Uso |
| --- | --- | --- |
| Hot | 30-90 dias | Dashboard, automatizacion, soporte |
| Warm | 12-24 meses | Analitica, reportes, Fondo Emprender |
| Cold | 3-5 anos | Auditoria, historico, ML anonimo |

MVP:

- MySQL para hot/warm.

Escala:

- MySQL para datos recientes.
- Almacenamiento analitico para historico: ClickHouse, BigQuery, S3/Parquet o equivalente.
- Backups incrementales y archivado por particion.

#### 8. CQRS y event projections

Event Store:

```text
events
```

Read models:

```text
device_current_state
event_metrics_daily
customer_usage_summary
automation_effectiveness
learning_observations
```

Esto permite que el sistema aprenda sin forzar consultas pesadas sobre la tabla primaria.

#### 9. MQTT y cola futura

Cuando el volumen crezca:

```text
ESP32 / Gateway
  -> MQTT
  -> Event Ingestion Service
  -> Event Store
  -> Projections
  -> Automation / AI / Dashboard
```

El broker no reemplaza la base de datos. Solo desacopla transporte y procesamiento.

#### 10. Observabilidad

Metricas minimas:

- eventos recibidos por segundo,
- eventos rechazados,
- latencia de ingestion,
- tamano de cola local,
- duplicados,
- eventos por tenant,
- eventos por dispositivo,
- tiempo promedio de consulta,
- crecimiento por particion.

---

## 12. Evolucion del esquema actual

La tabla actual `events` ya cubre MVP:

```text
eventId
deviceId
eventType
payload
metadata
processedAt
createdAt
version
```

Para el Event Domain completo, debe evolucionar hacia:

```text
eventId
tenantId
userId
deviceId
gatewayId
eventType
eventCategory
sourceType
sourceId
payload
metadata
schemaVersion
occurredAt
receivedAt
processedAt
correlationId
causationId
traceId
privacyLevel
priority
```

Recomendacion:

- No romper MVP actual.
- Agregar campos gradualmente.
- Mantener `metadata` JSON como respaldo.
- Crear registry de `event_types` cuando el catalogo crezca.
- Crear proyecciones antes de que el dashboard dependa de consultas pesadas.

---

## 13. Reglas de calidad

Todo evento debe cumplir:

- `eventId` unico.
- `eventType` valido.
- `eventCategory` valida.
- `source.sourceType` valido.
- `payload` JSON.
- `metadata` JSON.
- `occurredAt` presente.
- `schemaVersion` presente.
- `privacyLevel` definido.

El sistema debe rechazar o poner en cuarentena:

- eventos sin origen,
- eventos sin tipo,
- eventos con version desconocida,
- eventos sensibles sin clasificacion,
- eventos duplicados,
- eventos con timestamp demasiado antiguo sin justificacion.

---

## 14. Decision para Cognitaria

Event Domain debe ser tratado como dominio central del producto.

Justificacion:

- Permite capturar cualquier evento fisico o digital.
- Desacopla hardware, backend, dashboard, automatizacion e IA.
- Permite trazabilidad ante clientes.
- Permite auditoria y seguridad.
- Permite construir datasets futuros.
- Permite justificar ante Fondo Emprender que el sistema tiene base productiva, escalable y medible.


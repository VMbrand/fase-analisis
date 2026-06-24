# API CONTRACTS MASTER

**Proyecto:** Cognitaria Systems / Maximo Core  
**Fecha de corte:** 2026-06-13  
**Estado:** contrato de arquitectura; no implica implementación  
**Versión documental:** 1.0

## 1. Executive Summary

Este documento alinea el runtime real de Maximo Core con los contratos necesarios para el MVP y su evolución. No redefine la arquitectura: aplica las decisiones de `CONNECTED_SYSTEM_ARCHITECTURE.md` y `REPOSITORY_ORGANIZATION_PLAN.md`.

La prioridad inmediata es cerrar el circuito real ESP32 -> eventos durables -> dispositivos -> dashboard, estabilizar el chat persistente y preparar una identidad mínima que elimine la confianza en `X-User-Id`. Los contratos de validación, pilotos, evidencia y learning se documentan sin integrar todavía `cognitaria-core-service`.

Los estados usados son:

- **EXISTENTE:** endpoint y flujo comprobados en el runtime activo.
- **PARCIAL:** existe código, pero faltan persistencia, seguridad, despliegue o conexión.
- **MOCK:** la interfaz consume datos semilla o una respuesta simulada.
- **FALTANTE:** contrato objetivo sin endpoint implementado.
- **LEGACY:** debe mantenerse temporalmente, sin expandir su alcance.

## 2. Inputs Used

- `docs/architecture/CONNECTED_SYSTEM_ARCHITECTURE.md`.
- `docs/technical/REPOSITORY_ORGANIZATION_PLAN.md`.
- Auditoría real del repositorio con fecha 2026-06-13.
- Inspección de controladores, DTO, servicios y persistencia backend.
- Inspección de `frontend/jarvis-web`.
- Inspección de firmware ESP32 `0.4.0-attention`.
- Inspección de `docker-compose.yml` y `deployment/docker-compose.yml`.
- Inspección de los ocho scripts SQL y sus 88 tablas.
- Inspección de `context/`, `tools/` y `.tools/`.

Ausencias relevantes:

- No existen los cinco documentos especializados antes de esta versión.
- No existe Maven Wrapper en los servicios auditados.
- `deployment/docker-compose.yml` referencia un `nginx.conf` inexistente.
- No existe autenticación real desplegada.
- Ningún Compose integra frontend + Core + identidad.

## 3. Current Integration Reality

| Flujo | Realidad al corte | Estado |
|---|---|---|
| `jarvis-web` -> conversaciones -> MySQL | Conversaciones, mensajes, idempotencia y auditoría básica del agente | EXISTENTE |
| `jarvis-web` -> `POST /api/v1/ai/chat` | Endpoint de compatibilidad conectado | EXISTENTE |
| Dashboard, pilotos, servicios, dispositivos y métricas | Principalmente `platformSeed.ts` | MOCK |
| ESP32 -> bridge | Envía `device.heartbeat` y `user.attention_started` | EXISTENTE |
| Bridge -> `event-service` | Reenvía eventos; errores downstream pueden devolverse como HTTP 200 con `accepted:false` | PARCIAL |
| Heartbeat -> `device-service` | El bridge no lo persiste; conserva estado en memoria | PARCIAL |
| Identidad | `X-User-Id` controlado por frontend o usuario fijo `1` | FALTANTE/INSEGURO |
| `cognitaria-core-service` | Tiene validación y learning, pero está fuera de Compose | PARCIAL/NO INTEGRADO |
| `ai-service` | Servicio mock/legacy | LEGACY |
| `automation-service` | CRUD parcial; listener Spring no cruza procesos y falta dependencia Java | PARCIAL |
| Health de Automation en deployment | Compose consulta `/api/v1/automations/health`, endpoint no comprobado | ROTO/DIVERGENTE |
| Base de datos | 88 tablas con modelos duplicados | REQUIERE DECISIÓN |

## 4. Contract Priority Matrix

| Prioridad | Contratos | Criterio |
|---|---|---|
| P0 | ESP32/backend, heartbeat, ingestión y consulta de eventos, Device API, chat y conversaciones, dashboard con eventos/dispositivos reales, health checks, identidad mínima futura | Operación verificable del MVP |
| P1 | Customer/Validation, Pilot, Evidence, Metrics, Admin Dashboard | Validación comercial y Fondo Emprender |
| P2 | LearningObservation, Feedback, Insight, Recommendation, AI Context | Aprendizaje progresivo con control humano |
| P3 | Automation event bus, organizaciones/tenant, datasets ML avanzados, agent tools, audio | Escalabilidad posterior al MVP |

## 5. Device API Contracts

**Nombre:** Device API  
**Prioridad:** P0  
**Estado actual:** PARCIAL  
**Responsable:** `device-service`  
**Consumidores:** bridge, Admin Mode, Client Mode y, posteriormente, identidad/tenant  
**Fuente canónica propuesta y confirmada:** `device-service` + tabla `devices`

### Endpoints

| Operación | Método y endpoint | Estado | Request | Respuesta | Códigos objetivo |
|---|---|---|---|---|---|
| Registrar | `POST /api/v1/devices` | EXISTENTE, usuario fijo | `DeviceCreateRequest` | `DeviceResponse` | 201, 400, 409 |
| Listar | `GET /api/v1/devices` | EXISTENTE, usuario fijo | Filtros futuros `status`, `online`, paginación | Lista/página | 200 |
| Detalle | `GET /api/v1/devices/{deviceId}` | EXISTENTE | Sin body | `DeviceResponse` | 200, 404 |
| Actualizar | `PUT /api/v1/devices/{deviceId}` | EXISTENTE | Campos editables | `DeviceResponse` | 200, 400, 404 |
| Estado administrativo | `PATCH /api/v1/devices/{deviceId}/status?status=...` | EXISTENTE | Sin body | `DeviceResponse` | 200, 400, 404 |
| Registrar heartbeat | `POST /api/v1/devices/{deviceId}/heartbeat` | PARCIAL | Hoy sin body; objetivo `HeartbeatRequest` | 202/200 con heartbeat durable | 202, 400, 404 |
| Último heartbeat | `GET /api/v1/devices/{deviceId}/health` | EXISTENTE | Sin body | `DeviceHealthResponse` | 200, 404 |
| Marcar online/offline | Derivado, no orden directa del cliente | FALTANTE como política | Heartbeat + ventana de tiempo | `isOnline` | No aplica |

**Headers:** `Content-Type`, `X-Correlation-Id`; futuro `Authorization`. El heartbeat de dispositivo usa credencial de dispositivo, no JWT de usuario.

**Request objetivo de registro:**

```json
{
  "deviceId": "maximo_node_01",
  "name": "Maximo Node recepción",
  "deviceType": "MAXIMO_NODE",
  "location": "Recepción",
  "firmwareVersion": "0.4.0-attention",
  "metadata": {}
}
```

**Heartbeat objetivo:**

```json
{
  "eventId": "evt_1715000000_ab12cd34",
  "firmwareVersion": "0.4.0-attention",
  "occurredAt": "2026-06-13T15:00:00Z",
  "wifiRssi": -62,
  "uptimeSeconds": 120
}
```

**Validaciones:** `deviceId` estable e inmutable; dispositivo existente; firmware no vacío; timestamps UTC; heartbeat idempotente por `eventId`; campos técnicos con límites; organización derivada de identidad en el futuro.

**Errores esperados:** dispositivo duplicado, inexistente, estado inválido, credencial de dispositivo inválida, heartbeat repetido con contenido diferente.

**Persistencia:** `devices` se conserva como tabla canónica del runtime. `core_devices`, `core_device_health`, `core_device_events` son duplicados no canónicos y requieren decisión de migración/archivo antes de integrar Core.

**Riesgos:** heartbeat actual ignora silenciosamente dispositivos inexistentes; usuario `1` fijo; `metadata` es string JSON; online/offline depende de reloj local y ventana fija de cinco minutos.

**Notas:** online/offline debe ser estado calculado; `ACTIVE/INACTIVE/ERROR/MAINTENANCE` es estado administrativo. No mezclar ambos conceptos.

**Fase:** 1.

## 6. Event API Contracts

**Nombre:** Event API  
**Prioridad:** P0  
**Estado actual:** PARCIAL  
**Responsable:** `event-service`  
**Consumidores:** ESP32 vía bridge, dashboard, learning y automation futura  
**Fuente canónica:** `event-service` + tabla `events`

| Operación | Método y endpoint | Estado | Request/consulta | Respuesta | Códigos objetivo |
|---|---|---|---|---|---|
| Recibir evento | `POST /api/v1/events` | EXISTENTE | `EventEnvelope` | Acuse durable | 201, 200 replay, 400, 409 |
| Listar por dispositivo | `GET /api/v1/events?deviceId=...` | EXISTENTE | Pageable | Página | 200 |
| Listar por tipo/fecha | `GET /api/v1/events?eventType=...&startTime=...&endTime=...` | EXISTENTE | Pageable | Página | 200, 400 |
| Detalle | `GET /api/v1/events/{eventId}` | EXISTENTE | Sin body | Evento | 200, 404 |
| Últimos eventos | `GET /api/v1/events/latest?limit=20` | FALTANTE | Límite 1-100 | Lista descendente | 200, 400 |
| Validar sin persistir | No exponer en MVP | FALTANTE/NO RECOMENDADO | Validación interna | No aplica | No aplica |

**Headers:** `Content-Type`, `X-Correlation-Id`; la autenticación del dispositivo debe resolverse antes del servicio o con credencial de dispositivo.

```json
{
  "eventId": "evt_1715000000_ab12cd34",
  "deviceId": "maximo_node_01",
  "deviceType": "MAXIMO_NODE",
  "eventType": "user.attention_started",
  "source": "physical_button",
  "timestamp": "2026-06-13T15:00:00Z",
  "payload": {
    "value": 1
  },
  "metadata": {
    "firmwareVersion": "0.4.0-attention"
  }
}
```

**Validaciones:** `eventId` único; `deviceId` conocido; `eventType` en nomenclatura `dominio.accion`; `payload` JSON válido; timestamp UTC con tolerancia definida; tamaño máximo; replay con igual `deviceId` y `eventType` es idempotente, pero contenido divergente debe producir `409`.

**Respuesta:**

```json
{
  "eventId": "evt_1715000000_ab12cd34",
  "deviceId": "maximo_node_01",
  "eventType": "user.attention_started",
  "createdAt": "2026-06-13T15:00:01Z",
  "status": "processed"
}
```

**Persistencia:** conservar `events`. `core_device_events`, `event_snapshots` y tablas de learning no sustituyen la fuente de verdad. `payload` y `metadata` hoy regresan como strings JSON en lecturas; el contrato objetivo debe devolver objetos JSON.

**Errores:** evento inválido, dispositivo no autorizado, rango inválido, evento no encontrado, conflicto de idempotencia, dependencia no disponible.

**Riesgos:** no hay manejador uniforme de errores; el evento Spring publicado tras guardar solo existe dentro del proceso; consulta sin filtros falla; falta endpoint `latest`.

**Fase:** 1.

## 7. ESP32 Backend Contracts

El contrato detallado está en `ESP32_BACKEND_CONTRACT.md`.

- Ruta real actual: `POST /api/v1/bridge/esp32/events` y `POST /api/v1/bridge/esp32/heartbeat`.
- Ruta canónica interna: `POST /api/v1/events`.
- Eventos reales: `device.heartbeat` y `user.attention_started`.
- El ESP32 no envía datos sensibles, no llama proveedores de IA y no enviará audio en el MVP.
- El bridge es un adaptador de protocolo, no una fuente canónica.

## 8. AI Chat Contracts

**Nombre:** Conversation and AI Chat API  
**Prioridad:** P0  
**Estado actual:** EXISTENTE con brecha de identidad  
**Responsable:** `ai-gateway`  
**Consumidor:** `frontend/jarvis-web`  
**Fuente canónica:** `chat_conversations`, `chat_messages`, `agent_runs`, `agent_tool_calls`

| Operación | Método y endpoint | Request | Respuesta | Estado |
|---|---|---|---|---|
| Crear conversación | `POST /api/v1/conversations` | `{ "title": "..." }` | Conversación | EXISTENTE |
| Listar | `GET /api/v1/conversations` | Sin body | Lista | EXISTENTE |
| Consultar | `GET /api/v1/conversations/{id}` | Sin body | Conversación | EXISTENTE |
| Renombrar | `PATCH /api/v1/conversations/{id}` | `{ "title": "..." }` | Conversación | EXISTENTE |
| Archivar | `DELETE /api/v1/conversations/{id}` | Sin body | Vacío | EXISTENTE |
| Mensajes | `GET /api/v1/conversations/{id}/messages` | Sin body | Lista | EXISTENTE |
| Enviar | `POST /api/v1/conversations/{id}/messages` | contenido + idempotencia | usuario, asistente, trace | EXISTENTE |
| Chat compatible | `POST /api/v1/ai/chat` | `AiChatRequest` | `AiChatResponse` | EXISTENTE/COMPATIBILIDAD |

**Headers actuales:** `X-User-Id` y `Content-Type`.  
**Headers objetivo:** `Authorization`, `X-Correlation-Id`, `Idempotency-Key` o campo equivalente. `X-User-Id` queda marcado como legacy temporal.

```json
{
  "content": "¿Cuál fue el último evento de mi dispositivo?",
  "deviceId": "maximo_node_01",
  "idempotencyKey": "mobile-7f638e0d"
}
```

```json
{
  "userMessage": {
    "role": "USER",
    "status": "PERSISTED",
    "content": "¿Cuál fue el último evento de mi dispositivo?"
  },
  "assistantMessage": {
    "role": "ASSISTANT",
    "status": "COMPLETED",
    "content": "..."
  },
  "traceId": "trc_...",
  "replayed": false
}
```

**Validaciones:** contenido requerido <= 8000; `idempotencyKey` requerida <= 100; conversación activa y perteneciente al usuario autenticado; `deviceId` <= 80 y autorizado.

**Códigos:** 200/201, 400, 401, 403, 404, 409, 422, 429, 502/503.

**Riesgos:** el frontend inventa identidad; el endpoint compatible no representa el historial como contrato principal; `context/` está desactualizado; herramientas y automatizaciones no deben aparentar ejecución física.

**Fase:** estabilización en fase 2; identidad preparada desde fase 0-2.

## 9. Frontend Backend Contracts

Detalle en `FRONTEND_BACKEND_CONTRACT.md`.

| Área | Contrato actual | Contrato objetivo |
|---|---|---|
| Chat | API real | Mantener y asegurar |
| Dispositivos | Semilla en vistas principales | `GET /api/v1/devices` y detalle/health |
| Eventos | Semilla | `GET /api/v1/events/latest` y filtros |
| Métricas | Semilla | Agregados calculados desde fuentes canónicas |
| Pilotos/evidencias | Semilla; Core aislado | API P1 tras decidir integración |
| Servicios/health | Semilla | Agregador de health checks |
| Admin/Client | Datos compartidos sin aislamiento real | Proyecciones por rol y tenant |

`jarvis-web` permanece como frontend principal. La migración debe ser por módulo, con estados de carga/error/vacío y sin eliminar toda la semilla hasta que cada API esté validada.

## 10. Admin Dashboard Contracts

**Nombre:** Admin Dashboard API  
**Prioridad:** P1, con dispositivos/eventos P0  
**Estado:** MOCK/FALTANTE  
**Responsable objetivo:** backend-for-frontend o agregación controlada; no una nueva fuente de verdad  
**Consumidor:** Admin Mode

| Endpoint objetivo | Contenido | Fuentes |
|---|---|---|
| `GET /api/v1/admin/overview` | conteos, actividad reciente, alertas | devices, events, conversations |
| `GET /api/v1/admin/devices` | inventario y salud | device-service |
| `GET /api/v1/admin/events/recent` | eventos recientes | event-service |
| `GET /api/v1/admin/conversations` | metadatos, no exposición indiscriminada de contenido | ai-gateway |
| `GET /api/v1/admin/metrics` | métricas operativas definidas | agregados |
| `GET /api/v1/admin/pilots` | pilotos y avance | fuente P1 por decidir |
| `GET /api/v1/admin/evidence` | índice de evidencia | fuente P1 por decidir |
| `GET /api/v1/admin/health` | disponibilidad de servicios | Actuator/health aggregator |
| `GET /api/v1/admin/learning` | candidatos y revisiones | learning P2 |

**Headers:** `Authorization: Bearer`, `X-Correlation-Id`.  
**Request:** filtros, paginación y rango UTC; los GET no llevan body.  
**Respuesta ejemplo:**

```json
{
  "generatedAt": "2026-06-13T15:00:00Z",
  "devices": { "total": 3, "online": 2, "offline": 1 },
  "events": { "last24h": 148 },
  "services": { "healthy": 3, "degraded": 1 },
  "pilots": { "active": 1 }
}
```

**Validaciones/códigos:** 200, 400, 401, 403, 503; rangos limitados y paginación obligatoria.  
**Entidades:** solo proyecciones; no crear una tabla `admin_dashboard` como fuente.  
**Riesgos:** consultas fan-out, fuga de datos de clientes, métricas sin definición, acoplamiento a tablas duplicadas.  
**Fase:** dispositivos/eventos en 1; resto en 3-4.

## 11. Client Mode Contracts

**Nombre:** Client Mode API  
**Prioridad:** P0 para dispositivo/chat; P1 para historial/soporte  
**Estado:** MOCK/PARCIAL  
**Responsable objetivo:** APIs canónicas filtradas por identidad  
**Consumidor:** Client Mode

| Endpoint objetivo | Vista de negocio |
|---|---|
| `GET /api/v1/client/home` | resumen comprensible del servicio |
| `GET /api/v1/client/device` | Mi dispositivo |
| `GET /api/v1/client/device/status` | Estado |
| `GET /api/v1/client/history` | Historial funcional |
| `/api/v1/conversations...` | Asistente |
| `GET/POST /api/v1/client/support` | Ayuda y soporte |

**Headers:** JWT obligatorio cuando se implemente.  
**Respuesta ejemplo:**

```json
{
  "device": {
    "name": "Mi dispositivo",
    "status": "ONLINE",
    "statusLabel": "En línea",
    "lastActivityAt": "2026-06-13T14:58:00Z"
  }
}
```

**Regla UX contractual:** el cliente ve `Mi dispositivo`, `Estado`, `Asistente`, `Historial`, `Ayuda` y `Soporte`. No ve ESP32, JSON, firmware, microservicios, logs, claves, trazas ni datos internos.

**Entidades:** proyección sobre `devices`, `events`, chat y soporte futuro; no duplicar.  
**Errores:** usar mensajes funcionales y `correlationId`, sin stack traces.  
**Riesgos:** exposición cruzada entre clientes, traducción incorrecta de estados y dependencia de datos semilla.  
**Fase:** 1-3.

## 12. Learning Engine Contracts

Detalle en `LEARNING_ENGINE_CONTRACT.md`.

**Prioridad:** P2  
**Estado:** PARCIAL, implementado dentro de Core no desplegado  
**Fuente canónica temporal:** módulo learning de `cognitaria-core-service` + tablas `cle_*`  
**Flujo obligatorio:** evento -> observación -> patrón -> insight -> recomendación -> validación humana.

El Learning Engine nunca ejecuta acciones automáticamente. Una recomendación aprobada sigue siendo una decisión humana o una entrada explícita para Automation.

Endpoints modelados: `/api/v1/learning/observations`, `/feedback`, `/insights`, `/patterns`, `/recommendations` y `/decisions`. No deben integrarse hasta decidir la posición de Core y validar build/despliegue.

## 13. Automation Contracts

**Nombre:** Automation API and Event Consumption  
**Prioridad:** P3; solo estabilización documental en MVP  
**Estado:** PARCIAL  
**Responsable:** `automation-service`  
**Consumidores:** Admin Mode, reglas aprobadas y eventos persistidos

| Operación | Endpoint/medio | Estado |
|---|---|---|
| CRUD de reglas | `/api/v1/automation-rules` | EXISTENTE/PARCIAL |
| Crear desde intención | `POST /api/v1/ai/automation/create-from-intent` | EXISTENTE en dry-run |
| Consumir eventos Spring | `EventCreatedEvent` | NO FUNCIONA ENTRE PROCESOS |
| Consumir eventos durablemente | REST/polling/job en MVP | FALTANTE |
| Event bus + outbox | Broker futuro | FALTANTE P3 |

**Contrato MVP recomendado:** cursor durable sobre `events`, polling programado o REST interno controlado, con `eventId` como idempotency key y registro en `rule_executions`.

**Contrato futuro:** outbox transaccional + consumidor idempotente; seleccionar Kafka, RabbitMQ o MQTT por volumen, orden, retención y operación, no por anticipación.

**Headers:** credencial servicio-a-servicio, `X-Correlation-Id`.  
**Respuesta:** `accepted`, `executionId`, `ruleId`, `eventId`, `status`.  
**Códigos:** 202, 400, 401, 404, 409, 422, 503.  
**Tablas:** conservar provisionalmente `automation_rules`, `rule_executions`; `domain_outbox_events` es candidata futura, no activa.  
**Riesgos:** dependencia Java no declarada, falsa ejecución de herramientas y duplicación de acciones.  
**Fase:** 5.

## 14. Identity/Auth Contracts

**Nombre:** Minimal Identity/Auth API  
**Prioridad:** P0 futura  
**Estado:** FALTANTE; `user-service` no equivale a autenticación integrada  
**Responsable:** servicio/proveedor de identidad por confirmar  
**Consumidores:** frontend y todos los servicios protegidos
**Fuente canónica futura:** el proveedor o servicio de identidad que emita el JWT; nunca headers enviados por el frontend

| Operación objetivo | Método y endpoint | Respuesta |
|---|---|---|
| Login | `POST /api/v1/auth/login` | access token, expiración, usuario y roles |
| Renovar | `POST /api/v1/auth/refresh` si se adopta refresh token | nuevo access token |
| Sesión actual | `GET /api/v1/auth/me` | identidad derivada del token |
| Logout/revocación | `POST /api/v1/auth/logout` cuando aplique | 204 |

```json
{
  "email": "usuario@cliente.com",
  "password": "********"
}
```

```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "user": {
    "id": "usr_01",
    "roles": ["CLIENT"],
    "organizationId": "org_01"
  }
}
```

**Reglas:** roles iniciales `ADMIN` y `CLIENT`; backend determina usuario, rol y organización; frontend no envía identidad autoritativa; JWT corto; secretos y contraseñas nunca en logs; autorización por recurso además del rol.

**Headers:** `Authorization: Bearer <token>`. `X-User-Id` solo se tolera durante una migración local y nunca en producción.

**Tablas:** `users` es legacy/candidata, `api_tokens` no debe asumirse suficiente; modelo de identidad y tenant requiere ADR antes de migrar datos.

**Riesgos:** suplantación actual, falta de aislamiento tenant, tokens sin revocación y mezcla entre credenciales de usuario/dispositivo/servicio.

**Fase:** diseño en 0; implementación en 2.

## 15. Error Model

Modelo objetivo común:

```json
{
  "timestamp": "2026-06-13T10:00:00Z",
  "status": 400,
  "error": "BAD_REQUEST",
  "message": "Invalid deviceId",
  "path": "/api/v1/events",
  "correlationId": "c2d43d2e-40d4-4a55-aaba-c861f8f8fa63",
  "details": []
}
```

Reglas:

- No incluir stack trace, SQL, secretos ni payload sensible.
- `400` formato/validación; `401` autenticación; `403` autorización; `404` recurso; `409` idempotencia/estado; `422` semántica; `429` límite; `502/503` dependencia.
- Un fallo downstream no puede presentarse como éxito HTTP sin un estado contractual inequívoco.
- El comportamiento actual de errores no es uniforme y debe converger en la implementación.

## 16. Headers Standard

| Header | Uso |
|---|---|
| `Content-Type: application/json` | Requests JSON |
| `Authorization: Bearer <token>` | JWT futuro o credencial de dispositivo según canal |
| `X-Correlation-Id` | Trazabilidad extremo a extremo; generar si falta |
| `X-Device-Id` | Canal ESP32; debe coincidir con payload/credencial |
| `X-Firmware-Version` | Telemetría opcional; no sustituye payload firmado |
| `Idempotency-Key` | Recomendado para comandos; hoy chat la lleva en body |
| `X-User-Id` | Legacy temporal, no confiable, prohibido como identidad final |

## 17. Versioning Strategy

- Base: `/api/v1`.
- Cambios compatibles agregan campos opcionales y no rompen consumidores.
- Cambios incompatibles requieren `/api/v2`, periodo de convivencia y guía de migración.
- `eventType` y esquemas de payload tienen versión propia (`schemaVersion`).
- OpenAPI versionado debe ser artefacto posterior a validar estos contratos.
- Timestamps se expresan en ISO-8601 UTC. Epoch del firmware se normaliza en el adaptador.

## 18. Implementation Phases

### Fase 0 - Control de cambio

1. Revisar `.gitignore`.
2. Agregar Maven Wrapper por servicio o estrategia multi-módulo decidida.
3. Validar builds reproducibles.
4. Crear commit base.
5. Configurar remote.
6. Abrir rama para implementación de contratos.

### Fase 1 - Circuito físico y dashboard real

- Contratos ESP32/event/device.
- Heartbeat durable en `device-service`.
- Eventos y dispositivos reales en dashboard.
- Health checks consistentes.

### Fase 2 - Chat e identidad

- Estabilizar conversaciones e idempotencia.
- Implementar JWT y eliminar confianza en `X-User-Id`.
- Aplicar autorización por usuario/organización.

### Fase 3 - Validación comercial

- Customer/Validation, pilotos, métricas y evidencias.
- Resolver integración o extracción del módulo Core sin moverlo antes de la decisión.

### Fase 4 - Learning Engine base

- Observaciones, feedback, patrones, insights y recomendaciones.
- Revisión humana y trazabilidad de evidencia.

### Fase 5 - Automatización conectada

- Consumidor durable, outbox/broker si el volumen lo justifica.
- Ejecuciones idempotentes y auditables.

## 19. Risks

| Riesgo | Severidad | Tratamiento contractual |
|---|---|---|
| Suplantación por `X-User-Id` | Crítica | JWT; identidad solo backend |
| Heartbeat no durable en bridge | Alta | Persistir vía device-service |
| HTTP 200 con `accepted:false` | Alta | Propagar 502/503 o 202 claramente degradado |
| Spring Events entre procesos | Alta | Polling/REST MVP; outbox/broker futuro |
| 88 tablas duplicadas | Alta | Fuente canónica por dominio; no crear más duplicados |
| Core fuera de Compose | Alta | No declarar sus APIs como runtime disponible |
| Sin Maven Wrapper/build reproducible | Alta | Fase 0 obligatoria |
| Datos semilla aparentan operación | Media/Alta | Etiquetar y reemplazar por módulo |
| `context/` desactualizado alimenta IA | Alta | No ampliar AI Context hasta gobernarlo |
| Audio disponible en bridge pero no MVP | Media | Deshabilitar contractualmente; no enviar desde ESP32 |
| Dos Compose divergentes | Alta | Resolver después del baseline Git; no modificar aquí |
| Falta aislamiento multi-tenant | Crítica futura | `organizationId` derivado del token |

## 20. Final Recommendation

No implementar estos contratos hasta completar la Fase 0: versionamiento real, Maven Wrapper, builds reproducibles, commit base, remote y rama de trabajo.

Después, implementar únicamente P0 en este orden: heartbeat durable, ingestión/consulta de eventos, dispositivos/eventos reales en dashboard, estabilización de conversaciones e identidad mínima. No integrar `cognitaria-core-service`, limpiar tablas, retirar `ai-service`, modificar firmware ni reemplazar `jarvis-web` como parte de esa primera entrega.

## Canonical Source and Database Decision Matrix

| Dominio | Fuente canónica | Tablas actuales | Duplicación/decisión |
|---|---|---|---|
| Dispositivos | `device-service` | `devices` | Conservar; `core_devices/core_device_health` pendientes de migrar o archivar |
| Eventos | `event-service` | `events` | Conservar; `core_device_events` no canónica |
| Conversaciones | `ai-gateway` | `chat_conversations`, `chat_messages`, `agent_runs`, `agent_tool_calls` | Conservar |
| Identidad | Proveedor/servicio de identidad futuro | `users`, `api_tokens` | No asumir estas tablas como modelo final; ADR requerido |
| Learning | Core learning temporal | `cle_*` | Conservar como candidata; archivar/migrar `learning_*`, `core_learning_*`, `ai_*` tras decisión |
| Pilotos/evidencias | Sin fuente runtime; Core validation es candidato provisional | `core_pilots`, `core_pilot_metrics`, `core_validation_evidence` | Duplicadas con `pilot_projects`, `pilot_metrics`, `project_evidence`; confirmar mediante ADR antes de integrar |
| Automatización | `automation-service` | `automation_rules`, `rule_executions` | Conservar provisionalmente |

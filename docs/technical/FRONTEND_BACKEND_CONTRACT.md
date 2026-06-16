# FRONTEND BACKEND CONTRACT

**Frontend principal:** `frontend/jarvis-web`  
**Fecha de corte:** 2026-06-13  
**Estado:** contrato de migración progresiva; no cambia el frontend

## 1. Principios

- `jarvis-web` permanece como frontend principal.
- El chat real se conserva.
- Los datos semilla se reemplazan por módulo, no en una eliminación masiva.
- El frontend nunca es fuente de identidad, autorización, estado de dispositivo ni métricas.
- Admin Mode y Client Mode consumen proyecciones distintas aunque compartan fuentes canónicas.
- Cada pantalla real debe soportar carga, vacío, error, reintento y estado degradado.

## 2. Matriz real de integración

| Área | Implementación actual | Estado contractual |
|---|---|---|
| Conversaciones y mensajes | `ai-gateway` + MySQL | EXISTENTE |
| Chat compatible | `/api/v1/ai/chat` | EXISTENTE |
| Dispositivos en vistas principales | `platformSeed.ts` | MOCK |
| Eventos | `platformSeed.ts` | MOCK |
| Métricas | `platformSeed.ts` | MOCK |
| Servicios/health | `platformSeed.ts` | MOCK |
| Pilotos/evidencias | Semilla; Core aislado | MOCK/PARCIAL |
| `coreApi.ts` | Apunta a Core `:8090`, fuera de Compose | PARCIAL/NO RUNTIME |
| Identidad | `X-User-Id`, valor dev por defecto `1` | INSEGURO |

## 3. Headers y modelo de errores

**Actual:**

```http
Content-Type: application/json
X-User-Id: 1
```

**Objetivo:**

```http
Content-Type: application/json
Authorization: Bearer <jwt>
X-Correlation-Id: <uuid>
```

`X-User-Id` es legacy temporal y debe desaparecer de producción. Los errores siguen el modelo de `API_CONTRACTS_MASTER.md`; la interfaz muestra un mensaje funcional y conserva `correlationId` para soporte.

## 4. Contratos reales del chat

**Nombre:** Frontend Conversation API  
**Prioridad:** P0  
**Estado:** EXISTENTE  
**Responsable:** `ai-gateway`  
**Consumidor:** vistas de chat de `jarvis-web`  
**Tablas:** `chat_conversations`, `chat_messages`, `agent_runs`, `agent_tool_calls`

| Acción | Método y endpoint | Body | Respuesta | Códigos |
|---|---|---|---|---|
| Crear | `POST /api/v1/conversations` | título opcional | conversación | 201, 400 |
| Listar | `GET /api/v1/conversations` | ninguno | lista | 200 |
| Abrir | `GET /api/v1/conversations/{id}` | ninguno | conversación | 200, 404 |
| Renombrar | `PATCH /api/v1/conversations/{id}` | título | conversación | 200, 400, 404 |
| Archivar | `DELETE /api/v1/conversations/{id}` | ninguno | vacío | 204, 404 |
| Listar mensajes | `GET /api/v1/conversations/{id}/messages` | ninguno | lista | 200, 404 |
| Enviar mensaje | `POST /api/v1/conversations/{id}/messages` | contenido/idempotencia | mensajes + trace | 200, 400, 404, 409 |

```json
{
  "content": "Muéstrame el estado de mi dispositivo",
  "deviceId": "esp32_01",
  "idempotencyKey": "web-018e44a3"
}
```

**Validaciones:** contenido 1-8000; clave 1-100; conversación activa; dispositivo autorizado; usuario derivado de JWT en el contrato final.

**Riesgos:** `X-User-Id` permite suplantación; el contexto de IA está desactualizado; las herramientas pueden devolver abstracciones no conectadas.

**Fase:** 2 para seguridad; conservar funcionalidad desde fase 0.

## 5. Contratos P0 para retirar semilla

### 5.1 Dispositivos

**Endpoint:** `GET /api/v1/devices`  
**Estado:** backend EXISTENTE, frontend MOCK  
**Responsable:** `device-service`  
**Respuesta objetivo:**

```json
{
  "items": [
    {
      "deviceId": "esp32_01",
      "name": "Mi dispositivo",
      "deviceType": "MAXIMO_NODE",
      "status": "ACTIVE",
      "isOnline": true,
      "lastHeartbeat": "2026-06-13T15:00:00Z"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1
}
```

El backend actual devuelve una lista simple. La paginación es contrato objetivo para escala. `metadata` debe convertirse de string a objeto antes de exponerlo ampliamente.

### 5.2 Eventos recientes

**Endpoint objetivo:** `GET /api/v1/events/latest?limit=20`  
**Estado:** FALTANTE  
**Responsable:** `event-service`

```json
{
  "items": [
    {
      "eventId": "evt_...",
      "deviceId": "esp32_01",
      "eventType": "user.attention_started",
      "occurredAt": "2026-06-13T14:58:00Z",
      "display": {
        "title": "Solicitud de atención",
        "detail": "Se activó el botón del dispositivo"
      }
    }
  ]
}
```

La proyección `display` puede generarse en un BFF o en frontend mediante catálogo estable; no se guarda como fuente de verdad.

### 5.3 Health de servicios

**Endpoints reales:** `/actuator/health` en servicios que lo exponen.  
**Endpoint objetivo Admin:** `GET /api/v1/admin/health`.  
**Estado:** PARCIAL/FALTANTE AGREGADOR.

La UI no debe llamar puertos internos uno por uno en producción.

## 6. Admin Mode

**Nombre:** Admin Mode Projection API  
**Prioridad:** P0 para eventos/dispositivos; P1 para el resto  
**Estado:** MOCK/FALTANTE  
**Responsable:** agregador/BFF por decidir  
**Consumidor:** Admin Mode

| Vista | Endpoint objetivo | Entidades/fuentes |
|---|---|---|
| Inicio | `GET /api/v1/admin/overview` | agregados de fuentes canónicas |
| Dispositivos | `GET /api/v1/admin/devices` | `devices` |
| Eventos | `GET /api/v1/admin/events/recent` | `events` |
| Conversaciones | `GET /api/v1/admin/conversations` | chat, con minimización |
| Métricas | `GET /api/v1/admin/metrics?from&to` | agregados definidos |
| Pilotos | `GET /api/v1/admin/pilots` | fuente P1 pendiente |
| Evidencias | `GET /api/v1/admin/evidence` | fuente P1 pendiente |
| Servicios | `GET /api/v1/admin/health` | health checks |
| Learning | `GET /api/v1/admin/learning` | `cle_*`, fase P2 |

**Headers:** JWT con rol `ADMIN`, correlation id.  
**Validaciones:** rango máximo, paginación, organización y autorización por recurso.  
**Códigos:** 200, 400, 401, 403, 503.  
**Riesgos:** exposición de conversaciones, métricas ambiguas, consultas fan-out y cruce de tenant.  
**Fase:** 1-4.

## 7. Client Mode

**Nombre:** Client Mode Projection API  
**Prioridad:** P0/P1  
**Estado:** MOCK/PARCIAL  
**Consumidor:** Client Mode

| Vista visible | Endpoint objetivo | Contenido permitido |
|---|---|---|
| Inicio | `GET /api/v1/client/home` | estado y actividad resumida |
| Mi dispositivo | `GET /api/v1/client/device` | nombre y estado funcional |
| Estado | `GET /api/v1/client/device/status` | online/offline y última actividad |
| Asistente | Conversation API | conversación del cliente |
| Historial | `GET /api/v1/client/history` | eventos traducidos |
| Ayuda | `GET /api/v1/client/help` | contenido de soporte |
| Soporte | `POST /api/v1/client/support` | solicitud de soporte |

**No exponer:** ESP32, JSON, firmware, microservicios, logs, trazas internas, nombres de tablas, providers de IA ni secretos.

```json
{
  "status": "ONLINE",
  "label": "En línea",
  "lastActivityAt": "2026-06-13T14:58:00Z",
  "message": "Tu dispositivo está funcionando normalmente"
}
```

**Tablas:** ninguna tabla nueva para la vista; proyección sobre fuentes existentes.  
**Riesgo principal:** sin JWT y tenant, el modo cliente no puede considerarse seguro.  
**Fase:** dispositivo/chat en 1-2; historial/soporte en 3.

## 8. Customer / Validation API

**Prioridad:** P1  
**Estado:** PARCIAL; existe en Core no desplegado  
**Responsable candidato:** módulo validation de Core, sujeto a ADR  
**Consumidor:** Admin Mode

| Endpoint existente en Core | Uso |
|---|---|
| `POST/GET /api/v1/potential-customers` | prospectos |
| `POST/GET /api/v1/interviews` | entrevistas |
| `POST/GET /api/v1/pain-points` | dolores |
| `POST/GET /api/v1/opportunities` | oportunidades |
| `POST/GET /api/v1/letters-of-intent` | cartas |

**Ejemplo:**

```json
{
  "name": "Cliente piloto",
  "contactName": "Responsable",
  "email": "contacto@cliente.com",
  "phone": "+57...",
  "segment": "servicios",
  "city": "Bogotá"
}
```

**Validaciones:** nombre requerido; consentimiento y finalidad para datos personales; email/teléfono minimizados; organización y auditoría futuras.

**Tablas candidatas:** `core_potential_customers`, `core_interviews`, `core_pain_points`, `core_opportunities`, `core_letters_of_intent`. Hay duplicación con `organizations`, `customer_contacts`, `customer_interviews`, `pain_points` y `letters_of_intent`; no migrar aún.

**Códigos:** 200/201, 400, 401, 403, 409.  
**Riesgos:** tratamiento de datos personales, Core no desplegado y doble modelo comercial.  
**Fase:** 3.

## 9. Pilot, Evidence and Metrics API

**Prioridad:** P1  
**Estado:** PARCIAL/MOCK  
**Responsable candidato:** módulo validation de Core, sujeto a ADR

| Contrato | Endpoint existente en Core | Tabla candidata |
|---|---|---|
| Pilot API | `POST/GET /api/v1/pilots` | `core_pilots` |
| Metrics API | `POST/GET /api/v1/pilot-metrics` | `core_pilot_metrics` |
| Evidence API | `POST/GET /api/v1/validation-evidence` | `core_validation_evidence` |

```json
{
  "customerId": 1,
  "name": "Piloto recepción",
  "vertical": "servicios",
  "objective": "Medir solicitudes de atención",
  "successCriteria": "Al menos 90% de eventos registrados",
  "startDate": "2026-07-01",
  "endDate": "2026-07-31",
  "status": "PLANNED"
}
```

```json
{
  "pilotId": 1,
  "metricName": "event_capture_rate",
  "metricValue": 96.5,
  "metricUnit": "percent",
  "measuredAt": "2026-07-15T15:00:00Z"
}
```

```json
{
  "customerId": 1,
  "pilotId": 1,
  "evidenceType": "SCREENSHOT",
  "title": "Dashboard del piloto",
  "uri": "evidence://...",
  "notes": "Corte semanal"
}
```

**Validaciones:** piloto y cliente existentes; periodo coherente; métrica definida; evidencia con hash, tipo, autor, fecha y política de acceso en contrato final.

**Duplicaciones:** `pilot_projects`, `pilot_metrics`, `project_evidence` compiten con `core_*`. Requiere ADR antes de implementación.

**Respuestas:** `201` devuelve el recurso creado con `id` y timestamps; `GET` devuelve lista filtrable por `customerId` o `pilotId`, según el contrato.

**Códigos:** 200, 201, 400, 401, 403, 404, 409 y 422.

**Errores esperados:** cliente o piloto inexistente, rango de fechas inválido, nombre de métrica no definido, evidencia sin referencia verificable, acceso cruzado entre organizaciones.

**Riesgos:** URI sin gobierno documental, evidencia alterable, datos personales y métricas sin definición.

**Fase:** 3.

## 10. Estrategia de migración de semilla

1. Mantener seed como fallback de desarrollo explícito.
2. Conectar primero dispositivos y eventos.
3. Comparar contratos con fixtures y pruebas de integración.
4. Activar por feature flag o configuración de entorno.
5. Retirar la semilla solo del módulo validado.
6. Conectar pilotos/evidencias después de decidir fuente canónica.
7. Nunca mezclar datos seed y reales sin etiqueta visible de entorno.

## 11. Requisitos de QA

- Contract tests por endpoint y DTO.
- Pruebas de estados loading/error/empty.
- Idempotencia de mensajes y eventos.
- Autorización `ADMIN`/`CLIENT` y aislamiento tenant cuando exista.
- Pruebas de payload grande, timeout, 429 y dependencia caída.
- No mostrar detalles técnicos en Client Mode.
- Verificar que cada métrica del dashboard tenga definición y fuente.

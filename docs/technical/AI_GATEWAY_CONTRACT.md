# AI GATEWAY CONTRACT

**Servicio:** `backend/ai-gateway`  
**Puerto local actual:** 8087  
**Fecha de corte:** 2026-06-13  
**Estado:** runtime activo con brechas de identidad y contexto

## 1. Responsabilidad

`ai-gateway` coordina conversación, proveedores, memoria, herramientas y auditoría del agente. No es fuente canónica de dispositivos ni eventos y no debe convertirse en Learning Engine.

Responsabilidades admitidas:

- Persistir conversaciones y mensajes.
- Aplicar idempotencia al envío.
- Orquestar proveedor/modelo y registrar ejecución.
- Exponer estado de proveedores y del sistema.
- Adaptar temporalmente tráfico ESP32 mediante bridge.

Fuera de alcance:

- Identidad autoritativa.
- Inventario canónico de dispositivos.
- Persistencia canónica de eventos.
- Ejecución automática de recomendaciones.
- Contexto empresarial sin gobierno.

## 2. Conversation API

**Nombre:** Conversation Lifecycle  
**Prioridad:** P0  
**Estado:** EXISTENTE  
**Consumidor:** `jarvis-web`  
**Headers actuales:** `X-User-Id`, `Content-Type`  
**Headers objetivo:** `Authorization`, `X-Correlation-Id`

| Operación | Endpoint | Body | Respuesta | Códigos |
|---|---|---|---|---|
| Crear | `POST /api/v1/conversations` | título opcional <= 160 | conversación | 201, 400 |
| Listar | `GET /api/v1/conversations` | - | lista del usuario | 200 |
| Consultar | `GET /api/v1/conversations/{id}` | - | conversación | 200, 404 |
| Renombrar | `PATCH /api/v1/conversations/{id}` | título requerido <= 160 | conversación | 200, 400, 404 |
| Archivar | `DELETE /api/v1/conversations/{id}` | - | - | 204, 404 |
| Mensajes | `GET /api/v1/conversations/{id}/messages` | - | lista | 200, 404 |

```json
{
  "title": "Operación del dispositivo"
}
```

```json
{
  "id": 42,
  "title": "Operación del dispositivo",
  "status": "ACTIVE",
  "createdAt": "2026-06-13T14:00:00Z",
  "updatedAt": "2026-06-13T14:00:00Z",
  "messages": []
}
```

**Validaciones:** pertenencia al usuario, conversación activa para enviar, título limitado.  
**Tablas:** `chat_conversations`; conservar.  
**Riesgo:** la pertenencia se decide con un header controlado por frontend.  
**Fase:** 2 para seguridad.

## 3. Send Message Contract

**Nombre:** Persisted Chat Message  
**Prioridad:** P0  
**Estado:** EXISTENTE  
**Endpoint:** `POST /api/v1/conversations/{conversationId}/messages`

```json
{
  "content": "Resume los eventos recientes",
  "deviceId": "esp32_01",
  "idempotencyKey": "mobile-7f638e0d"
}
```

```json
{
  "userMessage": {
    "id": 101,
    "conversationId": 42,
    "role": "USER",
    "content": "Resume los eventos recientes",
    "status": "PERSISTED",
    "createdAt": "2026-06-13T14:01:00Z"
  },
  "assistantMessage": {
    "id": 102,
    "conversationId": 42,
    "role": "ASSISTANT",
    "content": "...",
    "status": "COMPLETED",
    "provider": "configured-provider",
    "model": "configured-model",
    "latencyMs": 840,
    "createdAt": "2026-06-13T14:01:01Z"
  },
  "traceId": "trc_...",
  "replayed": false
}
```

**Validaciones:** contenido requerido <= 8000; clave requerida <= 100; `deviceId` <= 80; conversación existente, activa y autorizada.

**Idempotencia:** la combinación `(conversation_id, idempotency_key)` es única. Un retry devuelve `replayed:true`; misma clave con intención divergente debe producir `409`.

**Códigos:** 200, 400, 401, 403, 404, 409, 429, 502/503.

**Tablas:** `chat_messages`, `agent_runs`, `agent_tool_calls`. `chat_feedback` queda disponible para P2.

**Errores esperados:** conversación inexistente/archivada, validación, conflicto de clave, proveedor no disponible, timeout.

**Riesgos:** el modelo de errores actual no incluye siempre `path` o `correlationId`; `IllegalArgumentException` se traduce de forma amplia a 404.

**Fase:** contrato funcional existente; endurecimiento en 2.

## 4. Compatibility Chat API

**Nombre:** AI Chat Compatibility  
**Prioridad:** P0 temporal  
**Estado:** EXISTENTE  
**Endpoint:** `POST /api/v1/ai/chat`

```json
{
  "message": "¿Está conectado mi dispositivo?",
  "sessionId": "default",
  "inputType": "text",
  "provider": null,
  "model": null,
  "metadata": {}
}
```

```json
{
  "response": "...",
  "provider": "configured-provider",
  "model": "configured-model",
  "attemptedProviders": [],
  "actionsTaken": [],
  "automationsCreated": [],
  "contextLoaded": {},
  "memoryUpdated": true,
  "suggestions": []
}
```

El backend sobrescribe hoy `userId` desde `X-User-Id` y fija `role=OPERATOR`. El contrato final debe obtener ambos del JWT.

**Tabla:** puede tocar memoria/auditoría legacy; el historial canónico debe permanecer en Conversation API.

**Riesgos:** session id débil, identidad insegura y posible confusión entre respuesta generada y acción realmente ejecutada.

**Fase:** mantener compatibilidad; converger hacia conversaciones en fase 2.

## 5. Provider and System Health

**Nombre:** AI Health API  
**Prioridad:** P0  
**Estado:** EXISTENTE/PARCIAL

| Endpoint | Uso | Observación |
|---|---|---|
| `GET /actuator/health` | salud del proceso | health check canónico de infraestructura |
| `GET /api/v1/ai/providers/status` | estado de proveedores | no exponer secretos |
| `GET /api/v1/ai/system/status` | dependencias backend | puede devolver degradación |
| `GET /api/v1/ai/devices` | proxy de dispositivos | responde HTTP 200 incluso en fallo |

**Contrato objetivo de dependencia:**

```json
{
  "status": "DEGRADED",
  "dependencies": {
    "database": "UP",
    "eventService": "UP",
    "deviceService": "DOWN",
    "provider": "UP"
  },
  "checkedAt": "2026-06-13T15:00:00Z",
  "correlationId": "..."
}
```

**Códigos:** 200 saludable/degradado documentado para panel; 503 cuando el endpoint solicitado no puede cumplir su función.  
**Riesgo:** normalizar fallos como HTTP 200 puede ocultar incidentes.  
**Fase:** 1.

## 6. Context and Memory

**Nombre:** AI Context API  
**Prioridad:** P2  
**Estado:** EXISTENTE, FUENTE DESACTUALIZADA  
**Endpoints:** `GET /api/v1/ai/context`, `GET /api/v1/ai/context/{document}`, `POST /api/v1/ai/memory/query`

No expandir el consumo de `context/` hasta establecer:

- propietario y fecha de vigencia;
- clasificación de privacidad;
- versionamiento y aprobación;
- fuentes citables;
- política de retención;
- separación por organización.

**Riesgos:** respuestas basadas en información obsoleta, exposición documental y contaminación entre tenants.

**Tablas:** `ai_memory_long_term`, `ai_context_snapshots` son legacy/candidatas; no confundir con `cle_*`.

**Fase:** 4, después de gobierno documental.

## 7. Tools and Automation

**Prioridad:** P3  
**Estado:** PARCIAL/ABSTRACCIÓN

| Endpoint | Regla |
|---|---|
| `GET /api/v1/ai/tools/available` | catálogo, no garantía de conexión |
| `POST /api/v1/ai/tools/call` | requiere autorización y política |
| `POST /api/v1/ai/automation/create-from-intent` | hoy fuerza `dryRun=true` |

Una respuesta `QUEUED` o `accepted` no debe comunicarse como acción física ejecutada. La ejecución futura requiere Automation API, auditoría e idempotencia.

## 8. ESP32 Bridge Boundary

El bridge puede adaptar `schemaVersion`, nombres y timestamps. No almacena la verdad operacional. Ver `ESP32_BACKEND_CONTRACT.md`.

Riesgos críticos:

- heartbeat en memoria;
- respuesta 200 con `accepted:false`;
- endpoint de audio presente aunque no sea MVP;
- credencial de dispositivo potencialmente compartida.

## 9. Seguridad y privacidad

- Sustituir `X-User-Id` por JWT.
- Autorizar cada conversación y dispositivo.
- Minimizar contenido enviado al proveedor.
- No enviar secretos, credenciales ni evidencia sensible a modelos.
- Registrar proveedor/modelo/latencia sin registrar prompts sensibles completos por defecto.
- Aplicar rate limiting y límites de tokens/tamaño.
- Separar contexto por organización.
- Mantener aprobación humana para recomendaciones y acciones.

## 10. Fuente canónica y migración

| Dato | Fuente |
|---|---|
| Conversación/mensaje | `ai-gateway` + tablas chat |
| Auditoría de agente | `agent_runs`, `agent_tool_calls` |
| Dispositivo | `device-service` |
| Evento | `event-service` |
| Learning | módulo `cle_*`, no learning heurístico del gateway |
| Identidad | servicio futuro |

`ai-service` permanece legacy/mock durante la transición y no recibe funcionalidades nuevas. Su retiro se planifica después de validar equivalencia en `ai-gateway`.


# AI Gateway Deep Architecture - Cognitaria / Maximo Core

**Fecha de corte:** 2026-06-14  
**Estado:** arquitectura documental; no implementada ni validada ejecutablemente  
**Owner recomendado para el MVP:** `ai-gateway`  
**Decisión provisional:** `ai-service` permanece congelado como legacy temporal

## 1. Propósito

Este documento define cómo `ai-gateway` debe actuar como punto controlado de integración entre Cognitaria y proveedores de inteligencia artificial.

El objetivo no es crear más IA, sino delimitar:

- quién puede solicitar una interacción;
- qué identidad y permisos deben verificarse;
- qué contexto puede utilizarse;
- qué información puede salir hacia un proveedor;
- qué historial y auditoría deben conservarse;
- cómo se representan errores y degradaciones;
- qué capacidades permanecen congeladas.

El frontend, el ESP32 y los servicios de dominio no deben conocer credenciales ni SDK de proveedores. Todo acceso a IA pasa por backend controlado.

## 2. Estado actual resumido

### 2.1 Chat y persistencia

- `jarvis-web` intenta usar primero la Conversation API de `ai-gateway`.
- Las rutas actuales son `/api/v1/conversations`, no `/api/v1/ai/conversations`.
- `chat_conversations`, `chat_messages`, `agent_runs` y `agent_tool_calls` permiten historial durable en MySQL.
- El envío de mensajes utiliza idempotencia por conversación y `idempotencyKey`.
- El historial enviado al proveedor se limita actualmente a los últimos 20 mensajes no fallidos.
- `chat_feedback` existe en SQL, pero no se observó repositorio ni endpoint de feedback conversacional.
- El ownership actual consulta `conversationId + userId`, pero el `userId` proviene de `X-User-Id`, controlado por el frontend.
- No existe `organizationId` o tenant en las entidades actuales de chat.

### 2.2 Caminos no durables

- `POST /api/v1/ai/chat` usa `MemoryService`, una lista en RAM.
- Esa memoria se pierde al reiniciar `ai-gateway`.
- El frontend conserva sesiones, mensajes y respuestas fallback en `localStorage`.
- Cuando falla el historial backend, el frontend puede:
  1. intentar `/api/v1/ai/chat`;
  2. si también falla, generar una respuesta local con datos seed;
  3. conservar la conversación en el navegador.
- El fallback local no es historial empresarial ni evidencia operativa.
- El learning heurístico y su feedback también permanecen en memoria.
- El estado ESP32 del bridge es volátil y no sirve como contexto histórico confiable.

### 2.3 Proveedores

- `ai-gateway` implementa OpenAI, Ollama y un proveedor mock.
- Gemini está reservado en configuración, pero no implementado en `ai-gateway`.
- `ai-service` implementa otra selección OpenAI/Gemini/Ollama.
- Ambos servicios duplican credenciales, modelos, health, selección y errores.
- El mock está habilitado por defecto en la configuración observada.
- El fallback entre proveedores está activo en código cuando hay candidatos disponibles.
- No existe política aplicada de allowed models, rate limit por usuario/tenant ni bloqueo global de proveedores externos.

### 2.4 Contexto, tools y seguridad

- `ContextLoader` carga archivos de `context/` en cada interacción.
- La mayoría de esos documentos tienen fecha 28 de mayo de 2026 y contienen estados que no reflejan la auditoría del 13-14 de junio de 2026.
- Algunos ejemplos documentales incluyen contraseñas o tokens ficticios; aun siendo ejemplos, no deben enviarse automáticamente a proveedores.
- El frontend puede enviar `deviceId`, eventos recientes y herramientas permitidas dentro de metadata.
- El backend fija el rol `OPERATOR`, pero no lo deriva de una identidad autenticada.
- Las tools consultivas pueden llamar `event-service` y health checks.
- Las tools de actuadores devuelven una abstracción simulada.
- La creación de automatizaciones desde intención está forzada a `dryRun`.
- No se observó una capa de autenticación real dentro de `ai-gateway`.
- CORS permite orígenes localhost y `null`, adecuado solo para desarrollo controlado.

### 2.5 Estado del proyecto

- Chat: parcialmente real, con persistencia durable pero identidad insegura.
- Learning Engine: congelado.
- Recomendaciones: congeladas.
- Automatizaciones por IA: congeladas.
- Dashboard: principalmente seed.
- Backend, frontend y Docker: sin validación ejecutable completa en esta fase.
- Remote Git: no configurado.
- Commit base: pendiente.

No debe declararse el chat listo, la IA funcional ni `ai-gateway` productivo.

## 3. Principios

1. **Una frontera IA.** `ai-gateway` es el único punto de salida a proveedores para el MVP.
2. **Sin llamadas directas.** Frontend y ESP32 nunca llaman proveedores.
3. **Identidad backend.** Usuario, rol y tenant se derivan de JWT/OIDC, no de headers libres.
4. **Ownership obligatorio.** Toda conversación, dispositivo, evento y evidencia debe pertenecer al actor autorizado.
5. **Contexto mínimo.** Solo se carga la información necesaria para responder.
6. **Fuente antes que contexto.** Seed, mock, RAM y documentos obsoletos no se presentan como hechos.
7. **Privacidad por diseño.** Clasificación, minimización, redacción, consentimiento y retención preceden al envío externo.
8. **Historial durable antes de contexto conversacional.** La memoria RAM no sustituye una conversación persistida.
9. **Auditoría separada de diagnóstico.** Se registra qué ocurrió sin copiar secretos ni contenido sensible a logs generales.
10. **Sin razonamiento interno público.** Solo se entrega respuesta final y, cuando aplique, una explicación breve basada en fuentes.
11. **Sin autonomía.** Una salida de IA no ejecuta automatizaciones, dispositivos ni cambios críticos.
12. **Human-in-the-loop.** Recomendaciones y acciones requieren revisión y aprobación según riesgo.
13. **Errores inequívocos.** Un proveedor caído o una tool fallida no se comunica como éxito.
14. **Proveedor configurable, modelo permitido.** El usuario no elige arbitrariamente cualquier modelo.
15. **Degradación honesta.** Mock, local fallback y respuesta sin contexto real deben estar identificados.

## 4. Mapa de responsabilidades

| Componente | Responsabilidad actual | Responsabilidad recomendada | Qué no debe hacer | Estado | Riesgo | Decisión |
|---|---|---|---|---|---|---|
| `ai-gateway` | Proveedores, conversaciones, contexto, memoria RAM, tools, automation dry-run, bridge y learning heurístico | Frontera IA, conversaciones, políticas de proveedor, contexto autorizado y auditoría IA | Ser owner de devices/events/learning; ejecutar acciones; aceptar identidad libre | Parcial | Servicio demasiado amplio | Mantener; congelar expansión y acotar por ADR |
| `ai-service` | Proxy alterno OpenAI/Gemini/Ollama | Ninguna función nueva en MVP; posible adapter interno futuro | Exponer segunda API IA pública o duplicar routing | Legacy | Doble configuración y auditoría | Congelar |
| Frontend chat | Conversation API, `/ai/chat`, `localStorage` y fallback local | Cliente del backend autenticado; render de estados seguros | Guardar API keys, decidir rol/tenant o enviar contexto no autorizado | Parcial | Identidad y fallback ambiguos | Conservar UX; endurecer después del baseline |
| `cognitaria-core-service` | Validación, conocimiento y learning duplicado | Proveer contexto comercial autorizado mediante API | Llamar proveedor directamente o ser owner de chat | Congelado para IA | Core fuera de Compose | No integrar en este prompt |
| `user-service` | Health placeholder | Identidad, roles, tenant y principal verificable, o facade hacia IdP | Confiar en `X-User-Id` | Faltante | No existe identidad confiable | Capacidad previa al chat seguro |
| `device-service` | Devices, health y heartbeat | Fuente canónica del dispositivo y ownership | Enviar datos a IA o inferir recomendaciones | Owner recomendado | Usuario fijo, permitAll | Consumir solo tras identidad y heartbeat durable |
| `event-service` | Ingestión y consulta durable | Fuente canónica de eventos autorizados | Construir prompts o decidir acciones | Owner recomendado | APIs abiertas y payload técnico | Normalizar antes de usar como contexto |
| `automation-service` | Reglas y engine; integración rota entre procesos | Ejecutar únicamente comandos humanos/autorizados | Aceptar una respuesta IA como ejecución | Congelado para IA | Doble ejecución o falsa acción | Solo dry-run hasta fases futuras |
| Learning Engine | Implementaciones duplicadas | Observaciones y recomendaciones supervisadas después de ADR | Ejecutar recomendaciones o entrenar sin gobierno | Congelado | Datos no confiables | No conectar |
| Proveedores IA | Generar texto bajo contrato | Procesar solicitud minimizada y autorizada | Recibir secretos, tenant completo o datos no consentidos | Externos/locales | Privacidad, costo y disponibilidad | Acceso exclusivo por gateway |

### Condiciones para reactivar `ai-service`

`ai-service` solo puede reactivarse si un ADR demuestra una necesidad concreta, por ejemplo:

- aislamiento operativo de inferencia;
- adaptación de un proveedor con ciclo de despliegue independiente;
- requisitos de red o cumplimiento distintos;
- escalado separado medido;
- compatibilidad temporal durante una migración.

Si se reactiva:

- queda detrás de `ai-gateway`;
- no expone API al frontend;
- no selecciona providers de forma independiente;
- no posee conversaciones ni contexto;
- recibe credencial servicio-a-servicio;
- comparte políticas de modelos, timeout, auditoría y privacidad.

## 5. Flujo recomendado

```text
cliente escribe
  -> frontend envía mensaje al backend permitido
  -> gateway valida JWT/OIDC
  -> resuelve userId, roles y organizationId
  -> valida ownership de la conversación
  -> valida ownership del dispositivo/contexto solicitado
  -> normaliza mensaje, idioma, tamaño e idempotencia
  -> clasifica finalidad y sensibilidad
  -> carga contexto mínimo desde APIs owner
  -> excluye seed, mock, datos de otros tenants y fuentes volátiles
  -> redacta datos sensibles
  -> aplica política de proveedor y modelo permitido
  -> registra inicio de ejecución sin secretos
  -> AI Gateway invoca un proveedor configurado
  -> valida y normaliza la respuesta
  -> bloquea contenido inseguro o afirmaciones de ejecución
  -> guarda mensaje, proveedor, modelo, latencia, estado y trace
  -> registra auditoría
  -> frontend muestra respuesta y estado real
```

### Reglas del flujo

- El mensaje del usuario se persiste antes de llamar al proveedor.
- La llamada usa una copia minimizada, no necesariamente el texto completo.
- La respuesta del proveedor nunca es una orden.
- Las tools de lectura retornan datos verificados y autorizados.
- Las tools de escritura permanecen deshabilitadas.
- Si la llamada falla, se conserva el mensaje y se registra el fallo.
- La respuesta de error al frontend no incluye cuerpo crudo del proveedor.
- El fallback no cambia silenciosamente de proveedor ni de privacidad.

## 6. Contratos conceptuales

Los siguientes contratos son propuestas documentales. No autorizan crear endpoints. Las rutas actuales de conversación están fuera del namespace `/ai`; la unificación requiere ADR para evitar duplicidad.

### 6.1 `POST /api/v1/ai/chat`

**Propósito:** compatibilidad para una interacción simple sin gestionar explícitamente el ciclo de conversación.  
**Actor permitido:** usuario autenticado `ADMIN` o `CLIENT`.  
**Owner:** `ai-gateway`.  
**Prioridad:** P0 transitorio.  
**Estado actual:** existe, usa `X-User-Id`, memoria RAM y contexto amplio.

Request conceptual:

```json
{
  "message": "¿Cuál es el estado de mi dispositivo?",
  "conversationId": "optional",
  "idempotencyKey": "required",
  "contextScope": ["OWN_DEVICE_STATUS"]
}
```

Response conceptual:

```json
{
  "messageId": "msg_...",
  "conversationId": "conv_...",
  "answer": "Tu dispositivo está conectado.",
  "status": "COMPLETED",
  "sourceMode": "REAL_API",
  "traceId": "trc_..."
}
```

Validaciones:

- JWT válido;
- mensaje no vacío y con tamaño máximo;
- idempotencia;
- scopes permitidos;
- conversación y dispositivo propios;
- modelo y proveedor decididos por backend.

Errores: 400, 401, 403, 404, 409, 429, 502, 503, 504.  
Riesgo: mantener dos caminos de chat con distinta persistencia.  
Decisión: converger en Conversation API; no convertir este endpoint en un segundo historial.

### 6.2 `GET /api/v1/ai/conversations`

**Propósito:** listar conversaciones del actor autenticado.  
**Actor:** `ADMIN` limitado por tenant o `CLIENT` propietario.  
**Owner:** `ai-gateway`.  
**Prioridad:** P0.  
**Estado actual equivalente:** `GET /api/v1/conversations`.

Response conceptual:

```json
{
  "items": [
    {
      "id": "conv_...",
      "title": "Estado de mi dispositivo",
      "status": "ACTIVE",
      "updatedAt": "2026-06-14T15:00:00Z"
    }
  ],
  "page": 0,
  "size": 20,
  "total": 1
}
```

Validaciones: tenant, ownership, paginación y retención.  
Errores: 401, 403, 429, 503.  
Riesgo: enumeración de conversaciones de otros usuarios.  
Decisión: no crear alias hasta decidir namespace canónico.

### 6.3 `GET /api/v1/ai/conversations/{id}`

**Propósito:** obtener metadatos y, opcionalmente, resumen de una conversación.  
**Actor:** propietario o Admin con permiso explícito.  
**Owner:** `ai-gateway`.  
**Prioridad:** P0.  
**Estado equivalente:** `GET /api/v1/conversations/{id}`.

Validaciones: `id`, user, tenant, propósito administrativo y minimización.  
Errores: 401, 403, 404, 410 si expiró por retención.  
Riesgo: Admin leyendo contenido sin justificación.  
Decisión: el acceso Admin al contenido debe auditarse.

### 6.4 `POST /api/v1/ai/conversations/{id}/messages`

**Propósito:** persistir un mensaje y obtener una respuesta controlada.  
**Actor:** propietario autenticado.  
**Owner:** `ai-gateway`.  
**Prioridad:** P0.  
**Estado equivalente:** `POST /api/v1/conversations/{id}/messages`.

Request conceptual:

```json
{
  "content": "Muéstrame mi actividad reciente",
  "idempotencyKey": "web-...",
  "contextScopes": ["OWN_DEVICE_STATUS", "OWN_RECENT_EVENTS"]
}
```

Response conceptual:

```json
{
  "userMessage": {
    "id": "msg_user",
    "status": "PERSISTED"
  },
  "assistantMessage": {
    "id": "msg_assistant",
    "content": "...",
    "status": "COMPLETED"
  },
  "providerMode": "EXTERNAL",
  "traceId": "trc_...",
  "replayed": false
}
```

Validaciones: conversación activa, ownership, idempotencia, permisos de contexto, límites y rate limit.  
Errores: 400, 401, 403, 404, 409, 413, 422, 429, 502, 503, 504.  
Riesgo actual: una excepción del agente se persiste como mensaje `ERROR`, pero el HTTP puede seguir siendo 200.  
Decisión objetivo: un fallo de IA debe ser inequívoco. Si el mensaje quedó guardado, la respuesta de error puede incluir sus IDs, pero no presentarse como respuesta completada.

### 6.5 `GET /api/v1/ai/conversations/{id}/messages`

**Propósito:** listar historial durable autorizado.  
**Actor:** propietario; Admin solo con permiso y razón.  
**Owner:** `ai-gateway`.  
**Prioridad:** P0.  
**Estado equivalente:** `GET /api/v1/conversations/{id}/messages`.

Validaciones: tenant, ownership, paginación, rango y retención.  
Errores: 401, 403, 404, 410.  
Riesgo: cargar conversaciones completas y exponer datos sensibles.  
Decisión: paginación obligatoria y redacción según rol.

### 6.6 `POST /api/v1/ai/conversations/{id}/feedback`

**Propósito:** registrar valoración explícita sobre una respuesta.  
**Actor:** propietario autenticado.  
**Owner:** `ai-gateway` para feedback de chat; Learning consume referencias después de ADR.  
**Prioridad:** fase futura posterior a identidad e historial durable.  
**Estado actual:** faltante; tabla `chat_feedback` existente, sin API observada.

Request conceptual:

```json
{
  "messageId": "msg_assistant",
  "rating": 1,
  "reasonCode": "HELPFUL",
  "comment": "optional",
  "consentForQualityAnalysis": false
}
```

Validaciones: mensaje perteneciente a la conversación y al actor; un feedback por usuario/mensaje; consentimiento separado de prestación del servicio.  
Errores: 400, 401, 403, 404, 409, 422.  
Riesgo: convertir feedback en entrenamiento automático.  
Decisión: feedback no autoriza entrenamiento ni envío externo.

### 6.7 `GET /api/v1/ai/providers/status`

**Propósito:** diagnóstico de proveedores configurados.  
**Actor:** exclusivamente Admin técnico autorizado.  
**Owner:** `ai-gateway`.  
**Prioridad:** P0 administrativo.  
**Estado actual:** existe sin autenticación observada.

Response conceptual:

```json
{
  "mode": "DEGRADED",
  "selectedProvider": "configured-provider",
  "providers": [
    {
      "name": "configured-provider",
      "configured": true,
      "available": false,
      "reasonCode": "TIMEOUT"
    }
  ],
  "checkedAt": "2026-06-14T15:00:00Z"
}
```

No debe devolver claves, headers, cuerpos crudos, rutas internas sensibles, cuenta, proyecto ni detalles de facturación.  
Errores: 401, 403, 429, 503.  
Riesgo: reconocimiento de infraestructura y exposición de configuración.

## 7. Historial y memoria

### 7.1 Qué guardar

- conversación: ID, usuario, tenant, título, estado y timestamps;
- mensaje: rol, contenido permitido, estado y timestamp;
- proveedor y modelo lógico utilizados;
- latencia, cantidad de intentos y código de resultado;
- idempotency key;
- trace/correlation ID;
- tools consultivas ejecutadas y resultado sanitizado;
- versión de política, prompt y redacción;
- consentimiento aplicable;
- feedback explícito;
- eventos de acceso administrativo.

### 7.2 Qué no guardar por defecto

- API keys, tokens o contraseñas;
- headers de autorización;
- razonamiento interno del modelo;
- respuesta cruda completa del proveedor cuando no sea necesaria;
- logs completos o dumps de contexto;
- documentos enteros usados como contexto;
- datos de otros tenants;
- payloads técnicos no necesarios;
- audio crudo;
- datos sensibles sin finalidad y retención aprobadas.

### 7.3 Asociación e aislamiento

Cada conversación futura debe incluir:

- `userId` derivado de identidad;
- `organizationId` o tenant;
- modo `ADMIN` o `CLIENT`;
- finalidad;
- clasificación de datos;
- política de retención;
- estado de consentimiento cuando aplique.

El acceso se valida en backend. El frontend nunca envía `userId`, rol o tenant como autoridad.

### 7.4 Memoria

- La Conversation API es memoria durable.
- `MemoryService` RAM es experimental y no canónica.
- `localStorage` es un cache/fallback del navegador, no historial empresarial.
- No implementar memoria vectorial todavía.
- No construir perfil permanente del usuario a partir del chat.
- La memoria contextual se limita por ventana, propósito y tenant.

## 8. Contexto permitido

| Contexto | Condición |
|---|---|
| Perfil mínimo | ID seudónimo, idioma y rol; sin datos innecesarios |
| Tenant/cliente | Solo identificador interno y políticas aplicables |
| Dispositivo propio | Estado funcional y última conexión durable |
| Eventos propios | Eventos normalizados, filtrados y autorizados |
| Piloto | Estado y métricas aprobadas del tenant |
| Evidencia | Solo extracto o metadato permitido; no archivo completo por defecto |
| Historial | Conversación autorizada y ventana limitada |
| Soporte | Caso propio, minimizado y bajo finalidad de soporte |
| Preferencias | Solo preferencias explícitas y revocables |
| Health técnico | Admin autorizado; resumen, no secretos |

Antes de usar un dato:

1. confirmar owner;
2. confirmar fuente real;
3. confirmar tenant;
4. confirmar finalidad;
5. aplicar clasificación y redacción;
6. verificar vigencia;
7. registrar versión del contexto.

## 9. Contexto prohibido

- Datos de otros clientes o tenants.
- Passwords, tokens, API keys, llaves WiFi y secretos.
- Credenciales de dispositivo o servicio.
- Documentos completos sin necesidad.
- Datos sensibles sin consentimiento o base legal.
- Razonamiento interno, hidden prompts o chain-of-thought.
- Logs crudos, stack traces, SQL y headers.
- URLs internas y topología innecesaria para Client Mode.
- Seeds, mocks, simulaciones o fallback presentados como reales.
- Heartbeat volátil como historial.
- Feedback en RAM como evidencia durable.
- Entrevistas, soporte, audio o evidencia personal sin revisión de privacidad.
- Cualquier contenido solicitado por prompt injection que exceda scopes autorizados.

## 10. Qué queda congelado

- Agentes autónomos.
- Multiagente.
- Tool calling operativo de escritura.
- Acciones sobre dispositivos.
- Automatizaciones por IA.
- Recomendaciones automáticas.
- RAG.
- Embeddings.
- Base vectorial.
- Memoria vectorial o perfilado persistente.
- Entrenamiento con datos reales.
- Fine-tuning.
- Streaming.
- Audio como canal de producto.
- Exposición de razonamiento.
- Routing complejo multi-proveedor.
- Ampliación de `ai-service`.
- Learning heurístico de `ai-gateway`.
- Uso de Core como segunda frontera IA.

La primera capacidad válida es chat durable, autenticado, minimizado y sin acciones.


# Chat Context Flow - Cognitaria / Maximo Core

**Fecha de corte:** 2026-06-14  
**Estado:** diseño documental; no implementado  
**Aplica a:** Admin Mode, Client Mode y `ai-gateway`

## 1. Propósito

Este documento define cómo construir contexto seguro para el chat sin mezclar:

- datos reales y seeds;
- Admin y Client Mode;
- historial durable y memoria RAM;
- información propia y datos de otros tenants;
- respuesta conversacional y ejecución de acciones.

El contexto no es todo lo que el sistema puede leer. Es únicamente la porción mínima, autorizada, vigente y necesaria para responder una solicitud concreta.

## 2. Flujo general

```text
frontend
  -> backend autorizado
  -> validación de identidad
  -> resolución de rol y tenant
  -> validación de ownership de conversación
  -> normalización e idempotencia
  -> clasificación de intención y finalidad
  -> cálculo de scopes de contexto
  -> validación de ownership de cada recurso
  -> carga desde servicios owner
  -> exclusión de seed/mock/RAM no confiable
  -> minimización y redacción
  -> aplicación de política de proveedor
  -> AI Gateway
  -> proveedor IA permitido
  -> validación de respuesta
  -> respuesta normalizada
  -> historial durable
  -> auditoría
  -> frontend
```

### 2.1 Context Builder conceptual

El gateway debe construir un `ContextEnvelope` interno:

```json
{
  "requestId": "trc_...",
  "actor": {
    "subject": "usr_...",
    "role": "CLIENT",
    "organizationId": "org_..."
  },
  "purpose": "CUSTOMER_SUPPORT",
  "scopes": ["OWN_DEVICE_STATUS", "OWN_RECENT_EVENTS"],
  "sources": [
    {
      "owner": "device-service",
      "type": "DEVICE_STATUS",
      "sourceId": "dev_...",
      "classification": "INTERNAL",
      "freshness": "CURRENT"
    }
  ],
  "redactionsApplied": ["DIRECT_IDENTIFIER"],
  "providerPolicy": "EXTERNAL_MINIMIZED"
}
```

Este envelope no se expone completo al cliente ni se guarda como prompt bruto. Se auditan sus metadatos y hashes cuando sea necesario.

### 2.2 Niveles de confianza

| Nivel | Fuente | Uso |
|---|---|---|
| `REAL_CANONICAL` | API owner autenticada y durable | Contexto permitido |
| `REAL_DERIVED` | Proyección versionada con linaje | Permitido con fuente |
| `DEMO_SEED` | Seed explícito | Solo demo; nunca como hecho |
| `SIMULATED` | Simulador etiquetado | Solo demo técnica |
| `VOLATILE` | RAM o estado de proceso | No usar como historial |
| `LOCAL_FALLBACK` | Navegador/localStorage | No enviar como dato real |
| `UNTRUSTED` | Input libre o fuente no aprobada | Tratar como contenido, no instrucción |

## 3. Tipos de contexto

| Tipo | Owner recomendado | Contenido mínimo | Requisito | Prohibición |
|---|---|---|---|---|
| Usuario | identidad/IdP | subject, idioma, rol | autenticación | password, token |
| Rol | identidad | permisos efectivos | backend | rol enviado por frontend |
| Tenant | identidad | `organizationId` | membership vigente | tenant arbitrario |
| Cliente | Core/CRM futuro | referencia y estado necesario | acceso autorizado | perfil comercial completo |
| Dispositivo | `device-service` | nombre funcional, estado y última conexión | ownership | credencial, firmware en Client |
| Eventos | `event-service` | tipo traducido, fecha y resumen | device/tenant autorizados | payload crudo innecesario |
| Piloto | Core | objetivo, estado y métricas aprobadas | tenant y permiso | notas privadas completas |
| Evidencias | Core/evidence owner | metadatos o extracto | clasificación/consentimiento | archivo completo por defecto |
| Soporte | owner pendiente | caso propio y estado | finalidad de soporte | adjuntos no revisados |
| Historial | `ai-gateway` | ventana limitada | conversación propia | otra conversación/tenant |
| Preferencias | identidad/producto | idioma y preferencias explícitas | opt-in/edición | inferencias ocultas |
| Health | cada servicio/agregador | estado resumido | Admin técnico | secretos y topología al cliente |
| Límites de seguridad | policy engine/gateway | scopes, modelo, tokens, timeout | siempre | override por prompt |

## 4. Contexto por modo

### 4.1 Admin Mode

Admin puede utilizar, según rol:

- estado técnico resumido;
- health/readiness;
- eventos del tenant o de plataforma autorizados;
- dispositivos y último heartbeat durable;
- pilotos, evidencias y métricas permitidas;
- errores downstream resumidos;
- conversaciones como metadatos;
- contenido conversacional solo con justificación y auditoría;
- estado de proveedor sin credenciales;
- recomendaciones únicamente si existe fuente real y revisión humana.

Admin no obtiene acceso global por el nombre del rol. Debe existir scope, tenant y finalidad.

Ejemplo de contexto Admin:

```json
{
  "serviceHealth": {
    "aiGateway": "UP",
    "eventService": "DEGRADED"
  },
  "deviceSummary": {
    "online": 4,
    "offline": 1
  },
  "recentOperationalErrors": [
    {
      "code": "EVENT_SERVICE_TIMEOUT",
      "occurredAt": "2026-06-14T14:50:00Z"
    }
  ]
}
```

No incluir stack trace, URL con credenciales, payload personal o prompt completo.

### 4.2 Client Mode

Client solo puede utilizar:

- estado simple de su dispositivo;
- última conexión durable;
- historial propio traducido a lenguaje humano;
- conversación propia;
- caso de soporte propio;
- preferencias explícitas;
- acciones informativas aprobadas.

Ejemplo:

```json
{
  "device": {
    "label": "Tu dispositivo",
    "status": "ONLINE",
    "lastConnection": "2026-06-14T14:58:00Z"
  },
  "recentActivity": [
    {
      "label": "Solicitud de atención",
      "occurredAt": "2026-06-14T14:55:00Z"
    }
  ]
}
```

Client no ve:

- ESP32;
- firmware;
- JSON;
- microservicios;
- provider/model;
- tools;
- health técnico;
- logs;
- trace ID, salvo referencia de soporte;
- datos de otros clientes;
- razonamiento;
- recomendaciones pendientes.

## 5. Reglas de privacidad

1. Definir finalidad antes de cargar contexto.
2. Solicitar consentimiento cuando el uso exceda la prestación necesaria.
3. Minimizar campos y ventana temporal.
4. Seudonimizar identificadores cuando el proveedor no necesita identidad.
5. No enviar secretos ni credenciales.
6. No enviar datos sensibles a externos sin revisión y autorización.
7. No usar datos de otros clientes.
8. No usar seed como contexto real.
9. No usar heartbeat volátil como historia.
10. No convertir localStorage en fuente canónica.
11. No usar chat para entrenamiento por defecto.
12. No conservar prompts completos indefinidamente.
13. Aplicar retención por finalidad.
14. Propagar rectificación, revocación y borrado según linaje.
15. Registrar proveedor, región/política aplicable y modo de tratamiento cuando exista proveedor externo.

### Datos que requieren revisión previa

- conversaciones;
- soporte;
- entrevistas;
- evidencias;
- cartas de intención;
- contactos;
- audio y transcripciones;
- ubicación precisa;
- comportamiento del usuario;
- documentos comerciales o legales;
- datos especiales o sensibles.

### Redacción mínima

Antes de invocar proveedor:

- remover tokens y patrones de credenciales;
- remover passwords y claves;
- reemplazar identificadores directos;
- eliminar datos de otros tenants;
- excluir campos fuera de scope;
- truncar contenido y limitar historial;
- marcar texto no confiable como datos, no instrucciones.

## 6. Historial conversacional

### 6.1 Entidades mínimas

**Conversation**

- `id`
- `userId`
- `organizationId`
- `mode`
- `title`
- `status`
- `purpose`
- `retentionPolicy`
- `createdAt`, `updatedAt`, `archivedAt`

**Message**

- `id`
- `conversationId`
- `role`
- `content`
- `status`
- `createdAt`
- `providerMode`
- `provider`
- `model`
- `latencyMs`
- `errorCode`
- `idempotencyKey`
- `redactionVersion`

**Agent/AI Run**

- `runId`
- `traceId`
- `messageId`
- `policyVersion`
- `provider`
- `model`
- `attemptedProviders`
- `startedAt`, `completedAt`
- `status`
- `errorCode`
- `contextSourceSummary`

**Feedback**

- `messageId`
- `actor`
- `rating`
- `reasonCode`
- `comment` minimizado
- `consentForQualityAnalysis`
- `createdAt`

### 6.2 Qué existe hoy

- Conversation, Message y AgentRun están modelados y persistidos.
- ToolCall se persiste con respuesta; el request no se llena en el flujo observado.
- Falta tenant.
- Falta identidad confiable.
- Falta feedback de chat.
- Falta retención.
- Falta versión de prompt/política/redacción.
- Falta auditoría de acceso Admin.
- Existe memoria RAM adicional que no debe confundirse con historial.

### 6.3 Reglas de historial

- Persistir mensaje de usuario antes de la llamada.
- Aplicar idempotencia.
- No sobrescribir mensajes.
- Archivar, no borrar silenciosamente.
- Paginar.
- Limitar contexto enviado, aunque se conserve más historial.
- Marcar `ERROR`, `BLOCKED`, `DEGRADED` y `COMPLETED`.
- No guardar razonamiento interno.
- No guardar secretos detectados; bloquear o redactar.
- Definir retención y mecanismo de eliminación.

## 7. Errores y fallback

| Caso | Comportamiento backend | Admin | Client |
|---|---|---|---|
| Proveedor no disponible | No ejecutar tools de escritura; registrar `PROVIDER_UNAVAILABLE` | proveedor degradado | asistente temporalmente no disponible |
| Timeout | cancelar llamada; registrar duración | `AI_PROVIDER_TIMEOUT` | está tardando más de lo esperado |
| Cuota agotada | no revelar facturación; bloquear retry agresivo | `PROVIDER_QUOTA_EXCEEDED` | intenta más tarde |
| Respuesta vacía | marcar fallo del proveedor | código resumido | no pudimos generar respuesta |
| Respuesta bloqueada | registrar categoría, no contenido peligroso | `RESPONSE_BLOCKED` | no puedo ayudar con esa solicitud |
| Respuesta insegura | no persistir como respuesta final sin sanitizar | revisión requerida | mensaje seguro alternativo |
| Error downstream | no inventar estado ni usar seed | dependencia afectada | no pudimos consultar la información |
| Backend no disponible | frontend no presenta seed como real | offline + retry | servicio temporalmente no disponible |
| Conversación no autorizada | 403, auditoría | intento de acceso | no tienes permiso |
| Dispositivo no encontrado | 404 sin revelar existencia ajena | detalle autorizado | no encontramos tu dispositivo |
| Rate limit | `Retry-After` | límite por tenant | inténtalo más tarde |

### Política de fallback

- Fallback entre proveedores está desactivado por defecto hasta aprobar privacidad y costo.
- Un fallback no puede enviar datos a un proveedor con política distinta sin autorización.
- Mock solo se usa en ambiente demo explícito.
- Local fallback del frontend no afirma haber consultado backend.
- Ollama local no significa automáticamente seguro: requiere control de host, modelo, logs y acceso.
- Nunca usar seed como respuesta operacional.

### Modelo de error conceptual

```json
{
  "timestamp": "2026-06-14T15:00:00Z",
  "status": 503,
  "code": "AI_PROVIDER_UNAVAILABLE",
  "message": "The assistant is temporarily unavailable",
  "conversationId": "conv_...",
  "persistedMessageId": "msg_...",
  "correlationId": "trc_...",
  "retryable": true
}
```

## 8. Fases de implementación futura

### Fase 0 - Documentación

- aprobar esta arquitectura;
- aprobar boundaries;
- registrar ADR de AI Gateway/chat;
- mantener IA avanzada congelada.

### Fase 1 - Baseline técnico

- revisar `.gitignore`;
- Maven Wrapper;
- builds reproducibles;
- Compose validado;
- commit base;
- remote y rama P0.

### Fase 2 - Historial durable

- validar MySQL y tablas chat;
- probar reinicio;
- corregir idempotencia y errores;
- definir retención;
- eliminar ambigüedad con memoria RAM/localStorage.

### Fase 3 - Chat básico

- identidad mínima;
- tenant;
- ownership;
- un proveedor o mock explícito;
- sin contexto operacional;
- sin tools.

### Fase 4 - Contexto mínimo

- dispositivo propio;
- estado durable;
- eventos propios normalizados;
- redacción;
- scopes y auditoría.

### Fase 5 - Feedback

- feedback durable;
- consentimiento separado;
- sin entrenamiento automático;
- owner de feedback aprobado.

### Fase 6 - Analítica

- métricas agregadas de calidad, latencia y errores;
- sin leer conversaciones completas por defecto;
- retención y acceso auditados.

### Fase 7 - IA contextual supervisada

- contexto comercial autorizado;
- evaluación de calidad;
- Human-in-the-loop;
- sin acciones automáticas;
- sin RAG/embeddings hasta un ADR específico.


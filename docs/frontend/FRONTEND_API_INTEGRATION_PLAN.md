# Frontend API Integration Plan - Cognitaria / Maximo Core

**Fecha de referencia:** 13 de junio de 2026  
**Estado:** plan de integracion; no implementado  
**Frontend:** `frontend/jarvis-web`

## 1. Proposito

Este documento define como conectar progresivamente `jarvis-web` al backend sin:

- romper la demo actual;
- presentar seed como dato real;
- depender de servicios sin owner;
- ocultar fallos downstream;
- duplicar clientes HTTP;
- exponer lenguaje tecnico al cliente;
- conectar endpoints congelados.

La integracion debe ser incremental. Cada pantalla obtiene estados UX antes de
reemplazar sus datos seed.

## 2. Dependencias backend

### 2.1 Boundaries aprobados como recomendacion

| Dominio | Owner recomendado | Estado |
|---|---|---|
| Dispositivos y heartbeat | `device-service` | Owner P0 recomendado |
| Eventos | `event-service` | Owner P0 recomendado |
| Validacion, pilotos y evidencias | `cognitaria-core-service` | Importante, fuera de Compose |
| IA y conversaciones | `ai-gateway` | Camino activo |
| Identidad | `user-service` futuro | No implementada |
| Automatizaciones | `automation-service` | Integracion entre procesos rota |
| Learning | Futuro owner canonico | Duplicado y congelado |
| `ai-service` | Ninguno nuevo | Legacy/mock congelado |

### 2.2 Restricciones

- no consumir device/event desde Core;
- no consumir `ai-service`;
- no exponer learning heuristico como productivo;
- no conectar automatizaciones hasta corregir transporte;
- no confiar en `X-User-Id`;
- no filtrar ownership solo en frontend;
- no interpretar HTTP 200 como exito sin validar el cuerpo.

### 2.3 Estado del chat

El frontend ya contiene integracion con:

- `POST /api/v1/conversations`;
- `GET /api/v1/conversations`;
- `GET /api/v1/conversations/{id}`;
- `POST /api/v1/conversations/{id}/messages`;
- `DELETE /api/v1/conversations/{id}`.

El codigo implementa:

- idempotency key;
- historial backend;
- optimistic message;
- fallback local;
- persistencia en `localStorage`.

No debe declararse productivo hasta:

- validar runtime;
- eliminar identidad por `X-User-Id`;
- definir ownership de conversaciones;
- normalizar errores;
- distinguir respuesta local de respuesta basada en datos reales.

## 3. APIs por modulo frontend

Los endpoints marcados como "propuesto" no deben implementarse desde frontend
hasta que backend apruebe contrato.

| Modulo frontend | Endpoint esperado | Servicio owner | Datos requeridos | Estado actual | Prioridad | Riesgo |
|---|---|---|---|---|---:|---|
| Admin Dashboard | Composicion de devices, events, pilots y health; BFF futuro | Owners multiples | Resumen y excepciones | Seed | P0 | Agregado inconsistente |
| Dispositivos | `GET /api/v1/devices` | `device-service` | id, name, status, lastHeartbeat, firmware | Endpoint existe; UI seed | P0 | Auth y contrato |
| Device detail | `GET /api/v1/devices/{deviceId}` | `device-service` | detalle y ownership | Endpoint existe | P0 | Acceso a dispositivo ajeno |
| Device health | `GET /api/v1/devices/{deviceId}/health` | `device-service` | estado y ultima conexion | Endpoint existe | P0 | Heartbeat no integrado |
| Eventos | `GET /api/v1/events` | `event-service` | eventos paginados/filtrados | Endpoint existe; UI seed | P0 | Filtros actuales limitados |
| Evento detalle | `GET /api/v1/events/{eventId}` | `event-service` | evento sanitizado | Endpoint existe | P1 | Payload sensible |
| Clientes potenciales | `GET /api/v1/potential-customers` | Core | clientes y estado | Existe en codigo; Core fuera de Compose | P1 | Runtime no validado |
| Entrevistas | `GET/POST /api/v1/interviews` | Core | entrevista, cliente, notas | Existe en codigo | P1 | Privacidad/validacion |
| Cartas de intencion | `GET/POST /api/v1/letters-of-intent` | Core | carta, estado, evidencia | Existe en codigo | P1 | Datos sensibles |
| Pilotos | `GET/POST /api/v1/pilots` | Core | piloto, owner, objetivo, estado | Existe en codigo | P1 | Core no integrado |
| Metricas piloto | `GET/POST /api/v1/pilot-metrics` | Core | metrica, valor, periodo | Existe en codigo | P1 | Modelo por aprobar |
| Evidencias | `GET/POST /api/v1/validation-evidence` | Core | evidencia, URI, estado | Existe en codigo | P1 | Archivos y privacidad |
| Health checks | `/actuator/health` por servicio o agregado propuesto | Cada servicio/BFF | status, readiness, latency | Gateway health existe; UI seed | P0 | CORS/fan-out |
| Chat | `/api/v1/conversations/*` | `ai-gateway` | conversaciones y mensajes | Parcialmente conectado | P0 | Identidad insegura |
| Soporte | `POST /api/v1/support/tickets` propuesto | Owner pendiente | motivo, contacto, contexto seguro | No existe | P1 | Inventar capacidad |
| Client Home | `/api/v1/client/overview` propuesto o composicion | BFF/owners | estado, alerta, actividad | Seed | P0 | Multi-tenant |
| Client Device | `/api/v1/client/devices/me` propuesto | `device-service`/BFF | dispositivo asignado | No existe scope cliente | P0 | Ownership |
| Client History | `/api/v1/client/history` propuesto o events + conversations | BFF/owners | actividad y chat | Chat real, eventos seed | P0 | Mezcla de dominios |
| Client Support | Conversaciones + ticket propuesto | `ai-gateway`/soporte | mensajes, ticket, estado | Chat parcial | P0/P1 | Datos tecnicos expuestos |
| Alertas | Endpoint propuesto | Owner pendiente | alerta, severidad, accion | Array local | Bloqueado | Sin modelo canonico |
| Automatizaciones | API de automation corregida | `automation-service` | reglas y ejecuciones | Seed | Bloqueado | Eventos no llegan |
| Learning | API canonica futura | Owner pendiente | evidencia y recomendacion | Duplicado | Bloqueado | Falsa inteligencia |

### 3.1 Endpoints que no deben usarse

- device/event de `cognitaria-core-service`;
- `/api/v1/ai/devices` como fuente canonica;
- tools IA como reemplazo de APIs de consulta frontend;
- learning de `ai-gateway` como Learning Engine productivo;
- `ai-service`;
- endpoints que respondan datos simulados sin metadato explicito.

### 3.2 Estrategia de composicion

MVP local:

- frontend puede consultar servicios owners mediante una capa API interna clara;
- health puede agregarse temporalmente en `ai-gateway` o un endpoint backend
  aprobado;
- nunca hacer acceso directo a MySQL.

Evolucion:

- BFF/API Gateway orientado a pantalla;
- contratos por modo;
- autorizacion y tenant en backend;
- frontend desconoce topologia interna.

## 4. Estrategia para reemplazar mocks

### Fase 0 - Inventario de mocks

Inventariar:

- `platformSeed.ts`;
- `adminData.ts`;
- arrays locales de alertas;
- arrays locales de auditoria;
- placeholders `Roadmap`;
- respuestas locales del chat;
- simulaciones ESP32;
- defaults de `coreApi.ts`.

Para cada dato registrar:

```text
id
pantalla
campo
fuente actual
owner esperado
endpoint esperado
clasificacion
fecha de retiro
```

Clasificaciones:

- `DEMO_SEED`;
- `SIMULATED`;
- `LOCAL_FALLBACK`;
- `REAL_API`;
- `PLACEHOLDER`;
- `LEGACY_UI`.

Salida:

- matriz de mocks aprobada;
- ningun mock ambiguo.

### Fase 1 - API client centralizado

Definir conceptualmente:

```text
src/api/httpClient.ts
src/api/errors.ts
src/api/deviceApi.ts
src/api/eventApi.ts
src/api/coreApi.ts
src/api/conversationApi.ts
src/api/healthApi.ts
```

Responsabilidades del cliente HTTP:

- base URL por entorno;
- headers comunes;
- JWT cuando exista;
- correlation ID;
- timeout;
- cancelacion;
- parsing seguro;
- error envelope;
- deteccion de error de negocio en HTTP 200;
- no logging de secretos.

No implementar esta estructura hasta aprobar identidad y contratos.

### Fase 2 - Loading, error y empty states

Antes de llamar APIs:

- definir skeleton;
- definir empty state;
- definir error state;
- definir retry;
- definir offline;
- definir demo badge;
- definir unauthorized/forbidden;
- deshabilitar acciones sin backend.

Salida:

- cada vista puede representar cualquier resultado sin recurrir a seed
  silencioso.

### Fase 3 - Dispositivos y eventos reales

Orden:

1. health de `device-service`;
2. lista de dispositivos Admin;
3. detalle;
4. health/ultima conexion;
5. eventos por dispositivo;
6. eventos recientes;
7. Client Device con ownership real;
8. Client History en lenguaje humano.

Condiciones:

- heartbeat durable;
- device owner aprobado;
- event owner aprobado;
- autenticacion minima;
- paginacion;
- error envelope.

### Fase 4 - Validacion comercial

Conectar:

1. clientes potenciales;
2. entrevistas;
3. cartas;
4. pilotos;
5. metricas;
6. evidencias.

Condiciones:

- Core integrado;
- paquetes device/event de Core congelados;
- permisos;
- validacion de formularios;
- privacidad de evidencias;
- estados de carga y error.

### Fase 5 - Chat persistente

El codigo de persistencia ya existe, pero la fase debe validar:

- build;
- runtime;
- MySQL;
- idempotencia;
- autorizacion por conversacion;
- JWT;
- error downstream correcto;
- fallback honesto;
- historial despues de reinicio.

No expandir tools, streaming ni recomendaciones durante esta fase.

### Fase 6 - Demo local

Flujo objetivo:

```text
login demo
  -> Admin health real
  -> dispositivo real o simulador etiquetado
  -> heartbeat durable
  -> evento durable
  -> Admin lo consulta
  -> cliente ve estado humano
  -> chat persiste
  -> fallo controlado muestra retry
```

Requisitos:

- script/runbook unico;
- Compose validado;
- seed de demo separada;
- datos simulados etiquetados;
- reset reproducible;
- ningun secreto;
- navegador mobile y desktop verificados.

## 5. Manejo de errores

### 5.1 Modelo frontend propuesto

```text
ApiError
  code
  httpStatus
  message
  userMessage
  traceId
  retryable
  source
```

### 5.2 Casos obligatorios

| Caso | Deteccion | Admin | Cliente |
|---|---|---|---|
| HTTP 400 | status | Campos/contrato invalidos | Revisar datos |
| HTTP 401 | status | Sesion no valida | Volver a iniciar sesion |
| HTTP 403 | status | Scope insuficiente | Sin permiso |
| HTTP 404 device | status/code | Device no encontrado | No encontramos tu dispositivo |
| HTTP 409 | status/code | Conflicto/idempotencia | La accion ya fue procesada |
| HTTP 429 | status | Rate limit | Intenta mas tarde |
| HTTP 500 | status | Error interno + trace | No pudimos completar la accion |
| HTTP 502/503 | status | Dependencia caida | Servicio temporalmente no disponible |
| Timeout | AbortController | Servicio y duracion | Esta tardando mas de lo esperado |
| Network error | fetch reject | Backend inaccesible | Revisa conexion e intenta |
| HTTP 200 + `accepted:false` | body validation | Downstream failure | No se completo la accion |
| Datos vacios | respuesta valida | Empty state | Aun no hay actividad |

### 5.3 Reglas

- no mostrar `error.message` crudo en Client Mode;
- no convertir error en lista seed;
- preservar datos escritos localmente solo si se comunica;
- retry solo para operaciones seguras/idempotentes;
- no reintentar POST no idempotente automaticamente;
- mostrar trace ID solo a Admin;
- no registrar tokens ni payload sensible;
- diferenciar backend caido de lista vacia.

### 5.4 Problema actual de HTTP 200

El bridge puede responder HTTP 200 con un cuerpo que indica fallo downstream.
`requestJson` solo revisa `response.ok`, por lo que puede considerar exitosa una
operacion fallida.

Antes de conectar acciones IoT se debe:

1. corregir backend para usar status correcto;
2. validar temporalmente el cuerpo;
3. definir un error envelope;
4. probar el caso.

## 6. Variables de entorno frontend

### 6.1 Variables objetivo

| Variable | Uso | Ejemplo local |
|---|---|---|
| `VITE_API_BASE_URL` | Entrada backend/BFF principal | `http://localhost:8080` |
| `VITE_AI_GATEWAY_URL` | Gateway IA si esta separado | `http://localhost:8087` |
| `VITE_APP_MODE` | `admin`, `client` o `both` para demo | `both` |
| `VITE_ENABLE_MOCKS` | Permitir seed solo explicitamente | `true` |
| `VITE_ENV_NAME` | `local`, `local-demo`, `cloud-demo` | `local-demo` |

### 6.2 Variables actuales a migrar

| Variable actual | Problema | Decision futura |
|---|---|---|
| `VITE_JARVIS_GATEWAY_URL` | Nombre ligado a implementacion | Migrar a `VITE_AI_GATEWAY_URL` o base unica |
| `VITE_CORE_API_URL` | Expone topologia Core | Mantener solo local transitorio o BFF |
| `VITE_DEV_USER_ID` | Identidad manipulable | Eliminar al implementar JWT |

### 6.3 Reglas

- no hardcodear `localhost`;
- no hardcodear URL cloud;
- no subir secretos;
- variables Vite son publicas en el bundle;
- no guardar API keys en variables Vite;
- no guardar tokens de larga vida en `localStorage`;
- preferir access token en memoria y refresh seguro/HttpOnly cuando aplique;
- no elegir rol o user ID por variable en produccion;
- `VITE_ENABLE_MOCKS=false` en cloud-demo;
- mostrar ambiente en Admin, no necesariamente al cliente.

## 7. Orden de integracion P0

1. **Crear inventario de mocks.**
2. **Centralizar API client.**
3. **Definir loading/error/empty.**
4. **Conectar health check.**
5. **Conectar dispositivos reales.**
6. **Conectar eventos reales.**
7. **Conectar pilotos y evidencias.**
8. **Preparar Client Mode basico.**
9. **Validar chat con backend persistente.**
10. **Preparar demo local.**

### 7.1 Dependencias de entrada

Antes de implementar:

- aprobar service boundaries;
- aprobar ADR de identidad;
- aprobar ADR de owners;
- revisar `.gitignore`;
- agregar Maven Wrapper;
- validar backend;
- validar frontend actual;
- crear commit base;
- configurar remote;
- abrir rama P0.

## 8. Checklist antes de conectar una pantalla

- [ ] El endpoint existe.
- [ ] El contrato esta documentado.
- [ ] El servicio owner esta definido.
- [ ] El endpoint no pertenece a un dominio congelado.
- [ ] La respuesta exitosa esta definida.
- [ ] La respuesta de error esta definida.
- [ ] HTTP 200 con fallo de negocio esta cubierto.
- [ ] Timeout esta definido.
- [ ] Loading esta definido.
- [ ] Empty state esta definido.
- [ ] Error state esta definido.
- [ ] Retry esta definido.
- [ ] Offline state esta definido.
- [ ] Permisos estan definidos.
- [ ] Ownership/tenant se valida en backend.
- [ ] Datos demo estan disponibles y etiquetados.
- [ ] El fallback esta definido.
- [ ] El fallback no oculta una falla.
- [ ] No se muestra JSON al cliente.
- [ ] No se muestran secretos.
- [ ] El copy Admin/Cliente esta revisado.
- [ ] Existe criterio de aceptacion.
- [ ] Existe prueba de contrato.

## 9. Plan para demo local

### 9.1 Alcance

- un usuario Admin demo;
- un usuario Cliente demo;
- un dispositivo real o simulado, claramente etiquetado;
- heartbeat durable;
- eventos reales;
- chat persistente;
- Core opcional solo si esta validado;
- sin learning ni automatizacion ficticia.

### 9.2 Datos

- dataset de demo reproducible;
- IDs no personales;
- reset documentado;
- fecha/hora coherentes;
- procedencia visible a Admin;
- ningun seed silencioso.

### 9.3 Fallos demostrables

La demo debe soportar:

- backend disponible;
- dispositivo sin conexion;
- lista vacia;
- gateway IA no disponible;
- timeout;
- sesion no autorizada.

## 10. Plan para demo cloud futura

No iniciar hasta validar local-demo.

Requisitos:

- identidad real;
- HTTPS;
- CORS restringido;
- secrets gestionados;
- `VITE_ENABLE_MOCKS=false`;
- URLs por entorno;
- health/readiness;
- datos de demo aislados;
- logs sin secretos;
- observabilidad;
- rollback;
- ownership por cliente;
- politica de retencion.

La cloud-demo no debe usar `X-User-Id`, `userId: 1`, roles enviados por frontend
ni endpoints internos expuestos directamente.

## 11. Que no conectar todavia

- `ai-service`;
- learning heuristico;
- recomendaciones;
- automatizaciones;
- comandos fisicos;
- device/event de Core;
- logs crudos;
- configuracion de firmware;
- audio;
- streaming;
- WebSockets;
- MQTT;
- integraciones externas;
- segundo frontend;
- app movil.

La integracion P0 termina cuando dispositivos, eventos, health, validacion
comercial prioritaria y chat autenticado se muestran con estados honestos y
contratos aprobados.


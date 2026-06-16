# ESP32 TO PLATFORM FLOW AUDIT

**Proyecto:** Cognitaria Systems / Maximo Core  
**Fecha de auditoria:** 13 de junio de 2026  
**Alcance:** Maximo Node / ESP32 -> backend -> MySQL -> jarvis-web -> Learning Engine futuro  
**Tipo de trabajo:** analisis documental y estatico. No se modifico ni ejecuto codigo productivo.

## 1. Executive Summary

El flujo principal existe de forma parcial, pero todavia no constituye una demostracion MVP completa y durable de extremo a extremo.

El firmware `0.4.0-attention` genera eventos reales `device.heartbeat` y `user.attention_started`. Los envia por HTTP al bridge de `ai-gateway`, en `POST /api/v1/bridge/esp32/events`, usando `X-Device-Id` y una credencial de dispositivo configurable. El bridge valida la identidad configurada y el envelope basico, reenvia el evento a `event-service` mediante `POST /api/v1/events`, y este lo persiste en la tabla `events`.

La persistencia del evento de atencion es viable si el dispositivo ya existe en `devices`, debido a la clave foranea presente en el esquema SQL. Sin embargo, `event-service` no comprueba previamente que el dispositivo este registrado. Un dispositivo desconocido puede terminar como error de integridad y HTTP 500, en lugar de una respuesta de negocio controlada.

El heartbeat no es durable en el flujo actual. El bridge mantiene el ultimo estado en memoria mediante `AtomicReference`; no llama al endpoint de heartbeat de `device-service`. Aunque `devices` ya contiene `lastSeen` y `lastHeartbeat`, esos campos no se actualizan desde el bridge. Ademas, el endpoint actual de `device-service` ignora silenciosamente un identificador desconocido y devuelve HTTP 200.

`jarvis-web` tiene dashboard, dispositivos y monitor de eventos, pero el arbol activo consume principalmente `platformSeed.ts`. Existe una pantalla anterior que consulta eventos reales a traves de `ai-gateway`, pero no esta montada en la aplicacion activa. Chat y conversaciones si tienen integracion real, aunque usan `X-User-Id`, que no es una identidad confiable.

El Learning Engine esta modelado dentro de `cognitaria-core-service` y tiene tablas `cle_*`, pero Core no esta incluido en los Compose auditados y su integracion escucha los eventos propios de `core_device_events`, no la tabla canonica `events`. Por tanto, los eventos del ESP32 no alimentan hoy el aprendizaje.

Automation tampoco recibe eventos entre servicios. `ApplicationEventPublisher` y `@EventListener` solo funcionan dentro del mismo proceso Spring. `event-service` y `automation-service` son procesos separados.

**Veredicto:** el MVP debe conservar temporalmente el bridge, hacer durable el heartbeat, endurecer la ingestion y los estados HTTP, exponer consultas operativas de eventos y conectar el frontend activo. Learning y Automation deben permanecer fuera de esta primera estabilizacion.

## 2. Inputs Used

Se utilizaron como fuentes:

- Auditoria y requisitos entregados el 13 de junio de 2026.
- `docs/architecture/CONNECTED_SYSTEM_ARCHITECTURE.md`.
- `docs/technical/REPOSITORY_ORGANIZATION_PLAN.md`.
- `docs/technical/API_CONTRACTS_MASTER.md`.
- `docs/technical/ESP32_BACKEND_CONTRACT.md`.
- `docs/technical/FRONTEND_BACKEND_CONTRACT.md`.
- `docs/technical/AI_GATEWAY_CONTRACT.md`.
- `docs/technical/LEARNING_ENGINE_CONTRACT.md`.
- Inspeccion de `esp32/firmware/platformio.ini`.
- Inspeccion de `esp32/firmware/src/main.cpp`.
- Inspeccion de `backend/event-service`.
- Inspeccion de `backend/device-service`.
- Inspeccion de `backend/ai-gateway`.
- Inspeccion de `backend/cognitaria-core-service`.
- Inspeccion de `backend/automation-service`.
- Inspeccion de `frontend/jarvis-web`.
- Inspeccion de SQL en `deployment/mysql/init`.
- Inspeccion de `docker-compose.yml` y `deployment/docker-compose.yml`.
- Inspeccion de `.gitignore`, estado Git, rama y remotos.

No se realizaron pruebas de hardware, despliegue, llamadas HTTP ni consultas a una instancia MySQL. Los resultados son de auditoria estatica.

## 3. Current AS-IS Flow

```text
Boton fisico GPIO 33
  -> firmware 0.4.0-attention detecta la pulsacion
  -> construye user.attention_started
  -> POST /api/v1/bridge/esp32/events
  -> ai-gateway valida credencial configurada y envelope
  -> ai-gateway POST /api/v1/events
  -> event-service valida campos minimos
  -> JPA intenta guardar en events
  -> event-service publica un Spring ApplicationEvent local
```

En paralelo:

```text
Temporizador de 30 segundos
  -> firmware construye device.heartbeat
  -> POST /api/v1/bridge/esp32/events
  -> ai-gateway actualiza estado en memoria
  -> ai-gateway tambien intenta persistirlo como evento generico
  -> no actualiza devices.lastHeartbeat ni devices.lastSeen
```

Estado posterior:

- El dashboard activo usa datos semilla para eventos, nodos, metricas y salud.
- La vista real `MaximoNodeEventsView` existe, pero pertenece a un dashboard anterior no montado por `App.tsx`.
- Core/Learning no esta desplegado en los Compose revisados.
- Automation no recibe el evento publicado por otro proceso.

| Pregunta critica | Estado actual |
|---|---|
| ESP32 envia eventos reales | Si, por HTTP |
| Eventos confirmados | `device.heartbeat`, `user.attention_started` |
| Endpoint fisico actual | `POST /api/v1/bridge/esp32/events` |
| Endpoint interno de persistencia | `POST /api/v1/events` |
| Evento durable | Si, sujeto a DB y dispositivo existente |
| Heartbeat durable como estado de dispositivo | No |
| Dashboard activo con eventos reales | No |
| Learning conectado | No |
| Automation entre procesos | No |

## 4. Target MVP TO-BE Flow

```text
Boton fisico
  -> ESP32 detecta accion
  -> ESP32 genera user.attention_started
  -> ESP32 envia JSON autenticado al bridge
  -> bridge autentica dispositivo y normaliza contrato
  -> event-service valida deviceId, eventType, timestamp, source y payload
  -> event-service comprueba que el dispositivo existe
  -> event-service guarda DeviceEvent en events
  -> heartbeat actualiza devices.lastHeartbeat y devices.lastSeen
  -> backend responde HTTP 201 cuando crea el evento
  -> jarvis-web consulta eventos recientes reales
  -> dashboard muestra estado durable del dispositivo
  -> una fase futura crea LearningObservation desde el evento persistido
```

Para el MVP, el endpoint canonico interno debe ser:

```http
POST /api/v1/events
```

El firmware no debe cambiar directamente a ese endpoint hasta estabilizar autenticacion, normalizacion y compatibilidad. El bridge actual puede mantenerse como adaptador temporal:

```text
ESP32 -> /api/v1/bridge/esp32/events -> /api/v1/events
```

Esto evita cambiar firmware y backend al mismo tiempo. Una ADR posterior debe decidir si el bridge permanece como gateway IoT o si se reemplaza por un endpoint IoT canonico protegido.

## 5. Firmware Analysis

### Estructura y version

- Firmware ubicado correctamente en `esp32/firmware`.
- Proyecto PlatformIO definido en `esp32/firmware/platformio.ini`.
- Entorno: `esp32dev`.
- Placa: `esp32doit-devkit-v1`.
- Framework: Arduino.
- Version declarada: `0.4.0-attention`.
- Archivo principal: `esp32/firmware/src/main.cpp`.

### Eventos y comportamiento

- El boton fisico usa GPIO 33.
- Existe debounce de 120 ms.
- Una pulsacion genera `user.attention_started`.
- Se genera `device.heartbeat` al iniciar y cada 30 segundos.
- Los eventos incluyen un `eventId` estable durante los reintentos de la misma solicitud.
- El firmware usa `X-Device-Id`.
- Puede usar `Authorization: Bearer <ESP32_API_KEY>`.

### WiFi y recuperacion

- El firmware intenta conectarse hasta 30 veces con espera de 500 ms.
- El loop intenta reconexion cuando pierde WiFi.
- Los estados incluyen `BOOT`, `WIFI_CONFIG`, `WIFI_CONNECTING`, `ONLINE`, `OFFLINE_RETRY` y `FACTORY_RESET`.
- En esta version no se observo una UX completa de provisioning WiFi operativa.
- No existe una cola durable local para eventos pendientes.

### Errores y reintentos

- `postJson` realiza hasta tres intentos.
- Las esperas observadas son aproximadamente 500, 1000 y 2000 ms.
- Si el backend no responde, el evento se pierde despues de agotar los intentos.
- No se observo almacenamiento flash de eventos no entregados.
- El monitor serial registra URL, codigo HTTP y respuesta.
- No imprime la clave WiFi ni la API key en el flujo inspeccionado.

### Audio y alcance MVP

El archivo contiene funciones y variables para I2S, WAV y envio de audio. No obstante:

- `setup()` no inicializa microfono ni parlante.
- El boton no inicia grabacion.
- El flujo activo solo envia atencion y heartbeat.
- `voiceEnabled` y `aiEnabled` se reportan como `false`.

El codigo de audio esta inactivo en el flujo actual, pero aumenta superficie de mantenimiento y privacidad. Debe quedar documentado o aislado como no-MVP. No se recomienda implementar audio, camara ni IA en ESP32.

### Herramientas locales

Existe `.tools/platformio`, aparentemente como entorno local de Python/PlatformIO. `.tools/` esta ignorado por Git. Esto no rompe el firmware, pero contradice la convencion propuesta de reservar `.tools/` para asistencia del repositorio y no ofrece una instalacion reproducible para terceros. Debe corregirse despues del commit base, no en esta fase.

## 6. Event Payload Analysis

### Formato actual: atencion

El firmware construye conceptualmente este envelope:

```json
{
  "schemaVersion": "1.0",
  "eventId": "evt_<chipId>_<bootNonce>_<sequence>",
  "firmwareVersion": "0.4.0-attention",
  "deviceId": "esp32_01",
  "deviceType": "maximo_node_v1",
  "eventType": "user.attention_started",
  "source": "esp32",
  "payload": {
    "action": "attention_started",
    "input": "physical_button",
    "buttonPin": 33,
    "uptimeMs": 120000,
    "freeHeap": 123456,
    "rssi": -62,
    "state": "ONLINE",
    "sequence": 1
  },
  "metadata": {
    "transport": "http",
    "trigger": "physical_button",
    "voiceEnabled": false,
    "aiEnabled": false,
    "firmwareMode": "attention_button_v1"
  }
}
```

### Formato actual: heartbeat

```json
{
  "schemaVersion": "1.0",
  "eventId": "evt_<chipId>_<bootNonce>_<sequence>",
  "firmwareVersion": "0.4.0-attention",
  "deviceId": "esp32_01",
  "eventType": "device.heartbeat",
  "source": "esp32",
  "payload": {
    "uptimeMs": 120000,
    "freeHeap": 123456,
    "rssi": -62,
    "state": "ONLINE",
    "nodeStatus": "READY",
    "sequence": 2
  },
  "metadata": {
    "transport": "http",
    "location": "local_test",
    "networkMode": "windows_hotspot_bridge",
    "audioCapable": false,
    "voiceEnabled": false,
    "aiEnabled": false,
    "firmwareMode": "attention_button_v1"
  }
}
```

### Formato objetivo propuesto

```json
{
  "deviceId": "maximo_node_01",
  "eventType": "user.attention_started",
  "source": "physical_button",
  "timestamp": 1715000000,
  "payload": {
    "value": 1,
    "firmwareVersion": "0.4.0-attention"
  }
}
```

```json
{
  "deviceId": "maximo_node_01",
  "eventType": "device.heartbeat",
  "source": "firmware",
  "timestamp": 1715000000,
  "payload": {
    "firmwareVersion": "0.4.0-attention",
    "wifiRssi": -62,
    "uptimeSeconds": 120,
    "freeHeap": 123456
  }
}
```

### Comparacion contra `ESP32_BACKEND_CONTRACT.md`

| Elemento | Firmware actual | Contrato/objetivo | Impacto |
|---|---|---|---|
| `deviceId` | `esp32_01` | ejemplo `maximo_node_01` | Identidad canonica no decidida |
| `eventId` | Presente | Admitido y necesario para idempotencia | Positivo |
| `schemaVersion` | Presente | Esperado por bridge | Positivo |
| `timestamp` | Ausente | Objetivo lo incluye; bridge lo admite opcional | Backend usa hora de recepcion |
| `source` atencion | `esp32` | `physical_button` | Se pierde semantica directa |
| `source` heartbeat | `esp32` | `firmware` | Diferencia de taxonomia |
| `firmwareVersion` | Nivel raiz | Objetivo lo ubica en payload | Normalizacion necesaria |
| RSSI | `payload.rssi` | `payload.wifiRssi` | Nombre incompatible |
| Uptime | Milisegundos | Segundos | Unidad incompatible |
| Envelope | Rico, con metadata | Simplificado | No debe descartarse sin ADR |

El JSON actual coincide parcialmente con el contrato del bridge y es mas rico que el JSON objetivo. La recomendacion no es simplificarlo de inmediato, sino:

1. Mantener el envelope actual del firmware durante la estabilizacion.
2. Definir `esp32_01` o `maximo_node_01` como identificador canonico.
3. Normalizar `source`, RSSI, uptime y `firmwareVersion` en el bridge.
4. Registrar `receivedAt` en servidor.
5. Agregar timestamp del dispositivo solo si existe estrategia de reloj/NTP y se conserva su procedencia.
6. Versionar cualquier cambio como contrato compatible.

Existe ademas una inconsistencia interna: para eventos, el bridge intenta leer `metadata.signalStrength`, pero el firmware envia RSSI en `payload.rssi`.

## 7. Backend Event Ingestion Analysis

### Endpoints actuales

| Capa | Endpoint | Estado |
|---|---|---|
| Firmware -> bridge | `POST /api/v1/bridge/esp32/events` | Activo en firmware |
| Heartbeat alternativo del bridge | `POST /api/v1/bridge/esp32/heartbeat` | Existe, firmware no lo usa |
| Bridge -> event-service | `POST /api/v1/events` | Implementado |
| Consulta general | `GET /api/v1/events` | Requiere filtros soportados |
| Consulta por ID | `GET /api/v1/events/{eventId}` | Implementado |
| Eventos recientes globales | `GET /api/v1/events/latest` | No existe |

### Validaciones del bridge

El bridge valida:

- Credencial configurada del dispositivo.
- `X-Device-Id`.
- Coincidencia entre header y `payload.deviceId`.
- `schemaVersion` igual a `1.0`.
- Formato y longitud basica de `eventId`, `deviceId`, `eventType`, `source`.
- `payload` no nulo.

No valida completamente:

- Registro del dispositivo en `devices`.
- Catalogo permitido de `eventType`.
- Lista permitida de `source`.
- Antiguedad o desviacion de timestamp.
- Esquema de payload por tipo de evento.
- Tamano maximo explicito del payload.
- Version semantica de firmware.
- `correlationId`.

### Validaciones de event-service

`event-service` valida:

- `deviceId` no vacio y con patron basico.
- `eventType` no vacio y con patron `dominio.accion`.
- `payload` no nulo.
- Idempotencia basica por `eventId`.

Brechas:

- No comprueba el dispositivo antes de persistir.
- No valida `source`.
- No valida timestamp.
- No valida schema por `eventType`.
- No limita explicitamente payload/metadata.
- Un `eventId` repetido con igual `deviceId` y `eventType` se acepta aunque payload o metadata sean diferentes.
- `source` y `deviceType` llegan en el DTO, pero la entidad `events` no los persiste como columnas.
- Los endpoints de eventos estan permitidos sin autenticacion en la configuracion actual del servicio.

### Persistencia

La entidad JPA persiste en `events`. La operacion devuelve HTTP 201 desde `event-service`. Sin embargo, el bridge siempre responde HTTP 200, incluso cuando el evento fue creado correctamente.

Modelo esperado para la capa publica:

```http
HTTP/1.1 201 Created
```

```json
{
  "eventId": "evt_123",
  "deviceId": "maximo_node_01",
  "eventType": "user.attention_started",
  "status": "CREATED",
  "receivedAt": "2026-06-13T10:00:00Z"
}
```

Validacion:

```http
HTTP/1.1 400 Bad Request
```

```json
{
  "timestamp": "2026-06-13T10:00:00Z",
  "status": 400,
  "error": "BAD_REQUEST",
  "message": "Invalid deviceId",
  "path": "/api/v1/events",
  "correlationId": "..."
}
```

Dispositivo desconocido:

```http
HTTP/1.1 422 Unprocessable Entity
```

```json
{
  "timestamp": "2026-06-13T10:00:00Z",
  "status": 422,
  "error": "UNKNOWN_DEVICE",
  "message": "Device is not registered",
  "path": "/api/v1/events",
  "correlationId": "..."
}
```

Se recomienda HTTP 422 para un identificador bien formado pero no provisionado. HTTP 404 tambien es defendible, pero debe quedar fijado una sola vez en el contrato.

## 8. Device Heartbeat Analysis

El heartbeat tiene tres representaciones distintas y no conectadas:

1. Evento `device.heartbeat` guardable en `events`.
2. Estado en memoria de `ai-gateway`.
3. Campos durables `devices.lastHeartbeat` y `devices.lastSeen`.

El bridge actual actualiza solo su `AtomicReference` y puede reenviar el heartbeat como evento generico. No llama a:

```http
POST /api/v1/devices/{deviceId}/heartbeat
```

El endpoint de `device-service` existe y actualiza `lastHeartbeat`, `lastSeen` y estado cuando encuentra el dispositivo. Si no lo encuentra, `findById(...).ifPresent(...)` no hace nada y el controller devuelve HTTP 200. Eso oculta dispositivos desconocidos.

Consecuencias:

- Reiniciar `ai-gateway` borra el estado operativo.
- Dos replicas del gateway tendrian estados distintos.
- El dashboard no puede confiar en `/bridge/esp32/status`.
- `devices.lastHeartbeat` puede permanecer desactualizado.
- No existe historial especifico de heartbeat; solo el evento generico podria servir como historial.

Recomendacion futura:

- `events` conserva cada heartbeat como evidencia.
- `devices.lastHeartbeat` y `devices.lastSeen` conservan el ultimo estado durable.
- Una transaccion o consumidor idempotente actualiza ambos.
- Un dispositivo desconocido devuelve 422.
- El estado online se calcula con un umbral documentado, no con memoria del gateway.

## 9. Database Persistence Analysis

### Tablas relevantes

| Responsabilidad | Tabla actual | Evaluacion |
|---|---|---|
| Dispositivos MVP | `devices` | Candidata canonica |
| Eventos MVP | `events` | Candidata canonica |
| Ultimo heartbeat | Columnas `devices.lastHeartbeat`, `devices.lastSeen` | Existen, no estan conectadas al bridge |
| Historial heartbeat | `events` con `eventType=device.heartbeat` | Posible y suficiente para MVP |
| Dispositivos Core | `core_devices` | Duplicada respecto al runtime actual |
| Salud Core | `core_device_health` | No conectada al flujo actual |
| Eventos Core | `core_device_events` | Duplicada y usada por Learning interno |
| Learning | `cle_learning_observations` y otras `cle_*` | Modeladas, Core no desplegado |

El esquema principal define una clave foranea desde `events.deviceId` hacia `devices.deviceId`. Esto protege integridad, pero no sustituye una validacion de negocio. Sin ella, un dispositivo desconocido probablemente produce una excepcion SQL/HTTP 500.

La auditoria conto 88 sentencias `CREATE TABLE` en scripts SQL. Hay superposicion entre `events`, `core_device_events`, `devices`, `core_devices`, salud, learning historico y `cle_*`. No se debe limpiar ni consolidar en esta fase.

### Fuentes canonicas recomendadas para MVP

- Eventos: `events`.
- Dispositivos: `devices`.
- Ultimo heartbeat: `devices.lastHeartbeat`.
- Ultima actividad: `devices.lastSeen`.
- Historial de heartbeat: eventos `device.heartbeat` en `events`.

### Migracion futura requerida

Sin modificar los scripts actuales, una migracion incremental deberia:

- Garantizar indices por `deviceId`, `eventType` y `createdAt`.
- Decidir si `source`, `deviceType`, `firmwareVersion` y `receivedAt` requieren columnas.
- Preservar JSON original o un hash para trazabilidad.
- Definir longitud/tamano maximo.
- Garantizar actualizacion idempotente del heartbeat.
- Evitar crear una cuarta tabla de eventos.
- Documentar la relacion con `core_device_events` y su futura deprecacion o adaptacion.

## 10. Frontend Dashboard Integration Analysis

La aplicacion activa es:

```text
App.tsx
  -> app/CognitariaApp.tsx
  -> modes/admin/AdminMode.tsx
  -> modes/client/ClientMode.tsx
```

### Estado de las vistas

| Vista | Fuente actual |
|---|---|
| Dashboard administrativo | `platformSeed.ts` |
| Metricas administrativas | `platformSeed.ts` |
| Eventos administrativos | `platformSeed.ts` |
| Dispositivos administrativos | `platformSeed.ts` |
| Salud de servicios | `platformSeed.ts` |
| Pilotos | `platformSeed.ts` |
| Dashboard cliente | `platformSeed.ts` |
| Estado del nodo cliente | `platformSeed.ts` |
| Eventos cliente | `platformSeed.ts` |
| Chat y conversaciones | API real con fallback local |

Existe `components/MaximoNodeEventsView.tsx`, que llama `getMaximoNodeEvents()` y llega a `event-service` mediante la herramienta `get_last_events` de `ai-gateway`. Esa pantalla esta montada en `src/admin/AdminDashboard.tsx`, pero dicho dashboard no es el que renderiza el `App.tsx` actual.

Por tanto:

- Si existe vista visual de eventos.
- La vista activa usa semilla.
- Existe capacidad de consulta real aislada.
- Dashboard, dispositivos y metricas siguen siendo demostrativos.

### Endpoints reales y faltantes

Chat consume:

- `POST /api/v1/ai/chat`.
- `/api/v1/conversations`.
- `/api/v1/conversations/{id}`.
- `/api/v1/conversations/{id}/messages`.

El dashboard necesita:

- `GET /api/v1/events/latest?limit=...`.
- `GET /api/v1/devices/{deviceId}/health` o un resumen equivalente.
- `GET /api/v1/devices` con estado durable.
- Un endpoint agregado de metricas o consultas claramente definidas.
- Health agregado que represente estados HTTP correctamente.

La consulta actual por dispositivo puede reutilizar:

```http
GET /api/v1/events?deviceId=esp32_01&page=0&size=8&sort=createdAt,desc
```

Pero falta un contrato directo y estable para eventos recientes globales. El frontend futuro debe tener estados de loading, vacio, error y reintento, sin sustituir fallos por datos semilla en una demo tecnica.

## 11. Learning Engine Integration Readiness

`cognitaria-core-service` contiene:

- APIs bajo `/api/v1/learning/**`.
- Modelo de observaciones, patrones, insights, decisiones y recomendaciones.
- Migraciones `cle_*`.
- Reglas de aprobacion humana.

Sin embargo:

- Core no aparece en los Compose auditados.
- No esta probado como parte del runtime actual.
- Su integracion de eventos usa repositorios de Core y `core_device_events`.
- No consume la tabla canonica `events`.
- No existe transporte desde `event-service`.
- Los eventos del ESP32 no crean hoy `LearningObservation`.

El contrato faltante debe definir como una observacion referencia de forma idempotente:

- `sourceType=IOT_EVENT`.
- `sourceId=eventId`.
- Servicio de origen.
- Fecha de recepcion.
- Evidencia original.
- Version de esquema.
- Estado inicial pendiente de revision cuando corresponda.

Flujo futuro:

```text
Evento persistido en events
  -> adaptador o consumidor controlado
  -> LearningObservation
  -> PatternCandidate si existe repeticion suficiente
  -> Insight si la evidencia es validada
  -> RecommendationCandidate
  -> revision humana
```

Ninguna recomendacion debe ejecutar automatizaciones automaticamente.

Para el MVP inicial no se debe conectar Learning. Primero debe estabilizarse la fuente `events`, su idempotencia, taxonomia y calidad.

## 12. Automation Integration Risk

`event-service` usa `ApplicationEventPublisher` para publicar `EventCreatedEvent`. `automation-service` declara un `@EventListener` que intenta reconocer esa clase.

Esto no funciona entre procesos porque:

- Spring Events usa memoria del mismo `ApplicationContext`.
- No serializa ni transmite mensajes por red.
- Cada contenedor/JVM tiene su propio contexto.
- Reinicios pierden eventos.
- No existe confirmacion, reintento, offset ni dead-letter queue.
- `automation-service` tampoco debe acoplarse a una clase interna de `event-service`.

Alternativas por fase:

### MVP simple

- Polling paginado sobre una API de eventos con cursor.
- REST interno controlado despues del commit de DB.
- Job programado e idempotente.
- Outbox simple en MySQL.

### Escalabilidad futura

- Outbox transaccional.
- Message broker.
- RabbitMQ para enrutamiento operativo.
- Kafka para alto volumen, replay y analitica.
- MQTT para transporte IoT cuando los requisitos lo justifiquen.
- Event bus real con contratos versionados.

No se debe conectar Automation en esta fase.

## 13. Error Handling and HTTP Status Risks

Riesgos confirmados:

- El bridge devuelve HTTP 200 tanto si `event-service` persiste como si falla.
- En fallo downstream puede responder `{ "accepted": false, "mode": "bridge-only" }` con HTTP 200.
- `GET /api/v1/ai/devices` captura excepciones y devuelve `mode=failed` con HTTP 200.
- El estado agregado de servicios devuelve contenido degradado bajo HTTP 200.
- El bridge devuelve HTTP 200 en creacion, aunque el servicio interno devuelve 201.
- No se observo un modelo uniforme de error con `correlationId` en event/device.
- Un dispositivo inexistente puede causar 500 por clave foranea.
- El heartbeat de un dispositivo inexistente es ignorado y devuelve 200.

HTTP 200 con error semantico rompe:

- Reintentos del firmware.
- Alertas y health checks.
- Monitoreo.
- Pruebas automatizadas.
- Experiencia del dashboard.
- Evidencia de una demo.

Modelo esperado:

- 201: evento creado.
- 200: consulta o actualizacion idempotente exitosa.
- 400: JSON o campos invalidos.
- 401: credencial de dispositivo ausente o invalida.
- 403: credencial valida sin permiso.
- 409: conflicto de idempotencia.
- 413: payload demasiado grande.
- 422: dispositivo no provisionado o evento semanticamente invalido.
- 502/503: dependencia downstream no disponible.
- 500: error interno no clasificado.

Nunca debe presentarse un fallo downstream como una operacion exitosa.

## 14. Security Risks

### Riesgos actuales

- `deviceId` viaja declarado por el cliente y requiere autenticacion consistente.
- El bridge usa una unica identidad/clave configurada, no un registro escalable por dispositivo.
- Los endpoints directos de eventos y dispositivos estan ampliamente permitidos.
- No hay firma criptografica del cuerpo ni proteccion de replay mas alla del `eventId`.
- `X-User-Id` permite suplantacion de usuario.
- `/api/v1/bridge/esp32/simulate` no aplica la autenticacion del flujo fisico.
- Payload y metadata no tienen esquema estricto por tipo.
- No existe limite de payload claramente aplicado en DTO.
- Logs de respuestas downstream podrian exponer datos operativos.
- El codigo de audio inactivo conserva una superficie de privacidad innecesaria.
- No existe control durable de provisionamiento/origen del dispositivo.
- El endpoint directo de `event-service` puede eludir el bridge.

### Baseline realista para el siguiente ciclo

- Registrar y validar `deviceId`.
- Usar clave/token individual por dispositivo.
- Almacenar solo hash o secreto cifrado, nunca texto claro.
- Mantener el ESP32 sin audio.
- No imprimir claves, tokens, contrasenas ni payloads sensibles.
- Restringir tipos y esquemas de payload.
- Aplicar limite de tamano.
- Mantener idempotencia por `eventId` y detectar contenido conflictivo.
- Crear `correlationId` en entrada y propagarlo.
- Proteger o eliminar `/simulate` fuera de local/test.
- No confiar en `X-User-Id`; reemplazarlo posteriormente por identidad JWT.
- Evitar exposicion publica directa de servicios internos.

## 15. Manual Test Plan

Estas pruebas deben ejecutarse solo despues de completar la preparacion Git/build y disponer de un entorno estable:

1. Compilar el firmware con las variables requeridas.
2. Subir el firmware al ESP32.
3. Abrir monitor serial y verificar version `0.4.0-attention`.
4. Confirmar conexion WiFi sin imprimir secretos.
5. Confirmar envio inicial de `device.heartbeat`.
6. Presionar el boton fisico.
7. Capturar el JSON de `user.attention_started`.
8. Confirmar HTTP 201 o respuesta publica equivalente definida.
9. Consultar el evento por `eventId`.
10. Verificar la fila en `events`.
11. Verificar `devices.lastHeartbeat` y `devices.lastSeen`.
12. Abrir `jarvis-web` y confirmar el evento real.
13. Confirmar el estado online/offline basado en DB.
14. Detener backend y confirmar reintentos/error visible.
15. Usar `deviceId` desconocido y confirmar HTTP 422.
16. Enviar `eventType` invalido y confirmar HTTP 400.
17. Repetir el mismo `eventId` y confirmar idempotencia.
18. Repetir el mismo `eventId` con otro payload y confirmar HTTP 409.
19. Reiniciar `ai-gateway` y comprobar que el estado durable se conserva.
20. Verificar que ninguna accion de Learning o Automation se ejecute automaticamente.

Evidencias a conservar:

- Hash/commit probado.
- Version del firmware.
- Comando de compilacion.
- Captura serial sin secretos.
- Request/response con `correlationId`.
- Consulta SQL sanitizada.
- Captura del dashboard.
- Resultado esperado y real por prueba.

## 16. Automated Test Plan

### Backend

- Acepta evento valido y devuelve 201.
- Rechaza `deviceId` vacio.
- Rechaza `deviceId` no registrado con 422.
- Rechaza `eventType` invalido.
- Rechaza `source` no permitido.
- Rechaza timestamp fuera de tolerancia cuando aplique.
- Rechaza payload superior al limite.
- Guarda evento durable.
- Persiste `source` y procedencia requerida.
- Reintento con mismo evento es idempotente.
- Conflicto de `eventId` y contenido devuelve 409.
- Heartbeat actualiza `lastHeartbeat` y `lastSeen`.
- Fallo downstream no devuelve 200.
- Lista eventos recientes.
- Filtra y ordena por `deviceId`.
- Propaga `correlationId`.

### Frontend

- Dashboard consume API real.
- Muestra loading.
- Muestra lista vacia.
- Muestra error sin sustituirlo por semilla.
- Lista eventos recientes.
- Muestra estado durable del dispositivo.
- Refresca datos sin duplicarlos.
- Chat no autoriza identidad solo por `X-User-Id` cuando se implemente JWT.

### Firmware

- Compila con PlatformIO reproducible.
- Construye JSON conforme al contrato.
- Mantiene `eventId` en reintentos.
- No imprime contrasenas ni API keys.
- Maneja reconexion WiFi.
- Maneja debounce del boton.
- Envia heartbeat en el intervalo configurado.
- No activa audio.

### E2E

- Evento simulado/autenticado -> backend -> `events` -> frontend.
- Heartbeat -> `events` y `devices` -> dashboard.
- Backend caido -> error/reintento sin falso exito.
- Dispositivo desconocido -> rechazo controlado.
- Reinicio del bridge -> estado recuperado desde persistencia.

## 17. MVP Gap List

### P0: bloquean la demostracion completa

1. Repositorio sin linea base versionada y sin remote configurado.
2. Ausencia de Maven Wrapper y builds reproducibles.
3. `cognitaria-core-service` fuera de Compose, mientras documentos y frontend referencian capacidades suyas.
4. Heartbeat del bridge solo en memoria.
5. Bridge devuelve HTTP 200 ante fallo downstream.
6. Dispositivo desconocido no tiene respuesta de negocio uniforme.
7. Dashboard activo usa datos semilla.
8. Falta endpoint estable de eventos recientes.
9. Falta estado de dispositivo consumido desde persistencia.
10. Identidad de usuario basada en `X-User-Id`.
11. Endpoints internos de eventos/dispositivos demasiado abiertos.
12. Health checks parciales y semantica HTTP engañosa.

### P1: calidad y evolucion

- Taxonomia no alineada para `source`.
- Ausencia de timestamp de dispositivo/procedencia temporal.
- `source` y `deviceType` no persistidos en `events`.
- Idempotencia no compara contenido completo.
- Sin cola durable en ESP32.
- Sin contrato de transporte hacia Learning.
- Sin transporte real hacia Automation.
- Duplicacion de tablas y modelos.
- Compose raiz y Compose de `deployment/` divergen.
- Configuraciones locales/hardcodeadas pendientes de normalizacion por ambiente.

## 18. Recommended Implementation Plan

No ejecutar todavia. El orden obligatorio es:

1. **Revisar `.gitignore`.** Confirmar exclusiones de `.env`, secretos, binarios, `.pio`, `target`, `node_modules`, logs y herramientas locales. Corregir solo mediante una HU separada si hace falta.
2. **Agregar Maven Wrapper.** Hacer reproducible el build del multi-modulo sin depender de una instalacion global.
3. **Validar builds.** Compilar backend, `jarvis-web` y firmware; registrar fallos existentes sin mezclar correcciones.
4. **Crear commit base.** Versionar conscientemente el estado conocido y excluir basura/secretos.
5. **Configurar remote.** Definir el repositorio oficial y verificar acceso sin publicar secretos.
6. **Abrir rama.** Crear una rama especifica para contratos P0 del flujo IoT.
7. **Implementar heartbeat durable.** Conectar heartbeat autenticado con `devices.lastHeartbeat` y `lastSeen`, con 422 para dispositivo desconocido.
8. **Estabilizar ingestion de eventos.** Validaciones, idempotencia fuerte, limites, errores uniformes, 201 y propagacion de `correlationId`.
9. **Crear eventos recientes para dashboard.** Agregar consulta global y por dispositivo con orden/paginacion definidos.
10. **Conectar `jarvis-web` a datos reales.** Sustituir semillas solo en eventos, dispositivos y estado; mantener estados de error visibles.
11. **Preparar `LearningObservation`.** Definir contrato idempotente desde evento persistido, sin activar recomendaciones automaticas.
12. **Crear prueba E2E.** Boton/evento simulado -> bridge -> DB -> dashboard, incluyendo heartbeat y escenarios de error.

Cada paso debe tener una HU independiente, pruebas y commit convencional. No se debe mezclar limpieza de las 88 tablas con la estabilizacion P0.

## 19. Files That Should Be Modified Later

Archivos candidatos, sujetos a una rama segura y Definition of Ready:

### Firmware

- `esp32/firmware/src/main.cpp`.
- `esp32/firmware/platformio.ini`.
- Documentacion/configuracion reproducible de PlatformIO.

### Bridge / ai-gateway

- `backend/ai-gateway/src/main/java/com/jarvis/aigateway/controller/Esp32BridgeController.java`.
- `backend/ai-gateway/src/main/java/com/jarvis/aigateway/bridge/Esp32BridgeService.java`.
- `backend/ai-gateway/src/main/java/com/jarvis/aigateway/bridge/Esp32EventRequest.java`.
- `backend/ai-gateway/src/main/java/com/jarvis/aigateway/security/DeviceApiKeyValidator.java`.
- `backend/ai-gateway/src/main/java/com/jarvis/aigateway/service/BackendHttpClient.java`.
- Configuracion por ambiente y pruebas del bridge.

### Event service

- Controller, service, validator, DTO, entidad y repositorio de eventos.
- `GlobalExceptionHandler` o equivalente del modulo.
- Pruebas unitarias, integracion y contrato.

### Device service

- Controller y servicio de heartbeat.
- Validacion de dispositivo desconocido.
- Seguridad de endpoints.
- Pruebas de persistencia y estado.

### Base de datos

- Una migracion incremental nueva en `deployment/mysql/init` o la herramienta de migracion adoptada.
- No editar destructivamente migraciones ya aplicadas.

### Frontend

- `frontend/jarvis-web/src/modes/admin/AdminMode.tsx`.
- `frontend/jarvis-web/src/modes/client/ClientMode.tsx`.
- Cliente API y hooks dedicados a eventos/dispositivos.
- Componentes de loading, error y estado durable.
- Pruebas de UI e integracion.

### Operacion

- `docker-compose.yml`.
- `deployment/docker-compose.yml` solo despues de decidir cual es canonico.
- Health checks y variables de ambiente.
- Pipeline CI.

### Learning futuro

- Adaptador de entrada en `backend/cognitaria-core-service`.
- Contrato de `LearningObservation`.
- Outbox, cursor o transporte seleccionado.

## 20. Files That Must Not Be Modified Yet

Durante esta fase no deben modificarse:

- `esp32/firmware/**`.
- `backend/event-service/**`.
- `backend/device-service/**`.
- `backend/ai-gateway/**`.
- `backend/cognitaria-core-service/**`.
- `backend/automation-service/**`.
- `frontend/jarvis-web/**`.
- `docker-compose.yml`.
- `deployment/docker-compose.yml`.
- `deployment/mysql/init/**`.
- Contratos existentes en `docs/technical/**`.
- Arquitectura existente en `docs/architecture/**`.
- Dependencias Maven, npm o PlatformIO.
- Autenticacion o autorizacion.
- Estructura de carpetas.
- Tablas existentes.

El unico artefacto autorizado en esta auditoria es `docs/iot/ESP32_TO_PLATFORM_FLOW_AUDIT.md`.

## 21. Final CTO Recommendation

Cognitaria ya tiene las piezas basicas para demostrar un evento fisico persistido, pero no debe presentarse todavia como un flujo empresarial completo. El mayor riesgo no es la falta de tecnologia; es la diferencia entre capacidades presentes en archivos y capacidades realmente conectadas en runtime.

La decision correcta para el MVP es conservar el firmware minimo y el bridge temporal, declarar `events` y `devices` como fuentes canonicas, hacer durable el heartbeat, corregir la semantica HTTP y conectar el dashboard activo a APIs reales. No se debe introducir un broker, limpiar todas las tablas, desplegar Learning ni conectar Automation antes de cerrar ese recorrido.

El siguiente paso no es implementar. Es:

1. Revisar `.gitignore`.
2. Agregar Maven Wrapper.
3. Validar builds.
4. Crear commit base.
5. Configurar remote.
6. Abrir rama de implementacion.
7. Solo entonces implementar los contratos P0 del flujo ESP32 -> backend -> DB -> frontend.


# Arquitectura Conectada de Cognitaria Systems / Maximo Core

**Fecha de referencia:** 13 de junio de 2026  
**Estado del documento:** propuesta arquitectonica basada en evidencia del repositorio  
**Fuente principal:** `docs/technical/FULL_PROJECT_INTEGRATION_AUDIT.md`  
**Alcance:** arquitectura conectada AS-IS, objetivo MVP y evolucion escalable  
**Restriccion de esta fase:** documentacion solamente. No se modifica codigo, Compose, firmware, base de datos ni seguridad.

---

## 0. Criterio de lectura y clasificacion

Este documento no describe una plataforma ideal ya construida. Separa explicitamente seis estados:

| Estado | Significado |
|---|---|
| Actual real | Existe, participa en el runtime o tiene un flujo funcional comprobable. |
| Parcialmente conectado | Existe codigo funcional, pero el flujo termina en memoria, fallback, datos semilla o una integracion incompleta. |
| Desconectado | Existe implementacion, pero no participa en el runtime Compose o no puede comunicarse por el mecanismo actual. |
| Legacy/mock | Existe para compatibilidad, demostracion o pruebas, pero no pertenece al runtime objetivo. |
| Objetivo MVP | Cambio minimo necesario para entregar un producto conectado, reproducible y verificable. |
| Objetivo escalable | Evolucion posterior, condicionada a carga, clientes, tenants y operacion real. |

Las afirmaciones AS-IS son hechos detectados en el repositorio o limites observados durante la auditoria. Las propuestas TO-BE son decisiones recomendadas; no deben interpretarse como implementadas.

---

## 1. Resumen ejecutivo del estado real

Cognitaria Systems / Maximo Core todavia no es un sistema completamente integrado. El runtime funcional identificable al 13 de junio de 2026 se concentra en:

```text
jarvis-web
    +
ai-gateway
    +
MySQL
    +
event-service / device-service
    +
ESP32 firmware 0.4.0-attention
```

La conexion funcional mas completa es el chat:

```text
jarvis-web -> ai-gateway -> MySQL
```

Las conversaciones se persisten con idempotencia y auditoria basica de ejecuciones del agente. Sin embargo, no existe autenticacion real: el frontend determina `X-User-Id`, y el backend acepta ese valor como identidad. Ese mecanismo es util para desarrollo, pero es inseguro e invalido para produccion.

Los tableros, pilotos, servicios, dispositivos, automatizaciones y metricas de `jarvis-web` consumen principalmente datos semilla. Por tanto, la interfaz presenta una plataforma mas integrada que el runtime real.

El ESP32 compila y emite:

- `device.heartbeat`
- `user.attention_started`

El bridge del `ai-gateway` recibe esos contratos. Los eventos genericos pueden llegar a `event-service`, pero el heartbeat mostrado por el bridge se mantiene en memoria y no constituye estado durable ni fuente canonica.

`cognitaria-core-service` contiene capacidades relevantes de negocio, dispositivos, eventos, conocimiento y learning, pero esta fuera de ambos Docker Compose. `automation-service` intenta escuchar Spring Events publicados por `event-service`; esto no funciona entre procesos separados y ademas introduce una referencia Java a una clase cuya dependencia no esta declarada. `ai-service` es legacy/mock y debe salir progresivamente del runtime.

La base de datos contiene 88 tablas definidas entre varios modelos: legacy, core, enterprise, feature store, chat y learning. Hay duplicaciones de entidades criticas, especialmente dispositivos, eventos y aprendizaje. No debe iniciarse una consolidacion destructiva antes de determinar uso, volumen, relaciones y datos existentes.

La prioridad no es crear mas servicios. La prioridad es hacer reproducible, seguro y observable el flujo que ya existe:

1. versionar el repositorio;
2. reconstruir el backend;
3. ejecutar un Compose unico;
4. establecer identidad real;
5. definir autoridad sobre eventos y dispositivos;
6. persistir heartbeat;
7. conectar el dashboard a datos reales;
8. integrar Core sin duplicar dominios;
9. probar el recorrido completo.

---

## 2. Arquitectura actual real AS-IS

### 2.1 Inventario por estado

| Componente | Estado | Evidencia y limite actual |
|---|---|---|
| `frontend/jarvis-web` | Actual real y parcial | Compila. El chat usa API real; la mayoria de vistas operativas usa `platformSeed.ts`. |
| `backend/ai-gateway` | Actual real | Orquesta chat, persistencia de conversaciones, bridge ESP32 y acceso a proveedor IA. Todavia confia en `X-User-Id`. |
| MySQL | Actual real | Persiste chat, eventos, dispositivos y otros modelos cuando sus servicios se ejecutan. Tiene 88 tablas definidas con solapamientos. |
| `backend/event-service` | Actual real, parcialmente conectado | Recibe y persiste eventos con idempotencia por `eventId`. Publica Spring Events solo dentro de su proceso. |
| `backend/device-service` | Actual real, parcialmente conectado | CRUD de dispositivos y endpoint de heartbeat. No es todavia el destino durable del heartbeat del bridge ESP32. |
| `esp32/firmware` 0.4.0-attention | Actual real | Compila y envia heartbeat y atencion iniciada por HTTP/JSON al bridge. |
| `backend/cognitaria-core-service` | Desconectado del runtime | Implementa negocio, eventos, dispositivos, conocimiento y learning; ningun Compose lo despliega. |
| `backend/automation-service` | Desconectado incorrectamente | Su escucha de Spring Events no cruza procesos. Tiene una dependencia Java no declarada. |
| `backend/ai-service` | Legacy/mock | Duplica o simula capacidades que deben concentrarse en `ai-gateway`. |
| Dashboard, pilotos, servicios, dispositivos y metricas | Parcial/semilla | La navegacion existe, pero los datos provienen principalmente de semilla local. |
| `user-service` | Placeholder/desconectado | No aporta autenticacion real al runtime. |
| `context/` | Desactualizado | Es consumido por IA y puede producir conclusiones tecnicamente falsas. |
| Docker Compose raiz | Parcial | Es el mas cercano al runtime actual, pero no incluye frontend, Core ni identidad. |
| Docker Compose de `deployment/` | Divergente/roto | Incluye otra topologia y referencia un `nginx.conf` inexistente. |

### 2.2 Frontend `jarvis-web`

Estado real:

- La aplicacion activa se organiza en `App`, `CognitariaApp`, `AppShell`, `AdminMode` y `ClientMode`.
- El chat crea y recupera conversaciones mediante `ai-gateway`.
- Existe fallback a un endpoint de chat anterior y, finalmente, respuesta local.
- La mayor parte del dashboard, pilotos, nodos, eventos, automatizaciones y metricas se alimenta desde `src/shared/services/platformSeed.ts`.
- Existe codigo frontend anterior para consumir Core, pero no esta conectado al arbol de render actual.

Consecuencia:

El frontend es visualmente mas completo que la integracion. No puede considerarse prueba de que dispositivos, eventos, pilotos o metricas esten conectados.

### 2.3 `ai-gateway`

Estado real:

- Es la entrada correcta para IA.
- Persiste conversaciones y mensajes en MySQL.
- Implementa idempotencia para mensajes.
- Registra ejecuciones y llamadas de herramientas del agente.
- Expone bridge HTTP para ESP32.
- Consulta o invoca servicios backend mediante clientes HTTP.
- Acepta `X-User-Id` proporcionado por el navegador.
- Mantiene estado reciente del ESP32 en memoria.

Tablas relacionadas:

- `chat_conversations`
- `chat_messages`
- `chat_feedback`
- `agent_runs`
- `agent_tool_calls`

### 2.4 `event-service`

Estado real:

- Expone `POST /api/v1/events`.
- Persiste eventos en `events`.
- Soporta consulta por dispositivo o por tipo/rango temporal.
- Implementa idempotencia por `eventId` y detecta conflictos de repeticion.
- Publica `EventCreatedEvent` con `ApplicationEventPublisher`.

Limite:

`ApplicationEventPublisher` solo comunica componentes dentro de la misma JVM. No entrega eventos a `automation-service` cuando ambos se ejecutan como procesos o contenedores diferentes.

### 2.5 `device-service`

Estado real:

- Expone CRUD de dispositivos.
- Expone estado, salud, actividad y heartbeat.
- Persiste en `devices`.
- Calcula online/offline segun antiguedad del heartbeat.
- Varias operaciones usan un usuario fijo de desarrollo.

Limite:

Aunque existe `POST /api/v1/devices/{deviceId}/heartbeat`, el bridge actual no establece de forma completa este servicio como destino durable de cada heartbeat del ESP32.

### 2.6 ESP32 firmware 0.4.0-attention

Estado real:

- Compila.
- Usa HTTP/JSON.
- Envia `device.heartbeat`.
- Envia `user.attention_started`.
- Usa autenticacion de dispositivo por encabezados configurados en el bridge.
- Conserva declaraciones y funciones de audio que no se inicializan en el flujo activo.

Limites:

- No debe ejecutar logica de IA.
- No debe convertirse en fuente de decisiones de negocio.
- El codigo de audio inactivo aumenta superficie de mantenimiento y riesgo de privacidad si se activa sin una decision explicita.

### 2.7 `cognitaria-core-service`

Estado real:

- Contiene negocio, pilotos, validacion, conocimiento y un learning engine persistido.
- Tambien contiene modelos y endpoints de dispositivos y eventos.
- Usa tablas `core_*` y `cle_*`.
- No esta en el runtime de ningun Compose.

Riesgo:

Si se integra sin fronteras, puede duplicar `event-service` y `device-service` y convertirse en un monolito que absorba dominios sin autoridad clara.

### 2.8 `automation-service`

Estado real:

- Tiene CRUD de reglas.
- Persiste reglas y ejecuciones.
- Puede ser invocado por HTTP desde herramientas del `ai-gateway`.
- Intenta reaccionar a eventos mediante un listener Spring local.

Problemas:

1. El evento Spring de `event-service` no cruza la frontera de proceso.
2. `automation-service` referencia una clase de implementacion de `event-service`.
3. La dependencia Java correspondiente no esta declarada.
4. Aun declarandola, el problema de transporte entre procesos seguiria existiendo.

### 2.9 `ai-service`

Estado real:

- Es un servicio legacy/mock.
- No debe seguir compitiendo con `ai-gateway`.
- Su retiro requiere validar primero referencias, Compose, scripts y clientes.

### 2.10 Identidad

Estado real:

- No existe login productivo.
- No existe emisor JWT confiable.
- Los servicios no determinan de forma segura al usuario.
- El frontend envia `X-User-Id`.
- Algunos controladores usan `userId = 1`.

Conclusion:

No existe aislamiento valido por usuario, rol, organizacion o tenant.

---

## 3. Diagrama textual AS-IS

```text
                                    RUNTIME ACTUAL REAL

                         +-----------------------------+
                         |        jarvis-web           |
                         |                             |
                         | Chat: API real              |
                         | Dashboard: semilla/mock     |
                         | Pilotos: semilla/mock       |
                         | Dispositivos: semilla/mock  |
                         | Metricas: semilla/mock      |
                         +--------------+--------------+
                                        |
                             X-User-Id controlado
                              por el frontend
                                        |
                                        v
                         +-----------------------------+
                         |         ai-gateway          |
                         | Chat, agentes, bridge ESP32 |
                         +------+-------------+--------+
                                |             |
                       chat real|             |clientes HTTP parciales
                                v             v
                         +------------+   +----------------------+
                         |   MySQL    |   | event/device/auto    |
                         | chat_*     |   | segun disponibilidad |
                         | agent_*    |   +----------------------+
                         +------------+

 +--------------------------+
 | ESP32 0.4.0-attention    |
 | device.heartbeat         |
 | user.attention_started   |
 +------------+-------------+
              |
              | HTTP/JSON + credencial de dispositivo
              v
 +--------------------------+         +--------------------------+
 | ai-gateway ESP32 bridge  |-------->| event-service            |
 | estado heartbeat memoria | evento  | tabla events             |
 +--------------------------+         | idempotencia eventId     |
                                      +-------------+------------+
                                                    |
                                                    | Spring Event local
                                                    X NO cruza proceso
                                                    |
                                      +-------------v------------+
                                      | automation-service       |
                                      | listener no recibe       |
                                      | dependencia no declarada |
                                      +--------------------------+

 +--------------------------+         +--------------------------+
 | device-service           |         | cognitaria-core-service |
 | tabla devices            |         | negocio + device/event  |
 | endpoint heartbeat       |         | knowledge + learning     |
 | no es destino completo   |         | FUERA DE COMPOSE         |
 +--------------------------+         +--------------------------+

 +--------------------------+
 | ai-service               |
 | LEGACY / MOCK            |
 | fuera del objetivo       |
 +--------------------------+
```

Lectura del diagrama:

- El chat si tiene un recorrido persistente.
- El dashboard no demuestra integracion porque usa datos semilla.
- El heartbeat recibido por el bridge no es durable.
- `event-service` y `device-service` existen, pero no forman un flujo unico y completo con el frontend.
- Core tiene capacidades relevantes, pero no participa en el runtime Compose.
- La automatizacion reactiva no funciona entre procesos.
- `ai-service` no pertenece al camino objetivo.

---

## 4. Arquitectura objetivo MVP TO-BE

### 4.1 Principio

El MVP debe conectar lo existente antes de introducir infraestructura distribuida adicional. La arquitectura minima recomendada es:

```text
ESP32 / Maximo Node
        |
        | HTTP/JSON autenticado, contrato 1.0
        v
ai-gateway ESP32 ingress
        |
        +------------------------+
        |                        |
        v                        v
event-service              device-service
fuente de eventos          fuente de dispositivos/heartbeat
        |                        |
        +------------+-----------+
                     |
                     v
                   MySQL
                     |
        +------------+-----------------+
        |                              |
        v                              v
cognitaria-core-service            ai-gateway
negocio + learning MVP             chat + proveedor IA
        |                              |
        +---------------+--------------+
                        |
                        v
                  jarvis-web
              Admin Mode / Client Mode
                 con datos reales
```

La cadena estrategica solicitada se conserva:

```text
Maximo Node -> backend -> MySQL -> jarvis-web -> ai-gateway
            -> Learning Engine -> Admin / Cliente
```

No obstante, MySQL es almacenamiento interno y no una API. `jarvis-web` nunca debe consultar MySQL directamente.

### 4.2 Componentes obligatorios del MVP

| Componente | Funcion en MVP |
|---|---|
| ESP32 / Maximo Node | Emitir heartbeat y eventos de atencion con contrato estable. |
| ESP32 ingress en `ai-gateway` | Validar credencial del dispositivo y adaptar el contrato externo. No ser fuente de estado. |
| `event-service` | Validar, hacer idempotente y persistir todos los eventos canonicos. |
| `device-service` | Registrar dispositivos, credenciales referenciadas, ultimo heartbeat y estado online/offline. |
| MySQL | Persistencia durable unica por dominio, sin acceso directo desde frontend. |
| `jarvis-web` | Mostrar chat, dispositivos, eventos y salud con APIs reales. |
| `ai-gateway` | Unica entrada IA, conversaciones, auditoria del agente y proveedor centralizado. |
| `cognitaria-core-service` | Negocio, pilotos, conocimiento y learning base, sin duplicar escrituras de dispositivos/eventos. |
| Identidad minima | Login, JWT y roles `ADMIN`/`CLIENT`. |
| `automation-service` | Perfil opcional hasta corregir transporte y contrato. |

### 4.3 Decisiones de alcance MVP

1. Mantener HTTP/JSON para ESP32.
2. Mantener MySQL como unico motor de datos del MVP.
3. No introducir Kafka, RabbitMQ ni MQTT como requisito inicial.
4. Usar `device-service` como autoridad de dispositivos y heartbeat.
5. Usar `event-service` como autoridad de eventos.
6. Usar `ai-gateway` como autoridad de conversaciones e integracion IA.
7. Usar el modulo learning de `cognitaria-core-service` como learning canonico temporal.
8. Convertir el `user-service` existente en frontera minima de identidad, sujeto a validacion tecnica del modulo.
9. Integrar Core al Compose solo con fronteras de dominio declaradas.
10. Excluir `ai-service` del runtime objetivo.
11. Conectar primero vistas de dispositivos, eventos y salud; no sustituir todas las semillas en una sola entrega.
12. Ejecutar automatizacion mediante integracion HTTP idempotente temporal; migrar a mensajeria despues del MVP.

### 4.4 Criterios de aceptacion del MVP

- Un ESP32 registrado puede autenticarse.
- `device.heartbeat` queda persistido y actualiza `lastHeartbeat`.
- `user.attention_started` queda persistido una sola vez por `eventId`.
- Un evento repetido con el mismo contenido es idempotente.
- Un evento repetido conflictivo devuelve `409`.
- El dashboard muestra online/offline desde `device-service`.
- El dashboard lista eventos reales desde `event-service`.
- El chat conserva conversaciones despues de reiniciar servicios.
- El usuario del chat deriva del JWT, no de `X-User-Id`.
- `cognitaria-core-service` arranca dentro del Compose y no recibe doble escritura de eventos/dispositivos.
- El backend se reconstruye con Maven Wrapper.
- Existe una prueba E2E automatizada del recorrido ESP32 simulado -> persistencia -> dashboard.

---

## 5. Arquitectura objetivo escalable

La arquitectura escalable debe alcanzarse por evidencia de carga y operacion, no por anticipacion. Su forma recomendada es:

```text
                            +----------------------+
Usuarios / Apps ---------->| API Gateway / BFF    |
                            +----+------------+----+
                                 |            |
                                 v            v
                         Identity Service   ai-gateway
                         OIDC/JWT/tenants    unica entrada IA
                                 |            |
                                 +------+-----+
                                        |
                                        v
ESP32 / Maximo Node -> IoT Ingress -> Event Bus / Outbox
                            |              |
                            |              +---------------------+
                            v                                    |
                      device-service                             v
                      device registry                     event-service
                      device state                        event journal
                            |                                    |
                            +---------------+--------------------+
                                            |
                    +-----------------------+----------------------+
                    |                       |                      |
                    v                       v                      v
              automation-service      learning-service      observability
              rules + executions      canonical learning    audit/metrics
                    |                       |
                    +-----------+-----------+
                                |
                                v
                     cognitaria-core-service
                 negocio, pilotos, conocimiento,
                    coordinacion de casos de uso
                                |
                                v
                         bases por dominio
                   y modelo analitico gobernado
```

### 5.1 Evoluciones posteriores al MVP

- Identidad centralizada con OIDC/OAuth 2.1, rotacion de claves y aislamiento por organizacion.
- BFF o API Gateway para evitar que el navegador conozca toda la topologia interna.
- Event bus real para eventos de dominio entre procesos.
- Patron outbox para publicar despues de confirmar la transaccion.
- Consumidores idempotentes con reintentos y dead-letter queue.
- Eliminacion completa de `ai-service`.
- `ai-gateway` como unico punto de politicas, proveedores, limites, costos y auditoria IA.
- Extraccion de `learning-service` solo cuando tenga ciclo de vida, volumen o equipo independiente.
- Core como coordinador de negocio, no como deposito de todos los modelos.
- Automatizaciones alimentadas por eventos persistidos y auditables.
- `Admin Mode` y `Client Mode` con autorizacion de backend, no solo separacion visual.
- Normalizacion y retiro controlado de modelos duplicados.
- Separacion progresiva de almacenamiento por dominio si escala, manteniendo primero MySQL.
- Perfiles de despliegue `local-demo` y `cloud-demo` derivados de una misma topologia.
- Observabilidad unificada: trace ID, metricas, logs estructurados y auditoria de seguridad.

### 5.2 Condiciones para extraer nuevos servicios

No debe crearse un nuevo microservicio salvo que exista al menos una de estas condiciones:

- necesidad de escalar de forma independiente;
- frontera de datos estable y claramente poseida;
- requisito de seguridad o cumplimiento aislado;
- ciclo de despliegue independiente;
- equipo responsable independiente;
- carga o disponibilidad diferente;
- riesgo operativo que justifique la separacion.

---

## 6. Responsabilidades por capa

### 6.1 Hardware Layer

**Componente:** ESP32 / Maximo Node.

Responsabilidades:

- detectar interaccion fisica;
- emitir `device.heartbeat`;
- emitir `user.attention_started`;
- incluir `eventId`, `deviceId`, version de firmware y timestamp cuando exista reloj valido;
- aplicar reintentos limitados e idempotentes;
- conservar credenciales de dispositivo fuera del codigo versionado;
- exponer solo telemetria necesaria.

No debe:

- ejecutar IA generativa;
- decidir reglas de negocio;
- almacenar datos sensibles innecesarios;
- enviar audio sin consentimiento, contrato de privacidad y caso de uso aprobado;
- ser autoridad del estado online/offline.

Audio:

- El codigo inactivo debe aislarse mediante una bandera de compilacion o modulo separado en una fase posterior.
- No debe eliminarse hasta confirmar que no participa en pruebas ni en hardware previsto.
- No debe activarse hasta definir producto, consentimiento, retencion, cifrado y tratamiento de datos.

### 6.2 Communication Layer

Estado actual:

- HTTP/JSON.
- Contrato ESP32 `schemaVersion = 1.0`.
- Credenciales de dispositivo por encabezados.

MVP:

- Conservar HTTP/JSON.
- Formalizar OpenAPI/JSON Schema.
- Usar TLS fuera del entorno local.
- Definir timeout, reintentos, idempotencia y limites de payload.
- Propagar `eventId` y `traceId`.

Futuro:

- MQTT para telemetria de gran volumen, conectividad intermitente o flotas mayores.
- WebSocket/SSE para actualizacion en vivo del dashboard.
- Event bus para comunicacion backend entre procesos.

MQTT y WebSocket no son requisitos del MVP.

### 6.3 Backend Layer

| Servicio | Responsabilidad objetivo |
|---|---|
| `event-service` | Ingesta, validacion, idempotencia, consulta y persistencia canonica de eventos. |
| `device-service` | Registro, estado, heartbeat, firmware, salud y consulta canonica de dispositivos. |
| `ai-gateway` | Chat, conversaciones, agentes, herramientas, proveedor IA y adaptador de ingreso ESP32. |
| `cognitaria-core-service` | Negocio, pilotos, conocimiento, validacion y learning base; coordinacion sin duplicar autoridad. |
| `automation-service` | Reglas y ejecuciones auditables consumiendo eventos externos reales. |
| `user-service` / identidad | Login, usuarios, roles, tokens y futura organizacion/tenant. |
| Learning futuro | Evolucion del modulo `cle_*` cuando amerite servicio independiente. |

### 6.4 Data Layer

Estado actual:

- MySQL.
- 88 tablas definidas.
- Modelos legacy, core, enterprise, feature store, chat y learning.
- Duplicacion de dispositivos, eventos y observaciones de aprendizaje.

MVP:

- Una tabla y servicio autoritativo por agregado principal.
- Prohibir doble escritura entre `devices` y `core_devices`.
- Prohibir doble escritura entre `events` y `core_device_events`.
- Mantener `chat_*` y `agent_*` bajo `ai-gateway`.
- Mantener `cle_*` como learning canonico temporal.
- Inventariar datos antes de archivar o eliminar.

Futuro:

- Migraciones versionadas.
- Catalogo de datos y propietario por tabla.
- Politicas de retencion.
- Separacion operacional/analitica.
- Eliminacion controlada de modelos duplicados.

### 6.5 Frontend Layer

Estado actual:

- `jarvis-web`.
- Chat real conectado.
- Dashboard y modulos operativos principalmente semilla.

MVP:

- Login real.
- Token manejado por cliente seguro.
- Dispositivos desde `device-service`.
- Eventos desde `event-service`.
- Chat desde `ai-gateway`.
- Pilotos y learning desde Core.
- Estados de carga, vacio, error y reintento.
- `Admin Mode` y `Client Mode` autorizados por roles de backend.

Futuro:

- BFF para contratos orientados a pantalla.
- Actualizacion en vivo.
- Aplicacion cliente separada solo si el producto lo requiere.

### 6.6 AI Layer

Responsabilidad:

- `ai-gateway` es la unica entrada a proveedores IA.
- Centraliza prompts, modelos, limites, herramientas, costos, seguridad y auditoria.
- El frontend no llama directamente a proveedores.
- El ESP32 no llama directamente a proveedores.
- Las herramientas deben ejecutar APIs autorizadas y auditables.
- Una respuesta IA no debe cambiar estado critico sin validacion y autorizacion.

`ai-service` queda fuera del objetivo y debe retirarse tras validar dependencias.

### 6.7 Learning Layer

Estado actual:

- El concepto de learning esta disperso en varios esquemas.
- Core contiene una implementacion persistida y endpoints `api/v1/learning`.
- Tambien existen modelos legacy y feature store.

MVP:

- Declarar el modulo learning de Core y tablas `cle_*` como fuente canonica temporal.
- Alimentarlo con eventos reales, feedback, conversaciones autorizadas, pilotos y metricas.
- Registrar procedencia (`sourceType`, `sourceId`, `originService`).
- Exigir validacion humana para recomendaciones de impacto.
- No entrenar modelos automaticamente con datos no gobernados.

Futuro:

- Extraer `learning-service` si requiere despliegue independiente.
- Separar observaciones, features, datasets, experimentos y modelos.
- Incorporar calidad, lineage, consentimiento y retencion.

### 6.8 DevOps Layer

Estado actual:

- Dos Compose divergentes.
- Referencia a `nginx.conf` inexistente.
- No existe Maven Wrapper.
- Ningun Compose integra frontend + Core + identidad.
- No hay remote Git.
- Docker Engine no estuvo disponible durante la auditoria.

MVP:

- Compose canonico unico.
- Overrides/perfiles, no topologias duplicadas.
- Maven Wrapper.
- Health checks y dependencias por salud.
- Configuracion por variables de entorno.
- Secretos fuera de Git.
- Builds reproducibles.
- Pruebas E2E ejecutables localmente y en CI.

---

## 7. Responsabilidades por servicio

### 7.1 `event-service`

**Responsabilidad actual**

- Crear y consultar eventos.
- Persistir en `events`.
- Aplicar idempotencia por `eventId`.
- Publicar un evento Spring local.

**Responsabilidad objetivo MVP**

- Ser fuente canonica de todos los eventos de dispositivo y dominio operacional.
- Validar que el `deviceId` exista mediante `device-service`.
- Persistir antes de notificar consumidores.
- Entregar contratos de consulta para dashboard y Core.
- Propagar eventos a automatizacion y learning mediante integracion externa.

**Decision recomendada**

Si: `event-service` debe ser la fuente canonica de eventos para el MVP.

No debe:

- escribir `core_device_events`;
- depender de listeners en otra JVM;
- incluir logica de automatizacion;
- incluir logica de IA.

### 7.2 `device-service`

**Responsabilidad actual**

- CRUD de dispositivos.
- Estado, salud, actividad y heartbeat.
- Persistencia en `devices`.

**Responsabilidad objetivo MVP**

- Ser fuente canonica de dispositivos.
- Registrar `lastSeen`, `lastHeartbeat`, firmware y estado.
- Resolver online/offline con una politica documentada.
- Validar que un dispositivo este activo antes de aceptar eventos.
- Exponer consultas reales al dashboard.

**Decision recomendada**

Si: `device-service` debe ser fuente canonica de dispositivos y heartbeat.

El estado en memoria del bridge debe ser diagnostico efimero, no autoridad.

### 7.3 `ai-gateway`

**Responsabilidad actual**

- Chat y orquestacion IA.
- Conversaciones persistentes.
- Idempotencia de mensajes.
- Auditoria basica del agente.
- Bridge ESP32.
- Clientes HTTP hacia backend.

**Responsabilidad objetivo MVP**

- Ser la unica puerta a proveedores IA.
- Mantener propiedad de conversaciones.
- Derivar usuario del JWT.
- Mantener el bridge como adaptador de ingreso, no como base de datos de dispositivos.
- Reenviar heartbeat a `device-service`.
- Reenviar eventos a `event-service`.
- Usar herramientas autorizadas y con auditoria.

**Persistencia**

- `chat_conversations`
- `chat_messages`
- `chat_feedback`
- `agent_runs`
- `agent_tool_calls`

### 7.4 `ai-service`

**Clasificacion:** legacy/mock.

Plan de retiro:

1. localizar todas sus referencias en Compose, clientes, scripts y documentacion;
2. redirigir consumidores validos a `ai-gateway`;
3. excluirlo del Compose MVP;
4. mantenerlo temporalmente archivado y sin despliegue;
5. eliminarlo solo cuando pruebas y busqueda de referencias confirmen cero consumidores.

No debe recibir nuevas funciones.

### 7.5 `automation-service`

**Responsabilidad actual**

- CRUD de reglas.
- Persistencia de ejecuciones.
- Invocacion HTTP desde herramientas IA.
- Listener Spring inoperante entre procesos.

**Por que Spring Events no sirven aqui**

`ApplicationEventPublisher` usa memoria y el contexto de Spring de una JVM. `event-service` y `automation-service` tienen procesos, classpaths y contextos distintos. No existe transporte de red implicito.

**MVP recomendado**

- Definir un contrato HTTP interno idempotente.
- `event-service` persiste el evento.
- Despues del commit, un dispatcher envia el evento a `automation-service`.
- El fallo de automatizacion no revierte el evento original.
- La entrega se reintenta de forma limitada y auditable.
- `automation-service` registra el `eventId` procesado y evita duplicados.

Alternativas MVP, en orden:

1. REST post-commit con reintento y recibo idempotente.
2. Polling por cursor sobre eventos persistidos, si no se acepta una llamada directa.
3. Tabla outbox si el equipo puede agregar una migracion controlada.

Objetivo escalable:

- event bus + outbox + consumidor idempotente + dead-letter queue.

Dependencia Java:

- Eliminar la referencia a `EventService.EventCreatedEvent`.
- Definir un DTO de contrato neutral en `shared` o, preferiblemente, un contrato HTTP/OpenAPI independiente.
- No agregar dependencia a la implementacion interna de `event-service`.

### 7.6 `cognitaria-core-service`

**Responsabilidad actual**

- Negocio.
- Pilotos y validacion.
- Dispositivos y eventos duplicados.
- Conocimiento.
- Learning persistido.

**Riesgo**

Puede competir con `event-service` y `device-service` o absorber toda la plataforma.

**Decision recomendada para MVP**

Integrarlo al Compose como core modular/coordinador con estas fronteras:

- conserva negocio, pilotos, validacion y conocimiento;
- conserva temporalmente el learning `cle_*`;
- consulta dispositivos a `device-service`;
- consulta eventos a `event-service`;
- deja de recibir nuevas escrituras en `core_devices` y `core_device_events`;
- no se divide en nuevos microservicios durante el MVP.

**Decision posterior**

Despues de medir operacion:

- mantener Core modular;
- extraer learning si requiere escala independiente;
- o fusionar servicios pequenos si el costo distribuido supera el beneficio.

No debe convertirse en un monolito desordenado ni en una segunda fuente de verdad.

### 7.7 `jarvis-web`

**Responsabilidad actual**

- Chat real.
- Experiencia Admin/Client.
- Dashboard semilla.

**Responsabilidad objetivo MVP**

- Autenticar al usuario.
- Enviar JWT.
- Consumir conversaciones reales.
- Consumir dispositivos y heartbeat reales.
- Consumir eventos reales.
- Consumir pilotos y learning desde Core.
- Aplicar roles en navegacion y acciones, con validacion final en backend.
- Eliminar `X-User-Id` como identidad.
- Sustituir semillas por APIs por modulo, no mediante un cambio masivo sin pruebas.

### 7.8 ESP32 firmware

**Responsabilidad actual**

- Emitir heartbeat.
- Emitir atencion iniciada.
- Mostrar estado local.
- Comunicarse con bridge HTTP.

**Plan de limpieza sin romper**

1. congelar contrato 1.0 y crear pruebas/simulador;
2. separar configuracion y secretos;
3. confirmar pines y hardware soportado;
4. aislar audio inactivo con bandera de compilacion;
5. retirar codigo de audio solo despues de una decision de producto;
6. conservar los dos eventos actuales durante la estabilizacion;
7. migrar a PlatformIO en una fase especifica, sin mezclarla con cambios de contrato.

---

## 8. Flujos principales actualizados

### 8.1 Flujo 1: ESP32 genera evento

**AS-IS**

```text
ESP32 firmware 0.4.0-attention
    |
    | device.heartbeat / user.attention_started
    v
ai-gateway bridge
    |
    +--> estado diagnostico en memoria
    |
    +--> event-service segun tipo/ruta disponible
              |
              v
        MySQL si la persistencia se completa
              |
              X
        jarvis-web no necesariamente lo consulta
```

**TO-BE MVP**

```text
ESP32 / Maximo Node
    |
    | POST contrato 1.0 autenticado
    v
ai-gateway ESP32 ingress
    |
    +--> event-service valida eventId y deviceId
    |         |
    |         v
    |       events
    |
    +--> device-service actualiza lastSeen/heartbeat
              |
              v
            devices
              |
              v
jarvis-web consulta y muestra evento real
              |
              v
Core Learning registra observacion basica, si aplica
```

Regla:

Un evento se considera aceptado solo cuando `event-service` confirma persistencia. Un heartbeat se considera durable solo cuando `device-service` confirma actualizacion.

### 8.2 Flujo 2: cliente escribe en chat

**AS-IS**

```text
jarvis-web chat
    |
    | X-User-Id controlado por frontend
    v
ai-gateway
    |
    v
MySQL
    |
    +--> conversacion persistida
    +--> idempotencia
    +--> auditoria basica
    |
    v
respuesta al frontend
```

Problema:

El usuario no esta autenticado. Cambiar `X-User-Id` permite actuar como otro usuario.

**TO-BE MVP**

```text
usuario autenticado
    |
    v
jarvis-web envia Bearer JWT
    |
    v
backend valida firma, expiracion y rol
    |
    v
ai-gateway obtiene userId del principal
    |
    v
MySQL guarda conversacion y mensajes
    |
    v
respuesta al frontend
    |
    +--> feedback/observacion de learning autorizada
```

### 8.3 Flujo 3: dashboard, pilotos, dispositivos y metricas

**AS-IS**

```text
jarvis-web -> platformSeed.ts -> datos semilla/mock
```

**TO-BE MVP**

```text
jarvis-web
    |
    +--> device-service -> devices
    +--> event-service  -> events
    +--> Core           -> pilotos/negocio/learning
    +--> ai-gateway     -> conversaciones/agente
    |
    v
vistas con carga, error, vacio y datos reales
```

La semilla puede mantenerse solo como fixture de desarrollo o Storybook, nunca como fallback silencioso en runtime productivo.

### 8.4 Flujo 4: heartbeat del dispositivo

**AS-IS**

```text
ESP32 -> ai-gateway bridge -> estado en memoria
```

Existe un endpoint de heartbeat en `device-service`, pero no es todavia la autoridad integrada del flujo.

**TO-BE MVP**

```text
ESP32
    |
    v
ai-gateway bridge autentica dispositivo
    |
    v
device-service registra lastHeartbeat, lastSeen, firmware, RSSI
    |
    v
MySQL tabla devices
    |
    v
dashboard calcula/muestra online, stale u offline
    |
    v
Learning registra fallos repetidos como observacion
```

Politica inicial recomendada:

- `online`: heartbeat menor o igual al umbral configurado;
- `stale`: supera el umbral, pero no el limite offline;
- `offline`: supera el limite offline;
- los umbrales deben configurarse, no codificarse en frontend.

### 8.5 Flujo 5: automatizacion

**AS-IS**

```text
event-service
    |
    | ApplicationEventPublisher local
    X
automation-service en otro proceso no recibe
```

**TO-BE MVP**

```text
event-service persiste evento
    |
    | despues del commit
    v
POST interno idempotente a automation-service
    |
    v
automation-service evalua reglas habilitadas
    |
    +--> registra rule_execution
    +--> registra resultado/error
    +--> no ejecuta acciones peligrosas sin permiso
```

**TO-BE escalable**

```text
event-service -> outbox -> event bus -> automation-service
                                      -> learning-service
                                      -> notificaciones
                                      -> analitica
```

---

## 9. Fuente canonica de datos

### 9.1 Propiedad recomendada

| Dominio | Servicio canonico MVP | Tablas canonicas MVP | Regla |
|---|---|---|---|
| Dispositivos | `device-service` | `devices` | Toda alta, estado y heartbeat se escribe aqui. |
| Eventos | `event-service` | `events` | Todo evento durable tiene `eventId` unico. |
| Conversaciones | `ai-gateway` | `chat_conversations`, `chat_messages`, `chat_feedback` | El usuario deriva del JWT. |
| Ejecucion del agente | `ai-gateway` | `agent_runs`, `agent_tool_calls` | Auditoria de prompts/herramientas segun politica. |
| Learning | Modulo learning de Core | `cle_*` | Fuente temporal hasta justificar `learning-service`. |
| Identidad | `user-service` como identity MVP | `users` y modelo de tokens/refresh validado | Password hash, roles y futura organizacion. |
| Pilotos/negocio | `cognitaria-core-service` | `core_*` de negocio | Core no posee dispositivos/eventos operativos. |
| Automatizaciones | `automation-service` | `automation_rules`, `rule_executions` | Ejecucion idempotente y auditable. |

### 9.2 Tratamiento de las 88 tablas

No se debe borrar ninguna tabla en esta fase.

| Accion | Alcance |
|---|---|
| Conservar | `devices`, `events`, `chat_*`, `agent_*`, `automation_rules`, `rule_executions`, `cle_*` y tablas `core_*` de negocio validadas. |
| Migrar | Registros validos de `core_devices` hacia `devices`; `core_device_events` hacia `events`; learning legacy hacia `cle_*` cuando exista equivalencia. |
| Archivar | Scripts/modelos legacy, enterprise o feature store que no participen en el MVP, preservando trazabilidad y fecha. |
| Eliminar despues de validacion | Tablas duplicadas vacias o migradas, `ai-service` y codigo sin consumidores, siempre con backup, pruebas y ADR. |

### 9.3 Proceso de consolidacion

1. Crear catalogo de las 88 tablas.
2. Asignar propietario de servicio.
3. Medir filas, claves, relaciones y ultima escritura.
4. Clasificar cada tabla: activa, duplicada, legacy, futura o desconocida.
5. Congelar nuevas escrituras en duplicados.
6. Definir mapeo de migracion.
7. Ejecutar migracion en entorno de prueba.
8. Comparar conteos y muestras.
9. Mantener periodo de solo lectura.
10. Archivar.
11. Eliminar solo mediante migracion reversible y aprobada.

### 9.4 Prohibiciones de integridad

- No dual-write desde Core a `events` y `core_device_events`.
- No dual-write heartbeat en memoria y considerar ambos estados equivalentes.
- No copiar usuarios desde encabezados del frontend.
- No usar tablas feature store como fuente operacional.
- No permitir acceso directo del frontend a MySQL.

---

## 10. Contratos API faltantes

### 10.1 Convenciones comunes propuestas

Todos los contratos nuevos o ajustados deben usar:

- `Authorization: Bearer <JWT>` para usuarios;
- credencial de dispositivo para ESP32;
- `X-Correlation-Id` opcional de entrada y `traceId` de salida;
- timestamps ISO-8601 UTC;
- `Content-Type: application/json`;
- idempotencia por `eventId` o `Idempotency-Key`;
- limite de payload documentado;
- errores uniformes.

Formato de error:

```json
{
  "timestamp": "2026-06-13T15:30:00Z",
  "status": 409,
  "code": "EVENT_ID_CONFLICT",
  "message": "eventId already exists with different content",
  "traceId": "01J...",
  "path": "/api/v1/events"
}
```

### 10.2 ESP32 -> backend: evento

**Endpoint existente a conservar como ingreso:** `POST /api/v1/bridge/esp32/events`  
**Responsable externo:** `ai-gateway` bridge  
**Responsable de persistencia:** `event-service`  
**Tabla:** `events`

Request:

```json
{
  "schemaVersion": "1.0",
  "eventId": "esp32_01-1718290000-42",
  "deviceId": "esp32_01",
  "firmwareVersion": "0.4.0-attention",
  "eventType": "user.attention_started",
  "source": "maximo-node",
  "payload": {
    "trigger": "button",
    "durationMs": 0
  },
  "metadata": {
    "signalStrength": -61
  },
  "timestamp": "2026-06-13T15:30:00Z"
}
```

Response:

```json
{
  "accepted": true,
  "eventId": "esp32_01-1718290000-42",
  "deviceId": "esp32_01",
  "eventStored": true,
  "replayed": false,
  "receivedAt": "2026-06-13T15:30:01Z",
  "traceId": "01J..."
}
```

Errores:

- `400 INVALID_EVENT_SCHEMA`
- `401 DEVICE_UNAUTHORIZED`
- `404 DEVICE_NOT_REGISTERED`
- `409 EVENT_ID_CONFLICT`
- `413 PAYLOAD_TOO_LARGE`
- `429 DEVICE_RATE_LIMITED`
- `503 EVENT_SERVICE_UNAVAILABLE`

### 10.3 ESP32 -> backend: heartbeat

**Endpoint existente a conservar:** `POST /api/v1/bridge/esp32/heartbeat`  
**Responsable externo:** `ai-gateway` bridge  
**Responsable durable:** `device-service`  
**Tablas:** `devices` y, si se conserva como evento, `events`

Request:

```json
{
  "schemaVersion": "1.0",
  "eventId": "esp32_01-hb-1718290000",
  "deviceId": "esp32_01",
  "firmwareVersion": "0.4.0-attention",
  "eventType": "device.heartbeat",
  "source": "maximo-node",
  "payload": {
    "rssi": -61,
    "freeHeap": 187240,
    "uptimeMs": 540000
  },
  "metadata": {
    "audioCapable": false
  },
  "timestamp": "2026-06-13T15:30:00Z"
}
```

Response:

```json
{
  "accepted": true,
  "eventId": "esp32_01-hb-1718290000",
  "deviceId": "esp32_01",
  "deviceUpdated": true,
  "eventStored": true,
  "status": "online",
  "receivedAt": "2026-06-13T15:30:01Z",
  "traceId": "01J..."
}
```

Decision:

- `device-service` actualiza el estado durable.
- `event-service` conserva `device.heartbeat` como evento si se requiere historial.
- Si el volumen crece, se aplica retencion o agregacion; no se elimina trazabilidad sin politica.

### 10.4 Frontend -> `event-service`

**Endpoint:** `GET /api/v1/events`  
**Responsable:** `event-service`  
**Tabla:** `events`

Parametros:

```text
deviceId, eventType, from, to, page, size, sort
```

Response:

```json
{
  "content": [
    {
      "eventId": "esp32_01-1718290000-42",
      "deviceId": "esp32_01",
      "eventType": "user.attention_started",
      "payload": {
        "trigger": "button"
      },
      "timestamp": "2026-06-13T15:30:00Z",
      "createdAt": "2026-06-13T15:30:01Z"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

Errores:

- `400 INVALID_FILTER`
- `401 UNAUTHENTICATED`
- `403 FORBIDDEN`
- `503 DATABASE_UNAVAILABLE`

MVP:

El frontend puede consumir el servicio directamente con JWT y CORS controlado. La evolucion escalable debe mover este contrato detras de BFF/API Gateway.

### 10.5 Frontend -> `device-service`

**Endpoints:**

- `GET /api/v1/devices`
- `GET /api/v1/devices/{deviceId}`
- `GET /api/v1/devices/{deviceId}/health`

**Responsable:** `device-service`  
**Tabla:** `devices`

Response de salud:

```json
{
  "deviceId": "esp32_01",
  "status": "online",
  "firmwareVersion": "0.4.0-attention",
  "lastHeartbeat": "2026-06-13T15:30:00Z",
  "heartbeatAgeMs": 12000,
  "rssi": -61,
  "freeHeap": 187240,
  "thresholds": {
    "staleAfterMs": 90000,
    "offlineAfterMs": 300000
  }
}
```

Errores:

- `401 UNAUTHENTICATED`
- `403 DEVICE_ACCESS_DENIED`
- `404 DEVICE_NOT_FOUND`
- `503 DATABASE_UNAVAILABLE`

### 10.6 Frontend -> `ai-gateway`

**Endpoint existente:** `POST /api/v1/conversations/{conversationId}/messages`  
**Responsable:** `ai-gateway`  
**Tablas:** `chat_messages`, `agent_runs`, `agent_tool_calls`

Headers objetivo:

```text
Authorization: Bearer <JWT>
Idempotency-Key: web-<uuid>
```

Request:

```json
{
  "content": "Muestrame los nodos sin heartbeat reciente",
  "idempotencyKey": "web-01J...",
  "deviceId": null
}
```

Response:

```json
{
  "userMessage": {
    "id": 410,
    "role": "USER",
    "content": "Muestrame los nodos sin heartbeat reciente"
  },
  "assistantMessage": {
    "id": 411,
    "role": "ASSISTANT",
    "content": "Hay un nodo stale."
  },
  "traceId": "01J...",
  "replayed": false
}
```

Errores:

- `401 UNAUTHENTICATED`
- `403 CONVERSATION_ACCESS_DENIED`
- `404 CONVERSATION_NOT_FOUND`
- `409 IDEMPOTENCY_CONFLICT`
- `422 TOOL_INPUT_INVALID`
- `429 AI_RATE_LIMITED`
- `502 AI_PROVIDER_FAILURE`

Cambio obligatorio:

Eliminar `X-User-Id` del contrato publico. El `userId` se obtiene del principal autenticado.

### 10.7 Frontend -> identidad/auth

**Servicio recomendado MVP:** `user-service` convertido en identity boundary.

#### Login

**Endpoint:** `POST /api/v1/auth/login`  
**Tabla:** `users` y almacenamiento de refresh token si se adopta.

Request:

```json
{
  "email": "admin@cognitaria.local",
  "password": "user-supplied-secret"
}
```

Response:

```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<opaque-or-jwt-refresh-token>",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "user": {
    "id": 1,
    "email": "admin@cognitaria.local",
    "roles": ["ADMIN"],
    "organizationId": null
  }
}
```

Errores:

- `400 INVALID_LOGIN_REQUEST`
- `401 INVALID_CREDENTIALS`
- `423 USER_LOCKED`
- `429 LOGIN_RATE_LIMITED`

#### Usuario actual

**Endpoint:** `GET /api/v1/auth/me`

Response:

```json
{
  "id": 1,
  "email": "admin@cognitaria.local",
  "roles": ["ADMIN"],
  "organizationId": null
}
```

#### Refresh

**Endpoint:** `POST /api/v1/auth/refresh`

El refresh token debe rotarse y poder revocarse. Para una demo estrictamente local puede omitirse inicialmente y exigir nuevo login, pero no debe simularse con `X-User-Id`.

### 10.8 Core -> `device-service` y `event-service`

Core no debe escribir copias locales de dispositivos o eventos.

**Consultas internas:**

- `GET /internal/v1/devices/{deviceId}`
- `GET /internal/v1/events/{eventId}`
- `GET /internal/v1/events?deviceId=...&from=...&to=...`

**Responsables:** `device-service` y `event-service`  
**Tablas:** `devices`, `events`

Uso:

- validar asignacion de un nodo a un piloto;
- consultar evidencia para learning;
- construir vistas de negocio.

Errores:

- `401 SERVICE_UNAUTHENTICATED`
- `403 SERVICE_FORBIDDEN`
- `404 RESOURCE_NOT_FOUND`
- `503 DEPENDENCY_UNAVAILABLE`

Autenticacion MVP:

- token de servicio de alcance limitado o JWT firmado para trafico interno;
- nunca confiar solo en que la red Docker es privada.

### 10.9 `event-service` -> `automation-service`

**Endpoint propuesto MVP:** `POST /internal/v1/automation/events`  
**Responsable receptor:** `automation-service`  
**Tablas:** `automation_rules`, `rule_executions`; opcionalmente recibos idempotentes.

Request:

```json
{
  "eventId": "esp32_01-1718290000-42",
  "deviceId": "esp32_01",
  "eventType": "user.attention_started",
  "payload": {
    "trigger": "button"
  },
  "occurredAt": "2026-06-13T15:30:00Z",
  "traceId": "01J..."
}
```

Response:

```json
{
  "accepted": true,
  "eventId": "esp32_01-1718290000-42",
  "replayed": false,
  "matchedRules": 1,
  "executionIds": [44]
}
```

Errores:

- `401 SERVICE_UNAUTHENTICATED`
- `409 EVENT_RECEIPT_CONFLICT`
- `422 EVENT_NOT_SUPPORTED`
- `503 AUTOMATION_UNAVAILABLE`

Regla:

El servicio emisor no importa clases del receptor. El contrato se versiona independientemente.

### 10.10 `event-service` / `device-service` -> learning

**Endpoint existente a especializar para trafico interno:**  
`POST /api/v1/learning/observations`  
Objetivo recomendado: `POST /internal/v1/learning/observations`

**Responsable MVP:** modulo learning de Core  
**Tablas:** `cle_learning_observations`, `cle_learning_sources` y relacionadas.

Request compatible con el modelo actual:

```json
{
  "sourceType": "DEVICE_EVENT",
  "sourceId": "esp32_01-1718290000-42",
  "category": "device_reliability",
  "title": "Heartbeat tardio repetido",
  "description": "El dispositivo supero tres veces el umbral stale.",
  "confidenceLevel": "MEDIUM",
  "impactLevel": "MEDIUM",
  "originService": "device-service"
}
```

Response:

```json
{
  "id": 91,
  "sourceType": "DEVICE_EVENT",
  "sourceId": "esp32_01-1718290000-42",
  "category": "device_reliability",
  "status": "PENDING",
  "createdAt": "2026-06-13T15:31:00Z"
}
```

Errores:

- `400 INVALID_OBSERVATION`
- `401 SERVICE_UNAUTHENTICATED`
- `409 OBSERVATION_ALREADY_EXISTS`
- `422 SOURCE_NOT_VERIFIABLE`
- `503 LEARNING_UNAVAILABLE`

La creacion de una observacion no debe bloquear la persistencia del evento ni del heartbeat.

---

## 11. Identidad y seguridad

### 11.1 Riesgo actual

`X-User-Id` enviado desde el navegador permite suplantacion. El frontend puede cambiarlo y acceder a conversaciones o recursos de otro usuario si el backend lo acepta. Un encabezado controlado por cliente no es identidad.

Tambien son riesgos:

- controladores con `userId = 1`;
- endpoints `permitAll`;
- falta de roles efectivos;
- falta de aislamiento por organizacion;
- credenciales fijas en Compose;
- posible exposicion de secretos en un repositorio que aun no esta gobernado.

### 11.2 Identidad minima MVP

Recomendacion:

- usar el modulo existente `user-service` como frontera de identidad;
- login por email/password;
- password con Argon2id o BCrypt;
- JWT de acceso corto;
- roles `ADMIN` y `CLIENT`;
- backend deriva `userId` del `sub` del token;
- `jarvis-web` no envia ni puede elegir `userId`;
- servicios validan firma, expiracion, issuer y audience;
- refresh token rotado o nuevo login para la primera demo;
- registrar intentos fallidos y aplicar rate limit.

Claims minimos:

```json
{
  "sub": "1",
  "roles": ["ADMIN"],
  "iss": "cognitaria-identity",
  "aud": ["cognitaria-api"],
  "iat": 1781364600,
  "exp": 1781365500
}
```

### 11.3 Autorizacion

| Rol | Acceso minimo |
|---|---|
| `ADMIN` | Gestion de dispositivos, eventos globales, pilotos, reglas, diagnostico y usuarios autorizados. |
| `CLIENT` | Recursos, conversaciones, dispositivos y metricas asignados a su alcance. |

La separacion visual Admin/Client no es autorizacion. Cada endpoint debe validar el rol y la propiedad del recurso.

### 11.4 Multi-tenant futuro

Agregar `organizationId` cuando exista un segundo cliente real o antes de almacenar datos de organizaciones distintas. La frontera debe contemplarse desde el esquema de autorizacion, pero no es necesario construir una plataforma IAM compleja para el MVP.

### 11.5 Seguridad del dispositivo

MVP:

- `deviceId` publico + secreto de dispositivo almacenado como hash o credencial rotatable;
- TLS fuera de localhost;
- rate limit por dispositivo;
- proteccion contra replay mediante `eventId` y ventana temporal;
- revocacion de dispositivo;
- payload y tipos permitidos.

Futuro:

- certificados por dispositivo o identidad gestionada para flotas;
- aprovisionamiento seguro;
- rotacion remota;
- firma de firmware y OTA gobernada.

### 11.6 Seguridad IA

- `ai-gateway` es el unico acceso al proveedor.
- Secretos del proveedor solo en entorno/secret manager.
- Herramientas con allowlist y permisos por rol.
- Acciones de cambio requieren confirmacion o politica explicita.
- No enviar secretos, passwords ni audio no autorizado al modelo.
- Registrar modelo, latencia, costo, herramienta y resultado sin almacenar datos sensibles innecesarios.

---

## 12. DevOps y runtime

### 12.1 Diagnostico de los dos Compose

**Compose raiz**

Incluye:

- MySQL
- `event-service`
- `device-service`
- `ai-gateway`

Ventaja:

- Es el mas cercano al runtime funcional actual.

Faltantes:

- `jarvis-web`
- identidad
- `cognitaria-core-service`
- automatizacion corregida

**Compose de `deployment/`**

Incluye una topologia diferente con:

- MySQL
- phpMyAdmin
- nginx
- event/device/automation
- `ai-service`
- `ai-gateway`

Problemas:

- referencia `nginx.conf` inexistente;
- incluye `ai-service` legacy;
- no incluye frontend;
- no incluye Core;
- no incluye identidad;
- diverge del Compose raiz;
- contiene configuracion que no debe ser autoridad paralela.

### 12.2 Estructura recomendada

Mantener el archivo raiz como autoridad para minimizar cambios:

```text
docker-compose.yml                       # topologia base canonica
deployment/compose.local-demo.yml       # override/perfil demo local
deployment/compose.cloud-demo.yml       # override futuro, no secretos
deployment/nginx/                       # solo si el proxy se adopta y configura
```

No mantener dos definiciones completas independientes. Los overrides deben reutilizar servicios, redes, volumenes y variables del Compose base.

### 12.3 Servicios del Compose MVP

Obligatorios:

- MySQL
- identity/user-service
- `event-service`
- `device-service`
- `ai-gateway`
- `cognitaria-core-service`
- `jarvis-web`

Perfil opcional mientras se corrige:

- `automation-service`

Excluidos:

- `ai-service`
- phpMyAdmin en perfiles no locales
- nginx hasta contar con configuracion valida y necesidad concreta

### 12.4 Maven Wrapper

Agregar en la siguiente fase:

```text
backend/mvnw
backend/mvnw.cmd
backend/.mvn/wrapper/maven-wrapper.properties
backend/.mvn/wrapper/maven-wrapper.jar
```

Comando objetivo Windows:

```powershell
.\backend\mvnw.cmd clean verify
```

El wrapper debe usar una version fijada y compatible con el proyecto. La CI debe ejecutar exactamente el wrapper.

### 12.5 Comandos objetivo de ejecucion

Estos comandos son propuesta; no se han habilitado en esta fase:

```powershell
.\backend\mvnw.cmd clean verify
docker compose config
docker compose --profile mvp up --build
```

Validacion frontend:

```powershell
Set-Location frontend\jarvis-web
npm ci
npm run build
```

Validacion firmware:

```powershell
Set-Location esp32\firmware
pio run
```

### 12.6 Health checks y orden

Orden de salud recomendado:

1. MySQL healthy.
2. identity, event, device y Core migran/arrancan.
3. `ai-gateway` verifica dependencias.
4. `jarvis-web` se sirve.
5. automatizacion se habilita solo si su endpoint interno esta sano.

`depends_on` por si solo no demuestra disponibilidad. Se requieren health checks.

### 12.7 Local-demo y cloud-demo

**local-demo**

- una red Docker;
- puertos de desarrollo documentados;
- datos de demo no sensibles;
- identidad local;
- proveedor IA configurable o modo seguro;
- volumen MySQL;
- sin TLS solo si permanece en localhost.

**cloud-demo**

- imagenes versionadas;
- secretos en servicio de secretos;
- TLS;
- base de datos gestionada o volumen protegido;
- migraciones controladas;
- logs/metricas;
- backups;
- ningun puerto interno expuesto sin necesidad.

---

## 13. Git y versionado

### 13.1 Riesgo critico

La auditoria encontro:

- solo nueve documentos rastreados por Git;
- casi todo el producto sin versionar;
- ningun remote configurado.

Esto impide:

- reconstruir una version exacta;
- revisar cambios;
- revertir de forma controlada;
- crear CI;
- colaborar;
- demostrar que un despliegue corresponde a una revision;
- proteger la arquitectura contra perdida local.

### 13.2 Plan inmediato

1. Revisar `.gitignore`.
2. Excluir `.env`, secretos, certificados, credenciales y datos locales.
3. Excluir `node_modules`, `target`, `dist`, `.pio`, logs y caches.
4. Incluir codigo fuente, POM, package manifests, lockfiles, Dockerfiles, Compose seguro, SQL, firmware y documentacion.
5. Ejecutar busqueda de secretos antes del primer commit.
6. Crear remote privado.
7. Crear commit base auditado.
8. Etiquetar la linea base, por ejemplo `audit-baseline-2026-06-13`.
9. Trabajar por ramas de fase.
10. Exigir PR y checks para fusionar.

### 13.3 Ramas recomendadas por fase

```text
main
feature/repository-baseline
feature/maven-wrapper
feature/unified-compose
feature/minimal-identity
feature/canonical-device-events
feature/real-dashboard
feature/core-integration
feature/e2e-mvp
```

No se recomienda una rama permanente por servicio. Las ramas deben representar entregas pequenas y revisables.

---

## 14. Contexto consumido por IA

### 14.1 Riesgo

`context/` esta desactualizado y es consumido por IA. Si describe servicios, conexiones o capacidades que no existen en runtime, el sistema puede:

- afirmar que Core esta desplegado cuando no lo esta;
- afirmar que automatizacion recibe eventos cuando no los recibe;
- tratar datos semilla como datos reales;
- recomendar endpoints obsoletos;
- confundir `ai-service` con la entrada IA vigente;
- considerar segura una identidad basada en `X-User-Id`.

### 14.2 Regla de autoridad

La IA debe priorizar fuentes en este orden:

1. estado de codigo y configuracion versionados;
2. `PROJECT_CURRENT_STATE.md` fechado;
3. decisiones ADR aprobadas;
4. contratos OpenAPI/JSON Schema;
5. documentacion historica marcada como tal.

### 14.3 Archivos recomendados

Crear en la siguiente fase:

```text
context/PROJECT_CURRENT_STATE.md
context/ARCHITECTURE_DECISIONS.md
context/AI_CONTEXT_RULES.md
```

Contenido minimo:

**`PROJECT_CURRENT_STATE.md`**

- fecha de corte;
- runtime real;
- componentes conectados;
- componentes parciales;
- componentes legacy;
- pruebas ejecutadas y no ejecutadas.

**`ARCHITECTURE_DECISIONS.md`**

- fuente canonica por dominio;
- servicios dentro/fuera del MVP;
- decisiones pendientes;
- enlaces a ADR.

**`AI_CONTEXT_RULES.md`**

- diferenciar hecho, inferencia y propuesta;
- no afirmar que un servicio corre solo porque existe codigo;
- no tratar seed/mock como dato real;
- requerir fecha y evidencia;
- declarar incertidumbre.

### 14.4 Tratamiento del contexto existente

- Marcar cada documento con `CURRENT`, `PARTIAL`, `PLANNED` o `OBSOLETE`.
- Agregar fecha de ultima verificacion.
- No eliminar contexto historico antes de identificar consumidores.
- Actualizarlo despues de cada cambio de arquitectura validado.

---

## 15. Puntos debiles actuales

Ordenados por impacto:

| Prioridad | Debilidad | Impacto |
|---:|---|---|
| 1 | Producto casi sin versionar y sin remote | Riesgo de perdida, cambios no auditables y ausencia de CI. |
| 2 | Ausencia de autenticacion real | Acceso y propiedad de datos no confiables. |
| 3 | `X-User-Id` controlado por frontend | Suplantacion directa de usuario. |
| 4 | Falta Maven Wrapper | Backend no reconstruible de manera reproducible. |
| 5 | Dos Compose divergentes | No existe un runtime unico confiable. |
| 6 | Dashboard con datos semilla | La interfaz oculta el estado real de integracion. |
| 7 | Heartbeat no durable de extremo a extremo | Estado de flota se pierde al reiniciar y no es fuente confiable. |
| 8 | 88 tablas con duplicaciones | Doble verdad, migraciones riesgosas e inconsistencia. |
| 9 | Core fuera de Compose | Capacidades centrales no participan en runtime. |
| 10 | Automatizacion desconectada | Los eventos no disparan reglas entre procesos. |
| 11 | Dependencia Java no declarada en automatizacion | Puede romper compilacion limpia. |
| 12 | `ai-service` legacy/mock | Confusion, mantenimiento duplicado y riesgo de rutas incorrectas. |
| 13 | `nginx.conf` inexistente | El Compose de deployment no es ejecutable como esta descrito. |
| 14 | Ningun Compose integra frontend + Core + identidad | No existe demo completa reproducible. |
| 15 | `context/` desactualizado | La IA puede producir respuestas tecnicamente falsas. |
| 16 | Docker Engine no disponible en la auditoria | No se valido el runtime contenerizado. |
| 17 | Audio inactivo en firmware | Deuda, superficie de mantenimiento y riesgo de privacidad futura. |

Otros riesgos:

- credenciales fijas o de ejemplo en configuraciones;
- servicios con `permitAll`;
- IDs de usuario codificados;
- fallbacks silenciosos del frontend;
- Core y servicios especializados con modelos duplicados;
- falta de pruebas E2E;
- falta de contrato de errores comun;
- falta de observabilidad transversal;
- falta de politica de datos y retencion.

---

## 16. Arquitectura MVP prioritaria

El orden obligatorio de ejecucion es:

1. **Versionar correctamente el repositorio.**  
   Revisar ignore, secretos, artefactos y crear una linea base recuperable.

2. **Agregar Maven Wrapper.**  
   Hacer que todos los modulos backend puedan compilar y probarse con una version fijada.

3. **Crear Compose unico funcional.**  
   Usar el Compose raiz como autoridad y perfiles/overrides para demos.

4. **Definir identidad minima real.**  
   Login, JWT, `ADMIN`, `CLIENT`; eliminar confianza en `X-User-Id`.

5. **Definir fuente canonica de eventos.**  
   `event-service` + tabla `events`.

6. **Definir fuente canonica de dispositivos.**  
   `device-service` + tabla `devices`.

7. **Hacer durable `device.heartbeat`.**  
   Bridge -> device-service -> MySQL, con historial de evento cuando aplique.

8. **Conectar dashboard a datos reales.**  
   Primero dispositivos, salud y eventos; despues pilotos y metricas.

9. **Integrar o redefinir `cognitaria-core-service`.**  
   Integrarlo como coordinador de negocio/learning, congelando duplicados.

10. **Retirar `ai-service` legacy/mock.**  
    Sacarlo del runtime despues de comprobar consumidores.

11. **Corregir `automation-service`.**  
    Dependencia, contrato externo, idempotencia, auditoria y transporte real.

12. **Crear pruebas E2E.**  
    Identidad, heartbeat, evento, dashboard, chat y automatizacion.

13. **Actualizar `context/` para IA.**  
    Registrar el estado realmente validado despues de cada fase.

### 16.1 Dependencias entre prioridades

```text
Git baseline
    |
    v
Maven Wrapper --> build backend
    |
    v
Compose unico --> runtime repetible
    |
    +--> Identidad
    +--> Eventos canonicos
    +--> Dispositivos canonicos
              |
              v
       Heartbeat durable
              |
              v
       Dashboard real
              |
              v
       Core integrado
              |
              +--> Learning real
              +--> Automatizacion real
              |
              v
          E2E + contexto IA
```

### 16.2 Pruebas minimas requeridas para declarar conexion

**Build**

- backend completo con Maven Wrapper;
- frontend con instalacion reproducible y build;
- firmware PlatformIO;
- `docker compose config`.

**Integracion**

- `POST` de evento crea una fila en `events`;
- repeticion idempotente no duplica;
- conflicto de `eventId` devuelve `409`;
- heartbeat actualiza `devices.lastHeartbeat`;
- reinicio de `ai-gateway` no pierde el estado canonico;
- dashboard consulta eventos/dispositivos reales;
- Core consulta evidencia sin escribir duplicados;
- automatizacion recibe un evento una sola vez.

**Seguridad**

- endpoint protegido sin token devuelve `401`;
- token de `CLIENT` no accede a acciones `ADMIN`;
- `X-User-Id` es ignorado o rechazado;
- usuario no accede a conversacion ajena;
- credencial de dispositivo invalida devuelve `401`;
- secretos no aparecen en Git ni logs.

**E2E**

```text
login
  -> registrar/simular nodo
  -> enviar heartbeat
  -> enviar user.attention_started
  -> verificar MySQL mediante API
  -> verificar dashboard
  -> enviar mensaje de chat
  -> verificar persistencia e idempotencia
  -> verificar observacion learning
```

### 16.3 Resultado arquitectonico esperado

Al completar el MVP, Cognitaria no debe presentarse como una coleccion de modulos potenciales. Debe poder demostrar un recorrido real:

```text
Maximo Node autenticado
    -> heartbeat durable
    -> evento durable
    -> dispositivo visible
    -> evento visible
    -> usuario autenticado
    -> chat persistente
    -> Core usando evidencia canonica
    -> learning registrando observacion
    -> automatizacion auditable
```

La arquitectura sera coherente cuando cada dominio tenga una autoridad, cada conexion tenga un contrato, cada proceso use un transporte real, cada vista distinga datos reales de fixtures y todo el runtime pueda reconstruirse desde Git.

Hasta entonces, debe describirse como una plataforma parcialmente conectada con un chat funcional, servicios IoT existentes y capacidades Core todavia no integradas.

---

## 17. Decisiones arquitectonicas recomendadas

1. Declarar `event-service` fuente canonica de eventos.
2. Declarar `device-service` fuente canonica de dispositivos y heartbeat.
3. Declarar `ai-gateway` unica entrada IA y propietario de conversaciones.
4. Declarar el modulo `cle_*` de Core fuente canonica temporal de learning.
5. Usar `user-service` como frontera de identidad minima, tras validar su base tecnica.
6. Integrar Core como coordinador de negocio, pilotos, conocimiento y learning.
7. Congelar nuevas escrituras en `core_devices` y `core_device_events`.
8. Mantener el bridge ESP32 como adaptador de ingreso, no como fuente durable.
9. Usar HTTP/JSON para el MVP.
10. Usar REST interno idempotente para automatizacion en el MVP.
11. Adoptar outbox + event bus en la fase escalable.
12. Excluir `ai-service` del runtime objetivo.
13. Mantener un Compose base canonico y overrides por entorno.
14. Sustituir semillas del frontend por modulo y con pruebas.
15. No borrar tablas, codigo legacy ni audio hasta completar validacion y migracion.

---

## 18. Decisiones pendientes

| Decision | Opciones | Recomendacion provisional | Evidencia necesaria |
|---|---|---|---|
| Implementacion de identidad | `user-service`, modulo Core, proveedor externo | `user-service` minimo para MVP | Estado real del modulo, esfuerzo y requisitos cloud. |
| Persistir cada heartbeat como evento | Todos, muestreo, agregacion | Todos en MVP de baja escala | Frecuencia, volumen y costo. |
| REST o polling para automatizacion MVP | REST post-commit, polling | REST idempotente | Tolerancia a perdida y complejidad aceptada. |
| Tabla outbox en MVP | Si/no | Si, si cabe en la fase de automatizacion | Necesidad de garantia de entrega. |
| Core a largo plazo | Modular, dividir, fusionar | Modular primero | Carga, equipos y fronteras estabilizadas. |
| Learning independiente | Modulo Core o servicio | Modulo Core en MVP | Volumen, ciclo de despliegue y equipo. |
| BFF frontend | Directo o BFF | Directo seguro en MVP; BFF despues | Numero de clientes y complejidad de APIs. |
| MQTT | HTTP o MQTT | HTTP en MVP | Flota, conectividad y frecuencia. |
| Audio | Retirar, aislar o activar | Aislar; no activar | Decision de producto, privacidad y hardware. |
| Tablas enterprise/feature store | Activar, archivar, migrar | Archivar del runtime MVP | Casos de uso y datos reales. |

---

## 19. Riesgos criticos

### Critico 1: perdida o corrupcion del proyecto

Sin versionado completo ni remote, cualquier cambio aumenta riesgo. Ninguna migracion estructural debe comenzar antes de crear la linea base.

### Critico 2: identidad falsa

Mientras `X-User-Id` sea autoridad, no puede afirmarse que conversaciones, dispositivos o pilotos esten aislados por usuario.

### Critico 3: doble fuente de verdad

Integrar Core sin congelar duplicados crearia escrituras competidoras sobre dispositivos, eventos y learning.

### Critico 4: runtime no reproducible

Sin Wrapper y Compose unico, una correccion no puede validarse de forma consistente.

### Critico 5: falsa percepcion de integracion

Los datos semilla pueden ocultar fallos del backend. La UI debe distinguir datos reales, vacios y errores.

### Critico 6: entrega de eventos no garantizada

Spring Events no cruzan procesos. Automatizacion y learning no deben asumir que reciben evidencia.

### Critico 7: migracion destructiva de datos

Las 88 tablas no pueden consolidarse solo por nombre. Se necesita perfilado y reconciliacion.

---

## 20. Plan MVP de 7 dias

El objetivo de siete dias es obtener una linea base reproducible y un recorrido minimo visible. No es terminar toda la plataforma.

### Dia 1: proteger el activo

- revisar `.gitignore`;
- escanear secretos;
- clasificar archivos fuente y generados;
- crear remote privado;
- crear commit y tag de linea base.

Entregable:

- repositorio recuperable y trazable.

### Dia 2: reconstruccion

- agregar Maven Wrapper;
- ejecutar compilacion y pruebas por modulo;
- registrar fallos reales;
- corregir solo bloqueos de build en una fase posterior aprobada.

Entregable:

- comando unico de build o lista exacta de bloqueos.

### Dia 3: runtime unico

- consolidar Compose raiz;
- eliminar la referencia activa a nginx inexistente;
- excluir `ai-service`;
- agregar health checks;
- incluir frontend y Core de forma controlada.

Entregable:

- `docker compose config` valido y topologia MVP definida.

### Dia 4: autoridad de datos

- aprobar ADR de eventos y dispositivos;
- conectar heartbeat del bridge a `device-service`;
- asegurar persistencia del evento en `event-service`;
- impedir doble escritura en Core.

Entregable:

- heartbeat y evento durables desde simulador.

### Dia 5: identidad minima

- habilitar login y JWT;
- derivar usuario en backend;
- eliminar uso de `X-User-Id` en el flujo nuevo;
- proteger chat, eventos y dispositivos.

Entregable:

- usuario autenticado con rol.

### Dia 6: dashboard real

- conectar dispositivos, health y eventos;
- mostrar loading/error/empty;
- mantener semillas solo como fixtures.

Entregable:

- Admin Mode muestra datos reales de un nodo.

### Dia 7: verificacion

- E2E de login;
- E2E de heartbeat;
- E2E de evento;
- E2E de chat idempotente;
- documentar estado y actualizar contexto IA.

Entregable:

- demo local repetible con evidencia.

---

## 21. Plan MVP de 30 dias

### Semana 1: linea base conectada

- completar el plan de siete dias;
- establecer CI de build;
- publicar contratos OpenAPI;
- crear ADR de fuentes canonicas.

### Semana 2: Core y datos reales

- integrar Core al Compose;
- conectar pilotos/negocio;
- congelar endpoints duplicados de dispositivos/eventos;
- perfilar las 88 tablas;
- crear matriz de migracion.

### Semana 3: automatizacion y learning

- reemplazar listener Spring entre procesos;
- implementar contrato HTTP idempotente u outbox;
- registrar ejecuciones;
- conectar observaciones learning a eventos/heartbeat;
- validar recomendaciones humanas.

### Semana 4: calidad y operacion

- ampliar E2E;
- pruebas de contrato;
- Testcontainers MySQL;
- prueba de reinicio y persistencia;
- logs con trace ID;
- metricas y health checks;
- documentar local-demo;
- preparar cloud-demo sin desplegar secretos.

### Resultado esperado a 30 dias

- repositorio versionado;
- backend reconstruible;
- Compose unico;
- identidad minima;
- nodo real o simulado conectado;
- heartbeat durable;
- eventos reales;
- dashboard real para el recorrido principal;
- chat persistente y autenticado;
- Core integrado con fronteras;
- automatizacion con transporte real;
- learning alimentado por evidencia;
- E2E ejecutable.

---

## 22. Arquitectura escalable posterior

La fase posterior debe ejecutarse cuando el MVP aporte metricas reales.

### Fase A: confiabilidad distribuida

- outbox transaccional;
- broker de eventos;
- consumidores idempotentes;
- dead-letter queue;
- reintentos con backoff;
- observabilidad distribuida.

### Fase B: identidad y tenancy

- proveedor OIDC;
- organizaciones y membresias;
- roles/permisos por recurso;
- service accounts;
- auditoria de acceso;
- rotacion de claves.

### Fase C: datos

- retirar duplicados migrados;
- separar datos operacionales y analiticos;
- retencion de heartbeat/eventos;
- lineage de learning;
- calidad de datos;
- backups y restauracion probada.

### Fase D: IA y learning

- proveedor multiple bajo `ai-gateway`;
- presupuesto y limites por organizacion;
- evaluaciones de prompts/modelos;
- learning-service independiente si se justifica;
- datasets gobernados;
- aprobacion humana de cambios.

### Fase E: experiencia

- BFF;
- actualizacion en vivo;
- Admin/Client con autorizacion de servidor;
- app futura consumiendo los mismos contratos;
- accesibilidad y telemetria de producto.

### Fase F: despliegue

- imagenes firmadas;
- CI/CD;
- secretos gestionados;
- cloud-demo reproducible;
- rollback;
- SLO y alertas;
- ambientes aislados.

---

## 23. Archivos que deberian tocarse en una siguiente fase

Esta lista indica candidatos, no autoriza cambios en esta fase.

### Versionado y build

```text
.gitignore
.env.example
backend/pom.xml
backend/mvnw
backend/mvnw.cmd
backend/.mvn/wrapper/*
```

### Runtime

```text
docker-compose.yml
deployment/docker-compose.yml
deployment/compose.local-demo.yml
deployment/compose.cloud-demo.yml
deployment/nginx/nginx.conf
```

La accion sobre `deployment/docker-compose.yml` debe ser consolidar o convertirlo en override, no mantener una segunda autoridad.

### Identidad

```text
backend/user-service/pom.xml
backend/user-service/src/main/**
backend/*/src/main/**/SecurityConfig*
frontend/jarvis-web/src/api/jarvisClient.ts
frontend/jarvis-web/src/**/auth/**
```

### Eventos y dispositivos

```text
backend/event-service/src/main/**
backend/device-service/src/main/**
backend/ai-gateway/src/main/**/bridge/**
backend/ai-gateway/src/main/**/BackendHttpClient*
esp32/firmware/src/main.cpp
```

### Core y learning

```text
backend/cognitaria-core-service/src/main/**
backend/cognitaria-core-service/src/test/**
```

El cambio debe concentrarse en adaptadores y fronteras; no reescribir todos los dominios.

### Automatizacion

```text
backend/automation-service/pom.xml
backend/automation-service/src/main/**/EventReceivedListener*
backend/automation-service/src/main/**/controller/**
backend/automation-service/src/main/**/engine/**
backend/automation-service/src/test/**
```

### Frontend real

```text
frontend/jarvis-web/src/shared/services/platformSeed.ts
frontend/jarvis-web/src/api/jarvisClient.ts
frontend/jarvis-web/src/api/coreApi.ts
frontend/jarvis-web/src/modes/admin/AdminMode.tsx
frontend/jarvis-web/src/modes/client/ClientMode.tsx
frontend/jarvis-web/src/modules/**
```

Las semillas deben moverse a fixtures o desarrollo despues de conectar cada modulo.

### Datos y contratos

```text
backend/*/src/main/resources/db/**
deployment/mysql/init/**
docs/api/**
docs/architecture/**
context/**
```

### Pruebas

```text
backend/*/src/test/**
frontend/jarvis-web/src/**/*.test.*
frontend/jarvis-web/e2e/**
esp32/firmware/test/**
```

---

## 24. Archivos que NO deben tocarse todavia

Hasta contar con linea base, build y datos perfilados, no se debe modificar o eliminar:

```text
.env
.tools/**
**/node_modules/**
**/target/**
**/dist/**
**/.pio/**
volumenes o datos locales de MySQL
```

Tampoco se debe:

- eliminar `ai-service` fisicamente antes de verificar consumidores;
- eliminar `core_devices` o `core_device_events`;
- eliminar scripts SQL enterprise o feature store;
- eliminar modelos learning legacy;
- eliminar codigo de audio del ESP32;
- cambiar pines del firmware;
- migrar firmware y contrato de eventos en la misma entrega;
- reescribir Core completo;
- introducir Kafka, RabbitMQ o MQTT antes de estabilizar HTTP;
- activar cloud-demo antes de asegurar secretos e identidad;
- borrar el frontend antiguo antes de rescatar contratos o pruebas utiles;
- reemplazar las 88 tablas mediante una migracion unica;
- modificar contexto historico sin conservar trazabilidad.

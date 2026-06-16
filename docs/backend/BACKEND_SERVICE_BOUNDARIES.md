# Backend Service Boundaries — Cognitaria / Maximo Core

**Estado:** propuesta de limites para MVP P0  
**Fecha de revision:** 2026-06-13  
**Base de evidencia:** inspeccion estatica del repositorio local y
`docs/iot/ESP32_TO_PLATFORM_FLOW_AUDIT.md`  
**Alcance:** documentacion. No implica que los servicios compilen, arranquen o
hayan superado pruebas funcionales.

## 1. Proposito del documento

Este documento define los limites de responsabilidad de los servicios backend de
Cognitaria / Maximo Core. Su objetivo es impedir duplicidad de datos, contratos
incompatibles, dependencias entre implementaciones y crecimiento desordenado.

La arquitectura actual no se considera validada por el solo hecho de existir en
el repositorio. Para cada servicio se distingue:

1. **Responsabilidad deseada:** ownership objetivo del dominio.
2. **Responsabilidad actual:** comportamiento observado en codigo y
   configuracion.
3. **Responsabilidad duplicada:** capacidad implementada en mas de un lugar.
4. **Responsabilidad a migrar:** capacidad que debe cambiar de owner mediante un
   plan posterior y un ADR.
5. **Responsabilidad congelada:** codigo que no debe ampliarse durante P0.
6. **Responsabilidad no habilitada:** capacidad que no debe desarrollarse hasta
   estabilizar datos, eventos, seguridad y operacion.

Este documento no autoriza un refactor masivo. Primero establece ownership y
contratos; los cambios se ejecutaran gradualmente despues de crear un baseline
versionado y reproducible.

## 2. Estado actual resumido

- El firmware ESP32 emite `device.heartbeat` y
  `user.attention_started`.
- `user.attention_started` puede recorrer el bridge de `ai-gateway` y llegar a
  `event-service`, donde es persistible en `events`.
- El endpoint dedicado de heartbeat del bridge actualiza un
  `AtomicReference<Esp32DeviceState>` dentro de `ai-gateway`; no persiste el
  heartbeat ni actualiza `device-service`.
- El dashboard activo consume datos semilla de `platformSeed.ts`, no una vista
  operativa confiable del backend.
- No existe un `learning-service` independiente. Hay capacidades de learning
  duplicadas dentro de `cognitaria-core-service` y `ai-gateway`, y tablas
  preparadas para un Learning Engine que no esta conectado ni desplegado.
- `automation-service` intenta recibir eventos mediante Spring
  `ApplicationEventPublisher` / `@EventListener`. Ese mecanismo solo funciona
  dentro de la misma JVM y no comunica los procesos separados de
  `event-service` y `automation-service`.
- No se ejecutaron builds ni pruebas funcionales en esta fase.
- No existe Maven Wrapper en el repositorio.
- Git esta en la rama `docs/HU-000-CAVY-industrial-workflow`, sin remote
  configurado y sin commit base del producto.
- Gran parte del arbol de trabajo aparece sin versionar.
- Existen 88 declaraciones `CREATE TABLE` en los scripts de inicializacion. No
  son 88 dominios independientes: varias representan la misma responsabilidad
  con nombres y modelos diferentes.
- `shared` contiene entidades JPA `Device` y `Event`, aunque hay modelos
  equivalentes en servicios dedicados y en `cognitaria-core-service`.
- `cognitaria-core-service` vuelve a exponer `/api/v1/devices`,
  `/api/v1/events` y dos areas de conocimiento/learning, duplicando ownership.
- `ai-service` y `ai-gateway` implementan acceso y seleccion de proveedores IA.
- `user-service` es un placeholder de health; no implementa usuarios, roles,
  JWT, ownership ni autorizacion.
- Varias APIs estan abiertas mediante `permitAll`, usan usuario fijo o confian
  en `X-User-Id`.
- El bridge puede devolver HTTP 200 con `accepted: false` cuando falla un
  servicio downstream.

## 3. Principios de diseño

1. **Un owner por dato mutable.** Un servicio puede consumir una proyeccion, pero
   no escribir la tabla de otro dominio.
2. **Separacion de responsabilidades.** Dispositivos, eventos, automatizaciones,
   identidad, negocio comercial e integracion IA tienen owners distintos.
3. **API First.** Los contratos HTTP se versionan y se documentan antes de
   conectar consumidores.
4. **Contratos, no clases internas.** Ningun servicio debe importar eventos,
   entidades JPA o clases de implementacion de otro servicio.
5. **Eventos interservicio explicitos.** Spring Events queda limitado a eventos
   internos de una JVM. La integracion entre procesos usa REST en P0 y
   mensajeria durable cuando exista una necesidad validada.
6. **Errores HTTP correctos.** Un fallo downstream no es un HTTP 200 exitoso.
7. **Identidad verificable.** `X-User-Id` no es autenticacion. Usuarios usan JWT
   y dispositivos usan credenciales tecnicas verificables.
8. **Ownership y autorizacion.** Toda operacion sobre recursos valida tenant,
   cliente, usuario, rol o dispositivo propietario.
9. **Estado critico durable.** Heartbeat, ejecuciones, eventos y auditoria no
   pueden depender solo de memoria de proceso.
10. **Idempotencia explicita.** Ingestion de eventos y acciones repetibles
    requieren identificador, regla de replay y respuesta determinista.
11. **Observabilidad minima.** Cada request debe poder seguirse con correlation
    ID, logs estructurados, metricas y health/readiness.
12. **Migraciones controladas.** Los scripts SQL deben tener owner y version; no
    se debe depender indefinidamente de 88 creaciones globales con Flyway
    deshabilitado.
13. **Shared liviano.** `shared` contiene primitivas tecnicas y contratos
    estables, no entidades JPA ni logica de negocio.
14. **IA limitada en P0.** No se amplia IA avanzada, agentes, patrones
    automaticos ni modelos hasta disponer de datos confiables, seguridad,
    eventos y conversaciones trazables.
15. **Microservices ready no significa microservicios prematuros.** Una capacidad
    puede permanecer como modulo interno si tiene limite claro y no requiere
    despliegue independiente.

## 4. Mapa de servicios

### 4.1 cognitaria-core-service

| Aspecto | Definicion |
|---|---|
| Proposito deseado | Coordinar procesos centrales de validacion comercial: clientes potenciales, entrevistas, pain points, oportunidades, cartas de intencion, pilotos, metricas, evidencias y conocimiento empresarial revisado. |
| Responsabilidades permitidas | Reglas y casos de uso comerciales; consistencia de agregados de validacion; evidencias y aprendizajes humanos vinculados a pilotos; APIs de consulta/escritura del dominio comercial. |
| Responsabilidades prohibidas | Ser registro maestro de dispositivos; ingerir eventos IoT como owner; autenticar usuarios; actuar como gateway IA; ejecutar automatizaciones; absorber cualquier dominio nuevo por conveniencia. |
| Entidades principales deseadas | `PotentialCustomer`, `Interview`, `PainPoint`, `Opportunity`, `LetterOfIntent`, `Pilot`, `PilotMetric`, `ValidationEvidence`, `LessonLearned` o equivalente aprobado. |
| APIs principales deseadas | `/api/v1/potential-customers`, `/interviews`, `/pain-points`, `/opportunities`, `/letters-of-intent`, `/pilots`, `/pilot-metrics`, `/validation-evidence`; posteriormente contratos versionados de conocimiento. |
| Dependencias permitidas | `user-service` para identidad/ownership; `event-service` mediante API de consulta; almacenamiento propio; contratos tecnicos livianos de `shared`. |
| Dependencias prohibidas | Repositorios o tablas de otros servicios; clases internas de `device-service` o `event-service`; acceso directo a proveedores IA; eventos Spring para cruzar procesos. |
| Estado actual | Implementa validacion comercial, pero tambien dispositivos, salud, eventos y dos areas superpuestas: `knowledge` y `learning`. Expone rutas que colisionan conceptualmente con servicios dedicados. No esta desplegado en Compose. Su seguridad general permite todas las requests. |
| Riesgos | Convertirse en monolito de absorcion; doble escritura en `devices/events`; duplicidad `knowledge` vs `learning`; aprendizaje acoplado directamente a repositorios de eventos locales; tablas `core_*` paralelas. |
| Decision recomendada | **Mantener y acotar.** Declarar owner solo del dominio comercial/evidencias. Congelar nuevas funciones de `device`, `event`, `knowledge` y `learning` hasta ADRs. No borrar ni mover paquetes en P0. |

### 4.2 device-service

| Aspecto | Definicion |
|---|---|
| Proposito deseado | Registro maestro de dispositivos, identidad tecnica, ownership, configuracion operativa, firmware reportado, heartbeat y estado de salud. |
| Responsabilidades permitidas | Alta/baja logica; consulta; asociacion a owner; autenticacion tecnica; `lastSeen`; `lastHeartbeat`; estado online/offline; actividad y salud actual. |
| Responsabilidades prohibidas | Persistir el historial general de eventos; ejecutar automatizaciones; inferir patrones; almacenar conversaciones; gestionar usuarios. |
| Entidades principales | `Device`; posteriormente credencial de dispositivo y, si se necesita historial, `DeviceHealthSample` con retencion definida. |
| APIs principales | `/api/v1/devices`, `/{deviceId}`, `/{deviceId}/status`, `/{deviceId}/health`, `/{deviceId}/heartbeat`, `/{deviceId}/activity`. |
| Dependencias permitidas | Identidad/ownership de `user-service`; contratos tecnicos de `shared`; su propio esquema. |
| Dependencias prohibidas | Escritura directa en `events`; clases de `cognitaria-core-service`; proveedores IA. |
| Estado actual | Tiene CRUD, health y heartbeat sobre `devices`. El controlador usa `userId = 1`; sus rutas estan en `permitAll`. Un heartbeat de dispositivo inexistente se ignora silenciosamente mediante `findById().ifPresent`. |
| Riesgos | Suplantacion de ownership, resultado 200 para dispositivo desconocido, ausencia de credencial tecnica, modelo `Device` duplicado en `shared` y core. |
| Decision recomendada | **Owner P0 de dispositivos y heartbeat.** Estabilizar contrato, error de dispositivo desconocido y persistencia antes de ampliar funcionalidad. |

### 4.3 event-service

| Aspecto | Definicion |
|---|---|
| Proposito deseado | Recibir, validar, persistir y consultar eventos IoT inmutables con idempotencia y trazabilidad. |
| Responsabilidades permitidas | Validacion de envelope; idempotency key; persistencia append-only; consultas por dispositivo/tipo/tiempo; publicacion posterior de integraciones durables. |
| Responsabilidades prohibidas | Ser registro maestro de dispositivos; evaluar reglas; modificar estado comercial; detectar patrones de learning; confiar en eventos internos Spring para integrar procesos. |
| Entidades principales | `Event` como registro canonico en `events`; opcionalmente outbox y snapshots con ownership documentado. |
| APIs principales | `POST /api/v1/events`, `GET /api/v1/events`, `GET /api/v1/events/{eventId}`. |
| Dependencias permitidas | Validacion sincronica minima contra `device-service` o una credencial ya verificada por el adapter; contratos de envelope en `shared`; su propio repositorio. |
| Dependencias prohibidas | Clases de `automation-service`; repositorios de dispositivos; logica de recomendaciones. |
| Estado actual | Persiste `com.maximo.shared.domain.Event`; publica `EventCreatedEvent` con `ApplicationEventPublisher`; permite GET/POST publicos; la idempotencia compara identificadores y campos parciales, no una huella completa del contenido. |
| Riesgos | Evento para dispositivo desconocido puede terminar en error de integridad/500; Spring Event no llega a otro proceso; entidad JPA vive en `shared`; no hay contrato uniforme de error. |
| Decision recomendada | **Owner P0 de eventos.** Mantener `events` como fuente canonica y sustituir la integracion con automation por contrato explicito en una fase posterior. |

### 4.4 automation-service

| Aspecto | Definicion |
|---|---|
| Proposito deseado | Gestionar reglas, triggers, acciones y ejecuciones de automatizacion. |
| Responsabilidades permitidas | CRUD de reglas; evaluacion determinista; dry-run; registro de `RuleExecution`; invocacion controlada de acciones. |
| Responsabilidades prohibidas | Ser owner de eventos; autenticar dispositivos; almacenar conocimiento; seleccionar proveedores IA; depender de clases internas de event-service. |
| Entidades principales | `AutomationRule`, `RuleExecution`. |
| APIs principales | `/api/v1/automation-rules` y, cuando se defina, un endpoint interno idempotente para evaluar un evento o una suscripcion durable. |
| Dependencias permitidas | Contrato de evento versionado; `device-service` para acciones autorizadas; `user-service` para actor/rol; su propio esquema. |
| Dependencias prohibidas | `com.maximo.event.service.EventService.EventCreatedEvent`; acceso a tablas `events` o `devices`; Spring Events entre JVMs. |
| Estado actual | Tiene reglas, engine y ejecuciones. `EventReceivedListener` usa `@EventListener` y referencia una clase interna de `event-service`, aunque el POM no declara dependencia al modulo. |
| Riesgos | La automatizacion no se activa entre contenedores; referencia de compilacion no declarada; posible perdida o doble ejecucion; Compose comprueba una ruta `/api/v1/automations/health` no observada en el controlador revisado. |
| Decision recomendada | **Mantener CRUD y engine; congelar listener interservicio.** Definir contrato REST interno temporal e idempotencia antes de conectar el flujo P0. |

### 4.5 ai-gateway

| Aspecto | Definicion |
|---|---|
| Proposito deseado | Frontera controlada para proveedores IA externos/locales, politicas de seleccion, limites, auditoria de uso y adaptacion de capacidades cognitivas. |
| Responsabilidades permitidas | Provider registry; timeouts y fallback controlado; conversaciones IA; STT si se aprueba; facade hacia tools autorizadas; auditoria de llamadas IA. |
| Responsabilidades prohibidas | Ser owner de dispositivos/eventos; conservar heartbeat critico solo en memoria; implementar learning productivo; ejecutar directamente logica comercial; aceptar identidad por header no firmado. |
| Entidades principales | Conversaciones, mensajes, ejecuciones de proveedor/tool y auditoria IA. El estado ESP32 en memoria no es una entidad durable. |
| APIs principales | `/api/v1/ai/*`, `/api/v1/conversations/*`; actualmente tambien `/api/v1/bridge/esp32/*`. |
| Dependencias permitidas | APIs de `event-service`, `device-service`, `automation-service`, `user-service`; proveedores IA; persistencia propia de conversaciones. |
| Dependencias prohibidas | Escritura directa en tablas de otros servicios; entidades JPA de otros dominios; conexion directa ESP32-proveedor IA sin controles. |
| Estado actual | Contiene orquestacion de proveedores, conversaciones, tools, memoria/contexto, learning heuristico y bridge ESP32. El bridge persiste eventos por HTTP, pero el heartbeat solo actualiza memoria. Algunas fallas downstream se convierten en cuerpos con error y HTTP 200. Usa `X-User-Id` en APIs de usuario. |
| Riesgos | Servicio demasiado amplio; falsa disponibilidad; estado volatil; simulacion expuesta; duplicidad con `ai-service`; learning y feedback en memoria; suplantacion de usuario. |
| Decision recomendada | **Mantener como frontera IA y adapter temporal.** Para P0, aislar conceptualmente el bridge y enrutar heartbeat/eventos a sus owners. Congelar learning avanzado, agentes y expansion de tools. |

### 4.6 ai-service

| Aspecto | Definicion |
|---|---|
| Proposito deseado | Ninguno definitivo mientras `ai-gateway` sea la frontera elegida. Solo podria sobrevivir como adapter interno de inferencia si un ADR demuestra una separacion necesaria. |
| Responsabilidades permitidas | Durante transicion, compatibilidad con llamadas existentes y health de proveedores. |
| Responsabilidades prohibidas | Crear una segunda API publica de IA, duplicar seleccion/fallback de providers o desarrollar nuevas capacidades. |
| Entidades principales | No debe ser owner de conocimiento empresarial ni conversaciones si `ai-gateway` conserva ese ownership. |
| APIs actuales | `/api/v1/ai/query`, `/query/stream`, `/models`, `/health`. |
| Dependencias permitidas | Proveedores IA, solo si queda detras de `ai-gateway`. |
| Dependencias prohibidas | Dispositivos, eventos, automatizaciones y tablas comerciales. |
| Estado actual | Implementa proxy OpenAI/Gemini/Ollama; `ai-gateway` implementa capacidades equivalentes. Streaming devuelve texto de “no implementado” con HTTP 200. |
| Riesgos | Doble configuracion de credenciales, modelos, timeouts, fallback, costos y auditoria; dos endpoints `/api/v1/ai`; comportamiento divergente. |
| Decision recomendada | **Congelar como legacy/candidato a adapter interno.** ADR obligatorio antes de eliminarlo, integrarlo o reactivarlo. |

### 4.7 user-service

| Aspecto | Definicion |
|---|---|
| Proposito deseado | Gestionar usuarios, roles, autenticacion, sesiones/tokens, ownership y autorizacion de recursos. |
| Responsabilidades permitidas | JWT/OIDC; roles y permisos; relacion usuario-cliente/tenant; resolucion de principal; service accounts. |
| Responsabilidades prohibidas | Dispositivos, eventos, reglas, conversaciones o datos comerciales fuera de referencias de ownership. |
| Entidades principales | `User`, `Role`, `Permission`, `Membership`, `ServiceIdentity`; las credenciales de dispositivo pueden pertenecer a `device-service`. |
| APIs principales deseadas | Login/token si no se delega a un IdP; perfil; roles; memberships; introspeccion interna limitada. |
| Dependencias permitidas | Proveedor de identidad o almacenamiento propio; contratos de seguridad en `shared`. |
| Dependencias prohibidas | Acceso directo a tablas de negocio; confianza en `X-User-Id`. |
| Estado actual | Solo expone `/api/v1/users/health` y declara que JWT/RBAC esta pendiente. No aparece desplegado en Compose. |
| Riesgos | No hay identidad confiable ni enforcement de ownership; servicios usan usuario fijo o header manipulable. |
| Decision recomendada | **Capacidad P0 faltante.** Implementar el minimo de autenticacion/autorizacion despues del baseline y de definir el ADR de identidad. |

### 4.8 shared

| Aspecto | Definicion |
|---|---|
| Proposito deseado | Primitivas tecnicas estables: error base, correlation ID, contratos de envelope, seguridad comun y utilidades sin negocio. |
| Responsabilidades permitidas | Tipos de contrato versionados y sin persistencia; excepciones base; convenciones de headers; serializacion comun. |
| Responsabilidades prohibidas | Entidades JPA, repositorios, reglas de negocio, ownership de tablas o DTOs internos de un servicio. |
| Entidades principales deseadas | Ninguna entidad de negocio persistente. |
| APIs principales | No aplica; es libreria. |
| Dependencias permitidas | Librerias tecnicas minimas. |
| Dependencias prohibidas | Dependencias hacia servicios; acceso a base de datos; logica de Device/Event. |
| Estado actual | Contiene entidades JPA `Device` y `Event`, `EventDTO` y otros tipos compartidos. El parent Maven tambien hereda dependencias pesadas a todos los modulos. |
| Riesgos | Acoplamiento de esquema y despliegue; cambios de un dominio fuerzan recompilacion multiple; ownership invisible; entidades duplicadas. |
| Decision recomendada | **Congelar nuevas entidades.** En refactor gradual, dejar solo contratos tecnicos; no mover las entidades actuales antes de validar build y consumidores. |

### 4.9 learning-service futuro

| Aspecto | Definicion |
|---|---|
| Proposito deseado | Gestionar observaciones, feedback, patrones candidatos, insights, recomendaciones, datasets y trazabilidad de aprendizaje supervisado. |
| Responsabilidades permitidas | Captura de evidencia derivada; revision humana; lineage; versionado de datasets/features; recomendaciones no ejecutables automaticamente. |
| Responsabilidades prohibidas | Ingerir eventos como owner; ejecutar automatizaciones; operar dispositivos; entrenar/desplegar modelos avanzados en P0. |
| Entidades principales futuras | `LearningObservation`, `FeedbackEntry`, `Insight`, `PatternCandidate`, `RecommendationCandidate`, `DatasetDefinition`, `FeatureDefinition`. |
| APIs principales futuras | Observaciones, feedback, insights, recomendaciones y datasets con estados de revision. |
| Dependencias permitidas | Lectura contractual desde eventos, pilotos y conversaciones; almacenamiento propio; exportacion analitica. |
| Dependencias prohibidas | Acceso directo a repositorios de otros servicios; generacion de acciones sin aprobacion; IA avanzada prematura. |
| Estado actual | No existe como modulo Maven ni contenedor. Hay implementaciones parciales en `cognitaria-core-service` y `ai-gateway`, y esquemas `learning_*`, `core_learning_*` y `cle_*`. |
| Riesgos | Crear otro servicio aumentaria la duplicidad antes de definir fuente canonica, calidad y lifecycle. |
| Decision recomendada | **No crear en P0.** ADR posterior debe elegir modulo interno o servicio independiente. Congelar las implementaciones actuales salvo captura minima necesaria y durable. |

### 4.10 bridge / ESP32 adapter

| Aspecto | Definicion |
|---|---|
| Proposito deseado | Adaptar autenticacion, rate limiting y protocolo del ESP32 a contratos internos de dispositivo y evento. |
| Responsabilidades permitidas | Verificar identidad tecnica; normalizar envelope; propagar correlation ID; invocar `device-service` y `event-service`; mapear errores. |
| Responsabilidades prohibidas | Ser fuente canonica de heartbeat; guardar negocio solo en memoria; llamar proveedores IA directamente; ejecutar reglas; ocultar fallos downstream. |
| Entidades principales | Ninguna de negocio; request/response de borde y estado tecnico efimero no critico. |
| APIs principales actuales | `/api/v1/bridge/esp32/heartbeat`, `/events`, `/message`, `/audio`, `/status`, `/simulate`. |
| Dependencias permitidas | `device-service`, `event-service`, metricas/logging y, para capacidades aprobadas, `ai-gateway`. |
| Dependencias prohibidas | Base de datos compartida; acceso directo del firmware a proveedores IA; memoria como unica persistencia. |
| Estado actual | Esta embebido en `ai-gateway`. Eventos se reenvian a `event-service`; heartbeat se queda en `AtomicReference`. |
| Riesgos | Perdida de estado al reiniciar; status inconsistente con `devices`; HTTP 200 ante fallo; mezcla IoT/IA; endpoint de simulacion expuesto. |
| Decision recomendada | **Mantener embebido durante P0, con limite conceptual.** No crear otro microservicio todavia. Separarlo solo si seguridad, escalado o lifecycle lo justifican. |

### 4.11 Capacidades faltantes para P0

No se recomienda crear mas microservicios antes del baseline. Si son necesarias,
estas capacidades deben implementarse en los owners existentes:

- autenticacion y autorizacion minima en `user-service`;
- contrato comun de errores y correlation ID, sin entidades JPA, en `shared`;
- persistencia de heartbeat en `device-service`;
- ingestion canonica e idempotente en `event-service`;
- endpoint interno explicito para automation o polling temporal trazable;
- auditoria local por servicio y consulta agregada posterior;
- lectura real para dashboard mediante APIs existentes o una fachada liviana;
- migraciones versionadas y ownership de esquema.

## 5. Matriz de ownership por dominio

| Dominio | Servicio dueño recomendado | Consumidores | Estado actual | Problema detectado | Accion recomendada |
|---|---|---|---|---|---|
| Usuarios | `user-service` | Todos | Placeholder; tabla `users` existe | No hay JWT/RBAC real | Implementar identidad minima despues del baseline |
| Roles/permisos | `user-service` | Todos | No implementado | Usuario fijo y headers manipulables | Definir RBAC y claims |
| Dispositivos | `device-service` | gateway, events, automation, dashboard | Duplicado en `shared`, `device-service` y core | Varios modelos y tablas | Declarar `devices` canonica; congelar `core_devices` |
| Credencial tecnica | `device-service` | ESP32 adapter | API key parcial en gateway/config | Credencial global/configurada, no lifecycle por device | ADR y token/API key por dispositivo |
| Heartbeat | `device-service` | gateway, dashboard | Bridge en memoria; endpoint durable no conectado | Reinicio pierde estado | Bridge llama heartbeat canonico |
| Eventos | `event-service` | automation, core, learning, dashboard | `events` y `core_device_events` | Doble ingestion y modelos distintos | `events` canonica; core consume API |
| Automatizaciones | `automation-service` | gateway, dashboard | CRUD/engine existentes | Activacion interproceso rota | Conservar owner y definir contrato |
| Ejecuciones | `automation-service` | auditoria, dashboard | `rule_executions` existe | Riesgo de no registrar por listener inoperante | Idempotency key y estado durable |
| Conversaciones IA | `ai-gateway` | frontend, auditoria | Persistencia implementada | `X-User-Id`; ownership debil | JWT y autorizacion por conversacion |
| Proveedores IA | `ai-gateway` | conversaciones/tools | Duplicado con `ai-service` | Dos configuraciones y APIs | Congelar `ai-service`; ADR |
| Observaciones | Futuro learning; owner provisional congelado en core | core, analytics | `learning_observations`, `core_learning_observations`, `cle_learning_observations` | Triple modelo | No ampliar; elegir uno por ADR |
| Insights | Futuro learning | core, dashboard | Core/learning/gateway heuristico | Multiples significados y persistencias | Definir lifecycle y revision humana |
| Evidencias | `cognitaria-core-service` | learning, analytics | `project_evidence` y `core_validation_evidence` | Dos esquemas comerciales | Core owner P0; ADR de migracion |
| Pilotos | `cognitaria-core-service` | dashboard, learning | `pilot_projects` y `core_pilots` | Doble esquema | Core owner P0; congelar el paralelo |
| Clientes potenciales | `cognitaria-core-service` | dashboard, analytics | `organizations/customer_contacts` y `core_potential_customers` | Semantica cliente vs prospecto no resuelta | ADR de customer/account model |
| Cartas de intencion | `cognitaria-core-service` | dashboard, auditoria | `letters_of_intent` y `core_letters_of_intent` | Duplicidad de tablas | Elegir tabla canonica antes de datos reales |
| Metricas operativas | Cada servicio | dashboard/monitoring | Actuator desigual | Sin convencion comun | Health/metrics por servicio |
| Metricas de piloto | `cognitaria-core-service` | learning, analytics | `pilot_metrics` y `core_pilot_metrics` | Duplicidad | Core owner P0 |
| Dashboard | Frontend como consumidor; ningun owner de datos | Usuarios | Datos semilla | Puede mostrar estado falso | Sustituir seed por APIs reales |
| Auditoria | Cada servicio para sus acciones; agregacion futura | seguridad/operacion | `audit_logs`, `ai_tool_audit_log` y logs parciales | Ownership y formato ambiguos | Envelope comun y escritura local |
| Health checks | Cada servicio; gateway agrega | Compose/operacion | Rutas heterogeneas | Checks pueden no probar readiness real | Actuator health/readiness uniforme |
| Datasets/features | Futuro learning/data platform | analytics/ML | `ml_*`, `fs_*`, `cle_*` | Tres catalogos potenciales | No poblar hasta ADR de Feature Store |

## 6. Duplicidades detectadas

### 6.1 Dispositivos

- `com.maximo.shared.domain.Device` mapea `devices`.
- `com.maximo.device.entity.Device` mapea la misma tabla `devices` con un campo
  adicional `lastHeartbeat` y comportamiento diferente.
- `cognitaria-core-service` define `Device`, `DeviceHealth`,
  `DeviceConfiguration` y `DeviceFirmware` sobre tablas `core_*`.
- Hay APIs `/api/v1/devices` tanto en `device-service` como en core.

**Decision:** `device-service` debe ser el owner. Los modelos de `shared` y core se
congelan hasta conocer consumidores y migracion.

### 6.2 Eventos

- `event-service` usa `com.maximo.shared.domain.Event` sobre `events`.
- core usa `DeviceEvent` sobre `core_device_events`.
- Ambos exponen `/api/v1/events`.
- El learning interno de core cuenta evidencia consultando directamente
  `DeviceEventRepository`, no el owner recomendado.

**Decision:** `event-service/events` debe ser canonico. Core debe consumir un
contrato de consulta, no mantener otra ingestion P0.

### 6.3 Tablas y ownership ambiguo

Las 88 declaraciones incluyen familias superpuestas:

- comercial: `pilot_projects`/`core_pilots`,
  `pilot_metrics`/`core_pilot_metrics`,
  `project_evidence`/`core_validation_evidence`,
  `letters_of_intent`/`core_letters_of_intent`;
- learning: `learning_observations`, `core_learning_observations`,
  `cle_learning_observations`;
- decisiones/insights: `ai_decisions`, `core_decision_records`,
  `cle_decision_records`, `core_insights`, `cle_insights`;
- feedback: `feedback_events`, `chat_feedback`, `cle_feedback_entries` y memoria
  volatil de `ai-gateway`;
- ML/data: `ml_datasets/ml_features`, `fs_*`,
  `cle_dataset_records/cle_feature_records`;
- operativo: `devices/events` y `core_devices/core_device_events`.

La presencia de tablas no autoriza su uso. Cada familia necesita owner, politica
de retencion, migracion versionada y estado `active`, `legacy` o `reserved`.

### 6.4 IA

- `ai-service` implementa proxy y health de OpenAI, Gemini y Ollama.
- `ai-gateway` implementa provider registry, fallback, modelos, STT,
  conversaciones y tools.
- Ambos publican rutas bajo `/api/v1/ai`.

**Decision:** `ai-gateway` es la frontera recomendada. `ai-service` queda
congelado hasta ADR de legacy vs adapter interno.

### 6.5 DTOs y contratos

- `EventDTO` reside en `shared`, ligado a la entidad JPA compartida.
- Los envelopes ESP32, `EventDTO` y `ReceiveDeviceEventRequest` de core no tienen
  una definicion canonica comun.
- Existen `DeviceDTO` y modelos de respuesta distintos en core.
- Core duplica `CreateObservationRequest`, `CreateInsightRequest` y
  `CreateDecisionRequest` entre `knowledge` y `learning`.
- No hay un contrato de error comun para todos los servicios.
- La misma ruta base tiene semanticas distintas en servicios diferentes:
  `/api/v1/events`, `/api/v1/devices`, `/api/v1/learning` y `/api/v1/ai`.

**Decision:** versionar contratos externos y compartir solo envelopes estables,
no DTOs internos ni entidades.

### 6.6 Dashboard semilla vs backend real

`frontend/jarvis-web/src/shared/services/platformSeed.ts` mantiene una realidad
paralela para dispositivos, eventos, health y pilotos. Esto no es una simple
duplicacion visual: puede producir una demo exitosa mientras la integracion real
esta fallando.

**Decision:** mantener claramente marcado como fixture hasta Fase 5 y eliminarlo
del flujo activo cuando existan APIs P0 verificadas.

## 7. Comunicacion entre servicios

### 7.1 Regla P0

- REST interno es aceptable temporalmente para el MVP.
- Cada llamada debe tener timeout, correlation ID, autenticacion de servicio,
  idempotencia cuando aplique y mapeo correcto de errores.
- El evento recibido debe persistirse antes de disparar efectos.
- Spring Events solo se usa dentro de un proceso.
- No se introduce Kafka, RabbitMQ o MQTT hasta justificar volumen, latencia,
  replay y operacion.
- Una evolucion posterior puede usar outbox + broker, conservando contratos
  versionados.

| Origen | Destino | Tipo P0 | Contrato esperado | Riesgo actual | Recomendacion |
|---|---|---|---|---|---|
| ESP32 | bridge | HTTPS REST | Device auth + envelope versionado | Credencial y errores parciales | Mantener adapter, endurecer auth |
| bridge | `device-service` | REST interno | `POST /devices/{id}/heartbeat` idempotente | No se realiza; estado en memoria | Conectar en Fase 4 |
| bridge | `event-service` | REST interno | `POST /events`, event ID unico | Falla puede devolverse como 200 | Propagar 4xx/5xx |
| `event-service` | `automation-service` | REST interno temporal o polling con cursor | Evaluate-event con idempotency key | Spring Event no cruza JVM | Sustituir en Fase 6 |
| `automation-service` | `device-service` | REST interno | Accion autorizada y auditable | Abstracciones no conectadas | Definir solo acciones P0 |
| frontend | `ai-gateway`/nginx | HTTPS REST | JWT + contratos publicos | `X-User-Id` y seed | Introducir JWT y APIs reales |
| `ai-gateway` | proveedores IA | HTTPS | Request normalizado, timeout, costo/auditoria | Duplicado con `ai-service` | Unificar frontera por ADR |
| core | `event-service` | REST de consulta | Eventos por device/tipo/rango | Core usa repositorio propio | Migracion gradual, sin doble escritura |
| futuro learning | owners de evidencia | REST/batch/eventos durables | Referencias inmutables y lineage | Acceso directo/local y esquemas multiples | Esperar ADR y datos confiables |

### 7.2 Evolucion posterior

La mensajeria real se justificara cuando se necesite desacoplar latencia,
procesar reintentos, soportar multiples consumidores o reproducir eventos. La
ruta recomendada es:

1. persistencia del evento y outbox en una transaccion;
2. publicador de outbox;
3. broker administrado;
4. consumidores idempotentes;
5. dead-letter queue y metricas;
6. versionado compatible del envelope.

## 8. Seguridad minima entre servicios

1. Prohibir `X-User-Id` como fuente confiable de identidad. Puede existir solo
   como header interno derivado y sobrescrito por un gateway autenticado.
2. Usuarios: JWT firmado u OIDC con `sub`, tenant/customer, roles, expiracion,
   issuer y audience verificadas.
3. Dispositivos: API key individual hasheada, token firmado o certificado por
   dispositivo. Nunca una credencial global embebida como unica identidad.
4. Servicios internos: mTLS, JWT de service account o token interno rotatable.
   No confiar solo en la red Docker.
5. Aplicar ownership en repositorio/caso de uso, no solo en el frontend.
6. CORS con origenes explicitos por ambiente; sin wildcard con credenciales.
7. No imprimir tokens, API keys, audio sensible ni payloads personales en logs.
8. No exponer stack traces, SQL, nombres internos o secretos en respuestas.
9. Deshabilitar o proteger `/simulate`, Swagger y detalles de Actuator en
   ambientes no locales.
10. Separar liveness de readiness. Un proceso vivo no esta listo si su base de
    datos o dependencia critica no funciona.
11. El estado actual `permitAll` de core, devices y events es aceptable solo como
    deuda local documentada, no como configuracion cloud/productiva.
12. Los defaults de credenciales MySQL y providers observados deben reemplazarse
    por secretos de ambiente antes de cualquier despliegue compartido.

## 9. Manejo de errores

### 9.1 Contrato minimo

Todos los servicios deben converger a una respuesta equivalente a:

```json
{
  "timestamp": "2026-06-13T12:00:00Z",
  "status": 404,
  "code": "DEVICE_NOT_FOUND",
  "message": "Device was not found",
  "correlationId": "uuid",
  "path": "/api/v1/devices/esp32_01/heartbeat"
}
```

No debe incluir stack trace ni excepcion interna.

### 9.2 Mapeo requerido

| Condicion | HTTP |
|---|---:|
| Payload o validacion invalida | 400 |
| Credencial ausente/invalida | 401 |
| Actor autenticado sin permiso/ownership | 403 |
| Dispositivo, evento o recurso inexistente | 404 |
| Replay incompatible o conflicto de estado | 409 |
| Rate limit | 429 |
| Timeout/downstream no disponible | 502/503/504 segun causa |
| Error no controlado | 500 |

Reglas adicionales:

- un dispositivo desconocido debe producir el mismo codigo y semantica en
  bridge, `device-service` y `event-service`;
- un replay con el mismo event ID y mismo contenido puede devolver el resultado
  idempotente; el mismo ID con contenido distinto debe ser `409`;
- `accepted: false` no puede viajar con HTTP 200 salvo que el contrato represente
  explicitamente una operacion asincrona aceptada, lo cual no ocurre hoy;
- errores downstream se registran internamente con correlation ID y se mapean
  sin filtrar URLs, secretos ni stack traces;
- los handlers parciales existentes en core y conversaciones del gateway no
  sustituyen un estandar transversal.

## 10. Observabilidad y health checks

### 10.1 Minimo por servicio

- `/actuator/health/liveness` para proceso vivo;
- `/actuator/health/readiness` para base de datos y dependencias criticas;
- `/actuator/info` con servicio, version, commit y build time cuando exista
  build reproducible;
- metricas de requests, latencia, errores, pool DB y llamadas downstream;
- logs JSON o key-value con `timestamp`, `level`, `service`, `environment`,
  `correlationId`, `traceId`, `actorType`, `actorId`, `deviceId` cuando aplique;
- propagacion de `X-Correlation-Id` generado por el borde si no existe;
- redaccion de secretos y datos sensibles;
- auditoria separada de logs de diagnostico.

### 10.2 Hallazgos actuales

- Actuator no esta configurado de forma uniforme.
- El health check de `device-service` en Compose consulta la lista de
  dispositivos, no un endpoint de readiness.
- El health check de `automation-service` apunta a
  `/api/v1/automations/health`, ruta no identificada en el controlador revisado.
- `ai-service` usa un health funcional de providers mientras otros servicios
  usan Actuator.
- `user-service` y core no estan en Compose.
- `ai-gateway` agrega estados downstream en cuerpos de respuesta, pero una
  degradacion puede seguir pareciendo HTTP exitosa.
- Hay logging `DEBUG` general y SQL `DEBUG/TRACE` en configuracion base de
  `event-service`; esto puede exponer datos y degradar rendimiento.
- Existen `traceId`/`correlationId` en flujos concretos de gateway/core, pero no
  una politica transversal.

### 10.3 Estado durable de dispositivo

La fuente operativa debe ser `device-service`:

- `lastHeartbeat`: instante del ultimo heartbeat autenticado y persistido;
- `lastSeen`: ultima interaccion valida;
- estado calculado online/offline con umbral configurable;
- version de firmware y salud reportada;
- opcionalmente historial de muestras con retencion.

El bridge puede mantener cache efimero, pero nunca ser la unica fuente.

## 11. Plan de refactor gradual

### Fase 0 — Documentacion y commit base

- Revisar `.gitignore`.
- Agregar Maven Wrapper.
- Validar builds.
- Crear commit base.
- Configurar remote oficial.
- Crear rama P0.

**Salida:** baseline identificable. No iniciar refactor de ownership antes de
esta salida.

### Fase 1 — Build reproducible

- Maven Wrapper.
- Build completo de backend.
- Build del frontend.
- Validacion de Docker Compose minimo.
- Registrar fallos reales sin declarar exito prematuro.

### Fase 2 — Contratos P0

- Contrato versionado de device heartbeat.
- Contrato versionado de event ingestion.
- Semantica de idempotencia.
- Manejo uniforme de errores.
- OpenAPI/API docs verificadas.
- Correlation ID.

### Fase 3 — Seguridad minima

- Reemplazar `X-User-Id` como identidad.
- Proteger servicios internos.
- JWT para usuarios.
- API key/token firmado por dispositivo.
- Ownership y roles en casos de uso.

### Fase 4 — Heartbeat durable

- El bridge invoca `device-service`.
- Persistir `lastHeartbeat` y `lastSeen`.
- Error uniforme para dispositivo desconocido.
- Consultar estado real.
- Reflejar estado real en dashboard.

### Fase 5 — Dashboard real

- Sustituir `platformSeed.ts` en el flujo activo.
- Consumir APIs reales.
- Mostrar dispositivos, heartbeat, eventos y degradaciones reales.
- Mantener fixtures solo para tests/storybook claramente aislados.

### Fase 6 — Automation entre procesos

- Retirar del flujo la expectativa de Spring Events entre servicios.
- Implementar REST interno temporal o consumidor durable.
- Registrar ejecuciones e idempotency key.
- Definir reintentos, timeout y estado de fallo.

### Fase 7 — Learning Engine

- Decidir mediante ADR si sera modulo interno o servicio.
- Elegir esquema canonico y lifecycle de observaciones/insights.
- Conectarlo solo despues de eventos confiables.
- No entrenar modelos ni automatizar recomendaciones en esta fase.

## 12. Orden de implementacion P0

1. Revisar `.gitignore`.
2. Agregar Maven Wrapper.
3. Ejecutar y corregir build backend.
4. Ejecutar y corregir build frontend.
5. Crear commit base.
6. Configurar remote oficial.
7. Crear rama especifica P0 sin tocar `main`.
8. Uniformar health checks.
9. Corregir errores HTTP y contrato de error.
10. Hacer durable device heartbeat.
11. Estabilizar event ingestion e idempotencia.
12. Conectar dashboard real.
13. Implementar seguridad minima.
14. Validar Docker Compose real.
15. Ejecutar demo local reproducible.

Dependencias del orden:

- no corregir ownership masivamente antes de conocer el resultado del build;
- no conectar dashboard como fuente de verdad antes de heartbeat/eventos;
- no conectar learning antes de asegurar calidad y trazabilidad;
- no ampliar IA ni tools antes de identidad y autorizacion.

## 13. Riesgos abiertos

1. No hay evidencia de build exitoso del reactor Maven ni de cada servicio.
2. `automation-service` referencia una clase de `event-service` sin dependencia
   declarada y usa un mecanismo que no cruza procesos.
3. El heartbeat del bridge se pierde al reiniciar `ai-gateway`.
4. Fallos downstream pueden presentarse como HTTP 200.
5. Dispositivos desconocidos tienen comportamiento diferente o silencioso.
6. `X-User-Id`, usuarios fijos y `permitAll` permiten suplantacion/acceso no
   autorizado.
7. Servicios internos y endpoints de simulacion/documentacion no tienen
   proteccion suficiente.
8. El dashboard semilla puede ocultar fallos del sistema real.
9. Core, user-service y Learning Engine no estan desplegados en Compose.
10. El health check de automation puede apuntar a una ruta inexistente.
11. Existen modelos JPA duplicados para `devices` y ownership duplicado de
    eventos.
12. Los dominios comerciales y cognitivos tienen tablas paralelas sin estrategia
    de migracion.
13. Flyway esta deshabilitado mientras Compose aplica scripts globales de
    inicializacion.
14. El parent Maven hereda dependencias pesadas a todos los modulos y puede
    ocultar acoplamientos.
15. Logs DEBUG/SQL TRACE pueden exponer datos o impactar rendimiento.
16. No existe politica uniforme de correlation ID, auditoria, retencion ni
    clasificacion de datos.
17. La idempotencia de eventos no verifica una huella canonica completa.
18. `ai-service` y `ai-gateway` duplican providers y configuracion.
19. Learning/knowledge esta duplicado dentro de core y parcialmente en gateway.
20. No hay remote oficial, commit base ni rama P0, por lo que no existe punto de
    retorno confiable.
21. Gran parte del producto sigue sin versionar.
22. Las conclusiones de runtime siguen pendientes porque no se ejecutaron builds
    ni pruebas por restriccion de esta fase.

## 14. Decisiones pendientes

Se recomiendan los siguientes ADRs, en este orden:

1. **ADR: baseline y estrategia de versionado.** Remote, commit base, ramas y
   politica de cambios.
2. **ADR: legacy vs core.** Que modulos existentes son productivos, legacy,
   experimentales o reservados.
3. **ADR: ownership de dispositivos.** `device-service` como owner y plan para
   `shared.Device`/`core_devices`.
4. **ADR: ownership de eventos.** `event-service/events` como fuente canonica y
   plan para `core_device_events`.
5. **ADR: comunicacion interservicios.** REST P0, outbox y criterios para broker.
6. **ADR: heartbeat durable.** Modelo, umbral online, historial y retencion.
7. **ADR: autenticacion de dispositivos.** API key individual, JWT tecnico o
   certificados, rotacion y revocacion.
8. **ADR: identidad de usuarios y servicios.** IdP/JWT, roles, tenant y service
   accounts.
9. **ADR: frontera IA.** `ai-gateway` vs `ai-service`, proveedores, costos,
   auditoria y compatibilidad.
10. **ADR: estrategia de Learning Engine.** Modulo interno vs servicio, esquema
    canonico y lifecycle humano.
11. **ADR: knowledge vs learning en core.** Consolidacion futura sin doble
    escritura.
12. **ADR: dashboard real vs datos semilla.** Fuente de verdad, fixtures y
    estrategia de degradacion.
13. **ADR: ownership de esquema y migraciones.** Flyway por servicio, tablas
    legacy y eliminacion futura de duplicidades.
14. **ADR: contrato de errores y observabilidad.** Error envelope, correlation
    ID, logs, metricas y health/readiness.

Hasta aprobar estos ADRs, se aplican las siguientes restricciones:

- no desarrollar un `learning-service`;
- no ampliar `ai-service`;
- no crear nuevas tablas de dispositivos, eventos, learning, datasets o
  features;
- no agregar consumidores basados en Spring Events entre servicios;
- no conectar nuevas pantallas a datos semilla como si fueran productivos;
- no borrar servicios ni tablas sin inventario, build, backup y plan de
  migracion.

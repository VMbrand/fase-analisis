# Guía oficial de reorganización backend — Cognitaria Systems / Máximo Core

**Estado:** propuesta normativa para aprobación  
**Corte de evidencia:** 2026-07-12  
**Repositorio auditado:** `MPV`  
**Rama observada:** `docs/HU-000-CAVY-industrial-workflow`  
**Remote observado:** `origin` → `VMbrand/fase-analisis`  
**Decisión principal:** evolucionar el monorepo modular existente; no reescribir ni distribuir prematuramente.

## 1. Resumen ejecutivo

Cognitaria debe iniciar como un **monolito modular desplegable por componentes**, con límites DDD y puertos hexagonales estrictos. La separación lógica precede a la separación física. MySQL continúa como sistema de registro hasta que un ADR aprobado justifique otra decisión.

La plataforma actual contiene activos rescatables: `jarvis-web`, `ai-gateway`, `device-service`, `event-service`, `cognitaria-core-service`, firmware ESP32, scripts MySQL y documentación. No está demostrado que el MVP esté listo. Identidad, aislamiento multi-tenant, autorización por recurso, operación reproducible, datos reales y validación física continúan incompletos.

Orden oficial de trabajo:

1. cerrar Gate 0 y el inventario real;
2. aprobar ADRs de límites y transición legacy;
3. reducir `shared` a tipos transversales estables;
4. implementar identidad real;
5. imponer tenant/organization/site ownership;
6. estabilizar Device y Event sin romper contratos ESP32;
7. encerrar AI Gateway tras políticas, auditoría y permisos;
8. construir el flujo veterinario mínimo en Core;
9. conectar frontend exclusivamente a datos identificados por procedencia;
10. agregar observabilidad, CI/CD y piloto físico antes de extraer microservicios.

## 2. Diagnóstico de la situación actual

### 2.1 Evidencia verificada en el repositorio

| Activo | Estado al corte | Evidencia / lectura oficial |
|---|---|---|
| Monorepo Maven Java 21 / Spring Boot 3.3 | Real, parcial | Ocho módulos declarados en `backend/pom.xml` |
| `cognitaria-core-service` | Real, activo, sobredimensionado | 214 fuentes Java; contiene negocio, validación, learning y duplicados Device/Event |
| `ai-gateway` | Real, activo, parcial | 70 fuentes; proveedores, bridge, tools y entidades JPA de conversación |
| Conversaciones persistentes | Implementadas en código, validación operativa pendiente | `ChatConversation`, `ChatMessage`, repositorios JPA e idempotencia |
| `device-service` | Real, activo, fundación legacy | 7 fuentes; CRUD/seguridad abierta; falta modelo hexagonal completo |
| `event-service` | Real, activo, fundación legacy | 6 fuentes; registro básico; seguridad abierta; falta proyección/outbox |
| `user-service` | Placeholder | 2 fuentes; health/application, sin login/JWT/RBAC funcional |
| `shared` | Real, riesgoso | 3 fuentes; comparte modelos `Device`/`Event`, lo que acopla dominios |
| `automation-service` | Legacy congelado | Reactor completo falla según Gate 0; exclusión formal existente |
| `ai-service` | Legacy/mock congelado | Segunda frontera IA; no debe ampliarse ni ejecutarse en el piloto |
| `integration-service` | Futuro, inexistente | No es módulo del reactor actual |
| `jarvis-web` | Real, compila, parcial | Consume gateway, pero varias vistas usan `platformSeed` |
| Firmware ESP32 | Real, compila según baseline | Firmware actual monolítico; validación física y estructura objetivo pendientes |
| MySQL | Real, sistema de registro | Scripts incrementales Docker; gobierno Flyway aún no consolidado |
| CI/CD y despliegue | Parcial | Compose valida sintaxis; no prueba runtime completo ni servidor piloto |
| ML/RAG/Big Data  | Documentado/futuro | Esquemas y documentos no equivalen a pipelines productivos |

### 2.2 Semáforo obligatorio de procedencia

Todo endpoint, pantalla, dataset y demo debe marcarse como uno de estos estados:

- `REAL`: persiste y recupera datos del sistema de registro con prueba.
- `PARCIAL`: camino real incompleto, con limitación visible.
- `MOCK`: respuesta simulada de un adaptador.
- `SEED`: dato precargado identificable y separable.
- `LEGACY`: compatible temporalmente, congelado y con retiro gobernado por ADR.
- `DOCUMENTADO`: diseño sin implementación demostrada.
- `FUTURO`: fuera del alcance aprobado.

Está prohibido presentar `MOCK`, `SEED`, `DOCUMENTADO` o `FUTURO` como capacidad operativa.

### 2.3 Riesgos críticos

1. `permitAll`, `X-User-Id` y usuario de desarrollo impiden aislamiento real.
2. Device/Event están duplicados entre servicios legacy y Core.
3. El POM padre impone dependencias a todos los módulos y difumina límites.
4. Los scripts SQL no constituyen todavía una política de migración reproducible.
5. El dashboard combina APIs y seeds; la procedencia no siempre es obvia.
6. El bridge ESP32 concentra demasiadas responsabilidades y usa una credencial esperada global.
7. `automation-service` rompe el reactor completo.
8. Documentación histórica contradictoria puede confundirse con el estado del runtime.

## 3. Dirección arquitectónica oficial

### 3.1 Estilo de despliegue de esta fase

Se adopta un **monorepo y monolito modular distribuible**: varios procesos pueden existir por compatibilidad, pero los límites se gobiernan como bounded contexts. No se introduce broker, service mesh, Kubernetes, event sourcing integral ni bases por servicio en esta fase.

Principios:

- Core gobierna reglas de negocio; no absorbe sensores, identidad ni proveedores IA.
- Cada contexto es dueño de sus reglas y tablas. El acceso cruzado ocurre por puertos/contratos, nunca por repositorios ajenos.
- MySQL puede ser una instancia compartida inicialmente, con schemas/tablas y cuentas lógicas controladas.
- REST síncrono resuelve el camino crítico inicial; eventos registrados y outbox se introducen de forma incremental.
- Ningún dominio depende de Spring, JPA, HTTP o clases de otro servicio.
- Las extracciones futuras se deciden con métricas: carga, autonomía del equipo, ciclo de despliegue, seguridad y fallo aislable.

### 3.2 Dependencias permitidas

```text
interfaces -> application -> domain
infrastructure -> application ports + domain
domain -> Java puro

ESP32 -> Device ingress / AI Gateway bridge permitido -> backend
Frontend -> BFF/API pública -> casos de uso
Core -> puertos Event/Document/Integration/Identity
AI Gateway -> puertos Identity/Conversation/Tool/Core; nunca repositorios de Core
```

No se permiten ciclos, acceso directo de ESP32 a proveedores IA, ni acceso del frontend a secretos o tablas.

## 4. Mapa de la red neuronal Cognitaria

| Región funcional | Dueño | Entrada | Salida | Memoria/contrato | Regla de aislamiento |
|---|---|---|---|---|---|
| Corteza ejecutiva | Core | comandos de negocio autenticados | resultados y eventos de negocio | tablas Core + REST/eventos | no interpreta lenguaje ni administra dispositivos |
| Identidad | User | credenciales/refresh | principal autenticado y claims | usuarios, roles, sesiones | es la única autoridad de identidad |
| Sistema sensorial | ESP32 + Device | heartbeat/evento físico | estado normalizado | Device REST v1 | dispositivo no decide negocio ni IA |
| Sistema nervioso | Event | eventos aceptados | log/proyecciones | envelope v1 + event log | no ejecuta reglas de negocio |
| Lenguaje | AI Gateway | mensaje/contexto permitido | respuesta/sugerencia/tool request | chat, agent run, tool call | no toma decisiones autónomas |
| Memoria operativa | MySQL | transacciones por contexto | estado durable | migraciones versionadas | acceso por adaptador propietario |
| Integración | futuro Integration + n8n | solicitud aprobada/webhook | mensaje/resultado | contratos idempotentes | n8n orquesta; backend gobierna |
| Documental | módulo Core, futuro servicio | archivo/metadatos | evidencia recuperable | blob + metadatos | binario separado de dominio y con ACL |
| Económico | Core inicialmente | venta/pago/factura base | comprobante/evento | ventas e inventario | facturación fiscal requiere ADR/proveedor |
| Aprendizaje | futuro Learning | datasets consentidos | modelo/recomendación versionada | catálogo, lineage, evaluaciones | nunca aprende de datos no consentidos |
| Observación interna | transversal | logs/métricas/trazas | alertas/evidencia | correlation ID | no registrar secretos ni contenido sensible por defecto |

La metáfora se vuelve arquitectura mediante ownership, contratos versionados, idempotencia, trazabilidad y pruebas de consumidor. “Una sola unidad” significa flujo coherente, no base de datos sin fronteras.

## 5. Servicios actuales y futuros

| Servicio | Decisión ahora | Ownership | Extracción futura |
|---|---|---|---|
| `cognitaria-core-service` | conservar y reenfocar | tenant, organización, sede y veterinaria; inventario/ventas/documentos base por fases | Document, Billing e Inventory solo al justificarlo |
| `ai-gateway` | conservar, proteger y refactorizar por estrangulamiento | conversaciones, proveedores, políticas, tools y auditoría IA | ya tiene límite desplegable; no subdividir |
| `device-service` | conservar contrato, refactorizar internamente | registro, credencial, heartbeat, estado, asignación, revocación | candidato natural cuando sea estable |
| `event-service` | conservar contrato, refactorizar internamente | event log, tipos, consultas recientes, proyecciones | candidato cuando volumen/retención lo exijan |
| `user-service` | completar antes de negocio sensible | autenticación, RBAC, sesiones, principal | puede mantenerse proceso propio |
| `shared` | reducir a shared kernel mínimo | IDs, envelope, errores y contexto de seguridad estables | librería versionada, no dominio compartido |
| `automation-service` | congelar legacy | ninguno nuevo | reemplazo o retiro solo mediante ADR |
| `ai-service` | congelar legacy/mock | ninguno nuevo | retirar del runtime tras ADR y prueba de consumidores |
| `integration-service` | no crear aún | futuro: canales/webhooks/integraciones | crear en Fase 11 si existe integración real aprobada |
| `document-service` | no crear aún | documentos viven como módulo Core | extraer por almacenamiento/retención/ACL |
| `billing-service` | no crear aún | ventas/billing base viven en Core | extraer por regulación y proveedor fiscal |
| `learning-service` | no crear aún | solo contratos/datos preparados | extraer tras consentimiento, calidad y caso validado |

## 6. Arquitectura hexagonal estándar

```text
service-name/src/main/java/com/cognitaria/<service>/
  domain/{model,event,valueobject,repository,service}
  application/{usecase,command,query,dto,port/{in,out}}
  infrastructure/{persistence,client,messaging,configuration,security}
  interfaces/{rest,scheduler,listener}
  shared/{mapper,exception}
```

Reglas verificables:

- `domain` usa Java puro; repositorios allí son interfaces.
- `application` coordina casos de uso, transacciones y puertos; no conoce controllers.
- `infrastructure` implementa JPA, HTTP, mensajería, secretos y configuración.
- `interfaces` traduce REST/eventos/schedulers a comandos/queries.
- DTO REST, entidad JPA y agregado no son el mismo objeto.
- ArchUnit debe impedir dependencias inversas y accesos entre bounded contexts.
- Cada cambio de contrato incluye OpenAPI/AsyncAPI o schema JSON, ejemplo, compatibilidad y prueba.
- La migración será “package by package”; no se mueve todo en un PR masivo.

Shared Kernel permitido: `TenantId`, `UserId`, `SiteId`, `DeviceId`, `CorrelationId`, `EventEnvelope`, `PageResult`, catálogo de códigos de error. Prohibido: entidades JPA, repositorios, reglas veterinarias, modelos Device/Event mutables o DTOs específicos de UI.

## 7. Diseño por servicio

### 7.1 AI Gateway

Estructura objetivo: `domain/{conversation,provider,policy,tool,audit}`, casos de uso `SendMessage`, `BuildContext`, `ExecuteTool`, `RegisterAgentRun`; adaptadores `provider/{openai,ollama,gemini,mock}`, persistencia, HTTP y bridge ESP32.

Puertos de entrada: chat, conversación, tool execution autorizada y bridge. Puertos de salida: provider, conversation store, identity/permission, business context, audit clock/ID y event publisher.

Invariantes:

- proveedor `mock` se etiqueta siempre;
- una tool exige principal, tenant, scope, argumentos validados e idempotency key;
- agent run/tool call persisten estado y correlación;
- prompts son versionados y revisables; secretos nunca entran al prompt;
- respuestas públicas no exponen razonamiento interno;
- acciones con efecto externo requieren política y, donde aplique, aprobación humana;
- ESP32 solo entra por bridge autenticado, que delega Device/Event; no llama al proveedor.

No pertenece: veterinaria profunda, clientes, inventario, facturación ni decisiones autónomas.

### 7.2 Cognitaria Core

Core será la corteza ejecutiva con módulos internos `tenant`, `organization`, `site`, `veterinary`, luego `inventory`, `sales`, `documents`, `billingbase`. La estructura solicitada se adopta como objetivo, pero cada vertical vive en su propio paquete hexagonal.

Agregados iniciales: Tenant, Organization, Site, VeterinaryClient, Patient, Appointment y MedicalRecord. Tratamiento y vacunación se agregan después de validar reglas con la veterinaria. Inventario, venta y documento entran por fases; facturación fiscal no entra sin ADR.

Se retiran gradualmente de Core las implementaciones duplicadas de Device/Event: primero consumidores y adaptadores, luego escritura dual solo si un ADR la autoriza, reconciliación, cambio de lectura y finalmente retiro. Nunca borrar tablas/código sin evidencia y ADR.

### 7.3 Device Service

Agregado `Device`: identidad, tenant/site assignment, credential status, last heartbeat, operational status y revocation. `Credential` almacena hash/metadata, nunca secreto recuperable. Estado se deriva con umbrales configurados: `ONLINE`, `OFFLINE`, `STALE`, `REVOKED`.

Casos de uso: registrar, rotar credencial, recibir heartbeat, obtener estado, asignar y revocar. Heartbeat exige autenticación por dispositivo, timestamp servidor, idempotencia, versión de firmware y correlación. Publica `device.registered`, `device.heartbeat.received`, `device.status.changed`, `device.revoked` por puerto.

### 7.4 Event Service

`EventEnvelope v1`: `eventId`, `type`, `version`, `occurredAt`, `receivedAt`, `tenantId`, `siteId`, `actor`, `source`, `subject`, `correlationId`, `causationId`, `idempotencyKey`, `payload`, `classification`.

Casos de uso: registrar, consultar recientes y construir proyección. La aceptación valida schema, ownership, tamaño, tipo y duplicado. Event Service registra hechos; no cambia pacientes, ventas ni dispositivos. Proyecciones de dashboard son reconstruibles. Outbox es futuro inmediato, no broker obligatorio.

### 7.5 User Service

Casos de uso: login, refresh, current user, assign role, revoke session. Contratos entregan JWT corto y refresh rotatorio; contraseña con algoritmo adaptativo; roles asignados por tenant; auditoría de login y cambios. El backend deriva `userId` y tenant del principal. `X-User-Id` queda permitido solo en perfil `local-dev`, con bandera explícita, y se elimina como autoridad antes de Staging.

### 7.6 Integration Service + n8n

No se crea hasta existir WhatsApp/correo/proveedor aprobado. Cuando se autorice: `channel`, `webhook`, `integration`, `message`; casos `ReceiveWebhook`, `SendApprovedMessage`, `RegisterIntegrationEvent`. Firma de webhook, allowlist, idempotencia, rate limit, cifrado y auditoría son obligatorios.

Regla operativa: **n8n orquesta; backend gobierna; MySQL conserva; AI Gateway interpreta; humano aprueba; auditoría registra**. n8n no accede a tablas ni decide permisos.

### 7.7 Firmware ESP32

Objetivo: `esp32/firmware/maximo-node` con `app`, `domain`, `infrastructure`, `config`, `include` y `test`. La migración preserva `platformio.ini`, pines, protocolo y comportamiento probado.

El nodo conecta Wi-Fi, envía heartbeat, detecta botón, muestra mensajes, reporta eventos y recibe comandos de allowlist. Usa credencial individual, TLS cuando el entorno lo permita, nonce/idempotencia, backoff y cola local acotada. No almacena datos sensibles, no ejecuta comandos arbitrarios, no decide negocio y nunca se conecta a OpenAI/Ollama/Gemini.

## 8. Subdivisión de dominios y ownership de datos

| Bounded context | Dueño de escritura | Datos principales | Lectura externa |
|---|---|---|---|
| Identity | User | user, role, permission, session | token/endpoint autorizado |
| Organization | Core | tenant, organization, site | API Core |
| Veterinary | Core | client, patient, appointment, record | API/BFF Core |
| Device | Device | device, credential, heartbeat/status | API Device/evento |
| Event | Event | event log, projection cursor | API Event/proyección |
| Conversation | AI Gateway | conversation, message, agent run/tool call | API Gateway |
| Inventory/Sales | Core inicialmente | stock movement, sale, receipt base | API Core |
| Documents | Core inicialmente | metadata, relation, checksum | puerto Document |
| Integration | futuro Integration | integration, webhook, outbound message | contrato integración |

Una instancia MySQL compartida no autoriza joins entre contextos. Las referencias cruzadas son IDs opacos; consistencia entre contextos se resuelve con caso de uso, contrato y reconciliación.

## 9. Mapa de ramas GitHub

Todas parten de `develop` actualizado y hacen PR a `develop`, salvo ramas documentales/auditoría iniciales que pueden partir del baseline aprobado. Ninguna rama se cierra sin pruebas, evidencia y actualización de estado.

| Rama | Objetivo / archivos permitidos | No tocar | Pruebas y cierre |
|---|---|---|---|
| `audit/gate-0-service-inventory` | inventario, manifests y `docs/technical` | lógica/runtime | secret scan, builds registrados; cierra Gate 0/2 |
| `docs/adr-hexagonal-architecture` | ADRs, diagramas, reglas ArchUnit propuestas | mover código | revisión arquitectura; cierra Gate 1 |
| `docs/service-boundaries-map` | context map, ownership y contratos | schema/runtime | revisión de dueños; acompaña Gate 2 |
| `feature/backend-shared-kernel` | `backend/shared`, tests de compatibilidad | reglas de dominio | reactor P0 + ArchUnit; Gate 3 |
| `feature/backend-identity-foundation` | `user-service`, security adapters, contratos | negocio veterinario | auth/integración/negative tests; Gate 4 |
| `feature/data-tenant-ownership-model` | migrations y filtros de ownership en servicios | motor DB | pruebas aislamiento A/B; Gate 5 |
| `feature/backend-device-hexagonal-refactor` | `device-service`, contratos Device | firmware/protocolo sin ADR | contract + Testcontainers; Gate 6 |
| `feature/backend-event-hexagonal-refactor` | `event-service`, event schemas/projections | reglas Core | idempotencia/schema/proyección; Gate 7 |
| `feature/backend-ai-gateway-boundaries` | `ai-gateway`, prompt/policy/audit | proveedores/ESP32 directos | provider/tool/security tests; Gate 8 |
| `feature/backend-core-veterinary-foundation` | módulos vet Core, migrations/OpenAPI | billing fiscal/ML | dominio + integración + aceptación; Gate 9 |
| `feature/frontend-platform-modules` | `jarvis-web`, BFF clients y etiquetas de procedencia | secretos/proveedores | unit/E2E/build; Gate 10 |
| `feature/iot-esp32-node-stabilization` | firmware/tests/docs protocolo | IA directa/pines sin evidencia | PlatformIO + banco físico; Gate 6 |
| `feature/devops-compose-environments` | Compose, profiles, `.env.example`, runbooks | credenciales reales | config + smoke runtime |
| `feature/devops-ci-baseline` | workflows/scripts build/security | lógica funcional | pipeline verde; Gate 12 |
| `feature/observability-baseline` | logging, metrics, tracing, dashboards | contenido sensible | correlación E2E; Gate 11 |

PRs deben ser pequeños: un bounded context o capacidad, migración reversible, contrato y pruebas juntos. Evitar PRs de “reorganización total”.

## 10. Mapa de ambientes

| Ambiente | Rama | Runtime/datos | Seguridad y gate | Responsable / salida |
|---|---|---|---|---|
| Local Development | feature → develop | servicio tocado + MySQL local; seed identificado | secretos locales ignorados; mocks visibles | autor; tests y DoD |
| Integration / Develop | `develop` | P0 integrado; fixtures sintéticos | JWT al completar F4; scan/build | equipo backend; smoke verde |
| Staging | `staging` | topología candidata; datos anonimizados/sintéticos | sin `X-User-Id`, TLS/secret store, Gate 0–12 | tech lead/QA; aceptación completa |
| Demo | `demo` | alcance demostrable congelado | dataset demo rotulado, sin PII real | producto + QA; guion y rollback |
| Prod-local piloto | `release/pilot-vet-v1` promovida a `main` | solo servicios aprobados + MySQL backup | least privilege, consentimiento, monitoreo, Gates 0–14 | operador piloto/tech lead; SLO y restore probado |
| Prod-físico expandido | `main` + release tag | nodos/servidores adicionales | hardening, DR, segmentación, gestión de parches | operaciones; capacidad/DR aprobados |
| Microservices-ready | no rama permanente | extracción selectiva | contract tests, outbox, SLO y ownership | arquitectura; Gate 15 |

`main` refleja producción aprobada; `demo` no es producción; `staging` valida release; `develop` integra cambios. `release/pilot-vet-v1` es rama temporal de estabilización: solo fixes, docs y configuración; vuelve por PR a `main` y `develop`, se etiqueta y elimina tras la salida.

## 11. Roadmap backend detallado

Cada fase produce evidencia versionada. “Avanzar” significa gate aprobado, no solo código escrito.

| Fase | Objetivo / rama | Entregables y pruebas | Riesgo / gate / criterio de avance |
|---|---|---|---|
| 0 Auditoría | `audit/gate-0-service-inventory` | inventario runtime/tabla/API, builds, secret scan, deuda | estado falso; Gates 0 y 2; baseline firmado |
| 1 ADR hexagonal | ramas docs | ADR estilo, context map, transición legacy, DB | refactor arbitrario; Gate 1; ADR aceptado |
| 2 Shared Kernel | rama shared | IDs/envelope/errors, eliminación progresiva de entidades compartidas, ArchUnit | acoplamiento; Gate 3; consumidores verdes |
| 3 Identidad real | rama identity | login/refresh/JWT/RBAC/session/audit | suplantación; Gate 4; pruebas positivas y negativas |
| 4 Tenant/ownership | rama data | tenant/org/site, claims, filtros, migrations | fuga cross-tenant; Gate 5; test A no lee B |
| 5 Device hexagonal | rama device + IoT | agregado, credencial, heartbeat durable/status, contrato ESP32 | romper nodo; Gate 6; restart + hardware evidence |
| 6 Event hexagonal | rama event | envelope, idempotencia, recientes, proyección | duplicados/pérdida; Gate 7; replay determinista |
| 7 AI boundaries | rama gateway | ports, policy, audit, context/tool allowlist, provider labels | acción indebida/PII; Gate 8; adversarial tests |
| 8 Core veterinaria | rama core-vet | clientes, pacientes, citas, historia mínima, OpenAPI | alcance inventado; Gate 9; aceptación veterinaria |
| 9 Documentos base | rama futura dentro de Core | metadata/checksum/ACL/upload-download | pérdida/PII; Gate 9/14; recuperación y autorización |
| 10 Ventas/inventario | rama futura Core | movimientos, stock, venta/comprobante base | inconsistencias; Gate 9/10; invariantes transaccionales |
| 11 Integration+n8n | crear solo con caso real | webhook firmado, outbound aprobado, audit/idempotencia | n8n gobierna; Gate específico ADR; sandbox E2E |
| 12 Observabilidad | rama observability | JSON logs, correlation, métricas, health, alertas | operación ciega; Gate 11; incidente trazable |
| 13 CI/CD | rama CI | build por módulo, tests, scan, image/SBOM, promotion | releases irrepetibles; Gate 12; pipeline protegido |
| 14 Servidor piloto | release pilot | sizing, backup/restore, runbook, UPS/red, smoke y rollback | pérdida/caída; Gates 13/14; piloto firmado |
| 15 Microservices-ready | ADR por candidato | contracts, outbox, schema ownership, SLO y extraction plan | distribución prematura; Gate 15; métrica lo justifica |
| 16 Data/RAG/ML | discovery, no feature aún | consentimiento, catálogo, quality, lineage, eval offline | sesgo/fuga; gate futuro; caso útil medido |

Evidencia mínima por fase: commit/tag, PR, ADR aplicable, salida de pruebas, contrato versionado, migración, riesgos actualizados, captura/log no sensible y decisión de gate.

## 12. Gates técnicos

| Gate | Valida / riesgo evitado | Evidencia exigida | Si falla |
|---|---|---|---|
| 0 Repositorio protegido | baseline, secretos, trazabilidad | protección, CODEOWNERS, scans, build | no abrir features de runtime |
| 1 Hexagonal aprobada | dirección uniforme / refactor caótico | ADR + reglas dependencias | no mover paquetes |
| 2 Inventario real | qué corre / capacidades ficticias | matriz estado-evidencia-owner | congelar decisiones de retiro |
| 3 Shared kernel estable | contratos transversales / acoplamiento | API mínima + compatibility tests | no migrar consumidores nuevos |
| 4 Identidad real | autenticación/RBAC / suplantación | JWT/session tests, sin autoridad `X-User-Id` | no usar datos sensibles |
| 5 Tenant/ownership | aislamiento / fuga clientes | tests A/B y constraints | no piloto multi-cliente |
| 6 Heartbeat durable | sensor confiable / estado falso | DB tras restart + hardware + credential test | no declarar nodo operativo |
| 7 Eventos reales | hechos idempotentes / pérdida/duplicado | schema, replay, consultas | dashboard no usa eventos como verdad |
| 8 AI Gateway seguro | proveedor/tools/auditoría / acción indebida | policy/adversarial/audit evidence | solo mock/sandbox, sin tools con efecto |
| 9 Core veterinaria funcional | flujo vertical / plataforma vacía | aceptación con veterinaria y DB real | no declarar MVP veterinario |
| 10 Dashboard sin seed oculto | procedencia / demo engañosa | E2E y etiquetas REAL/SEED/MOCK | demo bloqueada o rotulada prototipo |
| 11 Observabilidad | diagnóstico / operación ciega | correlación, métricas, alertas | no producción |
| 12 CI/CD | reproducibilidad / regresión | pipeline protegido y artefacto trazable | despliegue manual no promovible |
| 13 Servidor físico piloto | operación/restore / pérdida | sizing, hardening, backup restore, rollback | no instalar piloto |
| 14 Evidencia Fondo Emprender | trazabilidad negocio / afirmaciones sin soporte | consentimientos, actas, métricas, evidencias | no presentar capacidad como validada |
| 15 Microservices-ready | extracción segura / complejidad prematura | boundaries, contracts, outbox, SLO, ADR | mantener módulo en monolito |

Un gate fallido vuelve a `BLOCKED` la promoción dependiente; no se “acepta verbalmente”. Puede aprobarse una excepción temporal solo con ADR, propietario, fecha de expiración y riesgo explícito.

## 13. ADRs necesarias

1. ADR-0004: estilo monolito modular y arquitectura hexagonal.
2. ADR-0005: context map, ownership y autoridad de escritura.
3. ADR-0006: transición de Device/Event duplicados desde Core.
4. ADR-0007: alcance y reglas del Shared Kernel.
5. ADR-0008: identidad, JWT, sesión y multi-tenancy.
6. ADR-0009: estrategia de migraciones MySQL y rollback.
7. ADR-0010: event envelope, idempotencia, outbox y retención.
8. ADR-0011: frontera AI Gateway, tools, prompts y human-in-the-loop.
9. ADR-0012: credenciales ESP32, rotación y protocolo v1.
10. ADR-0013: almacenamiento documental, cifrado, retención y borrado.
11. ADR-0014: integración/n8n y aprobación humana.
12. ADR-0015: retiro de `ai-service` y `automation-service`.
13. ADR-0016: criterios cuantitativos para extraer microservicios.
14. ADR futuro obligatorio antes de cambiar MySQL, introducir broker, facturación fiscal, RAG o datos biomédicos para entrenamiento.

## 14. Plan de PRs pequeños

Secuencia inicial recomendada:

1. PR documental: inventario actual y estados.
2. PR documental: ADR hexagonal + context map.
3. PR build: dependency boundaries/ArchUnit sin mover lógica.
4. PR shared: IDs y event envelope; un consumidor por PR.
5. PR identity-1: modelo/migración/puertos.
6. PR identity-2: login/password/session.
7. PR identity-3: JWT/refresh/security adapters.
8. PR tenant-1: tenant/org/site y migración.
9. PR tenant-2: enforcement y pruebas cross-tenant.
10. PR Device por caso de uso: register, credential, heartbeat, status.
11. PR Event por caso: envelope/idempotencia, latest, projection.
12. PR Gateway por frontera: conversation, policy, tool audit, ESP32 bridge.
13. PR Core por flujo veterinario vertical, no por capa horizontal gigante.

Cada PR requiere issue/HU, máximo alcance coherente, Conventional Commit (`type(scope): descripción`), ADR link, migración backward-compatible, pruebas, evidencia y rollback. Dos aprobaciones para seguridad/datos/contratos; al menos una del owner. El autor no autoaprueba. Squash merge; commit firmado cuando GitHub lo permita.

## 15. Qué se implementa primero

Primera iteración oficial:

1. actualizar Gate 0 con remote y builds actuales;
2. aprobar ADRs 0004–0007;
3. agregar reglas de dependencias sin reorganización masiva;
4. completar identidad real;
5. agregar tenant ownership;
6. entregar heartbeat/evento durable y verificable;
7. recién entonces iniciar el primer slice veterinario: registrar cliente + paciente y consultar con autorización.

No comenzar por ML, RAG, factura electrónica, WhatsApp o nuevos microservicios.

## 16. Qué queda congelado

- `automation-service`, salvo reparación mínima de build decidida por ADR.
- `ai-service`, salvo seguridad crítica o documentación de retiro.
- Learning Engine, feature store, multiagentes y aprendizaje automático.
- automatización física y comandos peligrosos.
- duplicados Device/Event dentro de Core: sin nuevas funciones; solo transición.
- UI de laboratorio y módulos basados en seed: solo etiquetado/corrección, no expansión.
- cambios de motor MySQL, broker, Kubernetes y cloud productivo.
- facturación fiscal, WhatsApp real y documentos clínicos sensibles hasta requisitos/consentimiento.

## 17. Qué queda para microservicios

Se considera extracción cuando concurran: owner claro, contrato estable, tablas aisladas, pruebas de consumidor, outbox/idempotencia, SLO propio, necesidad de escalado/fallo independiente y costo operativo aceptado.

Orden candidato: Device, Event, Integration, Document, Billing y Learning. Core veterinaria no se fragmenta por entidad; si crece, se divide por capacidad de negocio cohesionada. Base de datos por servicio llega durante la extracción, no como dogma anticipado.

## 18. Qué queda para ML, RAG y Big Data

### Etapa A — Data readiness

Consentimiento y finalidad; clasificación PII/salud; catálogo; lineage; calidad; retención/borrado; separación real/seed/mock; IDs estables; eventos versionados.

### Etapa B — Analítica descriptiva

Proyecciones reproducibles y métricas de operación. MySQL cubre el piloto; exportaciones append-only anonimizadas pueden alimentar análisis offline.

### Etapa C — RAG controlado

Solo documentos autorizados, chunk provenance, ACL en recuperación, citas, evaluación de relevancia y borrado propagado. No entrenar con conversaciones por defecto.

### Etapa D — ML

Caso medible, baseline no-ML, dataset versionado, split temporal, evaluación, bias/privacy review, model card, aprobación humana y monitoreo de drift. Ninguna predicción veterinaria sustituye juicio profesional.

### Etapa E — Big Data

Se evalúa cuando volumen/velocidad/costo superen MySQL + archivo frío. Data lake, streaming o warehouse requieren ADR y métricas, no visión aspiracional.

## 19. Reglas de seguridad

- Deny by default fuera de local; least privilege por tenant/recurso.
- Identidad proviene del token verificado, no de headers del cliente.
- Credenciales en secret store/env no versionado; rotación y revocación auditables.
- Passwords y device credentials con hash seguro; tokens refresh rotatorios.
- TLS en tránsito; cifrado/backup protegido para datos sensibles.
- Validación de entrada, límites de tamaño, rate limit e idempotencia.
- Logs estructurados sin secretos, tokens, prompts completos ni historias clínicas por defecto.
- Auditoría append-only para auth, permisos, herramientas IA, exportaciones y cambios sensibles.
- Consentimiento explícito y finalidad para datos veterinarios, comunicaciones y aprendizaje.
- Datos demo separados; producción nunca se copia a local sin anonimización autorizada.
- Dependencias/SBOM, SAST, secret scan, image scan y parcheo forman el pipeline.
- AI tools usan allowlist, scopes, timeout, budget, aprobación humana y kill switch.
- ESP32 acepta comandos versionados y firmados/autenticados; nunca shell/código arbitrario.
- Backups con prueba de restauración; retención y borrado documentados.
- Respuesta a incidentes: owner, severidad, aislamiento, evidencia, comunicación y postmortem.

## 20. Preguntas pendientes para cerrar el diseño

### Equipo y gobierno

1. ¿Cuántas personas desarrollarán backend, frontend, firmware, QA/DevOps y quién aprobará arquitectura/seguridad?
2. ¿Existe GitHub Organization/plan con branch protection, Actions, environments y CODEOWNERS disponibles?
3. ¿Las ramas `develop`, `staging`, `demo` y `main` ya existen en el remote y cuál contiene el baseline válido?

### Piloto y alcance

4. ¿Cuál es la veterinaria piloto, cuántas sedes/usuarios/pacientes y quién firma aceptación y consentimiento?
5. ¿Cuál es el flujo mínimo contractual del piloto: clientes/pacientes, citas, historia, vacunación, inventario, ventas, documentos o cuáles se excluyen?
6. ¿Cuál es la fecha objetivo y qué evidencia concreta exige Fondo Emprender?
7. ¿Cuál es el presupuesto de hardware, operación, mensajería, IA y soporte?

### Infraestructura

8. ¿Qué CPU, RAM, almacenamiento, GPU, UPS y red tiene el PC robusto actual?
9. ¿Sistema operativo objetivo: Windows, Linux o ambos? ¿Se permite Docker en producción local?
10. ¿Servidor físico propio o de tercero, ubicación, acceso remoto, backup externo, RTO y RPO esperados?
11. ¿Se operará sin Internet durante cuánto tiempo y qué funciones deben sobrevivir offline?

### Datos y cumplimiento

12. ¿Qué versión/volumen de MySQL existe, qué datos son reales y quién es su custodio?
13. ¿Qué datos sensibles/personales se guardarán y qué política de consentimiento, retención, exportación y borrado aplica?
14. ¿Qué documentos se manejarán, tamaño/formatos, firma, validez legal, cifrado y retención?
15. ¿Se requiere facturación electrónica colombiana en el piloto o solo ventas/comprobantes internos? ¿Proveedor previsto?

### IoT, IA e integraciones

16. ¿Cuántos ESP32/modelos/sensores existen, qué firmware funciona hoy y qué evidencia física de heartbeat/botón hay?
17. ¿Cómo se provisionará cada dispositivo y quién puede rotar/revocar su credencial?
18. ¿IA local, externa o híbrida? ¿Qué proveedor/modelo, presupuesto, datos permitidos y requisitos de latencia/disponibilidad?
19. ¿Qué acciones de IA requieren aprobación humana y cuáles son solo lectura/sugerencia?
20. ¿WhatsApp será sandbox o producción, con qué BSP/número/plantillas y consentimiento de contacto?
21. ¿n8n ya existe y dónde corre? ¿Qué workflows reales se necesitan primero?

### Estado técnico verificable

22. ¿Cuál Compose es canónico: raíz o `deployment/`?
23. ¿Qué endpoints están consumidos por firmware y frontend en el piloto real?
24. ¿Qué tablas contienen datos reales, seed o históricos y pueden renombrarse/migrarse?
25. ¿Se autoriza congelar formalmente `ai-service` y `automation-service`, y eliminar duplicados solo después de ADR/migración?

## Decisión de arranque

Hasta resolver las preguntas que cambian alcance, se autoriza únicamente: auditoría, ADRs, reglas de dependencias, pruebas, identidad/tenant foundation y estabilización compatible de Device/Event. No se declara MVP listo ni se promueve a servidor piloto sin Gates 0–13 y aceptación de la veterinaria.

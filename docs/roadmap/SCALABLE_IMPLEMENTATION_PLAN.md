# Scalable Implementation Plan - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Estado: plan de implementacion; no acredita capacidades ejecutadas

## 1. Proposito

Definir como Cognitaria pasara de una auditoria documental amplia a una
implementacion real, verificable y escalable. El plan ordena el trabajo para
reducir riesgo antes de ampliar alcance y convierte cada fase en un entregable
con evidencia y criterio de salida.

El orden rector es:

1. reproducibilidad;
2. flujo tecnico real;
3. seguridad minima;
4. demo local;
5. evidencia comercial;
6. pilotos;
7. cloud;
8. inteligencia progresiva.

Una fase no se considera terminada por tener codigo o documentacion. Debe
cumplir sus pruebas y criterios de aceptacion desde un commit identificable.

## 2. Estado actual resumido

- MVP tecnico: `BLOCKED`.
- Readiness Fondo Emprender: `BLOCKED`.
- Pitch exploratorio: `PARTIAL`.
- No hay builds vigentes validados.
- No existe Maven Wrapper.
- No hay remote oficial.
- No hay baseline Git completo y aprobado.
- No hay Compose canonico validado.
- El dashboard usa principalmente seeds.
- Heartbeat del bridge no es durable.
- No se ha validado ESP32/simulador -> backend -> MySQL -> frontend.
- `device-service` es el owner recomendado de dispositivos y heartbeat.
- `event-service` es el owner recomendado de eventos.
- `ai-gateway` es la frontera IA y owner candidato de conversaciones.
- Core es candidato para validacion comercial, pilotos y evidencias, sujeto a
  ADR de tablas y runtime.
- No existe evidencia comercial real confirmada.
- Learning, Automation interservicio, ML, tools operativas, audio y cloud
  permanecen congelados.

## 3. Principios de implementacion

1. Primero reproducibilidad, despues funcionalidad nueva.
2. Un owner por dato mutable y una fuente canonica por dominio.
3. Cada fase tiene gate, evidencia y responsable.
4. El frontend consume APIs; nunca es fuente de verdad.
5. Seeds, demo y datos reales permanecen separados y etiquetados.
6. MySQL continua durante el MVP.
7. REST controlado es suficiente para integracion P0; no se introduce broker.
8. Los errores downstream no se presentan como HTTP 200 exitoso.
9. Identidad proviene del backend; `X-User-Id` no es autoridad.
10. No se conectan dominios congelados para completar una demo.
11. La demo local precede cualquier despliegue cloud.
12. La evidencia comercial no se inventa ni se infiere desde datos demo.
13. La IA no ejecuta acciones y no expone razonamiento interno.
14. No se hace refactor masivo mientras los builds sean desconocidos.
15. Escalabilidad significa contratos, ownership, observabilidad y datos
    gobernados; no crear microservicios adicionales.

## 4. Roadmap por fases

### Fase 0 - Baseline tecnico del repositorio

| Campo | Definicion |
|---|---|
| Objetivo | Dejar el repositorio seguro, respaldado, versionable y reproducible. |
| Razon de negocio | Evitar perdida de activos, habilitar colaboracion y crear evidencia trazable. |
| Alcance | Revisar `.gitignore`; secret scan; Maven Wrapper; builds backend/frontend/firmware; `docker compose config`; elegir Compose candidato; commit base; remote; rama P0. |
| Fuera de alcance | Corregir negocio, conectar APIs, refactor masivo, cloud. |
| Archivos/carpetas | `.gitignore`, `mvnw*`, `.mvn/`, POMs solo si el Wrapper lo requiere, `package-lock.json`, `esp32/firmware/`, Compose, Git. |
| Modulos | Todos solo para inventario/build; sin cambio funcional. |
| Endpoints | Ninguno nuevo. |
| Tablas | Ninguna modificacion. |
| Pruebas | Secret scan; build por modulo; frontend lint/build; PlatformIO; validacion sintactica de Compose. |
| Criterios de aceptacion | Logs guardados; secretos resueltos; builds clasificados PASS/FAIL; Compose inventariado; SHA base; remote visible; rama P0 creada. |
| Riesgos | Secretos historicos, dependencias rotas, cambios sin seguimiento, scope excesivo del commit. |
| Dependencias | Aprobacion de linea base documental y repositorio oficial. |
| Dificultad | Media. |
| Prioridad | P0 inmediata. |
| Entregable | Baseline report, commit SHA, remote y backlog de fallos reproducibles. |
| Estado | `PARTIAL`: auditorias existen; ejecucion pendiente. |

### Fase 1 - Build reproducible y runtime local minimo

| Campo | Definicion |
|---|---|
| Objetivo | Levantar MySQL y los servicios minimos desde instrucciones repetibles. |
| Razon de negocio | Permitir desarrollo, soporte y demostracion sin depender de una maquina especifica. |
| Alcance | MySQL local/Docker; `device-service`; `event-service`; `ai-gateway` solo si el flujo activo lo requiere; frontend local; health; variables locales; Compose canonico aprobado. |
| Fuera de alcance | Core comercial, `ai-service`, Automation interservicio, Learning, cloud. |
| Archivos/carpetas | Compose canonico, Dockerfiles existentes, `application*.yml`, `.env.example`, runbooks y `frontend/jarvis-web`. |
| Modulos | MySQL, device, event, gateway minimo, jarvis-web. |
| Endpoints | Health/liveness/readiness de cada servicio P0. |
| Tablas | `devices`, `events`; chat solo si gateway forma parte del runtime. |
| Pruebas | Arranque limpio; readiness con DB; dependencia caida; reinicio; logs sin secretos. |
| Criterios de aceptacion | Segunda ejecucion desde commit limpio; health real; URLs configurables; shutdown/restart controlado. |
| Riesgos | Compose divergente, Nginx ausente, puertos fijos, defaults inseguros, scripts SQL mezclados con seeds. |
| Dependencias | Fase 0 aprobada y decision de Compose canonico. |
| Dificultad | Alta. |
| Prioridad | P0. |
| Entregable | Runtime local minimo y guia de arranque validada. |
| Estado | `BLOCKED` por builds y Compose no validados. |

### Fase 2 - Flujo tecnico P0: ESP32/simulador -> backend -> MySQL

| Campo | Definicion |
|---|---|
| Objetivo | Demostrar ingestion y persistencia durable de datos de dispositivo. |
| Razon de negocio | Convertir el prototipo en evidencia tecnica tangible y base del valor operacional. |
| Alcance | Device demo; `device.heartbeat`; `user.attention_started`; heartbeat durable; evento idempotente; dispositivo desconocido; persistencia; reinicio. |
| Fuera de alcance | Audio, acciones, Automation, Learning, broker, OTA. |
| Archivos/carpetas | `backend/device-service`, `backend/event-service`, adapter ESP32 de `backend/ai-gateway`, simulador existente, SQL/migraciones futuras aprobadas. |
| Modulos | Device owner, Event owner, bridge temporal, MySQL, simulador/firmware. |
| Endpoints | `POST /api/v1/devices`; `GET /api/v1/devices/{id}`; `POST /api/v1/devices/{id}/heartbeat`; `GET /api/v1/devices/{id}/health`; `POST /api/v1/events`; `GET /api/v1/events`; bridge ESP32 existente. |
| Tablas | `devices` y `events` canonicas; tabla/historial de heartbeat solo si ADR lo aprueba. `core_devices` y `core_device_events` congeladas. |
| Pruebas | API/controller; MySQL integration; idempotencia; payload invalido; 404 desconocido; restart; simulador ESP32. |
| Criterios de aceptacion | Evento consultable tras reinicio; heartbeat durable o modelo explicitamente aprobado; errores 4xx correctos; correlation ID. |
| Riesgos | Doble ingestion, timestamp no confiable, replay, key compartida, heartbeat en RAM, HTTP 200 falso. |
| Dependencias | Fases 0 y 1; ADR de heartbeat; contratos API aprobados. |
| Dificultad | Alta. |
| Prioridad | P0. |
| Entregable | Reporte E2E backend y evidencia de persistencia. |
| Estado | `BLOCKED`; endpoints parciales existen, integracion durable no. |

### Fase 3 - Dashboard real y frontend minimo

| Campo | Definicion |
|---|---|
| Objetivo | Reemplazar seeds del flujo principal por datos reales y comprensibles. |
| Razon de negocio | Hacer visible el valor del MVP y evitar una demo que parezca maqueta. |
| Alcance | API client central; loading/error/empty; Admin minimo; Client minimo; devices, health y eventos reales; etiquetado demo. |
| Fuera de alcance | Rediseño total, graficos avanzados, app movil, WebSockets, Learning visible. |
| Archivos/carpetas | `frontend/jarvis-web/src`, servicios API, hooks, paginas Admin/Client, variables Vite; seed actual solo como fallback explicito. |
| Modulos | Jarvis-web, device-service, event-service, health. |
| Endpoints | `GET /api/v1/devices`; detalle/health; `GET /api/v1/events`; `GET /api/v1/events/latest` si se implementa; health. |
| Tablas | Consumo indirecto de `devices` y `events`; frontend no accede a DB. |
| Pruebas | Render/navegacion; loading/error/empty; API integration; responsive; no JSON/lenguaje tecnico en Client. |
| Criterios de aceptacion | Flujo principal sin seed; Admin identifica datos demo; Client muestra estado simple; backend caido produce error util. |
| Riesgos | Mezclar mock y real, exponer payload tecnico, asumir online por estado no durable, errores 200 mal interpretados. |
| Dependencias | Fase 2 PASS y contratos estables. |
| Dificultad | Media-alta. |
| Prioridad | P0. |
| Entregable | Dashboard local conectado al flujo P0. |
| Estado | `BLOCKED` por datos P0 no validados. |

### Fase 4 - Seguridad P0

| Campo | Definicion |
|---|---|
| Objetivo | Impedir suplantacion, acceso cruzado y eventos de dispositivos no autorizados. |
| Razon de negocio | Habilitar demo responsable, pilotos y tratamiento de datos reales. |
| Alcance | JWT; roles ADMIN/CLIENT; tenant; ownership; remover autoridad de `X-User-Id`; credencial individual/revocable de dispositivo; CORS; error model; auditoria minima. |
| Fuera de alcance | SSO empresarial, IAM complejo, zero trust cloud completo, SIEM. |
| Archivos/carpetas | `backend/user-service`, configuraciones Spring Security, servicios P0, ai-gateway, frontend auth client, esquema/migraciones aprobadas. |
| Modulos | User/identity, device, event, gateway, core futuro, frontend. |
| Endpoints | `/api/v1/auth/login`, `/api/v1/auth/me`, refresh/logout si ADR; endpoints P0 protegidos; ingestion autenticada de dispositivo. |
| Tablas | `users`, roles/sesiones candidatas; tenant/ownership en recursos; credenciales con hash, nunca token plano. |
| Pruebas | 401/403/404; dos tenants; ownership; token expirado; key revocada; replay/rate limit; CORS; logs. |
| Criterios de aceptacion | Backend deriva identidad; acceso cross-tenant falla; device desconocido/no autorizado falla; auditoria conserva actor/correlation ID. |
| Riesgos | Scope de identidad demasiado amplio, migraciones inseguras, lockout, secretos en logs, compatibilidad frontend. |
| Dependencias | Fases 0-3; ADR de identidad, tenant y device auth. |
| Dificultad | Alta. |
| Prioridad | P0 antes de datos reales. |
| Entregable | Security baseline report y pruebas negativas PASS. |
| Estado | `BLOCKED`; user-service solo tiene health y permitAll existe. |

### Fase 5 - Validation, pilots y evidence backend

| Campo | Definicion |
|---|---|
| Objetivo | Registrar validacion comercial real con trazabilidad y privacidad. |
| Razon de negocio | Generar la evidencia que requieren pilotos, decisiones de producto y Fondo Emprender. |
| Alcance | Prospectos, entrevistas, pilotos, metricas, evidencias, cartas; vistas Admin; consentimientos; demo/real separados. |
| Fuera de alcance | CRM completo, facturacion, analitica avanzada, Learning automatico. |
| Archivos/carpetas | `backend/cognitaria-core-service` solo dominio validation aprobado; frontend Admin; docs/CKS; migraciones futuras. |
| Modulos | Core validation, Admin Mode, audit, storage de evidencia. |
| Endpoints | `/api/v1/potential-customers`, `/api/v1/interviews`, `/api/v1/letters-of-intent`, `/api/v1/pilots`, `/api/v1/pilot-metrics`, `/api/v1/validation-evidence`. |
| Tablas | Candidatas `organizations`, `customer_interviews`, `pilot_projects`, `pilot_metrics`, `letters_of_intent`, `project_evidence`; familia `core_*` congelada hasta ADR. |
| Pruebas | CRUD autorizado; tenant; consentimiento; validaciones; metadatos/hash; retencion; exportacion de reporte. |
| Criterios de aceptacion | Un registro real autorizado es trazable a fuente, actor y evidencia; demo no se mezcla con real. |
| Riesgos | Duplicidad legacy/core, PII en notas, evidencia sin hash, Core fuera de runtime, alcance comercial excesivo. |
| Dependencias | Fase 4; ADR legacy vs core y ownership comercial; politica de privacidad. |
| Dificultad | Alta. |
| Prioridad | P1. |
| Entregable | Modulo de validacion comercial gobernado. |
| Estado | `BLOCKED` por ADR, runtime Core y seguridad. |

### Fase 6 - Chat IA basico seguro

| Campo | Definicion |
|---|---|
| Objetivo | Ofrecer chat con historial durable e identidad segura, sin autonomia. |
| Razon de negocio | Mostrar asistencia como diferencial controlado sin exponer datos ni prometer acciones. |
| Alcance | ai-gateway unico; Conversation API; provider configurable; consentimiento; historial; ownership; errores y rate limits. |
| Fuera de alcance | Tools, RAG, embeddings, agentes, acciones, Learning, razonamiento interno, fallback inseguro. |
| Archivos/carpetas | `backend/ai-gateway`, frontend chat, configuracion de providers y migraciones aprobadas. `backend/ai-service` permanece congelado. |
| Modulos | AI Gateway, identity, conversations, frontend. |
| Endpoints | `/api/v1/conversations/*`, feedback futuro controlado, provider status solo Admin; compatibilidad `/api/v1/ai/chat` no es fuente canonica. |
| Tablas | `chat_conversations`, `chat_messages`, `agent_runs`; tenant/consentimiento/retencion; `chat_feedback` posterior. |
| Pruebas | Historial/restart; ownership; idempotencia; timeout; cuota; proveedor caido; redaccion; no secretos. |
| Criterios de aceptacion | Conversacion sobrevive reinicio; usuario solo ve lo propio; fallo provider no es 200 exitoso; localStorage no es canonico. |
| Riesgos | PII a proveedor, costos, fallback mock, prompt logs, dependencia del provider. |
| Dependencias | Fase 4; Conversation API confirmada por ADR; provider aprobado. |
| Dificultad | Alta. |
| Prioridad | P1, posterior a seguridad. |
| Entregable | Chat basico auditable y opcional en demo. |
| Estado | `PARTIAL`: persistencia existe, seguridad y ownership no. |

### Fase 7 - Local demo reproducible

| Campo | Definicion |
|---|---|
| Objetivo | Ejecutar un guion completo sin nube desde un commit y dataset demo. |
| Razon de negocio | Habilitar pitch, validacion y evidencia tecnica repetible. |
| Alcance | Dataset sintetico; device/event real; dashboard; Client Mode; guia; video/capturas; acceptance checklist. Chat solo si Fase 6 PASS. |
| Fuera de alcance | Cloud, datos personales reales, capacidades congeladas. |
| Archivos/carpetas | `docs/deployment/LOCAL_DEMO_GUIDE.md`, scripts/dataset futuros, frontend, servicios P0, carpeta de evidencias gobernada. |
| Modulos | MySQL, device, event, frontend, health; identity; Core/chat solo si aprobados. |
| Endpoints | Health, devices, events y auth; comerciales/chat opcionales segun gates. |
| Tablas | Dataset demo separado sobre tablas canonicas; ninguna seed presentada como evidencia real. |
| Pruebas | Acceptance completa; segunda persona; cold start; restart; backend caido; video sin secretos. |
| Criterios de aceptacion | Guion repetible; flujo P0 real; logs limpios; evidencia con commit, fecha y ambiente. |
| Riesgos | Demo preparada manualmente, datos falsos sin etiqueta, dependencia de internet, video no reproducible. |
| Dependencias | Gates 0-5; Fase 6 opcional. |
| Dificultad | Media. |
| Prioridad | P1 critica. |
| Entregable | Paquete local-demo y evidencia audiovisual. |
| Estado | `BLOCKED`. |

### Fase 8 - Validacion comercial y Fondo Emprender

| Campo | Definicion |
|---|---|
| Objetivo | Convertir el MVP en evidencia de problema, valor, costos y demanda. |
| Razon de negocio | Reducir riesgo comercial y sustentar una postulacion honesta. |
| Alcance | Entrevistas; prospectos; LOI; costos/BOM; pricing; caja; empleo; pitch; readiness; orientacion SENA-SBDC. |
| Fuera de alcance | Inventar traccion, proyectar ventas sin fuentes, radicar sin convocatoria/elegibilidad. |
| Archivos/carpetas | `docs/fondo-emprender`, `docs/CKS`, anexos financieros y legales futuros. |
| Modulos | Producto, finanzas, legal, evidence backend si Fase 5 PASS. |
| Endpoints | Validation APIs si estan aprobadas; no son requisito para hacer entrevistas documentadas. |
| Tablas | Datos reales solo con consentimiento y separacion tenant/demo. |
| Pruebas | Trazabilidad de evidencia; revision financiera; consistencia pitch-demo; privacidad. |
| Criterios de aceptacion | Problema y precio sustentados; costos cotizados; readiness actualizado; frases del pitch respaldadas. |
| Riesgos | Sesgo de confirmacion, muestra pequeña, caja inviable, convocatoria cerrada, documentacion sin mercado. |
| Dependencias | Fase 7 para pitch tecnico; orientacion institucional puede iniciar antes. |
| Dificultad | Alta, principalmente comercial. |
| Prioridad | P1. |
| Entregable | Data room minimo y pitch basado en evidencia. |
| Estado | `BLOCKED`; pitch exploratorio `PARTIAL`. |

### Fase 9 - Pilotos reales

| Campo | Definicion |
|---|---|
| Objetivo | Validar utilidad y operacion en un entorno real controlado. |
| Razon de negocio | Obtener aprendizaje, evidencia y disposicion de continuidad/pago. |
| Alcance | Seleccion; consentimiento; instalacion; soporte; metricas; incidentes; feedback; cierre. |
| Fuera de alcance | Despliegue masivo, SLA empresarial, automatizacion critica, decisiones profesionales. |
| Archivos/carpetas | Plan/acta/evidencias de piloto; runtime aprobado; firmware; soporte. |
| Modulos | Maximo Node, device, event, dashboard, validation/evidence; chat opcional seguro. |
| Endpoints | Flujo P0 y APIs de piloto/evidencia aprobadas. |
| Tablas | Dispositivos/eventos canonicos y registros comerciales con tenant/consentimiento. |
| Pruebas | Preflight; conectividad; recovery; soporte; privacidad; metricas; cierre. |
| Criterios de aceptacion | Piloto autorizado, evidencia verificable, metricas sin inventar y decision documentada. |
| Riesgos | Falla de hardware, conectividad, expectativas, PII, soporte insuficiente, muestra sesgada. |
| Dependencias | Fases 4, 5, 7 y candidato real. |
| Dificultad | Alta. |
| Prioridad | P1. |
| Entregable | Expediente de piloto y decision de continuidad. |
| Estado | `BLOCKED`; no hay piloto confirmado. |

### Fase 10 - Cloud demo

| Campo | Definicion |
|---|---|
| Objetivo | Publicar una demo controlada despues de validar local-demo. |
| Razon de negocio | Facilitar acceso remoto sin comprometer seguridad ni trazabilidad. |
| Alcance | ADR proveedor; DB cloud; variables; TLS; CORS; health publico minimo; backup; rollback; deploy report. |
| Fuera de alcance | Produccion, alta disponibilidad multi-region, Kubernetes, autoscaling complejo. |
| Archivos/carpetas | Infra/config cloud futura, Dockerfiles/Compose aprobado, runbooks, CI/CD minimo. |
| Modulos | Solo runtime aprobado; sin `ai-service`, Automation o Learning congelados. |
| Endpoints | Publicos minimos, autenticados y health sanitizado. |
| Tablas | Migraciones versionadas, backup probado, datos demo. |
| Pruebas | Build de imagen; smoke; CORS; TLS; auth; backup/restore; rollback; secret scan. |
| Criterios de aceptacion | Deploy desde SHA; health real; rollback ejecutable; sin secretos; costo/owner definidos. |
| Riesgos | Exposicion publica, costos, drift, datos reales, backup no probado, localhost. |
| Dependencias | Gate 8 y local-demo estable; identidad/tenant obligatorios. |
| Dificultad | Alta. |
| Prioridad | P2. |
| Entregable | Cloud demo report controlado. |
| Estado | `FUTURE`. |

### Fase 11 - Learning Engine base

| Campo | Definicion |
|---|---|
| Objetivo | Registrar observaciones reales y revisarlas manualmente. |
| Razon de negocio | Crear memoria cognitiva con lineage antes de intentar ML. |
| Alcance | LearningObservation; `sourceType/sourceId`; sensibilidad; consentimiento; revision humana; insight con evidencia. |
| Fuera de alcance | ML, entrenamiento, recomendaciones automaticas, servicio nuevo sin ADR. |
| Archivos/carpetas | Dominio elegido por ADR; docs AI; migraciones versionadas futuras. |
| Modulos | Owners de datos, audit y capacidad Learning aprobada. |
| Endpoints | Observations/insights/review solo despues del ADR. |
| Tablas | Elegir una familia canonica; duplicados `learning_*`, `core_*` y `cle_*` congelados. |
| Pruebas | Lineage; tenant; consentimiento; source inexistente; revision; inmutabilidad de evidencia. |
| Criterios de aceptacion | Observacion real trazable; insight no se publica sin revision; ninguna accion automatica. |
| Riesgos | Aprender de seeds, duplicidad, datos sensibles, falsa inteligencia, owner ambiguo. |
| Dependencias | Datos reales limpios, ADR Learning, seguridad y pilotos. |
| Dificultad | Alta. |
| Prioridad | P2. |
| Entregable | Registro supervisado de observaciones e insights. |
| Estado | `FUTURE`. |

### Fase 12 - Recomendaciones inteligentes supervisadas

| Campo | Definicion |
|---|---|
| Objetivo | Producir patrones y recomendaciones candidatas para revision humana. |
| Razon de negocio | Transformar evidencia acumulada en apoyo de decisiones sin autonomia. |
| Alcance | PatternCandidate; RecommendationCandidate; evidencia; score explicable; aprobacion/rechazo; auditoria. |
| Fuera de alcance | Ejecucion automatica, agentes autonomos, decisiones criticas, control de hardware. |
| Archivos/carpetas | Learning aprobado, AI Gateway para asistencia textual, audit, UI Admin de revision. |
| Modulos | Learning supervisado, audit, Admin Mode; Automation permanece separada. |
| Endpoints | Candidates, review, decision y feedback bajo permisos Admin. |
| Tablas | Patrones/recomendaciones/decisiones canonicas definidas por ADR y lineage. |
| Pruebas | Evidencia minima; tenant; sesgo; duplicados; aprobacion; no ejecucion; trazabilidad. |
| Criterios de aceptacion | Cada candidato cita evidencia; humano decide; sistema no ejecuta cambios. |
| Riesgos | Confianza excesiva, datos insuficientes, sesgo, explicaciones falsas, acoplamiento con Automation. |
| Dependencias | Fase 11 estable y volumen/calidad de datos suficientes. |
| Dificultad | Muy alta. |
| Prioridad | P2/P3. |
| Entregable | Recomendaciones candidatas auditables, sin ejecucion. |
| Estado | `FUTURE`. |

## 5. Gates obligatorios

| Gate | Condicion de entrada | Evidencia de salida | Bloquea |
|---|---|---|---|
| Gate 0 - Repo seguro y versionable | Alcance documental aprobado | Secret scan, `.gitignore`, SHA, remote, rama | Todo cambio funcional |
| Gate 1 - Builds reproducibles | Gate 0 | Backend/frontend/firmware desde instrucciones | Runtime |
| Gate 2 - Runtime local | Gate 1 | MySQL + owners P0 + health | Integracion |
| Gate 3 - Flujo tecnico real | Gate 2 | Device/event persistidos y restart PASS | Dashboard |
| Gate 4 - Dashboard real | Gate 3 | UI consume APIs, no seed principal | Demo |
| Gate 5 - Seguridad P0 | Gate 4 | JWT, tenant, ownership, device auth | Datos reales/pilotos |
| Gate 6 - Local demo | Gates 0-5 | Segunda persona reproduce guion | Pitch tecnico/cloud |
| Gate 7 - Evidencia comercial | Gate 6 para evidencia tecnica | Entrevistas/costos/LOI verificables | Readiness |
| Gate 8 - Piloto real | Gates 5-7 | Expediente, metricas y cierre | Escala comercial |
| Gate 9 - Cloud demo | Gate 6 y seguridad | Deploy report, backup y rollback | Acceso publico |
| Gate 10 - Learning supervisado | Datos reales gobernados | Observaciones/insights revisados | Recomendaciones |

Regla: un gate `BLOCKED` o `FAIL` no se convierte en `PASS` reduciendo el
criterio despues de ejecutar. Se corrige la causa o se reduce formalmente el
alcance del producto y se actualizan contratos, pruebas y pitch.

## 6. Secuencia y paralelismo permitido

Se permite trabajo paralelo solo si no crea dependencias falsas:

- orientacion SENA-SBDC puede comenzar en Fase 0;
- entrevistas de descubrimiento sin captura de datos sensibles pueden
  prepararse mientras se estabiliza el MVP;
- finanzas y cotizaciones pueden avanzar sin esperar cloud;
- seguridad puede diseñarse durante Fases 1-3, pero su gate se valida en Fase 4;
- frontend puede preparar estados UX antes de conectar endpoints;
- no se ejecuta piloto hasta aprobar seguridad y local-demo.

## 7. Que queda congelado

- agentes autonomos;
- audio avanzado y procesamiento de voz;
- ML y entrenamiento de modelos;
- RAG y embeddings;
- tools operativas;
- acciones de IA sobre dispositivos;
- Automation interservicio real;
- brokers/event bus sin necesidad demostrada;
- nuevos microservicios;
- cloud prematuro;
- Learning presentado como funcional;
- recomendaciones automaticas;
- app movil;
- rediseño visual completo;
- limpieza masiva de las 88 tablas.

## 8. Gobierno del roadmap

Cada fase debe producir:

1. issue o historia con alcance;
2. ADR si cambia ownership, datos, seguridad o deployment;
3. rama y commits pequeños;
4. pruebas y logs sanitizados;
5. evidencia vinculada al SHA;
6. actualizacion de documentos afectados;
7. decision `PASS`, `FAIL` o `BLOCKED`;
8. backlog residual sin ocultarlo en el entregable.

El CTO aprueba gates tecnicos. Product valida que la salida demuestra valor.
Security aprueba datos reales, identidad y cloud. El responsable de Fondo
Emprender valida que las afirmaciones del pitch correspondan a evidencia.

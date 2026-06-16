# Database Memory Model — Cognitaria / Maximo Core

## Control documental

| Campo | Valor |
|---|---|
| Estado | Propuesta arquitectónica para aprobación |
| Fecha de corte | 2026-06-14 |
| Motor vigente | MySQL 8.0 para el MVP |
| Alcance | Modelo conceptual y gobierno de datos; no modifica SQL |
| Owners de revisión | CTO, Database Architect, Security Reviewer, Product y responsables de dominio |
| Fuentes principales | Scripts `deployment/mysql/init`, entidades JPA, service boundaries y documentos de AI, Learning y Frontend |

## 1. Propósito

La base de datos debe ser la memoria verificable de Cognitaria. No debe limitarse a almacenar registros de una aplicación: debe conservar qué ocurrió, con quién ocurrió, bajo qué autorización, qué evidencia lo soporta, qué decisión se tomó y qué aprendizaje puede derivarse sin convertir datos inseguros en verdad.

El modelo se organiza en cuatro memorias:

1. **Operational Data:** operación técnica y trazabilidad del runtime.
2. **Commercial Data:** validación de mercado, clientes, pilotos y evidencia empresarial.
3. **Cognitive Data:** observaciones, decisiones, aprendizajes y revisión humana.
4. **Analytical Data:** proyecciones, datasets y features gobernados para analítica futura.

Este documento no declara como canónicas las 88 tablas actuales. Define candidatos, límites y decisiones pendientes. Toda adopción, consolidación o retiro requiere ADR y migración versionada.

## 2. Estado actual resumido

- MySQL 8.0 es el motor actual del MVP y se mantiene en esta fase.
- Existen **88 declaraciones `CREATE TABLE`**, distribuidas en ocho scripts SQL.
- Se identificaron **79 claves foráneas** y al menos **291 índices declarados dentro de tablas**, además de índices creados posteriormente en `schema.sql`.
- Existen modelos legacy, `core_*`, `cle_*`, `fs_*`, chat y enterprise que se superponen.
- `devices` y `events` son los candidatos operacionales P0 bajo `device-service` y `event-service`.
- La Conversation API usa `chat_conversations`, `chat_messages`, `agent_runs` y `agent_tool_calls` en MySQL; el historial es durable, pero la identidad basada en `X-User-Id` no es confiable.
- `/api/v1/ai/chat`, la memoria RAM y `localStorage` no son historial canónico.
- El heartbeat no está confirmado como una serie histórica durable de extremo a extremo.
- El dashboard usa principalmente seeds y no demuestra todavía integración con memoria operacional real.
- `schema.sql` mezcla definición estructural con usuarios y dispositivos demo.
- `seed.sql` existe como directorio vacío, no como script ejecutable.
- Flyway está incluido como dependencia, pero está deshabilitado en servicios inspeccionados.
- Los Compose cargan scripts mediante `/docker-entrypoint-initdb.d`; este mecanismo solo inicializa un volumen nuevo y no sustituye migraciones incrementales.
- Builds y Docker Compose no fueron validados en esta fase.
- El remote Git no está configurado y el commit base continúa pendiente.

## 3. Clasificación de datos

### 3.1 Operational Data

**Propósito:** recordar el estado técnico, los eventos y las acciones del sistema con idempotencia, auditoría y propiedad clara.

| Elemento | Tablas actuales | Faltantes o brechas | Owner recomendado | Riesgo | Prioridad |
|---|---|---|---|---|---|
| Identidad | `users`, `api_tokens` | Roles, membresía por organización, sesiones/revocación y credenciales separadas por tipo de actor | Identity/User Domain, pendiente de implementación | Suplantación, token plano y ausencia de tenant | P0 |
| Dispositivos | `devices`; duplicado en `core_devices` | `organization_id`, ownership explícito y autenticación de dispositivo separada | `device-service` | Acceso cruzado y doble fuente de verdad | P0 |
| Heartbeat | `devices.lastHeartbeat`, eventos y `core_device_health` congelado | Confirmar persistencia durable, idempotencia y proyección de último heartbeat | `device-service` con evento originado en `event-service` | Estado online falso o volátil | P0 |
| Eventos | `events`, `event_snapshots`; duplicado en `core_device_events` | Tenant derivado, clasificación de sensibilidad y política de retención | `event-service` | Crecimiento no gobernado y duplicidad | P0 |
| Automatización | `automation_rules`, `rule_executions`, `domain_outbox_events` | Integración real entre procesos y ownership aprobado | `automation-service`, congelado | Spring Events no cruza procesos | P3 |
| Auditoría | `audit_logs`, `entity_version_history`, `ai_tool_audit_log` | Correlation ID uniforme, actor de servicio y tenant | `audit-service` lógico o plataforma | Trazabilidad fragmentada | P0/P1 |
| Health técnico | `devices`, `core_device_health`, health HTTP | Serie histórica canónica pendiente | `device-service` | Métricas no comparables | P1 |

**Tablas candidatas faltantes, no autorizadas para creación todavía:**

- Una estructura de membresías `user-organization-role`, si identidad y multi-tenant no pueden resolverse con campos controlados.
- Una estructura separada de credenciales de dispositivo con hash, rotación, estado y última utilización.
- Una proyección histórica de salud del dispositivo solo si las consultas de pilotos no pueden derivarse de eventos durables.
- Una bitácora de sesiones o refresh tokens revocables cuando se apruebe el contrato de identidad.

La recomendación P0 para heartbeat no es crear otra tabla por defecto. Debe persistirse `device.heartbeat` en `events` y actualizar `devices.lastHeartbeat` como proyección idempotente. Una tabla especializada solo se justifica con ADR y consultas medibles.

### 3.2 Commercial Data

**Propósito:** recordar validación comercial, compromisos, pilotos y evidencias con trazabilidad suficiente para Fondo Emprender e inversión.

| Elemento | Tablas actuales | Candidato estructural | Owner recomendado | Riesgo | Prioridad |
|---|---|---|---|---|---|
| Prospectos/clientes | `organizations`, `customer_contacts`; duplicado `core_potential_customers` | `organizations` como tenant/prospecto y contactos asociados | `cognitaria-core-service` | Dos identidades comerciales incompatibles | P1 |
| Consentimientos | `data_consents` | `data_consents` | Core + Data Protection | No está conectado a chat, eventos ni exports | P0/P1 |
| Entrevistas | `customer_interviews`; duplicado `core_interviews` | `customer_interviews` | Core | Notas personales sin política uniforme | P1 |
| Dolores | `pain_points`; duplicado `core_pain_points` | `pain_points` | Core | Doble conteo y evidencia débil | P1 |
| Oportunidades | `core_opportunities` | Modelo comercial pendiente de ADR | Core | Queda aislado del modelo de organizaciones | P1 |
| Pilotos | `pilot_projects`; duplicado `core_pilots` | `pilot_projects` | Core | Métricas y dispositivos pueden quedar separados | P1 |
| Métricas | `pilot_metrics`, `metric_*`; duplicado `core_pilot_metrics` | `pilot_metrics` para medición primaria | Core | Definiciones inconsistentes | P1 |
| Evidencias | `project_evidence`; duplicado `core_validation_evidence` | `project_evidence` con ownership explícito | Core | Referencia polimórfica sin FK | P1 |
| Cartas de intención | `letters_of_intent`; duplicado `core_letters_of_intent` | `letters_of_intent` | Core | Doble estado contractual | P1 |
| Reporte Fondo Emprender | `fondo_emprender_metrics_view` | Read model, no fuente primaria | Core/Finance | Puede contar seeds o datos no validados | P1 |

El conjunto `organizations`, `customer_contacts`, `data_consents`, `customer_interviews`, `pain_points`, `pilot_projects`, `pilot_metrics`, `project_evidence` y `letters_of_intent` es el **candidato estructural recomendado**, porque incorpora organización, privacidad, consentimiento y trazabilidad más completa. No debe declararse canónico hasta que una ADR resuelva su relación con las entidades `core_*` implementadas en `cognitaria-core-service`.

**Brechas comerciales:**

- Estado de validación y aprobador de cada evidencia.
- Relación directa y consistente entre evidencia, organización, piloto y carta.
- Fuente del dato: `REAL`, `DEMO`, `SEED`, `IMPORT` o `DERIVED`.
- Responsable de captura y última modificación.
- Modelo de oportunidad integrado al tenant comercial.
- Hitos, presupuesto, empleo proyectado y entregables de Fondo Emprender solo si el proceso de negocio confirma que requieren persistencia propia.

### 3.3 Cognitive Data

**Propósito:** recordar hechos observados y decisiones humanas sin confundir inferencias de IA con conocimiento validado.

| Elemento | Tablas actuales | Estado recomendado | Owner recomendado | Riesgo | Prioridad |
|---|---|---|---|---|---|
| Feedback | `feedback_events`, `chat_feedback`, `cle_feedback_entries` | Mantener fuentes separadas; unificar semántica mediante ADR | Core / `ai-gateway` según origen | Duplicidad y consentimiento incompleto | P1/P2 |
| Observaciones | `learning_observations`, `core_learning_observations`, `cle_learning_observations` | Congelar expansión; `learning_observations` es el candidato más gobernado | Pendiente ADR Learning | Tres verdades de aprendizaje | P2 |
| Fuentes | `cle_learning_sources`, enlaces polimórficos | Congelado; requiere FK o referencia verificable | Pendiente ADR Learning | Linaje declarativo no comprobable | P2 |
| Decisiones | `ai_decisions`, `core_decision_records`, `cle_decision_records` | Congeladas; distinguir decisión humana de propuesta IA | Core/Audit | La IA puede parecer decisor | P2 |
| Insights | `core_insights`, `cle_insights`, `knowledge_items` | Congelados hasta definir estados y revisión | Knowledge Domain | Insight sin evidencia o aprobador | P2 |
| Patrones/recomendaciones | `cle_pattern_candidates`, `cle_recommendation_candidates` | Congelados | Learning futuro | Automatización prematura | P2 |
| Lecciones | `core_lessons_learned`, `knowledge_items` | Pendiente de ADR | Knowledge Domain | Contenido sin linaje | P2 |
| Relaciones | `knowledge_links`, `data_lineage_edges` | Reutilización futura posible | Knowledge/Data Governance | Enlaces polimórficos sin integridad fuerte | P2 |

Regla central: una observación no es un insight; un insight no es una recomendación; una recomendación no es una decisión; y una decisión no autoriza una ejecución automática.

La memoria cognitiva debe conservar:

- fuente verificable;
- tenant y propietario;
- dato original y versión redactada;
- clasificación de sensibilidad;
- consentimiento y finalidad;
- autor humano o servicio originador;
- estado de revisión;
- revisor y fecha;
- evidencia asociada;
- versión de la regla/modelo que produjo una inferencia;
- resultado posterior, cuando exista.

### 3.4 Analytical Data

**Propósito:** preparar analítica y ML futuro sin contaminar los datos operacionales ni entrenar con información no autorizada.

| Elemento | Tablas actuales | Estado recomendado | Owner recomendado | Riesgo | Prioridad |
|---|---|---|---|---|---|
| Datasets legacy | `ml_datasets` | Congelado | Data/AI futuro | Dataset declarado sin materialización validada | P3 |
| Features legacy | `ml_features` | Congelado | Data/AI futuro | Lógica no ejecutable ni versionada | P3 |
| Feature store | `fs_*` | Congelado | Data Platform futuro | Arquitectura adelantada al volumen real | P3 |
| Modelos/evaluaciones | `model_registry`, `model_evaluations` | Congelado | AI Governance futuro | Modelos pueden parecer aprobados sin pipeline | P3 |
| CLE analítico | `cle_dataset_records`, `cle_feature_records`, `cle_model_experiments` | Congelado | Pendiente ADR Learning | Duplicidad con `ml_*` y `fs_*` | P3 |
| Métricas/snapshots | `metric_definitions`, `metric_values`, `analytics_snapshots` | Diseño reutilizable, sin activar | Data/Business | Métricas derivadas de fuentes no canónicas | P2/P3 |
| Calidad/linaje | `data_quality_checks`, `data_lineage_edges`, `fs_feature_lineage_edges` | Diseño reutilizable, sin automatizar | Data Governance | Controles no ejecutados | P2/P3 |

No deben crearse más tablas analíticas hasta:

1. estabilizar identidad y tenant;
2. hacer durables heartbeat y eventos;
3. separar datos reales, demo y seed;
4. aprobar retención y consentimiento;
5. elegir un único modelo de Learning mediante ADR;
6. demostrar consultas analíticas reales.

## 4. Memoria operacional

### 4.1 Dispositivos y ownership

`devices` debe ser el registro canónico candidato. Cada dispositivo necesita:

- identificador externo estable;
- organización propietaria;
- usuario o relación de asignación, cuando aplique;
- tipo, estado y versión;
- estado de credencial sin almacenar secretos en claro;
- última conexión como proyección;
- fechas de alta, modificación, desactivación y borrado lógico;
- fuente del dato y actor de cambio.

`core_devices`, `core_device_configurations`, `core_device_health`, `core_device_firmware` y `core_device_events` quedan congeladas porque duplican dominios asignados a `device-service` y `event-service`.

### 4.2 Heartbeat

El heartbeat confiable requiere:

1. recepción autenticada;
2. validación de `deviceId`, firmware y timestamp;
3. idempotencia;
4. persistencia durable del evento;
5. actualización de la proyección `lastHeartbeat`;
6. auditoría/correlation ID;
7. política de retención;
8. cálculo de online/offline fuera del firmware.

No se considera durable hasta probar reinicio de servicios y base de datos.

### 4.3 Eventos

`events` debe conservar eventos append-only. `deletedAt` no debe usarse para ocultar selectivamente historia operacional sin una política aprobada. Correcciones deben registrarse mediante estado, evento compensatorio o metadatos auditables.

Campos futuros mínimos sujetos a migración:

- tenant/organización derivada;
- source;
- occurred time y received time separados;
- schema/version;
- correlation/idempotency key;
- sensitivity/data classification;
- processing status y error normalizado.

### 4.4 Automatizaciones y ejecuciones

`automation_rules` y `rule_executions` no deben ampliarse hasta reemplazar la comunicación Spring Events entre procesos. `domain_outbox_events` es una capacidad candidata futura, no evidencia de que exista un event bus operativo.

### 4.5 Auditoría

La auditoría debe responder:

- quién o qué servicio actuó;
- para qué tenant;
- qué entidad cambió;
- cuál era la operación;
- cuándo ocurrió;
- cuál fue el correlation ID;
- cuál fue el resultado;
- si se trató de una acción humana, automática o propuesta por IA.

Los payloads auditados deben redactar secretos y datos sensibles.

## 5. Memoria comercial

La memoria comercial debe permitir reconstruir el ciclo:

```text
prospecto
  -> contacto y consentimiento
  -> entrevista
  -> dolor validado
  -> oportunidad
  -> carta de intención
  -> piloto
  -> métrica
  -> evidencia
  -> decisión comercial
  -> reporte Fondo Emprender
```

Cada dato usado para Fondo Emprender debe tener fuente, fecha, responsable, estado de validación y evidencia. Los read models no sustituyen los registros primarios.

### Reglas específicas

- Una entrevista real requiere consentimiento y versión sanitizada antes de uso analítico.
- Una carta debe enlazar organización, contacto y evidencia documental.
- Una métrica de piloto debe incluir definición, unidad, periodo, responsable y evidencia.
- Una evidencia debe tener checksum cuando corresponda y ubicación protegida; la base guarda metadatos, no necesariamente el archivo.
- Los datos demo nunca se incluyen en indicadores oficiales.
- Las proyecciones financieras y de empleo deben distinguirse de resultados observados.

## 6. Memoria cognitiva

El flujo permitido es:

```text
fuente real
  -> observación
  -> revisión humana
  -> patrón candidato
  -> insight
  -> recomendación candidata
  -> decisión humana
  -> resultado observado
```

La base no debe almacenar razonamiento interno del modelo. Campos actuales como `reasoning` en tablas AI son legacy y deben congelarse. Puede almacenarse una justificación breve, normalizada y apta para auditoría, pero no chain-of-thought.

Los estados mínimos futuros deben distinguir `CAPTURED`, `REVIEW_PENDING`, `VALIDATED`, `REJECTED`, `ARCHIVED` y, para recomendaciones, `APPROVED` sin implicar ejecución.

## 7. Memoria analítica

La memoria analítica futura debe construirse desde snapshots o materializaciones reproducibles, no mediante lecturas directas no gobernadas sobre producción.

Todo dataset futuro requiere:

- propósito y owner;
- fuentes canónicas;
- corte temporal;
- versión y hash;
- criterios de inclusión;
- consentimiento aplicable;
- método de anonimización;
- clasificación de sensibilidad;
- calidad medida;
- linaje;
- retención;
- aprobación humana.

`fs_*`, `ml_*` y `cle_*` analítico permanecen congelados. No hay autorización para entrenar, materializar o activar features.

## 8. Datos prohibidos o restringidos

### Prohibidos

- API keys, tokens o secretos en claro.
- Contraseñas planas.
- Claves privadas o credenciales de dispositivos en claro.
- Chain-of-thought o razonamiento interno de proveedores IA.
- Datos de otros clientes fuera de su tenant.
- Cuerpos crudos de errores que puedan contener secretos.
- Datos personales reales dentro de demos o seeds.

### Restringidos

- Conversaciones, entrevistas, soporte y evidencias con datos personales.
- Prompts y respuestas enviados a proveedores externos.
- Audio, biometría o categorías sensibles.
- Identificadores de dispositivo vinculables a personas.
- Direcciones IP, user agents y localizaciones.
- Datos financieros o contractuales.

Los datos restringidos requieren minimización, finalidad, base legal/consentimiento, control de acceso, retención y redacción antes de IA externa.

## 9. Reglas de diseño

### 9.1 Campos obligatorios por clase

| Regla | Aplicación |
|---|---|
| Tenant | `organization_id` o equivalente en toda entidad cliente; no confiar en un valor enviado libremente por frontend |
| Ownership | owner de dominio y propietario del registro separados |
| Auditoría | `created_at`, `updated_at`, `created_by`, `updated_by` cuando la entidad sea mutable |
| Estado | vocabulario controlado y transición validada |
| Borrado | soft delete solo para entidades mutables; eventos/auditoría preferentemente append-only |
| Origen | `data_origin` o mecanismo equivalente: real, demo, seed, importado, derivado |
| Sensibilidad | clasificación de privacidad aplicable |
| Consentimiento | referencia y finalidad cuando se procesen datos personales o para IA |
| Linaje | fuente, versión y transformación para datos derivados |
| Correlación | correlation ID en flujos distribuidos |
| Idempotencia | clave única en ingestión, mensajes y procesos repetibles |

### 9.2 Integridad

- Toda FK lógica crítica debe ser FK física o tener una justificación ADR.
- Referencias polimórficas requieren catálogo de tipos, validación de aplicación y chequeos de calidad.
- No se permiten escrituras cruzadas directas entre servicios owners.
- Los read models pueden duplicar datos, pero deben declarar fuente, versión y mecanismo de actualización.
- Los campos JSON no reemplazan relaciones necesarias para autorización, filtros o integridad.

### 9.3 Retención y anonimización

- Las políticas sembradas en `data_retention_policies` son propuestas, no políticas legales aprobadas.
- No debe ejecutarse borrado/anónimo automático hasta revisión jurídica colombiana, definición de RPO/RTO y prueba de restauración.
- La anonimización debe ser irreversible para el uso declarado; seudonimización no equivale a anonimización.
- Revocar consentimiento debe bloquear nuevos usos y activar el procedimiento definido, sin alterar auditoría legalmente necesaria.

### 9.4 Canonicidad propuesta

| Dominio | Candidato canónico | Estado |
|---|---|---|
| Dispositivos | `devices` | Candidato P0; requiere tenant/ownership |
| Eventos | `events` | Candidato P0; requiere durabilidad validada |
| Conversaciones | `chat_conversations` + `chat_messages` | Candidato P0; requiere identidad y tenant |
| Comercial | `organizations` y tablas relacionadas de scripts 03/05 | Candidato P1; requiere ADR frente a `core_*` |
| Learning | Ninguno aprobado | Congelado hasta ADR |
| Analítica | Ninguno operativo | Congelado |
| Identidad | `users` solo provisional | Requiere contrato y ADR |

## 10. Decisiones y no decisiones

### Decisiones recomendadas

- Mantener MySQL para el MVP.
- No ampliar tablas duplicadas.
- Usar owners de servicio ya documentados.
- Separar datos reales, demo y seed.
- Tratar chat MySQL como candidato de historial, nunca RAM/localStorage.
- Mantener IA, Learning y automatización bajo revisión humana.

### No decidido todavía

- Modelo comercial canónico final.
- Ownership físico de las tablas Learning.
- Namespace final de Conversation API.
- Estrategia multi-tenant completa.
- Periodos legales de retención.
- Particionamiento de eventos.
- Tabla especializada de heartbeat/health.
- Flyway frente a Liquibase, aunque Flyway es la opción recomendada por presencia actual.
- Cualquier cambio futuro de motor, que requeriría ADR independiente.


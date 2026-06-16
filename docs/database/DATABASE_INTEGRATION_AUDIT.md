# Database Integration Audit — Cognitaria / Maximo Core

## Control documental

| Campo | Valor |
|---|---|
| Estado | Auditoría documental |
| Fecha de corte | 2026-06-14 |
| Alcance | Scripts SQL, entidades JPA, servicios y consumidores documentados |
| Exclusiones | No se levantó MySQL, no se ejecutó Docker y no se validaron datos físicos |
| Clasificación | `CANDIDATA`, `PROVISIONAL`, `CONGELAR`, `ADR`, `LEGACY` |

## 1. Propósito

Auditar cómo las tablas actuales se integran con servicios, frontend, AI Gateway, Learning Engine y pilotos. El objetivo es evitar que las 88 tablas se interpreten como 88 fuentes válidas y equivalentes.

La clasificación significa:

- **CANDIDATA:** mejor opción estructural para convertirse en fuente canónica, aún sujeta a validación.
- **PROVISIONAL:** usada o necesaria en el MVP, pero requiere correcciones antes de declararse canónica.
- **CONGELAR:** no ampliar ni conectar nuevos consumidores.
- **ADR:** decisión de ownership/canonicidad pendiente.
- **LEGACY:** diseño anterior que no debe crecer.

## 2. Inventario de almacenamiento

### 2.1 Resumen por script

| Script | Tablas | FKs | Índices internos | Función actual | Riesgo principal |
|---|---:|---:|---:|---|---|
| `schema.sql` | 8 | 8 | 33 | Operación MVP, seeds y views | Mezcla esquema, datos demo y utilidades |
| `02-ai-mvp2-schema.sql` | 4 | 0 | 13 | Memoria/decisiones IA legacy | Sin integridad y con razonamiento/acciones |
| `03-business-learning-schema.sql` | 16 | 21 | 73 | Comercial, consentimiento, learning y ML inicial | Mezcla cuatro dominios |
| `04-feature-store-schema.sql` | 10 | 16 | 37 | Feature store futuro | Arquitectura prematura y seeds analíticos |
| `05-enterprise-data-foundation-schema.sql` | 18 | 14 | 62 | Catálogos, LOI, métricas, linaje y outbox | Capacidades no operativas pueden parecer listas |
| `06-cognitaria-core-foundation-schema.sql` | 17 | 12 | 33 | Modelo paralelo de Core | Duplica comercial, device, event y learning |
| `07-chat-conversations-schema.sql` | 5 | 8 | 12 | Conversaciones durables | Sin tenant, consentimiento ni retención |
| `08-cognitaria-learning-engine-schema.sql` | 10 | 0 | 28 | Learning Engine alternativo | Sin FKs y duplicado |
| **Total** | **88** | **79** | **291** |  |  |

Notas:

- Los índices creados fuera de `CREATE TABLE`, como los dos índices adicionales de `events`, no están incluidos en 291.
- La presencia en un script no demuestra que la tabla exista en una base actualmente ejecutada.
- `CREATE TABLE IF NOT EXISTS` puede ocultar divergencias entre la definición esperada y una tabla antigua.

### 2.2 Operational y AI legacy

| Tabla | Dominio | Owner actual | Owner recomendado | Tipo | Estado | Duplicidad | Riesgo | Acción |
|---|---|---|---|---|---|---|---|---|
| `users` | Identity | Compartida/indefinida | Identity/User Domain | Operacional | PROVISIONAL | Referenciada por varios dominios | Sin tenant, roles ni ownership robusto | Mantener para MVP; ADR e identidad P0 |
| `devices` | Device | `device-service` y entidad duplicada en `shared` | `device-service` | Operacional | CANDIDATA | `core_devices` | Sin tenant; modelo compartido | Hacer canónica tras identidad/ownership |
| `events` | Event | `event-service` vía entidad en `shared` | `event-service` | Operacional | CANDIDATA | `core_device_events` | Tenant y retención ausentes | Hacer durable y canónica P0 |
| `event_snapshots` | Event read model | Sin owner explícito | `event-service` | Operacional | ADR | Snapshots/analytics alternativos | Semántica y actualización no probadas | Congelar uso nuevo hasta caso real |
| `automation_rules` | Automation | `automation-service` | `automation-service` | Operacional | PROVISIONAL | Reglas/decisiones AI | Integración entre procesos rota | Congelar nuevas capacidades |
| `rule_executions` | Automation | `automation-service` | `automation-service` | Operacional | PROVISIONAL | Tool/agent audit | Puede registrar ejecución no conectada | Mantener sin ampliar |
| `api_tokens` | Security | Indefinido | Identity/Security | Restringido | LEGACY | Futuras credenciales/sesiones | Guarda `token` y `tokenHash` | Migrar a hash/rotación tras ADR |
| `audit_logs` | Audit | Compartido | Audit/Platform | Operacional | CANDIDATA | `ai_tool_audit_log`, version history | Sin tenant/correlation/service actor | Extender por migración P0/P1 |
| `ai_memory_long_term` | AI legacy | `ai-service`/legacy | Ninguno para MVP | Cognitivo | LEGACY | Learning/knowledge/chat | Sin FKs; razonamiento y contexto sensible | CONGELAR |
| `ai_decisions` | AI legacy | `ai-service`/legacy | Ninguno para MVP | Cognitivo | LEGACY | Core/CLE decisions | Puede representar ejecución autónoma | CONGELAR |
| `ai_tool_audit_log` | AI legacy | `ai-service`/legacy | Audit futuro si ADR | Auditoría | LEGACY | `agent_tool_calls`, `audit_logs` | Sin FKs; payloads sensibles | CONGELAR |
| `ai_context_snapshots` | AI legacy | `ai-service`/legacy | AI Gateway solo si se rediseña | Cognitivo | LEGACY | Context/knowledge snapshots | Contexto potencialmente sensible | CONGELAR |

### 2.3 Commercial, consent y learning inicial

| Tabla | Dominio | Owner actual | Owner recomendado | Tipo | Estado | Duplicidad | Riesgo | Acción |
|---|---|---|---|---|---|---|---|---|
| `organizations` | Customer/Tenant | Sin servicio activo claro | Core/Customer Domain | Comercial | CANDIDATA | `core_potential_customers` parcial | No conecta a users/devices/chat | ADR comercial y tenant |
| `customer_contacts` | Customer | Sin servicio activo claro | Core/Customer Domain | Comercial/PII | CANDIDATA | Campos en `core_potential_customers` | PII y consentimiento parcial | Mantener candidato |
| `data_consents` | Privacy | Sin owner operativo | Core + Data Protection | Legal/PII | CANDIDATA | Flags dispersos | No enlaza chat ni exports | Integrar después de identidad |
| `customer_interviews` | Validation | Sin servicio activo claro | `cognitaria-core-service` | Comercial/PII | CANDIDATA | `core_interviews` | Notas crudas y sanitizadas sin enforcement | ADR; proteger y auditar |
| `pain_points` | Validation | Sin servicio activo claro | `cognitaria-core-service` | Comercial | CANDIDATA | `core_pain_points` | Doble conteo | ADR; elegir una tabla |
| `pilot_projects` | Pilot | Sin servicio activo claro | `cognitaria-core-service` | Comercial | CANDIDATA | `core_pilots` | FK a device sin tenant uniforme | ADR; modelo recomendado |
| `pilot_metrics` | Pilot | Sin servicio activo claro | `cognitaria-core-service` | Comercial | CANDIDATA | `core_pilot_metrics`, `metric_values` | Definición de métrica no obligatoria | Normalizar tras ADR |
| `project_evidence` | Evidence | Sin servicio activo claro | `cognitaria-core-service` | Comercial/Documental | CANDIDATA | `core_validation_evidence` | Referencia polimórfica sin FK | Añadir ownership/validación futura |
| `knowledge_items` | Knowledge | Sin servicio activo claro | Knowledge Domain | Cognitivo | ADR | Core/CLE insights/lessons | Mezcla tipos y contenido JSON | CONGELAR |
| `incident_reports` | Support/Operations | Sin servicio activo claro | Support/Device según caso | Operacional/Cognitivo | ADR | Health/events/support | Owner y tenant ambiguos | No conectar hasta ADR |
| `feedback_events` | Feedback | Sin servicio activo claro | Core/Product | Cognitivo | CANDIDATA | Chat/CLE feedback | Fuentes heterogéneas | Mantener como candidato general |
| `learning_observations` | Learning | Sin owner final | Pendiente ADR Learning | Cognitivo | ADR | `core_*`, `cle_*`, AI memory | Duplicidad, aunque posee mejor gobierno | CONGELAR expansión |
| `ml_datasets` | ML | Sin runtime | Data/AI futuro | Analítico | CONGELAR | `fs_*`, `cle_dataset_records` | Dataset declarativo no validado | CONGELAR |
| `ml_features` | ML | Sin runtime | Data/AI futuro | Analítico | CONGELAR | `fs_*`, `cle_feature_records` | Lógica no ejecutada | CONGELAR |
| `model_registry` | ML Governance | Sin runtime | AI Governance futuro | Analítico | CONGELAR | `cle_model_experiments` | Puede sugerir modelos aprobados | CONGELAR |
| `model_evaluations` | ML Governance | Sin runtime | AI Governance futuro | Analítico | CONGELAR | CLE experiments/metrics | Sin pipeline reproducible | CONGELAR |

### 2.4 Feature store

| Tabla | Dominio | Owner actual | Owner recomendado | Tipo | Estado | Duplicidad | Riesgo | Acción |
|---|---|---|---|---|---|---|---|---|
| `fs_feature_categories` | Feature Store | Ninguno | Data Platform futuro | Analítico | CONGELAR | Catálogos enterprise | Seeds pueden parecer producción | No ampliar |
| `fs_feature_definitions` | Feature Store | Ninguno | Data Platform futuro | Analítico | CONGELAR | `ml_features`, CLE features | Fuentes apuntan a tablas no canónicas | No ampliar |
| `fs_feature_versions` | Feature Store | Ninguno | Data Platform futuro | Analítico | CONGELAR | Entity version history parcial | Sin generación probada | No ampliar |
| `fs_feature_recalculation_policies` | Feature Store | Ninguno | Data Platform futuro | Analítico | CONGELAR | Jobs/automation | Políticas no ejecutadas | No ampliar |
| `fs_generation_jobs` | Feature Store | Ninguno | Data Platform futuro | Analítico | CONGELAR | Automation/jobs | FKs incompletas hacia dataset | No ampliar |
| `fs_feature_values` | Feature Store | Ninguno | Data Platform futuro | Analítico | CONGELAR | Metric/CLE feature values | Alto crecimiento prematuro | No materializar |
| `fs_feature_lineage_edges` | Lineage | Ninguno | Data Governance futuro | Analítico | CONGELAR | `data_lineage_edges` | Linaje fragmentado | ADR futuro |
| `fs_dataset_definitions` | Dataset | Ninguno | Data Platform futuro | Analítico | CONGELAR | `ml_datasets`, CLE datasets | Tres catálogos | No ampliar |
| `fs_dataset_features` | Dataset | Ninguno | Data Platform futuro | Analítico | CONGELAR | CLE/ML mappings | Sin dataset real | No ampliar |
| `fs_dataset_materializations` | Dataset | Ninguno | Data Platform futuro | Analítico | CONGELAR | Analytics snapshots | URI y calidad sin pipeline | No materializar |

### 2.5 Enterprise foundation

| Tabla | Dominio | Owner actual | Owner recomendado | Tipo | Estado | Duplicidad | Riesgo | Acción |
|---|---|---|---|---|---|---|---|---|
| `cat_data_domains` | Governance | Ninguno | Data Governance | Catálogo | ADR | Clasificaciones documentales | Catálogo no aplicado | Conservar sin ampliar |
| `cat_entity_types` | Governance | Ninguno | Data Governance | Catálogo | ADR | Tipos polimórficos | Puede quedar desactualizado | Conservar sin ampliar |
| `cat_privacy_levels` | Privacy | Ninguno | Data Protection | Catálogo | CANDIDATA | Enums repetidos | Doble fuente enum/catálogo | ADR de clasificación |
| `cat_lifecycle_statuses` | Governance | Ninguno | Data Governance | Catálogo | ADR | Estados por tabla | No utilizado | Congelar |
| `letters_of_intent` | Commercial | Sin servicio activo claro | `cognitaria-core-service` | Comercial/Legal | CANDIDATA | `core_letters_of_intent` | Doble contrato/estado | ADR; modelo recomendado |
| `tag_namespaces` | Knowledge | Ninguno | Knowledge/Data Governance | Catálogo | ADR | Tags JSON | Complejidad prematura | Congelar |
| `tags` | Knowledge | Ninguno | Knowledge/Data Governance | Catálogo | ADR | Tags JSON | No hay consumidor | Congelar |
| `tag_aliases` | Knowledge | Ninguno | Knowledge/Data Governance | Catálogo | ADR | Ninguna relevante | No hay consumidor | Congelar |
| `entity_tags` | Knowledge | Ninguno | Knowledge/Data Governance | Cognitivo | ADR | Tags dentro de entidades | Referencia polimórfica | Congelar |
| `knowledge_links` | Knowledge | Ninguno | Knowledge Domain | Cognitivo | ADR | Data/feature lineage | Integridad polimórfica | Congelar |
| `metric_definitions` | Metrics | Ninguno | Core/Data futuro | Analítico | ADR | `pilot_metrics`, FS | Definición separada no usada | Congelar |
| `metric_values` | Metrics | Ninguno | Core/Data futuro | Analítico | ADR | Pilot/FS values | Duplicación de agregados | Congelar |
| `analytics_snapshots` | Analytics | Ninguno | Data Platform futuro | Analítico | CONGELAR | Event snapshots/materializations | Sin pipeline | Congelar |
| `data_lineage_edges` | Lineage | Ninguno | Data Governance futuro | Analítico | ADR | FS lineage/CLE sources | Sin validación de referencias | Congelar |
| `data_quality_checks` | Data Quality | Ninguno | Data Governance futuro | Analítico | ADR | Health/audit | No existe ejecutor | Congelar |
| `data_retention_policies` | Privacy | Ninguno | Data Protection + DBA | Gobierno | CANDIDATA | Reglas documentales | Seeds no son política legal aprobada | No ejecutar; revisión jurídica |
| `entity_version_history` | Audit | Ninguno | Audit/Platform | Auditoría | ADR | Snapshots/audit logs | Puede almacenar PII completa | Rediseñar antes de usar |
| `domain_outbox_events` | Integration | Ninguno activo | Integration/Platform | Operacional | CANDIDATA FUTURA | Events/event bus | No está conectado | Congelar hasta automation ADR |

### 2.6 Cognitaria Core paralelo

| Tabla | Dominio | Owner actual | Owner recomendado | Tipo | Estado | Duplicidad | Riesgo | Acción |
|---|---|---|---|---|---|---|---|---|
| `core_potential_customers` | Validation | Core | Core | Comercial | ADR | `organizations`/contacts | Sin tenant/consent/privacy | CONGELAR expansión |
| `core_interviews` | Validation | Core | Core | Comercial | ADR | `customer_interviews` | Menor gobierno de PII | CONGELAR expansión |
| `core_pain_points` | Validation | Core | Core | Comercial | ADR | `pain_points` | Menor gobierno | CONGELAR expansión |
| `core_opportunities` | Commercial | Core | Core | Comercial | ADR | Sin equivalente completo | Aislada de organizations | Preservar; decidir migración |
| `core_letters_of_intent` | Validation | Core | Core | Comercial | ADR | `letters_of_intent` | Menos enlaces/privacidad | CONGELAR expansión |
| `core_pilots` | Validation | Core | Core | Comercial | ADR | `pilot_projects` | Sin tenant/consent/device | CONGELAR expansión |
| `core_pilot_metrics` | Validation | Core | Core | Comercial | ADR | `pilot_metrics`, metrics | Métrica sin definición formal | CONGELAR expansión |
| `core_validation_evidence` | Validation | Core | Core | Comercial | ADR | `project_evidence` | Sin status/checksum/privacy | CONGELAR expansión |
| `core_devices` | Device | Core | `device-service` | Operacional | CONGELAR | `devices` | Viola boundary recomendado | No usar para nuevas funciones |
| `core_device_configurations` | Device | Core | `device-service` | Operacional | CONGELAR | Configuración futura | Owner incorrecto | No ampliar |
| `core_device_health` | Device | Core | `device-service` | Operacional | CONGELAR | Heartbeat/events | Doble estado | No ampliar |
| `core_device_firmware` | Device | Core | `device-service` | Operacional | CONGELAR | Firmware en `devices` | Version unique global cuestionable | No ampliar |
| `core_device_events` | Event | Core | `event-service` | Operacional | CONGELAR | `events` | Viola boundary recomendado | No usar |
| `core_learning_observations` | Learning | Core | Pendiente ADR | Cognitivo | CONGELAR | Legacy/CLE learning | Sin tenant/linaje/revisión | No ampliar |
| `core_decision_records` | Knowledge | Core | Core/Knowledge tras ADR | Cognitivo | CONGELAR | AI/CLE decisions | Sin actor/evidencia | No ampliar |
| `core_insights` | Knowledge | Core | Knowledge tras ADR | Cognitivo | CONGELAR | CLE/knowledge items | Acción recomendada sin review | No ampliar |
| `core_lessons_learned` | Knowledge | Core | Knowledge tras ADR | Cognitivo | CONGELAR | Knowledge items | Sin evidencia/owner | No ampliar |

### 2.7 Chat durable

| Tabla | Dominio | Owner actual | Owner recomendado | Tipo | Estado | Duplicidad | Riesgo | Acción |
|---|---|---|---|---|---|---|---|---|
| `chat_conversations` | AI Chat | `ai-gateway` | `ai-gateway` | Operacional/PII | CANDIDATA | RAM/localStorage | Sin tenant ni consentimiento | P0: identidad/tenant |
| `chat_messages` | AI Chat | `ai-gateway` | `ai-gateway` | Operacional/PII | CANDIDATA | RAM/localStorage | Contenido sensible y sin retención | P0: políticas/redacción |
| `agent_runs` | AI Audit | `ai-gateway` | `ai-gateway` | Auditoría | CANDIDATA | AI decisions/tool audit | Metadata útil, pero tenant heredado | Mantener; no exponer al cliente |
| `agent_tool_calls` | AI Tools | `ai-gateway` | `ai-gateway` | Auditoría sensible | CONGELAR | `ai_tool_audit_log` | Tools operativas congeladas; payloads | No activar tools |
| `chat_feedback` | AI Feedback | SQL sin entidad JPA detectada | `ai-gateway` | Cognitivo | PROVISIONAL | `feedback_events`, CLE feedback | API durable no confirmada | ADR/API futura P2 |

### 2.8 Cognitaria Learning Engine alternativo

| Tabla | Dominio | Owner actual | Owner recomendado | Tipo | Estado | Duplicidad | Riesgo | Acción |
|---|---|---|---|---|---|---|---|---|
| `cle_learning_observations` | Learning | Core/servicio no desplegado | Pendiente ADR | Cognitivo | CONGELAR | Legacy/Core learning | Sin FKs ni tenant | No ampliar |
| `cle_learning_sources` | Learning | Indefinido | Pendiente ADR | Linaje | CONGELAR | Data lineage | Referencias no verificables | No ampliar |
| `cle_insights` | Learning | Indefinido | Pendiente ADR | Cognitivo | CONGELAR | Core insights | Sin relación a observaciones | No ampliar |
| `cle_decision_records` | Learning | Indefinido | Pendiente ADR | Cognitivo | CONGELAR | AI/Core decisions | Sin actor/tenant | No ampliar |
| `cle_feedback_entries` | Learning | Indefinido | Pendiente ADR | Cognitivo | CONGELAR | Feedback/chat | IDs sin FK | No ampliar |
| `cle_pattern_candidates` | Learning | Indefinido | Pendiente ADR | Cognitivo | CONGELAR | Ninguna canónica | Evidencia en texto | No ampliar |
| `cle_recommendation_candidates` | Learning | Indefinido | Pendiente ADR | Cognitivo | CONGELAR | Core insights/AI decisions | Human approval solo booleano | No ampliar |
| `cle_dataset_records` | Learning/ML | Indefinido | Data/AI futuro | Analítico | CONGELAR | ML/FS datasets | Anonimización solo booleano | No ampliar |
| `cle_feature_records` | Learning/ML | Indefinido | Data/AI futuro | Analítico | CONGELAR | ML/FS features | Valor TEXT y fuente sin FK | No ampliar |
| `cle_model_experiments` | Learning/ML | Indefinido | AI Governance futuro | Analítico | CONGELAR | Model registry/evaluations | Sin FK a dataset | No ampliar |

## 3. Tablas legacy frente a tablas Core

### 3.1 Duplicidades principales

| Capacidad | Modelo A | Modelo B | Modelo C | Recomendación |
|---|---|---|---|---|
| Dispositivo | `devices` | `core_devices` | Entidades `Device` en `shared` y `device-service` | `devices` bajo `device-service`; eliminar duplicación de modelo solo en fase posterior |
| Evento | `events` | `core_device_events` | `Event` en `shared` | `events` bajo `event-service` |
| Cliente | `organizations` + contacts | `core_potential_customers` | Seeds frontend | Modelo organization como candidato; ADR |
| Entrevista | `customer_interviews` | `core_interviews` | Seeds frontend | Modelo legacy gobernado como candidato; ADR |
| Piloto | `pilot_projects` | `core_pilots` | Seeds frontend | Modelo legacy gobernado como candidato; ADR |
| Evidencia | `project_evidence` | `core_validation_evidence` | Archivos/documentos | Modelo legacy gobernado como candidato; ADR |
| Carta | `letters_of_intent` | `core_letters_of_intent` | Documentos físicos | `letters_of_intent` como candidato; ADR |
| Learning observation | `learning_observations` | `core_learning_observations` | `cle_learning_observations` | Todo congelado; ADR |
| Decisión | `ai_decisions` | `core_decision_records` | `cle_decision_records` | Separar propuesta IA de decisión humana; ADR |
| Dataset | `ml_datasets` | `fs_dataset_definitions` | `cle_dataset_records` | Todo congelado |
| Feature | `ml_features` | `fs_feature_definitions/values` | `cle_feature_records` | Todo congelado |

### 3.2 Criterio de selección

La selección no se basa en el prefijo más nuevo. Debe considerar:

- owner de dominio;
- uso real en código;
- tenant y autorización;
- privacidad y consentimiento;
- integridad referencial;
- capacidad de migrar sin pérdida;
- contratos API;
- trazabilidad de Fondo Emprender;
- costo de mantener duplicidad.

### 3.1 Inventario de entidades Java

Se detectaron 26 entidades JPA reales en 27 archivos coincidentes con `@Entity`; uno corresponde a `@EntityScan`.

| Área | Entidades detectadas | Observación |
|---|---:|---|
| `device-service` | 1 | Mapea `devices` |
| `shared` | 2 | Mapea `devices` y `events`; duplica ownership técnico |
| `automation-service` | 2 | Mapea reglas y ejecuciones |
| `ai-gateway` | 4 | Conversación, mensaje, run y tool call |
| `cognitaria-core-service` | 17 | Comercial, device, event y knowledge duplicados |
| Otras tablas SQL | 62 | Sin entidad JPA detectada en la inspección |

Riesgos:

- `shared` posee entidades JPA de dominios que deberían pertenecer a servicios owners.
- `chat_feedback` existe en SQL, pero no se detectó entidad JPA equivalente.
- La mayoría de las tablas enterprise, feature store y CLE no tienen consumidor Java comprobado.
- `ddl-auto: validate` puede detectar algunas diferencias, pero los builds no están validados.

## 4. Integración con servicios

### `device-service`

- **Usa/debería usar:** `devices`.
- **No debe tocar:** `core_devices`, `core_device_events`, tablas comerciales o chat.
- **Brechas:** tenant, credencial de dispositivo, heartbeat durable, ownership.
- **Riesgo:** entidad `Device` duplicada en `shared`.

### `event-service`

- **Usa/debería usar:** `events`; `event_snapshots` solo si se aprueba su caso.
- **No debe tocar:** `core_device_events`, tablas Core comerciales o Learning.
- **Brechas:** tenant derivado, `source`, occurred/received time, retención.
- **Riesgo:** entidad Event vive en `shared`, no bajo el owner.

### `cognitaria-core-service`

- **Debe enfocarse:** organizaciones/clientes, validación, entrevistas, oportunidades, cartas, pilotos, métricas, evidencias y conocimiento aprobado.
- **No debe ampliar:** device, event ni Learning duplicado.
- **Brecha:** sus entidades apuntan a `core_*`, mientras el modelo 03/05 es más gobernado.
- **Decisión:** ADR comercial antes de conectar frontend o migrar datos.

### `ai-gateway`

- **Usa/debería usar:** `chat_conversations`, `chat_messages`, `agent_runs`; `chat_feedback` en fase futura.
- **No debe usar como memoria canónica:** RAM, localStorage, `ai_memory_long_term`.
- **No debe ampliar:** `ai-service` ni tables de decisiones autónomas.
- **Brechas:** tenant, consentimiento, retención y redacción.

### `ai-service`

- **Estado:** legacy temporal.
- **Tablas asociadas:** `ai_*` de manera conceptual, sin integridad fuerte.
- **Acción:** congelar; reactivación solo mediante ADR y sin duplicar AI Gateway.

### `automation-service`

- **Usa:** `automation_rules`, `rule_executions`.
- **Problema:** Spring Events no cruza procesos.
- **Acción:** congelar evolución; `domain_outbox_events` es candidato futuro, no integración activa.

### `user-service`

- **Estado:** placeholder/no owner operativo confirmado.
- **Tabla provisional:** `users`.
- **Brecha:** roles, tenant, sesiones, ownership y reemplazo de `X-User-Id`.

### `shared`

- **Problema:** contiene entidades JPA `Device` y `Event`.
- **Regla recomendada:** compartir contratos/tipos, no ownership de persistencia.
- **Acción futura:** mover ownership solo después del baseline y sin romper builds.

### Learning Service futuro

- No debe crearse antes de ADR.
- No debe asumir ninguna de las tres familias de tablas como canónica.
- Su primera capacidad, cuando se apruebe, será observación real + revisión humana.

## 5. Integración con frontend

| Experiencia | Datos actuales | Fuente futura | Restricción |
|---|---|---|---|
| Admin Dashboard | Principalmente seeds | Read APIs sobre owners canónicos | Etiquetar mock/demo hasta conexión real |
| Dispositivos | Seeds/mock | `device-service` -> `devices` | No leer DB directamente |
| Eventos | Seeds/mock | `event-service` -> `events` | No mostrar payload sensible |
| Pilotos/evidencias | Seeds | Core sobre modelo comercial aprobado | No mezclar `core_*` y legacy |
| Chat | Parcialmente real | `ai-gateway` -> chat MySQL | Identidad y tenant antes de multiusuario |
| Client Mode | Parcial/mock | APIs filtradas por ownership | No exponer JSON, firmware, tablas o servicios |

Datos que no deben mostrarse:

- hashes, tokens, claves y secretos;
- prompts internos, razonamiento o payloads de herramientas;
- datos de otros tenants;
- notas crudas de entrevistas;
- logs técnicos sin redacción;
- errores downstream crudos;
- indicadores que mezclen seeds con registros reales.

## 6. Integración con AI Gateway

### Historial canónico candidato

`chat_conversations` y `chat_messages` son el único candidato durable actual. `agent_runs` agrega trazabilidad de proveedor, modelo, latencia, estado y trace.

### Brechas

- `organization_id`/tenant ausente.
- Ownership depende de `user_id` proveniente de una identidad insegura.
- Consentimiento para procesamiento externo no está relacionado.
- No hay clasificación de sensibilidad ni estado de redacción por mensaje.
- No hay política ejecutada de retención.
- `chat_feedback` no tiene API durable confirmada.
- `agent_tool_calls` puede contener request/response sensibles.

### Reglas

- No guardar chain-of-thought.
- No guardar cuerpos crudos de errores del proveedor.
- No enviar mensajes a IA externa sin base permitida.
- No usar seeds ni heartbeat volátil como contexto real.
- No exponer tablas de agente a Client Mode.

## 7. Integración con Learning Engine

Fuentes futuras posibles:

- eventos durables y normalizados;
- estado de dispositivo propio;
- entrevistas sanitizadas con consentimiento;
- pilotos, métricas y evidencias validadas;
- feedback humano;
- conversaciones autorizadas y redactadas.

No confiables todavía:

- seeds de frontend;
- RAM/localStorage;
- heartbeat no validado;
- `context/` desactualizado;
- respuestas downstream tratadas como HTTP 200;
- tablas CLE sin FKs;
- insights/recomendaciones no revisados.

Toda observación futura requiere tenant, source ID, source version/hash, sensibilidad, consentimiento, creador, timestamp y estado de revisión.

## 8. Integración con Fondo Emprender y brechas transversales

### 8.1 Soporte para Fondo Emprender

| Evidencia requerida | Fuente candidata | Brecha |
|---|---|---|
| Prospectos/clientes | `organizations`, `customer_contacts` | Separar real/demo y validar consentimiento |
| Entrevistas | `customer_interviews` | Aprobación, sanitización y evidencia de realización |
| Dolores | `pain_points` | Linaje a entrevista y conteo sin duplicados |
| Cartas de intención | `letters_of_intent` + `project_evidence` | ADR frente a `core_*`; documento protegido |
| Pilotos | `pilot_projects` | Owner, dispositivo, fechas y estado verificables |
| Métricas | `pilot_metrics` | Definición, baseline, meta y evidencia |
| Evidencias | `project_evidence` | Hash, validador, fecha, organización/piloto |
| Reportes | Views/read models | Excluir seeds y conservar fecha de corte |
| Empleo/inversión | No existe modelo canónico específico | Definir necesidad con Finanzas antes de crear tablas |

`fondo_emprender_metrics_view` es una proyección útil, pero no debe usarse para presentación oficial hasta validar que sus fuentes son canónicas y contienen únicamente datos reales.

### 8.2 Campos faltantes y consistencia

### Tenant y ownership

Faltan de forma crítica en:

- `users`, `devices`, `events`;
- todas las tablas de chat;
- `core_*`;
- `cle_*`;
- `ai_*`;
- automatización y auditoría.

No todas las tablas requieren una columna tenant directa si la relación se deriva con una FK no ambigua. La autorización no debe depender de joins polimórficos o valores enviados por frontend.

### Auditoría

`created_at/createdAt` está extendido, pero `created_by`, `updated_by` y actor de servicio son excepcionales. Deben incorporarse primero en entidades mutables y sensibles.

### Consentimiento y sensibilidad

- `data_consents` y campos de privacidad existen en el modelo 03/05.
- Chat, operational core, `core_*`, `cle_*` y `ai_*` no están integrados a ese gobierno.
- Los flags `usableForAnonymizedLearning` no prueban consentimiento vigente ni anonimización efectiva.

### Linaje

- Existe en `data_lineage_edges`, `fs_feature_lineage_edges` y referencias CLE.
- No hay un mecanismo único ni enforcement.
- El linaje polimórfico debe incluir versión/hash y chequeos de existencia.

### Estados

- Se usan ENUM, VARCHAR y catálogos simultáneamente.
- Estados equivalentes tienen valores diferentes.
- Debe definirse por dominio, no mediante un enum empresarial universal.

### Naming

- Legacy usa `camelCase`; Core/chat/CLE usa `snake_case`.
- No renombrar ahora.
- Seleccionar convención para objetos nuevos mediante ADR de migración.

### 8.3 Relaciones faltantes

1. Usuario-organización-rol.
2. Dispositivo-organización y asignación autorizada.
3. Conversación-organización-consentimiento.
4. Evento-organización derivada o materializada con integridad.
5. Evidencia-organización/piloto/carta con relación verificable.
6. Oportunidad-organización dentro del modelo comercial elegido.
7. Observación-fuente-evidencia-revisor.
8. Insight-observaciones que lo soportan.
9. Recomendación-insight-evidencia-aprobador.
10. Dataset-consentimientos y fuentes versionadas.
11. Auditoría-correlation ID-tenant-service actor.

## 9. Riesgos

| Riesgo | Severidad | Impacto |
|---|---|---|
| Duplicidad de tablas canónicas | Crítica | Escrituras divergentes y reportes contradictorios |
| Ownership ambiguo | Crítica | Varios servicios escriben el mismo concepto |
| Sin tenant en P0 | Crítica | Exposición cruzada de datos |
| Identidad por `X-User-Id` | Crítica | Suplantación y conversaciones ajenas |
| Token plano en `api_tokens` | Crítica | Compromiso de credenciales |
| Seeds mezclados con schema | Alta | Métricas y demos presentadas como reales |
| Learning sin FK/linaje | Alta | Inferencias no auditables |
| Conversaciones sensibles | Alta | Privacidad, retención y proveedor externo |
| Sin migraciones versionadas | Alta | Entornos divergentes e irreproducibles |
| Scripts solo para volumen nuevo | Alta | Cambios no llegan a bases existentes |
| Catálogos/políticas sembrados no aprobados | Alta | Reglas técnicas tratadas como política legal |
| Eventos sin retención validada | Alta | Crecimiento y costo |
| HTTP 200 con error downstream | Alta | Datos de éxito falsos |
| `CREATE TABLE IF NOT EXISTS` | Media/Alta | Oculta drift estructural |
| Índices no verificados físicamente | Media | Suposiciones de rendimiento |
| Compose/builds no validados | Alta | No se conoce el esquema runtime real |

## 10. Recomendación final

No implementar consolidaciones ni índices hasta completar:

1. baseline Git y remote;
2. Maven Wrapper y builds;
3. validación de Compose en entorno desechable;
4. dump estructural de la base real;
5. ADRs de ownership;
6. elección de herramienta de migración;
7. identidad/tenant P0;
8. plan de backup y restauración.

La primera consolidación debe limitarse a dispositivos, eventos, heartbeat y conversación segura. Comercial se aborda después mediante ADR; Learning y analítica permanecen congelados.

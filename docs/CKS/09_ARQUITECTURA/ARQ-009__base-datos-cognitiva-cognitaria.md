# ARQ-009 Base de Datos Cognitiva de Cognitaria

## Metadatos

| Campo | Valor |
|---|---|
| ID documental | ARQ-009 |
| Dominio CKS | 09_ARQUITECTURA |
| Fecha de referencia | 2026-06-03 |
| Responsable principal | Arquitecto de Datos Enterprise |
| Estado | Borrador arquitectonico |
| Version | v01 |
| Alcance | Modelo objetivo de memoria empresarial para Cognitaria / Maximo Core |

## 1. Proposito

La Base de Datos Cognitiva de Cognitaria es la memoria empresarial de largo plazo. Su objetivo no es solo guardar registros operativos, sino conservar conocimiento verificable durante anos: que paso, con quien, por que se decidio, que evidencia lo soporta, que se aprendio, que patron aparecio, que automatizacion funciono y que datos pueden usarse despues para analitica o IA.

Esta base debe soportar cinco familias de datos:

| Familia | Proposito | Ejemplos |
|---|---|---|
| Datos operativos | Ejecutar y monitorear Maximo Core | usuarios, dispositivos, eventos, reglas, auditoria |
| Datos comerciales | Gestionar mercado, clientes y traccion | clientes, contactos, entrevistas, cartas, pilotos |
| Datos cognitivos | Convertir operacion en conocimiento reutilizable | aprendizajes, observaciones, decisiones, incidencias |
| Datos analiticos | Medir, comparar y priorizar | metricas, agregados, cohorts, vistas, KPIs |
| Datos para IA futura | Preparar datasets gobernados, features y evaluaciones | datasets, features, embeddings, modelos, evaluaciones |

Principio rector:

```text
Cognitaria no debe entrenar ni automatizar decisiones con datos que no pueda explicar, clasificar, auditar, versionar y retirar.
```

## 2. Arquitectura de datos objetivo

La arquitectura recomendada es hibrida:

| Capa | Funcion | Tecnologia inicial sugerida | Evolucion |
|---|---|---|---|
| OLTP operacional | Transacciones del producto | MySQL actual | Particionado, replicas, CDC |
| Evidencia documental | Archivos, fotos, contratos, audios, anexos | filesystem gobernado u object storage | S3 compatible, versionado, retencion |
| Memoria cognitiva | Aprendizajes, decisiones, observaciones, relaciones | MySQL + tablas semanticas | Graph DB o knowledge graph |
| Analitica | Metricas, vistas, historicos, dashboards | vistas SQL + tablas agregadas | lakehouse |
| Vector search | Busqueda semantica y RAG interno | tabla de embeddings o vector DB local | motor vectorial dedicado |
| Feature store | Variables reutilizables para modelos | tablas `ml_features`, `fs_feature_definitions` y `fs_feature_values` | feature store gobernado |
| Model registry | Gobierno de modelos y evaluaciones | tablas `model_registry` | MLOps formal |

Vista logica:

```text
Fuentes
  -> eventos IoT
  -> usuarios
  -> entrevistas
  -> pilotos
  -> soporte
  -> documentos
  -> feedback

Persistencia primaria
  -> entidades operativas
  -> entidades comerciales
  -> entidades cognitivas
  -> evidencias

Gobierno
  -> catalogos
  -> consentimientos
  -> privacidad
  -> auditoria
  -> linaje

Analitica e IA
  -> observaciones revisadas
  -> datasets anonimizados
  -> features
  -> evaluaciones
  -> recomendaciones aprobadas
```

## 3. Entidades

### 3.1 Identidad, acceso y organizaciones

| Entidad | Proposito | Datos principales | Tipo dominante |
|---|---|---|---|
| `users` | Usuarios internos, operadores, administradores y usuarios finales | nombre, email, rol, estado, organizacion | Operativo |
| `roles` | Roles RBAC | codigo, nombre, alcance, permisos | Operativo |
| `permissions` | Acciones permitidas | recurso, accion, condicion | Operativo |
| `organizations` | Clientes, prospectos, hogares, talleres, consultorios, pymes e interno | tipo, estado, industria, ciudad, metadata | Comercial |
| `customer_contacts` | Personas asociadas a una organizacion | nombre, cargo, canal, consentimiento | Comercial |
| `data_consents` | Autorizaciones y revocatorias | tipo, finalidad, alcance, evidencia, fechas | Legal/comercial |
| `api_tokens` | Credenciales tecnicas | token hash, scope, expiracion, estado | Operativo |

Regla de diseno: `users` no debe reemplazar a `customer_contacts`. Un contacto comercial puede no tener acceso al sistema. Un usuario puede pertenecer a una organizacion, pero tiene identidad operacional.

### 3.2 Dispositivos, eventos y automatizaciones

| Entidad | Proposito | Datos principales | Tipo dominante |
|---|---|---|---|
| `devices` | Dispositivos fisicos o virtuales | deviceId, tipo, firmware, estado, organizacion | Operativo |
| `device_assignments` | Historial de asignacion de dispositivos | deviceId, organizationId, pilotId, inicio, fin | Operativo/comercial |
| `device_health_snapshots` | Estado tecnico periodico | bateria, senal, uptime, temperatura, version | Operativo |
| `events` | Eventos append-only del sistema | eventId, deviceId, eventType, payload, source, timestamp | Operativo |
| `event_snapshots` | Estado derivado de eventos | entidad, estado, fecha, hash | Operativo/analitico |
| `automation_rules` | Reglas configuradas | trigger, condicion, accion, owner, estado | Operativo |
| `rule_executions` | Ejecuciones de reglas | ruleId, evento, resultado, latencia, error | Operativo/cognitivo |
| `automation_recommendations` | Reglas sugeridas por analitica o IA | patron, regla propuesta, confianza, aprobacion | IA futura |

Regla de diseno: `events` es append-only. Las correcciones se registran como eventos nuevos o auditoria, no como sobrescritura silenciosa.

### 3.3 Auditoria, seguridad y gobierno

| Entidad | Proposito | Datos principales | Tipo dominante |
|---|---|---|---|
| `audit_logs` | Trazabilidad de acciones humanas y de sistema | actor, accion, recurso, antes, despues, IP, fecha | Operativo |
| `ai_tool_audit_log` | Trazabilidad de herramientas usadas por IA | decisionId, herramienta, argumentos, permiso, resultado | IA futura |
| `access_reviews` | Revisiones periodicas de acceso | usuario, rol, aprobador, decision, fecha | Gobierno |
| `data_retention_policies` | Retencion por dominio y sensibilidad | entidad, plazo, accion, base legal | Gobierno |
| `data_quality_checks` | Validaciones de calidad | entidad, regla, resultado, severidad | Analitico |
| `data_lineage_edges` | Linaje entre fuentes y derivados | sourceEntity, targetEntity, transformacion | Analitico/IA |

### 3.4 Entrevistas, cartas de intencion y pilotos

| Entidad | Proposito | Datos principales | Tipo dominante |
|---|---|---|---|
| `customer_interviews` | Entrevistas de validacion | problema, flujo actual, resultado esperado, notas | Comercial/cognitivo |
| `interview_questions` | Preguntas normalizadas | version, pregunta, objetivo, segmento | Comercial |
| `interview_answers` | Respuestas estructuradas | interviewId, pregunta, respuesta, sentimiento, evidencia | Comercial/cognitivo |
| `pain_points` | Dolores normalizados | categoria, severidad, frecuencia, monetizable | Cognitivo |
| `letters_of_intent` | Cartas de intencion | organizacion, alcance, valor estimado, estado, evidencia | Comercial |
| `pilot_projects` | Pilotos | objetivo, criterios de exito, estado, fechas, dispositivo | Comercial/operativo |
| `pilot_metrics` | Metricas de pilotos | metrica, valor, unidad, evidencia, fecha | Analitico |
| `pilot_milestones` | Hitos del piloto | hito, responsable, fecha, estado | Comercial |
| `pilot_findings` | Hallazgos del piloto | hallazgo, impacto, accion, evidencia | Cognitivo |

### 3.5 Feedback, observaciones y aprendizajes

| Entidad | Proposito | Datos principales | Tipo dominante |
|---|---|---|---|
| `feedback_events` | Feedback humano o de cliente | fuente, rating, comentario, accion tomada | Cognitivo |
| `learning_observations` | Observaciones estructuradas | tipo, contenido, confianza, revision humana | Cognitivo |
| `knowledge_items` | Conocimiento reutilizable | tipo, titulo, contenido, fuente, confianza | Cognitivo |
| `knowledge_links` | Relaciones entre piezas de conocimiento | source, target, relacion, fuerza, evidencia | Cognitivo |
| `lessons_learned` | Lecciones accionables | contexto, leccion, accion, resultado | Cognitivo |
| `incident_reports` | Incidencias | severidad, causa raiz, resolucion, estado | Operativo/cognitivo |
| `postmortems` | Analisis formal de incidentes | incidente, impacto, causa, acciones preventivas | Cognitivo |

Regla de diseno: un aprendizaje no es una opinion suelta. Debe tener fuente, confianza, evidencia, responsable y estado de revision.

### 3.6 Evidencia y documentos

| Entidad | Proposito | Datos principales | Tipo dominante |
|---|---|---|---|
| `project_evidence` | Registro central de evidencias | tipo, titulo, URI, checksum, estado, privacidad | Comercial/cognitivo |
| `documents` | Documentos versionados | tipo, titulo, version, estado, propietario | Gobierno |
| `document_versions` | Versiones historicas | documentId, version, hash, diff, fecha | Gobierno |
| `document_entity_links` | Relacion documento-entidad | documentId, entityType, entityId, rol | Gobierno |
| `evidence_reviews` | Validacion de evidencias | evidencia, revisor, decision, observacion | Gobierno |

### 3.7 Datasets, features, modelos y evaluaciones

| Entidad | Proposito | Datos principales | Tipo dominante |
|---|---|---|---|
| `ml_datasets` | Datasets versionados | nombre, finalidad, fuentes, version, anonimizado | IA futura |
| `ml_dataset_rows` | Manifest de filas o particiones | datasetId, rowRef, hash, particion | IA futura |
| `ml_features` | Catalogo de variables | nombre, tipo, calculo, fuente, privacidad | IA futura |
| `fs_feature_values` | Valores historicos de features | entityType, entityId, featureId, version, value, timestamp | Analitico/IA |
| `embedding_indexes` | Indices semanticos | nombre, modelo, dimension, fuente, estado | IA futura |
| `embeddings` | Vectores de documentos o conocimiento | entityRef, vector, modelo, version, hash | IA futura |
| `model_registry` | Registro de modelos | modelo, proveedor, version, dataset, riesgo, estado | IA futura |
| `model_evaluations` | Evaluaciones de modelos | metrica, valor, contexto, aprobacion | IA futura |
| `ai_decisions` | Decisiones propuestas o ejecutadas por IA | intent, razonamiento, riesgo, acciones, estado | IA futura |
| `ai_memory_long_term` | Memoria larga controlada de IA | tipo, contenido, contexto, efectividad | IA futura/cognitivo |

## 4. Relaciones

### 4.1 Relaciones principales

```text
organizations 1--N customer_contacts
organizations 1--N data_consents
organizations 1--N users
organizations 1--N devices
organizations 1--N customer_interviews
organizations 1--N letters_of_intent
organizations 1--N pilot_projects

devices 1--N events
devices 1--N device_health_snapshots
devices 1--N incident_reports

events 1--N rule_executions
automation_rules 1--N rule_executions
automation_rules 1--N automation_recommendations

pilot_projects 1--N pilot_metrics
pilot_projects 1--N pilot_milestones
pilot_projects 1--N pilot_findings
pilot_projects N--1 devices via device_assignments

customer_interviews 1--N interview_answers
customer_interviews 1--N pain_points
pain_points N--N knowledge_items via knowledge_links

incident_reports 1--N postmortems
incident_reports N--N knowledge_items via knowledge_links

knowledge_items N--N knowledge_items via knowledge_links
knowledge_items N--N project_evidence via document_entity_links

ml_datasets 1--N ml_features
ml_datasets 1--N model_registry
model_registry 1--N model_evaluations
ai_decisions 1--N ai_tool_audit_log
```

### 4.2 Modelo semantico de relaciones

La tabla `knowledge_links` debe permitir conexiones no jerarquicas:

| Relacion | Uso |
|---|---|
| `supports` | Una evidencia soporta una conclusion |
| `contradicts` | Un dato contradice una hipotesis |
| `derived_from` | Un aprendizaje deriva de entrevista, evento o piloto |
| `caused_by` | Una incidencia tiene causa raiz |
| `resolved_by` | Una accion resolvio un problema |
| `similar_to` | Dos patrones son similares |
| `blocks` | Un riesgo bloquea una accion |
| `requires_consent` | Una entidad depende de consentimiento |
| `evaluates` | Una evaluacion mide un modelo o piloto |
| `improves` | Una accion mejora una metrica |

Esta relacion semantica es la base del knowledge graph futuro.

## 5. Catalogos

Los `ENUM` actuales son utiles para MVP, pero una memoria empresarial de 10 anos debe migrar gradualmente a catalogos versionables. Esto evita cambios de esquema cada vez que aparezca un nuevo segmento, tipo de evento, fuente o metrica.

### 5.1 Catalogos base

| Catalogo | Ejemplos | Uso |
|---|---|---|
| `cat_privacy_levels` | PUBLIC, INTERNAL, CONFIDENTIAL, SENSITIVE | Clasificacion de privacidad |
| `cat_data_domains` | OPERATIONAL, COMMERCIAL, COGNITIVE, ANALYTICAL, AI_READY | Dominio de dato |
| `cat_entity_types` | DEVICE, EVENT, PILOT, INTERVIEW, KNOWLEDGE_ITEM | Referencias polimorficas |
| `cat_lifecycle_statuses` | draft, active, approved, retired, archived | Estados transversales |
| `cat_review_statuses` | pending, reviewed, rejected, validated | Gobierno y revision |
| `cat_source_types` | DEVICE, DASHBOARD, SUPPORT, INTERVIEW, PILOT, AI | Fuente de informacion |
| `cat_evidence_types` | PHOTO, VIDEO, CONTRACT, LETTER, LOG, QUOTE, DOCUMENT | Evidencias |
| `cat_consent_types` | CONTACT, PILOT, IOT_EVENTS, AI_PROCESSING, ANONYMIZED_LEARNING | Consentimientos |

### 5.2 Catalogos operativos

| Catalogo | Ejemplos |
|---|---|
| `cat_device_types` | ESP32_NODE, SENSOR_NODE, LOCAL_SERVER, VIRTUAL_DEVICE |
| `cat_device_statuses` | provisioned, active, degraded, offline, retired |
| `cat_event_types` | sound.clap_detected, motion.detected, temperature.changed, automation.executed |
| `cat_event_sources` | hardware, simulator, ai_gateway, automation_service |
| `cat_rule_action_types` | notify, toggle_device, call_api, create_ticket, recommend |
| `cat_incident_severities` | LOW, MEDIUM, HIGH, CRITICAL |

### 5.3 Catalogos comerciales

| Catalogo | Ejemplos |
|---|---|
| `cat_organization_types` | HOME, WORKSHOP, CLINIC, SME, INTERNAL |
| `cat_customer_segments` | hogar, taller, cuidado, pyme, salud, educacion |
| `cat_pipeline_stages` | lead, prospect, interviewed, letter_signed, pilot, customer, churned |
| `cat_pilot_statuses` | planned, active, paused, completed, cancelled |
| `cat_letter_statuses` | draft, sent, signed, expired, rejected |
| `cat_pain_categories` | seguridad, productividad, asistencia, monitoreo, soporte, costo |

### 5.4 Catalogos cognitivos y de IA

| Catalogo | Ejemplos |
|---|---|
| `cat_knowledge_types` | TECHNICAL_DECISION, BUSINESS_LEARNING, CUSTOMER_PATTERN, FAILURE_LESSON |
| `cat_observation_types` | PATTERN, FAILURE, REQUEST, PREFERENCE, RISK, OPPORTUNITY |
| `cat_confidence_levels` | low, medium, high, verified |
| `cat_dataset_purposes` | analytics, recommendation, classification, evaluation, RAG |
| `cat_anonymization_statuses` | NOT_REQUIRED, PENDING, ANONYMIZED, BLOCKED |
| `cat_feature_types` | NUMERIC, CATEGORICAL, TEXT, BOOLEAN, TIMESTAMP, JSON, EMBEDDING |
| `cat_model_types` | RULE_BASED, CLASSIFIER, REGRESSOR, RECOMMENDER, LLM_TOOL_AGENT |
| `cat_model_risk_levels` | LOW, MEDIUM, HIGH, BLOCKED |
| `cat_evaluation_metrics` | accuracy, precision, recall, latency_ms, cost_usd, human_acceptance_rate |

## 6. Taxonomias

### 6.1 Taxonomia empresarial

```text
Cognitaria
  Mercado
    Hogar
    Taller
    Cuidado
    Pyme
    Salud
    Educacion
  Producto
    Maximo Core
    Maximo Node
    Dashboard
    AI Gateway
    Automatizaciones
  Operacion
    Provisionamiento
    Monitoreo
    Soporte
    Seguridad
    Auditoria
  Aprendizaje
    Problemas
    Patrones
    Incidencias
    Decisiones
    Recomendaciones
```

### 6.2 Taxonomia de conocimiento

```text
Conocimiento
  Declarativo
    Hechos
    Definiciones
    Catalogos
  Procedimental
    Runbooks
    Instalaciones
    Diagnosticos
    Protocolos
  Experiencial
    Lecciones aprendidas
    Incidencias
    Postmortems
    Feedback
  Comercial
    Segmentos
    Necesidades
    Objeciones
    Disposicion de pago
  Tecnico
    Arquitectura
    Firmware
    Backend
    Integraciones
    Seguridad
  Predictivo
    Patrones
    Riesgos
    Oportunidades
    Recomendaciones
```

### 6.3 Taxonomia de eventos

```text
Evento
  Dispositivo
    heartbeat
    sensor_reading
    status_changed
    firmware_updated
  Usuario
    login
    command_sent
    feedback_submitted
    approval_given
  Automatizacion
    rule_triggered
    action_executed
    action_failed
    recommendation_generated
  IA
    decision_proposed
    tool_invoked
    response_evaluated
    memory_created
  Negocio
    interview_completed
    letter_signed
    pilot_started
    pilot_completed
```

### 6.4 Taxonomia de riesgo de conocimiento

| Nivel | Significado | Accion |
|---|---|---|
| `low_risk_fact` | Hecho operativo o tecnico de bajo impacto | Puede usarse en busqueda interna |
| `customer_context` | Relacionado con cliente identificable | Requiere RBAC y trazabilidad |
| `sensitive_context` | Puede revelar datos sensibles | Cifrado, minimizacion y consentimiento |
| `decision_influencing` | Puede influir en acciones o recomendaciones | Requiere revision humana |
| `model_training_candidate` | Candidato para dataset | Requiere anonimizar y registrar linaje |
| `blocked_for_ai` | No puede usarse en IA | Bloqueo tecnico y auditoria |

## 7. Etiquetas

Las etiquetas deben ser gobernadas, no texto libre sin control. Se recomienda:

| Entidad | Proposito |
|---|---|
| `tag_namespaces` | Agrupar etiquetas por dominio |
| `tags` | Definir etiqueta, descripcion y estado |
| `entity_tags` | Asociar etiquetas a cualquier entidad |
| `tag_aliases` | Manejar sinonimos |
| `tag_rules` | Aplicar etiquetas automaticas segun reglas |

### 7.1 Namespaces recomendados

| Namespace | Ejemplos |
|---|---|
| `vertical` | hogar, taller, cuidado, pyme, salud |
| `producto` | maximo-core, esp32-node, dashboard, ai-gateway |
| `modulo` | eventos, automatizaciones, entrevistas, pilotos, soporte |
| `dolor` | seguridad, tiempo, costo, monitoreo, accesibilidad |
| `riesgo` | privacidad, seguridad, adopcion, tecnico, financiero |
| `estado` | borrador, validado, aprobado, archivado |
| `ia` | rag, dataset-candidate, no-train, human-reviewed |
| `evidencia` | foto, demo, contrato, carta, log, metrica |

### 7.2 Reglas de etiquetado

- Toda entidad cognitiva debe tener al menos una etiqueta de `vertical`, `modulo` o `riesgo`.
- Todo dato con `privacyLevel = SENSITIVE` debe recibir etiqueta `ia:no-train` por defecto.
- Todo aprendizaje usado para IA debe tener `ia:human-reviewed`.
- Toda evidencia de cliente debe tener etiqueta de `vertical` y `estado`.
- Las etiquetas automaticas deben registrarse con `source = system`; las humanas con `source = user`.

## 8. Clasificacion de conocimiento

### 8.1 Matriz de clasificacion

| Dimension | Valores | Pregunta que responde |
|---|---|---|
| Dominio | operativo, comercial, cognitivo, analitico, IA futura | Para que sirve el dato |
| Privacidad | publico, interno, confidencial, sensible | Quien puede verlo |
| Madurez | captura, revisado, validado, aprobado, retirado | Que tan confiable es |
| Temporalidad | evento, snapshot, historico, versionado | Como cambia en el tiempo |
| Uso IA | permitido, anonimizado, revision requerida, bloqueado | Puede usarse con modelos |
| Fuente | humano, dispositivo, sistema, IA, documento | De donde viene |
| Confianza | baja, media, alta, verificada | Que peso debe tener |
| Accionabilidad | informativo, recomendado, obligatorio, bloqueante | Que accion deriva |

### 8.2 Clases de conocimiento

| Clase | Descripcion | Ejemplo | Retencion |
|---|---|---|---|
| `fact` | Hecho puntual verificable | Dispositivo X estuvo offline a las 10:00 | Alta, con particionado |
| `observation` | Interpretacion inicial | Clientes de talleres piden alertas visuales | Media, revisar |
| `learning` | Conclusion revisada | En talleres, las alertas simples reducen friccion | Alta |
| `decision` | Eleccion con consecuencias | Usar backend como punto unico de IA externa | Permanente |
| `policy` | Regla obligatoria | No enviar datos sensibles a IA externa | Permanente |
| `pattern` | Repeticion detectada | Fallos de conectividad tras 48h de uptime | Alta |
| `hypothesis` | Supuesto por validar | Hogares pagarian por monitoreo remoto | Temporal |
| `evidence` | Soporte verificable | Carta firmada, foto, log, entrevista | Segun contrato |
| `evaluation` | Medicion de desempeno | Modelo A tuvo 82% de aceptacion humana | Alta |

## 9. Separacion clara por tipo de dato

### 9.1 Datos operativos

Incluyen lo necesario para que el sistema funcione.

Entidades: `users`, `roles`, `devices`, `events`, `automation_rules`, `rule_executions`, `audit_logs`, `api_tokens`, `device_health_snapshots`.

Caracteristicas:

- Alta frecuencia de escritura.
- Deben ser consistentes y auditables.
- Se consultan por tiempo, dispositivo, usuario y estado.
- No deben mezclarse con notas comerciales ni datos sensibles innecesarios.

### 9.2 Datos comerciales

Incluyen evidencia de mercado, ventas y relacion con clientes.

Entidades: `organizations`, `customer_contacts`, `customer_interviews`, `letters_of_intent`, `pilot_projects`, `pilot_metrics`, `data_consents`.

Caracteristicas:

- Requieren control de privacidad y consentimiento.
- Sustentan Fondo Emprender, ventas e inversion.
- Deben diferenciar prospecto, piloto y cliente activo.
- No deben alimentar IA sin anonimizar o sin finalidad definida.

### 9.3 Datos cognitivos

Incluyen el conocimiento que Cognitaria aprende.

Entidades: `knowledge_items`, `learning_observations`, `lessons_learned`, `incident_reports`, `postmortems`, `knowledge_links`, `feedback_events`.

Caracteristicas:

- Deben tener fuente, evidencia, confianza y revision.
- Deben poder conectarse entre si semanticamente.
- Son la base de memoria empresarial y soporte inteligente.
- Pueden alimentar RAG interno si se clasifican correctamente.

### 9.4 Datos analiticos

Incluyen agregados, metricas, cohortes y mediciones.

Entidades: `pilot_metrics`, `fondo_emprender_metrics_view`, `data_quality_checks`, `analytics_snapshots`, `metric_definitions`, `metric_values`.

Caracteristicas:

- No deben reemplazar la fuente transaccional.
- Deben registrar definicion de metrica y fecha de calculo.
- Deben ser reproducibles desde linaje.
- Sirven para decisiones de producto, ventas y soporte.

### 9.5 Datos para IA futura

Incluyen datos preparados para modelos, busqueda semantica, recomendacion o agentes.

Entidades: `ml_datasets`, `ml_features`, `fs_feature_definitions`, `fs_feature_versions`, `fs_feature_values`, `fs_dataset_definitions`, `fs_dataset_materializations`, `embedding_indexes`, `embeddings`, `model_registry`, `model_evaluations`, `ai_decisions`, `ai_memory_long_term`.

Caracteristicas:

- Siempre requieren finalidad explicita.
- Requieren linaje y version.
- Deben poder excluir datos por revocatoria o privacidad.
- No todo dato cognitivo es dato de entrenamiento.

## 10. Reglas enterprise de diseno

1. Todo evento es append-only.
2. Toda entidad importante tiene `createdAt`, `updatedAt`, `deletedAt`, `privacyLevel` y responsable cuando aplique.
3. Todo dato usado para IA debe tener finalidad, consentimiento, linaje y estado de anonimizado.
4. Toda decision o aprendizaje debe vincular fuente y evidencia.
5. Todo documento o evidencia debe tener checksum, version y estado de revision.
6. Toda automatizacion de riesgo medio o alto requiere auditoria y aprobacion humana.
7. Todo catalogo debe poder retirarse sin borrar historico.
8. Toda metrica debe tener definicion estable y fecha de calculo.
9. Todo acceso a datos confidenciales o sensibles debe quedar en auditoria.
10. Toda revocatoria de consentimiento debe impactar datasets, embeddings y usos futuros.

## 11. Evolucion durante 10 anos

### Ano 0 a 1: Memoria gobernada inicial

Objetivo: capturar datos limpios desde el MVP.

Prioridades:

- Mantener MySQL como fuente transaccional.
- Consolidar `organizations`, entrevistas, pilotos, feedback, evidencias y aprendizajes.
- Registrar consentimientos desde el primer cliente.
- Usar `privacyLevel` y `usableForAnonymizedLearning` en entidades sensibles.
- Construir vistas basicas para Fondo Emprender y gestion comercial.

Resultado esperado: Cognitaria puede demostrar traccion, trazabilidad y aprendizaje sin prometer IA prematura.

### Ano 1 a 2: Catalogos y calidad de datos

Objetivo: estabilizar gobierno y reducir deuda semantica.

Prioridades:

- Migrar `ENUM` criticos a catalogos versionados.
- Crear `tags`, `entity_tags` y `knowledge_links`.
- Implementar reglas de calidad y validacion.
- Definir metricas comerciales y operativas oficiales.
- Empezar particionado de eventos por fecha.

Resultado esperado: el sistema ya no depende de convenciones informales para entender sus datos.

### Ano 2 a 3: Analitica operacional y comercial

Objetivo: convertir datos en gestion.

Prioridades:

- Dashboards de pilotos, soporte, dispositivos, ventas y adopcion.
- Cohortes por vertical, canal y tipo de automatizacion.
- Medicion de efectividad de reglas.
- Identificacion de fallas recurrentes.
- Primeros datasets anonimizados para analitica descriptiva.

Resultado esperado: Cognitaria prioriza producto y ventas con evidencia, no intuicion.

### Ano 3 a 5: Memoria semantica y recomendaciones

Objetivo: activar conocimiento reutilizable.

Prioridades:

- Implementar busqueda semantica sobre documentos y aprendizajes revisados.
- Crear embeddings solo sobre contenido permitido.
- Sugerir automatizaciones por vertical con aprobacion humana.
- Construir feature store inicial.
- Formalizar model registry y evaluaciones.

Resultado esperado: Maximo Core recomienda, pero no ejecuta autonomamente acciones riesgosas sin control humano.

### Ano 5 a 7: Knowledge graph y modelos supervisados

Objetivo: relacionar causas, decisiones, resultados y contexto.

Prioridades:

- Evolucionar `knowledge_links` hacia knowledge graph.
- Entrenar o ajustar modelos supervisados con datasets versionados.
- Medir aceptacion humana de recomendaciones.
- Gestionar drift, sesgo y desempeno por segmento.
- Automatizar soporte de bajo riesgo con trazabilidad.

Resultado esperado: la memoria empresarial produce ventajas defensibles: mejor soporte, mejores recomendaciones y menor costo operativo.

### Ano 7 a 10: IA gobernada y memoria empresarial madura

Objetivo: operar con IA confiable, auditable y reversible.

Prioridades:

- Agentes con permisos granulares, politicas y auditoria completa.
- Retiro automatico de datos afectados por revocatoria.
- Evaluaciones continuas de modelos.
- Integracion con data lakehouse y herramientas enterprise.
- Simulacion de impacto antes de ejecutar automatizaciones de alto riesgo.

Resultado esperado: Cognitaria tiene una plataforma cognitiva propia. La IA no es una caja negra, sino una capa gobernada sobre datos, conocimiento, evidencia y decisiones trazables.

## 12. Recomendaciones de implementacion inmediata

1. Mantener el esquema actual como MVP, pero documentarlo como version transaccional inicial.
2. Agregar tablas `letters_of_intent`, `knowledge_links`, `tags`, `entity_tags`, `data_lineage_edges` y `metric_definitions` en la siguiente migracion.
3. Crear una politica tecnica: ningun dato `SENSITIVE` puede tener `usableForAnonymizedLearning = true` sin revision formal.
4. Crear una vista de trazabilidad por cliente: organizacion, entrevistas, carta, piloto, dispositivo, feedback, evidencia y aprendizajes.
5. Crear una vista de trazabilidad por aprendizaje: fuente, evidencia, etiquetas, privacidad, confianza, revision y acciones derivadas.
6. Registrar desde ahora todo documento CKS relevante en `project_evidence` o `documents`.
7. Definir los catalogos como tablas aunque temporalmente convivan con `ENUM`.

## 13. Decision arquitectonica

La Base de Datos Cognitiva de Cognitaria debe construirse como una memoria empresarial gobernada, no como una simple base transaccional. El modelo actual de MySQL es suficiente para el MVP si se preservan tres condiciones:

- Los datos operativos, comerciales, cognitivos, analiticos y de IA se mantienen separados por dominio.
- Todo conocimiento reutilizable tiene fuente, evidencia, clasificacion, etiquetas, confianza y revision.
- Todo uso futuro de IA se apoya en consentimiento, anonimizado, linaje, evaluacion y auditoria.

Esta arquitectura permite que Cognitaria acumule valor durante 10 anos: cada piloto, incidente, entrevista, evento y decision aumenta la memoria institucional y mejora la capacidad futura de automatizar con responsabilidad.

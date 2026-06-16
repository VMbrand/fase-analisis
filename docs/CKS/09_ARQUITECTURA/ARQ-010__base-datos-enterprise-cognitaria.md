# ARQ-010 Base de datos enterprise de Cognitaria

## Metadatos

| Campo | Valor |
|---|---|
| ID documental | ARQ-010 |
| Dominio CKS | 09_ARQUITECTURA |
| Fecha de referencia | 2026-06-03 |
| Responsable principal | Enterprise Data Architect |
| Estado | Borrador arquitectonico listo para implementacion incremental |
| Version | v01 |
| Alcance | Diseno completo de base de datos operacional, comercial, cognitiva y analitica |

## 1. Decision de arquitectura

La base de datos de Cognitaria debe operar inicialmente sobre MySQL 8 para el MVP productivo, pero con separacion logica por dominios y tablas preparadas para migrar volumen, analitica y conocimiento a motores especializados cuando el negocio crezca.

Separacion obligatoria:

| Dominio | Proposito | Motor inicial | Futuro natural |
|---|---|---|---|
| Datos operacionales | Ejecutar producto, dispositivos, eventos, reglas, auditoria | MySQL | MySQL particionado o PostgreSQL |
| Datos comerciales | Clientes, contactos, entrevistas, pilotos, cartas, evidencias | MySQL | PostgreSQL si crece complejidad relacional/documental |
| Datos cognitivos | Aprendizajes, feedback, observaciones, conocimiento, relaciones semanticas | MySQL | PostgreSQL + vector/graph si crece busqueda semantica |
| Datos analiticos | Features, datasets, metricas, snapshots, linaje, calidad | MySQL inicial | Data Warehouse / Lakehouse |

Principio rector:

```text
MySQL guarda la verdad transaccional. PostgreSQL puede asumir relaciones, JSON y busqueda avanzada. El Data Warehouse guarda historicos agregados y analitica a gran escala.
```

## 2. Distribucion fisica recomendada

En MySQL inicial se puede usar una sola base `maximo_db`, pero con prefijos y ownership claros:

| Prefijo / grupo | Dominio |
|---|---|
| `users`, `api_tokens`, `audit_logs` | Operacional / seguridad |
| `devices`, `events`, `event_snapshots`, `automation_rules`, `rule_executions` | Operacional IoT |
| `organizations`, `customer_contacts`, `data_consents` | Comercial |
| `customer_interviews`, `pain_points`, `pilot_projects`, `pilot_metrics`, `letters_of_intent`, `project_evidence` | Comercial / validacion |
| `feedback_events`, `learning_observations`, `knowledge_items`, `knowledge_links`, `incident_reports` | Cognitivo |
| `fs_*`, `ml_*`, `metric_*`, `analytics_*`, `data_lineage_edges`, `data_quality_checks` | Analitico / IA futura |
| `cat_*`, `tag_*`, `entity_*`, `data_retention_policies` | Gobierno transversal |

## 3. Datos operacionales

### Tablas

| Tabla | Funcion | Volumen esperado |
|---|---|---|
| `users` | Usuarios del sistema | Miles |
| `api_tokens` | Tokens tecnicos y credenciales de dispositivos | Miles |
| `devices` | Registro de dispositivos | Miles a cientos de miles |
| `events` | Eventos append-only de dispositivos y sistema | Millones a cientos de millones |
| `event_snapshots` | Proyecciones de estado por dispositivo | Miles a millones |
| `automation_rules` | Reglas configuradas por usuario/cliente | Miles |
| `rule_executions` | Historial de ejecucion de reglas | Millones |
| `audit_logs` | Auditoria transversal | Millones |
| `domain_outbox_events` | Eventos de dominio pendientes de publicacion | Millones |

### Relaciones

```text
users 1--N devices
users 1--N automation_rules
users 1--N api_tokens
devices 1--N events
devices 1--N event_snapshots
automation_rules 1--N rule_executions
events 1--N rule_executions
usuarios/dispositivos/sistema -> audit_logs
aggregate roots -> domain_outbox_events
```

### Indices minimos

| Tabla | Indices clave |
|---|---|
| `events` | `(deviceId, createdAt DESC)`, `(eventType, createdAt DESC)`, `(createdAt)`, `(deviceId, eventType, createdAt)` |
| `rule_executions` | `(ruleId, executedAt)`, `(eventId)`, `(status, executedAt)` |
| `devices` | `(userId)`, `(status)`, `(lastSeen)`, `(deviceType)` |
| `audit_logs` | `(entityType, entityId)`, `(userId, createdAt)`, `(action, createdAt)` |
| `domain_outbox_events` | `(status, availableAt)`, `(aggregateType, aggregateId)`, `(eventType, occurredAt)` |

### Escala a millones

- `events` debe particionarse por fecha cuando supere 10 a 20 millones de registros.
- `rule_executions` y `audit_logs` deben particionarse por mes o trimestre.
- Consultas de eventos deben usar keyset pagination, no offset profundo.
- Payload JSON se conserva, pero los campos consultados con frecuencia deben extraerse a columnas o snapshots.
- Retener telemetria cruda en MySQL solo el tiempo operacional necesario; historicos largos van a Data Warehouse.

## 4. Datos comerciales

### Tablas

| Tabla | Funcion | Volumen esperado |
|---|---|---|
| `organizations` | Clientes, prospectos, hogares, talleres, consultorios, pymes | Miles a cientos de miles |
| `customer_contacts` | Contactos asociados | Miles a cientos de miles |
| `data_consents` | Consentimientos, autorizaciones y revocatorias | Miles a millones |
| `customer_interviews` | Entrevistas de validacion | Miles |
| `pain_points` | Dolores normalizados | Miles a cientos de miles |
| `pilot_projects` | Pilotos comerciales/tecnicos | Miles |
| `pilot_metrics` | Metricas de pilotos | Miles a millones |
| `letters_of_intent` | Cartas de intencion como entidad propia | Miles |
| `project_evidence` | Evidencias, documentos y soportes | Miles a millones |

### Relaciones

```text
organizations 1--N customer_contacts
organizations 1--N data_consents
organizations 1--N customer_interviews
customer_interviews 1--N pain_points
organizations 1--N pilot_projects
pilot_projects 1--N pilot_metrics
organizations 1--N letters_of_intent
letters_of_intent N--1 project_evidence
project_evidence N--1 cualquier entidad mediante relatedEntityType/relatedEntityId
```

### Indices minimos

| Tabla | Indices clave |
|---|---|
| `organizations` | `(organizationType, status)`, `(city)`, `(createdAt)`, `(privacyLevel)` |
| `customer_contacts` | `(organizationId)`, `(email)`, `(deletedAt)` |
| `data_consents` | `(organizationId, consentType)`, `(contactId, consentType)`, `(granted)` |
| `customer_interviews` | `(organizationId)`, `(segment, interviewDate)`, `(privacyLevel, usableForAnonymizedLearning)` |
| `pilot_projects` | `(organizationId)`, `(vertical, status)`, `(startDate)` |
| `letters_of_intent` | `(organizationId, status)`, `(signedAt)`, `(expiresAt)`, `(evidenceId)` |
| `project_evidence` | `(relatedEntityType, relatedEntityId)`, `(evidenceType, status)` |

### Escala

- Comercial no sera el primer cuello de botella por volumen, sino por calidad y privacidad.
- Separar `rawNotes` de `sanitizedNotes` es obligatorio.
- Consentimiento debe poder invalidar uso analitico y de IA futura.
- Evidencias binarias no viven en MySQL; MySQL guarda metadata, URI, checksum, estado y privacidad.

## 5. Datos cognitivos

### Tablas

| Tabla | Funcion | Volumen esperado |
|---|---|---|
| `feedback_events` | Feedback humano, soporte, piloto, dashboard | Miles a millones |
| `learning_observations` | Observaciones estructuradas | Miles a millones |
| `knowledge_items` | Aprendizajes, decisiones, patrones, reglas, lecciones | Miles a cientos de miles |
| `knowledge_links` | Relaciones semanticas entre conocimiento y fuentes | Miles a millones |
| `incident_reports` | Incidencias, causa raiz y resolucion | Miles a millones |
| `tag_namespaces`, `tags`, `entity_tags` | Etiquetado gobernado | Miles a millones |

### Relaciones

```text
organizations 1--N feedback_events
organizations 1--N learning_observations
organizations 1--N incident_reports
devices 1--N incident_reports
knowledge_items N--N knowledge_items via knowledge_links
knowledge_items N--N project_evidence via knowledge_links/entity links
cualquier entidad N--N tags via entity_tags
```

### Indices minimos

| Tabla | Indices clave |
|---|---|
| `feedback_events` | `(organizationId, createdAt)`, `(sourceType, createdAt)`, `(usableForAnonymizedLearning)` |
| `learning_observations` | `(sourceEntityType, sourceEntityId)`, `(observationType)`, `(reviewed)`, `(privacyLevel, usableForAnonymizedLearning)` |
| `knowledge_items` | `(knowledgeType)`, `(source)`, `(confidence)`, `(createdAt)` |
| `knowledge_links` | `(sourceEntityType, sourceEntityId)`, `(targetEntityType, targetEntityId)`, `(relationshipType)` |
| `incident_reports` | `(organizationId)`, `(deviceId)`, `(severity)`, `(status)`, `(reportedAt)` |
| `entity_tags` | `(entityType, entityId)`, `(tagId)`, `(namespaceCode, tagCode)` |

### Escala

- Knowledge no debe convertirse en tabla de texto libre sin gobierno.
- Cada aprendizaje debe tener fuente, confianza, estado de revision y privacidad.
- Para busqueda semantica futura, MySQL conserva metadata; vectores pueden migrar a PostgreSQL con `pgvector` o motor vectorial dedicado.
- `knowledge_links` puede evolucionar a grafo cuando las relaciones superen el uso relacional normal.

## 6. Datos analiticos

### Tablas

| Tabla | Funcion | Volumen esperado |
|---|---|---|
| `fs_feature_categories` | Categorias de features | Bajo |
| `fs_feature_definitions` | Catalogo de features | Bajo a medio |
| `fs_feature_versions` | Versiones de features | Medio |
| `fs_feature_values` | Valores historicos point-in-time | Millones a cientos de millones |
| `fs_dataset_definitions` | Definiciones de datasets | Bajo |
| `fs_dataset_features` | Relacion dataset-feature | Medio |
| `fs_dataset_materializations` | Materializaciones versionadas | Medio |
| `fs_generation_jobs` | Jobs de generacion y calidad | Miles a millones |
| `metric_definitions` | Catalogo de metricas | Bajo |
| `metric_values` | Valores de metricas por entidad/periodo | Millones |
| `analytics_snapshots` | Snapshots agregados | Millones |
| `data_lineage_edges` | Linaje fuente-destino | Millones |
| `data_quality_checks` | Resultados de calidad | Millones |

### Relaciones

```text
fs_feature_categories 1--N fs_feature_definitions
fs_feature_definitions 1--N fs_feature_versions
fs_feature_versions 1--N fs_feature_values
fs_dataset_definitions N--N fs_feature_definitions via fs_dataset_features
fs_dataset_definitions 1--N fs_dataset_materializations
fs_generation_jobs 1--N fs_feature_values
metric_definitions 1--N metric_values
fuentes transaccionales -> data_lineage_edges -> datasets/features/metricas
```

### Indices minimos

| Tabla | Indices clave |
|---|---|
| `fs_feature_values` | `(featureId, featureTimestamp)`, `(entityType, entityId, featureTimestamp)`, `(windowStart, windowEnd)` |
| `fs_dataset_materializations` | `(datasetDefinitionId, version)`, `(cutoffTime)`, `(status)` |
| `metric_values` | `(metricCode, periodStart, periodEnd)`, `(entityType, entityId, periodStart)` |
| `analytics_snapshots` | `(snapshotType, snapshotDate)`, `(entityType, entityId, snapshotDate)` |
| `data_lineage_edges` | `(sourceEntityType, sourceEntityId)`, `(targetEntityType, targetEntityId)`, `(lineageType)` |
| `data_quality_checks` | `(entityType, entityId)`, `(checkCode, checkedAt)`, `(status)` |

### Escala

- `fs_feature_values`, `metric_values`, `analytics_snapshots` y `data_quality_checks` deben salir primero a Data Warehouse si crecen rapido.
- MySQL conserva definiciones, jobs y ultimos snapshots.
- Data Warehouse conserva historico largo, agregados, cohortes y materializaciones grandes.

## 7. Auditoria

### Auditoria transaccional

`audit_logs` registra acciones humanas, tecnicas y administrativas.

Campos obligatorios:

- `userId` o actor tecnico.
- `entityType`.
- `entityId`.
- `action`.
- `changes`.
- `ipAddress`.
- `userAgent`.
- `createdAt`.

### Auditoria de dominio

`domain_outbox_events` permite guardar eventos de dominio antes de publicarlos a un broker.

Eventos relevantes:

- `CustomerAccountCreated`.
- `DataConsentGranted`.
- `DeviceRegistered`.
- `EventRecorded`.
- `PilotCreated`.
- `LetterOfIntentRegistered`.
- `EvidenceRegistered`.
- `LearningCaptured`.
- `MetricCalculated`.
- `DatasetMaterialized`.

### Auditoria de cambios y versionado

`entity_version_history` guarda versiones logicas de entidades criticas:

- entidad.
- id.
- version.
- hash.
- snapshot JSON.
- actor.
- razon de cambio.
- fecha.

No reemplaza `audit_logs`; lo complementa. `audit_logs` dice que paso. `entity_version_history` permite reconstruir como quedo una entidad.

## 8. Versionado

### Entidades versionables

| Entidad | Estrategia |
|---|---|
| `organizations` | Versionado en cambios de estado, privacidad o datos legales |
| `data_consents` | No sobrescribir; revocatoria crea estado historico |
| `pilot_projects` | Versionar cambios de objetivo, criterios y cierre |
| `project_evidence` | Versionar metadata y revision; binarios por checksum |
| `knowledge_items` | Versionar contenido y confianza |
| `fs_feature_definitions` | Versionar formula, fuente y ventana |
| `fs_dataset_definitions` | Versionar lista de features y cutoff |
| `metric_definitions` | Versionar formula de metrica |

### Reglas

1. Las tablas de eventos son append-only.
2. Las entidades comerciales usan soft delete.
3. Los cambios criticos generan `audit_logs`.
4. Los cambios de definicion generan version nueva, no sobrescritura silenciosa.
5. Los datasets y features siempre deben ser reproducibles por version.

## 9. Que vive en MySQL

MySQL debe conservar:

- Transacciones del producto.
- Usuarios, dispositivos, clientes y consentimientos.
- Eventos recientes y operacionales.
- Reglas y ejecuciones recientes.
- Entrevistas, pilotos, cartas y evidencias metadata.
- Aprendizajes revisados y observaciones.
- Definiciones de features, metricas y datasets.
- Auditoria operacional.
- Ultimos snapshots y vistas de gestion.

No debe usarse MySQL para:

- Archivos binarios grandes.
- Historico infinito de telemetria.
- Entrenamientos masivos.
- Consultas analiticas pesadas recurrentes.
- Vectores de alta escala si superan capacidad operacional.

## 10. Que podria migrar a PostgreSQL

PostgreSQL es buen candidato cuando Cognitaria necesite:

| Necesidad | Razon |
|---|---|
| JSON avanzado | `jsonb`, indices GIN, consultas mas expresivas |
| Busqueda textual | Full-text search mas robusto |
| Vectores | `pgvector` para busqueda semantica inicial |
| Relaciones semanticas | CTEs, consultas recursivas y extensiones |
| Particionado declarativo | Mejor ergonomia para tablas grandes |
| Constraints avanzadas | Exclusion constraints, tipos custom, dominios |

Tablas candidatas a PostgreSQL:

- `knowledge_items`.
- `knowledge_links`.
- `learning_observations`.
- `project_evidence`.
- `fs_feature_values` si se mantiene operacional.
- `metric_values`.
- `data_lineage_edges`.

No migrar por moda. Migrar cuando haya necesidad medible: consultas JSON complejas, busqueda, vectores, particionado o analitica que MySQL no resuelva bien.

## 11. Que podria convertirse en Data Warehouse futuro

El Data Warehouse no reemplaza MySQL. Recibe datos por CDC, jobs batch o outbox.

### Tablas de hechos

| Fact table | Fuente |
|---|---|
| `fact_events` | `events` |
| `fact_rule_executions` | `rule_executions` |
| `fact_device_health` | `devices`, `events`, `incident_reports` |
| `fact_customer_feedback` | `feedback_events` |
| `fact_pilot_metrics` | `pilot_metrics` |
| `fact_feature_values` | `fs_feature_values` |
| `fact_metric_values` | `metric_values` |
| `fact_audit_activity` | `audit_logs` |

### Dimensiones

| Dimension | Fuente |
|---|---|
| `dim_date` | calendario |
| `dim_customer` | `organizations` anonimizado |
| `dim_device` | `devices` |
| `dim_event_type` | `events.eventType` / catalogo |
| `dim_segment` | `organizationType`, `segment`, `vertical` |
| `dim_feature` | `fs_feature_definitions` |
| `dim_metric` | `metric_definitions` |
| `dim_privacy_level` | `cat_privacy_levels` |

### Casos de uso del warehouse

- Tendencias de eventos por dispositivo y vertical.
- Conversion comercial desde entrevista a piloto y cliente.
- Efectividad de automatizaciones.
- Fallas recurrentes por firmware o dispositivo.
- Retencion y adopcion.
- Datasets de ML supervisado.
- Reportes ejecutivos y Fondo Emprender.

## 12. Preparacion para millones de registros

### Desde el inicio

- Usar `BIGINT` en claves internas.
- Usar indices compuestos orientados a consultas reales.
- Evitar `SELECT *` en APIs.
- Usar paginacion por cursor en tablas grandes.
- Separar metadata de binarios.
- Registrar `createdAt`, `updatedAt`, `deletedAt`, `privacyLevel`.
- Guardar `correlationId` en flujos criticos.

### Al superar 10 millones de eventos

- Particionar `events` por mes.
- Crear jobs de archivado a warehouse.
- Mantener en MySQL ventana caliente: 3 a 12 meses segun uso.
- Crear tablas agregadas diarias por dispositivo/eventType.

### Al superar 100 millones de eventos

- CDC a warehouse obligatorio.
- Consultas historicas salen del OLTP.
- MySQL se queda con ingestion, estado actual y ventana caliente.
- Considerar cola/broker para desacoplar ingestion.

### Al superar millones de features/metricas

- `fs_feature_values` y `metric_values` deben particionarse o migrarse a warehouse.
- Mantener en MySQL solo ultimos valores, definiciones y materializaciones recientes.

## 13. Entregable SQL asociado

La migracion complementaria es:

```text
deployment/mysql/init/05-enterprise-data-foundation-schema.sql
```

Esta migracion no reemplaza `schema.sql`, `03-business-learning-schema.sql` ni `04-feature-store-schema.sql`. Los completa con:

- catalogos enterprise.
- cartas de intencion.
- etiquetas.
- relaciones semanticas.
- linaje.
- metricas.
- snapshots analiticos.
- versionado.
- outbox de eventos de dominio.
- calidad y retencion de datos.

# Diccionario de datos - Cognitaria / Maximo Core

Fecha de referencia: 2 de junio de 2026.

Este documento explica las tablas de negocio, evidencia y aprendizaje agregadas en `deployment/mysql/init/03-business-learning-schema.sql`. Su objetivo es que la base de datos pueda presentarse como memoria operacional, comercial y cognitiva de Cognitaria Systems S.A.S., sin prometer IA autonoma antes de tener datos gobernados.

## Criterios comunes

| Campo | Tipo | Uso |
| --- | --- | --- |
| `createdAt` | `TIMESTAMP` | Fecha de creacion del registro. |
| `updatedAt` | `TIMESTAMP` | Fecha de ultima modificacion. |
| `deletedAt` | `TIMESTAMP NULL` | Soft delete para conservar trazabilidad. |
| `privacyLevel` | `ENUM` | Clasificacion: `PUBLIC`, `INTERNAL`, `CONFIDENTIAL`, `SENSITIVE`. |
| `usableForAnonymizedLearning` | `BOOLEAN` | Indica si el dato puede usarse en analitica o ML despues de anonimizarlo. |
| `anonymizationKey` | `VARCHAR(128)` | Identificador no personal para agrupar registros sin exponer identidad. |

## Clasificacion de privacidad

| Nivel | Descripcion | Ejemplos | Control minimo |
| --- | --- | --- | --- |
| `PUBLIC` | Informacion publicable. | Nombre del producto, evidencia aprobada. | Revision basica. |
| `INTERNAL` | Informacion interna del equipo. | Decisiones tecnicas, metricas agregadas. | Acceso del equipo. |
| `CONFIDENTIAL` | Informacion de clientes o pilotos. | Contactos, entrevistas, datos comerciales. | RBAC, auditoria y consentimiento. |
| `SENSITIVE` | Informacion de alto riesgo. | Datos de salud, notas privadas, informacion personal sensible. | Minimizar, cifrar y no enviar a IA externa sin autorizacion expresa. |

## Tablas

### `organizations`

Proposito: registra clientes, prospectos, hogares, talleres, consultorios, pymes y la organizacion interna.

Campos principales:

| Campo | Tipo | Descripcion |
| --- | --- | --- |
| `organizationId` | `BIGINT` | Identificador interno. |
| `organizationType` | `ENUM` | Segmento: `HOME`, `WORKSHOP`, `CLINIC`, `SME`, `INTERNAL`. |
| `name`, `legalName`, `taxId` | `VARCHAR` | Identidad comercial o legal. |
| `city`, `region`, `country`, `industry` | `VARCHAR` | Segmentacion comercial. |
| `status` | `ENUM` | Estado comercial: prospecto, piloto, activo, inactivo o rechazado. |
| `privacyLevel` | `ENUM` | Por defecto `CONFIDENTIAL`. |
| `anonymizationKey` | `VARCHAR(128)` | Clave para analitica sin exponer identidad. |

Uso Fondo Emprender: demuestra clientes identificables, segmentos objetivo y trazabilidad comercial.

Uso futuro ML: segmentacion por vertical, conversion, adopcion y patrones agregados por tipo de organizacion.

### `customer_contacts`

Proposito: guarda personas de contacto asociadas a organizaciones.

Campos principales: `organizationId`, `fullName`, `role`, `email`, `phone`, `preferredChannel`, `consentToContact`, `privacyLevel`, `anonymizationKey`.

Privacidad: `CONFIDENTIAL` por defecto; puede ser `SENSITIVE` si el contacto revela informacion privada de salud o condiciones especiales.

Uso Fondo Emprender: evidencia gestion comercial, entrevistas y cartas de intencion.

Uso futuro ML: no debe entrenar modelos con datos personales directos. Solo usar conteos, canales preferidos o patrones anonimizados.

### `data_consents`

Proposito: registra autorizaciones de contacto, pilotos, eventos IoT, procesamiento IA y aprendizaje anonimizado.

Campos principales: `consentType`, `granted`, `purpose`, `dataScope`, `evidenceUri`, `grantedAt`, `revokedAt`.

Privacidad: asociada a cliente y contacto; requiere auditoria documental.

Uso Fondo Emprender: demuestra gobierno de datos y cumplimiento de Habeas Data.

Uso futuro ML: bloquea o habilita datos para datasets anonimizados segun finalidad.

### `customer_interviews`

Proposito: documenta entrevistas de validacion de mercado.

Campos principales: `segment`, `problemSummary`, `currentWorkflow`, `desiredOutcome`, `willingnessToPay`, `privacyConcerns`, `rawNotes`, `sanitizedNotes`, `interviewer`, `interviewDate`.

Privacidad: `CONFIDENTIAL` por defecto. `rawNotes` puede contener datos personales; `sanitizedNotes` debe usarse para analitica.

Uso Fondo Emprender: prueba problema real, disposicion de pago y validacion por segmento.

Uso futuro ML: extraccion anonima de necesidades, intenciones y patrones de dolor por vertical.

### `pain_points`

Proposito: normaliza dolores detectados en entrevistas o pilotos.

Campos principales: `category`, `description`, `sanitizedDescription`, `severity`, `frequency`, `monetizable`.

Privacidad: evitar datos personales en `sanitizedDescription`.

Uso Fondo Emprender: conecta problema, frecuencia, gravedad y oportunidad comercial.

Uso futuro ML: clasificacion de necesidades, priorizacion de roadmap y recomendacion de modulos.

### `pilot_projects`

Proposito: registra pilotos comerciales o tecnicos.

Campos principales: `organizationId`, `vertical`, `objective`, `successCriteria`, `installedDeviceId`, `localServerType`, `status`, `startDate`, `endDate`, `resultSummary`.

Privacidad: `CONFIDENTIAL` por defecto; vincula clientes, dispositivos y evidencia.

Uso Fondo Emprender: demuestra traccion, pilotos activos y resultados medibles.

Uso futuro ML: aprendizaje por vertical, configuraciones exitosas y prediccion de adopcion.

### `pilot_metrics`

Proposito: guarda mediciones objetivas de pilotos.

Campos principales: `pilotId`, `metricName`, `metricValue`, `metricUnit`, `evidence`, `measuredAt`.

Privacidad: normalmente `INTERNAL`; subir a `CONFIDENTIAL` si la metrica identifica al cliente.

Uso Fondo Emprender: soporta indicadores de avance, adopcion y exito.

Uso futuro ML: variables numericas para analitica descriptiva y modelos supervisados.

### `project_evidence`

Proposito: centraliza anexos, fotos, videos, cotizaciones, documentos, logs y cartas de intencion.

Campos principales: `evidenceType`, `title`, `description`, `relatedEntityType`, `relatedEntityId`, `uri`, `checksum`, `status`.

Privacidad: depende del archivo. Fotos de instalaciones o contratos deben ser `CONFIDENTIAL`.

Uso Fondo Emprender: organiza evidencia fisica, tecnica, comercial y documental.

Uso futuro ML: no es fuente primaria de entrenamiento; puede alimentar busqueda documental interna si se anonimiza.

### `knowledge_items`

Proposito: memoria interna de decisiones, aprendizajes, reglas de seguridad, notas de instalacion y lecciones de falla.

Campos principales: `knowledgeType`, `title`, `content`, `tags`, `source`, `confidence`, `privacyLevel`.

Privacidad: `INTERNAL` por defecto.

Uso Fondo Emprender: demuestra capacidad de aprendizaje organizacional y soporte escalable.

Uso futuro ML: base para recuperacion de conocimiento, asistentes internos y recomendaciones de soporte.

### `incident_reports`

Proposito: registra fallas, causas, resoluciones y estado de incidentes tecnicos o de cliente.

Campos principales: `organizationId`, `deviceId`, `severity`, `title`, `description`, `rootCause`, `resolution`, `status`, `reportedAt`, `resolvedAt`.

Privacidad: `INTERNAL` o `CONFIDENTIAL`; evitar datos sensibles en la descripcion.

Uso Fondo Emprender: evidencia operacion responsable y capacidad de soporte.

Uso futuro ML: deteccion de fallas recurrentes, priorizacion de soporte y mantenimiento predictivo simple.

### `feedback_events`

Proposito: guarda comentarios, calificaciones y acciones tomadas desde dashboard, soporte, entrevistas, pilotos, dispositivos o sugerencias IA.

Campos principales: `sourceType`, `sourceEntityType`, `sourceEntityId`, `rating`, `comment`, `sanitizedComment`, `actionTaken`.

Privacidad: usar `sanitizedComment` para aprendizaje; `comment` puede contener datos personales.

Uso Fondo Emprender: prueba iteracion con usuarios y mejora continua.

Uso futuro ML: etiqueta humana para recomendaciones, UX, priorizacion y medicion de utilidad.

### `learning_observations`

Proposito: observaciones estructuradas para analitica futura.

Campos principales: `sourceEntityType`, `sourceEntityId`, `observationType`, `content`, `sanitizedContent`, `confidence`, `reviewed`, `reviewedByUserId`, `reviewedAt`.

Privacidad: solo `sanitizedContent` deberia alimentar datasets.

Uso Fondo Emprender: muestra que el producto convierte pilotos y operacion en aprendizaje.

Uso futuro ML: insumo controlado para patrones, riesgos, oportunidades y preferencias.

### `ml_datasets`

Proposito: versiona datasets futuros para analitica o Machine Learning.

Campos principales: `name`, `purpose`, `sourceTables`, `privacyLevel`, `anonymizationStatus`, `anonymizationMethod`, `version`, `rowCount`, `schemaHash`.

Privacidad: un dataset no debe pasar a `ANONYMIZED` sin metodo documentado.

Uso Fondo Emprender: demuestra ruta tecnica hacia analitica sin improvisar uso de datos.

Uso futuro ML: control de version, finalidad y trazabilidad de datos.

### `ml_features`

Proposito: documenta variables calculadas o extraidas desde datasets.

Campos principales: `datasetId`, `featureName`, `featureType`, `description`, `calculationLogic`, `sourcePrivacyLevel`.

Privacidad: hereda riesgo de la fuente.

Uso Fondo Emprender: evidencia madurez tecnica para analitica futura.

Uso futuro ML: catalogo de variables reutilizables.

### Feature Store `fs_*`

Proposito: evolucion enterprise de `ml_features` para soportar features versionadas, valores historicos point-in-time, recalculo, linaje y datasets preparados para modelos supervisados futuros.

Tablas principales:

| Tabla | Uso |
| --- | --- |
| `fs_feature_categories` | Clasifica features en `OPERATIONAL`, `COMMERCIAL`, `BEHAVIORAL`, `IOT` y `AUTOMATION`. |
| `fs_feature_definitions` | Define codigo, entidad, tipo, fuente, ventana, formula, privacidad y elegibilidad ML. |
| `fs_feature_versions` | Congela versiones de formula y fuentes para reproducibilidad. |
| `fs_feature_recalculation_policies` | Define cuando recalcular: horario, diario, por cambio, por consentimiento o manual. |
| `fs_feature_values` | Guarda valores historicos por entidad, version, ventana y timestamp. |
| `fs_feature_lineage_edges` | Traza fuentes y transformaciones que originan cada feature. |
| `fs_dataset_definitions` | Define datasets compuestos sin entrenar modelos todavia. |
| `fs_dataset_features` | Relaciona datasets con features y versiones requeridas. |
| `fs_dataset_materializations` | Registra materializaciones, cutoff temporal, hashes, calidad y ubicacion. |
| `fs_generation_jobs` | Controla ejecuciones de recalculo, backfill, materializacion y calidad. |

Privacidad: hereda el riesgo de las fuentes. Toda feature `CONFIDENTIAL` o `SENSITIVE` requiere finalidad, consentimiento y linaje antes de usarse en ML.

Uso futuro ML: permite construir datasets supervisados reproducibles evitando fuga de informacion mediante `featureTimestamp`, `windowStart`, `windowEnd` y `cutoffTime`.

### Capa enterprise `05-enterprise-data-foundation-schema.sql`

Proposito: completa la base de datos con gobierno transversal, versionado, etiquetas, relaciones semanticas, metricas, linaje y preparacion para escala.

Tablas principales:

| Tabla | Dominio | Uso |
| --- | --- | --- |
| `cat_data_domains` | Gobierno | Catalogo de dominios: operacional, comercial, cognitivo y analitico. |
| `cat_entity_types` | Gobierno | Catalogo de entidades y aggregate roots. |
| `cat_privacy_levels` | Gobierno | Politica de privacidad, riesgo y bloqueo de IA externa. |
| `cat_lifecycle_statuses` | Gobierno | Estados transversales versionables. |
| `letters_of_intent` | Comercial | Cartas de intencion como entidad propia, vinculada a cliente, contacto y evidencia. |
| `tag_namespaces` | Cognitivo/gobierno | Agrupa etiquetas por vertical, riesgo, modulo, IA o evidencia. |
| `tags` | Cognitivo/gobierno | Catalogo gobernado de etiquetas. |
| `entity_tags` | Cognitivo/gobierno | Asocia etiquetas a cualquier entidad. |
| `knowledge_links` | Cognitivo | Relaciones semanticas: soporta, contradice, deriva de, causa, resuelve, mejora. |
| `metric_definitions` | Analitico | Catalogo versionado de metricas. |
| `metric_values` | Analitico | Valores de metricas por entidad y periodo. |
| `analytics_snapshots` | Analitico | Snapshots agregados para dashboards y reportes. |
| `data_lineage_edges` | Analitico/gobierno | Linaje entre fuentes, features, datasets, metricas y exportaciones. |
| `data_quality_checks` | Gobierno | Resultados de validaciones de calidad de datos. |
| `data_retention_policies` | Gobierno/legal | Politicas de retencion, archivo, anonimizado o borrado. |
| `entity_version_history` | Gobierno | Versionado generico de entidades criticas. |
| `domain_outbox_events` | Operacional | Outbox para eventos de dominio y arquitectura event-driven. |

Uso futuro: permite particionar, auditar, versionar, etiquetar, trazar y extraer datos hacia PostgreSQL o Data Warehouse sin redisenar la base desde cero.

### `model_registry`

Proposito: registra modelos planeados, en prueba, aprobados o retirados.

Campos principales: `modelName`, `modelType`, `provider`, `version`, `datasetId`, `status`, `riskLevel`, `approvedByUserId`, `approvedAt`.

Privacidad: no guarda prompts ni datos sensibles; guarda gobierno del modelo.

Uso Fondo Emprender: muestra una ruta responsable hacia IA.

Uso futuro ML: control de versiones, riesgos, proveedor y aprobacion humana.

### `model_evaluations`

Proposito: guarda metricas de evaluacion de modelos.

Campos principales: `modelId`, `metricName`, `metricValue`, `evaluationContext`, `approvedForUse`, `evaluatedByUserId`, `evaluatedAt`.

Privacidad: `evaluationContext` debe evitar datos personales.

Uso Fondo Emprender: demuestra que la IA futura sera medida antes de ponerse en produccion.

Uso futuro ML: comparacion de modelos, aprobacion y retiro por desempeno o riesgo.

### `fondo_emprender_metrics_view`

Proposito: vista agregada para mostrar avance de presentacion.

Metricas: organizaciones, prospectos, pilotos activos o planeados, entrevistas, evidencias validadas, dispositivos, feedback y datasets anonimizados.

Privacidad: agregada, apta para dashboard interno.

Uso Fondo Emprender: consulta rapida para pitch, informes y seguimiento.

Uso futuro ML: no aplica como dataset primario; sirve como metrica de gestion.

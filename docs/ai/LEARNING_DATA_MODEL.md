# Cognitaria Learning Engine - Modelo de datos

## Convencion fisica

Los nombres del dominio son los solicitados (`LearningObservation`, `Insight`, etc.). MySQL usa prefijo `cle_` para evitar colisiones con el esquema legacy instalado por `03-business-learning-schema.sql`.

| Modelo de dominio | Tabla fisica | Clave de relacion |
|---|---|---|
| LearningObservation | `cle_learning_observations` | `source_type + source_id` |
| LearningSource | `cle_learning_sources` | `type + reference_id` |
| Insight | `cle_insights` | Evidencia y dominio relacionado |
| DecisionRecord | `cle_decision_records` | Evidencia de la decision |
| FeedbackEntry | `cle_feedback_entries` | `customer_id`, `pilot_id` |
| PatternCandidate | `cle_pattern_candidates` | Tipo + descripcion canonica |
| RecommendationCandidate | `cle_recommendation_candidates` | Evidencia + estado |
| DatasetRecord | `cle_dataset_records` | Tipo + version |
| FeatureRecord | `cle_feature_records` | `source_id` |
| ModelExperiment | `cle_model_experiments` | Version de dataset |

## Invariantes

- Toda observacion tiene `sourceType`, `sourceId`, fecha, categoria y estado.
- Una observacion validada requiere `validatedBy` y `validatedAt`.
- Toda recomendacion conserva razon y evidencia.
- `requiresHumanApproval` siempre es verdadero.
- Solo `PENDING_REVIEW` puede transicionar a `APPROVED` o `REJECTED`.
- La aprobacion no equivale a implementacion.
- `DatasetRecord.anonymized` inicia en falso salvo evidencia de un proceso formal.
- Un `ModelExperiment` registra resultados; no habilita despliegue.

## Relaciones

Las relaciones entre dominios se mantienen por identificadores, no copiando agregados completos. Esto reduce acoplamiento y facilita borrado, retencion y auditoria. En esta primera version no se agregan claves foraneas para referencias externas porque conviven identificadores Core y legacy; la integridad se valida en aplicacion hasta completar la consolidacion de datos maestros.

## Indices

La migracion agrega indices para fuentes, clientes, pilotos, categoria, estado, fechas y confianza. Para escala mayor se requieren particion temporal de eventos, agregados por ventana y almacenamiento analitico separado; MySQL sigue siendo la fuente transaccional del MVP.

## Calidad y linaje

Antes de publicar un dataset se debe registrar:

- finalidad y propietario;
- fuentes incluidas y periodo;
- version de esquema;
- reglas de exclusion;
- consentimiento/base legal;
- metodo y prueba de anonimization;
- conteos, nulos, duplicados y sesgos conocidos;
- hash o manifiesto reproducible.


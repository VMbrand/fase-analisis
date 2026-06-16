# Database Audit

Fecha: 2026-06-03

## Alcance

Se revisaron scripts SQL en `deployment/mysql/init` y la relacion con entidades JPA del backend.

## Datos Operacionales

Tablas:
- `users`, `api_tokens`, `devices`, `events`, `event_snapshots`, `automation_rules`, `rule_executions`, `audit_logs`.
- `core_devices`, `core_device_health`, `core_device_configurations`, `core_device_firmware`, `core_device_events`.

Riesgos:
- Eventos sin particionamiento ni retencion.
- Token table guarda `token` y `tokenHash`; para produccion debe evitar guardar token plano.
- Passwords de seed existen como hashes de prueba.

## Datos Comerciales

Tablas:
- `organizations`, `customer_contacts`, `customer_interviews`, `pain_points`, `pilot_projects`, `pilot_metrics`, `letters_of_intent`.
- `core_potential_customers`, `core_interviews`, `core_pain_points`, `core_opportunities`, `core_letters_of_intent`, `core_pilots`, `core_pilot_metrics`, `core_validation_evidence`.

Riesgos:
- Duplicidad legacy vs `core_*`.
- Faltan tenants y ownership empresarial uniforme.
- Falta trazabilidad de aprobaciones.

## Datos Cognitivos

Tablas:
- `knowledge_items`, `learning_observations`, `feedback_events`, `incident_reports`.
- `core_learning_observations`, `core_decision_records`, `core_insights`, `core_lessons_learned`.

Riesgos:
- Falta politica de anonimizado obligatoria.
- Falta relacion fuerte con fuentes: entrevista, evento, piloto, evidencia.
- Falta estado de revision humana.

## Datos Analiticos

Tablas:
- `ml_datasets`, `ml_features`, `model_registry`, `model_evaluations`.
- `fs_feature_definitions`, `fs_feature_values`, `fs_training_datasets` en schema de feature store.

Riesgos:
- Hay estructura adelantada, pero no pipeline validado.
- No se debe entrenar IA hasta resolver gobernanza, PII y calidad de datos.

## Integridad

Fortalezas:
- Hay FKs en scripts legacy y `core_*`.
- Indices basicos por `device_id`, `event_type`, `customer_id`, `pilot_id`, `created_at`.

Debilidades:
- Falta versionado formal de migraciones.
- Falta estrategia de rollback.
- Falta particionamiento de eventos.
- Falta consistencia de naming (`camelCase` legacy vs `snake_case` core).

## Recomendaciones

1. Adoptar Flyway con orden versionado.
2. Decidir si `core_*` reemplaza o mapea legacy.
3. Agregar particionamiento/retencion de eventos.
4. Eliminar almacenamiento de token plano.
5. Agregar tenant/company ID en tablas core.
6. Crear vistas de lectura para Fondo Emprender y pilotos.

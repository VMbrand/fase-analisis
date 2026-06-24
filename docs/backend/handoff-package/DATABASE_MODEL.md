# Database Model

Archivo agregado: `deployment/mysql/init/06-cognitaria-core-foundation-schema.sql`.

## Estrategia

Se agregaron tablas `core_*` para evitar conflictos con tablas legacy existentes. Esta estrategia permite validar comercialmente sin migrar aun `devices`, `events`, `organizations`, `pilot_projects` ni `knowledge_items`.

## Tablas principales

- `core_potential_customers`
- `core_interviews`
- `core_pain_points`
- `core_opportunities`
- `core_letters_of_intent`
- `core_pilots`
- `core_pilot_metrics`
- `core_validation_evidence`
- `core_devices`
- `core_device_configurations`
- `core_device_health`
- `core_device_firmware`
- `core_device_events`
- `core_learning_observations`
- `core_decision_records`
- `core_insights`
- `core_lessons_learned`

## Indices basicos

- `device_id`: `core_device_events`, `core_device_health`, `core_device_configurations`.
- `event_type`: `core_device_events`.
- `customer_id`: entrevistas, dolores, oportunidades, cartas, pilotos y evidencias.
- `pilot_id`: metricas y evidencias.
- `created_at`: tablas operativas principales.

## Nota operativa

`cognitaria-core-service` usa `ddl-auto=validate`; por tanto las tablas deben existir antes de iniciar el servicio.

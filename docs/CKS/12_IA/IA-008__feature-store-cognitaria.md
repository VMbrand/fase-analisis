# IA-008 Feature Store de Cognitaria

## Metadatos

| Campo | Valor |
|---|---|
| ID documental | IA-008 |
| Dominio CKS | 12_IA |
| Fecha de referencia | 2026-06-03 |
| Responsable principal | Arquitecto de Machine Learning |
| Estado | Borrador arquitectonico |
| Version | v01 |
| Alcance | Diseno del Feature Store para futuros modelos supervisados |
| Dependencias | `ARQ-009`, `03-business-learning-schema.sql`, `04-feature-store-schema.sql` |

## 1. Proposito

El Feature Store de Cognitaria prepara datos reutilizables, trazables y versionados para futuros modelos predictivos. No define modelos, no entrena modelos y no autoriza automatizacion autonoma. Su funcion es convertir datos operativos, comerciales, conductuales, IoT y de automatizacion en variables listas para analitica y modelos supervisados futuros.

Principio rector:

```text
Una feature solo puede usarse en Machine Learning si tiene fuente, version, calculo, ventana temporal, calidad, privacidad, linaje y control de fuga de informacion.
```

## 2. Enlace con la base actual

El Feature Store se monta sobre las tablas ya existentes:

| Fuente actual | Uso en Feature Store |
|---|---|
| `users` | Features operacionales de usuario y actividad |
| `devices` | Features de inventario, estado y madurez IoT |
| `events` | Features temporales IoT y comportamiento de uso |
| `automation_rules` | Features de configuracion y complejidad de reglas |
| `rule_executions` | Features de efectividad de automatizaciones |
| `audit_logs` | Features de actividad, cambios y riesgo operativo |
| `organizations` | Features comerciales de cliente, segmento y etapa |
| `customer_contacts` | Features comerciales anonimizadas de contacto |
| `data_consents` | Elegibilidad para datasets y aprendizaje anonimizado |
| `customer_interviews` | Features comerciales y conductuales anonimizadas |
| `pain_points` | Features de necesidad, severidad y monetizacion |
| `pilot_projects` | Features de traccion, madurez y resultado |
| `pilot_metrics` | Features numericas de piloto |
| `feedback_events` | Features de satisfaccion y senales humanas |
| `learning_observations` | Features cognitivas revisadas |
| `incident_reports` | Features de soporte, confiabilidad y riesgo |
| `ml_datasets` | Registro de datasets versionados |
| `ml_features` | Catalogo inicial de features documentadas |

El script `04-feature-store-schema.sql` agrega las tablas `fs_*` para completar lo que falta: valores historicos, versiones, jobs, linaje, datasets compuestos y reglas de recalculo.

## 3. Tipos de feature

### 3.1 Feature operacional

Describe la operacion del sistema, usuarios, auditoria, disponibilidad y uso administrativo.

Ejemplos:

| Feature | Entidad | Calculo | Recalculo |
|---|---|---|---|
| `user_active_days_30d` | USER | Dias con actividad en `audit_logs` en 30 dias | Diario |
| `user_rule_count_active` | USER | Reglas activas en `automation_rules` | En cambio de regla |
| `organization_active_users_30d` | ORGANIZATION | Usuarios con actividad reciente | Diario |
| `audit_change_count_7d` | USER | Cambios auditados en 7 dias | Diario |
| `device_count_active` | ORGANIZATION | Dispositivos activos asociados | Diario o evento |

Uso futuro: prediccion de adopcion, riesgo operativo, carga de soporte, madurez de cliente.

### 3.2 Feature comercial

Describe relacion comercial, traccion, etapa de cliente, disposicion de pago y pilotos.

Ejemplos:

| Feature | Entidad | Calculo | Recalculo |
|---|---|---|---|
| `customer_pipeline_stage` | ORGANIZATION | Estado comercial normalizado | En cambio comercial |
| `interview_count_total` | ORGANIZATION | Entrevistas registradas | En nueva entrevista |
| `avg_willingness_to_pay` | ORGANIZATION | Promedio anonimizando entrevistas | Semanal |
| `pain_point_high_count` | ORGANIZATION | Dolores `HIGH` o `CRITICAL` | En nuevo dolor |
| `pilot_success_ratio` | ORGANIZATION | Pilotos completados exitosos / pilotos totales | Diario |
| `validated_evidence_count` | ORGANIZATION | Evidencias validadas asociadas | Diario |

Uso futuro: prediccion de conversion, priorizacion comercial, scoring de pilotos, segmentacion.

### 3.3 Feature conductual

Describe patrones de comportamiento, feedback humano, aceptacion, rechazo y preferencias.

Ejemplos:

| Feature | Entidad | Calculo | Recalculo |
|---|---|---|---|
| `feedback_avg_rating_30d` | ORGANIZATION | Promedio de rating en 30 dias | Diario |
| `feedback_negative_count_30d` | ORGANIZATION | Feedback con rating <= 2 | Diario |
| `preference_observation_count` | ORGANIZATION | Observaciones tipo `PREFERENCE` revisadas | Diario |
| `request_observation_count_90d` | ORGANIZATION | Solicitudes detectadas en 90 dias | Diario |
| `human_review_acceptance_rate` | ORGANIZATION | Observaciones revisadas y aceptadas / total revisado | Semanal |

Uso futuro: prediccion de satisfaccion, abandono, aceptacion de recomendaciones, personalizacion.

### 3.4 Feature IoT

Describe telemetria, salud, frecuencia de eventos y estabilidad de dispositivos.

Ejemplos:

| Feature | Entidad | Calculo | Recalculo |
|---|---|---|---|
| `device_events_1h` | DEVICE | Conteo de eventos en ultima hora | Cada 15 minutos |
| `device_events_24h` | DEVICE | Conteo de eventos en 24 horas | Horario |
| `device_last_seen_minutes` | DEVICE | Minutos desde `lastSeen` | Cada 15 minutos |
| `device_error_event_count_7d` | DEVICE | Eventos o incidencias de error en 7 dias | Diario |
| `temperature_avg_24h` | DEVICE | Promedio desde payload `temperature` | Horario |
| `motion_event_rate_24h` | DEVICE | Eventos `motion.detected` / hora | Horario |

Uso futuro: mantenimiento predictivo, salud de dispositivo, recomendacion de configuracion.

### 3.5 Feature de automatizacion

Describe uso, efectividad, complejidad y riesgo de automatizaciones.

Ejemplos:

| Feature | Entidad | Calculo | Recalculo |
|---|---|---|---|
| `rule_execution_success_rate_7d` | AUTOMATION_RULE | Ejecuciones exitosas / total | Diario |
| `rule_execution_failure_count_7d` | AUTOMATION_RULE | Ejecuciones fallidas | Diario |
| `rule_trigger_count_24h` | AUTOMATION_RULE | Ejecuciones en 24 horas | Horario |
| `rule_complexity_score` | AUTOMATION_RULE | Peso por condiciones, acciones y prioridad | En cambio de regla |
| `automation_coverage_ratio` | ORGANIZATION | Dispositivos con reglas / dispositivos activos | Diario |

Uso futuro: recomendacion de reglas, deteccion de automatizaciones fragiles, prediccion de fallas.

## 4. Datasets

Un dataset no es solo una consulta. Debe ser una version cerrada de entidades, features y ventana temporal.

### 4.1 Datasets iniciales recomendados

| Dataset | Entidad base | Objetivo futuro | No modelo todavia |
|---|---|---|---|
| `ds_customer_adoption_v1` | ORGANIZATION | Preparar prediccion de adopcion | Solo dataset |
| `ds_pilot_success_v1` | PILOT | Preparar prediccion de exito de piloto | Solo dataset |
| `ds_device_health_v1` | DEVICE | Preparar prediccion de fallas IoT | Solo dataset |
| `ds_automation_reliability_v1` | AUTOMATION_RULE | Preparar prediccion de reglas fragiles | Solo dataset |
| `ds_feedback_satisfaction_v1` | ORGANIZATION | Preparar prediccion de satisfaccion | Solo dataset |

### 4.2 Regla de oro para supervisados

Cada dataset futuro debe separar:

| Componente | Descripcion |
|---|---|
| `entityType` | Entidad que recibira prediccion: ORGANIZATION, DEVICE, PILOT, AUTOMATION_RULE |
| `entityId` | ID anonimizado o interno segun privacidad |
| `featureTimestamp` | Momento exacto del valor de feature |
| `labelTimestamp` | Momento posterior en el que se observa la etiqueta |
| `cutoffTime` | Fecha limite para evitar fuga de informacion |
| `labelDefinition` | Definicion de la etiqueta futura, si se crea |

No se deben construir datasets con datos posteriores al `cutoffTime`.

## 5. Catalogos del Feature Store

| Catalogo | Funcion |
|---|---|
| `fs_feature_categories` | Clasifica features: OPERATIONAL, COMMERCIAL, BEHAVIORAL, IOT, AUTOMATION |
| `fs_feature_definitions` | Define nombre, version, formula, ventana, fuente y privacidad |
| `fs_feature_versions` | Congela versiones de calculo para reproducibilidad |
| `fs_feature_recalculation_policies` | Define cuando recalcular |
| `fs_feature_values` | Guarda valores historicos point-in-time |
| `fs_feature_lineage_edges` | Conecta fuente, transformacion y feature |
| `fs_dataset_definitions` | Define datasets compuestos para analitica o ML futuro |
| `fs_dataset_features` | Lista features incluidas por dataset |
| `fs_dataset_materializations` | Registra materializaciones versionadas |
| `fs_generation_jobs` | Controla ejecuciones de generacion o recalculo |

## 6. Versionado

### 6.1 Version de feature

Una feature cambia de version si cambia cualquiera de estos elementos:

- Formula SQL o logica de calculo.
- Fuente de datos.
- Ventana temporal.
- Tipo de dato.
- Reglas de anonimizado.
- Politica de recalculo.
- Tratamiento de nulos.

Formato recomendado:

```text
featureCode@major.minor.patch

Ejemplo:
device_events_24h@1.0.0
rule_execution_success_rate_7d@1.1.0
```

### 6.2 Version de dataset

Un dataset cambia de version si cambia:

- Lista de features.
- Version de una feature incluida.
- Ventana temporal.
- Entidad base.
- Criterio de inclusion o exclusion.
- Estado de anonimizado.

Formato recomendado:

```text
datasetCode@YYYY.MM.N

Ejemplo:
ds_device_health@2026.06.1
```

## 7. Trazabilidad

Cada valor de feature debe responder:

| Pregunta | Campo o tabla |
|---|---|
| Que feature es | `fs_feature_definitions.featureCode` |
| Que version uso | `fs_feature_versions.version` |
| A quien pertenece | `entityType`, `entityId` |
| Cuando era valido | `featureTimestamp`, `windowStart`, `windowEnd` |
| Cuando se calculo | `computedAt` |
| De donde salio | `fs_feature_lineage_edges` |
| Con que job se genero | `fs_generation_jobs` |
| Que calidad tuvo | `qualityStatus`, `qualityNotes` |
| Puede usarse en ML | `usableForSupervisedLearning`, `privacyLevel`, `dataConsentRequired` |

## 8. Como generar features

### 8.1 Generacion batch

Uso: features comerciales, conductuales, pilotos, feedback, incidentes.

Frecuencia:

- Diario para adopcion, soporte y feedback.
- Semanal para features de entrevistas y aprendizaje.
- Mensual para snapshots ejecutivos y datasets cerrados.

### 8.2 Generacion near-real-time

Uso: features IoT y automatizacion.

Frecuencia:

- Cada 15 minutos para salud de dispositivo.
- Cada hora para conteos IoT de 24h.
- En cada ejecucion de regla para acumuladores criticos.

### 8.3 Generacion por evento

Uso: cambios discretos.

Disparadores:

- Nueva regla creada o modificada.
- Nueva entrevista.
- Nuevo piloto.
- Nuevo feedback.
- Nueva incidencia critica.
- Cambio de consentimiento.

## 9. Cuando recalcular

| Situacion | Accion |
|---|---|
| Llega nuevo evento IoT | Recalcular features IoT de ventanas cortas |
| Cambia una regla | Recalcular complejidad y cobertura |
| Se registra feedback | Recalcular satisfaccion y aceptacion |
| Se cierra piloto | Recalcular features comerciales y de piloto |
| Se corrige dato fuente | Recalcular features afectadas por linaje |
| Cambia formula | Crear nueva version, no sobrescribir historico |
| Se revoca consentimiento | Bloquear uso futuro y marcar datasets afectados |
| Se detecta drift o mala calidad | Pausar feature o marcar `qualityStatus = failed` |

## 10. Estandares para modelos supervisados futuros

El Feature Store debe soportar modelos supervisados, pero no definirlos todavia.

Requisitos minimos antes de entrenar:

1. Feature catalogada y versionada.
2. Dataset materializado y reproducible.
3. Ventana temporal con `cutoffTime`.
4. Label futuro definido en documento separado.
5. Consentimiento y anonimizado verificados.
6. Linaje de fuentes completo.
7. Validacion de calidad ejecutada.
8. Separacion train/validation/test por tiempo o entidad.
9. Registro posterior en `model_registry`.
10. Evaluacion posterior en `model_evaluations`.

## 11. Features iniciales a registrar

| Feature code | Tipo | Entidad | Fuente | Ventana |
|---|---|---|---|---|
| `device_events_24h` | IOT | DEVICE | `events` | 24h |
| `device_last_seen_minutes` | IOT | DEVICE | `devices` | puntual |
| `device_error_event_count_7d` | IOT | DEVICE | `events`, `incident_reports` | 7d |
| `rule_execution_success_rate_7d` | AUTOMATION | AUTOMATION_RULE | `rule_executions` | 7d |
| `rule_execution_failure_count_7d` | AUTOMATION | AUTOMATION_RULE | `rule_executions` | 7d |
| `rule_complexity_score` | AUTOMATION | AUTOMATION_RULE | `automation_rules` | puntual |
| `feedback_avg_rating_30d` | BEHAVIORAL | ORGANIZATION | `feedback_events` | 30d |
| `feedback_negative_count_30d` | BEHAVIORAL | ORGANIZATION | `feedback_events` | 30d |
| `interview_count_total` | COMMERCIAL | ORGANIZATION | `customer_interviews` | historico |
| `pain_point_high_count` | COMMERCIAL | ORGANIZATION | `pain_points` | historico |
| `pilot_success_ratio` | COMMERCIAL | ORGANIZATION | `pilot_projects`, `pilot_metrics` | historico |
| `audit_change_count_7d` | OPERATIONAL | USER | `audit_logs` | 7d |

## 12. Decision arquitectonica

El Feature Store de Cognitaria debe ser una capa gobernada entre los datos actuales y cualquier Machine Learning futuro. Su valor no esta en entrenar modelos ahora, sino en garantizar que, cuando Cognitaria entrene modelos supervisados, los datos sean reproducibles, explicables, anonimizables y auditables.

La siguiente implementacion tecnica es `deployment/mysql/init/04-feature-store-schema.sql`.

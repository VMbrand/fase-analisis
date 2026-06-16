# Cognitaria Learning System (CLS)

Version: 1.0  
Base: Proyecto Maximo / Cognitaria  
Fecha: 2026-06-02  
Enfoque: Chief AI Officer + Data Architect + ML Architect + Knowledge Engineer + Enterprise Architect

## 1. Definicion

Cognitaria Learning System (CLS) es la arquitectura de aprendizaje operacional de Cognitaria.

CLS no es IA autonoma. No es un agente. No es un modelo de Machine Learning. Es el sistema que permite convertir operaciones reales en datos gobernados, evidencia, observaciones, aprendizajes, metricas y recomendaciones validadas por humanos.

Objetivo:

```text
Aprender primero de forma trazable, explicable y validada.
Usar IA futura solo cuando existan datos de calidad, gobierno y evidencia suficiente.
```

Principios:

- Data First.
- Evidence First.
- Explainability First.
- Human-in-the-loop.
- Privacy by Design.
- Learning Before Intelligence.

## 2. Tesis de arquitectura

Cognitaria no debe empezar aprendiendo con modelos. Debe empezar aprendiendo con datos limpios.

La progresion correcta es:

```text
Operacion
  -> Datos
  -> Evidencia
  -> Observaciones
  -> Clasificacion
  -> Aprendizajes
  -> Validacion humana
  -> Recomendaciones explicables
  -> Datasets versionados
  -> Machine Learning futuro
```

El CLS debe responder:

- Que ocurrio?
- Donde ocurrio?
- A quien afecta?
- Que evidencia lo soporta?
- Se repite?
- Es relevante?
- Que aprendimos?
- Quien valido el aprendizaje?
- Que recomendacion segura se puede hacer?
- Puede usarse para ML futuro?

## 3. Lo que CLS aprende

CLS aprende de forma progresiva:

### 3.1 Aprendizajes operacionales

- Dispositivos que fallan con frecuencia.
- Eventos repetidos por dispositivo, workspace o horario.
- Sensores con comportamiento anomalo.
- Automatizaciones usadas o ignoradas.
- Acciones que requieren aprobacion recurrente.
- Momentos de mayor actividad.
- Configuraciones exitosas por tipo de instalacion.

### 3.2 Aprendizajes de cliente

- Dolores frecuentes por segmento.
- Preferencias de uso.
- Objeciones comerciales.
- Canales de contacto efectivos.
- Necesidades recurrentes.
- Disposicion de pago.
- Casos donde Cognitaria genera valor.

### 3.3 Aprendizajes de producto

- Funciones mas usadas.
- Funciones que confunden.
- Flujos con mayor rechazo.
- Sugerencias aceptadas/rechazadas.
- Incidentes que se repiten.
- Mejoras de UX necesarias.

### 3.4 Aprendizajes de seguridad

- Acciones bloqueadas por politica.
- Intentos de accion sin permiso.
- Riesgos por automatizacion.
- Patrones de uso inseguro.
- Dispositivos sin credenciales sanas.

### 3.5 Aprendizajes de conocimiento

- Decisiones tecnicas reutilizables.
- Lecciones de incidentes.
- Procedimientos exitosos de instalacion.
- Runbooks que reducen tiempo de soporte.
- Evidencia que sustenta decisiones.

## 4. Que CLS no aprende

CLS no debe inferir:

- Rasgos sensibles de personas.
- Diagnosticos medicos.
- Estados emocionales privados.
- Identidad desde voz, imagen o patrones sin consentimiento.
- Decisiones autonomas sobre hardware.
- Acciones comerciales invasivas.

CLS tampoco debe entrenar modelos con:

- Secretos.
- Passwords.
- API keys.
- Datos personales directos sin consentimiento.
- Audio crudo o imagenes sensibles sin finalidad clara.
- Notas privadas sin sanitizacion.

## 5. Cuando aprende

CLS aprende en momentos controlados:

### 5.1 En tiempo de operacion

Cuando:

- Llega un evento.
- Se ejecuta una automatizacion.
- Falla un dispositivo.
- Se registra feedback.
- Se aprueba o rechaza una sugerencia.
- Se crea una decision en Cognitaria Core.

Tipo de aprendizaje:

- Captura.
- Conteo.
- Observacion.
- Evidencia.

### 5.2 En ciclos batch

Frecuencia sugerida:

- Cada hora: agregados operacionales simples.
- Diario: observaciones y recomendaciones.
- Semanal: aprendizajes validados y metricas de negocio.
- Mensual: datasets versionados y revision de calidad.

Tipo de aprendizaje:

- Patrones.
- Tendencias.
- Comparaciones.
- Recomendaciones.

### 5.3 Durante revision humana

Cuando:

- Un operador valida una observacion.
- Un administrador aprueba una recomendacion.
- Soporte cierra un incidente.
- Producto etiqueta feedback.
- Negocio valida una hipotesis.

Tipo de aprendizaje:

- Confirmacion.
- Correccion.
- Rechazo.
- Priorizacion.

## 6. Donde aprende

CLS aprende en varias capas, no en un unico modulo.

```text
Event Domain
  aprende hechos operacionales crudos.

Core
  aprende decisiones, aprobaciones y mandatos.

Learning Domain
  aprende observaciones, patrones y recomendaciones.

Knowledge Domain
  aprende conocimiento reusable y lecciones.

Audit Domain
  conserva evidencia y trazabilidad.

Business Domain
  aprende resultados, valor y metricas de cliente.

AI Domain
  aprende solo como fuente de sugerencias y feedback, no como autoridad.
```

En el MVP actual, la capa inicial vive dentro de `ai-gateway` como `LearningService`, pero la direccion enterprise es separar un `learning-service` cuando haya volumen y persistencia real.

## 7. Quien valida el aprendizaje

La validacion depende del tipo de aprendizaje.

| Tipo de aprendizaje | Validador |
|---|---|
| Patron tecnico simple | Operador o soporte |
| Incidente y causa raiz | Soporte tecnico |
| Recomendacion de automatizacion | Usuario autorizado / Admin |
| Riesgo de seguridad | Admin / Security owner |
| Aprendizaje de producto | Product owner |
| Aprendizaje comercial | Business owner |
| Dataset para ML | Data owner + Privacy owner |
| Modelo futuro | ML owner + Business owner + Risk owner |

Regla:

```text
Un aprendizaje no validado puede ser observacion.
Solo un aprendizaje validado puede alimentar recomendaciones fuertes o datasets de ML.
```

## 8. Flujo completo de aprendizaje

```text
1. Captura
   eventos, feedback, decisiones, incidentes, entrevistas, metricas

2. Normalizacion
   schema, tenant, workspace, entity refs, timestamps, source

3. Clasificacion de privacidad
   PUBLIC, INTERNAL, CONFIDENTIAL, SENSITIVE

4. Sanitizacion
   remover secretos, PII innecesaria, datos sensibles no autorizados

5. Evidencia
   vincular evento, decision, usuario, dispositivo, piloto o documento

6. Observacion
   transformar datos en hallazgo explicable

7. Clasificacion
   PATTERN, FAILURE, REQUEST, PREFERENCE, RISK, OPPORTUNITY

8. Metricas
   contar, medir frecuencia, severidad, tendencia, impacto

9. Aprendizaje
   sintetizar una regla o conclusion reusable

10. Validacion humana
   aceptar, corregir, rechazar o marcar insuficiente

11. Recomendacion
   sugerencia segura, explicable y no autonoma

12. Dataset futuro
   versionar datos anonimizados y features

13. ML futuro
   entrenar/evaluar solo con datasets aprobados
```

## 9. Captura de datos

### 9.1 Fuentes

| Fuente | Dominio | Ejemplos |
|---|---|---|
| ESP32 | Device/Event | heartbeat, temperatura, boton, audio metadata |
| Backend | Event/Core | decisiones, mandatos, errores, ejecuciones |
| Dashboard | Product/Customer | clicks relevantes, feedback, aprobaciones |
| Chat/AI | AI/Core | sugerencias, respuestas, tool proposals |
| Automatizaciones | Automation | regla evaluada, accion ejecutada, fallo |
| Soporte | Knowledge/Business | incidentes, causa raiz, resolucion |
| Entrevistas | Customer/Business | dolores, necesidades, disposicion de pago |
| Pilotos | Business/Event | metricas, resultados, evidencia |
| Integraciones | Integration | webhooks, entregas, errores |

### 9.2 Contrato minimo de captura

Todo dato capturado debe tener:

```json
{
  "sourceId": "string",
  "sourceType": "DEVICE|DASHBOARD|AI|AUTOMATION|SUPPORT|INTERVIEW|PILOT|INTEGRATION",
  "tenantId": "tenant_001",
  "workspaceId": "workspace_001",
  "entityType": "device|event|automation|decision|feedback|incident",
  "entityId": "string",
  "occurredAt": "2026-06-02T23:00:00Z",
  "capturedAt": "2026-06-02T23:00:01Z",
  "schemaVersion": "1.0",
  "privacyLevel": "INTERNAL",
  "payload": {},
  "metadata": {
    "traceId": "trace_...",
    "producer": "..."
  }
}
```

### 9.3 Reglas de captura

- Capturar lo necesario, no todo.
- Separar payload crudo de contenido sanitizado.
- Todo dato debe tener fuente.
- Todo dato debe tener timestamp.
- Todo dato debe poder relacionarse con tenant/workspace si aplica.
- Todo dato sensible debe tener finalidad y consentimiento.
- Todo dato usado para aprendizaje debe indicar si es usable para aprendizaje anonimizado.

## 10. Procesamiento

### 10.1 Pipeline logico

```text
Raw Capture
  -> Validation
  -> Privacy Classification
  -> Sanitization
  -> Entity Linking
  -> Evidence Binding
  -> Feature Extraction
  -> Observation Generation
  -> Human Review Queue
  -> Knowledge Promotion
```

### 10.2 Procesadores

| Procesador | Responsabilidad |
|---|---|
| Schema Validator | Valida estructura y version |
| Privacy Classifier | Clasifica riesgo de dato |
| Sanitizer | Quita PII, secretos y exceso de detalle |
| Entity Linker | Relaciona datos con tenant, workspace, device, user |
| Evidence Binder | Crea referencias verificables |
| Feature Extractor | Calcula variables simples |
| Observation Builder | Genera observaciones explicables |
| Recommendation Engine | Sugiere acciones no autonomas |
| Review Router | Envia a validador humano correcto |

### 10.3 Modos de procesamiento

MVP:

- Sincrono para feedback y eventos pequeños.
- Batch manual o programado para patrones.
- Heuristicas simples.

Escala:

- Event-driven.
- Workers asincronos.
- Cola de revision.
- Procesamiento batch diario.
- Feature store futuro.

## 11. Clasificacion

CLS clasifica datos y observaciones.

### 11.1 Clasificacion de privacidad

| Nivel | Uso |
|---|---|
| `PUBLIC` | Publicable |
| `INTERNAL` | Uso interno |
| `CONFIDENTIAL` | Cliente, negocio, instalacion |
| `SENSITIVE` | Salud, datos privados, alta exposicion |

### 11.2 Clasificacion de observaciones

Usar el enum ya existente en `learning_observations`:

- `PATTERN`: comportamiento repetido.
- `FAILURE`: falla o degradacion.
- `REQUEST`: necesidad expresada.
- `PREFERENCE`: preferencia del usuario/cliente.
- `RISK`: riesgo operativo, tecnico o de seguridad.
- `OPPORTUNITY`: mejora, venta, automatizacion o producto.

### 11.3 Clasificacion de evidencia

- `direct`: evento o feedback directo.
- `derived`: calculado desde datos.
- `human_reported`: reportado por persona.
- `system_detected`: detectado por heuristica.
- `ai_suggested`: sugerido por IA.
- `validated`: revisado por humano.

### 11.4 Clasificacion de calidad

Cada observacion debe tener:

- `confidence`: 0.0 a 1.0.
- `sampleSize`.
- `timeWindow`.
- `evidenceCount`.
- `reviewed`.
- `reviewedBy`.
- `reviewedAt`.

## 12. Relacion entre entidades

Modelo conceptual:

```text
Organization/Tenant
  -> Workspace
    -> Users
    -> Devices
      -> Events
      -> Incidents
    -> Automations
      -> Rule Executions
    -> Feedback
    -> Decisions
      -> Evidence
      -> Mandates
    -> Learning Observations
      -> Learning Items
      -> Recommendations
    -> Knowledge Items
    -> ML Datasets
      -> ML Features
      -> Model Registry
      -> Model Evaluations
```

Relaciones principales:

| Entidad | Relacion |
|---|---|
| `events` | fuente primaria de telemetria |
| `automation_rules` | regla tecnica que puede originar aprendizaje |
| `rule_executions` | evidencia de utilidad o fallo |
| `feedback_events` | validacion humana |
| `learning_observations` | hallazgo estructurado |
| `knowledge_items` | aprendizaje promovido a conocimiento |
| `incident_reports` | falla investigada |
| `project_evidence` | evidencia documental |
| `ml_datasets` | dataset versionado |
| `ml_features` | variables documentadas |
| `model_registry` | modelo futuro gobernado |
| `model_evaluations` | medicion antes de uso |

## 13. Aprendizajes

Un aprendizaje es una observacion validada y reutilizable.

No toda observacion es aprendizaje.

```text
Dato -> Observacion -> Aprendizaje -> Recomendacion
```

### 13.1 Tipos de aprendizaje

| Tipo | Ejemplo | Uso |
|---|---|---|
| Operational Learning | "El ESP32 pierde conexion despues de 90s sin heartbeat" | Soporte |
| Automation Learning | "Temperatura > 30 se repite 5 dias" | Sugerir regla |
| Customer Learning | "Talleres piden alertas mas que chat" | Producto/ventas |
| Product Learning | "Usuarios rechazan sugerencia X" | UX/roadmap |
| Risk Learning | "Accion sin duracion aparece seguido" | Seguridad |
| Knowledge Learning | "Runbook X resuelve fallo Y" | Soporte |

### 13.2 Estados de aprendizaje

- `candidate`: hallazgo inicial.
- `needs_review`: requiere humano.
- `validated`: aceptado.
- `rejected`: no valido.
- `superseded`: reemplazado por aprendizaje nuevo.
- `archived`: historico.

### 13.3 Promocion a conocimiento

Una observacion puede convertirse en `knowledge_items` si:

- Tiene evidencia suficiente.
- Fue revisada.
- Es reutilizable.
- No contiene datos sensibles innecesarios.
- Tiene tags y alcance.

## 14. Observaciones

Las observaciones son el centro del aprendizaje temprano.

Ejemplo:

```json
{
  "observationType": "PATTERN",
  "sourceEntityType": "device",
  "sourceEntityId": "esp32_01",
  "content": {
    "pattern": "temperature_high_repeated",
    "threshold": 30,
    "count": 12,
    "timeWindow": "7d"
  },
  "sanitizedContent": {
    "pattern": "temperature_high_repeated",
    "threshold": 30,
    "count": 12,
    "timeWindow": "7d"
  },
  "confidence": 0.72,
  "reviewed": false
}
```

Reglas:

- Toda observacion debe ser explicable.
- Toda observacion debe tener fuente.
- Toda observacion debe tener ventana temporal.
- Toda observacion debe diferenciar real vs simulado.
- Observaciones no revisadas no deben activar acciones.

## 15. Metricas

### 15.1 Metricas de datos

- Eventos capturados por dia.
- Eventos validos vs rechazados.
- Registros con `tenantId`.
- Registros con `privacyLevel`.
- Registros con `usableForAnonymizedLearning`.
- Datos sanitizados vs crudos.
- Datasets versionados.
- Datasets anonimizados.

### 15.2 Metricas de evidencia

- Observaciones con evidencia.
- Evidencias por decision.
- Evidencias validadas.
- Evidencias rechazadas.
- Incidentes con causa raiz.
- Feedback con accion tomada.

### 15.3 Metricas de aprendizaje

- Observaciones generadas.
- Observaciones revisadas.
- Observaciones validadas.
- Observaciones rechazadas.
- Aprendizajes promovidos a conocimiento.
- Tiempo promedio hasta validacion.
- Tasa de observaciones con baja confianza.

### 15.4 Metricas de recomendacion

- Recomendaciones generadas.
- Recomendaciones aceptadas.
- Recomendaciones rechazadas.
- Recomendaciones ignoradas.
- Recomendaciones convertidas en automatizacion dry-run.
- Recomendaciones que redujeron incidentes.

### 15.5 Metricas futuras de ML

- Dataset freshness.
- Feature completeness.
- Label coverage.
- Class imbalance.
- Data drift.
- Model evaluation metrics.
- Human override rate.
- False positive/false negative rate.

## 16. Recomendaciones

CLS puede recomendar, pero no ejecutar autonomamente.

### 16.1 Tipos

- Revisar evento repetido.
- Crear automatizacion en dry-run.
- Ajustar umbral.
- Revisar dispositivo con fallas.
- Pedir feedback a usuario.
- Crear knowledge item.
- Priorizar soporte.
- Mejorar onboarding.
- Proponer experimento de producto.

### 16.2 Contrato de recomendacion

```json
{
  "recommendationId": "rec_001",
  "tenantId": "tenant_001",
  "workspaceId": "workspace_001",
  "recommendationType": "AUTOMATION_DRY_RUN",
  "title": "Crear regla de temperatura alta",
  "explanation": "Se detectaron 12 eventos de temperatura > 30 C en 7 dias.",
  "evidenceRefs": ["obs_001", "evt_123", "metric_456"],
  "riskLevel": "medium",
  "confidence": 0.72,
  "status": "pending_review",
  "requiresApproval": true,
  "proposedAction": {
    "targetDomain": "Automation",
    "mode": "dry_run"
  }
}
```

### 16.3 Estados

- `draft`
- `pending_review`
- `accepted`
- `rejected`
- `converted_to_dry_run`
- `implemented`
- `expired`

### 16.4 Regla de seguridad

```text
Una recomendacion nunca ejecuta hardware.
Una recomendacion solo puede crear una intencion o mandato si Cognitaria Core la aprueba.
```

## 17. Futuro Machine Learning

ML aparece despues de tener:

- Datos suficientes.
- Datos anonimizados.
- Labels humanos.
- Datasets versionados.
- Features documentadas.
- Metricas de calidad.
- Evaluacion.
- Aprobacion humana.

### 17.1 Fases

#### Fase 0: Sin ML

Actual/MVP:

- Heuristicas.
- Conteos.
- Feedback.
- Observaciones manuales.
- Recomendaciones simples.

#### Fase 1: Analitica descriptiva

- Frecuencias.
- Tendencias.
- Umbrales.
- Cohortes.
- Segmentos.

#### Fase 2: Analitica diagnostica

- Correlaciones.
- Causas probables.
- Secuencias recurrentes.
- Falla por firmware/configuracion.

#### Fase 3: Modelos supervisados simples

- Clasificar tipo de feedback.
- Predecir riesgo de fallo.
- Recomendar configuracion por vertical.
- Predecir probabilidad de aceptar sugerencia.

#### Fase 4: Recomendadores

- Recomendaciones de automatizacion.
- Recomendaciones de soporte.
- Recomendaciones de producto.

#### Fase 5: IA asistida con guardrails

- Modelos ayudan a explicar y priorizar.
- Cognitaria Core sigue aprobando.
- Humano sigue validando alto riesgo.
- Audit Domain conserva evidencia.

### 17.2 Modelos futuros permitidos

- Clasificador de feedback.
- Clasificador de incidentes.
- Detector de anomalias de telemetria.
- Recomendador de automatizaciones.
- Prediccion de churn/adopcion.
- Priorizador de soporte.
- Buscador semantico de conocimiento.

### 17.3 Modelos no permitidos inicialmente

- Agente autonomo de actuadores.
- Perfilamiento sensible de personas.
- Diagnostico clinico.
- Toma de decisiones comerciales invasivas.
- Modelos sin dataset versionado.
- Modelos sin evaluacion humana.

## 18. Infraestructura necesaria

### 18.1 MVP local

Componentes existentes:

- MySQL.
- `event-service`.
- `device-service`.
- `automation-service`.
- `ai-gateway`.
- `LearningService` heuristico.
- `feedback_events`.
- `learning_observations`.
- `knowledge_items`.
- `ml_datasets`.
- `ml_features`.

Agregar:

- Persistencia real para feedback del Learning Lab.
- Jobs batch simples.
- Dashboard de observaciones.
- Cola de revision humana.
- Contratos de recomendacion.
- Sanitizer basico.

### 18.2 SaaS inicial

- Redis para colas ligeras/cache.
- Workers asincronos.
- Object storage para evidencia.
- OpenTelemetry.
- Data quality checks.
- Backups.
- Data catalog simple.
- Reportes por tenant.

### 18.3 Escala enterprise

- Event streaming.
- Lakehouse.
- Feature store.
- Vector database.
- Model registry real.
- ML experiment tracking.
- Data lineage.
- Privacy automation.
- Approval workflows.
- SIEM/audit export.

## 19. Componentes CLS

| Componente | Funcion |
|---|---|
| Data Capture Layer | Recibe eventos, feedback, entrevistas, incidentes |
| Data Quality Layer | Valida schema, completitud y consistencia |
| Privacy Layer | Clasifica, sanitiza y controla uso |
| Evidence Layer | Vincula observaciones con fuentes verificables |
| Observation Engine | Genera hallazgos explicables |
| Metrics Engine | Calcula indicadores |
| Learning Registry | Guarda aprendizajes y estados |
| Recommendation Engine | Produce sugerencias no autonomas |
| Human Review Console | Permite aceptar, corregir o rechazar |
| Knowledge Promotion | Convierte aprendizajes en conocimiento |
| Dataset Builder | Crea datasets versionados |
| Feature Catalog | Documenta features |
| Model Governance | Registra modelos futuros y evaluaciones |

## 20. Interaccion con Cognitaria Core

CLS no decide acciones empresariales transversales. CLS informa.

```text
CLS observa -> CLS recomienda -> Core decide -> Dominios ejecutan -> Audit registra
```

Interacciones:

- CLS recibe eventos del Event Domain.
- CLS recibe decisiones del Core.
- CLS recibe feedback del Customer/Product.
- CLS consulta Knowledge Domain.
- CLS envia recomendaciones al Core.
- Core valida politicas, riesgo y aprobacion.
- Audit Domain registra observaciones, validaciones y recomendaciones.

Flujo prohibido:

```text
CLS -> Device Domain -> ejecutar comando
```

Flujo permitido:

```text
CLS -> Recommendation -> Cognitaria Core -> Approval -> Automation/Device Domain
```

## 21. Gobierno de datos

### 21.1 Roles

| Rol | Responsabilidad |
|---|---|
| Data Owner | Define finalidad y uso permitido |
| Data Steward | Revisa calidad y clasificacion |
| Privacy Owner | Aprueba uso de datos sensibles |
| Product Owner | Valida aprendizajes de producto |
| Business Owner | Valida aprendizajes comerciales |
| Support Owner | Valida incidentes y causas |
| ML Owner | Versiona datasets y modelos futuros |
| Security Owner | Revisa riesgos y politicas |

### 21.2 Reglas

- Todo dataset tiene proposito.
- Todo dataset tiene version.
- Todo dataset tiene fuentes.
- Todo dataset tiene estado de anonimizacion.
- Toda feature tiene logica documentada.
- Toda recomendacion tiene explicacion.
- Todo aprendizaje validado tiene humano responsable.
- Todo uso de datos sensibles requiere consentimiento.

## 22. Contratos de datos recomendados

### 22.1 Learning Observation

```json
{
  "observationId": "obs_001",
  "tenantId": "tenant_001",
  "workspaceId": "workspace_001",
  "sourceEntityType": "event",
  "sourceEntityId": "evt_001",
  "observationType": "PATTERN",
  "content": {},
  "sanitizedContent": {},
  "confidence": 0.75,
  "sampleSize": 20,
  "timeWindow": "7d",
  "evidenceRefs": [],
  "privacyLevel": "INTERNAL",
  "usableForAnonymizedLearning": true,
  "reviewed": false
}
```

### 22.2 Human Feedback

```json
{
  "feedbackId": "fb_001",
  "sourceType": "AI_SUGGESTION",
  "sourceEntityType": "recommendation",
  "sourceEntityId": "rec_001",
  "rating": 4,
  "feedback": "accepted",
  "comment": "Util para crear dry-run",
  "sanitizedComment": "Util para crear dry-run",
  "actionTaken": "converted_to_dry_run"
}
```

### 22.3 Learning Item

```json
{
  "learningId": "learn_001",
  "learningType": "Automation Learning",
  "summary": "Temperatura alta repetida en workspace durante la tarde.",
  "evidenceRefs": ["obs_001", "metric_001"],
  "confidence": 0.82,
  "status": "validated",
  "validatedBy": "user_001",
  "validFrom": "2026-06-02T00:00:00Z"
}
```

## 23. Roadmap CLS

### Fase A: CLS sin IA

- Persistir feedback.
- Persistir observaciones.
- Crear metricas basicas.
- Crear dashboard de Learning Lab.
- Validacion humana.
- Recomendaciones heuristicas.

### Fase B: CLS con analitica

- Batch jobs.
- Agregados por tenant/device/eventType.
- Tendencias.
- Incidentes recurrentes.
- Recomendaciones explicables.

### Fase C: CLS con conocimiento

- Promocion a `knowledge_items`.
- Runbooks.
- Lecciones de fallas.
- Preferencias por segmento.
- Evidencia documental.

### Fase D: CLS preparado para ML

- Datasets versionados.
- Features catalogadas.
- Labels humanos.
- Data quality.
- Anonimizacion.
- Model registry en estado `planned/testing`.

### Fase E: ML controlado

- Modelos simples.
- Evaluaciones.
- Aprobacion humana.
- Despliegue solo para recomendacion o priorizacion.
- No autonomia fisica.

## 24. Decision final de arquitectura

CLS debe ser la fabrica de datos confiables para la IA futura.

No se construye para que una IA haga mas cosas. Se construye para que Cognitaria entienda mejor sus operaciones, clientes, dispositivos y decisiones.

Regla final:

```text
Primero datos confiables.
Despues evidencia.
Despues aprendizaje validado.
Despues recomendaciones.
Solo despues Machine Learning.
Nunca autonomia sin Core, politicas, aprobacion y auditoria.
```


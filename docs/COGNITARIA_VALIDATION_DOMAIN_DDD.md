# Cognitaria Validation Domain - DDD Design

Version: 1.0  
Base: Proyecto Maximo / Cognitaria  
Fecha: 2026-06-03  
Rol: Domain Driven Design Architect

## 1. Definicion

Validation Domain es el bounded context responsable de gestionar la validacion comercial de Cognitaria.

Su objetivo no es vender, facturar ni ejecutar pilotos tecnicos. Su objetivo es demostrar, con evidencia trazable, que:

- existen clientes potenciales,
- existen problemas reales,
- existen oportunidades monetizables,
- existen cartas de intencion,
- existen pilotos con criterios de exito,
- existen metricas de validacion,
- existen aprendizajes reutilizables para producto, negocio y futura IA.

Regla central:

```text
Validation Domain convierte conversaciones, pilotos y evidencias comerciales en conocimiento validado de mercado.
```

## 2. Responsabilidades

Validation Domain es responsable de:

1. Registrar clientes potenciales.
2. Gestionar entrevistas comerciales y de descubrimiento.
3. Normalizar dolores del cliente.
4. Identificar oportunidades.
5. Gestionar cartas de intencion.
6. Planear y cerrar pilotos.
7. Medir resultados de pilotos.
8. Adjuntar evidencia de validacion.
9. Emitir eventos de validacion comercial.
10. Alimentar CLS con datos sanitizados y trazables.

## 3. No responsabilidades

Validation Domain no debe:

- Gestionar autenticacion.
- Gestionar billing.
- Controlar dispositivos.
- Ejecutar automatizaciones.
- Hacer inferencias autonomas con IA.
- Guardar secretos.
- Sustituir Customer Domain.
- Sustituir Business Domain.
- Crear modelos ML.
- Publicar evidencia sensible sin aprobacion.

## 4. Lenguaje ubicuo

| Termino | Definicion |
|---|---|
| PotentialCustomer | Persona u organizacion que podria comprar o pilotear Cognitaria |
| Interview | Conversacion estructurada para descubrir problema, contexto y disposicion |
| PainPoint | Dolor normalizado, comparable y priorizable |
| Opportunity | Posibilidad comercial derivada de dolores, entrevistas o pilotos |
| LetterOfIntent | Evidencia formal de interes no vinculante o precomercial |
| Pilot | Experimento controlado con cliente, objetivo y criterios de exito |
| PilotMetric | Medicion cuantitativa o cualitativa del piloto |
| ValidationEvidence | Evidencia documental, visual, contractual o tecnica de validacion |
| ValidationObservation | Hallazgo derivado de entrevistas, pilotos, metricas o evidencia |

## 5. Agregados y entidades

## 5.1 PotentialCustomer

Tipo: Aggregate Root.

Representa un prospecto, cliente potencial, organizacion, hogar, taller, consultorio, pyme o entidad interna usada para validacion.

Mapeo actual:

- Tabla existente: `organizations`.
- Contactos: `customer_contacts`.
- Consentimientos: `data_consents`.

### Atributos

- `potentialCustomerId`
- `organizationId`
- `customerType`: `HOME`, `WORKSHOP`, `CLINIC`, `SME`, `INTERNAL`
- `name`
- `legalName`
- `taxId`
- `city`
- `region`
- `country`
- `industry`
- `segment`
- `status`: `prospect`, `contacted`, `interviewed`, `qualified`, `pilot_candidate`, `pilot`, `converted`, `rejected`, `inactive`
- `source`: `referral`, `inbound`, `outbound`, `event`, `internal`, `partner`
- `privacyLevel`
- `anonymizationKey`
- `createdAt`
- `updatedAt`
- `deletedAt`

### Reglas

- Un PotentialCustomer debe tener nombre o identificador anonimo.
- Todo PotentialCustomer debe tener clasificacion de privacidad.
- No puede pasar a `pilot_candidate` sin al menos un PainPoint o una Opportunity.
- No puede pasar a `pilot` sin consentimiento `PILOT`.
- Si `usableForAnonymizedLearning=true`, debe existir consentimiento `ANONYMIZED_LEARNING`.
- Datos personales directos no deben usarse en analitica sin sanitizacion.

### Relaciones

- Tiene muchos `Interview`.
- Tiene muchos `PainPoint`.
- Tiene muchas `Opportunity`.
- Tiene muchas `LetterOfIntent`.
- Tiene muchos `Pilot`.
- Tiene muchas `ValidationEvidence`.

## 5.2 Interview

Tipo: Entity dentro del ciclo de validacion.

Representa una entrevista estructurada con un cliente potencial o contacto.

Mapeo actual:

- Tabla existente: `customer_interviews`.

### Atributos

- `interviewId`
- `potentialCustomerId`
- `contactId`
- `segment`: `HOME`, `TALLER`, `CARE`, `BUSINESS`
- `interviewType`: `discovery`, `problem`, `solution`, `pricing`, `pilot_followup`
- `problemSummary`
- `currentWorkflow`
- `desiredOutcome`
- `willingnessToPay`
- `currency`
- `privacyConcerns`
- `rawNotes`
- `sanitizedNotes`
- `interviewer`
- `interviewDate`
- `status`: `draft`, `completed`, `reviewed`, `discarded`
- `privacyLevel`
- `usableForAnonymizedLearning`
- `createdAt`
- `updatedAt`

### Reglas

- `problemSummary` es obligatorio para completar una entrevista.
- `segment` es obligatorio.
- `rawNotes` puede existir, pero `sanitizedNotes` es obligatorio para aprendizaje.
- Una entrevista no puede alimentar CLS si no esta `completed` o `reviewed`.
- Una entrevista con datos sensibles debe marcarse `SENSITIVE`.
- Si se registra disposicion de pago, debe indicarse moneda.

### Relaciones

- Pertenece a un `PotentialCustomer`.
- Puede producir varios `PainPoint`.
- Puede producir varias `Opportunity`.
- Puede adjuntar `ValidationEvidence`.
- Puede generar `ValidationObservation`.

## 5.3 PainPoint

Tipo: Entity.

Representa un dolor del cliente, normalizado para comparacion y priorizacion.

Mapeo actual:

- Tabla existente: `pain_points`.

### Atributos

- `painPointId`
- `potentialCustomerId`
- `interviewId`
- `category`
- `description`
- `sanitizedDescription`
- `severity`: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`
- `frequency`: `RARE`, `OCCASIONAL`, `FREQUENT`, `DAILY`
- `impactArea`: `cost`, `time`, `risk`, `quality`, `safety`, `comfort`, `revenue`, `compliance`
- `currentWorkaround`
- `monetizable`
- `evidenceStrength`: `weak`, `moderate`, `strong`
- `privacyLevel`
- `usableForAnonymizedLearning`
- `createdAt`
- `updatedAt`

### Reglas

- Todo PainPoint debe venir de una fuente: entrevista, piloto, soporte o evidencia.
- `description` no debe alimentar aprendizaje si no existe `sanitizedDescription`.
- `CRITICAL` requiere evidencia o revision humana.
- `monetizable=true` requiere al menos una razon documentada.
- Un PainPoint no debe convertirse en Opportunity si no hay severidad y frecuencia.

### Relaciones

- Pertenece a `PotentialCustomer`.
- Puede originarse en `Interview`.
- Puede alimentar `Opportunity`.
- Puede alimentar `Pilot`.
- Puede generar `learning_observations` tipo `REQUEST`, `RISK` u `OPPORTUNITY`.

## 5.4 Opportunity

Tipo: Aggregate Root secundario.

Representa una oportunidad comercial concreta derivada de dolor, entrevista, carta de intencion o piloto.

Mapeo actual:

- No existe tabla dedicada.
- Puede mapearse temporalmente en `knowledge_items` o `learning_observations`.
- Recomendacion futura: tabla `validation_opportunities`.

### Atributos

- `opportunityId`
- `potentialCustomerId`
- `title`
- `description`
- `sourceType`: `interview`, `pain_point`, `pilot`, `letter_of_intent`, `support`, `manual`
- `sourceId`
- `vertical`: `HOME`, `TALLER`, `CARE`, `BUSINESS`
- `problemCategory`
- `proposedValue`
- `estimatedValue`
- `currency`
- `probability`: 0.0 a 1.0
- `stage`: `identified`, `qualified`, `validated`, `pilot_proposed`, `pilot_active`, `won`, `lost`, `archived`
- `priority`: `low`, `medium`, `high`, `strategic`
- `evidenceScore`: 0.0 a 1.0
- `nextAction`
- `ownerUserId`
- `privacyLevel`
- `usableForAnonymizedLearning`
- `createdAt`
- `updatedAt`

### Reglas

- Una Opportunity debe tener al menos una fuente.
- No puede pasar a `validated` sin evidencia.
- No puede pasar a `pilot_proposed` sin PotentialCustomer calificado.
- `estimatedValue` requiere moneda.
- `probability` debe estar entre 0 y 1.
- Si se marca `strategic`, debe justificar impacto.

### Relaciones

- Pertenece a `PotentialCustomer`.
- Puede derivarse de uno o varios `PainPoint`.
- Puede estar soportada por `LetterOfIntent`.
- Puede originar `Pilot`.
- Puede generar `ValidationObservation` tipo `OPPORTUNITY`.

## 5.5 LetterOfIntent

Tipo: Entity.

Representa una carta de intencion, acuerdo preliminar, declaracion de interes o evidencia formal de posible compra/piloto.

Mapeo actual:

- Tabla existente: `project_evidence` con `evidenceType = LETTER_OF_INTENT`.
- Recomendacion futura: tabla `letters_of_intent` con metadata de negocio y relacion a evidencia.

### Atributos

- `letterOfIntentId`
- `potentialCustomerId`
- `opportunityId`
- `title`
- `intentType`: `pilot`, `purchase_interest`, `partnership`, `deployment_interest`, `funding_support`
- `status`: `draft`, `sent`, `signed`, `validated`, `expired`, `revoked`, `rejected`
- `signedBy`
- `signedAt`
- `expiresAt`
- `estimatedValue`
- `currency`
- `scope`
- `conditions`
- `evidenceId`
- `uri`
- `checksum`
- `privacyLevel`
- `createdAt`
- `updatedAt`

### Reglas

- Una carta firmada debe tener evidencia documental.
- Una carta vencida no puede soportar una Opportunity activa sin revision.
- `signed` requiere `signedBy` y `signedAt`.
- No se debe exponer publicamente sin aprobacion.
- Si contiene datos personales o comerciales, debe ser `CONFIDENTIAL`.
- El archivo asociado debe tener checksum si se usara como evidencia formal.

### Relaciones

- Pertenece a `PotentialCustomer`.
- Puede soportar `Opportunity`.
- Puede habilitar `Pilot`.
- Debe tener `ValidationEvidence`.

## 5.6 Pilot

Tipo: Aggregate Root.

Representa un experimento comercial/operativo con objetivo, alcance y criterios de exito.

Mapeo actual:

- Tabla existente: `pilot_projects`.

### Atributos

- `pilotId`
- `potentialCustomerId`
- `opportunityId`
- `vertical`: `HOME`, `TALLER`, `CARE`, `BUSINESS`
- `objective`
- `hypothesis`
- `successCriteria`
- `installedDeviceId`
- `localServerType`
- `status`: `planned`, `active`, `completed`, `paused`, `cancelled`, `failed`
- `startDate`
- `endDate`
- `resultSummary`
- `learningSummary`
- `privacyLevel`
- `usableForAnonymizedLearning`
- `createdAt`
- `updatedAt`

### Reglas

- No se puede crear Pilot sin `PotentialCustomer`.
- No se puede iniciar Pilot sin consentimiento `PILOT`.
- `successCriteria` es obligatorio.
- `installedDeviceId` debe existir si el piloto incluye hardware.
- Un Pilot activo debe tener fecha de inicio.
- Un Pilot completado debe tener resultado y metricas.
- Un Pilot cancelado debe tener razon.
- Un Pilot usable para aprendizaje anonimo requiere consentimiento.

### Relaciones

- Pertenece a `PotentialCustomer`.
- Puede originarse desde `Opportunity`.
- Puede estar respaldado por `LetterOfIntent`.
- Tiene muchos `PilotMetric`.
- Tiene muchas `ValidationEvidence`.
- Puede generar `PainPoint`, `Opportunity` y `ValidationObservation`.

## 5.7 PilotMetric

Tipo: Entity.

Representa una medicion de avance, exito, adopcion, impacto o friccion de un piloto.

Mapeo actual:

- Tabla existente: `pilot_metrics`.

### Atributos

- `pilotMetricId`
- `pilotId`
- `metricName`
- `metricValue`
- `metricUnit`
- `metricType`: `usage`, `reliability`, `business`, `satisfaction`, `support`, `technical`
- `baselineValue`
- `targetValue`
- `direction`: `increase_is_good`, `decrease_is_good`, `target_range`
- `evidence`
- `measuredAt`
- `privacyLevel`
- `createdAt`
- `updatedAt`

### Reglas

- Una metrica debe pertenecer a un Pilot.
- `metricName` es obligatorio.
- Si existe `targetValue`, debe existir criterio de exito relacionado.
- Si la metrica identifica al cliente, debe ser `CONFIDENTIAL`.
- Una metrica usada para aprendizaje debe tener evidencia o metodo de medicion.

### Relaciones

- Pertenece a `Pilot`.
- Puede soportar `Opportunity`.
- Puede alimentar `ValidationObservation`.
- Puede alimentar features futuras.

## 5.8 ValidationEvidence

Tipo: Entity transversal.

Representa evidencia de validacion comercial, tecnica o documental.

Mapeo actual:

- Tabla existente: `project_evidence`.

### Atributos

- `validationEvidenceId`
- `evidenceType`: `PHOTO`, `VIDEO`, `QUOTE`, `DOCUMENT`, `DEMO_LOG`, `ARCHITECTURE`, `CONTRACT`, `LETTER_OF_INTENT`
- `title`
- `description`
- `relatedEntityType`
- `relatedEntityId`
- `uri`
- `checksum`
- `status`: `draft`, `validated`, `submitted`, `archived`
- `evidenceStrength`: `weak`, `moderate`, `strong`
- `validatedByUserId`
- `validatedAt`
- `privacyLevel`
- `createdAt`
- `updatedAt`

### Reglas

- Toda evidencia debe relacionarse con una entidad o justificar por que es general.
- `uri` no debe contener secretos.
- Evidencia formal debe tener checksum.
- Evidencia `submitted` debe estar previamente `validated`.
- Fotos, contratos y cartas de intencion deben ser `CONFIDENTIAL` salvo aprobacion.
- Evidencia `SENSITIVE` no debe usarse para aprendizaje anonimo sin sanitizacion.

### Relaciones

- Puede pertenecer a `Interview`, `PainPoint`, `Opportunity`, `LetterOfIntent`, `Pilot` o `PilotMetric`.
- Puede alimentar `Audit Domain`.
- Puede alimentar `Knowledge Domain`.
- Puede alimentar `CLS` solo si cumple privacidad.

## 6. Relaciones del dominio

```text
PotentialCustomer
  -> Interview
      -> PainPoint
      -> Opportunity
      -> ValidationEvidence
  -> PainPoint
      -> Opportunity
  -> Opportunity
      -> LetterOfIntent
      -> Pilot
      -> ValidationEvidence
  -> LetterOfIntent
      -> ValidationEvidence
  -> Pilot
      -> PilotMetric
      -> ValidationEvidence
      -> ValidationObservation
```

Relaciones externas:

```text
Validation Domain
  -> Customer Domain: identidad, contactos, consentimiento
  -> Business Domain: priorizacion, valor, estrategia comercial
  -> Device Domain: dispositivo instalado en piloto
  -> Event Domain: eventos generados durante piloto
  -> Audit Domain: cambios, evidencia formal, aprobaciones
  -> Knowledge Domain: aprendizajes validados
  -> CLS: observaciones, metricas, oportunidades anonimizadas
```

## 7. Reglas de negocio del dominio

1. Ningun piloto se inicia sin cliente potencial y consentimiento.
2. Ninguna entrevista alimenta aprendizaje si no tiene notas sanitizadas.
3. Ningun dolor critico se marca como validado sin evidencia o revision humana.
4. Ninguna oportunidad se considera validada sin evidencia.
5. Ninguna carta de intencion firmada existe sin evidencia documental.
6. Ningun piloto completado existe sin resultado y al menos una metrica.
7. Ninguna evidencia formal se publica sin validacion.
8. Ningun dato sensible se usa para aprendizaje anonimo sin consentimiento y sanitizacion.
9. Todo cambio de estado relevante emite evento de dominio.
10. Toda entidad comercial debe conservar trazabilidad y soft delete.

## 8. Politicas

### 8.1 Politica de consentimiento

```text
Si se crea Pilot
  entonces debe existir consentimiento PILOT.

Si una entidad marca usableForAnonymizedLearning=true
  entonces debe existir consentimiento ANONYMIZED_LEARNING.

Si se procesan datos con IA futura
  entonces debe existir consentimiento AI_PROCESSING.
```

### 8.2 Politica de evidencia

```text
Opportunity.validated requiere evidencia validated.
LetterOfIntent.signed requiere ValidationEvidence tipo LETTER_OF_INTENT.
Pilot.completed requiere PilotMetric y resultSummary.
```

### 8.3 Politica de privacidad

```text
rawNotes, cartas, contratos, fotos de instalaciones y datos de contacto son CONFIDENTIAL por defecto.
sanitizedNotes y sanitizedDescription son las fuentes aptas para aprendizaje.
SENSITIVE requiere minimizacion, consentimiento y auditoria.
```

### 8.4 Politica de aprendizaje

```text
Validation Domain puede alimentar CLS con observaciones y metricas.
CLS no debe consumir payload crudo si existe version sanitizada.
Oportunidades y dolores deben agregarse por segmento antes de ML futuro.
```

## 9. APIs

Base path sugerido:

```text
/api/v1/validation
```

### 9.1 Potential Customers

```text
POST   /api/v1/validation/potential-customers
GET    /api/v1/validation/potential-customers
GET    /api/v1/validation/potential-customers/{id}
PATCH  /api/v1/validation/potential-customers/{id}
POST   /api/v1/validation/potential-customers/{id}/qualify
POST   /api/v1/validation/potential-customers/{id}/reject
```

### 9.2 Interviews

```text
POST   /api/v1/validation/interviews
GET    /api/v1/validation/interviews
GET    /api/v1/validation/interviews/{id}
PATCH  /api/v1/validation/interviews/{id}
POST   /api/v1/validation/interviews/{id}/complete
POST   /api/v1/validation/interviews/{id}/review
POST   /api/v1/validation/interviews/{id}/pain-points
```

### 9.3 Pain Points

```text
POST   /api/v1/validation/pain-points
GET    /api/v1/validation/pain-points
GET    /api/v1/validation/pain-points/{id}
PATCH  /api/v1/validation/pain-points/{id}
POST   /api/v1/validation/pain-points/{id}/validate
POST   /api/v1/validation/pain-points/{id}/convert-to-opportunity
```

### 9.4 Opportunities

```text
POST   /api/v1/validation/opportunities
GET    /api/v1/validation/opportunities
GET    /api/v1/validation/opportunities/{id}
PATCH  /api/v1/validation/opportunities/{id}
POST   /api/v1/validation/opportunities/{id}/validate
POST   /api/v1/validation/opportunities/{id}/archive
POST   /api/v1/validation/opportunities/{id}/propose-pilot
```

### 9.5 Letters of Intent

```text
POST   /api/v1/validation/letters-of-intent
GET    /api/v1/validation/letters-of-intent
GET    /api/v1/validation/letters-of-intent/{id}
PATCH  /api/v1/validation/letters-of-intent/{id}
POST   /api/v1/validation/letters-of-intent/{id}/mark-sent
POST   /api/v1/validation/letters-of-intent/{id}/mark-signed
POST   /api/v1/validation/letters-of-intent/{id}/expire
```

### 9.6 Pilots

```text
POST   /api/v1/validation/pilots
GET    /api/v1/validation/pilots
GET    /api/v1/validation/pilots/{id}
PATCH  /api/v1/validation/pilots/{id}
POST   /api/v1/validation/pilots/{id}/start
POST   /api/v1/validation/pilots/{id}/pause
POST   /api/v1/validation/pilots/{id}/complete
POST   /api/v1/validation/pilots/{id}/cancel
POST   /api/v1/validation/pilots/{id}/metrics
```

### 9.7 Pilot Metrics

```text
POST   /api/v1/validation/pilot-metrics
GET    /api/v1/validation/pilot-metrics
GET    /api/v1/validation/pilot-metrics/{id}
PATCH  /api/v1/validation/pilot-metrics/{id}
```

### 9.8 Validation Evidence

```text
POST   /api/v1/validation/evidence
GET    /api/v1/validation/evidence
GET    /api/v1/validation/evidence/{id}
PATCH  /api/v1/validation/evidence/{id}
POST   /api/v1/validation/evidence/{id}/validate
POST   /api/v1/validation/evidence/{id}/archive
```

### 9.9 Read Models

```text
GET /api/v1/validation/metrics/summary
GET /api/v1/validation/metrics/funnel
GET /api/v1/validation/metrics/opportunities
GET /api/v1/validation/metrics/pilots
GET /api/v1/validation/learning-feed
```

## 10. Eventos de dominio

### PotentialCustomer

- `validation.potential_customer.created`
- `validation.potential_customer.contacted`
- `validation.potential_customer.qualified`
- `validation.potential_customer.rejected`
- `validation.potential_customer.converted`

### Interview

- `validation.interview.created`
- `validation.interview.completed`
- `validation.interview.reviewed`
- `validation.interview.discarded`

### PainPoint

- `validation.pain_point.created`
- `validation.pain_point.validated`
- `validation.pain_point.rejected`
- `validation.pain_point.converted_to_opportunity`

### Opportunity

- `validation.opportunity.identified`
- `validation.opportunity.qualified`
- `validation.opportunity.validated`
- `validation.opportunity.pilot_proposed`
- `validation.opportunity.won`
- `validation.opportunity.lost`
- `validation.opportunity.archived`

### LetterOfIntent

- `validation.letter_of_intent.created`
- `validation.letter_of_intent.sent`
- `validation.letter_of_intent.signed`
- `validation.letter_of_intent.validated`
- `validation.letter_of_intent.expired`
- `validation.letter_of_intent.revoked`

### Pilot

- `validation.pilot.created`
- `validation.pilot.started`
- `validation.pilot.paused`
- `validation.pilot.completed`
- `validation.pilot.cancelled`
- `validation.pilot.failed`

### PilotMetric

- `validation.pilot_metric.recorded`
- `validation.pilot_metric.updated`
- `validation.pilot_metric.target_met`
- `validation.pilot_metric.target_missed`

### ValidationEvidence

- `validation.evidence.attached`
- `validation.evidence.validated`
- `validation.evidence.submitted`
- `validation.evidence.archived`

## 11. Payload base de evento

```json
{
  "eventId": "evt_...",
  "eventType": "validation.opportunity.validated",
  "schemaVersion": "1.0",
  "occurredAt": "2026-06-03T12:00:00Z",
  "tenantId": "tenant_001",
  "aggregateType": "Opportunity",
  "aggregateId": "opp_001",
  "actorUserId": "user_001",
  "payload": {
    "potentialCustomerId": "pc_001",
    "evidenceScore": 0.84,
    "stage": "validated"
  },
  "metadata": {
    "source": "validation-domain",
    "traceId": "trace_..."
  }
}
```

## 12. Read models y metricas

### Funnel de validacion

- Clientes potenciales creados.
- Clientes contactados.
- Entrevistas completadas.
- Dolores identificados.
- Oportunidades calificadas.
- Cartas de intencion firmadas.
- Pilotos iniciados.
- Pilotos completados.
- Oportunidades ganadas/perdidas.

### Calidad de validacion

- PainPoints con evidencia.
- Opportunities con evidencia.
- Pilots con metricas.
- Interviews con notas sanitizadas.
- Evidencias validadas.
- Consentimientos completos.

### Aprendizaje comercial

- Dolor por segmento.
- Severidad promedio por categoria.
- Frecuencia de dolores.
- Oportunidades monetizables.
- Pilotos exitosos por vertical.
- Disposicion de pago promedio.
- Objeciones recurrentes.

## 13. Como alimenta el sistema de aprendizaje futuro

Validation Domain alimenta CLS con datos de mercado y evidencia comercial, no con datos crudos sin gobierno.

Flujo:

```text
Interview completed
  -> PainPoint created
  -> Opportunity identified
  -> Evidence attached
  -> Pilot started/completed
  -> PilotMetric recorded
  -> ValidationObservation generated
  -> CLS stores learning_observation
  -> Human validates observation
  -> Knowledge item or dataset feature candidate
```

### 13.1 Datos que aporta a CLS

| Fuente Validation | Uso en CLS |
|---|---|
| PotentialCustomer | Segmentacion anonima |
| Interview.sanitizedNotes | Necesidades y objeciones |
| PainPoint.sanitizedDescription | Taxonomia de dolores |
| Opportunity | Senales de mercado |
| LetterOfIntent | Evidencia de intencion |
| Pilot | Experimentos controlados |
| PilotMetric | Resultado medible |
| ValidationEvidence | Soporte trazable |

### 13.2 Observaciones generadas

- `REQUEST`: necesidad expresada por segmento.
- `PREFERENCE`: preferencia de canal, flujo o funcion.
- `OPPORTUNITY`: oportunidad monetizable.
- `RISK`: preocupacion de privacidad, seguridad o adopcion.
- `PATTERN`: dolor repetido en multiples entrevistas.
- `FAILURE`: piloto fallido o metrica no alcanzada.

### 13.3 Features futuras

Ejemplos de features para ML futuro:

- `interview_count_by_segment`
- `pain_point_frequency_by_category`
- `avg_pain_severity_by_vertical`
- `has_letter_of_intent`
- `pilot_success_rate_by_vertical`
- `validated_evidence_count`
- `willingness_to_pay_bucket`
- `opportunity_stage_duration_days`
- `pilot_metric_target_met_ratio`
- `privacy_concern_present`

### 13.4 Reglas para aprendizaje

- Usar `sanitizedNotes`, no `rawNotes`.
- Usar `sanitizedDescription`, no `description`, para datasets.
- Usar datos agregados por segmento antes de modelos.
- No usar datos de contacto personales como features.
- No usar cartas de intencion como texto de entrenamiento sin sanitizacion.
- Todo aprendizaje debe conservar evidencia y fuente.
- Toda observacion debe ser revisable por humano.

## 14. Mapeo a infraestructura actual

| Entidad DDD | Tabla actual | Estado |
|---|---|---|
| PotentialCustomer | `organizations` | Existente |
| Contact | `customer_contacts` | Existente |
| Consent | `data_consents` | Existente |
| Interview | `customer_interviews` | Existente |
| PainPoint | `pain_points` | Existente |
| Opportunity | Requiere `validation_opportunities` futuro | Pendiente |
| LetterOfIntent | `project_evidence` como `LETTER_OF_INTENT`; tabla futura recomendada | Parcial |
| Pilot | `pilot_projects` | Existente |
| PilotMetric | `pilot_metrics` | Existente |
| ValidationEvidence | `project_evidence` | Existente |
| ValidationObservation | `learning_observations` | Existente |

## 15. Implementacion recomendada por etapas

### Etapa 1: MVP documental y datos existentes

- Usar `organizations` como PotentialCustomer.
- Usar `customer_interviews`, `pain_points`, `pilot_projects`, `pilot_metrics`, `project_evidence`.
- Registrar cartas de intencion como `project_evidence.LETTER_OF_INTENT`.
- Crear endpoints CRUD bajo `/api/v1/validation`.
- Exponer metricas agregadas.

### Etapa 2: Oportunidades y cartas como entidades propias

- Crear `validation_opportunities`.
- Crear `letters_of_intent`.
- Relacionar Opportunity con PainPoint, Pilot y Evidence.
- Agregar eventos de dominio.

### Etapa 3: Feed hacia CLS

- Generar `learning_observations` desde entrevistas revisadas, pain points, oportunidades y pilotos.
- Crear dashboard de observaciones.
- Validar observaciones humanas.

### Etapa 4: Preparacion ML

- Crear features comerciales anonimizadas.
- Versionar datasets.
- Medir calidad de labels.
- No entrenar modelos hasta tener volumen y consentimiento suficiente.

## 16. Decision de arquitectura

Validation Domain es el dominio que convierte evidencia comercial en aprendizaje empresarial.

No es Customer Domain, porque no solo conoce clientes.
No es Business Domain, porque no define estrategia completa.
No es CLS, porque no aprende por si mismo.

Su posicion correcta es:

```text
Validation Domain captura evidencia de mercado.
Cognitaria Core usa esa evidencia para decisiones empresariales.
CLS transforma datos sanitizados en observaciones y aprendizajes.
Knowledge Domain conserva aprendizajes validados.
```


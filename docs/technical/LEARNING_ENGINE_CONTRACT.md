# LEARNING ENGINE CONTRACT

**Fecha de corte:** 2026-06-13  
**Prioridad:** P2  
**Estado:** PARCIAL; código dentro de `cognitaria-core-service`, no desplegado en Compose

## 1. Propósito y límite

El Learning Engine transforma evidencia operacional y comercial en conocimiento revisable:

```text
evento -> observación -> patrón -> insight -> recomendación -> validación humana
```

No ejecuta acciones, no modifica dispositivos, no crea automatizaciones activas y no sustituye decisiones humanas. Una recomendación aprobada puede alimentar una decisión o un comando explícito posterior.

## 2. Fuente canónica

La fuente canónica temporal definida por la arquitectura es el módulo learning de Core y las tablas `cle_*`:

- `cle_learning_observations`
- `cle_learning_sources`
- `cle_feedback_entries`
- `cle_pattern_candidates`
- `cle_insights`
- `cle_recommendation_candidates`
- `cle_decision_records`
- `cle_dataset_records`, `cle_feature_records`, `cle_model_experiments` para fases avanzadas

Duplicaciones:

- `learning_observations`, `ml_*` y `model_*` del esquema business.
- `core_learning_observations`, `core_insights`, `core_decision_records`.
- `ai_memory_long_term`, `ai_decisions`.
- Learning heurístico dentro de `ai-gateway`.

No migrar ni archivar tablas hasta aprobar un ADR. No crear nuevas tablas de learning para el MVP.

## 3. Learning Observation API

**Nombre:** Learning Observation  
**Prioridad:** P2  
**Estado:** PARCIAL, endpoint existente en Core no desplegado  
**Responsable:** módulo learning de Core  
**Consumidores:** event adapter, pilot validation, analistas  
**Endpoint:** `POST /api/v1/learning/observations`  
**Método:** POST  
**Headers:** `Content-Type`, futuro `Authorization`, `X-Correlation-Id`

```json
{
  "sourceType": "EVENT",
  "sourceId": "evt_1715000000_ab12cd34",
  "category": "DEVICE_USAGE",
  "title": "Solicitud de atención observada",
  "description": "El botón físico fue activado durante operación.",
  "confidenceLevel": "HIGH",
  "impactLevel": "MEDIUM",
  "originService": "event-service"
}
```

**Respuesta:** `201` con id, estado, fechas y trazabilidad.  
**Validaciones:** fuente existente o verificable; longitudes del DTO; enums válidos; deduplicación futura por fuente/categoría; no copiar payload sensible completo.  
**Errores:** 400, 401, 403, 404 fuente, 409 duplicado, 422 evidencia insuficiente.  
**Tabla:** `cle_learning_observations`; conservar como candidata.  
**Riesgos:** observaciones sin evidencia, duplicación y Core fuera del runtime.  
**Fase:** 4.

Endpoints relacionados existentes:

- `GET /api/v1/learning/observations`
- `GET /api/v1/learning/observations/{id}`
- `PATCH /api/v1/learning/observations/{id}/validate`

La validación recibe:

```json
{
  "validatedBy": "usr_admin_01"
}
```

En el contrato final `validatedBy` se deriva del JWT y no del body.

## 4. Feedback API

**Nombre:** Feedback Entry  
**Prioridad:** P2  
**Estado:** PARCIAL  
**Endpoint:** `POST /api/v1/learning/feedback`  
**Consumidores:** pilotos, soporte, Client Mode controlado

```json
{
  "customerId": 1,
  "pilotId": 1,
  "source": "PILOT_INTERVIEW",
  "message": "La señal del dispositivo fue clara.",
  "sentiment": "POSITIVE",
  "category": "USABILITY",
  "intensity": 4,
  "originService": "validation"
}
```

**Respuesta:** 201 `FeedbackResponse`; listado con `GET /api/v1/learning/feedback`.  
**Validaciones:** cliente/piloto existentes cuando se informan; intensidad 1-5; finalidad y consentimiento; sanitización; identidad del autor fuera del texto.  
**Códigos:** 201, 400, 401, 403, 404, 409.  
**Tabla:** `cle_feedback_entries`; `feedback_events` es duplicada y requiere migración/archivo.  
**Riesgos:** datos personales y sentimiento inferido sin fundamento.  
**Fase:** 4.

## 5. Pattern Candidate API

**Nombre:** Pattern Candidate  
**Prioridad:** P2  
**Estado:** PARCIAL  
**Endpoint actual:** `POST /api/v1/learning/patterns/detect`  
**Método:** POST

```json
{
  "deviceId": "esp32_01",
  "eventType": "user.attention_started",
  "threshold": 5
}
```

**Respuesta ejemplo:**

```json
{
  "id": 12,
  "patternType": "EVENT_FREQUENCY",
  "description": "Cinco o más eventos en la ventana evaluada",
  "evidenceCount": 8,
  "confidenceScore": 0.78,
  "firstDetectedAt": "2026-06-13T10:00:00Z",
  "lastDetectedAt": "2026-06-13T15:00:00Z",
  "status": "CANDIDATE"
}
```

**Validaciones:** threshold 2-10000; eventos consultados desde `event-service` o réplica/proyección autorizada; ventana temporal explícita en contrato objetivo; algoritmo/version identificables.

**Códigos:** 200/201, 400, 404, 422, 503.  
**Tabla:** `cle_pattern_candidates`.  
**Riesgos:** el endpoint actual no recibe ventana, tenant ni versión de detector; patrón no equivale a causalidad.  
**Fase:** 4.

## 6. Insight API

**Nombre:** Insight  
**Prioridad:** P2  
**Estado:** PARCIAL  
**Endpoint:** `POST /api/v1/learning/insights`

```json
{
  "title": "Mayor demanda en horario de apertura",
  "description": "La frecuencia de solicitudes aumenta al inicio de la jornada.",
  "evidence": "pattern:12; events:8",
  "confidenceLevel": "MEDIUM",
  "relatedDomain": "OPERATIONS",
  "sourceType": "PATTERN",
  "sourceId": "12",
  "originService": "learning-engine"
}
```

**Respuesta:** 201; listado `GET /api/v1/learning/insights`.  
**Validaciones:** evidencia trazable; fuente existente; confianza explícita; descripción separada de hechos.  
**Códigos:** 201, 400, 404, 409, 422.  
**Tabla:** `cle_insights`; `core_insights` es duplicada.  
**Riesgos:** evidencia en string no estructurado, inferencias no reproducibles.  
**Fase:** 4.

## 7. Recommendation API

**Nombre:** Recommendation Candidate  
**Prioridad:** P2  
**Estado:** PARCIAL  
**Endpoint:** `POST /api/v1/learning/recommendations`

```json
{
  "title": "Reforzar atención en apertura",
  "description": "Evaluar una persona adicional durante los primeros 30 minutos.",
  "recommendationType": "OPERATIONAL_REVIEW",
  "reason": "Patrón de solicitudes concentradas.",
  "evidence": "insight:31",
  "riskLevel": "LOW",
  "sourceType": "INSIGHT",
  "sourceId": "31",
  "originService": "learning-engine"
}
```

**Respuesta:** 201 con `requiresHumanApproval:true` y estado candidato.  
**Revisión:**

- `PATCH /api/v1/learning/recommendations/{id}/approve`
- `PATCH /api/v1/learning/recommendations/{id}/reject`

```json
{
  "reviewedBy": "usr_admin_01"
}
```

El contrato final deriva `reviewedBy` del JWT.

**Validaciones:** evidencia e insight existentes; riesgo; recomendación no ejecutable directamente; transición de estado válida; revisión humana obligatoria.

**Códigos:** 201/200, 400, 401, 403, 404, 409, 422.  
**Tabla:** `cle_recommendation_candidates`.  
**Riesgo crítico:** confundir aprobación con ejecución automática.  
**Fase:** 4.

## 8. Decision API

**Nombre:** Decision Record  
**Prioridad:** P2  
**Estado:** PARCIAL  
**Endpoint:** `POST /api/v1/learning/decisions`

```json
{
  "decision": "Realizar prueba operativa durante dos semanas.",
  "reason": "Validar la recomendación antes de escalar.",
  "evidence": "recommendation:44",
  "expectedImpact": "Reducir tiempo de respuesta.",
  "result": null,
  "sourceType": "RECOMMENDATION",
  "sourceId": "44",
  "originService": "admin-review"
}
```

**Tabla:** `cle_decision_records`.  
**Regla:** registrar quién, cuándo, evidencia, resultado posterior y vínculo con recomendación.  
**Fase:** 4.

## 9. AI Context Contract

**Nombre:** Governed AI Context  
**Prioridad:** P2  
**Estado:** FALTANTE como contrato gobernado; endpoints actuales leen `context/` desactualizado  
**Responsable:** Knowledge Domain con consumo de `ai-gateway`

Contrato objetivo por documento:

```json
{
  "documentId": "ctx_architecture_001",
  "version": 3,
  "title": "Arquitectura conectada",
  "classification": "INTERNAL",
  "effectiveAt": "2026-06-13T00:00:00Z",
  "expiresAt": null,
  "owner": "CTO",
  "contentHash": "sha256:...",
  "sourceUri": "docs/architecture/CONNECTED_SYSTEM_ARCHITECTURE.md"
}
```

No actualizar `context/` en esta fase. Antes se requiere versionamiento, propietario, clasificación y política de sincronización.

## 10. Ingesta desde eventos y pilotos

El Learning Engine no debe leer tablas ajenas directamente como primera opción.

**MVP P2 recomendado:**

- job controlado o endpoint interno;
- cursor durable por `eventId`/`pilotMetricId`;
- observaciones idempotentes;
- referencia a evidencia, no copia indiscriminada;
- registro de origen y versión del transformador.

**Futuro P3:** outbox/event bus cuando volumen y desacoplamiento lo justifiquen.

## 11. Seguridad, privacidad y gobierno

- JWT y roles para lectura/revisión.
- Identidad derivada del backend.
- Aislamiento por organización.
- Minimización y pseudonimización.
- Retención definida por tipo de aprendizaje.
- Explicabilidad: fuente, evidencia, algoritmo y versión.
- Revisión humana obligatoria.
- Derecho a corregir/eliminar datos personales reflejado en propagación y lineage.
- No usar feedback de clientes para entrenamiento sin base legal y finalidad documentada.

## 12. Estados y políticas

Estados mínimos sugeridos:

- Observación/patrón/insight: `CANDIDATE`, `VALIDATED`, `REJECTED`, `ARCHIVED`.
- Recomendación: `PENDING_REVIEW`, `APPROVED`, `REJECTED`, `ARCHIVED`.
- Experimento/modelo futuro: nunca `PRODUCTION` sin aprobación, evaluación y rollback.

Políticas:

1. Evidencia antes de insight.
2. Insight antes de recomendación.
3. Revisión humana antes de aprobación.
4. Aprobación no implica ejecución.
5. Toda transformación conserva lineage.
6. Los modelos se introducen progresivamente después de reglas y análisis verificables.

## 13. Riesgos y fase

| Riesgo | Tratamiento |
|---|---|
| Core no está desplegado | No declarar API disponible |
| Modelos de tablas duplicados | ADR y migración posterior |
| Recomendación ejecutada automáticamente | Prohibición contractual |
| Contexto desactualizado | Gobierno antes de consumo |
| Datos personales en feedback | Consentimiento, minimización y acceso |
| Patrones sin ventana/algoritmo versionado | Extender contrato antes de producción |
| Acoplamiento directo a MySQL | Consumir APIs/proyecciones |

**Fase recomendada:** 4, después de P0, identidad y validación comercial P1.

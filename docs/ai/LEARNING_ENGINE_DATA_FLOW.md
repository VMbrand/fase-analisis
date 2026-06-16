# Learning Engine Data Flow — Cognitaria / Maximo Core

**Fecha de corte:** 2026-06-14  
**Estado:** diseño futuro; no implementado

## 1. Propósito

Definir el flujo gobernado que transforma fuentes reales en aprendizaje revisable. El flujo preserva ownership, procedencia, privacidad y evidencia, y separa claramente una recomendación candidata de una acción ejecutada.

## 2. Flujo general

```text
dato real en servicio owner
  -> evento o registro normalizado
  -> validación de identidad, tenant, consentimiento y calidad
  -> LearningSource
  -> LearningObservation
  -> revisión humana
  -> PatternCandidate
  -> validación de evidencia
  -> Insight
  -> RecommendationCandidate
  -> revisión y aprobación humana
  -> DecisionRecord
  -> acción explícita en servicio owner
  -> resultado medido
  -> retroalimentación
```

### Separación de responsabilidades

- El servicio owner conserva el dato original.
- La normalización no debe cambiar el significado del dato.
- `LearningSource` registra procedencia y políticas.
- `LearningObservation` representa una señal, no un payload crudo.
- `PatternCandidate` es una hipótesis.
- `Insight` exige evidencia validada.
- `RecommendationCandidate` nunca contiene capacidad de ejecución.
- `DecisionRecord` registra una decisión humana.
- La acción se ejecuta fuera del Learning Engine y con autorización propia.
- El resultado regresa como nueva fuente; no se asume éxito.

## 3. Tipos de entrada

| Entrada | Ejemplo | Gate mínimo | Disponibilidad actual para learning |
|---|---|---|---|
| Evento IoT | `user.attention_started` | Dispositivo válido, timestamp, eventId e idempotencia | Parcial |
| Heartbeat | `device.heartbeat` | Persistencia durable, secuencia y ventana | No apto como histórico |
| Feedback | Valoración de piloto o chat | Identidad, finalidad, consentimiento y canal | Duplicado/no canónico |
| Piloto | Estado, fechas y resultados | Piloto real, owner y evidencia | No validado |
| Evidencia | Documento, foto o acta | Clasificación, acceso, hash y retención | No validado |
| Métrica | Tiempo de respuesta | Definición, unidad, ventana y población | No validado |
| Entrevista | Dolor y necesidad | Consentimiento y minimización | No validado |
| Chat | Mensaje y feedback | Usuario autenticado, propósito y redacción | Parcial, no apto para entrenamiento |
| Soporte | Incidente y resolución | Owner, identidad y datos minimizados | Faltante |
| Decisión | ADR o decisión comercial | Actor, aprobación, versión y resultado | Documental/dispersa |
| Incidente | Timeout o error downstream | Resultado HTTP normalizado y correlación | No confiable |
| Uso de plataforma | Acción de pantalla | Consentimiento, identidad y taxonomía | Faltante |

## 4. Normalización

Cada entrada aceptada debe producir un envelope conceptual:

| Campo | Regla |
|---|---|
| `sourceType` | Taxonomía controlada; no texto libre por servicio |
| `sourceId` | ID inmutable y resoluble en el servicio owner |
| `ownerService` | Servicio responsable del dato original |
| `organizationId` | Obligatorio antes de operación multi-tenant |
| `actorType` / `actorId` | Derivado de identidad backend; nunca confiado desde header libre |
| `occurredAt` | Tiempo del hecho; separado de `capturedAt` |
| `capturedAt` | Tiempo de ingreso al flujo learning |
| `correlationId` | Une evento, conversación, incidente y acción |
| `reliability` | `LOW`, `MEDIUM`, `HIGH` con razón documentada |
| `privacyLevel` | `PUBLIC`, `INTERNAL`, `CONFIDENTIAL` o `SENSITIVE` |
| `consentStatus` | Finalidad, versión, fecha, alcance y revocación |
| `status` | Estado del ciclo de revisión |
| `evidenceRefs` | Referencias estructuradas, no solo texto |
| `transformerVersion` | Regla o proceso que generó la observación |
| `isSynthetic` | Debe distinguir seed, demo, test y real |

### Reglas

1. `sourceType` y `sourceId` son obligatorios para toda observación.
2. El registro original no se copia si una referencia es suficiente.
3. El payload se minimiza antes de entrar a learning.
4. Seed, demo, test y real deben estar físicamente o lógicamente separados.
5. Un dato revocado debe bloquear usos posteriores y propagarse por linaje.
6. La clasificación más restrictiva de las fuentes se hereda en el derivado.
7. Los datos externos deben registrar proveedor, residencia y retención.

## 5. Estados

El código actual incluye `CAPTURED`, `REVIEW_PENDING`, `VALIDATED`, `DISCARDED` y `CONVERTED_TO_ACTION`. Se mantienen como estados base y se agregan estados de gobierno necesarios.

```text
CAPTURED
  -> NORMALIZATION_PENDING
  -> BLOCKED_PRIVACY | REVIEW_PENDING
  -> VALIDATED | DISCARDED | INSUFFICIENT_EVIDENCE
  -> CONVERTED_TO_ACTION
  -> RESULT_RECORDED
  -> ARCHIVED
```

| Estado | Significado | Quién puede producirlo |
|---|---|---|
| `CAPTURED` | Fuente recibida, aún no confiable | Sistema |
| `NORMALIZATION_PENDING` | Requiere formato, deduplicación o clasificación | Sistema/operador |
| `BLOCKED_PRIVACY` | Falta consentimiento o el uso está prohibido | Sistema/privacy reviewer |
| `REVIEW_PENDING` | Preparado para evaluación humana | Sistema/reviewer |
| `VALIDATED` | Evidencia y clasificación aceptadas | Reviewer autorizado |
| `INSUFFICIENT_EVIDENCE` | No alcanza umbral; puede reevaluarse | Reviewer |
| `DISCARDED` | Incorrecto, duplicado, irrelevante o no permitido | Reviewer |
| `CONVERTED_TO_ACTION` | Una decisión humana generó una acción separada | Admin autorizado |
| `RESULT_RECORDED` | Se midió el resultado de la acción | Owner de la acción |
| `SUPERSEDED` | Reemplazado por una versión posterior | Reviewer/owner |
| `ARCHIVED` | Fuera de uso activo, retenido por política | Sistema/data steward |

`BLOCKED_PRIVACY`, `INSUFFICIENT_EVIDENCE`, `RESULT_RECORDED` y `SUPERSEDED` evitan forzar casos de gobierno, falta de datos y versionamiento dentro de estados ambiguos.

### Estados específicos de recomendación

Las recomendaciones usan además:

```text
DRAFT
  -> REVIEW_PENDING
  -> APPROVED | REJECTED | BLOCKED_PRIVACY
  -> CONVERTED_TO_ACTION
  -> RESULT_RECORDED
  -> CLOSED
```

`APPROVED` significa “apta para decisión”, no “ejecutada”. El estado actual `IMPLEMENTED` debe redefinirse o reemplazarse porque mezcla aprobación, ejecución y resultado.

## 6. Calidad de datos

### Validaciones obligatorias

- Rechazar `sourceId` inexistente o no accesible para el tenant.
- Rechazar datos sin `occurredAt` cuando el tiempo sea material.
- Verificar idempotencia por fuente, transformación y versión.
- Verificar que el actor provenga de identidad backend.
- Bloquear seeds y mocks en pipelines reales.
- Bloquear heartbeat histórico hasta tener persistencia durable.
- No interpretar HTTP 200 como éxito sin normalizar el resultado downstream.
- No aceptar insights sin evidencia estructurada.
- No aceptar recomendaciones sin razón, evidencia, riesgo y aprobadores.
- No mezclar datos de clientes distintos.
- Validar consentimiento vigente para la finalidad concreta.
- Aplicar retención y borrado a derivados mediante linaje.

### Dimensiones de calidad

| Dimensión | Pregunta |
|---|---|
| Procedencia | ¿Quién creó el dato y qué servicio lo garantiza? |
| Integridad | ¿La fuente puede resolverse y su hash coincide? |
| Completitud | ¿Faltan timestamp, actor, tenant o contexto? |
| Validez | ¿Cumple contrato, rango y taxonomía? |
| Unicidad | ¿Es duplicado o reintento idempotente? |
| Oportunidad | ¿Llegó dentro de una ventana útil? |
| Consistencia | ¿Coincide con el estado del dominio owner? |
| Representatividad | ¿La muestra permite generalizar? |
| Privacidad | ¿El uso está permitido y minimizado? |
| Point-in-time | ¿La feature usa solo información disponible en ese momento? |
| Leakage | ¿La variable incluye información futura o el resultado? |
| Reproducibilidad | ¿Se puede repetir con versión y fuentes iguales? |

### Umbrales iniciales

Los primeros patrones deben usar reglas simples y explicables. Cada detector debe declarar población, ventana, mínimo de evidencia, versión y tasa conocida de falsos positivos. No se define un umbral universal: cada dominio debe aprobarlo y revisarlo con resultados reales.

## 7. Salidas

| Salida | Audiencia | Requisito |
|---|---|---|
| Observación interna | Operador/reviewer | Fuente real y trazable |
| Patrón candidato | Reviewer | Regla y ventana documentadas |
| Insight interno | Admin/reviewer | Evidencia validada |
| Recomendación candidata | Admin autorizado | Riesgo, justificación y aprobadores |
| Alerta técnica | Operaciones | Severidad y fuente confiable |
| Mejora de producto | Product/CTO | Decisión humana y resultado medible |
| Hipótesis comercial | Equipo comercial | Evidencia y límites explícitos |
| Aprendizaje documentado | Organización | Actor, versión y vigencia |
| Dataset futuro | Data/IA | Consentimiento, anonimización, calidad y linaje |

### Exposición por modo

- **Admin Mode:** puede mostrar observaciones, candidatos, evidencia, confianza, privacidad, estado y auditoría según rol.
- **Client Mode:** solo muestra resultados y recomendaciones aprobadas, relevantes para el cliente y redactadas en lenguaje simple.
- **Nunca en Client Mode:** razonamiento interno, scoring, JSON, modelos, microservicios, candidatos sin aprobar, datos de otros clientes o errores técnicos crudos.

## 8. Lo que no debe salir

- Acciones automáticas.
- Órdenes o cambios de configuración para dispositivos.
- Activación de reglas de automatización.
- Recomendaciones visibles al cliente sin revisión.
- Datos sensibles enviados a IA externa sin autorización.
- Decisiones sin evidencia.
- Inferencias presentadas como hechos.
- Features o datasets sin consentimiento y linaje.
- Cambios de configuración automáticos.
- Credenciales, secretos, tokens o payloads privados.

## 9. Integración progresiva recomendada

### Primera integración válida

```text
event-service
  -> evento persistido e idempotente
  -> proceso controlado de normalización
  -> observación CAPTURED
  -> revisión humana
  -> VALIDATED o DISCARDED
```

No requiere IA, event bus, embeddings ni modelos.

### Integración posterior

1. Agregar feedback explícito con consentimiento.
2. Asociar observaciones a pilotos y evidencia.
3. Detectar patrones simples y explicables.
4. Crear insights con evidencia estructurada.
5. Crear recomendaciones candidatas.
6. Registrar decisión y acción humana.
7. Medir resultado.
8. Preparar datasets solo si existe una hipótesis analítica válida.

### Transporte

- **MVP:** job controlado, consulta API o endpoint interno idempotente, después de estabilizar contratos.
- **Escalable:** outbox/event bus cuando exista necesidad demostrada de desacoplamiento y volumen.
- **Prohibido:** lectura directa indiscriminada de tablas de otros servicios como integración permanente.

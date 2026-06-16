# Knowledge Domain - Cognitaria / Maximo Core

Fecha de referencia: 3 de junio de 2026.

Objetivo: disenar el dominio encargado de almacenar conocimiento generado por Cognitaria.

Este dominio no almacena eventos crudos, logs tecnicos ni auditoria operativa. Almacena conocimiento estructurado, validable y reutilizable para producto, soporte, automatizacion, ventas, seguridad y Machine Learning futuro.

---

## 1. Principio rector

Knowledge Domain guarda conclusiones, no hechos crudos.

```text
Evento = algo ocurrio.
Log = evidencia tecnica de ejecucion.
Conocimiento = algo aprendido, validado y reutilizable.
```

Ejemplos:

| No es Knowledge | Si es Knowledge |
| --- | --- |
| `sensor.temperature.measured` ocurrido 10.000 veces | "En talleres pequenos, temperatura alta repetida suele correlacionarse con mala ubicacion del sensor." |
| Log de error HTTP 500 | "El error X se corrige reiniciando el gateway despues de perdida prolongada de red." |
| Usuario presiono boton | "Usuarios residenciales prefieren boton fisico para acciones criticas." |
| Automatizacion fallo | "Las reglas sin ventana horaria generan falsos positivos en hogares." |

Regla critica:

```text
Knowledge puede referenciar eventos, feedback, incidentes o evidencias.
Knowledge no debe copiar ni almacenar historicos crudos.
```

---

## 2. Ubicacion DDD

Knowledge Domain es un supporting domain estrategico.

```text
Event Domain
  -> produce hechos crudos

Feedback / Incident / Pilot / Business Domains
  -> producen senales interpretables

Knowledge Domain
  -> convierte senales en conocimiento validado

Recommendation / Automation / ML Domains
  -> reutilizan conocimiento
```

Responsabilidades:

- Capturar observaciones de aprendizaje.
- Clasificar conocimiento.
- Registrar decisiones.
- Generar insights.
- Proponer recomendaciones candidatas.
- Registrar lecciones aprendidas.
- Validar conocimiento antes de reutilizarlo.
- Preparar insumos gobernados para Machine Learning.

No responsabilidades:

- No guardar event store.
- No guardar logs de sistema.
- No ejecutar automatizaciones.
- No entrenar modelos dentro del dominio.
- No tomar decisiones autonomas sin aprobacion humana.
- No almacenar datos sensibles innecesarios.

---

## 3. Modelo conceptual

```text
LearningObservation
  -> puede promoverse a Insight
  -> puede generar RecommendationCandidate
  -> puede convertirse en LessonLearned
  -> puede soportar DecisionRecord

DecisionRecord
  -> registra una decision validada
  -> referencia evidencias y conocimiento usado

Insight
  -> conclusion analitica o cualitativa
  -> puede alimentar recomendaciones

RecommendationCandidate
  -> sugerencia no ejecutiva
  -> requiere validacion antes de accion

LessonLearned
  -> conocimiento operacional probado
  -> se reutiliza en soporte, producto y automatizacion
```

---

## 4. LearningObservation

### Definicion

Observacion estructurada que detecta una posible senal de aprendizaje.

No es todavia conocimiento validado. Es un candidato inicial.

### Cuando se crea

Se crea cuando aparece una senal que puede ser util:

- Patron repetido en eventos agregados.
- Comentario recurrente de clientes.
- Problema repetido en pilotos.
- Falla tecnica con posible causa.
- Preferencia de usuario detectada.
- Riesgo operativo observado.
- Oportunidad comercial identificada.

### Quien lo crea

Puede crearlo:

- Sistema de analitica.
- Soporte tecnico.
- Ingeniero IoT.
- Gerente de producto.
- AI Gateway, solo como propuesta.
- Usuario interno autorizado.

### Campos recomendados

| Campo | Descripcion |
| --- | --- |
| `observationId` | Identificador unico. |
| `category` | Categoria de aprendizaje. |
| `sourceRefs` | Referencias a eventos, feedback, piloto, incidente o evidencia. |
| `summary` | Resumen claro de la observacion. |
| `content` | Detalle estructurado. |
| `confidence` | Confianza inicial. |
| `evidenceStrength` | NONE, WEAK, MEDIUM, STRONG. |
| `privacyLevel` | PUBLIC, INTERNAL, CONFIDENTIAL, SENSITIVE. |
| `status` | DRAFT, NEEDS_REVIEW, VALIDATED, REJECTED, PROMOTED. |
| `createdBy` | Humano, servicio o IA asistida. |
| `reviewedBy` | Validador humano. |
| `createdAt` | Fecha de creacion. |

### Como se valida

Una observacion se valida si:

- Tiene evidencia suficiente.
- No depende de un solo caso aislado, salvo incidentes criticos.
- No contiene datos sensibles innecesarios.
- Fue revisada por humano responsable.
- Tiene alcance definido: hogar, taller, consultorio, general.
- Se puede explicar sin depender de razonamiento oculto.

### Como se reutiliza

Puede usarse para:

- Crear un Insight.
- Crear una LessonLearned.
- Proponer una RecommendationCandidate.
- Alimentar dataset anonimo.
- Ajustar manual de instalacion.
- Mejorar reglas de automatizacion.

---

## 5. LearningCategory

### Definicion

Clasificacion del tipo de conocimiento que Cognitaria esta generando.

### Catalogo inicial

| Categoria | Uso | Ejemplo |
| --- | --- | --- |
| `CUSTOMER_NEED` | Necesidad del cliente. | Talleres quieren reportes automaticos, no solo chat. |
| `USER_BEHAVIOR` | Patron de uso humano. | Usuarios prefieren boton fisico para acciones criticas. |
| `DEVICE_BEHAVIOR` | Patron tecnico del dispositivo. | ESP32 pierde WiFi en redes con senal menor a cierto umbral. |
| `INSTALLATION_LEARNING` | Aprendizaje de instalacion. | Sensor de sonido debe ubicarse lejos de motores. |
| `AUTOMATION_PATTERN` | Regla o automatizacion frecuente. | Movimiento + horario nocturno sugiere alerta. |
| `PRODUCT_INSIGHT` | Mejora de producto. | Dashboard debe mostrar estado del gateway primero. |
| `BUSINESS_INSIGHT` | Aprendizaje comercial. | Consultorios valoran privacidad mas que control por voz. |
| `SUPPORT_PATTERN` | Soporte y fallas recurrentes. | Reinicio de router resuelve X tipo de desconexion. |
| `SECURITY_RISK` | Riesgo de seguridad o privacidad. | Audio no debe procesarse sin consentimiento explicito. |
| `ML_SIGNAL` | Senal util para modelos futuros. | Frecuencia de rechazo predice baja utilidad de recomendacion. |

Regla: una entidad Knowledge puede tener una categoria principal y varias etiquetas secundarias.

---

## 6. DecisionRecord

### Definicion

Registro de una decision tomada por Cognitaria, un humano responsable, un sistema o una IA asistida, siempre con evidencia y contexto.

No es un log de decision. Es la decision consolidada que debe recordarse y reutilizarse.

### Cuando se crea

Se crea cuando:

- Se adopta una decision de arquitectura.
- Se aprueba o rechaza una recomendacion.
- Se define una politica de datos.
- Se decide cambiar una estrategia de instalacion.
- Se selecciona una regla de producto.
- Se aprueba el uso de un conocimiento para ML.
- Se documenta una decision para Fondo Emprender.

### Quien lo crea

- Gerente de producto.
- Arquitecto de software.
- Ingeniero IoT.
- Responsable de datos.
- Sistema, si registra una decision operativa permitida.
- IA asistida, solo como borrador que requiere aprobacion.

### Campos recomendados

| Campo | Descripcion |
| --- | --- |
| `decisionId` | Identificador unico. |
| `title` | Nombre de la decision. |
| `decisionType` | ARCHITECTURE, PRODUCT, BUSINESS, SECURITY, DATA, ML, SUPPORT. |
| `context` | Por que se necesitaba decidir. |
| `optionsConsidered` | Alternativas evaluadas. |
| `decision` | Decision tomada. |
| `rationale` | Justificacion. |
| `expectedImpact` | Impacto esperado. |
| `riskLevel` | LOW, MEDIUM, HIGH, CRITICAL. |
| `evidenceRefs` | Referencias a evidencia. |
| `knowledgeRefs` | Observaciones, insights o lecciones usadas. |
| `approvedBy` | Responsable humano. |
| `status` | DRAFT, APPROVED, SUPERSEDED, REVOKED. |
| `validFrom` | Desde cuando aplica. |
| `validUntil` | Hasta cuando aplica, si aplica. |

### Como se valida

- Debe tener responsable humano.
- Debe incluir razonamiento verificable.
- Debe referenciar evidencia cuando afecte producto, seguridad o ML.
- Debe declarar riesgos.
- Debe permitir ser reemplazada por una decision posterior.

### Como se reutiliza

- Arquitectura.
- Roadmap.
- Soporte.
- Politicas de datos.
- Explicacion ante Fondo Emprender.
- Evaluacion futura de modelos.

---

## 7. Insight

### Definicion

Conclusion interpretada a partir de observaciones, pilotos, feedback, incidentes o analitica agregada.

Un Insight responde:

```text
Que entendimos y por que importa.
```

### Cuando se crea

Se crea cuando varias senales apuntan a una conclusion util:

- Varios clientes expresan el mismo problema.
- Varias instalaciones muestran la misma falla.
- Un dashboard revela tendencia consistente.
- Una automatizacion tiene alta aceptacion o rechazo.
- Un segmento demuestra mayor disposicion de pago.

### Quien lo crea

- Analista de producto.
- Gerente de producto.
- Soporte tecnico.
- Sistema de analitica.
- AI Gateway como borrador.

### Campos recomendados

| Campo | Descripcion |
| --- | --- |
| `insightId` | Identificador unico. |
| `category` | LearningCategory. |
| `title` | Titulo claro. |
| `statement` | Conclusion principal. |
| `supportingObservations` | Observaciones que lo soportan. |
| `scope` | HOME, TALLER, CARE, BUSINESS, GENERAL. |
| `confidence` | Confianza cuantitativa. |
| `impactArea` | PRODUCT, SALES, SUPPORT, SECURITY, ML, OPERATIONS. |
| `limitations` | Limites de interpretacion. |
| `validationStatus` | CANDIDATE, VALIDATED, REJECTED, SUPERSEDED. |

### Como se valida

- Debe derivarse de mas de una senal, salvo casos criticos.
- Debe tener alcance claro.
- Debe declarar limitaciones.
- Debe ser revisado por humano si se usara para decision o ML.

### Como se reutiliza

- Crear recomendaciones.
- Priorizar roadmap.
- Preparar pitch comercial.
- Ajustar precios o paquetes.
- Alimentar features para modelos futuros.

---

## 8. RecommendationCandidate

### Definicion

Sugerencia generada a partir de conocimiento. No es accion ejecutada ni automatizacion aprobada.

Una recomendacion candidata responde:

```text
Que podria hacer Cognitaria o el cliente con base en lo aprendido.
```

### Cuando se crea

Se crea cuando:

- Un Insight sugiere accion concreta.
- Una LessonLearned puede aplicarse a otro cliente.
- Una observacion repetida indica automatizacion posible.
- Un modelo futuro predice oportunidad o riesgo.
- Soporte identifica solucion reutilizable.

### Quien lo crea

- Sistema de recomendaciones.
- Ingeniero de producto.
- Soporte.
- AI Gateway como propuesta.
- Gerente comercial.

### Campos recomendados

| Campo | Descripcion |
| --- | --- |
| `recommendationId` | Identificador unico. |
| `recommendationType` | AUTOMATION, PRODUCT_CHANGE, SUPPORT_ACTION, SALES_ACTION, SECURITY_ACTION, ML_ACTION. |
| `title` | Nombre de la recomendacion. |
| `description` | Accion sugerida. |
| `sourceKnowledgeRefs` | Insights, lessons u observaciones origen. |
| `targetScope` | Cliente, vertical, dispositivo, regla, producto. |
| `expectedBenefit` | Beneficio esperado. |
| `riskLevel` | LOW, MEDIUM, HIGH, CRITICAL. |
| `requiresHumanApproval` | Siempre true para acciones sensibles. |
| `status` | CANDIDATE, UNDER_REVIEW, APPROVED, REJECTED, APPLIED, EXPIRED. |
| `feedbackAfterUse` | Resultado si fue aplicada. |

### Como se valida

- Debe indicar beneficio esperado.
- Debe declarar riesgo.
- Debe ser aprobada antes de ejecucion si afecta clientes, dispositivos, privacidad o costo.
- Debe medir resultado despues de aplicarse.

### Como se reutiliza

- Crear reglas preconfiguradas por vertical.
- Generar playbooks de soporte.
- Crear propuestas comerciales.
- Alimentar modelos de recomendacion futuros.
- Medir efectividad de conocimiento.

---

## 9. LessonLearned

### Definicion

Conocimiento probado, documentado y reutilizable. Es mas fuerte que una observacion o Insight.

Una leccion aprendida responde:

```text
Que sabemos hacer mejor ahora.
```

### Cuando se crea

Se crea cuando:

- Un incidente fue resuelto y la causa quedo clara.
- Un piloto demostro una practica efectiva.
- Una instalacion revelo una regla reutilizable.
- Una decision produjo buen o mal resultado.
- Una recomendacion aplicada fue medida.

### Quien lo crea

- Soporte tecnico.
- Ingeniero IoT.
- Backend/DevOps.
- Gerente de producto.
- Responsable comercial.
- IA asistida, solo como borrador.

### Campos recomendados

| Campo | Descripcion |
| --- | --- |
| `lessonId` | Identificador unico. |
| `category` | LearningCategory. |
| `title` | Titulo accionable. |
| `problem` | Problema original. |
| `context` | Donde aplica. |
| `lesson` | Conocimiento aprendido. |
| `recommendedAction` | Que hacer en casos similares. |
| `antiPattern` | Que evitar. |
| `evidenceRefs` | Evidencias que la soportan. |
| `applicabilityScope` | Vertical, dispositivo, cliente, servicio. |
| `confidence` | Nivel de confianza. |
| `status` | DRAFT, VALIDATED, ACTIVE, SUPERSEDED, ARCHIVED. |

### Como se valida

- Debe tener evidencia.
- Debe ser repetible o explicar por que aplica a un caso unico.
- Debe ser revisada por responsable tecnico o producto.
- Debe poder convertirse en procedimiento, regla, checklist o recomendacion.

### Como se reutiliza

- Manuales de instalacion.
- Playbooks de soporte.
- Entrenamiento interno.
- Reglas de seguridad.
- Recomendaciones por vertical.
- Dataset de conocimiento interno para RAG futuro.

---

## 10. Ciclo de vida del conocimiento

```text
1. Senal
   Evento agregado, feedback, incidente, entrevista, piloto o decision.

2. LearningObservation
   Se registra una observacion candidata.

3. Revision
   Humano valida evidencia, privacidad y utilidad.

4. Insight / LessonLearned
   La observacion se promueve a conclusion o leccion.

5. RecommendationCandidate
   El conocimiento genera una accion sugerida.

6. DecisionRecord
   Humano aprueba, rechaza o define politica.

7. Reutilizacion
   Producto, soporte, ventas, automatizacion o ML usan el conocimiento.

8. Evaluacion
   Se mide resultado y se ajusta el conocimiento.
```

Estados generales:

```text
DRAFT
NEEDS_REVIEW
VALIDATED
ACTIVE
REJECTED
SUPERSEDED
ARCHIVED
```

---

## 11. Validacion y gobierno

### Niveles de validacion

| Nivel | Uso | Validador |
| --- | --- | --- |
| `AUTO_CAPTURED` | Captura inicial por sistema. | No reutilizable para accion. |
| `HUMAN_REVIEWED` | Revisado por persona. | Soporte, producto o tecnico. |
| `EVIDENCE_BACKED` | Soportado por evidencia. | Responsable del dominio. |
| `APPROVED_FOR_REUSE` | Puede usarse en procesos. | Product owner o CTO. |
| `APPROVED_FOR_ML` | Puede alimentar datasets. | Responsable de datos + producto. |

### Criterios minimos para reutilizar

Un conocimiento puede reutilizarse si:

- Tiene `status = VALIDATED` o `ACTIVE`.
- Tiene alcance definido.
- Tiene privacidad compatible con el uso.
- Tiene evidencia suficiente.
- No contiene datos sensibles innecesarios.
- Tiene responsable.
- No fue reemplazado por conocimiento mas reciente.

### Criterios para ML

Puede usarse para Machine Learning si:

- Esta anonimizado o no contiene datos personales.
- Tiene finalidad documentada.
- Tiene consentimiento o base legal aplicable.
- Tiene version.
- Tiene etiquetas consistentes.
- Tiene trazabilidad a origen sin exponer datos sensibles.
- Fue aprobado para `ANONYMIZED_LEARNING` o equivalente.

---

## 12. Reutilizacion

### Producto

- Priorizar roadmap.
- Ajustar UX.
- Definir paquetes por vertical.
- Detectar funcionalidades de alto valor.

### Soporte

- Crear runbooks.
- Diagnosticar fallas recurrentes.
- Sugerir acciones a tecnicos.
- Reducir tiempos de respuesta.

### Automatizacion

- Proponer reglas seguras.
- Crear plantillas por vertical.
- Medir efectividad de reglas.
- Bloquear recomendaciones riesgosas.

### Comercial

- Identificar necesidades repetidas.
- Preparar argumentos de venta.
- Crear casos de exito.
- Mejorar presentacion Fondo Emprender.

### Machine Learning futuro

- Crear datasets de conocimiento validado.
- Entrenar clasificadores de necesidades.
- Entrenar recomendadores de automatizacion.
- Construir RAG interno con lecciones y decisiones.
- Evaluar modelos con feedback humano.

---

## 13. Preparacion para Machine Learning

### Flujo correcto

```text
Datos crudos
  -> agregacion / anonimization
  -> LearningObservation
  -> validacion humana
  -> Insight / LessonLearned
  -> RecommendationCandidate
  -> feedback
  -> dataset versionado
  -> feature engineering
  -> modelo evaluado
```

### Features potenciales

| Feature | Fuente Knowledge | Uso |
| --- | --- | --- |
| `vertical` | Insight / Lesson | Segmentacion. |
| `knowledge_category` | LearningCategory | Clasificacion. |
| `confidence` | Observation / Insight | Peso de entrenamiento. |
| `recommendation_type` | RecommendationCandidate | Modelo recomendador. |
| `accepted` | Recommendation feedback | Etiqueta supervisada. |
| `risk_level` | Decision / Recommendation | Control de seguridad. |
| `applicability_scope` | LessonLearned | Generalizacion por contexto. |
| `evidence_strength` | Observation | Calidad de senal. |

### Modelos futuros posibles

| Modelo | Objetivo | Fuente |
| --- | --- | --- |
| Clasificador de necesidades | Clasificar solicitudes por vertical. | Interviews, Insights, Lessons. |
| Recomendador de automatizaciones | Sugerir reglas utiles. | Recommendations, feedback, Lessons. |
| Priorizador de soporte | Identificar incidentes probables. | Lessons, incidents, feedback. |
| RAG interno | Responder con conocimiento validado. | Lessons, Decisions, Insights. |
| Detector de riesgos | Bloquear sugerencias peligrosas. | Security lessons, DecisionRecords. |

Regla: los modelos no deben entrenarse con eventos crudos sensibles. Deben entrenarse con conocimiento validado, anonimizado y versionado.

---

## 14. Mapeo inicial a base de datos actual

El esquema actual ya contiene:

- `knowledge_items`
- `learning_observations`
- `feedback_events`
- `incident_reports`
- `ml_datasets`
- `ml_features`
- `model_registry`
- `model_evaluations`

Mapeo recomendado:

| Entidad del dominio | Tabla actual o futura |
| --- | --- |
| `LearningObservation` | `learning_observations` |
| `LearningCategory` | Campo `category` futuro o `content.category` temporal |
| `DecisionRecord` | Nueva tabla recomendada: `decision_records` |
| `Insight` | Nueva tabla recomendada: `insights` o `knowledge_items` con tipo `BUSINESS_LEARNING` temporal |
| `RecommendationCandidate` | Nueva tabla recomendada: `recommendation_candidates` |
| `LessonLearned` | Nueva tabla recomendada: `lessons_learned` o `knowledge_items` con tipo `FAILURE_LESSON` temporal |

Recomendacion tecnica:

- Mantener `knowledge_items` como tabla agregadora temporal del MVP.
- Crear tablas especializadas cuando el volumen y los flujos de validacion crezcan.
- No mezclar eventos/logs en `knowledge_items`.
- Usar referencias (`sourceEntityType`, `sourceEntityId`, `evidenceRefs`) en vez de copiar datos crudos.

---

## 15. Contratos JSON de ejemplo

### LearningObservation

```json
{
  "category": "DEVICE_BEHAVIOR",
  "summary": "ESP32 pierde conexion en redes con baja senal",
  "sourceRefs": [
    {
      "type": "incident_report",
      "id": "incident_001"
    }
  ],
  "content": {
    "condition": "rssi_below_minus_75",
    "observedEffect": "wifi_disconnect_retries",
    "affectedDeviceType": "esp32_devkit_v1"
  },
  "confidence": 0.72,
  "evidenceStrength": "MEDIUM",
  "privacyLevel": "INTERNAL",
  "status": "NEEDS_REVIEW"
}
```

### DecisionRecord

```json
{
  "title": "No enviar audio de consultorios a IA externa sin consentimiento explicito",
  "decisionType": "DATA",
  "context": "Maximo Care puede manejar informacion sensible.",
  "decision": "Bloquear procesamiento externo por defecto.",
  "rationale": "Reduce riesgo legal y protege privacidad.",
  "riskLevel": "HIGH",
  "status": "APPROVED",
  "validFrom": "2026-06-03"
}
```

### Insight

```json
{
  "category": "BUSINESS_INSIGHT",
  "title": "Talleres priorizan reportes sobre conversacion",
  "statement": "El primer valor percibido por talleres es trazabilidad operativa y reportes automaticos.",
  "scope": "TALLER",
  "confidence": 0.81,
  "impactArea": "SALES",
  "validationStatus": "VALIDATED"
}
```

### RecommendationCandidate

```json
{
  "recommendationType": "PRODUCT_CHANGE",
  "title": "Agregar plantilla de reporte tecnico para talleres",
  "description": "Crear un flujo de reporte por placa, servicio y evidencia.",
  "targetScope": "TALLER",
  "expectedBenefit": "Aumentar valor percibido en pilotos B2B.",
  "riskLevel": "LOW",
  "requiresHumanApproval": true,
  "status": "UNDER_REVIEW"
}
```

### LessonLearned

```json
{
  "category": "INSTALLATION_LEARNING",
  "title": "Ubicar sensor de sonido lejos de motores",
  "problem": "Falsos positivos en deteccion de aplauso dentro de taller.",
  "context": "Ambientes con ruido mecanico.",
  "lesson": "El sensor debe instalarse lejos de fuentes constantes de vibracion y ruido.",
  "recommendedAction": "Agregar prueba de ruido ambiental antes de fijar ubicacion.",
  "antiPattern": "Instalar el sensor junto a compresores o motores.",
  "applicabilityScope": "TALLER",
  "confidence": 0.86,
  "status": "ACTIVE"
}
```

---

## 16. Decision para Cognitaria

Knowledge Domain debe operar como memoria validada de Cognitaria.

Su valor para Fondo Emprender:

- Demuestra mejora continua.
- Convierte pilotos en aprendizaje empresarial.
- Reduce dependencia de conocimiento informal.
- Prepara soporte escalable.
- Permite justificar ML futuro sin prometer autonomia prematura.
- Diferencia a Cognitaria de un simple sistema de domotica o chatbot.


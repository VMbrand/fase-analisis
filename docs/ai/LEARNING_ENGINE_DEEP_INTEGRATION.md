# Learning Engine Deep Integration — Cognitaria / Maximo Core

**Fecha de corte:** 2026-06-14  
**Estado:** arquitectura documental; no desplegada ni validada ejecutablemente  
**Decisión operativa:** Learning Engine permanece congelado para implementación inmediata

## 1. Propósito

Este documento define cómo Cognitaria podrá transformar datos reales en observaciones, patrones, insights y recomendaciones candidatas sin duplicar responsabilidades ni introducir autonomía prematura.

El Learning Engine no será dueño de los datos operativos originales. Los servicios de dominio conservarán su ownership y la capa de aprendizaje registrará referencias, transformaciones, evidencia y decisiones auditables. Ninguna recomendación podrá ejecutar acciones por sí misma.

Flujo objetivo:

```text
dato real
  -> observación trazable
  -> patrón candidato
  -> insight con evidencia
  -> recomendación candidata
  -> validación humana
  -> acción aprobada en el servicio dueño
  -> resultado
  -> retroalimentación
```

## 2. Estado actual resumido

- Learning Engine no está conectado ni desplegado en Docker Compose.
- `cognitaria-core-service` contiene un módulo `learning` con modelos, API, repositorio JDBC y tablas `cle_*`, pero Core no participa en el runtime Compose actual.
- `ai-gateway` contiene un `LearningService` heurístico: consulta eventos, genera conteos y mantiene feedback en memoria. Esta capacidad es duplicada, no durable y queda congelada.
- El dominio `knowledge` de Core también contiene modelos de observación, insight y decisión, creando una tercera superposición conceptual.
- Los scripts SQL incluyen modelos legacy, Core, enterprise, feature store, chat y `cle_*`. Son diseño y preparación, no prueba de operación.
- El dashboard usa principalmente datos semilla. Los seeds no pueden tratarse como aprendizaje real.
- El chat es parcialmente real y sus conversaciones pueden persistirse, pero la identidad actual basada en `X-User-Id` y usuarios fijos no es confiable.
- Los eventos IoT pueden persistirse. El firmware emite `device.heartbeat` y `user.attention_started`.
- El heartbeat no es durable como serie histórica y no puede usarse todavía para tendencias o predicción.
- `device-service` es el owner recomendado de dispositivos y heartbeat.
- `event-service` es el owner recomendado de eventos.
- Learning duplicado permanece congelado hasta aprobar un ADR de ownership.
- `ai-service` queda congelado como legacy/mock si duplica `ai-gateway`.
- Persisten `permitAll`, identidad débil y errores downstream representados como HTTP 200.
- Backend, frontend y Compose no fueron validados ejecutablemente en esta fase.
- No hay remote Git ni baseline completo confirmado.

Por tanto, existen artefactos de learning, pero no un Learning Engine operativo, conectado y gobernado.

## 3. Principios del Learning Engine

1. **Datos reales antes que IA.** Ningún seed, demo o mock se convierte en evidencia.
2. **Observaciones antes que modelos.** Primero se captura y revisa conocimiento explícito.
3. **Patrones candidatos antes que conclusiones.** Correlación no implica causalidad.
4. **Evidencia antes que insight.** Todo insight debe enlazar fuentes verificables.
5. **Recomendaciones candidatas antes que acciones.** Aprobación no equivale a ejecución.
6. **Human-in-the-loop obligatorio.** Ninguna recomendación se ejecuta sola.
7. **Ownership por dominio.** Learning no lee ni modifica indiscriminadamente tablas ajenas.
8. **Privacidad desde el diseño.** Finalidad, minimización, consentimiento, retención y acceso se definen antes del uso.
9. **Trazabilidad completa.** Toda transformación conserva fuente, versión, actor y tiempo.
10. **Identidad confiable.** `X-User-Id` no sirve como prueba de actor, consentimiento o aprobación.
11. **No autonomía temprana.** Learning no tendrá credenciales de dispositivos ni herramientas de automatización.
12. **No ML avanzado sin calidad.** Volumen, representatividad, consentimiento y seguridad son gates obligatorios.

## 4. Fuentes de datos

La confiabilidad indicada describe el uso para aprendizaje hoy, no la mera existencia de código o tablas.

| Fuente | Servicio owner recomendado | Tipo | Estado actual | Confiabilidad actual | Sensibilidad | Uso permitido | Uso prohibido | Acción recomendada |
|---|---|---|---|---|---|---|---|---|
| Eventos IoT | `event-service` | Operacional | Persistibles; contrato aún por estabilizar | Media | Interna; puede subir según payload | Observaciones después de validar dispositivo, timestamp e idempotencia | Inferir personas o comportamiento sensible desde payload crudo | Normalizar contrato y fuente |
| Heartbeat | `device-service` | Estado de dispositivo | No durable históricamente | Baja | Interna | Estado actual online/offline cuando sea confiable | Series históricas, SLA o predicción | Persistir heartbeat durable |
| Dispositivos | `device-service` | Maestro operacional | Owner recomendado; seguridad pendiente | Media-baja | Confidencial | Vincular observaciones a dispositivo autorizado | Cruzar tenants o exponer IDs a cliente | Definir identidad, tenant y fuente canónica |
| Pilotos | `cognitaria-core-service` | Comercial/validación | Modelos y tablas; Core no desplegado | Baja hasta validación | Confidencial | Aprendizaje supervisado por equipo cuando exista fuente real | Tratar registros seed como pilotos reales | Validar API, identidad y procedencia |
| Evidencias | `cognitaria-core-service` | Archivos y evidencia | Diseñadas; runtime no validado | Baja | Confidencial o sensible | Referencias y metadatos autorizados | Enviar archivos completos a IA externa por defecto | Clasificar, consentir y minimizar |
| Métricas de pilotos | `cognitaria-core-service` | Métrica | Diseñadas; no verificadas | Baja | Interna/confidencial | Insights tras validar definición y ventana | Comparaciones sin definición ni población | Crear catálogo y reglas de calidad |
| Entrevistas y dolores | `cognitaria-core-service` | Investigación | Esquemas/modelos existentes | Baja | Confidencial/sensible | Síntesis humana o anonimizada con consentimiento | Entrenamiento o proveedor externo sin autorización | Registrar finalidad y consentimiento |
| Oportunidades y cartas de intención | `cognitaria-core-service` | Comercial/legal | Esquemas existentes | Baja | Confidencial | Memoria comercial interna con acceso restringido | Exposición en Client Mode o IA externa | Definir retención y permisos |
| Feedback explícito | Canal dueño; normalización futura en learning | Producto/soporte | `chat_feedback`, `feedback_events` y `cle_feedback_entries` duplicados | Baja | Confidencial | Aprendizaje si se conoce autor, finalidad y consentimiento | Unificar registros sin resolver ownership | ADR de feedback y deduplicación |
| Chat IA | `ai-gateway` | Conversación | Parcialmente real y persistente | Media-baja | Confidencial/sensible | Calidad de servicio, feedback y observaciones minimizadas | Entrenamiento, exportación o perfilado sin autorización | Definir consentimiento, redacción y retención |
| Soporte | Owner pendiente | Caso de soporte | Sin fuente canónica confirmada | Baja | Confidencial/sensible | Tendencias de problemas una vez normalizado | Copiar texto, adjuntos o datos personales indiscriminadamente | Definir owner y contrato |
| Decisiones técnicas | Gobierno técnico/ADRs | Memoria organizacional | Documentación dispersa | Media si está aprobada | Interna | Registrar decisión, evidencia y resultado | Considerar borradores como decisión vigente | Adoptar ADR versionado |
| Decisiones comerciales | Core/gobierno de negocio | Memoria organizacional | No normalizadas | Baja | Confidencial | Lecciones aprobadas y resultados | Inferir estrategia desde mensajes privados | Definir actor y aprobación |
| Incidentes | Owner operacional pendiente | Operacional/seguridad | Errores no normalizados; algunos downstream llegan como HTTP 200 | Baja | Interna/sensible | Aprendizaje tras clasificación real del resultado | Usar `200` como señal de éxito | Normalizar códigos y taxonomía |
| Uso frontend | Frontend analytics futuro | Comportamiento | No existe telemetría confiable confirmada | Nula | Confidencial; puede ser personal | Métricas agregadas con consentimiento | Seguimiento personal oculto | Definir finalidad y opt-out |
| Acciones Admin | Identidad/auditoría futura | Auditoría | Sin autenticación real | Nula | Confidencial | Ninguno hasta tener actor confiable | Usar `X-User-Id` como identidad | Implementar JWT, roles y auditoría |
| Actividad Client Mode | Identidad/product analytics futuro | Comportamiento | Sin separación autorizada real | Nula | Confidencial/personal | Ninguno hasta consentimiento e identidad | Perfilado o entrenamiento | Crear política de analítica |
| Health checks | Cada servicio; agregación operativa futura | Salud técnica | Parcial y no validado end-to-end | Baja | Interna | Alertas operativas cuando se recolecten realmente | Presentar seeds como salud real | Centralizar estados y timestamp |

### Datos que no deben usarse todavía

- Heartbeat histórico mientras no sea durable.
- Datos de Admin o Client Mode sin identidad real.
- Seeds, mocks y datos de demostración.
- Respuestas downstream HTTP 200 sin comprobar `accepted`, estado o error interno.
- Feedback en memoria de `ai-gateway`.
- Datos procedentes de Core hasta validar build, despliegue y ownership.
- Tablas duplicadas sin linaje ni fuente canónica.
- Chat para entrenamiento o perfilado sin consentimiento específico.
- Datos de otros tenants, aunque estén técnicamente accesibles.

### Datos que requieren consentimiento o base legal explícita

- Conversaciones, feedback, soporte y entrevistas.
- Audio, transcripciones, imágenes y archivos de evidencia.
- Datos personales de contactos, clientes y operadores.
- Analítica de comportamiento y actividad de Client Mode.
- Uso de datos para entrenamiento, evaluación o mejora de modelos.
- Envío de contenido a proveedores IA externos.
- Datos de salud, biometría, menores o información clínica, si llegaran a existir.

### Datos que no deben enviarse a IA externa

Por defecto se bloquean secretos, tokens, credenciales, llaves WiFi, identificadores directos, información de otros clientes, documentos legales completos, evidencia confidencial, audio crudo, ubicación precisa, logs de seguridad y cualquier dato sensible sin consentimiento y finalidad aprobados.

## 5. Modelo conceptual

Los modelos Java y tablas actuales son referencia, no contrato definitivo. El modelo futuro necesita metadatos comunes: `id`, `organizationId`, `status`, `createdAt`, `createdBy`, `originService`, `correlationId`, clasificación de privacidad, consentimiento, versión y referencias de evidencia.

### LearningSource

- **Propósito:** registrar procedencia y políticas de una fuente sin copiar el agregado completo.
- **Campos mínimos:** `id`, `sourceType`, `sourceId`, `ownerService`, `organizationId`, `occurredAt`, `reliability`, `privacyLevel`, `consentStatus`, `retentionPolicy`, `contentHash`.
- **Relaciones:** una fuente puede respaldar varias observaciones; apunta al dato canónico en su servicio.
- **Owner recomendado:** boundary learning para el registro; el servicio de dominio conserva el dato original.
- **Se crea:** al aceptar una fuente real, accesible y gobernada.
- **No se crea:** para seeds, IDs inexistentes, datos sin timestamp o payloads sin owner.
- **Riesgos:** referencias rotas, copia de datos sensibles y acceso cruzado entre tenants.

### LearningObservation

- **Propósito:** expresar un hecho o señal atómica verificable.
- **Campos mínimos:** fuente, categoría, título, descripción minimizada, confianza, impacto, estado, timestamps y revisor.
- **Relaciones:** deriva de una o más `LearningSource`; puede alimentar patrones e insights.
- **Owner recomendado:** boundary learning canónico futuro.
- **Se crea:** tras normalización, deduplicación y gate de privacidad.
- **No se crea:** por cada evento crudo ni para una interpretación no sustentada.
- **Riesgos:** convertir opinión en hecho, duplicados y descripción con datos personales.

### FeedbackEntry

- **Propósito:** conservar feedback explícito y su contexto.
- **Campos mínimos:** actor seudonimizado, cliente/piloto/dispositivo opcional, canal, mensaje minimizado, categoría, intensidad, consentimiento, timestamp.
- **Relaciones:** referencia conversación, soporte, piloto o entrevista; puede producir observaciones.
- **Owner recomendado:** el canal dueño conserva el original; learning conserva referencia o versión normalizada después del ADR.
- **Se crea:** cuando el usuario entrega feedback bajo una finalidad informada.
- **No se crea:** desde sentimiento inferido presentado como declaración del cliente.
- **Riesgos:** datos personales, inferencias erróneas y duplicación entre tres tablas actuales.

### Insight

- **Propósito:** interpretación revisable que explica por qué un conjunto de evidencia importa.
- **Campos mínimos:** título, descripción, dominio, evidencia estructurada, confianza, alcance, método de generación, estado y revisor.
- **Relaciones:** deriva de observaciones y patrones validados.
- **Owner recomendado:** boundary learning.
- **Se crea:** cuando hay evidencia suficiente y reproducible.
- **No se crea:** con evidencia libre no verificable o solo por salida de un LLM.
- **Riesgos:** causalidad falsa, sesgo y evidencia no reproducible.

### DecisionRecord

- **Propósito:** memoria auditable de una decisión humana y su resultado.
- **Campos mínimos:** decisión, razón, evidencia, actor, rol, fecha, impacto esperado, resultado, revisión y vínculo a recomendación.
- **Relaciones:** puede derivar de una recomendación aprobada y producir una acción en el dominio dueño.
- **Owner recomendado:** gobierno/Core; learning mantiene referencia para retroalimentación.
- **Se crea:** después de una decisión humana explícita.
- **No se crea:** al generar una recomendación ni por una acción automática.
- **Riesgos:** actor falso, aprobación ambigua y ausencia de resultado posterior.

### PatternCandidate

- **Propósito:** registrar una hipótesis repetible detectada por regla o análisis.
- **Campos mínimos:** tipo, descripción, población, ventana, evidencia, conteo, confianza, versión del detector, primeras/últimas fechas y estado.
- **Relaciones:** agrupa observaciones; puede originar un insight tras validación.
- **Owner recomendado:** boundary learning.
- **Se crea:** cuando una regla documentada supera un umbral mínimo.
- **No se crea:** sin ventana, población, algoritmo o evidencia trazable.
- **Riesgos:** confundir frecuencia con causalidad, sesgo de muestra y duplicados.

### RecommendationCandidate

- **Propósito:** proponer una acción evaluable sin ejecutarla.
- **Campos mínimos:** título, descripción, tipo, razón, evidencia, riesgo, impacto esperado, reversibilidad, aprobadores requeridos, estado y revisión.
- **Relaciones:** deriva de insights; una decisión humana puede convertirla en acción.
- **Owner recomendado:** boundary learning; ejecución siempre pertenece al servicio de dominio.
- **Se crea:** cuando existe insight validado y una justificación verificable.
- **No se crea:** como comando, cambio de configuración o automatización ejecutable.
- **Riesgos:** automatización accidental, autoridad excesiva y recomendación incorrecta.

### DatasetRecord

- **Propósito:** catálogo gobernado de un dataset reproducible; no implica almacenar datos en la entidad.
- **Campos mínimos:** propósito, owner, fuentes y versiones, rango temporal, esquema, conteos, calidad, privacidad, consentimiento, anonimización, hash, linaje y política de split.
- **Relaciones:** referencia fuentes, features y experimentos.
- **Owner recomendado:** data governance dentro del boundary learning futuro.
- **Se crea:** después de aprobación de finalidad, calidad y privacidad.
- **No se crea:** por exportaciones manuales, datos sin linaje o simples consultas.
- **Riesgos:** reidentificación, leakage, mezcla de demo/real y dataset irreproducible.

### FeatureRecord

- **Propósito:** definir o registrar una variable derivada con cálculo versionado.
- **Campos mínimos:** nombre, tipo, entidad, fórmula/transformación, versión, timestamp efectivo, valor o referencia, calidad, privacidad, consentimiento y linaje.
- **Relaciones:** deriva de fuentes y participa en datasets.
- **Owner recomendado:** data/learning governance.
- **Se crea:** solo cuando existe caso analítico aprobado.
- **No se crea:** como feature store preventivo sin uso, calidad ni control point-in-time.
- **Riesgos:** leakage temporal, valores obsoletos, sesgo y exposición de datos.

### ModelExperiment

- **Propósito:** registrar un experimento offline reproducible, no un despliegue.
- **Campos mínimos:** hipótesis, owner, dataset y features versionados, algoritmo/configuración, métricas, baseline, sesgo, privacidad, resultado, artefactos y estado.
- **Relaciones:** consume `DatasetRecord` y `FeatureRecord`; puede producir evidencia, nunca acción directa.
- **Owner recomendado:** equipo de datos/IA bajo governance.
- **Se crea:** en una fase futura con datos suficientes y experimento aprobado.
- **No se crea:** para prompts, heurísticas simples o modelos no reproducibles.
- **Riesgos:** sobreajuste, métricas engañosas, falta de consentimiento y despliegue informal.

## 6. Integración por servicio

| Componente | Qué aporta | Qué podría consumir | Qué no debe hacer | Riesgo actual | Recomendación |
|---|---|---|---|---|---|
| `event-service` | Eventos canónicos, timestamp, deviceId, idempotencia | Ninguna decisión de learning | Detectar patrones o ejecutar recomendaciones | Contrato y resultados downstream por estabilizar | Exponer eventos confiables o publicar outbox futuro |
| `device-service` | Dispositivo, estado y heartbeat durable futuro | Alertas aprobadas sobre calidad operativa | Inferir aprendizaje ni almacenar chat | Heartbeat histórico no durable | Ser fuente canónica de dispositivo y conectividad |
| `cognitaria-core-service` | Pilotos, evidencias, entrevistas y conocimiento comercial | Insights aprobados relevantes al negocio | Reabsorber device/event ni convertirse en monolito | Core fuera de Compose y learning duplicado | Mantener learning congelado hasta ADR; posible módulo temporal bien aislado |
| `ai-gateway` | Conversaciones, auditoría del agente y acceso controlado a proveedor | Contexto aprobado y minimizado | Ser owner de learning, entrenar con chat o ejecutar acciones | Learning heurístico en memoria y duplicado | Congelar `LearningService`; usar gateway solo para inferencia controlada |
| `ai-service` | Capacidad legacy/mock | Nada nuevo | Recibir nuevas funciones de IA o learning | Duplicación | Congelar y retirar después de análisis de dependencias |
| Admin Mode | Revisión, evidencia, estados y auditoría | Observaciones, candidatos e insights gobernados | Aprobar sin identidad, mostrar secrets o presentar seeds como reales | Cambio de modo sin autorización | Futuro panel de revisión con RBAC |
| Client Mode | Feedback, soporte y resultados aprobados | Solo mensajes y recomendaciones aprobadas del propio cliente | Mostrar razonamiento, scoring, modelos o candidatos | Puede exponer lenguaje técnico | Mantener learning oculto hasta conexión real |
| Soporte | Casos, resolución y resultado | Recomendaciones aprobadas para atención | Enviar texto crudo a IA o mezclar clientes | Owner y contrato no definidos | Definir servicio/owner antes de integrar |
| MySQL | Persistencia transaccional y auditoría | No aplica | Convertirse en integración directa entre servicios | 88 tablas y duplicaciones | No crear tablas; catalogar y aprobar migración |
| `learning-service` futuro | Boundary canónico independiente si se justifica | Fuentes mediante contratos/eventos | Copiar todos los datos ni asumir automatización | Sería sobrediseño hoy | No crear hasta tener volumen, ownership y ciclo independiente |

### Decisión de ownership recomendada

No declarar hoy un owner ejecutable de learning. Se requiere ADR que decida entre:

1. Módulo learning aislado dentro de Core para primeras observaciones, con límites estrictos; o
2. `learning-service` independiente cuando existan necesidades reales de despliegue, seguridad, escala o equipo.

En ambos casos:

- los datos originales permanecen en sus servicios dueños;
- `cle_*`, tablas legacy y feature store no se consolidan sin inventario y migración;
- la ingesta inicial debe ser controlada, idempotente y auditable;
- una futura mensajería/outbox se adopta solo cuando el runtime base sea estable.

## 7. Qué queda congelado

- ML avanzado y predicciones productivas.
- RAG, embeddings y bases vectoriales.
- Agentes autónomos.
- Recomendaciones automáticas o visibles al cliente sin revisión.
- Automatizaciones ejecutadas por IA.
- Órdenes o cambios de configuración sobre dispositivos.
- `LearningService` heurístico de `ai-gateway` como camino productivo.
- Nuevas funciones de learning en `ai-service`.
- Learning duplicado en Core/knowledge/ai-gateway hasta el ADR.
- Feature store y datasets productivos.
- Entrenamiento con datos reales sin consentimiento.
- Uso de heartbeat como histórico hasta hacerlo durable.
- Panel de Learning en Client Mode.

## 8. Riesgos principales

| Riesgo | Impacto | Control requerido |
|---|---|---|
| Seeds usados como aprendizaje | Decisiones falsas | Etiquetado y exclusión técnica |
| Fuentes duplicadas | Resultados contradictorios | ADR, catálogo y ownership |
| Privacidad y consentimiento insuficientes | Daño legal y reputacional | Consentimiento versionado, minimización y retención |
| Identidad basada en `X-User-Id` | Aprobaciones no atribuibles | JWT, RBAC y actor derivado por backend |
| Heartbeat no durable | Tendencias falsas | Persistencia e idempotencia |
| HTTP 200 con error downstream | Señales de éxito falsas | Taxonomía y códigos HTTP correctos |
| Recomendación convertida en ejecución | Autonomía peligrosa | Separar candidato, decisión, acción y resultado |
| Evidencia en texto libre | No reproducibilidad | Referencias estructuradas e inmutables |
| Learning en varios servicios | Ownership ambiguo | Congelamiento y ADR |
| Uso de chat en IA externa | Exposición de datos | Gate de privacidad y consentimiento |
| 88 tablas y feature store prematuro | Complejidad y deuda | No crear tablas; inventario y consolidación posterior |
| Builds y Compose no reproducibles | Arquitectura no verificable | Baseline técnico antes de integración |
| Sin remote ni baseline | Pérdida de trazabilidad | Versionar y configurar remote |

## Decisión final

Cognitaria debe construir primero una memoria de observaciones y decisiones humanas, no una plataforma de ML. La siguiente capacidad de learning válida será capturar observaciones trazables desde fuentes reales y revisarlas manualmente. Patrones, insights, recomendaciones, datasets y modelos solo avanzarán cuando la fase anterior tenga datos confiables, consentimiento, identidad y auditoría.

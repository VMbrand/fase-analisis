# Cognitaria Learning Engine

## Proposito

Cognitaria Learning Engine (CLE) es un modulo de `cognitaria-core-service`. Coordina evidencia, observaciones, decisiones, patrones y recomendaciones supervisadas. No es un microservicio, un agente ni un motor de IA autonoma.

Hoy Cognitaria aprende cuando transforma un hecho persistido en una observacion revisable, relaciona evidencias repetidas y conserva el resultado de una decision humana. El aprendizaje actual es explicito, determinista y auditable.

## Dominios

| Dominio | Responsabilidad | Entradas | Salidas |
|---|---|---|---|
| Event Learning | Contar repeticiones y proponer patrones | DeviceEvent | PatternCandidate, LearningSource |
| User Feedback | Conservar voz del cliente sin inferencia automatica | Feedback validado | FeedbackEntry |
| Pilot Learning | Convertir metricas en observaciones revisables | PilotMetric | LearningObservation |
| Device Learning | Relacionar salud, firmware y conectividad | Device/health/event | Evidencia tecnica |
| Business Learning | Registrar decisiones y resultados | Decisiones comerciales/tecnicas | DecisionRecord |
| Knowledge | Consolidar observaciones e insights validados | Evidencia revisada | Insight y conocimiento reutilizable |
| Recommendation | Proponer, explicar y someter a aprobacion | Patrones/insights | RecommendationCandidate |
| Dataset Preparation | Versionar datasets/features aprobados | Registros minimizados | DatasetRecord, FeatureRecord |

## Flujo de aprendizaje

1. Un dominio operativo persiste el dato primario.
2. CLE registra `LearningSource` con tipo, referencia, servicio y fecha.
3. Se crea una observacion, feedback o decision.
4. Las reglas deterministas pueden crear un `PatternCandidate`.
5. Evidencia fuerte puede crear una recomendacion en `PENDING_REVIEW`.
6. Un revisor valida la observacion o aprueba/rechaza la recomendacion.
7. El resultado real se registra antes de considerar ese conocimiento como evidencia futura.
8. Solo datos autorizados, minimizados y versionados pueden entrar a un dataset.

## Limites

- El ESP32 solo produce datos hacia APIs controladas; nunca invoca proveedores IA.
- CLE no modifica dispositivos, automatizaciones, clientes ni configuraciones.
- Aprobar una recomendacion no la ejecuta.
- El texto libre no debe contener secretos ni datos sensibles innecesarios.
- `ai-service` y `ai-gateway` no son autoridades del conocimiento empresarial.
- El Knowledge Domain existente es una fuente de compatibilidad. La migracion hacia CLE debe ser explicita, no escritura doble indefinida.

## Integracion inicial

- `DeviceEventService` notifica el evento persistido. CLE cuenta eventos iguales por dispositivo y tipo.
- `ValidationService` notifica una metrica persistida. CLE crea una observacion `PILOT_METRIC`.
- Ambas capturas son no bloqueantes: un fallo de CLE no invalida el dato operativo.
- Para produccion se requiere outbox transaccional, reintentos idempotentes y cola de reproceso.

## Evolucion futura

La siguiente etapa es analitica descriptiva y diagnostica. ML solo se incorpora cuando existen consentimiento, calidad, linaje, volumen suficiente, baseline determinista, evaluacion offline y aprobacion de riesgo.

Un futuro asistente tipo Jarvis empresarial consumira exclusivamente conocimiento autorizado mediante APIs de solo lectura y herramientas con permisos. Debera citar fuentes, expresar incertidumbre y solicitar aprobacion para toda accion. CLE aporta memoria empresarial trazable; no aporta autonomia ni conciencia.


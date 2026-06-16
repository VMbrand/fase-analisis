# Cognitaria Learning Engine - Analisis del repositorio

Fecha: 2026-06-11

## Definition of Ready

| Elemento | Definicion |
|---|---|
| Objetivo funcional | Capturar evidencia operativa trazable, someterla a revision humana, detectar repeticiones simples y preparar datos para analitica y ML futuro. |
| Actores | Administrador, analista de negocio, responsable de piloto y revisor autorizado. |
| Reglas | Ninguna recomendacion se ejecuta sola; toda recomendacion requiere evidencia y revision humana; no se procesan datos sensibles externamente sin consentimiento. |
| Criterios de aceptacion | APIs con DTO y validacion, persistencia MySQL, trazabilidad de origen, estados de revision, deteccion determinista de patrones, pruebas unitarias y documentacion. |
| Endpoints | `/api/v1/learning/**`. |
| Entidades | LearningObservation, LearningSource, Insight, DecisionRecord, FeedbackEntry, PatternCandidate, RecommendationCandidate, DatasetRecord, FeatureRecord y ModelExperiment. |
| Validaciones | Campos requeridos, intensidades y confianza en rango, umbral de patron positivo, revisor obligatorio y transiciones de estado controladas. |
| Riesgos | Duplicidad con esquemas legacy, seguridad global permisiva, ausencia de identidad corporativa, datos personales en texto libre y migraciones no gestionadas por Flyway. |
| Dependencias | `cognitaria-core-service`, MySQL 8, Event Domain, Validation Domain y configuracion de seguridad Spring. |
| Datos de prueba | Eventos repetidos por `deviceId/eventType`, feedback sintetico, metrica de piloto y decisiones sin datos personales. |
| Ambientes | `local`, `test`, `dev` y `cloud`; esta entrega se valida en `test` y `local`. |

## 1. Que existe hoy

- Monorepo Maven con `cognitaria-core-service` como nucleo productivo y servicios legacy/temporales para dispositivos, eventos, automatizacion e IA.
- En Core existen Validation, Device, Event y Knowledge Domain.
- MySQL contiene una fundacion `core_*` y un esquema historico de negocio/aprendizaje.
- El frontend consume APIs del ecosistema, pero no existe una interfaz de revision del Learning Engine.
- `ai-service` y `ai-gateway` contienen capacidades experimentales; no deben ser autoridad del aprendizaje empresarial.
- La seguridad global de Core permite todas las solicitudes. Los endpoints del Learning Engine requieren una barrera propia hasta disponer de IAM/RBAC.

## 2. Que datos ya se capturan

- Dispositivos, configuracion, firmware, salud y eventos IoT.
- Clientes potenciales, entrevistas, dolores, oportunidades, cartas de intencion, pilotos, metricas y evidencias.
- Observaciones, decisiones, insights y lecciones en el Knowledge Domain inicial.
- En esquemas legacy: organizaciones, consentimientos, feedback, incidentes, datasets, features y registro de modelos.
- Conversaciones y datos de proveedores IA en componentes experimentales.

## 3. Que eventos ya existen

- `DeviceEvent` registra `deviceId`, tipo, valor, origen, categoria, payload, metadata y fecha de ocurrencia.
- Automation consume eventos desde componentes legacy.
- No existe todavia un bus empresarial ni contratos versionados para publicar eventos de dominio.
- La primera deteccion de patrones debe consultar eventos persistidos en Core de forma determinista; no debe inferir causalidad.

## 4. Servicios que pueden alimentar el aprendizaje

| Fuente | Informacion util | Regla de integracion |
|---|---|---|
| Event Domain de Core | Repeticiones, frecuencia y contexto IoT | Lectura interna controlada; el ESP32 nunca llama IA. |
| Validation Domain | Metricas, entrevistas y evidencia de pilotos | Crear observaciones con referencia al registro fuente. |
| Device Domain | Salud, conectividad y firmware | Solo datos tecnicos necesarios y minimizados. |
| Knowledge Domain | Observaciones, decisiones e insights existentes | Tratar como fuente de migracion/compatibilidad, no como segunda autoridad. |
| Automation Domain | Resultado de reglas y fallos | Registrar resultado, nunca ejecutar recomendaciones del Learning Engine. |
| Customer/Business | Feedback, decisiones y resultados | Requiere finalidad, trazabilidad y control de acceso. |
| Integration Domain | Casos de soporte y sistemas externos | Adaptadores con identificador de origen e idempotencia futura. |

## 5. Que falta para que el sistema aprenda

- Modelo canonico con fuente, relacion, fecha, confianza, impacto y estado de validacion.
- Flujo humano de validar observaciones y aprobar/rechazar recomendaciones.
- Repositorios y APIs del Learning Engine dentro de Core.
- Detector de patrones simple, reproducible y configurable.
- Controles de acceso, auditoria de revisores y politica de retencion.
- Calidad de datos, anonimization gates, versionado de datasets y linaje de features.
- Metricas operativas: volumen, tasa de validacion, precision de recomendaciones y tiempo de revision.

## 6. Que no debe implementarse todavia

- Agentes autonomos, autoejecucion de recomendaciones o decisiones irreversibles.
- Entrenamiento automatico, aprendizaje online o actualizacion automatica de modelos.
- Perfilado sensible, reconocimiento emocional o inferencias sobre salud sin base legal.
- Envio de payloads IoT, entrevistas o feedback a proveedores externos por defecto.
- Conexion directa ESP32-proveedor IA.
- Un nuevo microservicio de aprendizaje; el modulo vive dentro de Cognitaria Core.

## 7. Riesgos tecnicos

- `learning_observations`, `ml_datasets` y `ml_features` ya existen con contratos legacy incompatibles.
- El Knowledge Domain actual solapa observaciones, decisiones e insights.
- Flyway esta deshabilitado en la configuracion actual y Docker monta scripts solo en bases nuevas.
- No hay identidad/RBAC empresarial ni outbox/event bus productivo.
- Hay endpoints existentes que exponen entidades JPA directamente.
- La deteccion por consulta completa no escala indefinidamente; debe evolucionar a agregados temporales.

Decision: el nuevo modulo sera la autoridad para nuevas APIs y usara tablas fisicas `cle_*`. Los nombres de dominio permanecen sin prefijo. Esta convencion evita colisiones y permite una migracion posterior, explicita y auditable desde Knowledge/legacy.

## 8. Riesgos de privacidad

- Texto libre puede contener PII, secretos, informacion medica o comercial.
- `customerId`, `pilotId`, `deviceId` y `validatedBy` pueden permitir reidentificacion.
- Un dataset marcado como anonimizado sin verificacion formal produce falsa seguridad.
- Retener payloads completos incrementa superficie de incidente.
- Falta una fuente de verdad unificada para consentimiento y revocacion.

Mitigaciones iniciales: minimizacion, referencias en lugar de copias, prohibicion de secretos, aprobacion humana, `anonymized=false` por defecto, acceso protegido, evidencia obligatoria y documentacion de retencion. La anonimization real y el borrado por sujeto son requisitos previos a ML.

## 9. Roadmap recomendado

1. Captura estructurada y revision humana: entidades, APIs, trazabilidad, seguridad y pruebas.
2. Integracion controlada con eventos y metricas de pilotos.
3. Dashboard de cola de revision, auditoria e indicadores de calidad.
4. Consentimiento unificado, clasificacion, retencion, seudonimizacion y derechos del titular.
5. Datasets versionados con linaje, validacion de esquema y data quality gates.
6. Analitica descriptiva y diagnostica determinista.
7. Recomendaciones supervisadas medidas contra resultados reales.
8. Experimentos ML offline con datasets aprobados; despliegue solo tras evaluacion, aprobacion y monitoreo.


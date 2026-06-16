# Cognitaria - Roadmap Exacto de Implementacion

Version: 1.0  
Rol: CTO  
Fecha: 2026-06-03  
Base: Cognitaria Core, Validation Domain, CLS y arquitectura enterprise

## 1. Regla de ejecucion

El orden de implementacion es obligatorio:

```text
1. Validation Domain
2. Device Domain
3. Event Domain
4. Knowledge Domain
5. Dashboard Administrativo
6. Pilotos
7. Automatizaciones
8. Integraciones
9. App Cliente
10. IA Asistida
```

No se avanza de fase por calendario. Se avanza cuando los entregables, pruebas y evidencias de la fase actual estan completos.

Regla tecnica:

```text
Contrato -> Tabla -> API -> UI/flujo -> Pruebas -> Evidencia -> Gate de avance
```

## 2. Fase 1 - Validation Domain

### Objetivos

- Implementar el dominio de validacion comercial.
- Registrar prospectos, entrevistas, dolores, oportunidades, cartas de intencion, pilotos planeados, metricas y evidencia.
- Crear la base de datos que alimentara aprendizaje futuro.
- No implementar IA todavia.

### Entregables

- Modulo/backend `validation` o `business-service` inicial.
- CRUD de clientes potenciales.
- CRUD de entrevistas.
- CRUD de pain points.
- CRUD de oportunidades.
- CRUD de cartas de intencion.
- CRUD de evidencias.
- CRUD de pilotos planeados.
- CRUD de metricas de piloto.
- Validacion de consentimiento.
- Read model de metricas de validacion.
- Documentacion OpenAPI.

### APIs

```text
POST   /api/v1/validation/potential-customers
GET    /api/v1/validation/potential-customers
GET    /api/v1/validation/potential-customers/{id}
PATCH  /api/v1/validation/potential-customers/{id}

POST   /api/v1/validation/interviews
GET    /api/v1/validation/interviews
GET    /api/v1/validation/interviews/{id}
PATCH  /api/v1/validation/interviews/{id}
POST   /api/v1/validation/interviews/{id}/complete
POST   /api/v1/validation/interviews/{id}/review

POST   /api/v1/validation/pain-points
GET    /api/v1/validation/pain-points
PATCH  /api/v1/validation/pain-points/{id}
POST   /api/v1/validation/pain-points/{id}/validate

POST   /api/v1/validation/opportunities
GET    /api/v1/validation/opportunities
PATCH  /api/v1/validation/opportunities/{id}
POST   /api/v1/validation/opportunities/{id}/validate

POST   /api/v1/validation/letters-of-intent
GET    /api/v1/validation/letters-of-intent
POST   /api/v1/validation/letters-of-intent/{id}/mark-signed

POST   /api/v1/validation/evidence
GET    /api/v1/validation/evidence
POST   /api/v1/validation/evidence/{id}/validate

POST   /api/v1/validation/pilots
GET    /api/v1/validation/pilots
POST   /api/v1/validation/pilots/{id}/metrics

GET    /api/v1/validation/metrics/summary
GET    /api/v1/validation/metrics/funnel
```

### Tablas

Existentes:

- `organizations`
- `customer_contacts`
- `data_consents`
- `customer_interviews`
- `pain_points`
- `pilot_projects`
- `pilot_metrics`
- `project_evidence`
- `feedback_events`
- `learning_observations`

Nuevas recomendadas:

- `validation_opportunities`
- `letters_of_intent`
- `validation_evidence_links`

### Pruebas

- Unit tests de reglas de dominio.
- Integration tests de repositorios.
- API tests para CRUD principal.
- Tests de consentimiento:
  - No crear piloto sin `PILOT`.
  - No marcar aprendizaje anonimo sin `ANONYMIZED_LEARNING`.
- Tests de privacidad:
  - `rawNotes` no aparece en listados publicos.
  - evidencia confidencial no se expone sin permiso.

### Evidencias

- 5 clientes potenciales registrados.
- 5 entrevistas completadas.
- 10 pain points normalizados.
- 3 oportunidades calificadas.
- 1 carta de intencion registrada como evidencia.
- 1 piloto planeado con criterios de exito.
- Dashboard/read model con funnel de validacion.
- Capturas o logs de pruebas API.

### Avanzar a Fase 2 cuando

- El dominio guarda datos reales de validacion.
- Hay al menos una oportunidad con evidencia.
- Hay consentimiento modelado.
- APIs basicas funcionan.
- OpenAPI o documentacion de contratos esta actualizada.
- Pruebas criticas pasan.

## 3. Fase 2 - Device Domain

### Objetivos

- Consolidar gestion de dispositivos.
- Registrar ESP32 reales y simulados.
- Gestionar estado, health, firmware y credenciales.
- Preparar relacion con pilotos.

### Entregables

- `device-service` estabilizado.
- Registro de dispositivos por cliente/piloto.
- Estado online/offline.
- Heartbeat.
- Health endpoint.
- Device credentials.
- Device capability registry.
- Relacion dispositivo-piloto.
- Runbook de conexion ESP32.

### APIs

```text
POST   /api/v1/devices
GET    /api/v1/devices
GET    /api/v1/devices/{deviceId}
PATCH  /api/v1/devices/{deviceId}
DELETE /api/v1/devices/{deviceId}

POST   /api/v1/devices/{deviceId}/heartbeat
GET    /api/v1/devices/{deviceId}/health
PATCH  /api/v1/devices/{deviceId}/status

GET    /api/v1/devices/{deviceId}/capabilities
PATCH  /api/v1/devices/{deviceId}/capabilities

POST   /api/v1/devices/{deviceId}/credentials/rotate
```

### Tablas

Existentes:

- `devices`
- `api_tokens`
- `pilot_projects.installedDeviceId`

Nuevas recomendadas:

- `device_credentials`
- `device_capabilities`
- `device_health_snapshots`
- `device_pilot_assignments`

### Pruebas

- Registrar dispositivo.
- Rechazar `deviceId` duplicado.
- Enviar heartbeat.
- Calcular online/offline por ultimo heartbeat.
- Validar API key por dispositivo.
- Rotar credencial.
- Consultar health.
- Asociar dispositivo a piloto.

### Evidencias

- 1 ESP32 real o simulado registrado.
- Heartbeat visible.
- Health check con timestamp.
- Evidencia de firewall/red si aplica.
- Registro de firmware.
- Captura de dispositivo asociado a piloto.

### Avanzar a Fase 3 cuando

- Hay al menos un dispositivo real o simulado operativo.
- Heartbeat funciona.
- Device health es consultable.
- Credenciales estan separadas de frontend y firmware publico.
- Device Domain puede alimentar eventos.

## 4. Fase 3 - Event Domain

### Objetivos

- Consolidar event store operativo.
- Capturar eventos de dispositivos, sistema, validacion y pilotos.
- Estandarizar schemas.
- Preparar analitica y aprendizaje.

### Entregables

- `event-service` estable.
- Contratos de eventos versionados.
- Ingesta HTTP.
- Consultas por device, tenant, eventType y fecha.
- Relacion con pilotos.
- Eventos de Validation Domain.
- Eventos de Device Domain.
- Validacion de schema.
- Read model de eventos recientes.

### APIs

```text
POST /api/v1/events
GET  /api/v1/events
GET  /api/v1/events/{eventId}
GET  /api/v1/events?deviceId={id}
GET  /api/v1/events?eventType={type}
GET  /api/v1/events?from={date}&to={date}

POST /api/v1/events/batch
GET  /api/v1/events/summary
```

### Tablas

Existentes:

- `events`
- `event_snapshots`

Nuevas recomendadas:

- `event_schemas`
- `event_validation_errors`
- `event_entity_links`
- `event_daily_summaries`

### Pruebas

- Crear evento valido.
- Rechazar evento sin schema requerido.
- Consultar eventos por dispositivo.
- Consultar eventos por tipo.
- Ingesta batch.
- Verificar idempotencia por `eventId`.
- Validar separacion real vs simulado.

### Evidencias

- 100 eventos simulados registrados.
- 10 eventos reales o manuales registrados.
- Query de eventos recientes.
- Evento de heartbeat persistido.
- Evento de entrevista/piloto validado.
- Reporte de errores de schema.

### Avanzar a Fase 4 cuando

- Event Domain registra hechos confiables.
- Hay contratos versionados.
- Hay consultas utiles para aprendizaje.
- Eventos reales y simulados estan diferenciados.
- Event Domain alimenta Knowledge/CLS sin payload ambiguo.

## 5. Fase 4 - Knowledge Domain

### Objetivos

- Crear memoria institucional.
- Guardar aprendizajes, evidencia, decisiones, incidentes y observaciones.
- Preparar CLS sin IA autonoma.
- Promover observaciones validadas a conocimiento.

### Entregables

- CRUD de `knowledge_items`.
- CRUD/revision de `learning_observations`.
- Registro de incidentes.
- Relacion conocimiento-evidencia.
- Taxonomia de tags.
- Flujo de revision humana.
- Reglas de sanitizacion.
- Read model de aprendizajes.

### APIs

```text
POST  /api/v1/knowledge/items
GET   /api/v1/knowledge/items
GET   /api/v1/knowledge/items/{id}
PATCH /api/v1/knowledge/items/{id}

POST  /api/v1/knowledge/observations
GET   /api/v1/knowledge/observations
POST  /api/v1/knowledge/observations/{id}/review
POST  /api/v1/knowledge/observations/{id}/promote

POST  /api/v1/knowledge/incidents
GET   /api/v1/knowledge/incidents
POST  /api/v1/knowledge/incidents/{id}/resolve
```

### Tablas

Existentes:

- `knowledge_items`
- `learning_observations`
- `incident_reports`
- `project_evidence`

Nuevas recomendadas:

- `knowledge_evidence_links`
- `knowledge_tags`
- `knowledge_item_versions`
- `observation_review_history`

### Pruebas

- Crear observacion.
- Revisar observacion.
- Promover observacion a conocimiento.
- Validar que contenido sensible no se promueve sin sanitizacion.
- Crear incidente y resolverlo.
- Vincular evidencia.

### Evidencias

- 5 observaciones creadas desde validacion/eventos.
- 2 observaciones revisadas.
- 1 aprendizaje promovido a `knowledge_items`.
- 1 incidente con causa raiz.
- Evidencia vinculada a aprendizaje.

### Avanzar a Fase 5 cuando

- Existe flujo de observacion -> revision -> conocimiento.
- Hay evidencia vinculada.
- Hay taxonomia minima.
- CLS tiene insumos persistidos.
- No depende de IA para crear aprendizaje.

## 6. Fase 5 - Dashboard Administrativo

### Objetivos

- Construir consola administrativa para operar validacion, dispositivos, eventos, conocimiento y pilotos.
- Dar visibilidad ejecutiva y operativa.
- Evitar operar solo desde APIs.

### Entregables

- Dashboard React administrativo.
- Vista de validacion comercial.
- Vista de dispositivos.
- Vista de eventos.
- Vista de conocimiento/observaciones.
- Vista de pilotos.
- Vista de metricas Fondo Emprender/negocio.
- Acciones seguras desde UI.
- Roles basicos de acceso.

### APIs

Consume APIs de fases 1-4 y agrega:

```text
GET /api/v1/admin/overview
GET /api/v1/admin/validation-summary
GET /api/v1/admin/device-summary
GET /api/v1/admin/event-summary
GET /api/v1/admin/knowledge-summary
```

### Tablas

No requiere tablas nuevas obligatorias.

Opcionales:

- `admin_saved_filters`
- `dashboard_widgets`
- `user_preferences`

### Pruebas

- Build frontend.
- Pruebas de render principal.
- Pruebas de llamadas API.
- Pruebas de estados vacios.
- Pruebas responsive basicas.
- Verificar que no se muestran datos sensibles en listados.

### Evidencias

- Capturas del dashboard.
- Funnel de validacion visible.
- Dispositivo visible.
- Eventos visibles.
- Observaciones visibles.
- Pilotos visibles.
- Build exitoso.

### Avanzar a Fase 6 cuando

- Un operador puede gestionar fases 1-4 desde UI.
- Datos sensibles estan protegidos.
- Dashboard muestra metricas reales.
- El flujo de piloto puede operarse sin tocar BD manualmente.

## 7. Fase 6 - Pilotos

### Objetivos

- Ejecutar pilotos reales o controlados.
- Medir resultados.
- Capturar evidencia.
- Cerrar aprendizajes.

### Entregables

- Flujo completo de piloto:
  - planear,
  - iniciar,
  - registrar dispositivos,
  - capturar eventos,
  - registrar metricas,
  - adjuntar evidencia,
  - completar/cancelar,
  - generar observacion.
- Plantillas de pilotos.
- Criterios de exito.
- Reporte de piloto.

### APIs

```text
POST /api/v1/validation/pilots/{id}/start
POST /api/v1/validation/pilots/{id}/complete
POST /api/v1/validation/pilots/{id}/cancel
POST /api/v1/validation/pilots/{id}/metrics
POST /api/v1/validation/pilots/{id}/evidence

GET  /api/v1/pilots/{id}/report
GET  /api/v1/pilots/{id}/events
GET  /api/v1/pilots/{id}/learning-summary
```

### Tablas

Existentes:

- `pilot_projects`
- `pilot_metrics`
- `project_evidence`
- `events`
- `devices`
- `learning_observations`

Nuevas recomendadas:

- `pilot_event_links`
- `pilot_reports`
- `pilot_success_criteria_results`

### Pruebas

- Iniciar piloto con consentimiento.
- Rechazar piloto sin consentimiento.
- Asociar dispositivo.
- Registrar metrica.
- Adjuntar evidencia.
- Completar piloto con metricas.
- Generar resumen.

### Evidencias

- 1 piloto completo de punta a punta.
- Criterios de exito definidos.
- Eventos capturados durante piloto.
- Metricas registradas.
- Evidencia adjunta.
- Reporte de cierre.
- Observacion generada para CLS.

### Avanzar a Fase 7 cuando

- Existe al menos un piloto cerrado o simulado end-to-end.
- Hay metricas y evidencia.
- Hay aprendizaje derivado.
- El flujo esta visible en dashboard.

## 8. Fase 7 - Automatizaciones

### Objetivos

- Crear automatizaciones seguras basadas en reglas.
- Conectar eventos, dispositivos y pilotos.
- Mantener aprobacion humana para acciones fisicas.
- Crear dry-run antes de activacion.

### Entregables

- `automation-service` consolidado.
- CRUD de reglas.
- Evaluacion de condiciones.
- Ejecucion dry-run.
- Historial de ejecucion.
- Validacion de riesgo.
- Confirmacion para acciones fisicas.
- Integracion con Core/Policy.

### APIs

```text
POST   /api/v1/automations
GET    /api/v1/automations
GET    /api/v1/automations/{id}
PATCH  /api/v1/automations/{id}
POST   /api/v1/automations/{id}/enable
POST   /api/v1/automations/{id}/disable
POST   /api/v1/automations/{id}/dry-run
GET    /api/v1/automations/{id}/executions

POST   /api/v1/automations/from-recommendation
```

### Tablas

Existentes:

- `automation_rules`
- `rule_executions`
- `events`
- `devices`

Nuevas recomendadas:

- `automation_dry_runs`
- `automation_approvals`
- `automation_risk_assessments`
- `automation_recommendation_links`

### Pruebas

- Crear regla.
- Validar condicion.
- Ejecutar dry-run.
- Activar/desactivar.
- Rechazar accion fisica sin confirmacion.
- Registrar ejecucion.
- Vincular automatizacion a recomendacion o piloto.

### Evidencias

- 1 automatizacion dry-run creada.
- 1 automatizacion activa segura.
- Historial de ejecucion.
- Prueba de bloqueo de accion peligrosa.
- Evidencia de aprobacion humana.

### Avanzar a Fase 8 cuando

- Automatizaciones funcionan sin IA.
- Dry-run esta implementado.
- Acciones fisicas requieren aprobacion.
- Ejecuciones son auditables.
- Dashboard permite revisar reglas.

## 9. Fase 8 - Integraciones

### Objetivos

- Conectar Cognitaria con servicios externos de forma controlada.
- Permitir webhooks, notificaciones y exportaciones.
- Mantener privacidad y auditoria.

### Entregables

- Integration Domain basico.
- Webhooks salientes.
- Registro de integraciones.
- Secret management.
- Retry y delivery logs.
- Politicas de datos por integracion.
- Notificaciones basicas.

### APIs

```text
POST   /api/v1/integrations
GET    /api/v1/integrations
GET    /api/v1/integrations/{id}
PATCH  /api/v1/integrations/{id}
DELETE /api/v1/integrations/{id}

POST   /api/v1/integrations/{id}/test
GET    /api/v1/integrations/{id}/deliveries

POST   /api/v1/webhooks/inbound/{provider}
```

### Tablas

Nuevas:

- `integrations`
- `integration_credentials`
- `integration_delivery_logs`
- `integration_event_subscriptions`
- `integration_data_policies`

### Pruebas

- Crear integracion.
- Probar webhook.
- Enviar evento permitido.
- Rechazar dato confidencial sin politica.
- Retry ante fallo.
- Registrar delivery log.
- Rotar credencial.

### Evidencias

- Webhook de prueba exitoso.
- Log de entrega.
- Politica de datos aplicada.
- Evento rechazado por privacidad.
- Notificacion externa recibida.

### Avanzar a Fase 9 cuando

- Integraciones no exponen datos sensibles.
- Entregas son auditables.
- Fallos tienen retry/log.
- Hay al menos una integracion real o controlada funcionando.

## 10. Fase 9 - App Cliente

### Objetivos

- Crear experiencia cliente separada del dashboard administrativo.
- Permitir consultar estado, recibir alertas, dar feedback y aprobar acciones.
- No exponer administracion interna.

### Entregables

- App cliente web o movil inicial.
- Login/identidad basica.
- Vista de dispositivos del cliente.
- Vista de eventos relevantes.
- Alertas/notificaciones.
- Feedback.
- Aprobacion de acciones.
- Estado de piloto si aplica.

### APIs

```text
GET  /api/v1/client/home
GET  /api/v1/client/devices
GET  /api/v1/client/events
GET  /api/v1/client/alerts
POST /api/v1/client/feedback
GET  /api/v1/client/pilots
GET  /api/v1/client/pilots/{id}

POST /api/v1/client/approvals/{approvalId}/approve
POST /api/v1/client/approvals/{approvalId}/reject
```

### Tablas

Existentes:

- `users`
- `organizations`
- `devices`
- `events`
- `pilot_projects`
- `feedback_events`

Nuevas recomendadas:

- `client_notifications`
- `client_approval_requests`
- `client_app_sessions`
- `client_preferences`

### Pruebas

- Cliente solo ve sus datos.
- Cliente registra feedback.
- Cliente aprueba/rechaza solicitud.
- No ve `rawNotes` ni datos internos.
- Pruebas responsive/movil.
- Prueba de sesion expirada.

### Evidencias

- Cliente ve dispositivo/piloto.
- Cliente recibe alerta.
- Cliente envia feedback.
- Cliente aprueba una accion segura.
- Capturas de UI.

### Avanzar a Fase 10 cuando

- Cliente puede operar flujos basicos.
- RBAC/tenant isolation funciona.
- Feedback cliente alimenta Validation/CLS.
- App no expone datos administrativos.

## 11. Fase 10 - IA Asistida

### Objetivos

- Introducir IA como asistencia, no autonomia.
- Usar datos validados, conocimiento y observaciones.
- Permitir chat, resumen, explicacion y recomendaciones.
- Mantener Core, politicas, aprobacion y auditoria.

### Entregables

- `ai-gateway` conectado a Knowledge/CLS.
- Chat asistido.
- RAG sobre conocimiento aprobado.
- Resumen de pilotos.
- Resumen de eventos.
- Sugerencias de automatizacion en dry-run.
- Tool registry seguro.
- Auditoria de prompts y tool calls.
- Evaluacion de respuestas.

### APIs

```text
POST /api/v1/ai/chat
GET  /api/v1/ai/providers/status
GET  /api/v1/ai/tools/available
POST /api/v1/ai/tools/call

POST /api/v1/ai/summarize/pilot/{pilotId}
POST /api/v1/ai/summarize/events
POST /api/v1/ai/recommendations/automation
POST /api/v1/ai/knowledge/query
POST /api/v1/ai/feedback
```

### Tablas

Existentes:

- `knowledge_items`
- `learning_observations`
- `feedback_events`
- `ai_conversations` si ya existe en esquema AI.
- `ai_messages` si ya existe en esquema AI.

Nuevas recomendadas:

- `ai_recommendations`
- `ai_response_evaluations`
- `ai_prompt_audit`
- `ai_tool_call_audit`
- `rag_sources`

### Pruebas

- Chat responde sin secretos.
- Resumen de piloto cita evidencia.
- Recomendacion no ejecuta hardware.
- Tool peligrosa requiere confirmacion.
- Fallback de proveedor funciona.
- Prompt injection basico es rechazado.
- Evaluacion humana de respuesta.

### Evidencias

- Chat usando conocimiento aprobado.
- Resumen de piloto con evidencia.
- Recomendacion convertida a dry-run, no ejecutada.
- Tool call auditado.
- Captura de provider status.
- Prueba de rechazo de accion insegura.

### Fase completa cuando

- IA solo asiste.
- No hay autonomia fisica.
- Toda recomendacion pasa por Core o flujo de aprobacion.
- Respuestas tienen evidencia.
- Auditoria IA esta activa.
- Usuarios pueden dar feedback.

## 12. Matriz de avance

| Fase | Avanzar cuando exista |
|---|---|
| 1 Validation | Prospectos, entrevistas, dolores, oportunidades, evidencia y APIs funcionando |
| 2 Device | Dispositivo real/simulado registrado, heartbeat y health |
| 3 Event | Eventos versionados, consultables y diferenciados real/simulado |
| 4 Knowledge | Observaciones revisadas y conocimiento promovido |
| 5 Dashboard | Operacion administrativa visible sin tocar BD |
| 6 Pilotos | Piloto end-to-end con metrica, evidencia y aprendizaje |
| 7 Automatizaciones | Dry-run, aprobacion y ejecucion auditable |
| 8 Integraciones | Webhook/notificacion con privacidad y delivery logs |
| 9 App Cliente | Cliente ve sus datos, da feedback y aprueba/rechaza |
| 10 IA Asistida | IA resume, explica y recomienda sin ejecutar autonomamente |

## 13. Evidencia final esperada por roadmap

Al terminar las 10 fases deben existir:

- Validacion comercial trazable.
- Dispositivos registrados y saludables.
- Eventos operacionales confiables.
- Conocimiento y observaciones revisadas.
- Dashboard administrativo operativo.
- Pilotos medidos.
- Automatizaciones seguras.
- Integraciones auditables.
- App cliente funcional.
- IA asistida con evidencia y guardrails.

## 14. Decision CTO

La secuencia evita construir IA sobre vacio.

Primero se valida mercado, luego se conecta hardware, luego se capturan eventos, despues se crea conocimiento, se opera con dashboard, se ejecutan pilotos, se automatiza, se integra, se entrega app cliente y solo al final se introduce IA asistida.

Regla final:

```text
IA Asistida llega despues de datos, pilotos, eventos, conocimiento, dashboard y automatizaciones seguras.
```


# Cognitaria Core - DDD Domain Map

Version: 1.0  
Base: Proyecto Maximo / Cognitaria  
Fecha: 2026-06-02  
Enfoque: Domain-Driven Design

## 1. Definicion

Cognitaria Core no es un microservicio.

Cognitaria Core es el nucleo de coordinacion empresarial de la plataforma. Representa el lugar conceptual donde se decide como se alinean usuarios, clientes, dispositivos, eventos, automatizaciones, IA, conocimiento, auditoria e integraciones para producir una accion empresarial valida.

No es una capa tecnica generica. No es un gateway. No es un bus de eventos. No es un orchestrator de infraestructura. Es el modelo de negocio que decide:

- Que se puede hacer.
- Quien puede hacerlo.
- Bajo que condiciones.
- Con que evidencia.
- Con que aprobacion.
- Con que impacto.
- Que debe auditarse.
- Que dominios deben participar.

Regla central:

```text
Cognitaria Core coordina decisiones empresariales.
Los dominios especializados ejecutan sus capacidades.
```

## 2. Responsabilidades del Core

Cognitaria Core es responsable de:

1. Coordinar casos de uso empresariales que cruzan varios dominios.
2. Mantener el lenguaje ubicuo de la plataforma.
3. Definir politicas transversales de decision.
4. Validar intenciones antes de convertirlas en acciones.
5. Resolver si una accion requiere aprobacion humana.
6. Aplicar limites por cliente, usuario, dispositivo, riesgo y plan.
7. Conservar el estado empresarial minimo necesario para coordinar.
8. Emitir eventos de negocio de alto nivel.
9. Proteger al sistema de automatizaciones ambiguas o peligrosas.
10. Separar sugerencia, aprobacion, ejecucion y auditoria.

El Core responde preguntas como:

- Este cliente puede crear esta automatizacion?
- Este usuario puede controlar este dispositivo?
- Esta sugerencia de IA puede convertirse en regla?
- Esta accion fisica requiere confirmacion?
- Este evento es relevante para el negocio o solo telemetria?
- Esta integracion puede recibir este dato?
- Que evidencia debe guardarse para auditoria?

## 3. Lo que vive dentro del Core

Vive dentro del Core todo lo que representa coordinacion empresarial y reglas invariantes de negocio.

### 3.1 Conceptos centrales

- `Tenant`
- `Customer`
- `Workspace`
- `UserRef`
- `DeviceRef`
- `AutomationRef`
- `BusinessIntent`
- `BusinessCapability`
- `Decision`
- `DecisionContext`
- `Policy`
- `RiskAssessment`
- `ApprovalRequest`
- `ApprovalDecision`
- `ExecutionMandate`
- `BusinessConstraint`
- `Entitlement`
- `PlanLimit`
- `Evidence`
- `BusinessEvent`

### 3.2 Reglas transversales

- Separacion entre intencion, decision y ejecucion.
- La IA no ejecuta directamente.
- Toda accion fisica de riesgo requiere politica y evidencia.
- Todo comando debe apuntar a un dispositivo real y autorizado.
- Toda automatizacion debe tener owner, alcance y rollback conceptual.
- Todo evento de negocio relevante debe ser auditable.
- Ningun dominio externo puede saltarse el Core para acciones empresariales.

### 3.3 Estados coordinados

El Core no guarda todo. Solo guarda estado de coordinacion:

- Intenciones empresariales.
- Decisiones.
- Aprobaciones.
- Mandatos de ejecucion.
- Politicas activas.
- Limites empresariales.
- Evidencia minima.
- Relaciones de alto nivel entre cliente, usuario, workspace y capacidades.

## 4. Lo que NO vive dentro del Core

No vive dentro del Core:

- Telemetria cruda de sensores.
- Historial completo de eventos tecnicos.
- Firmware.
- Driver de ESP32.
- MQTT topics concretos.
- Prompts completos.
- Embeddings.
- Documentos de conocimiento.
- Logs tecnicos.
- Credenciales de integraciones.
- Implementacion de webhooks.
- Evaluacion fisica de sensores.
- Ejecucion de comandos.
- Renderizado del dashboard.
- Sesiones de chat completas.
- Storage de audio/imagenes.
- Modelos IA.
- Reglas SpEL de bajo nivel si ya pertenecen al Automation Domain.
- Auditoria tecnica detallada.

El Core puede referenciar esos elementos mediante IDs o summaries, pero no debe poseerlos.

## 5. Bounded Contexts

## 5.1 Cognitaria Core

Tipo: Core Domain.

Responsabilidad:

- Coordinar decisiones empresariales.
- Aplicar politicas.
- Crear mandatos de ejecucion.
- Emitir eventos de negocio.
- Conservar evidencia de decision.

Lenguaje:

- Intencion.
- Decision.
- Politica.
- Riesgo.
- Aprobacion.
- Mandato.
- Capacidad.
- Limite.
- Evidencia.

## 5.2 Customer Domain

Tipo: Supporting Domain.

Responsabilidad:

- Clientes.
- Tenants.
- Workspaces.
- Usuarios.
- Roles.
- Planes contratados.
- Entitlements.

El Customer Domain conoce identidad comercial y acceso. El Core usa esa informacion para decidir.

## 5.3 Business Domain

Tipo: Core-adjacent / Supporting Domain.

Responsabilidad:

- Objetivos empresariales.
- Procesos.
- Casos de negocio.
- Planes.
- Cuotas.
- SLAs.
- Preferencias operativas.

El Business Domain define que valor se busca. El Core decide como coordinarlo.

## 5.4 Device Domain

Tipo: Supporting Domain.

Responsabilidad:

- Registro de dispositivos.
- Estado.
- Health.
- Firmware.
- Device shadow.
- Capacidad fisica.
- Comandos permitidos.

El Device Domain no decide si una accion empresarial es conveniente. Informa capacidad y ejecuta comandos validados.

## 5.5 Event Domain

Tipo: Generic/Supporting Domain.

Responsabilidad:

- Ingesta.
- Validacion de schema.
- Persistencia inmutable.
- Publicacion.
- Consulta de eventos.
- Replay.

El Event Domain registra hechos. El Core interpreta si algunos hechos tienen relevancia empresarial.

## 5.6 Automation Domain

Tipo: Supporting Domain especializado.

Responsabilidad:

- Reglas.
- Condiciones.
- Acciones.
- Evaluacion.
- Schedules.
- Ejecuciones.
- Dry-run tecnico.

El Automation Domain no crea autonomamente reglas empresariales de riesgo. Recibe mandatos aprobados por el Core.

## 5.7 AI Domain

Tipo: Supporting Domain especializado.

Responsabilidad:

- Conversacion.
- Razonamiento asistido.
- Model routing.
- Tool planning.
- Sugerencias.
- Analisis.
- Resumenes.

El AI Domain propone. El Core decide si una propuesta puede convertirse en mandato empresarial.

## 5.8 Knowledge Domain

Tipo: Supporting Domain.

Responsabilidad:

- Conocimiento.
- Documentos.
- Contexto.
- Memoria.
- RAG.
- Preferencias aprendidas.

El Knowledge Domain aporta evidencia contextual. El Core no almacena el conocimiento completo.

## 5.9 Audit Domain

Tipo: Generic/Supporting Domain critico.

Responsabilidad:

- Auditoria append-only.
- Evidencia.
- Trazabilidad.
- Cumplimiento.
- Historial de decisiones.
- Acceso a investigaciones.

El Core decide que debe auditarse. El Audit Domain conserva y expone el registro.

## 5.10 Integration Domain

Tipo: Supporting/Generic Domain.

Responsabilidad:

- Webhooks.
- APIs externas.
- Conectores.
- Terceros.
- Entrega de notificaciones externas.
- Transformacion de contratos externos.

El Integration Domain no decide si puede compartir datos. El Core valida permiso, politica y alcance.

## 6. Entidades del Core

## 6.1 Tenant

Representa una organizacion aislada dentro de Cognitaria.

Atributos:

- `tenantId`
- `name`
- `status`
- `planId`
- `region`
- `dataPolicy`

Invariantes:

- Toda decision empresarial pertenece a un tenant.
- No se permite mezclar evidencia entre tenants.
- Todo mandato debe incluir `tenantId`.

## 6.2 Workspace

Representa un espacio operativo dentro de un tenant.

Ejemplos:

- Casa.
- Oficina.
- Laboratorio.
- Planta.
- Cliente final.

Atributos:

- `workspaceId`
- `tenantId`
- `name`
- `type`
- `riskProfile`

Invariantes:

- Un dispositivo pertenece a un workspace operativo.
- Una automatizacion debe tener alcance de workspace o menor.

## 6.3 BusinessIntent

Representa una intencion expresada por usuario, IA, automatizacion o integracion.

Ejemplos:

- "Mantener temperatura comoda".
- "Avisarme si el ESP32 se desconecta".
- "Encender ventilador si sube la temperatura".
- "Enviar resumen diario".

Atributos:

- `intentId`
- `tenantId`
- `workspaceId`
- `requestedBy`
- `source`
- `naturalLanguage`
- `intentType`
- `targetCapability`
- `createdAt`

Invariantes:

- Una intencion no ejecuta nada.
- Toda intencion debe convertirse en decision antes de crear mandato.
- Si la intencion viene de IA, debe marcarse como `aiSuggested=true`.

## 6.4 Decision

Representa el resultado de evaluar una intencion bajo politicas y contexto.

Estados:

- `accepted`
- `rejected`
- `requires_approval`
- `requires_more_context`
- `out_of_scope`

Atributos:

- `decisionId`
- `intentId`
- `tenantId`
- `riskLevel`
- `result`
- `reason`
- `policySnapshot`
- `evidenceRefs`
- `createdAt`

Invariantes:

- Toda decision debe explicar por que.
- Toda decision de riesgo medio/alto debe tener evidencia.
- Una decision aceptada no implica ejecucion directa.

## 6.5 RiskAssessment

Representa la evaluacion de riesgo de una intencion o accion.

Niveles:

- `low`
- `medium`
- `high`
- `blocked`

Factores:

- Accion fisica.
- Duracion.
- Dispositivo.
- Usuario.
- Workspace.
- Horario.
- Frecuencia.
- Impacto.
- Reversibilidad.
- Fuente de la intencion.

Invariantes:

- Riesgo `blocked` no puede generar mandato.
- Riesgo `high` requiere aprobacion explicita.
- Acciones fisicas sin duracion maxima son `blocked`.

## 6.6 ApprovalRequest

Representa una solicitud de aprobacion humana o administrativa.

Atributos:

- `approvalId`
- `decisionId`
- `tenantId`
- `approverRole`
- `expiresAt`
- `status`
- `reason`

Estados:

- `pending`
- `approved`
- `rejected`
- `expired`
- `cancelled`

Invariantes:

- Una aprobacion expirada no puede crear mandato.
- El aprobador no debe ser una IA.
- Acciones fisicas de alto riesgo requieren usuario autorizado.

## 6.7 ExecutionMandate

Representa una orden empresarial autorizada para que otro dominio ejecute.

No es un comando tecnico al dispositivo. Es un mandato de negocio.

Ejemplos:

- Crear automatizacion.
- Ejecutar accion.
- Enviar notificacion.
- Registrar alerta.
- Solicitar analisis IA.
- Publicar integracion.

Atributos:

- `mandateId`
- `decisionId`
- `tenantId`
- `targetDomain`
- `targetCapability`
- `scope`
- `constraints`
- `expiresAt`
- `idempotencyKey`

Invariantes:

- Todo mandato nace de una decision.
- Todo mandato tiene dominio destino.
- Todo mandato tiene expiracion.
- Todo mandato debe ser idempotente.

## 6.8 Policy

Representa una regla empresarial transversal.

Tipos:

- Seguridad.
- Riesgo.
- Plan.
- Cuota.
- Privacidad.
- Integracion.
- Automatizacion.
- IA.
- Edge.

Atributos:

- `policyId`
- `tenantId`
- `name`
- `type`
- `condition`
- `effect`
- `priority`
- `status`

Efectos:

- `allow`
- `deny`
- `require_approval`
- `require_evidence`
- `limit`
- `audit_only`

## 6.9 Evidence

Representa evidencia minima para justificar una decision.

Puede referenciar:

- Eventos.
- Estado de dispositivo.
- Resultado IA.
- Documento de conocimiento.
- Politica.
- Usuario.
- Plan.
- Integracion.

Atributos:

- `evidenceId`
- `sourceDomain`
- `sourceRef`
- `summary`
- `capturedAt`

Invariantes:

- El Core guarda resumen y referencia, no el payload completo.
- Evidencia usada en decisiones debe ser auditable.

## 7. Value Objects del Core

- `TenantId`
- `WorkspaceId`
- `UserRef`
- `DeviceRef`
- `AutomationRef`
- `CapabilityRef`
- `PolicySnapshot`
- `RiskLevel`
- `ApprovalStatus`
- `DecisionResult`
- `MandateScope`
- `BusinessTimeWindow`
- `Quota`
- `Constraint`
- `EvidenceRef`
- `Source`
- `IdempotencyKey`

## 8. Eventos del Core

Los eventos del Core son eventos de negocio, no telemetria cruda.

### Intenciones

- `core.business_intent.received`
- `core.business_intent.classified`
- `core.business_intent.rejected`

### Decisiones

- `core.decision.created`
- `core.decision.accepted`
- `core.decision.rejected`
- `core.decision.requires_approval`
- `core.decision.requires_more_context`

### Riesgo y politicas

- `core.risk.assessed`
- `core.policy.applied`
- `core.policy.violation_detected`
- `core.limit.exceeded`

### Aprobaciones

- `core.approval.requested`
- `core.approval.granted`
- `core.approval.rejected`
- `core.approval.expired`

### Mandatos

- `core.execution_mandate.created`
- `core.execution_mandate.dispatched`
- `core.execution_mandate.expired`
- `core.execution_mandate.cancelled`

### Evidencia

- `core.evidence.attached`
- `core.evidence.insufficient`

## 9. Casos de uso del Core

## 9.1 Evaluar intencion de usuario

Entrada:

- Usuario.
- Tenant.
- Workspace.
- Intencion.
- Contexto minimo.

Flujo:

1. Recibir `BusinessIntent`.
2. Consultar Customer Domain para permisos y plan.
3. Consultar Business Domain para limites y objetivos.
4. Consultar Device/Event/Knowledge si se requiere evidencia.
5. Evaluar politicas.
6. Calcular riesgo.
7. Crear `Decision`.
8. Emitir evento.

Salida:

- Decision aceptada, rechazada o pendiente de aprobacion.

## 9.2 Convertir sugerencia de IA en decision

Entrada:

- Sugerencia IA.
- Usuario/tenant/workspace.
- Evidencia referenciada.

Reglas:

- La IA no puede ser aprobador.
- Toda sugerencia IA debe ser trazable.
- Sugerencias con accion fisica requieren decision del Core.

Salida:

- Rechazo.
- Solicitud de aprobacion.
- Mandato para Automation Domain.

## 9.3 Crear automatizacion empresarial

Entrada:

- Intencion.
- Condicion propuesta.
- Accion propuesta.
- Alcance.

Flujo:

1. Validar permisos.
2. Validar que los dispositivos existen.
3. Validar que la accion esta permitida.
4. Evaluar riesgo.
5. Exigir aprobacion si aplica.
6. Emitir `ExecutionMandate` hacia Automation Domain.

Salida:

- Automatizacion creada por Automation Domain.

## 9.4 Ejecutar accion fisica

Entrada:

- Solicitud de accion.
- DeviceRef.
- Duracion.
- Usuario.

Reglas:

- Dispositivo debe existir.
- Usuario debe tener permiso.
- Duracion debe estar acotada.
- Riesgo alto requiere aprobacion.
- Mandato debe expirar.

Salida:

- Mandato hacia Device Domain o Automation Domain.

## 9.5 Publicar evento hacia integracion externa

Entrada:

- Evento de negocio.
- Integracion destino.
- Tenant.

Reglas:

- Validar consentimiento y politica de datos.
- Filtrar datos sensibles.
- Respetar plan/cuotas.
- Auditar entrega.

Salida:

- Mandato hacia Integration Domain.

## 9.6 Evaluar limite de plan

Entrada:

- Tenant.
- Capacidad solicitada.
- Uso actual.

Reglas:

- Si excede cuota, rechazar o degradar.
- Si requiere upgrade, emitir recomendacion comercial.
- Si es capacidad critica, permitir temporalmente bajo politica especial.

Salida:

- Decision de allow/deny/limit.

## 9.7 Registrar evidencia de decision

Entrada:

- Decision.
- Referencias externas.

Reglas:

- No duplicar payloads grandes.
- No guardar secretos.
- Guardar resumen suficiente.
- Enviar al Audit Domain.

Salida:

- Evidencia asociada a decision.

## 10. Reglas de negocio

1. Ninguna accion fisica se ejecuta sin decision previa.
2. Ninguna decision puede cruzar tenants.
3. Ningun mandato puede existir sin decision.
4. Ningun mandato puede ser infinito; todo mandato expira.
5. Ninguna IA aprueba acciones de alto riesgo.
6. Ninguna automatizacion puede apuntar a dispositivos inexistentes.
7. Ninguna accion de actuador puede omitirse de auditoria.
8. Ninguna integracion externa recibe datos sin politica aplicable.
9. Ningun usuario puede operar fuera de su workspace autorizado.
10. Ningun evento tecnico se convierte en evento de negocio sin clasificacion.
11. Ninguna politica bloqueada puede ser sobreescrita por una sugerencia IA.
12. Ningun cambio de plan/limite aplica retroactivamente sin evento explicito.
13. Toda decision debe ser explicable.
14. Toda aprobacion debe registrar actor, fecha, alcance y evidencia.
15. Todo mandato debe ser idempotente.

## 11. Politicas del Core

## 11.1 Politica de riesgo

```text
Si accion implica actuador fisico
  y duracion no esta acotada
entonces bloquear.

Si accion implica actuador fisico
  y riesgo es alto
entonces requerir aprobacion ADMIN.

Si accion es solo lectura
entonces permitir si usuario tiene permiso.
```

## 11.2 Politica de IA

```text
Si source = AI
  y accion propuesta modifica estado fisico
entonces decision requiere validacion Core.

Si source = AI
  y no hay evidencia suficiente
entonces requires_more_context.

Si prompt contiene secretos detectados
entonces rechazar y auditar.
```

## 11.3 Politica de tenant

```text
Todo comando, evento de negocio, automatizacion y decision debe incluir tenantId.
Si tenant esta suspendido, solo se permiten acciones de lectura y soporte.
Si tenant excede cuota, aplicar limitacion o upgrade path.
```

## 11.4 Politica de integracion

```text
Si integracion externa solicita datos
  validar consentimiento, scope y politica de privacidad.

Si datos contienen PII
  aplicar redaccion o rechazar segun politica.

Toda entrega externa debe auditarse.
```

## 11.5 Politica de automatizacion

```text
Toda automatizacion debe tener:
  owner
  tenantId
  workspaceId
  trigger
  action
  riskLevel
  enabledBy
  createdFrom

Automatizaciones creadas por IA empiezan como proposed o dry_run.
```

## 12. Limites del Core

El Core termina donde empieza la ejecucion especializada.

### Limite con Device Domain

Core decide:

- Si se puede mandar una accion.
- Bajo que restricciones.
- Con que aprobacion.

Device ejecuta:

- Validar estado fisico.
- Enviar comando.
- Recibir ACK.
- Reportar resultado.

### Limite con Event Domain

Core decide:

- Que eventos importan al negocio.
- Que eventos requieren decision.
- Que eventos deben generar mandatos.

Event gestiona:

- Ingesta.
- Persistencia.
- Replay.
- Bus.
- Queries.

### Limite con Automation Domain

Core decide:

- Si una automatizacion puede existir.
- Si requiere aprobacion.
- Que alcance tiene.

Automation ejecuta:

- Parseo tecnico.
- Evaluacion de regla.
- Scheduling.
- Ejecucion tecnica.
- Historial de ejecucion.

### Limite con Customer Domain

Core decide usando:

- Permisos.
- Roles.
- Plan.
- Estado del tenant.

Customer gestiona:

- Usuarios.
- Tenants.
- Membresias.
- Billing state.
- Entitlements.

### Limite con Business Domain

Core coordina:

- Objetivos.
- SLAs.
- Priorizacion.
- Politicas comerciales.

Business define:

- Planes.
- Capacidades contratadas.
- Objetivos operativos.
- Reglas comerciales.

### Limite con AI Domain

Core decide:

- Si una sugerencia IA es aceptable.
- Si requiere aprobacion.
- Si puede convertirse en mandato.

AI produce:

- Respuesta.
- Sugerencia.
- Analisis.
- Resumen.
- Tool proposal.

### Limite con Knowledge Domain

Core usa:

- Evidencia.
- Contexto.
- Preferencias.
- Documentos resumidos.

Knowledge gestiona:

- Embeddings.
- Documentos.
- Memoria.
- RAG.
- Indexacion.

### Limite con Audit Domain

Core decide:

- Que debe auditarse.
- Que evidencia se adjunta.
- Que severidad tiene.

Audit gestiona:

- Registro append-only.
- Retencion.
- Consulta.
- Exportacion.
- Compliance.

### Limite con Integration Domain

Core decide:

- Si una integracion puede recibir/enviar informacion.
- Que datos pueden salir.
- Que cuota aplica.

Integration ejecuta:

- Transformacion.
- Webhook.
- Retry.
- Firma.
- Entrega.
- Conectores.

## 13. Mapa de relaciones

```text
                           Customer Domain
                                 |
                                 | permisos, tenant, plan
                                 v
  AI Domain ---> propuesta ---> Cognitaria Core <--- objetivos --- Business Domain
      |                          /   |   \                         ^
      | contexto requerido      /    |    \ politicas              |
      v                        /     |     \                       |
Knowledge Domain ---> evidencia      |      \                      |
                                     |       \                     |
                                     |        v                    |
                                Audit Domain                      |
                                     ^                            |
                                     | decisiones/evidencia        |
                                     |                            |
Event Domain ---> hechos ----> Cognitaria Core ---- mandato ----> Automation Domain
                                     |                            |
                                     | mandato                    |
                                     v                            |
                                Device Domain                     |
                                     |                            |
                                     | eventos/ack                |
                                     v                            |
                                Event Domain                      |
                                     |
                                     | eventos de negocio autorizados
                                     v
                              Integration Domain
```

## 14. Flujo de ejemplo: IA propone automatizacion

```text
1. Usuario: "Si la temperatura supera 30 grados, prende el ventilador".
2. AI Domain interpreta y propone una automatizacion.
3. Core recibe BusinessIntent con source=AI.
4. Core consulta Customer Domain:
   - usuario pertenece al tenant?
   - tiene permiso?
   - plan permite automatizaciones?
5. Core consulta Device Domain:
   - existe sensor?
   - existe ventilador/relay?
   - comando permitido?
6. Core consulta Event/Knowledge:
   - hay evidencia de temperatura?
   - hay preferencias previas?
7. Core evalua politica:
   - accion fisica
   - requiere duracion maxima
   - riesgo medio/alto
8. Core crea Decision:
   - requires_approval o accepted.
9. Si aprobado:
   - Core emite ExecutionMandate hacia Automation Domain.
10. Automation Domain crea regla.
11. Audit Domain registra decision, aprobacion y mandato.
```

## 15. Flujo de ejemplo: evento critico de dispositivo

```text
1. ESP32 envia sensor.temperature.measured = 38 C.
2. Event Domain persiste el evento.
3. Event Domain publica hecho tecnico.
4. Core clasifica relevancia empresarial:
   - workspace critico?
   - umbral configurado?
   - horario?
5. Core crea BusinessIntent implicita: "mitigar temperatura alta".
6. Core evalua politicas.
7. Core puede:
   - pedir aprobacion
   - crear alerta
   - mandar automatizacion segura
   - rechazar accion fisica si no hay evidencia suficiente.
8. Audit Domain registra.
9. Integration Domain puede enviar notificacion si politica lo permite.
```

## 16. Flujo de ejemplo: integracion externa solicita datos

```text
1. Integration Domain recibe solicitud externa.
2. Core valida tenant, scope, consentimiento y plan.
3. Core decide allow/deny/limit.
4. Si allow, emite mandato con datos permitidos.
5. Integration Domain transforma y entrega.
6. Audit Domain registra entrega externa.
```

## 17. Reglas de dependencia

El Core puede depender conceptualmente de contratos de lectura de otros dominios:

- Customer permissions.
- Business entitlements.
- Device capabilities.
- Event summaries.
- Knowledge evidence.

Los dominios externos no deben modificar estado interno del Core directamente.

Patron recomendado:

```text
External Domain -> Core command/API -> Core decision -> Domain mandate/event
```

No recomendado:

```text
AI Domain -> Automation Domain -> Device Domain
```

Ese flujo salta politicas, aprobacion y auditoria empresarial.

## 18. Anti-Corruption Layer

El Core debe proteger su lenguaje de contratos tecnicos externos.

Ejemplos:

- `device.heartbeat.received` no es decision de negocio.
- `tool.call` no es mandato empresarial.
- `webhook.posted` no es exito de negocio.
- `llm.response` no es aprobacion.
- `mqtt.message` no es evento de dominio.

Traducciones:

| Entrada externa | Traduccion Core |
|---|---|
| Prompt IA | `BusinessIntent` |
| Tool proposal | `DecisionCandidate` |
| Sensor event | `Evidence` o `BusinessSignal` |
| User permission | `Entitlement` |
| Device command | `ExecutionMandate` |
| Webhook request | `IntegrationIntent` |
| Audit log | `EvidenceRef` |

## 19. Matriz de propiedad

| Concepto | Owner |
|---|---|
| Tenant comercial | Customer Domain |
| Tenant como limite de decision | Core |
| Usuario y rol | Customer Domain |
| Permiso aplicado a decision | Core |
| Dispositivo fisico | Device Domain |
| DeviceRef autorizado | Core |
| Evento tecnico | Event Domain |
| Evento de negocio | Core |
| Regla tecnica | Automation Domain |
| Autorizacion de automatizacion | Core |
| Conversacion IA | AI Domain |
| Sugerencia IA aceptable | Core |
| Documento/conocimiento | Knowledge Domain |
| Evidencia resumida | Core |
| Audit trail | Audit Domain |
| Obligacion de auditar | Core |
| Webhook/conector | Integration Domain |
| Permiso de compartir datos | Core |

## 20. Resultado: mapa completo

Cognitaria queda organizada asi:

```text
Core Domain:
  - Cognitaria Core

Supporting Domains:
  - Customer Domain
  - Business Domain
  - Device Domain
  - Automation Domain
  - AI Domain
  - Knowledge Domain
  - Integration Domain

Generic/Critical Domains:
  - Event Domain
  - Audit Domain
```

Relacion principal:

```text
Customer + Business definen quien, que plan y que objetivo.
AI + Knowledge proponen y explican.
Event informa hechos.
Core decide y coordina.
Automation + Device ejecutan capacidades.
Integration comunica hacia fuera.
Audit conserva evidencia.
```

La regla de arquitectura DDD es:

```text
Ningun dominio especializado debe tomar decisiones empresariales transversales.
Toda decision transversal pertenece a Cognitaria Core.
```


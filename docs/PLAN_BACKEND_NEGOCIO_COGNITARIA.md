# Plan backend minimo - Modulo negocio y evidencia Cognitaria

Fecha de referencia: 2 de junio de 2026.

Este documento propone endpoints futuros para capturar entrevistas, pilotos, feedback, evidencias y metricas Fondo Emprender sin implementar todavia un microservicio grande.

## Lectura de arquitectura actual

El backend ya usa Spring Boot con controllers REST bajo `/api/v1`, DTOs, services y repositories. Hay servicios separados para dispositivos, eventos, automatizacion y AI Gateway. Para esta fase conviene evitar una pieza monolitica nueva y crear un modulo minimo cuando se implemente.

## Modulo sugerido

Nombre: `business-service` o `evidence-service`.

Responsabilidad:

- Registrar validacion de mercado.
- Registrar pilotos y metricas.
- Registrar evidencias.
- Registrar feedback no critico.
- Exponer metricas agregadas para presentacion.

No responsabilidad:

- Ejecutar IA.
- Controlar dispositivos.
- Reemplazar `event-service`.
- Gestionar autenticacion completa.
- Guardar credenciales WiFi o secretos.

## Endpoints propuestos

| Metodo | Ruta | Uso | Tabla principal |
| --- | --- | --- | --- |
| `POST` | `/api/v1/business/organizations` | Crear prospecto o cliente. | `organizations` |
| `GET` | `/api/v1/business/organizations` | Listar organizaciones con filtros. | `organizations` |
| `POST` | `/api/v1/business/interviews` | Registrar entrevista. | `customer_interviews` |
| `POST` | `/api/v1/business/pain-points` | Registrar dolor del cliente. | `pain_points` |
| `POST` | `/api/v1/business/pilots` | Crear piloto. | `pilot_projects` |
| `POST` | `/api/v1/business/pilots/{pilotId}/metrics` | Registrar metrica. | `pilot_metrics` |
| `POST` | `/api/v1/business/evidence` | Registrar evidencia o anexo. | `project_evidence` |
| `POST` | `/api/v1/business/feedback` | Registrar feedback. | `feedback_events` |
| `GET` | `/api/v1/business/fondo-emprender/metrics` | Consultar metricas agregadas. | `fondo_emprender_metrics_view` |

## DTOs minimos

### `CustomerInterviewRequest`

Campos: `organizationId`, `contactId`, `segment`, `problemSummary`, `currentWorkflow`, `desiredOutcome`, `willingnessToPay`, `privacyConcerns`, `rawNotes`, `sanitizedNotes`, `interviewer`, `interviewDate`, `usableForAnonymizedLearning`.

Reglas:

- `problemSummary` obligatorio.
- `segment` obligatorio.
- Si `usableForAnonymizedLearning=true`, debe existir consentimiento `ANONYMIZED_LEARNING`.
- `sanitizedNotes` debe existir antes de usar datos para analitica.

### `PilotProjectRequest`

Campos: `organizationId`, `vertical`, `objective`, `successCriteria`, `installedDeviceId`, `localServerType`, `startDate`, `endDate`.

Reglas:

- `successCriteria` debe ser JSON.
- `installedDeviceId` debe existir si se envia.
- No se debe crear piloto sin consentimiento `PILOT`.

### `FeedbackRequest`

Campos: `organizationId`, `userId`, `sourceType`, `sourceEntityType`, `sourceEntityId`, `rating`, `comment`, `sanitizedComment`, `actionTaken`.

Reglas:

- `rating` debe estar en rango definido por producto, por ejemplo 1 a 5.
- `comment` puede ser privado; `sanitizedComment` es el texto apto para aprendizaje.

### `ProjectEvidenceRequest`

Campos: `evidenceType`, `title`, `description`, `relatedEntityType`, `relatedEntityId`, `uri`, `checksum`, `privacyLevel`.

Reglas:

- `uri` no debe contener secretos.
- Evidencias de contratos, fotos de clientes o cartas de intencion deben ser `CONFIDENTIAL`.

## Seguridad y privacidad

- Usar autenticacion de usuario cuando el MVP deje el userId hardcoded.
- Auditar creacion y cambios de registros sensibles.
- No exponer `rawNotes`, `comment` o datos `SENSITIVE` en listados publicos.
- Separar endpoints de escritura operativa de endpoints de reporte.
- No permitir que el ESP32 escriba tablas comerciales.
- Usar `data_consents` como condicion para pilotos, IA y aprendizaje anonimizado.

## Implementacion por etapas

1. Crear solo entities, repositories y controllers CRUD para entrevistas, pilotos, feedback y evidencia.
2. Agregar validaciones de consentimiento.
3. Exponer `fondo_emprender_metrics_view`.
4. Conectar dashboard solo a metricas agregadas.
5. Agregar auditoria y roles.
6. Solo despues crear analitica o sugerencias.

## Decision de esta fase

No se implementa codigo backend en esta fase. El repositorio ya tiene controllers REST y servicios suficientes para tomar como patron, pero el valor inmediato esta en dejar la base de datos y la documentacion listas para la presentacion y para una implementacion futura controlada.


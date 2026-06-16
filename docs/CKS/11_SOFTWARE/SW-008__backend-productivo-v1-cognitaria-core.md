# SW-008 Backend productivo v1 - Cognitaria Core Service

## Metadatos

| Campo | Valor |
|---|---|
| ID documental | SW-008 |
| Dominio CKS | 11_SOFTWARE |
| Fecha de referencia | 2026-06-03 |
| Responsable principal | Principal Software Architect |
| Corresponsables | Java Enterprise Architect, Spring Boot Expert, CTO |
| Estado | Borrador arquitectonico listo para implementacion |
| Version | v01 |
| Alcance | Primera version productiva backend de Maximo Core |

## 1. Decision arquitectonica

La primera version productiva del backend debe implementarse como `cognitaria-core-service`: un servicio Spring Boot Java 21 con arquitectura modular por bounded contexts. Es un modular monolith productivo, disenado para extraer microservicios despues sin reescribir dominio.

No incluye IA avanzada, agentes, entrenamiento de modelos, embeddings ni automatizacion autonoma. Solo deja la base para gestionar:

- clientes.
- dispositivos.
- eventos.
- entrevistas.
- pilotos.
- cartas de intencion.
- evidencias.
- aprendizajes.

Principio rector:

```text
Primero dominio limpio, contratos API, eventos y trazabilidad. Despues integraciones, IA y escala.
```

## 2. Modulos

| Modulo | Responsabilidad | Estado v1 |
|---|---|---|
| `cognitaria-core-service` | Backend productivo v1 con contexts internos | Nuevo modulo base |
| `shared` | DTOs/objetos compartidos existentes | Reutilizable con cuidado |
| `device-service` | Servicio MVP existente de dispositivos | Referencia / posible extraccion futura |
| `event-service` | Servicio MVP existente de eventos | Referencia / posible extraccion futura |
| `automation-service` | Servicio MVP existente de reglas | Fuera de alcance v1 productivo base |
| `ai-service` / `ai-gateway` | IA y gateway actual | Fuera de alcance para este diseno |

Recomendacion: implementar la v1 en `cognitaria-core-service` aunque existan servicios MVP. Eso evita distribuir prematuramente un dominio que aun esta madurando.

## 3. Bounded contexts

| Context | Lenguaje ubicuo | Responsabilidad |
|---|---|---|
| Customer | cliente, contacto, consentimiento, segmento | Gestion comercial y legal minima de clientes |
| Device | dispositivo, firmware, estado, asignacion | Registro y estado operacional de dispositivos |
| Event | evento, payload, fuente, correlacion | Captura y consulta de eventos append-only |
| Validation | entrevista, piloto, carta, evidencia | Validacion de mercado y traccion |
| Knowledge | aprendizaje, observacion, feedback | Memoria de aprendizajes accionables |
| Audit | auditoria, actor, cambio, recurso | Trazabilidad transversal |
| Shared Kernel | ids, privacidad, tiempo, eventos de dominio | Conceptos comunes sin logica de negocio pesada |

## 4. Entidades, value objects y aggregate roots

### Customer Context

| Tipo | Elementos |
|---|---|
| Aggregate root | `CustomerAccount` |
| Entidades | `Organization`, `CustomerContact`, `DataConsent` |
| Value objects | `OrganizationId`, `ContactId`, `EmailAddress`, `PhoneNumber`, `ConsentScope`, `PrivacyLevel`, `CustomerStatus`, `CustomerSegment` |
| Invariantes | Un cliente no puede activar piloto sin organizacion valida; un contacto sin consentimiento no puede recibir comunicaciones; un dato confidencial debe tener privacidad explicita |

### Device Context

| Tipo | Elementos |
|---|---|
| Aggregate root | `DeviceAggregate` |
| Entidades | `Device`, `DeviceAssignment`, `DeviceHealthSnapshot` |
| Value objects | `DeviceId`, `DeviceType`, `FirmwareVersion`, `DeviceStatus`, `LocationLabel`, `SignalStrength`, `BatteryLevel` |
| Invariantes | Un dispositivo debe tener `deviceId` estable; un dispositivo retirado no acepta eventos operativos; una asignacion debe tener cliente o piloto valido |

### Event Context

| Tipo | Elementos |
|---|---|
| Aggregate root | `EventStream` |
| Entidades | `EventRecord`, `EventSnapshot` |
| Value objects | `EventId`, `EventType`, `EventPayload`, `EventSource`, `CorrelationId`, `OccurredAt` |
| Invariantes | Los eventos son append-only; todo evento debe tener fuente, tiempo, tipo y correlacion; no se corrige un evento sobrescribiendolo |

### Validation Context

| Tipo | Elementos |
|---|---|
| Aggregate roots | `Interview`, `PilotProject`, `LetterOfIntent`, `EvidenceRecord` |
| Entidades | `InterviewAnswer`, `PainPoint`, `PilotMetric`, `PilotMilestone`, `EvidenceReview` |
| Value objects | `InterviewId`, `PilotId`, `LetterId`, `EvidenceId`, `Money`, `Vertical`, `PilotStatus`, `EvidenceType`, `EvidenceChecksum` |
| Invariantes | Un piloto debe tener objetivo y criterios de exito; una carta debe tener organizacion asociada; una evidencia validada debe tener checksum o URI |

### Knowledge Context

| Tipo | Elementos |
|---|---|
| Aggregate roots | `LearningRecord`, `FeedbackRecord` |
| Entidades | `LearningObservation`, `KnowledgeLink` |
| Value objects | `LearningId`, `FeedbackId`, `KnowledgeType`, `ConfidenceScore`, `ReviewStatus`, `SourceRef`, `TagCode` |
| Invariantes | Un aprendizaje debe tener fuente; un aprendizaje para uso futuro debe estar revisado; un feedback sensible debe tener comentario sanitizado |

### Audit Context

| Tipo | Elementos |
|---|---|
| Aggregate root | `AuditRecord` |
| Entidades | `AuditChange` |
| Value objects | `ActorId`, `ResourceRef`, `AuditAction`, `IpAddress`, `UserAgent`, `TraceId` |
| Invariantes | Auditoria es append-only; todo cambio critico debe registrar actor, recurso, accion y tiempo |

## 5. Servicios de dominio

| Servicio | Context | Responsabilidad |
|---|---|---|
| `ConsentPolicyService` | Customer | Validar alcance de tratamiento de datos |
| `DeviceAssignmentPolicy` | Device | Validar asignacion de dispositivo a cliente/piloto |
| `EventClassificationService` | Event | Clasificar evento tecnico vs negocio |
| `PilotEligibilityService` | Validation | Determinar si un cliente puede iniciar piloto |
| `EvidenceValidationService` | Validation | Validar metadatos minimos de evidencia |
| `LearningCapturePolicy` | Knowledge | Validar si una observacion puede convertirse en aprendizaje |
| `AuditPolicyService` | Audit | Determinar acciones auditables |

## 6. Repositorios

Los repositorios de dominio son interfaces; JPA vive en infraestructura.

| Repositorio de dominio | Aggregate |
|---|---|
| `CustomerAccountRepository` | `CustomerAccount` |
| `DeviceAggregateRepository` | `DeviceAggregate` |
| `EventStreamRepository` | `EventStream` / `EventRecord` |
| `InterviewRepository` | `Interview` |
| `PilotProjectRepository` | `PilotProject` |
| `LetterOfIntentRepository` | `LetterOfIntent` |
| `EvidenceRecordRepository` | `EvidenceRecord` |
| `LearningRecordRepository` | `LearningRecord` |
| `FeedbackRecordRepository` | `FeedbackRecord` |
| `AuditRecordRepository` | `AuditRecord` |

## 7. Servicios de aplicacion y casos de uso

| Use case | Context | Entrada | Salida |
|---|---|---|---|
| `CreateCustomerAccountUseCase` | Customer | `CreateCustomerRequest` | `CustomerResponse` |
| `RegisterCustomerContactUseCase` | Customer | `CreateContactRequest` | `ContactResponse` |
| `GrantDataConsentUseCase` | Customer | `GrantConsentRequest` | `ConsentResponse` |
| `RegisterDeviceUseCase` | Device | `RegisterDeviceRequest` | `DeviceResponse` |
| `AssignDeviceUseCase` | Device | `AssignDeviceRequest` | `DeviceAssignmentResponse` |
| `RecordEventUseCase` | Event | `RecordEventRequest` | `EventResponse` |
| `CreateInterviewUseCase` | Validation | `CreateInterviewRequest` | `InterviewResponse` |
| `CreatePilotUseCase` | Validation | `CreatePilotRequest` | `PilotResponse` |
| `RegisterLetterOfIntentUseCase` | Validation | `CreateLetterRequest` | `LetterResponse` |
| `RegisterEvidenceUseCase` | Validation | `CreateEvidenceRequest` | `EvidenceResponse` |
| `CaptureLearningUseCase` | Knowledge | `CaptureLearningRequest` | `LearningResponse` |
| `RegisterFeedbackUseCase` | Knowledge | `CreateFeedbackRequest` | `FeedbackResponse` |

## 8. DTOs

### Request DTOs

- `CreateCustomerRequest`
- `CreateContactRequest`
- `GrantConsentRequest`
- `RegisterDeviceRequest`
- `AssignDeviceRequest`
- `RecordEventRequest`
- `CreateInterviewRequest`
- `CreatePilotRequest`
- `CreateLetterRequest`
- `CreateEvidenceRequest`
- `CaptureLearningRequest`
- `CreateFeedbackRequest`

### Response DTOs

- `CustomerResponse`
- `ContactResponse`
- `ConsentResponse`
- `DeviceResponse`
- `DeviceAssignmentResponse`
- `EventResponse`
- `InterviewResponse`
- `PilotResponse`
- `LetterResponse`
- `EvidenceResponse`
- `LearningResponse`
- `FeedbackResponse`

### Reglas DTO

- DTOs no contienen logica de dominio.
- DTOs REST no son entidades JPA.
- DTOs de entrada usan Jakarta Validation.
- DTOs de salida no exponen datos sensibles innecesarios.
- Mappers viven en application o interfaces, no en domain.

## 9. APIs

Base path: `/api/v1`.

| Recurso | Metodo | Path | Use case |
|---|---|---|---|
| Clientes | `POST` | `/customers` | Crear cliente |
| Clientes | `GET` | `/customers/{customerId}` | Consultar cliente |
| Contactos | `POST` | `/customers/{customerId}/contacts` | Registrar contacto |
| Consentimientos | `POST` | `/customers/{customerId}/consents` | Registrar consentimiento |
| Dispositivos | `POST` | `/devices` | Registrar dispositivo |
| Dispositivos | `GET` | `/devices/{deviceId}` | Consultar dispositivo |
| Asignaciones | `POST` | `/devices/{deviceId}/assignments` | Asignar dispositivo |
| Eventos | `POST` | `/events` | Registrar evento |
| Eventos | `GET` | `/events?deviceId=&eventType=&from=&to=` | Consultar eventos |
| Entrevistas | `POST` | `/interviews` | Crear entrevista |
| Pilotos | `POST` | `/pilots` | Crear piloto |
| Cartas | `POST` | `/letters-of-intent` | Registrar carta |
| Evidencias | `POST` | `/evidence` | Registrar evidencia |
| Aprendizajes | `POST` | `/learnings` | Capturar aprendizaje |
| Feedback | `POST` | `/feedback` | Registrar feedback |

API First:

- El contrato OpenAPI debe existir antes de implementar controladores.
- Los controladores solo adaptan HTTP a use cases.
- Los codigos HTTP deben ser consistentes: `201`, `200`, `400`, `401`, `403`, `404`, `409`, `422`.

## 10. Eventos de dominio

| Evento | Context | Cuando ocurre |
|---|---|---|
| `CustomerAccountCreated` | Customer | Cliente creado |
| `CustomerContactRegistered` | Customer | Contacto agregado |
| `DataConsentGranted` | Customer | Consentimiento otorgado |
| `DataConsentRevoked` | Customer | Consentimiento revocado |
| `DeviceRegistered` | Device | Dispositivo registrado |
| `DeviceAssigned` | Device | Dispositivo asignado a cliente o piloto |
| `DeviceStatusChanged` | Device | Estado operacional cambia |
| `EventRecorded` | Event | Evento aceptado y persistido |
| `InterviewCreated` | Validation | Entrevista creada |
| `PainPointIdentified` | Validation | Dolor identificado |
| `PilotCreated` | Validation | Piloto creado |
| `PilotStatusChanged` | Validation | Estado de piloto cambia |
| `LetterOfIntentRegistered` | Validation | Carta registrada |
| `EvidenceRegistered` | Validation | Evidencia registrada |
| `EvidenceValidated` | Validation | Evidencia validada |
| `FeedbackRegistered` | Knowledge | Feedback recibido |
| `LearningCaptured` | Knowledge | Aprendizaje capturado |
| `AuditRecordCreated` | Audit | Registro auditable generado |

Eventos listos para event-driven:

- Publicacion interna por `ApplicationEventPublisher` en v1.
- Persistencia futura por outbox.
- Enrutamiento futuro a broker sin cambiar dominio.

## 11. Estructura Java 21 + Spring Boot

```text
backend/cognitaria-core-service/
  pom.xml
  src/main/java/com/cognitaria/maximo/core/
    CognitariaCoreServiceApplication.java
    sharedkernel/
      domain/
        AggregateRoot.java
        DomainEvent.java
        EntityId.java
        ValueObject.java
      value/
      event/
    customer/
      domain/
        model/
        valueobject/
        event/
        repository/
        service/
      application/
        port/in/
        port/out/
        usecase/
        dto/
        mapper/
      infrastructure/
        persistence/jpa/entity/
        persistence/jpa/repository/
        persistence/mapper/
      interfaces/
        rest/controller/
        rest/dto/
    device/
    event/
    validation/
    knowledge/
    audit/
    platform/
      config/
      error/
      security/
      observability/
      messaging/outbox/
  src/main/resources/
    application.yml
    openapi/cognitaria-core-v1.yaml
  src/test/java/com/cognitaria/maximo/core/
```

Cada bounded context repite las capas `domain`, `application`, `infrastructure` e `interfaces`.

## 12. Reglas Clean Architecture

1. `domain` no depende de Spring, JPA, HTTP ni Jackson.
2. `application` depende de `domain`, define puertos y casos de uso.
3. `infrastructure` implementa puertos con JPA, mensajeria y configuracion.
4. `interfaces` contiene REST controllers y DTOs HTTP.
5. Las dependencias apuntan hacia adentro.
6. Los aggregate roots protegen invariantes.
7. Los domain events se crean en dominio y se publican desde aplicacion.
8. No se comparten entidades JPA entre bounded contexts.
9. No se expone `Map<String,Object>` salvo payload de eventos controlado.
10. Toda operacion critica genera auditoria.

## 13. Preparacion microservices ready

| Decision v1 | Extraccion futura |
|---|---|
| Contexts por paquete | Contexts a microservicios |
| Repositorios por aggregate | Base propia por servicio |
| Eventos de dominio | Eventos integracion por broker |
| OpenAPI por recurso | Contratos por servicio |
| Outbox preparado | Kafka/RabbitMQ/NATS |
| Shared Kernel pequeno | Libreria comun versionada |

## 14. Entregables creados

- Modulo Maven: `backend/cognitaria-core-service`.
- Documento de arquitectura: `docs/CKS/11_SOFTWARE/SW-008__backend-productivo-v1-cognitaria-core.md`.
- Contrato OpenAPI inicial: `backend/cognitaria-core-service/src/main/resources/openapi/cognitaria-core-v1.yaml`.
- Estructura de paquetes Clean Architecture para los bounded contexts v1.

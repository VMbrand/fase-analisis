# Cognitaria Enterprise Architecture

Version: 1.0  
Base: Proyecto Maximo / JARVIS  
Fecha: 2026-06-02  
Rol: Arquitectura enterprise

## 1. Vision

Cognitaria es la evolucion enterprise de Proyecto Maximo: una plataforma cognitiva para IoT, automatizacion, IA, dispositivos edge y experiencia web/movil.

La base actual ya existe:

- Microservicios Spring Boot: `device-service`, `event-service`, `automation-service`, `user-service`, `ai-service`, `ai-gateway`.
- Frontend React: `frontend/jarvis-web`.
- Context layer: `context/`.
- Firmware ESP32: `esp32/firmware`.
- Simulador: `tools/simulator`.
- Stack local: Docker Compose, MySQL, Nginx, Ollama.

La arquitectura objetivo no reemplaza esa base. La ordena en dominios, contratos, eventos, seguridad, observabilidad y capas de despliegue para escalar desde 1 usuario hasta 1 millon.

Regla central:

```text
La IA razona.
El backend valida.
El usuario controla.
El sistema audita.
El dispositivo ejecuta solo lo permitido.
```

## 2. Principios de arquitectura

1. Dominio antes que tecnologia.
2. APIs y eventos versionados desde el MVP.
3. Servicios stateless cuando sea posible.
4. Bases de datos por dominio cuando el volumen lo justifique.
5. Event-driven para IoT, automatizacion y analitica.
6. Zero Trust para usuarios, servicios y dispositivos.
7. Observabilidad desde el primer despliegue.
8. IA desacoplada por proveedor, modelo, costo, riesgo y latencia.
9. Edge computing para reducir latencia, costo y dependencia de red.
10. Migracion incremental: Compose -> Kubernetes regional -> multi-region.

## 3. Dominios enterprise

### 3.1 Identity and Access

Responsabilidad:

- Usuarios.
- Organizaciones.
- Tenants.
- Roles.
- Permisos.
- Sesiones.
- API keys.
- SSO enterprise.

Entidad principal:

- `User`
- `Organization`
- `Tenant`
- `Role`
- `Permission`
- `Session`
- `ApiToken`
- `DeviceCredential`

Servicio base:

- Actual: `user-service`.
- Futuro: `identity-service` o integracion con IdP externo.

### 3.2 Device and Fleet Management

Responsabilidad:

- Registro de ESP32 y otros dispositivos.
- Estado, firmware, ubicacion, health.
- Provisionamiento.
- Rotacion de credenciales.
- Device shadow.
- OTA updates.

Servicio base:

- Actual: `device-service`.
- Futuro: `fleet-service` para grandes volumenes.

### 3.3 Event Ingestion and Event Store

Responsabilidad:

- Ingesta de eventos desde ESP32, app movil, web, simulador y servicios.
- Validacion de schema.
- Persistencia inmutable.
- Publicacion al bus.
- Replay.
- Auditoria tecnica.

Servicio base:

- Actual: `event-service`.
- Futuro: `ingestion-service` + `event-store-service`.

### 3.4 Automation and Rules

Responsabilidad:

- Reglas declarativas.
- Evaluacion de condiciones.
- Ejecucion de acciones permitidas.
- Orquestacion de dispositivos.
- Dry-run.
- Historial de ejecuciones.

Servicio base:

- Actual: `automation-service`.
- Futuro: `rule-service`, `workflow-service`, `action-service`.

### 3.5 Cognitive AI

Responsabilidad:

- Chat cognitivo.
- Razonamiento contextual.
- Tools seguras.
- Memoria.
- Proveedores IA.
- RAG.
- Analisis de eventos.
- Sugerencias de automatizacion.

Servicio base:

- Actual: `ai-gateway`.
- Futuro: `ai-orchestrator`, `memory-service`, `model-router`, `rag-service`, `agent-service`.

### 3.6 Context and Knowledge

Responsabilidad:

- Contexto del proyecto.
- Conocimiento por tenant.
- Documentacion.
- Preferencias.
- Politicas.
- Memoria larga.
- Embeddings.

Base actual:

- `context/`.

Futuro:

- `knowledge-service`.
- Vector database.
- Object storage para documentos.

### 3.7 Notification and Communication

Responsabilidad:

- Push movil.
- Email.
- SMS/WhatsApp.
- Webhooks.
- Alertas.
- Escalamiento de incidentes.

Servicio futuro:

- `notification-service`.

### 3.8 Analytics and Learning

Responsabilidad:

- Agregados de eventos.
- Tendencias.
- Patrones.
- Forecasting.
- Deteccion de anomalias.
- Dashboards empresariales.
- Evaluacion de automatizaciones.

Servicio futuro:

- `analytics-service`.
- `learning-service`.

### 3.9 Edge Runtime

Responsabilidad:

- Procesamiento local.
- Cache de reglas.
- Encolado offline.
- Inferencia ligera.
- Gateway local para ESP32.
- Sincronizacion cloud.

Componentes futuros:

- `edge-gateway`.
- `edge-agent`.
- `edge-rule-engine`.

### 3.10 Platform Operations

Responsabilidad:

- Observabilidad.
- CI/CD.
- Feature flags.
- Configuracion.
- Secretos.
- SRE.
- Compliance.

Componentes:

- API Gateway.
- Service mesh.
- OpenTelemetry.
- Prometheus/Grafana o backend administrado.
- Secret manager.
- GitOps.

## 4. Arquitectura objetivo

```text
                         Cognitaria

  Web App        Mobile App        CLI        External APIs
    |               |              |              |
    +---------------+--------------+--------------+
                    |
              API Gateway / WAF
                    |
        +-----------+------------+
        |                        |
  Identity/Auth              BFF Layer
        |                        |
        +------------+-----------+
                     |
  +------------------+---------------------------------------------+
  |                                                                |
  |  Device/Fleet  Event Ingestion  Automation  AI Orchestrator    |
  |      |              |              |             |             |
  |      |              v              |             v             |
  |      |          Event Bus <--------+       Memory/RAG/Tools     |
  |      |              |                            |             |
  |      v              v                            v             |
  |  Device DB      Event Store                 Vector DB          |
  |                 Time Series DB              AI Audit DB        |
  |                                                                |
  +------------------+---------------------------------------------+
                     |
             Notification / Integrations
                     |
      +--------------+---------------+
      |                              |
  Edge Gateway                    Cloud Providers
      |
  ESP32 / Sensors / Actuators
```

## 5. Microservicios propuestos

### MVP actual

| Servicio | Estado | Responsabilidad |
|---|---|---|
| `ai-gateway` | Actual | Entrada cognitiva, tools, contexto, proveedores IA |
| `event-service` | Actual | Recibir, validar y persistir eventos |
| `device-service` | Actual | Registro y estado de dispositivos |
| `automation-service` | Actual | Reglas y acciones |
| `user-service` | Parcial | Usuarios y auth |
| `ai-service` | Legacy/scaffold | Proxy IA secundario |
| `frontend/jarvis-web` | Actual | UI web cognitiva |

### Servicios enterprise

| Servicio | Cuando aparece | Motivo |
|---|---:|---|
| `identity-service` | 1.000 usuarios | Auth real, roles, sesiones, organizaciones |
| `tenant-service` | 1.000 usuarios | Multi-tenant y aislamiento |
| `api-gateway` | 1.000 usuarios | Rate limit, auth central, routing |
| `iot-ingestion-service` | 1.000 usuarios | Separar trafico IoT del REST normal |
| `fleet-service` | 100.000 usuarios | Gestion masiva de dispositivos |
| `device-shadow-service` | 100.000 usuarios | Estado deseado/real por dispositivo |
| `command-service` | 100.000 usuarios | Comandos seguros a dispositivos |
| `notification-service` | 1.000 usuarios | Alertas y push |
| `analytics-service` | 100.000 usuarios | Agregados, tendencias, reportes |
| `learning-service` | 100.000 usuarios | Patrones, feedback, recomendaciones |
| `memory-service` | 1.000 usuarios | Memoria persistente separada |
| `rag-service` | 100.000 usuarios | Busqueda semantica y conocimiento |
| `model-router` | 100.000 usuarios | Routing por proveedor, costo, SLA |
| `edge-gateway-service` | 100.000 usuarios | Gestion de gateways locales |
| `audit-service` | 1.000 usuarios | Auditoria centralizada |
| `billing-service` | 100.000 usuarios | Planes, cuotas, costos IA/IoT |
| `integration-service` | 100.000 usuarios | Webhooks, terceros, conectores |

## 6. Eventos

### 6.1 Convencion

Todos los eventos deben ser versionados:

```json
{
  "eventId": "evt_01H...",
  "eventType": "device.telemetry.received",
  "schemaVersion": "1.0",
  "tenantId": "tenant_001",
  "userId": "user_001",
  "deviceId": "esp32_01",
  "occurredAt": "2026-06-02T23:00:00Z",
  "producer": "esp32|web|mobile|service",
  "payload": {},
  "metadata": {
    "traceId": "trace_...",
    "sourceIp": "..."
  }
}
```

### 6.2 Catalogo de eventos

#### Identidad

- `identity.user.registered`
- `identity.user.logged_in`
- `identity.user.role_changed`
- `identity.api_key.created`
- `identity.api_key.revoked`

#### Dispositivos

- `device.registered`
- `device.heartbeat.received`
- `device.status.changed`
- `device.firmware.update_requested`
- `device.firmware.update_completed`
- `device.credential.rotated`
- `device.shadow.updated`

#### Telemetria

- `device.telemetry.received`
- `sensor.temperature.measured`
- `sensor.humidity.measured`
- `sensor.motion.detected`
- `sensor.audio.received`
- `sensor.button.pressed`

#### Automatizacion

- `automation.rule.created`
- `automation.rule.enabled`
- `automation.rule.disabled`
- `automation.rule.evaluated`
- `automation.action.proposed`
- `automation.action.confirmed`
- `automation.action.executed`
- `automation.action.rejected`
- `automation.action.failed`

#### IA

- `ai.chat.requested`
- `ai.chat.completed`
- `ai.tool.requested`
- `ai.tool.approved`
- `ai.tool.rejected`
- `ai.provider.failed`
- `ai.memory.updated`
- `ai.suggestion.created`
- `ai.suggestion.accepted`
- `ai.suggestion.rejected`

#### Edge

- `edge.gateway.registered`
- `edge.gateway.online`
- `edge.gateway.offline`
- `edge.rule.synced`
- `edge.offline_queue.flushed`

#### Auditoria

- `audit.action.logged`
- `security.policy.violated`
- `security.rate_limit.exceeded`
- `security.device_auth.failed`

### 6.3 Bus de eventos

Ruta de evolucion:

```text
MVP local:
  Spring events + MySQL event table

1.000 usuarios:
  Redis Streams o RabbitMQ

100.000 usuarios:
  Kafka / Event Hubs / Pub/Sub administrado

1 millon:
  Kafka multi-cluster o event streaming administrado multi-region
```

Topics sugeridos:

- `cognitaria.identity.v1`
- `cognitaria.devices.v1`
- `cognitaria.telemetry.v1`
- `cognitaria.automation.v1`
- `cognitaria.ai.v1`
- `cognitaria.audit.v1`
- `cognitaria.edge.v1`

## 7. APIs

### 7.1 Principios

- REST para CRUD y operaciones simples.
- WebSocket/SSE para tiempo real en dashboard.
- MQTT para dispositivos IoT.
- gRPC solo para llamadas internas de baja latencia si se justifica.
- OpenAPI obligatorio para APIs publicas.
- Versionado por URL o header: `/api/v1`.
- Idempotency keys para comandos y pagos.
- Correlation ID en cada request.

### 7.2 API Gateway

Entrada unica:

```text
https://api.cognitaria.com/api/v1
```

Responsabilidades:

- TLS.
- WAF.
- JWT validation.
- API key validation.
- Rate limiting.
- Routing.
- CORS.
- Request ID.
- Quotas por tenant.

### 7.3 BFF

Separar experiencia por cliente:

- `web-bff`: dashboard web.
- `mobile-bff`: app movil.
- `device-bff` o `iot-ingestion`: dispositivos.

Esto evita que mobile y web dependan directamente de todos los microservicios.

### 7.4 APIs principales

#### Identity

```text
POST /api/v1/auth/register
POST /api/v1/auth/login
POST /api/v1/auth/refresh
POST /api/v1/auth/logout
GET  /api/v1/me
GET  /api/v1/organizations
POST /api/v1/organizations/{orgId}/members
```

#### Devices

```text
POST /api/v1/devices
GET  /api/v1/devices
GET  /api/v1/devices/{deviceId}
PATCH /api/v1/devices/{deviceId}
GET  /api/v1/devices/{deviceId}/health
GET  /api/v1/devices/{deviceId}/shadow
PATCH /api/v1/devices/{deviceId}/shadow
POST /api/v1/devices/{deviceId}/commands
```

#### Events

```text
POST /api/v1/events
GET  /api/v1/events
GET  /api/v1/events/{eventId}
GET  /api/v1/events/stream
```

#### Automation

```text
POST /api/v1/automations
GET  /api/v1/automations
GET  /api/v1/automations/{automationId}
PATCH /api/v1/automations/{automationId}
POST /api/v1/automations/{automationId}/enable
POST /api/v1/automations/{automationId}/disable
GET  /api/v1/automations/{automationId}/executions
```

#### AI

```text
POST /api/v1/ai/chat
POST /api/v1/ai/tools/call
GET  /api/v1/ai/tools/available
POST /api/v1/ai/automation/create-from-intent
POST /api/v1/ai/analyze/device
POST /api/v1/ai/memory/query
GET  /api/v1/ai/providers/status
```

#### Mobile

```text
GET  /api/v1/mobile/home
GET  /api/v1/mobile/devices
POST /api/v1/mobile/chat
POST /api/v1/mobile/push-token
GET  /api/v1/mobile/notifications
```

#### Edge

```text
POST /api/v1/edge/gateways/register
POST /api/v1/edge/gateways/{gatewayId}/heartbeat
GET  /api/v1/edge/gateways/{gatewayId}/rules
POST /api/v1/edge/gateways/{gatewayId}/sync
POST /api/v1/edge/gateways/{gatewayId}/events/batch
```

## 8. Seguridad

### 8.1 Modelo Zero Trust

Cada actor se autentica:

- Usuario: OIDC/OAuth2, JWT corto, refresh token.
- Servicio: mTLS o workload identity.
- Dispositivo: device credential unica, rotacion, allowlist.
- Edge gateway: certificado, registro y attestation cuando aplique.

Cada accion se autoriza:

- RBAC para roles simples.
- ABAC para condiciones: tenant, dispositivo, ubicacion, riesgo, hora.
- Politicas para tools de IA.

### 8.2 Roles base

| Rol | Uso |
|---|---|
| `VIEWER` | Lectura de estado, eventos, dashboard |
| `OPERATOR` | Operacion diaria, crear automatizaciones seguras |
| `ADMIN` | Gestion de dispositivos, usuarios, acciones fisicas confirmadas |
| `TENANT_OWNER` | Administracion de organizacion |
| `SUPPORT` | Soporte con acceso temporal y auditado |
| `SERVICE_ACCOUNT` | Integraciones maquina a maquina |

### 8.3 Seguridad IA

Controles obligatorios:

- Tool registry con allowlist.
- Risk level por tool.
- Confirmacion para acciones fisicas.
- Duracion maxima para actuadores.
- Dry-run para reglas creadas por lenguaje natural.
- Auditoria de prompt, tool call, decision y resultado.
- Separacion entre respuesta IA y ejecucion real.
- Redaccion de secretos antes de enviar contexto a modelos externos.
- Presupuesto de tokens por tenant.
- Circuit breaker por proveedor.

### 8.4 Seguridad ESP32

MVP:

- API key por dispositivo.
- `deviceId` fijo.
- HTTPS cuando salga de red local.
- Validacion de schema.
- Replay protection basico con timestamp/nonce.

Enterprise:

- Credencial unica por dispositivo.
- Provisionamiento seguro.
- Certificados por dispositivo cuando sea viable.
- Rotacion.
- OTA firmada.
- Device shadow.
- Comandos cloud-to-device con expiracion.
- Lista de comandos permitidos por firmware.

### 8.5 Datos sensibles

No guardar en memoria IA:

- Passwords.
- Tokens.
- API keys.
- Secretos de WiFi.
- Datos personales innecesarios.

Guardar solo:

- Preferencias operativas.
- Decisiones auditables.
- Patrones anonimizados o asociados al tenant.
- Resumenes, no secretos.

## 9. Observabilidad

### 9.1 Senales

La plataforma debe emitir:

- Logs estructurados.
- Metricas.
- Trazas distribuidas.
- Eventos de auditoria.
- Eventos de negocio.

### 9.2 Correlacion

Cada request y evento debe incluir:

- `traceId`
- `spanId`
- `correlationId`
- `tenantId`
- `userId` si aplica
- `deviceId` si aplica
- `sessionId` si aplica

### 9.3 Metricas clave

#### Plataforma

- Request rate.
- Error rate.
- Latencia p50/p95/p99.
- Saturacion CPU/memoria.
- Database connections.
- Queue lag.
- Event ingestion rate.

#### IA

- Latencia por proveedor/modelo.
- Tokens de entrada/salida.
- Costo estimado por tenant.
- Tool calls por conversacion.
- Tool rejection rate.
- Provider fallback rate.
- Hallucination/safety incidents reportados.

#### IoT

- Heartbeats por minuto.
- Dispositivos online/offline.
- Eventos por dispositivo.
- Command success rate.
- Command latency.
- Firmware versions.
- OTA success/failure.

#### Producto

- Usuarios activos.
- Automatizaciones activas.
- Sugerencias aceptadas/rechazadas.
- Eventos procesados.
- Incidentes evitados.

### 9.4 Stack recomendado

MVP:

- Spring Actuator.
- Logs JSON.
- Prometheus + Grafana local.

1.000 usuarios:

- OpenTelemetry SDK.
- OpenTelemetry Collector.
- Prometheus/Grafana o backend administrado.

100.000 usuarios:

- Trazas distribuidas con sampling.
- Alertas SLO.
- Dashboards por tenant.
- Centralizacion de logs.

1 millon:

- Observabilidad multi-region.
- Sampling adaptativo.
- Error budget.
- Runbooks.
- On-call.

## 10. Bases de datos

### 10.1 MVP actual

MySQL sirve para:

- Usuarios.
- Dispositivos.
- Eventos.
- Automatizaciones.
- Auditoria.
- Memoria inicial.

Es correcto para MVP y primeras pruebas.

### 10.2 Arquitectura de datos objetivo

| Necesidad | Base recomendada | Motivo |
|---|---|---|
| Transaccional | PostgreSQL o MySQL administrado | Usuarios, tenants, reglas, permisos |
| Eventos inmutables | Event store + object storage | Replay y auditoria |
| Telemetria alta frecuencia | Time-series DB | Consultas por tiempo y agregados |
| Cache/sesiones | Redis | STM, rate limits, locks, cache |
| Busqueda semantica | Vector DB | RAG, memoria, contexto |
| Archivos/audio/imagenes | Object storage | Bajo costo y escalabilidad |
| Auditoria enterprise | Append-only audit store | Compliance |
| Analitica | Warehouse/Lakehouse | Reportes y ML |

### 10.3 Particionado

Desde 1.000 usuarios:

- Particionar eventos por fecha.
- Indices por `tenantId`, `deviceId`, `eventType`, `occurredAt`.
- Retencion configurable.

Desde 100.000 usuarios:

- Separar DB por dominio.
- Read replicas.
- Archive de eventos frios.
- Agregados materializados.

Desde 1 millon:

- Sharding por tenant o region.
- Multi-region read replicas.
- Data residency por pais/region.
- Lakehouse para historicos.

## 11. Integraciones

### 11.1 Integraciones de IA

- OpenAI.
- Ollama local.
- Azure OpenAI si el cliente requiere entorno enterprise.
- Modelos open source servidos internamente.
- Proveedores alternos por fallback.

### 11.2 Integraciones IoT

- MQTT broker.
- Azure IoT Hub / AWS IoT Core / MQTT broker administrado segun nube elegida.
- Webhooks.
- Home Assistant.
- Matter/Thread a futuro mediante gateway.

### 11.3 Integraciones enterprise

- OIDC/SAML para SSO.
- SIEM.
- Ticketing.
- Email/SMS/WhatsApp.
- Webhooks salientes.
- API keys para partners.
- CRM/ERP si Cognitaria evoluciona a casos B2B.

## 12. Aplicacion movil

### 12.1 Rol

La app movil no debe ser solo una copia del dashboard. Debe resolver operacion rapida:

- Chat con Cognitaria.
- Estado de dispositivos.
- Alertas push.
- Confirmacion de acciones fisicas.
- Escenas/automatizaciones.
- Modo offline parcial.
- Provisionamiento de ESP32 por Bluetooth/WiFi.

### 12.2 Arquitectura movil

```text
Mobile App
  -> mobile-bff
  -> identity-service
  -> ai-gateway
  -> device-service
  -> automation-service
  -> notification-service
```

Tecnologia:

- MVP: React Native o Expo si se prioriza velocidad.
- Enterprise: React Native con modulos nativos donde aplique.
- Push: FCM/APNS.
- Estado local: cache cifrado para sesion y preferencias.

### 12.3 Flujos clave

1. Login.
2. Ver estado de hogar/espacio.
3. Chatear con Cognitaria.
4. Recibir alerta.
5. Confirmar accion de alto riesgo.
6. Crear automatizacion simple.
7. Provisionar dispositivo.

## 13. Dashboard web

### 13.1 Rol

El dashboard es la consola operativa:

- Vista global.
- Eventos en tiempo real.
- Dispositivos.
- Reglas.
- IA.
- Learning Lab.
- Auditoria.
- Costos y uso.
- Integraciones.

### 13.2 Vistas

- Home operativo.
- Chat cognitivo.
- Devices/Fleet.
- Event stream.
- Automations.
- AI providers.
- Memory/Knowledge.
- Learning Lab.
- Security/Audit.
- Integrations.
- Observability.
- Billing/Usage.

### 13.3 Tiempo real

MVP:

- Polling.

1.000 usuarios:

- SSE o WebSocket.

100.000+ usuarios:

- Gateway de streaming.
- Fanout controlado.
- Subscriptions por tenant/device.

## 14. IA

### 14.1 Capas

```text
AI Gateway
  -> Request normalization
  -> Context retrieval
  -> Memory retrieval
  -> Policy check
  -> Model routing
  -> Tool planning
  -> Tool validation
  -> Response generation
  -> Audit
```

### 14.2 Proveedores

MVP:

- Ollama local.
- Mock fallback.
- OpenAI opcional.

Escala:

- Model router por:
  - tenant.
  - costo.
  - latencia.
  - tipo de tarea.
  - sensibilidad de datos.
  - disponibilidad.

### 14.3 Memoria

Separar:

- STM: memoria corta de sesion, Redis.
- LTM: memoria larga, DB.
- PM: contexto del proyecto, archivos/repositorio.
- EM: eventos, event store/time-series.
- Semantic memory: vector DB.

### 14.4 RAG

Fuentes:

- `context/`.
- Documentacion de producto.
- Eventos resumidos.
- Reglas.
- Manuales de dispositivos.
- Runbooks.

Pipeline:

```text
documentos -> chunking -> embeddings -> vector DB -> retrieval -> prompt context
```

### 14.5 Agentes

No iniciar con agentes autonomos completos. Evolucion:

1. Chat asistido.
2. Tools seguras.
3. Sugerencias.
4. Automatizaciones con aprobacion.
5. Acciones semiautonomas por politica.
6. Agentes por dominio con auditoria.

## 15. Edge Computing

### 15.1 Por que edge

Edge es necesario cuando:

- La accion requiere baja latencia.
- La red puede fallar.
- El costo de enviar toda la telemetria es alto.
- Hay privacidad local.
- Hay muchos ESP32 en una ubicacion.

### 15.2 Componentes

```text
ESP32
  -> Edge Gateway local
      -> Local rule cache
      -> Local event buffer
      -> Optional local inference
      -> Cloud sync
```

Edge gateway puede correr en:

- PC local.
- Raspberry Pi.
- Mini PC.
- Router industrial.
- Nodo Kubernetes edge.

### 15.3 Responsabilidades edge

- Recibir MQTT/HTTP local.
- Validar device credentials.
- Ejecutar reglas locales permitidas.
- Guardar eventos si no hay internet.
- Sincronizar cuando vuelve la red.
- Descargar reglas aprobadas.
- Ejecutar inferencia ligera si aplica.

### 15.4 Lo que no debe hacer edge sin control

- Crear reglas peligrosas sin aprobacion.
- Ejecutar actuadores sin limites.
- Saltarse auditoria.
- Guardar secretos en claro.

## 16. ESP32

### 16.1 Rol

El ESP32 es un nodo fisico confiable pero limitado. No debe contener logica de negocio compleja.

Debe:

- Capturar sensores.
- Enviar heartbeat.
- Enviar eventos.
- Recibir comandos permitidos.
- Ejecutar comandos simples.
- Reportar resultado.
- Operar con cola local si la red cae.

### 16.2 Evolucion del protocolo

#### V1 HTTP local

Actual:

- Heartbeat.
- Mensajes.
- Audio WAV.
- OLED.
- Bridge HTTP.

Uso:

- MVP.
- Desarrollo local.
- Demos.

#### V2 MQTT

Para 1.000+ usuarios/dispositivos:

Topics:

```text
tenants/{tenantId}/devices/{deviceId}/telemetry
tenants/{tenantId}/devices/{deviceId}/heartbeat
tenants/{tenantId}/devices/{deviceId}/commands
tenants/{tenantId}/devices/{deviceId}/commands/{commandId}/ack
```

#### V3 Device shadow

Para 100.000+ usuarios/dispositivos:

- Estado reportado.
- Estado deseado.
- Version de shadow.
- Conflict resolution.
- Sync offline.

#### V4 Secure fleet

Para 1 millon:

- Certificados.
- OTA firmada.
- Provisionamiento masivo.
- Grupos de dispositivos.
- Politicas por firmware.
- Rollout gradual.

### 16.3 Payload de comando

```json
{
  "commandId": "cmd_001",
  "schemaVersion": "1.0",
  "deviceId": "esp32_01",
  "commandType": "display.oled",
  "expiresAt": "2026-06-02T23:05:00Z",
  "requiresAck": true,
  "payload": {
    "message": "Alerta"
  }
}
```

### 16.4 ACK de comando

```json
{
  "commandId": "cmd_001",
  "deviceId": "esp32_01",
  "status": "success",
  "executedAt": "2026-06-02T23:01:00Z",
  "firmwareVersion": "0.3.0",
  "metadata": {
    "freeHeap": 210000,
    "rssi": -55
  }
}
```

## 17. Escalabilidad por etapa

## 17.1 Etapa 0: 1 usuario

Objetivo:

- Validar producto, hardware, IA y experiencia.

Infraestructura:

```text
PC local
  Docker Compose
  MySQL
  AI Gateway
  Event/Device/Automation Services
  React Web
  Ollama local
  ESP32 HTTP
```

Decisiones:

- Un solo repositorio.
- MySQL unico.
- Eventos en tabla.
- Sin multi-tenant real.
- Seguridad minima pero disciplinada: API key, roles, audit logs.
- IA local para costo bajo.

No hacer todavia:

- Kubernetes.
- Multi-region.
- Sharding.
- Service mesh.
- Marketplace.

Indicadores de salida:

- Chat estable.
- ESP32 manda heartbeat/eventos.
- Dashboard muestra estado.
- Automatizacion dry-run.
- Auditoria basica.

## 17.2 Etapa 1: 1.000 usuarios

Objetivo:

- Pasar de demo local a SaaS inicial.

Infraestructura:

```text
Cloud single-region
  Managed DB
  Redis
  API Gateway
  Container Apps / ECS / Kubernetes pequeno
  Object Storage
  Observability
```

Cambios clave:

- Completar `user-service`.
- Introducir `tenantId` en todas las tablas/eventos.
- JWT real.
- Refresh tokens.
- Rate limiting.
- Redis para sesiones, cache y STM.
- Separar secrets en secret manager.
- OpenTelemetry basico.
- Backups automaticos.
- CI/CD.
- MQTT opcional para dispositivos.
- Push notifications.

Datos:

- MySQL/PostgreSQL administrado.
- Eventos particionados por fecha.
- Indices por tenant/device/time.

IA:

- `ai-gateway` con proveedor local para dev y proveedor cloud para produccion.
- Presupuesto de tokens por usuario/tenant.
- Fallback controlado.

ESP32:

- HTTP puede seguir en pilotos.
- MQTT recomendado para dispositivos remotos.

Indicadores de salida:

- 99.5% disponibilidad.
- p95 API menor a 500 ms sin IA.
- p95 chat segun proveedor menor a 5 s.
- Backups verificados.
- Trazas y logs centralizados.

## 17.3 Etapa 2: 100.000 usuarios

Objetivo:

- Escalar producto, dispositivos y eventos.

Infraestructura:

```text
Cloud single-region robusto o active/passive
  Kubernetes
  Autoscaling
  Managed event streaming
  DB por dominio
  Read replicas
  CDN
  WAF
  Observability avanzada
```

Cambios clave:

- Separar `iot-ingestion-service` de APIs humanas.
- Bus de eventos real: Kafka/Event Hubs/Pub/Sub.
- Separar bases por dominio.
- Introducir `fleet-service`.
- Introducir `device-shadow-service`.
- Introducir `notification-service`.
- Introducir `analytics-service`.
- Vector DB para RAG.
- Streaming al dashboard con SSE/WebSocket.
- Blue/green o canary deployments.
- Feature flags.
- SLOs.

Datos:

- Event store escalable.
- Time-series DB para telemetria.
- Object storage para audio/imagenes.
- Warehouse/lakehouse para analitica.

IA:

- `model-router`.
- Cache semantico para respuestas repetibles.
- RAG por tenant.
- Evaluacion automatica de prompts.
- Redaccion de PII/secrets.
- FinOps de IA.

ESP32:

- MQTT como protocolo principal.
- Device shadow.
- OTA firmada.
- Comandos con ACK.

Indicadores de salida:

- 99.9% disponibilidad.
- Ingesta estable de miles de eventos por segundo.
- Queue lag controlado.
- Costos IA medidos por tenant.
- Auditoria consultable.
- Recuperacion ante falla regional parcial.

## 17.4 Etapa 3: 1 millon de usuarios

Objetivo:

- Plataforma global, empresarial, multi-region.

Infraestructura:

```text
Global platform
  Multi-region active/active o active/passive por dominio
  Global CDN
  Regional API gateways
  Regional event ingestion
  Data residency
  Multi-cluster Kubernetes
  Global observability
```

Cambios clave:

- Arquitectura multi-region.
- Particionado por region/tenant.
- Control plane global y data planes regionales.
- Disaster recovery probado.
- Compliance: SOC2/ISO27001 si aplica.
- SIEM.
- DLP.
- Enterprise SSO.
- Marketplace controlado.
- Partner APIs.
- Multi-tenant avanzado.
- Billing y cuotas.
- Soporte 24/7.

Datos:

- Sharding por tenant/region.
- Replicas regionales.
- Retencion por plan.
- Lakehouse global.
- Data residency configurable.

IA:

- Modelos por region.
- Politicas por tenant.
- Proveedores redundantes.
- Local models para datos sensibles.
- Evaluacion continua.
- Guardrails formales.

ESP32/Edge:

- Gateways edge por ubicacion.
- Sincronizacion offline-first.
- OTA gradual por cohortes.
- Certificados por dispositivo.
- Fleet operations.

Indicadores de salida:

- 99.95%+ disponibilidad para APIs criticas.
- RTO/RPO definidos por plan.
- Operacion multi-region probada.
- Costos unitarios medidos.
- Seguridad auditada externamente.

## 18. Evolucion recomendada del repositorio

### Ahora

Mantener:

```text
backend/
frontend/
esp32/
context/
deployment/
tools/
docs/
```

Agregar:

```text
docs/enterprise/
deployment/k8s/
deployment/observability/
deployment/iot/
contracts/openapi/
contracts/events/
```

### Cuando crezca

Opcion A: Monorepo modular.

- Recomendado hasta 100.000 usuarios.
- Menos friccion.
- CI/CD por path.

Opcion B: Repos por dominio.

- Recomendado si hay multiples equipos.
- Mayor control, mayor complejidad.

## 19. Roadmap tecnico recomendado

### Fase A: Consolidar MVP Cognitaria local

- Completar `user-service`.
- Persistir memoria.
- Completar dashboard operativo.
- Estandarizar schemas de eventos.
- Agregar OpenAPI.
- Agregar auditoria de tools.
- Pruebas de integracion.

### Fase B: SaaS inicial

- Tenant model.
- API Gateway real.
- Redis.
- Observabilidad.
- Deploy cloud single-region.
- Auth JWT/OIDC.
- Backups.
- Rate limits.

### Fase C: IoT serio

- MQTT.
- Device shadow.
- Command ACK.
- OTA firmada.
- Edge gateway.
- Fleet management.

### Fase D: IA enterprise

- Model router.
- RAG.
- Vector DB.
- Evaluaciones.
- Guardrails.
- Cost tracking.
- Politicas por tenant.

### Fase E: Plataforma global

- Multi-region.
- Sharding.
- Data residency.
- SIEM/compliance.
- Marketplace.
- Partner APIs.
- Operacion SRE.

## 20. Decisiones recomendadas

1. Mantener `ai-gateway` como nucleo cognitivo, no mezclarlo con `ai-service`.
2. Convertir `event-service` en contrato central, pero mover ingesta masiva a `iot-ingestion-service` cuando crezca.
3. Introducir `tenantId` temprano, incluso con 1 usuario.
4. Pasar de HTTP ESP32 a MQTT antes de escalar dispositivos reales.
5. Crear `audit-service` antes de permitir acciones fisicas autonomas.
6. Separar memoria IA de eventos y de auditoria.
7. No usar agentes autonomos sin politicas, confirmacion y auditoria.
8. Adoptar OpenTelemetry desde la etapa de 1.000 usuarios.
9. Usar Kubernetes cuando haya necesidad real de autoscaling, despliegues y aislamiento.
10. Usar edge computing para latencia/offline, no como sustituto de seguridad.

## 21. Referencias tecnicas primarias

- Kubernetes Horizontal Pod Autoscaling: https://kubernetes.io/docs/concepts/workloads/autoscaling/horizontal-pod-autoscale/
- Apache Kafka documentation: https://kafka.apache.org/documentation/
- OpenTelemetry documentation: https://opentelemetry.io/docs/
- Azure IoT Hub MQTT documentation: https://learn.microsoft.com/en-us/azure/iot-hub/iot-mqtt-connect-to-iot-hub

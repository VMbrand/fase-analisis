# Cognitaria Platform - Frontend Product Strategy

Fecha de trabajo: 2026-06-04

## 1. Vision funcional

Cognitaria Platform debe ser la primera interfaz profesional entre Cognitaria, el cliente y Maximo Node.

Maximo Node, basado inicialmente en ESP32, no debe presentarse como una IA autonoma. En esta etapa es un puente fisico seguro que envia estado, eventos y mensajes hacia el ecosistema Cognitaria. La inteligencia, validacion, auditoria y reglas de negocio viven en backend y plataforma.

La plataforma se divide en dos experiencias:

- Admin Mode: para equipo Cognitaria, operadores, soporte, producto e ingenieria.
- Client Mode: para clientes finales que necesitan claridad, confianza y acciones simples.

Principios de producto:

- El cliente no ve complejidad tecnica innecesaria.
- El admin si ve diagnostico avanzado.
- Toda accion sobre hardware debe pasar por backend.
- El chat puede existir desde MVP como interfaz de soporte o conversacion conectada al backend, sin prometer autonomia completa.
- Fondo Emprender, cartas de intencion y evidencias empresariales son internos; no pertenecen al producto visible para cliente.

## 2. Modo Admin

### Objetivo

Permitir que Cognitaria opere, diagnostique, escale y audite Maximo Node y la plataforma.

### Modulos necesarios

| Modulo | Funcionalidades | Prioridad |
|---|---|---|
| Dashboard general | Estado general, servicios criticos, dispositivos online/stale/offline, eventos recientes, pilotos activos, alertas internas | MVP |
| Dispositivos / Prototipos | Registrar prototipos, listar dispositivos, asignar cliente, ver firmware, estado, senal, ultima conexion, eventos enviados | MVP |
| Eventos en tiempo real | Ver stream de eventos, filtrar por dispositivo/tipo/severidad, marcar eventos abiertos/procesados | MVP |
| Diagnostico ESP32 | Heartbeat, RSSI, free heap, firmware, transport, ultimo evento, ultimo mensaje, stale age, prueba de conectividad | MVP |
| Estado de servicios | Health check de AI Gateway, Device Service, Event Service, Automation Service, DB, servicios locales | MVP |
| Pilotos activos | Ver clientes en piloto, fase, responsable, salud, siguiente accion, dispositivo asociado | MVP |
| Clientes | Crear y editar cuenta cliente, asignar dispositivo, estado operacional, contacto soporte | MVP |
| Logs tecnicos | Ver errores recientes, timeouts, fallos de gateway, fallos de event-service, payload resumido | V2 |
| Metricas de uso | Eventos por dia, sesiones chat, uptime por dispositivo, alertas por cliente, uso por piloto | V2 |
| Configuracion de dispositivos | Version objetivo, parametros seguros, stale threshold, metadata, ambiente, cliente asignado | V2 |
| Automatizaciones | Reglas simples, estado active/paused/draft, disparadores, aprobaciones, historial | V2 |
| Auditoria | Actor, accion, objetivo, timestamp, resultado, payload seguro, correlacion con evento | V2 |
| Integraciones futuras | Webhooks, MQTT, conectores externos, CRM, almacenamiento, notificaciones | Futuro |
| IA futura / laboratorio | Experimentos internos, evaluaciones, sugerencias, prompts, feedback, sin autonomia en produccion | Futuro |

### Pantallas Admin

| Pantalla | Datos que consume | APIs necesarias |
|---|---|---|
| `/admin/dashboard` | metricas generales, servicios, eventos recientes, dispositivos resumen, pilotos | `GET /api/v1/admin/overview`, `GET /actuator/health`, `GET /api/v1/events/latest` |
| `/admin/devices` | deviceId, nombre, cliente, firmware, status, lastSeen, RSSI, eventCount | `GET /api/v1/devices`, `POST /api/v1/devices`, `PATCH /api/v1/devices/{id}` |
| `/admin/events` | eventos, tipo, source, severity, status, occurredAt, payload resumido | `GET /api/v1/events/latest`, `GET /api/v1/events?filters` |
| `/admin/services` | salud por servicio, puerto, latencia, dependencia, owner | `GET /actuator/health`, `GET /api/v1/admin/services/health` |
| `/admin/esp32` | heartbeat, age, RSSI, freeHeap, firmware, bridge status, audio summary | `GET /api/v1/bridge/esp32/status`, `POST /api/v1/bridge/esp32/simulate` |
| `/admin/pilots` | piloto, cliente, fase, owner, salud, nodo asociado, siguiente accion | `GET /api/v1/pilots`, `POST /api/v1/pilots` |
| `/admin/clients` | cliente, contacto, estado, dispositivo, soporte owner | `GET /api/v1/clients`, `POST /api/v1/clients`, `PATCH /api/v1/clients/{id}` |
| `/admin/logs` | logs normalizados, errorCode, service, traceId, timestamp | `GET /api/v1/admin/logs` |
| `/admin/usage` | eventos por periodo, sesiones, uptime, alertas, uso chat | `GET /api/v1/admin/metrics/usage` |
| `/admin/device-config` | configuracion por dispositivo, thresholds, metadata, ambiente | `GET /api/v1/devices/{id}/config`, `PATCH /api/v1/devices/{id}/config` |
| `/admin/health` | pruebas de conectividad y dependencias | `GET /api/v1/admin/health`, `POST /api/v1/admin/health/check` |
| `/admin/automations` | reglas, estado, trigger, scope, audit trail | `GET /api/v1/automations`, `POST /api/v1/automations`, `PATCH /api/v1/automations/{id}` |
| `/admin/audit` | actor, accion, target, timestamp, resultado, traceId | `GET /api/v1/audit/actions` |
| `/admin/integrations` | conectores futuros, status, scopes | `GET /api/v1/integrations` |
| `/admin/ai-lab` | sugerencias, feedback, experimentos internos | `GET /api/v1/learning/suggestions`, `POST /api/v1/learning/feedback` |

### Acciones Admin MVP

- Registrar prototipo.
- Asociar dispositivo a cliente.
- Ejecutar prueba de conectividad.
- Simular evento ESP32 para demo local.
- Ver ultimos eventos.
- Ver health de servicios.
- Ver diagnostico ESP32.
- Revisar pilotos.
- Abrir alerta interna.

### Acciones Admin V2

- Editar configuracion segura de dispositivo.
- Crear automatizacion en modo draft.
- Aprobar o pausar automatizacion.
- Exportar eventos.
- Ver logs correlacionados por traceId.
- Auditar pruebas y cambios.

## 3. Modo Cliente

### Objetivo

Dar al cliente final una experiencia clara, premium y confiable para entender su Maximo Node, consultar actividad, recibir alertas y pedir soporte.

### Modulos necesarios

| Modulo | Funcionalidades | Prioridad |
|---|---|---|
| Inicio | Estado resumido del nodo, alertas abiertas, eventos recientes, CTA de prueba y soporte | MVP |
| Mi Maximo Node | Nombre, conectado/desconectado, ultima conexion, eventos enviados, senal WiFi simplificada, firmware, prueba | MVP |
| Estado del dispositivo | Health simple, conectividad, firmware, ultima conexion, mensaje claro si hay problema | MVP |
| Eventos recientes | Lista filtrada, tipos amigables, fecha, estado, sin payload tecnico complejo | MVP |
| Chat con Cognitaria | Conversacion de soporte, acciones rapidas, contexto del dispositivo visible | MVP |
| Alertas | Alertas simples, severidad amigable, accion recomendada, estado resuelto/abierto | MVP |
| Historial simple | Eventos y acciones relevantes en lenguaje claro | V2 |
| Preferencias basicas | Notificaciones, zona horaria, contacto, nombre visible del nodo | V2 |
| Soporte | Solicitar ayuda, enviar contexto tecnico seguro, ver datos utiles del nodo | MVP |
| Automatizaciones simples | Activar/desactivar reglas aprobadas por Cognitaria, sin logica compleja | V2 |

### Pantallas Cliente

| Pantalla | Datos que consume | APIs necesarias |
|---|---|---|
| `/client/home` | resumen nodo, alertas, eventos recientes, estado general | `GET /api/v1/client/overview` |
| `/client/node` | nombre, status, lastSeen, firmware, signalLabel, eventCount | `GET /api/v1/client/devices/me` |
| `/client/device-status` | health simple, connectivity, lastSeen, firmware, message | `GET /api/v1/client/devices/me/health` |
| `/client/events` | eventos filtrados por cliente, tipo amigable, fecha, estado | `GET /api/v1/client/events/latest` |
| `/client/chat` | mensajes, estado chat, contexto dispositivo | `POST /api/v1/ai/chat` o `POST /api/v1/client/chat` |
| `/client/automations` | reglas visibles, estado, descripcion simple | `GET /api/v1/client/automations`, `PATCH /api/v1/client/automations/{id}` |
| `/client/alerts` | alertas abiertas/resueltas, severidad, recomendacion | `GET /api/v1/client/alerts` |
| `/client/history` | historial simplificado de eventos y soporte | `GET /api/v1/client/history` |
| `/client/settings` | preferencias basicas | `GET /api/v1/client/preferences`, `PATCH /api/v1/client/preferences` |
| `/client/support` | ticket/contexto, contacto, device summary | `POST /api/v1/client/support/tickets`, `GET /api/v1/client/support/context` |

### Acciones Cliente MVP

- Ver si su Maximo Node esta conectado.
- Enviar prueba de conectividad.
- Ver eventos recientes en lenguaje simple.
- Abrir chat de soporte.
- Ver alertas simples.
- Solicitar soporte.

### Acciones Cliente V2

- Configurar preferencias basicas.
- Ver historial simplificado.
- Activar/desactivar automatizaciones simples aprobadas.
- Nombrar su dispositivo.

## 4. Priorizacion

### MVP

Debe probar valor, confianza y operacion basica:

- Admin dashboard.
- Admin dispositivos.
- Admin eventos.
- Admin diagnostico ESP32.
- Admin health servicios.
- Admin pilotos.
- Admin clientes.
- Cliente inicio.
- Cliente Maximo Node.
- Cliente estado.
- Cliente eventos recientes.
- Cliente chat.
- Cliente alertas.
- Cliente soporte.

### V2

Debe mejorar operacion y trazabilidad:

- Logs tecnicos.
- Metricas de uso.
- Configuracion segura de dispositivos.
- Automatizaciones draft/active/paused.
- Auditoria completa.
- Historial cliente.
- Preferencias cliente.
- Automatizaciones simples cliente.

### Futuro

Debe esperar mayor madurez tecnica:

- MQTT productivo.
- Comandos bidireccionales.
- OTA firmware desde plataforma.
- Device shadow.
- Multi-tenant completo.
- Integraciones externas.
- Analitica avanzada.
- IA proactiva.
- Agentes autonomos.
- App movil nativa/Expo.

## 5. Que NO debe implementarse todavia

- IA autonoma en el ESP32.
- Ejecucion fisica directa desde frontend.
- Comandos peligrosos sin confirmacion backend.
- OTA firmware real desde UI.
- MQTT productivo si el contrato aun no esta estable.
- Automatizaciones auto-aprobadas.
- Chat que prometa control completo del dispositivo.
- Integraciones externas productivas.
- Exposicion de payloads tecnicos complejos al cliente.
- Fondo Emprender, cartas de intencion o evidencias empresariales en Client Mode.
- Secretos, API keys o tokens de proveedor IA en navegador.

## 6. Funcionalidades que deben esperar al ESP32 evolucionado

Estas capacidades dependen de firmware, seguridad y backend mas maduros:

- Reinicio fisico o profundo del dispositivo.
- Comandos bidireccionales persistentes.
- MQTT con topics versionados.
- Device shadow.
- Provisionamiento WiFi desde app.
- OTA firmware.
- Audio STT productivo.
- TTS/respuesta por parlante.
- Vision o sensores adicionales.
- Automatizaciones fisicas semiautonomas.
- Operacion offline local.
- Diagnostico energetico avanzado si no existe sensor/bateria.

Mientras tanto, la UI puede mostrar:

- Boton "Probar nodo".
- Boton "Reinicio logico futuro" deshabilitado o marcado como futuro.
- Health check consultivo.
- Simulacion admin para demos.

## 7. Modelo de datos minimo

### Device

```json
{
  "deviceId": "esp32_01",
  "name": "Maximo Node A1",
  "customerId": "customer_001",
  "status": "online",
  "firmwareVersion": "0.3.0",
  "lastSeenAt": "2026-06-04T09:42:00Z",
  "rssi": -48,
  "eventCount": 826,
  "metadata": {
    "environment": "pilot",
    "location": "office"
  }
}
```

### Event

```json
{
  "id": "evt_1001",
  "deviceId": "esp32_01",
  "eventType": "device.heartbeat",
  "severity": "info",
  "status": "processed",
  "occurredAt": "2026-06-04T09:42:12Z",
  "payloadSummary": "Heartbeat recibido"
}
```

### Alert

```json
{
  "id": "alert_001",
  "deviceId": "esp32_01",
  "severity": "warning",
  "title": "Conexion intermitente",
  "message": "El dispositivo tardo mas de lo esperado en reportar estado.",
  "status": "open",
  "recommendedAction": "Verificar energia y WiFi"
}
```

### AuditAction

```json
{
  "id": "audit_001",
  "actorId": "user_001",
  "actorRole": "admin",
  "action": "device.connectivity_test",
  "target": "esp32_01",
  "result": "success",
  "traceId": "trace_abc",
  "createdAt": "2026-06-04T09:45:00Z"
}
```

## 8. Reglas UX

### Cliente

- Lenguaje simple.
- No mostrar puertos, free heap, payload JSON ni stack traces.
- Mostrar estados como: Conectado, Requiere atencion, Sin conexion.
- Alertas con recomendacion concreta.
- Chat como soporte asistido, no como piloto automatico.
- Acciones pocas y claras.

### Admin

- Puede ver puertos, latencias, RSSI, firmware, traceId, logs y payload resumido.
- Debe tener filtros y exportacion.
- Debe ver cuando algo es simulado.
- Debe auditar pruebas, cambios y automatizaciones.
- Debe diferenciar dispositivo real, simulado y stale.

## 9. Implicaciones para frontend actual

La estructura visual actual ya debe mantenerse en esta direccion:

- `src/app` como composicion principal.
- `src/layouts` para AppShell.
- `src/modes/admin` y `src/modes/client` para separar experiencia.
- `src/modules/devices`, `events`, `chat`, `automations`, `integrations`, `support`.
- `src/shared/types` para contratos compartibles con Expo/React Native.
- `src/shared/services` como capa reemplazable por APIs.
- `src/design-system` para tokens e iconos.

Actualizacion aplicada:

- Se agrego ruta Admin de auditoria: `/admin/audit`.
- El archivo interno permanece oculto y fuera de Client Mode.

## 10. Criterio de exito

MVP es exitoso cuando:

- Admin puede saber si Maximo Node esta vivo, que eventos envia y que servicio falla.
- Cliente puede saber si su dispositivo esta conectado y pedir ayuda sin entender detalles tecnicos.
- Ninguna accion fisica ocurre desde frontend sin backend.
- El chat ayuda a operar y soportar, sin prometer autonomia.
- La plataforma se percibe premium, clara y confiable.

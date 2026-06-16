# Admin and Client Mode Architecture - Cognitaria / Maximo Core

**Fecha de referencia:** 13 de junio de 2026  
**Estado:** arquitectura de experiencia propuesta; no implementada  
**Frontend actual:** `frontend/jarvis-web`

## 1. Proposito

Este documento define la separacion entre:

- la experiencia interna de operacion de Cognitaria;
- la experiencia simple del cliente final.

La separacion no puede depender solo de colores, etiquetas o un selector de
modo. Debe existir en:

- navegacion;
- lenguaje;
- permisos;
- datos;
- acciones;
- errores;
- nivel de detalle;
- contratos API.

El shell actual permite cambiar entre Admin y Cliente sin autenticacion. Esa
capacidad es util para una demo interna, pero no representa aislamiento
productivo.

## 2. Principios UX

1. Admin Mode puede usar lenguaje tecnico.
2. Client Mode debe usar lenguaje humano.
3. El cliente no debe ver complejidad de infraestructura.
4. El valor debe entenderse en menos de 60 segundos.
5. Client Mode debe ser mobile first.
6. Cada pantalla debe comunicar un estado principal.
7. Cada pantalla debe ofrecer una accion primaria clara.
8. Soporte debe estar visible desde todo Client Mode.
9. Los datos demo deben etiquetarse.
10. Un mock nunca se presenta como dato real.
11. Un error downstream no se presenta como exito.
12. Admin y Client deben estar separados por autorizacion backend.
13. El frontend no decide su propio rol.
14. Ninguna pantalla muestra secretos, tokens o credenciales.
15. Learning y recomendaciones solo aparecen cuando tienen fuente real.

### 2.1 Objetivo emocional

Admin Mode debe transmitir:

- control;
- trazabilidad;
- capacidad de diagnostico;
- prioridad operacional.

Client Mode debe transmitir:

- tranquilidad;
- claridad;
- asistencia;
- control sin complejidad.

## 3. Admin Mode

### 3.1 Usuario objetivo

- operaciones;
- soporte;
- comercial;
- investigacion;
- administracion tecnica;
- auditoria interna.

Los roles visuales no sustituyen JWT/RBAC. El backend debe determinar el rol.

### 3.2 Modulos permitidos

| Modulo | Proposito | Datos requeridos | API esperada | Estado actual | Riesgo | Prioridad |
|---|---|---|---|---|---|---:|
| Dashboard general | Resumir operacion y excepciones | Health, dispositivos, eventos, pilotos | Agregacion o llamadas por owner | Seed | Numeros ficticios | P0 |
| Dispositivos | Gestionar inventario y estado | Device, owner, status, lastHeartbeat | `GET /api/v1/devices` | Seed activo | Estado falso | P0 |
| Eventos | Consultar trazabilidad IoT | Event, deviceId, type, timestamp | `GET /api/v1/events` | Seed activo | Trazabilidad falsa | P0 |
| Pilotos | Gestionar ejecucion comercial | Pilot, estado, metricas, owner | `GET /api/v1/pilots` | Seed activo | Core fuera de runtime | P1 |
| Clientes potenciales | Gestionar pipeline | PotentialCustomer | `GET /api/v1/potential-customers` | Placeholder activo; UI anterior seed/API | Doble UI | P1 |
| Entrevistas | Registrar evidencia de discovery | Interview, customer, notas | `GET/POST /api/v1/interviews` | Solo UI anterior | Desconectado | P1 |
| Cartas de intencion | Gestionar documentos y estado | Letter, customer, status | `GET/POST /api/v1/letters-of-intent` | Solo UI anterior/interno | Datos sensibles | P1 |
| Evidencias | Registrar evidencia validable | Evidence, pilot, tipo, URI | `GET/POST /api/v1/validation-evidence` | Solo UI anterior | Archivos/privacidad | P1 |
| Metricas de pilotos | Medir resultados | PilotMetric | `GET /api/v1/pilot-metrics` | Seed parcial | Indicadores ficticios | P1 |
| Health checks | Detectar disponibilidad | status, readiness, latency | Actuator/BFF health | Seed activo | Oculta caidas | P0 |
| Estado tecnico | Diagnosticar dependencias | service, version, trace | Endpoint interno agregado | Seed/placeholder | Exposicion excesiva | P0 |
| Logs resumidos | Investigar fallos | timestamp, service, traceId, summary | API de observabilidad futura | Placeholder | Secretos/PII | P2 |
| Configuracion | Parametros seguros | thresholds y metadata permitida | Contrato device config futuro | Placeholder | Control peligroso | P2 |
| Learning | Revisar observaciones reales | source, evidence, status | Learning canonico futuro | Congelado | Falsa capacidad | Bloqueado |
| Recomendaciones | Revisar propuestas trazables | evidence, confidence, approval | Learning canonico futuro | No conectado | Sobrepromesa | Bloqueado |
| Automatizaciones | Revisar reglas y ejecuciones | rule, trigger, execution | Automation API corregida | Seed activo | Flujo interservicio roto | Bloqueado |
| Auditoria | Ver acciones y resultados | actor, action, target, trace | Audit API futura | Seed local | Evidencia falsa | P2 |

### 3.3 Dashboard general

Debe responder:

- que esta funcionando;
- que requiere atencion;
- que cambio recientemente;
- que accion debe realizar el equipo.

No debe:

- sumar datos mock y reales sin procedencia;
- mostrar porcentajes calculados sobre seed;
- marcar un servicio online sin health real;
- presentar learning como operativo.

### 3.4 Dispositivos

Admin puede ver:

- device ID;
- version reportada;
- ultima conexion;
- heartbeat durable;
- estado online/stale/offline;
- señal;
- cliente/piloto asignado;
- eventos recientes;
- diagnostico resumido.

La fuente debe ser `device-service`. El estado efimero del bridge puede mostrarse
como diagnostico separado, no como verdad durable.

### 3.5 Eventos

Admin puede ver:

- event ID;
- device ID;
- tipo;
- timestamp;
- estado de persistencia;
- payload resumido;
- correlation/trace ID cuando exista.

La fuente debe ser `event-service`. JSON completo solo debe estar disponible en
una vista tecnica controlada y sanitizada.

### 3.6 Validacion comercial

Clientes potenciales, entrevistas, cartas, pilotos, metricas y evidencias
pertenecen al dominio comercial de Core. No deben mezclarse con dispositivos o
eventos duplicados de Core.

### 3.7 Learning y recomendaciones

Reglas:

- ocultar o etiquetar "No disponible" mientras no exista fuente canonica;
- no mostrar sugerencias heuristicas como recomendacion validada;
- mostrar evidencia y procedencia;
- requerir aprobacion humana;
- nunca ejecutar una recomendacion desde la UI automaticamente.

## 4. Client Mode

Client Mode queda limitado a cuatro modulos.

### 4.1 Inicio

| Aspecto | Definicion |
|---|---|
| Objetivo | Comunicar en segundos si todo esta bien y que puede hacer el cliente |
| Mensaje principal | "Tu dispositivo esta conectado" o una alternativa honesta |
| Acciones | Ver dispositivo, revisar historial, contactar soporte |
| Datos | Estado, ultima conexion, alerta principal, actividad resumida |
| API | Overview cliente futuro o composicion segura de device/event |
| Lenguaje permitido | conectado, requiere atencion, ultima conexion, actividad |
| Lenguaje prohibido | ESP32, heartbeat, firmware, dBm, event-service |
| Estado actual | Seed con chat parcialmente real |
| Prioridad | P0 |

Contenido maximo recomendado:

- un estado principal;
- una frase de contexto;
- una accion primaria;
- una accion secundaria;
- hasta tres actividades recientes;
- acceso visible a soporte.

### 4.2 Mi Dispositivo + Asistente

| Aspecto | Definicion |
|---|---|
| Objetivo | Entender el estado y recibir ayuda contextual |
| Mensaje principal | "Tu dispositivo esta funcionando correctamente" |
| Acciones | Revisar estado, abrir asistente, contactar soporte |
| Datos | Nombre, estado humano, ultima conexion, señal simplificada |
| API | Device scope cliente + conversaciones |
| Lenguaje permitido | tu dispositivo, conexion, señal buena/media/baja |
| Lenguaje prohibido | device ID, ESP32, JSON, RSSI, provider, tool |
| Estado actual | Seed; diagnostico demasiado tecnico |
| Prioridad | P0 |

El asistente debe ser contextual y breve. No debe competir con el chat completo
de Historial + Chat o Soporte.

### 4.3 Historial + Chat

| Aspecto | Definicion |
|---|---|
| Objetivo | Revisar lo ocurrido y conversar con contexto |
| Mensaje principal | "Aqui puedes revisar actividad y pedir una explicacion" |
| Acciones | Filtrar actividad, abrir conversacion, reintentar |
| Datos | Actividad amigable, conversaciones, alertas relevantes |
| API | Eventos filtrados por ownership + conversaciones |
| Lenguaje permitido | conexion, revision, mensaje, ayuda |
| Lenguaje prohibido | payload, event type crudo, HTTP, downstream |
| Estado actual | Chat parcialmente real; eventos seed |
| Prioridad | P0 |

El historial de eventos y el historial de chat deben distinguirse visualmente.
No deben mezclarse en una unica lista sin tipo.

### 4.4 Soporte

| Aspecto | Definicion |
|---|---|
| Objetivo | Resolver un problema sin exigir conocimiento tecnico |
| Mensaje principal | "Estamos listos para ayudarte" |
| Acciones | Iniciar chat, crear solicitud, reintentar, ver estado |
| Datos | Estado seguro, incidente, conversacion, ticket |
| API | Conversaciones + soporte/ticket futuro |
| Lenguaje permitido | no pudimos conectar, intenta nuevamente, contactar soporte |
| Lenguaje prohibido | stack trace, puerto, servicio, token, firmware |
| Estado actual | Chat parcialmente real; panel tecnico seed |
| Prioridad | P0 |

El contexto tecnico puede enviarse al backend, pero no necesita mostrarse al
cliente. Debe sanitizarse.

### 4.5 Elementos que no pertenecen a Client Mode P0

- automatizaciones;
- firmware;
- device ID;
- eventos crudos;
- logs;
- servicios;
- configuracion avanzada;
- integraciones;
- learning;
- recomendaciones;
- auditoria;
- Fondo Emprender;
- documentos internos;
- selector Admin.

## 5. Lenguaje permitido y prohibido

| Concepto tecnico | Como lo ve Admin | Como lo ve Cliente | Texto recomendado cliente |
|---|---|---|---|
| ESP32 | ESP32 / Maximo Node | Tu dispositivo | "Tu dispositivo" |
| Firmware | Firmware/version reportada | Omitido o version | "Version del dispositivo" |
| Device ID | Device ID | Omitido | No mostrar |
| JSON | Payload JSON sanitizado | Nunca | No mostrar |
| Heartbeat | Ultimo heartbeat durable | Ultima conexion | "Ultima conexion hace 2 minutos" |
| RSSI/dBm | RSSI -61 dBm | Calidad de señal | "Señal buena" |
| Event-service | Event Service | Nunca | "Historial" |
| Device-service | Device Service | Nunca | "Tu dispositivo" |
| AI Gateway | AI Gateway/provider | Asistente | "Asistente" |
| Core | Cognitaria Core | Nunca | "Cognitaria" |
| Evento | Event type tecnico | Actividad | "Actividad reciente" |
| `device.heartbeat` | Tipo de evento | Conexion confirmada | "El dispositivo se conecto" |
| `user.attention_started` | Tipo de evento | Interaccion iniciada | "Se inicio una interaccion" |
| Stale | Stale | Conexion demorada | "No se ha conectado recientemente" |
| Offline | Offline | Sin conexion | "Tu dispositivo esta sin conexion" |
| Downstream error | Dependencia/trace | Error simple | "No pudimos completar la accion" |
| Timeout | Timeout y servicio | Demora temporal | "La respuesta esta tardando mas de lo esperado" |
| HTTP 401 | Unauthorized | Sesion vencida | "Vuelve a iniciar sesion" |
| HTTP 403 | Forbidden | Sin permiso | "No tienes permiso para esta accion" |
| HTTP 404 device | Device not found | No encontrado | "No encontramos tu dispositivo" |
| Mock | Seed/mock | Demo | "Datos de demostracion" |
| Local fallback | Fallback local | Modo sin conexion | "El asistente esta temporalmente sin conexion" |

### 5.1 Regla de errores

Admin recibe:

- codigo resumido;
- servicio;
- trace ID;
- accion de reintento;
- detalle sanitizado.

Cliente recibe:

- que ocurrio;
- si sus datos se conservaron;
- que puede hacer;
- como pedir ayuda.

Nunca recibe:

- stack trace;
- puerto;
- URL interna;
- nombre de microservicio;
- token;
- secreto;
- JSON crudo.

## 6. Navegacion recomendada

### 6.1 Admin

```text
Dashboard
Dispositivos
Eventos
Validacion
  - Clientes potenciales
  - Entrevistas
  - Cartas de intencion
  - Pilotos
  - Evidencias
Operacion
  - Health checks
  - Estado tecnico
  - Alertas downstream
Configuracion
Interno
  - Logs resumidos
  - Auditoria
  - Learning, cuando exista
```

La navegacion puede agruparse sin cambiar rutas en la primera implementacion.

### 6.2 Cliente

```text
Inicio
Mi Dispositivo + Asistente
Historial + Chat
Soporte
```

### 6.3 Reglas

- no mostrar selector Admin/Cliente al usuario final;
- resolver modo desde identidad/rol;
- una ruta no autorizada devuelve una experiencia de acceso denegado;
- la ruta por defecto del cliente es Inicio;
- soporte debe estar disponible en todas las pantallas;
- mobile puede usar navegacion inferior de cuatro items;
- Admin conserva sidebar por densidad operacional.

## 7. Responsive y mobile first

### 7.1 Client Mode

- diseñar desde 320 px;
- una columna principal;
- cuatro destinos maximos;
- accion primaria visible sin scroll excesivo;
- touch target minimo de 44 px;
- textos de estado breves;
- tablas reemplazadas por listas/cards;
- no usar scroll horizontal para informacion esencial;
- chat ocupa viewport disponible sin altura fija fragil;
- historial se abre como drawer;
- soporte queda fijo o accesible desde navegacion.

### 7.2 Admin Mode

- desktop first razonable por densidad, pero usable en tablet;
- sidebar colapsable;
- tablas con columnas priorizadas;
- filtros en drawer mobile;
- detalles tecnicos en panel secundario;
- no mostrar todas las metricas en primer viewport;
- preservar acciones y encabezados durante scroll.

### 7.3 Breakpoints actuales

El CSS contiene reglas en 1220, 900 y 640 px. Esto demuestra intencion
responsive, no validacion. Antes de implementar se deben definir casos de prueba:

- 360 x 800;
- 390 x 844;
- 768 x 1024;
- 1280 x 720;
- 1440 x 900.

## 8. Estados UX obligatorios

Cada modulo debe diseñar estos estados antes de conectar su API.

| Estado | Admin | Cliente |
|---|---|---|
| Loading | Skeleton y nombre de recurso | Mensaje breve, sin jerga |
| Empty | Explica filtro o primer registro | Explica que aun no hay actividad |
| Error | Codigo resumido, trace y retry | Mensaje humano y retry |
| Offline | Servicio/dispositivo afectado | "Tu dispositivo esta sin conexion" |
| Success | Confirmacion y auditoria | Confirmacion breve |
| Disabled | Motivo visible | Explicacion simple |
| Retry | Reintento manual y estado | Boton "Intentar de nuevo" |
| Unauthorized | Rol/scope requerido | Solicitar inicio de sesion |
| Forbidden | Accion bloqueada | "No tienes permiso" |
| Demo | Badge `DEMO_SEED` | "Datos de demostracion" |
| Local fallback | Diagnostico del fallback | "Asistente temporalmente sin conexion" |

### 8.1 Reglas de fallback

- nunca reemplazar una API fallida por seed sin avisar;
- no mezclar registros reales y seed en la misma tabla;
- el fallback local del chat no debe afirmar que consulto datos reales;
- los botones se deshabilitan si la accion no esta disponible;
- una accion simulada se etiqueta antes de ejecutarse.

## 9. Checklist antes de implementar

Para cada pantalla:

- [ ] La API existe.
- [ ] El servicio owner esta aprobado.
- [ ] El contrato esta documentado.
- [ ] La pantalla esta clasificada Admin o Cliente.
- [ ] Los permisos estan definidos.
- [ ] Los datos mock estan identificados.
- [ ] Loading esta definido.
- [ ] Empty state esta definido.
- [ ] Error state esta definido.
- [ ] Offline state esta definido.
- [ ] Retry esta definido.
- [ ] Success esta definido.
- [ ] El fallback esta definido.
- [ ] El texto cliente fue revisado.
- [ ] No se muestra JSON al cliente.
- [ ] No se muestran secretos ni tokens.
- [ ] Un HTTP 200 con error de negocio se interpreta como error.
- [ ] La fuente del dato puede identificarse.
- [ ] Existe prueba de ownership/tenant.
- [ ] La accion tiene handler real o esta deshabilitada.
- [ ] El diseño mobile esta definido.
- [ ] La pantalla tiene criterio de aceptacion.

No debe comenzar la implementacion de una pantalla que no pueda completar este
checklist.


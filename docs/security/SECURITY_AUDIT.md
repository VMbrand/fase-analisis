# Security Audit - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Estado: auditoria documental y estatica; no equivale a certificacion de seguridad

## 1. Proposito

Este documento audita los riesgos actuales de seguridad de Cognitaria antes de
implementar correcciones. La revision cubre backend, frontend, MySQL, AI
Gateway, firmware ESP32, configuracion, Compose y documentacion.

No se ejecutaron builds, pruebas, Docker ni un escaner especializado de
secretos. No se leyo el contenido del archivo `.env`.

## 2. Estado actual resumido

- No existe Maven Wrapper ni build backend reproducible validado.
- Frontend, backend y Docker Compose no estan validados ejecutablemente.
- No hay remote oficial ni baseline Git versionado.
- `X-User-Id` es controlado por el frontend y tiene valor por defecto `1`.
- `device-service` usa `userId = 1L` en operaciones de dispositivos.
- `device-service`, `event-service` y Core permiten operaciones relevantes sin
  autenticacion real.
- `user-service` solo expone health; JWT, roles y persistencia de identidad
  siguen pendientes.
- Core usa `permitAll`; solo Learning tiene un filtro parcial por API key.
- AI Gateway no demuestra una frontera global de autenticacion/autorizacion.
- CORS de AI Gateway admite puertos locales variables y origen `null`; Core
  solo contempla localhost. Ninguna configuracion es apta para cloud.
- Hay passwords de desarrollo en YAML y Compose. `.env` existe localmente,
  esta ignorado y no fue inspeccionado.
- `api_tokens` contempla simultaneamente token plano y hash.
- Heartbeat del bridge ESP32 permanece en `AtomicReference`; no es durable.
- Chat MySQL es durable e idempotente, pero no tiene tenant y su identidad es
  suplantable.
- Chat frontend conserva sesiones y mensajes en `localStorage`.
- Memoria y feedback de Learning en AI Gateway son volatiles.
- Existen respuestas con errores downstream dentro de HTTP 200 y mensajes
  tecnicos crudos.
- Seeds, mocks, demo y datos reales no estan separados operacionalmente.
- AI, Learning y Automation permanecen congelados para expansion.
- Cloud sigue bloqueado hasta validar local, identidad, tenant, backup y
  rollback.

### Correcciones historicas documentadas

La auditoria del 3 de junio de 2026 registro estas correcciones:

1. eliminacion de un seed reutilizable de token de dispositivo;
2. eliminacion de API keys por defecto en simuladores;
3. credenciales WiFi del firmware con defaults vacios;
4. reemplazo de tokens reutilizables en READMEs por placeholders.

Estas correcciones se conservan como historial documental. No se revalidaron
mediante build, runtime o secret scanner en esta fase.

## 3. Hallazgos

| ID | Hallazgo | Criticidad | Servicio | Evidencia | Impacto | Recomendacion | Prioridad | Fase |
|---|---|---|---|---|---|---|---|---|
| SEC-001 | Identidad confiada a `X-User-Id` | CRITICAL | AI Gateway/frontend | `ConversationController`, `AiGatewayController`, `jarvisClient.ts` | Suplantacion y acceso a conversaciones ajenas | JWT/OIDC; derivar usuario del principal | P0 | Identity baseline |
| SEC-002 | Dispositivos asociados a usuario fijo | CRITICAL | device-service | `DeviceController`: `Long userId = 1L` | Acceso cruzado y ownership falso | Principal autenticado y tenant/owner verificable | P0 | Identity + ownership |
| SEC-003 | APIs de dispositivos abiertas | CRITICAL | device-service | `DeviceServiceSecurityConfig`: `/api/v1/devices/**` `permitAll` | Lectura, cambio y borrado no autorizados | Clasificar endpoints y exigir JWT o device auth | P0 | API security |
| SEC-004 | Ingesta y lectura de eventos abiertas | CRITICAL | event-service | GET/POST `/api/v1/events/**` `permitAll` | Inyeccion, spam y exposicion de telemetria | Device/service auth, tenant, rate limit e idempotencia | P0 | Device auth |
| SEC-005 | Core usa `anyRequest().permitAll()` | CRITICAL | Core | `SecurityConfig` | Exposicion de clientes, entrevistas, pilotos y evidencia | Denegar por defecto y aplicar roles/ownership | P0 | Identity baseline |
| SEC-006 | AI Gateway sin frontera global demostrada | CRITICAL | AI Gateway | Controladores chat, tools, context, memory, MCP y learning | Contexto, IA y tools accesibles sin autorizacion consistente | SecurityFilterChain, roles y rutas internas | P0 | Identity baseline |
| SEC-007 | No existe tenant operativo | CRITICAL | Todos | Chat, devices y events sin tenant; modelos comerciales aislados | Fuga cross-customer | Derivar tenant de identidad y FKs no ambiguas | P0 | Tenant/ownership |
| SEC-008 | Token plano previsto en base | CRITICAL | MySQL/identity | `api_tokens.token` y `tokenHash` | Recuperacion de credenciales ante fuga | Guardar solo hash/identificador; rotacion y revocacion | P0 | Data migration |
| SEC-009 | Autenticacion ESP32 usa una clave compartida | HIGH | AI Gateway/ESP32 | `DeviceApiKeyValidator` | Compromiso de todos los nodos y sin lifecycle | Credencial por dispositivo, hash, scope y revocacion | P0 | Device auth |
| SEC-010 | Auth de dispositivo puede deshabilitarse | HIGH | AI Gateway | `jarvis.devices.auth-required` | Ingesta anonima por mala configuracion | Fail closed fuera de local aislado | P0 | Device auth |
| SEC-011 | Transporte ESP32 usa HTTP | HIGH | ESP32/bridge | URL `http://...`; no se observo TLS/pinning | Intercepcion y replay de credenciales/eventos | TLS en cloud; gateway local aislado durante MVP | P0 cloud | Cloud hardening |
| SEC-012 | No hay proteccion de replay demostrada | HIGH | ESP32/events | Hay `eventId`, pero no ventana/nonce/replay cache | Reejecucion de eventos | Idempotencia durable, timestamp y ventana permitida | P0 | Device auth |
| SEC-013 | Endpoint `/simulate` abierto | HIGH | AI Gateway | `Esp32BridgeController` | Falsificacion de estado demo/operacional | Solo local-demo o rol ADMIN; deshabilitar cloud | P0 | API security |
| SEC-014 | Endpoints AI context/memory/MCP/tools abiertos | HIGH | AI Gateway | `/context`, `/memory/query`, `/mcp`, `/tools/*` | Exfiltracion documental y ejecucion no gobernada | Congelar, restringir a interno/admin y auditar | P0 | AI security |
| SEC-015 | Rol `OPERATOR` hardcodeado | HIGH | AI Gateway | Chat, automation, MCP y tools | Escalamiento logico de privilegios | Rol desde JWT y politica por tool | P0 | Identity baseline |
| SEC-016 | CORS local excesivo y origen `null` | HIGH | AI Gateway | `WebCorsConfig` | Solicitudes desde archivos/origen no confiable | Lista exacta por ambiente; sin `null` ni `*` cloud | P0 | CORS |
| SEC-017 | Errores downstream se devuelven como HTTP 200 | HIGH | AI Gateway | bridge/events, devices, learning y chat fallido | Clientes interpretan fallo como exito; auditoria falsa | Estados HTTP y envelope estandar | P0 | Error handling |
| SEC-018 | Cuerpos/mensajes crudos de proveedor | HIGH | AI Gateway | OpenAI/Ollama/STT y `ex.getMessage()` | Fuga de detalles, payload o proveedor | Redactar; registrar codigo interno, no cuerpo crudo | P0 | AI security |
| SEC-019 | Conversaciones sensibles en `localStorage` | HIGH | frontend | `useChatSession.ts` | Exposicion por XSS/equipo compartido | Historial backend; cache minima y no sensible | P0 | Frontend security |
| SEC-020 | Chat durable sin tenant/consentimiento/retencion | HIGH | AI Gateway/MySQL | `chat_*` | Tratamiento indefinido y fuga entre clientes | Tenant, finalidad, retencion y derechos del titular | P0/P1 | Privacy |
| SEC-021 | Auditoria es estructura, no capacidad activa | HIGH | Core/MySQL | `audit_logs`; paquetes Audit vacios | No repudio ni trazabilidad suficiente | Evento append-only con actor, tenant y correlation ID | P1 | Audit logs |
| SEC-022 | Comunicacion entre servicios sin auth observada | HIGH | Backend | `BackendHttpClient` HTTP; confianza en red Docker | Movimiento lateral y suplantacion de servicio | Service token o mTLS futuro; scopes internos | P1 | Service security |
| SEC-023 | Passwords de desarrollo como fallback | HIGH | Backend/Compose | `application.yml`, Compose | Uso accidental en ambiente compartido | Variables obligatorias y fallo si faltan en cloud | P0 | Secret management |
| SEC-024 | Logging DEBUG/TRACE y SQL binder | HIGH | event-service/backend | YAML de logging | PII/payloads y volumen excesivo | INFO estructurado; redaccion; TRACE solo local efimero | P0 | Logging |
| SEC-025 | Swagger/Actuator sin politica cloud | MEDIUM | Backend | configuraciones Springdoc/Actuator | Reconocimiento de superficie y metadatos | Deshabilitar/restringir por ambiente | P1 | Cloud hardening |
| SEC-026 | Diferencias de error autentican existencia de dispositivo | MEDIUM | AI Gateway | “Unknown device” vs “Invalid key” | Enumeracion | Respuesta uniforme; detalle solo auditado | P1 | Device auth |
| SEC-027 | Heartbeat del bridge es volatil | HIGH | AI Gateway | `AtomicReference<Esp32DeviceState>` | Estado falso tras reinicio y evidencia no confiable | Persistir en device-service canónico | P0 | Operational data |
| SEC-028 | Learning/feedback en RAM | HIGH | AI Gateway | `CopyOnWriteArrayList` | Perdida y falsa trazabilidad | Mantener congelado hasta owner/ADR y persistencia | P2 | Learning |
| SEC-029 | Audio existe aunque no es MVP | HIGH | ESP32/AI Gateway | grabacion y `/audio` | Dato biometrico/voz sin gobierno | Deshabilitar funcionalmente; ADR y consentimiento futuro | P0 | Privacy |
| SEC-030 | Seeds/mocks pueden aparentar datos reales | MEDIUM | Frontend/DB | `platformSeed.ts`, `adminData.ts`, SQL seeds | Decisiones y demos engañosas | Etiqueta y separacion por ambiente/origen | P0 | Demo governance |
| SEC-031 | Backup/restauracion no validados | HIGH | MySQL/cloud | solo estrategia documental | Perdida o indisponibilidad de datos | Backup cifrado y prueba de restore antes de cloud | P0 cloud | Cloud hardening |
| SEC-032 | Sin baseline Git, remote ni secret scan | HIGH | Repositorio | estado Git sin seguimiento | Fuga o perdida de trazabilidad | Revisar ignore, scan, baseline y remote privado | P0 | Baseline |

### 3.1 Atributos complementarios por hallazgo

| ID | Probabilidad | Servicios afectados | Datos afectados | Requiere ADR |
|---|---|---|---|---|
| SEC-001 | Alta | AI Gateway, frontend, identity | Conversaciones, perfil, acciones | Si: identidad |
| SEC-002 | Alta | device-service | Dispositivos y estado | Si: ownership |
| SEC-003 | Alta | device-service | Inventario y telemetria | No; aplica baseline aprobado |
| SEC-004 | Alta | event-service | Eventos IoT | Si: device/service auth |
| SEC-005 | Alta | Core | Comercial, evidencia, knowledge | No; aplica identidad/roles |
| SEC-006 | Alta | AI Gateway | Chat, contexto, memoria, tools | Si: frontera AI Gateway |
| SEC-007 | Alta | Todos | Todos los datos de cliente | Si: tenant |
| SEC-008 | Media | Identity, MySQL | Credenciales | Si: modelo de tokens/migracion |
| SEC-009 | Alta | AI Gateway, ESP32 | Credencial y telemetria | Si: device identity |
| SEC-010 | Media | AI Gateway | Eventos/heartbeat | No |
| SEC-011 | Alta fuera de LAN aislada | ESP32, bridge | Credencial y eventos | Si para transporte cloud |
| SEC-012 | Media | ESP32, event-service | Eventos | No |
| SEC-013 | Alta si se publica | AI Gateway | Estado simulado | No |
| SEC-014 | Alta si se publica | AI Gateway | Contexto, memoria, herramientas | Si: endpoints internos |
| SEC-015 | Alta | AI Gateway | Acciones y contexto | No |
| SEC-016 | Media | AI Gateway, Core | Sesion y respuestas API | No |
| SEC-017 | Alta | AI Gateway, consumidores | Estado operativo y auditoria | No |
| SEC-018 | Media | AI Gateway | Errores, prompts o metadata | No |
| SEC-019 | Alta | frontend | Conversaciones | Si: historial canónico |
| SEC-020 | Alta | AI Gateway, MySQL | Conversaciones/PII | Si: chat, privacidad y retencion |
| SEC-021 | Alta | Todos, MySQL | Trazas de acciones | Si: ownership de auditoria |
| SEC-022 | Media | Backend | Datos entre servicios | Si: service identity |
| SEC-023 | Media | Backend, Compose | Passwords de DB/servicios | No |
| SEC-024 | Alta en dev compartido/cloud | Backend | SQL, payloads, PII | No |
| SEC-025 | Media | Backend | Metadatos de APIs/runtime | No |
| SEC-026 | Media | AI Gateway | Existencia de dispositivos | No |
| SEC-027 | Alta | AI Gateway, device-service | Heartbeat/estado | No; owner ya recomendado |
| SEC-028 | Alta | AI Gateway, Learning | Feedback y patrones | Si: Learning owner |
| SEC-029 | Media | ESP32, AI Gateway | Voz/transcripcion | Si: audio y privacidad |
| SEC-030 | Alta | Frontend, MySQL | Demo, seeds, metricas | Si: demo vs real |
| SEC-031 | Media | MySQL, cloud | Todos los datos persistidos | Si: backup/retencion |
| SEC-032 | Alta | Repositorio | Codigo, config, secretos | No |

## 4. Riesgos por servicio

### user-service

- No implementa login, JWT, roles, membresias ni revocacion.
- No puede actuar aun como autoridad de identidad.
- Debe convertirse en owner de identidad o delegar en un IdP mediante ADR.

### cognitaria-core-service

- `permitAll` expone datos comerciales, entrevistas, pilotos, evidencia,
  knowledge y dominios duplicados.
- El filtro de Learning por API key no protege el resto de Core.
- Los paquetes Audit son estructura vacia, no auditoria ejecutable.
- No debe entrar a cloud hasta aplicar denegacion por defecto.

### device-service

- Todas las rutas de dispositivos estan abiertas.
- El usuario `1` se usa como propietario.
- Heartbeat en entidad `Device` puede ser durable, pero su contrato y
  autenticacion no estan validados.

### event-service

- Ingesta y consulta son publicas.
- No hay tenant, dispositivo autenticado ni rate limit.
- SQL DEBUG/TRACE puede registrar datos operativos.

### ai-gateway

- Chat durable existe, pero identidad y tenant son inseguros.
- Expone estado de providers, tools, contexto, memoria, Learning, MCP y bridge.
- Provider errors y fallos downstream pueden revelar detalles.
- Memoria, Learning y heartbeat del bridge son volatiles.
- Debe ser la unica salida IA del MVP, pero primero requiere seguridad global.

### ai-service

- Duplica providers y queda congelado como legacy temporal.
- No debe ampliarse ni exponerse en cloud.
- Su reactivacion requiere ADR, owner y controles equivalentes al gateway.

### automation-service

- La integracion entre procesos no funciona mediante Spring Events.
- No se observo un contrato seguro service-to-service.
- Permanece congelado; ninguna IA puede ejecutar acciones.

### frontend jarvis-web

- Envia identidad controlada por cliente.
- Conserva chat en `localStorage`.
- Puede mostrar JSON y errores tecnicos.
- Admin y Client Mode necesitan permisos y contratos separados.

### ESP32

- No imprime la password WiFi, lo cual debe conservarse.
- Usa credenciales de build y HTTP local.
- Carece de lifecycle de credenciales, revocacion por nodo y anti-replay
  demostrados.
- Conserva codigo de audio que debe permanecer fuera del MVP.

### base de datos

- Passwords de usuarios se modelan como hash.
- `api_tokens` conserva un campo de token plano.
- `audit_logs` no incluye tenant, correlation ID ni actor de servicio.
- Chat es durable, pero no tiene tenant, consentimiento ni retencion aplicada.
- `data_consents` y politicas existen como candidatos, no como controles activos.

### Compose y ambientes

- Dos Compose divergentes y no validados.
- Configuracion Nginx referenciada no existe.
- Passwords de desarrollo y URLs locales no son aceptables en cloud.
- El aislamiento de red Docker no sustituye autenticacion interna.

## 5. Riesgos transversales

| Area | Estado | Riesgo dominante | Gate |
|---|---|---|---|
| Identidad | Faltante | Suplantacion | JWT/OIDC validado |
| Autorizacion | Parcial/abierta | Broken access control | Denegar por defecto |
| Tenant | Faltante | Exposicion cross-customer | Tenant derivado del principal |
| Ownership | Parcial y suplantable | Acceso a recurso ajeno | Consulta por tenant + owner |
| CORS | Solo local y amplio | Origen no autorizado | Allowlist exacta |
| Secretos | Variables + fallbacks dev | Fuga/uso accidental | Scan y secretos externos |
| Logs | DEBUG/TRACE parcial | PII y detalles tecnicos | Redaccion y niveles por ambiente |
| Errores | Inconsistentes | Fuga y falsos exitos | Modelo uniforme |
| IA | Gateway parcial | Exfiltracion/accion no gobernada | Contexto minimo + HITL |
| IoT | Clave compartida | Spoofing/replay | Credencial por dispositivo |
| Cloud | Bloqueado | Exposicion publica prematura | Todos los gates P0 |

## 6. Correccion gradual

1. Revisar `.gitignore` sin cambiarlo en esta fase.
2. Ejecutar secret scan aprobado y revisar falsos positivos.
3. Agregar Maven Wrapper y validar builds.
4. Crear baseline Git y configurar remote privado.
5. Definir CORS exacto para local y futuro cloud.
6. Implementar identity baseline con JWT/OIDC.
7. Derivar tenant, roles y ownership en backend.
8. Implementar credenciales por dispositivo y anti-replay.
9. Estandarizar errores y correlation ID.
10. Implementar auditoria append-only de acciones criticas.
11. Aplicar privacidad, consentimiento y retencion.
12. Validar backups/restauracion y endurecer cloud.

## 7. Gates antes de cloud

- [ ] Build backend y frontend reproducible.
- [ ] Compose canónico validado.
- [ ] Secret scan sin secretos activos.
- [ ] JWT/OIDC y revocacion definidos.
- [ ] Roles `ADMIN` y `CLIENT` aplicados.
- [ ] Tenant y ownership probados con casos negativos.
- [ ] Device auth por nodo y revocacion.
- [ ] CORS sin wildcard ni origen `null`.
- [ ] Errores sin cuerpos crudos ni HTTP 200 falso.
- [ ] Logs sin tokens, passwords, prompts o PII innecesaria.
- [ ] Backup cifrado y restore probado.
- [ ] Datos demo separados de datos reales.
- [ ] IA externa deshabilitada o cubierta por consentimiento y redaccion.

## 8. Que no implementar todavia

- Cloud publico.
- Multiagente, tool calling operativo o automatizaciones por IA.
- Audio productivo.
- Learning autonomo o recomendaciones ejecutables.
- mTLS/mesh complejo antes de estabilizar contratos y runtime.
- Nuevo servicio de auditoria o Learning sin ADR de ownership.
- Migracion de motor de base de datos.

## 9. Referencias de control

- Ley 1581 de 2012: finalidad, libertad, acceso restringido, seguridad,
  confidencialidad, derechos del titular y deberes del responsable:
  https://www.funcionpublica.gov.co/eva/gestornormativo/norma.php?i=49981
- OWASP API Security Top 10 2023:
  https://owasp.org/API-Security/editions/2023/en/0x11-t10/
- NIST Privacy Framework:
  https://www.nist.gov/privacy-framework

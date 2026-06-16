# MVP Acceptance Criteria - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Estado: criterios propuestos; el MVP no esta validado actualmente

## 1. Proposito

Definir cuando el MVP tecnico local puede considerarse aceptable para una demo
controlada. “Aceptable” significa reproducible, honesto sobre sus limites,
seguro para datos sinteticos y capaz de demostrar el flujo principal.

No significa:

- produccion;
- cloud ready;
- escalabilidad validada;
- IA avanzada funcional;
- seguridad certificada.

## 2. Regla de decision

El MVP local se acepta solo si:

- todos los criterios `MUST` estan en `PASS`;
- ningun defecto CRITICAL/HIGH del flujo demo queda abierto sin mitigacion;
- los criterios condicionales se marcan `N/A` con razon;
- la evidencia identifica commit y ambiente;
- ningun `BLOCKED` se reporta como `PASS`.

Estados:

- `PASS`: ejecutado y cumple.
- `FAIL`: ejecutado y no cumple.
- `BLOCKED`: no pudo ejecutarse.
- `N/A`: fuera del alcance aprobado.

## 3. Criterios generales

| ID | Criterio | Nivel | Evidencia | Estado actual |
|---|---|---|---|---|
| GEN-001 | Build backend OK desde Wrapper | MUST | Log por modulos | BLOCKED |
| GEN-002 | Build frontend OK desde lockfile | MUST | `npm ci`/lint/build | BLOCKED |
| GEN-003 | Firmware compila para environment objetivo | MUST si demo fisica | Log PlatformIO | No revalidado |
| GEN-004 | MySQL local/Docker inicia | MUST | Health + conexion | BLOCKED |
| GEN-005 | Compose canónico identificado y valido | MUST | ADR/config | BLOCKED |
| GEN-006 | Health de servicios P0 | MUST | Smoke report | BLOCKED |
| GEN-007 | Endpoints criticos pasan | MUST | API report | BLOCKED |
| GEN-008 | Logs sin secretos | MUST | Revision sanitizada | No validado |
| GEN-009 | Errores controlados | MUST | Casos negativos | No validado |
| GEN-010 | Datos demo sinteticos | MUST | Dataset/inventario | Parcial |
| GEN-011 | Documentacion actualizada | MUST | Docs y fecha | Parcial |
| GEN-012 | Commit base existente | MUST | SHA | Pendiente de baseline completo |
| GEN-013 | Remote oficial configurado | MUST | `git remote -v` | FAIL |
| GEN-014 | `.env` no versionado | MUST | Git/scan | No revalidado |
| GEN-015 | Secret scan ejecutado | MUST | Reporte | BLOCKED |
| GEN-016 | Local-demo reproducible por segunda persona | MUST | Reporte repeticion | BLOCKED |

## 4. Criterios backend

### 4.1 Health

- [ ] `MUST` Liveness responde solo si proceso esta vivo.
- [ ] `MUST` Readiness falla si MySQL/dependencia critica no esta disponible.
- [ ] `MUST` Health no expone secrets, URLs sensibles ni stack trace.
- [ ] `MUST` Cada servicio P0 tiene health consistente.

### 4.2 Devices

- [ ] `MUST` Crear dispositivo demo.
- [ ] `MUST` Consultar detalle y listado.
- [ ] `MUST` Persistir tras reinicio.
- [ ] `MUST` Duplicado produce conflicto.
- [ ] `MUST` Device desconocido produce error controlado.
- [ ] `CONDITIONAL` Ownership se valida cuando identidad P0 este implementada.
- [ ] `MUST` `device-service` es el owner usado por la demo.

### 4.3 Events

- [ ] `MUST` Registrar `user.attention_started`.
- [ ] `MUST` Registrar/listar `device.heartbeat` como evento si el contrato lo
  define.
- [ ] `MUST` Consultar por device/type/fecha.
- [ ] `MUST` Evento persiste tras reinicio.
- [ ] `MUST` Mismo eventId no duplica.
- [ ] `MUST` Payload invalido es rechazado.
- [ ] `MUST` Fallo de DB/downstream no retorna HTTP 200 exitoso.
- [ ] `MUST` `event-service` es el owner usado por la demo.

### 4.4 Heartbeat

- [ ] `CONDITIONAL` Si la demo afirma estado online/offline, heartbeat debe ser
  durable.
- [ ] `CONDITIONAL` `lastSeen` sobrevive reinicio.
- [ ] `CONDITIONAL` Offline se deriva de tiempo y no solo de payload.
- [ ] `MUST` Si no es durable, la UI lo etiqueta como demo/no confiable y no
  declara monitoreo real.

### 4.5 Chat

- [ ] `CONDITIONAL` Solo se presenta como persistente si Conversation API
  conserva historial tras reinicio.
- [ ] `CONDITIONAL` Idempotencia evita mensajes duplicados.
- [ ] `CONDITIONAL` Usuario solo consulta conversaciones propias cuando JWT se
  implemente.
- [ ] `MUST` RAM y localStorage no se presentan como memoria canónica.
- [ ] `MUST` Error de provider se muestra de forma controlada.
- [ ] `MUST` IA no ejecuta acciones.

### 4.6 Comercial

- [ ] `MUST si se demuestra` Crear cliente potencial demo.
- [ ] `MUST si se demuestra` Crear piloto demo.
- [ ] `MUST si se demuestra` Registrar evidencia sintetica.
- [ ] `MUST` No usar datos de personas/empresas reales sin autorizacion.
- [ ] `MUST` Core solo participa si su runtime/ownership fue aprobado.

### 4.7 Validaciones y errores

- [ ] 400 para request invalido.
- [ ] 401 para credencial invalida cuando auth exista.
- [ ] 403 para permiso insuficiente.
- [ ] 404 uniforme.
- [ ] 409 para duplicado/conflicto.
- [ ] 502/503/504 para fallos downstream.
- [ ] Error contiene correlation ID.
- [ ] Sin `ex.getMessage()`, body crudo o stack trace al cliente.

## 5. Criterios frontend

### Admin Mode

- [ ] `MUST` Navegacion principal funciona.
- [ ] `MUST` Devices y events usan API real en flujo principal.
- [ ] `MUST` Loading, error y empty son diferentes.
- [ ] `MUST` Seed/mock/demo tiene etiqueta.
- [ ] `MUST` No muestra exito cuando backend falla.
- [ ] `SHOULD` Health tecnico resumido sin secrets.

### Client Mode

- [ ] `MUST` Navegacion limitada a Inicio, Mi Dispositivo + Asistente,
  Historial + Chat y Soporte.
- [ ] `MUST` No muestra ESP32.
- [ ] `MUST` No muestra JSON.
- [ ] `MUST` No muestra firmware, microservicios o logs.
- [ ] `MUST` Mensajes de error son humanos.
- [ ] `MUST` Solo muestra recursos propios cuando auth exista.
- [ ] `MUST` Valor principal se comprende en menos de 60 segundos mediante
  revision manual.

### Estados y responsive

- [ ] `MUST` Loading no cambia incoherentemente el layout.
- [ ] `MUST` Empty explica ausencia de datos sin fingir error.
- [ ] `MUST` Error ofrece retry cuando procede.
- [ ] `MUST` Offline se diferencia de backend caido.
- [ ] `MUST` Vista mobile no tiene solapamientos.
- [ ] `MUST` Build TypeScript/Vite es verde.

### Chat frontend

- [ ] `MUST` No depende de localStorage como historial canónico.
- [ ] `MUST` No envia `X-User-Id` como autoridad despues de identity P0.
- [ ] `MUST` No llama providers IA directamente.
- [ ] `MUST` Timeout/error no crea respuesta falsa.

## 6. Criterios ESP32

- [ ] `MUST` Firmware compila.
- [ ] `MUST` WiFi conecta con configuracion de laboratorio.
- [ ] `MUST` Password WiFi no aparece en serial.
- [ ] `MUST` API key/token no aparece en serial.
- [ ] `MUST` Boton genera un solo `user.attention_started`.
- [ ] `MUST` Heartbeat JSON es valido.
- [ ] `MUST` Attention event JSON es valido.
- [ ] `MUST` Incluye deviceId, eventId y firmware.
- [ ] `MUST` No llama OpenAI, Gemini, Claude, Ollama u otro provider.
- [ ] `MUST` Backend no disponible no bloquea/reinicia en loop agresivo.
- [ ] `MUST` Retry es controlado.
- [ ] `MUST` Audio queda deshabilitado/no presentado.
- [ ] `CONDITIONAL` Device auth individual cuando P0 se implemente.

Evidencia manual minima:

- log serial redactado;
- request capturado sin Authorization;
- evento consultado desde backend;
- version de firmware;
- foto/video de boton si la demo lo requiere.

## 7. Criterios de seguridad

### Obligatorios antes de demo controlada

- [ ] `.env` no esta versionado.
- [ ] Secret scan no encuentra secretos activos.
- [ ] No hay password/token/key real en datos demo.
- [ ] Logs no imprimen credenciales.
- [ ] CORS local tiene origen controlado.
- [ ] Endpoints no requeridos por demo no se presentan como seguros.
- [ ] Tools, MCP, Learning, audio y Automation quedan bloqueados/congelados.
- [ ] Datos demo son sinteticos.

### Obligatorios cuando P0 de identidad este implementado

- [ ] JWT valido requerido.
- [ ] Token invalido/expirado rechazado.
- [ ] Roles ADMIN/CLIENT aplicados.
- [ ] Tenant derivado del principal.
- [ ] Ownership validado en backend.
- [ ] `X-User-Id` ignorado/rechazado como identidad.
- [ ] Cross-tenant tests pasan.
- [ ] Device credential individual y revocable.

Cloud permanece bloqueado hasta cumplir todos estos puntos, backup/restore,
TLS, CORS cloud y rollback.

## 8. Criterios de privacidad

- [ ] No hay PII real en pruebas/demo.
- [ ] Entrevistas/evidencias demo son sinteticas.
- [ ] Chat demo no contiene informacion personal.
- [ ] IA externa esta deshabilitada o usa contenido sintetico aprobado.
- [ ] Seeds no se reportan como evidencia comercial.
- [ ] Capturas/logs estan redactados.
- [ ] Consentimiento y retencion no se declaran operativos sin prueba.

## 9. Criterios de demo local

### Preparacion

- [ ] Commit y rama identificados.
- [ ] Requisitos y variables documentados.
- [ ] Base local descartable preparada.
- [ ] Dataset demo versionado sin secretos.
- [ ] Guia `LOCAL_DEMO_GUIDE.md` actualizada.

### Ejecucion

- [ ] MySQL real local.
- [ ] Backend real.
- [ ] Frontend real.
- [ ] Usuario demo, si auth existe.
- [ ] Dispositivo demo creado.
- [ ] Evento demo enviado.
- [ ] Evento persistido.
- [ ] Frontend lista device/event real.
- [ ] Error controlado demostrado.
- [ ] Chat solo si su historial durable esta validado.

### Cierre

- [ ] Logs revisados.
- [ ] Evidencia archivada.
- [ ] Defectos registrados.
- [ ] Ambiente puede apagarse sin perder datos que deban conservarse.
- [ ] Segunda ejecucion reproduce el flujo.

## 10. Criterios de calidad documental

- [ ] Contratos coinciden con endpoints probados.
- [ ] Service owner coincide con runtime.
- [ ] README no declara capacidades no validadas.
- [ ] Versiones y comandos son actuales.
- [ ] Limitaciones estan visibles.
- [ ] Resultado de pruebas tiene fecha, commit y ambiente.
- [ ] ADRs requeridas estan aprobadas o el alcance bloqueado.

## 11. Criterios de no aceptacion

El MVP no se acepta si ocurre cualquiera:

- build backend roto;
- build frontend roto;
- firmware roto cuando se muestra dispositivo fisico;
- Docker/MySQL no arranca;
- health principal falla;
- Device/Event API principal falla;
- evento no persiste;
- dashboard principal solo usa seeds;
- logs o repo contienen secretos;
- demo usa datos personales reales;
- errores downstream retornan 200 exitoso;
- heartbeat se presenta durable siendo RAM;
- chat se presenta canónico siendo RAM/localStorage;
- cloud se usa sin identidad/tenant;
- IA ejecuta acciones;
- Learning se presenta funcional;
- tools/Automation se presentan operativos;
- no existe commit identificable;
- no existe remote/backup del codigo;
- la guia no puede reproducirse.

## 12. Matriz de salida MVP

| Area | Gate | Owner | Evidencia | Resultado requerido |
|---|---|---|---|---|
| Git | Baseline + remote | Release/CTO | SHA/remote | PASS |
| Backend | Build + smoke | Backend | Logs | PASS |
| Frontend | Build + flujo | Frontend | Logs/capturas | PASS |
| Database | Init + persistencia | DBA/Backend | Queries/report | PASS |
| Devices | Create/get | Device owner | API report | PASS |
| Events | Ingest/list/restart | Event owner | API report | PASS |
| Heartbeat | Durable o etiquetado | Device owner | Restart test | PASS/N/A explicito |
| Chat | Durable o fuera de demo | AI owner | Restart/ownership | PASS/N/A |
| Security | Secrets/CORS/scope | Security | Checklist | PASS |
| ESP32 | Build/button/retry | IoT | Log/video | PASS si aplica |
| Product | Admin/Client honestos | Product/QA | Manual QA | PASS |
| Demo | Reproducibilidad | Release | Demo report | PASS |

## 13. Defect policy

| Severidad | Ejemplo | Decision |
|---|---|---|
| CRITICAL | Fuga de secreto/cross-tenant/perdida de datos | Bloquea |
| HIGH | Flujo principal roto/falso exito | Bloquea |
| MEDIUM | Flujo secundario o UX degradada | Evaluar con mitigacion |
| LOW | Detalle visual/textual | Puede diferirse |

No reducir severidad para cumplir una fecha de demo.

## 14. Reporte de aceptacion

```text
MVP LOCAL ACCEPTANCE REPORT

Fecha:
Commit:
Rama:
Ambiente:
Compose:
Dataset demo:
Backend build:
Frontend build:
Firmware build:
Health:
Devices:
Events:
Heartbeat:
Dashboard:
Chat:
Security:
Privacy:
Defectos abiertos:
Criterios N/A:
Evidencias:
Decision: ACCEPTED | REJECTED | BLOCKED
Aprobadores:
Notas:
```

## 15. Estado actual

Decision al 2026-06-14: **BLOCKED**.

Motivos:

- builds no ejecutados;
- Maven Wrapper pendiente;
- Compose no validado;
- pruebas P0 no implementadas;
- dashboard con seeds;
- heartbeat no durable;
- identidad/tenant pendientes;
- remote no configurado;
- local-demo no validada.

Esta decision no evalua negativamente el producto; evita declarar una calidad
que aun no tiene evidencia ejecutable.


# Next 30 Days Plan - Cognitaria / Maximo Core

Fecha de inicio propuesta: siguiente dia habil despues de aprobar el baseline
Estado: plan condicionado por gates; MVP actual `BLOCKED`

## 1. Proposito

Definir un ciclo de 30 dias para pasar de auditoria a un MVP tecnico local
demostrable. El objetivo no es terminar toda la plataforma: es obtener una
cadena verificable desde repositorio y builds hasta evento persistido,
dashboard real y paquete de evidencia.

El calendario es agresivo. Supone dedicacion enfocada, decisiones rapidas de
arquitectura y ausencia de fallos estructurales graves. Si un gate falla, el
trabajo posterior se reprograma; no se declara completado por fecha.

## 2. Supuestos

- No hay baseline Git completo aprobado.
- No hay remote oficial.
- No existe Maven Wrapper.
- No hay builds vigentes validados.
- Compose no esta validado ni elegido como canonico.
- El MVP esta `BLOCKED`.
- El tiempo y el equipo son limitados.
- La prioridad es demo local y evidencia, no amplitud funcional.
- Fondo Emprender requiere evidencia real y convocatoria/elegibilidad vigente.
- No se inventan pilotos, clientes, entrevistas, metricas ni facturacion.
- MySQL se mantiene.
- Jarvis-web se mantiene como frontend.
- Device y Event son los owners P0.
- AI, Learning, Automation, audio y cloud no bloquean el flujo principal.

## 3. Resultado esperado al dia 30

Resultado objetivo:

- repositorio respaldado y trazable;
- builds backend/frontend/firmware clasificados y, idealmente, PASS;
- runtime local minimo reproducible;
- device demo persistido;
- evento demo persistido;
- heartbeat durable o afirmacion de producto limitada formalmente;
- dashboard principal consumiendo Device/Event reales;
- seguridad P0 implementada en un alcance minimo verificable;
- local-demo ejecutable;
- video/capturas/logs sanitizados;
- readiness actualizado;
- entrevistas reales preparadas o iniciadas, sin inventar resultados.

Si JWT/tenant/device auth no alcanzan PASS, la salida del dia 30 puede ser una
demo local interna y aislada, pero no un piloto con datos reales ni cloud.

## 4. Semana 1 - Baseline y build

### Objetivo

Crear una base reproducible y descubrir fallos reales antes de modificar
funcionalidad.

### Actividades

1. Revisar `.gitignore` contra secretos, IDE, builds, `.env`, PlatformIO y Node.
2. Ejecutar secret scan del worktree y del contenido a versionar.
3. Clasificar y corregir exposiciones antes del commit.
4. Agregar Maven Wrapper aprobado.
5. Inventariar POMs y orden de build.
6. Ejecutar build backend por modulo desde Wrapper.
7. Ejecutar `npm ci`, lint y build de jarvis-web.
8. Revalidar firmware con PlatformIO.
9. Ejecutar validacion sintactica de ambos Compose.
10. Registrar divergencias y proponer Compose canonico.
11. Delimitar commit base, crear SHA y configurar remote.
12. Abrir rama P0 con issue/alcance.

### Evidencia

- reporte de secret scan sin valores sensibles;
- versiones de herramientas;
- logs de build;
- reporte Compose;
- SHA del baseline;
- `git remote -v`;
- lista priorizada de fallos.

### Gate semanal

`PASS` si el repo queda respaldado y cada build tiene resultado reproducible.
Un build puede estar `FAIL` al inicio de la semana, pero debe existir causa
reproducible y plan acotado. No se inicia conexion frontend si backend no puede
arrancar.

## 5. Semana 2 - Flujo device/event

### Objetivo

Obtener el primer flujo durable del producto.

### Actividades

1. Aprobar contratos P0 de Device y Event.
2. Confirmar `device-service`/`devices` como fuente canonica.
3. Confirmar `event-service`/`events` como fuente canonica.
4. Levantar MySQL y servicios owners.
5. Crear y consultar un dispositivo demo.
6. Enviar `user.attention_started` desde simulador.
7. Enviar `device.heartbeat`.
8. Persistir evento con idempotencia.
9. Hacer heartbeat durable segun ADR.
10. Corregir dispositivo desconocido y payload invalido.
11. Normalizar codigos HTTP y error model.
12. Agregar smoke tests y pruebas API/MySQL minimas.
13. Ejecutar restart y consultar nuevamente.

### Evidencia

- request/response sanitizados;
- filas/consultas verificadas sin secretos;
- prueba de reinicio;
- log de correlation ID;
- casos negativos;
- reporte de pruebas P0.

### Gate semanal

`PASS` si device, event y estado afirmado sobreviven reinicio, los errores no
son HTTP 200 falsos y no se usan tablas duplicadas de Core.

## 6. Semana 3 - Dashboard real y seguridad minima

### Objetivo

Mostrar el flujo real con separacion de usuarios y dispositivos suficiente para
una demo controlada.

### Actividades frontend

1. Inventariar seeds usados por el flujo principal.
2. Crear/estabilizar API client y base URL configurable.
3. Conectar listado/detalle de devices.
4. Conectar health/ultima conexion.
5. Conectar eventos recientes.
6. Agregar loading, error, empty, offline y retry.
7. Mantener Admin Mode tecnico y Client Mode simple.
8. Eliminar seeds del recorrido principal o etiquetarlos como demo.

### Actividades seguridad

1. Aprobar ADR de identidad minima.
2. Implementar login/JWT y roles ADMIN/CLIENT.
3. Derivar usuario desde token.
4. Ignorar o rechazar `X-User-Id` como autoridad.
5. Introducir tenant y ownership en el alcance P0.
6. Introducir credencial individual/revocable de dispositivo.
7. Configurar CORS local exacto.
8. Normalizar errores y correlation ID.
9. Auditar login, device, event y fallos criticos.
10. Agregar pruebas 401/403/cross-tenant/key revocada.

### Control de alcance

JWT, tenant y device auth en una semana pueden exceder la capacidad de una sola
persona si requieren migraciones profundas. En ese caso:

- se prioriza identidad backend y pruebas negativas;
- se mantiene la demo aislada/local;
- no se usan datos reales;
- no se inicia piloto;
- el gate queda `BLOCKED`, no parcialmente aprobado para cloud.

### Evidencia

- video corto de Admin y Client;
- captura de estados UX;
- pruebas de acceso permitido/denegado;
- evento real visible;
- ausencia de JSON tecnico en Client Mode;
- inventario de seeds restantes.

### Gate semanal

`PASS` si el dashboard principal usa APIs reales y las pruebas de identidad,
tenant, ownership y device auth definidas para P0 pasan. Si seguridad falla, la
UI puede demostrarse solo como demo interna aislada.

## 7. Semana 4 - Demo local y evidencia

### Objetivo

Empaquetar una demostracion reproducible y convertirla en evidencia tecnica
util para validacion comercial.

### Actividades

1. Preparar dataset demo sintetico e identificado.
2. Ejecutar cold start del runtime local.
3. Crear dispositivo demo.
4. Enviar heartbeat y evento demo.
5. Mostrar evento y estado en Admin Mode.
6. Mostrar Client Mode sin lenguaje tecnico.
7. Ejecutar casos offline/error/retry.
8. Repetir el guion con una segunda persona.
9. Grabar video y capturas sin secretos.
10. Actualizar guia local-demo y acceptance checklist.
11. Crear reporte con commit, ambiente, endpoints y resultado.
12. Actualizar `MVP_EVIDENCE_PLAN` y readiness de Fondo Emprender.
13. Preparar guion y consentimiento para entrevistas reales.
14. Contactar prospectos sin afirmar que existe piloto validado.
15. Solicitar orientacion SENA-SBDC sobre elegibilidad y convocatoria vigente.

### Evidencia

- demo report;
- video;
- capturas;
- logs sanitizados;
- checklist MVP;
- SHA y versiones;
- listado de entrevistas agendadas, solo si existen;
- readiness actualizado.

### Gate semanal

`PASS` si una segunda persona reproduce el flujo desde la guia y la evidencia
permite distinguir datos demo, capacidades reales y vision futura.

## 8. Entregables por semana

| Semana | Entregable | Evidencia | Criterio de aceptacion | Riesgo | Mitigacion |
|---|---|---|---|---|---|
| 1 | Baseline y build report | SHA, remote, scan, logs | Resultado reproducible por modulo | Fallos numerosos | Priorizar owners P0; no refactor masivo |
| 2 | Flujo Device/Event durable | API report, DB, restart | Evento/heartbeat afirmado sobreviven reinicio | Duplicidad/errores | Usar tablas canonicas y contratos |
| 3 | Dashboard real + security baseline | UI, tests 401/403, seed inventory | Flujo real y separacion P0 | Seguridad excede tiempo | Demo interna aislada; gate sigue bloqueado |
| 4 | Local-demo evidence pack | Video, guia, checklist, report | Segunda persona reproduce | Demo artesanal | Cold start y guion versionado |

## 9. Plan diario sugerido

| Dias | Foco | Salida |
|---|---|---|
| 1-2 | Gitignore, scan, inventario | Alcance seguro |
| 3-4 | Wrapper y backend | Fallos reproducibles |
| 5-6 | Frontend/firmware/Compose | Matriz de build |
| 7 | Baseline/remote/rama | Gate 0 |
| 8-9 | Runtime MySQL + owners | Gate 2 parcial |
| 10-11 | Device | Create/get |
| 12-13 | Event | Ingest/list |
| 14 | Heartbeat/restart | Durabilidad |
| 15 | Errores/tests | Gate 3 |
| 16-18 | API client y dashboard | Datos reales |
| 19-21 | Identity/JWT | Usuario backend |
| 22-23 | Tenant/ownership | Separacion |
| 24 | Device auth/CORS/audit | Security baseline |
| 25 | Acceptance tecnica | Gate 5 |
| 26-27 | Dataset y guion demo | Local-demo |
| 28 | Repeticion/video | Evidencia |
| 29 | Readiness/entrevistas | Paquete comercial inicial |
| 30 | Revision de gates | Decision continuar/corregir |

Este cuadro orienta, no autoriza omitir gates. Los dias se desplazan si aparece
un bloqueo reproducible.

## 10. Responsables recomendados

| Area | Responsable primario | Aprobador |
|---|---|---|
| Git/release | Release Manager | CTO |
| Backend/build | Backend Lead | CTO |
| Device/Event | Owners de servicio | Arquitecto Software |
| Frontend | Frontend Lead | Product Manager |
| Firmware | IoT/Firmware Engineer | CTO |
| Seguridad | Security Engineer | CTO |
| Datos/migraciones | Database Architect | CTO |
| Demo/evidencia | QA + Product | Product Manager |
| Comercial/entrevistas | Business Validation Lead | Product Manager |
| Fondo Emprender | Asesor/gestor | Representante del proyecto |

Si una sola persona cumple varios roles, debe mantener revisiones separadas:
quien implementa no debe autoaprobar evidencia critica sin una segunda lectura.

## 11. Indicadores del ciclo

No se usan porcentajes artificiales de avance. Se reportan conteos verificables:

- builds PASS/FAIL/BLOCKED;
- servicios P0 con readiness real;
- endpoints P0 probados;
- casos negativos PASS;
- seeds retirados del flujo principal;
- pasos de demo reproducidos;
- secretos detectados y resueltos;
- evidencias ligadas a SHA;
- entrevistas realizadas con soporte, si existen.

## 12. Criterios de decision al dia 30

### Continuar a validacion/piloto

Solo si:

- Gates 0-6 estan `PASS`;
- datos reales pueden tratarse con consentimiento;
- soporte y rollback local estan definidos;
- el candidato acepta alcance y riesgos.

### Continuar solo con demo interna

Si el flujo tecnico pasa pero seguridad P0 o soporte siguen incompletos.

### Replanificar

Si builds, MySQL, Device/Event o Compose siguen bloqueados. La prioridad
permanece en corregir la base, no agregar chat, Core comercial o cloud.

## 13. Que no hacer en estos 30 dias

- cloud;
- ML;
- agentes;
- Automation interservicio;
- audio avanzado;
- RAG;
- embeddings;
- Learning funcional;
- recomendaciones automaticas;
- app movil;
- rediseño completo;
- nuevos microservicios;
- broker/event bus;
- migracion de motor DB;
- limpieza de 88 tablas;
- pilotos inventados;
- metricas o clientes inventados;
- presentar seeds como evidencia real;
- declarar MVP o Fondo Emprender listos sin gates.

## 14. Siguiente ciclo despues de 30 dias

Si el resultado es `PASS`, el siguiente ciclo debe concentrarse en:

1. resolver ADR comercial;
2. validation/pilots/evidence;
3. entrevistas y pricing;
4. primer piloto controlado;
5. modelo financiero;
6. chat seguro solo si aporta al piloto;
7. cloud unicamente despues de local-demo estable.

Si el resultado es `BLOCKED`, el siguiente ciclo conserva el mismo objetivo y
atiende las causas registradas. No se avanza a capacidades futuras para ocultar
la falta de un flujo basico verificable.

# Integration Test Plan - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Estado: plan documental; implementacion y ejecucion pendientes

## 1. Proposito

Definir las pruebas de integracion minimas para verificar el flujo real del MVP:

```text
ESP32/simulador
  -> event-service / device-service
  -> MySQL
  -> jarvis-web
  -> Conversation API de ai-gateway, cuando aplique
```

El plan valida fronteras entre procesos. No considera un test unitario con mocks
como evidencia de integracion.

## 2. Estado actual

- Backend no tiene build validado.
- Frontend no tiene build validado.
- Docker y Compose no estan validados.
- Local-demo no esta validada.
- No existe Maven Wrapper.
- No hay remote oficial ni baseline completo.
- Service boundaries, contratos, seguridad y ambientes estan documentados.
- Parent Maven declara Testcontainers, pero no hay usos observados.
- No existen clases `*IT.java`.
- Solo `event-service` define perfil `test`, basado en H2.
- H2 no valida diferencias de MySQL, schemas ni scripts reales.
- No hay pruebas HTTP/controller observadas.
- No hay frontend E2E.
- El simulador ESP32 puede generar eventos, heartbeat, batch y flood, pero no
  constituye una suite con aserciones reproducibles.
- Dashboard continua con seeds.
- Heartbeat del bridge esta en memoria.
- Implementacion de identidad, tenant y device auth esta pendiente.

## 3. Precondiciones

Antes de ejecutar integracion:

- baseline Git creado;
- remote oficial configurado;
- Maven Wrapper agregado;
- build de modulos activos verde;
- frontend build verde;
- Compose canónico aprobado;
- MySQL efimero o local descartable;
- datos sinteticos;
- puertos libres/configurables;
- `.env` local ignorado;
- sin secrets reales;
- endpoint contracts aprobados.

## 4. Flujos criticos P0

### Flujo 1 - Health

**Objetivo:** comprobar que un proceso esta vivo y listo.

Pasos:

1. iniciar MySQL;
2. iniciar servicio;
3. consultar liveness;
4. consultar readiness;
5. detener MySQL;
6. verificar que readiness falle sin falso `UP`;
7. restaurar MySQL.

Aceptacion:

- status HTTP correcto;
- sin secretos/configuracion en respuesta;
- readiness refleja dependencias;
- correlation ID si el contrato lo define.

### Flujo 2 - Device

**Objetivo:** crear y consultar un dispositivo en `device-service`.

Pasos:

1. crear tenant/usuario demo cuando identity exista;
2. registrar device con identificador unico;
3. consultar detalle;
4. listar;
5. intentar duplicado;
6. consultar desconocido;
7. consultar como otro tenant cuando se implemente.

Aceptacion:

- dispositivo persiste;
- respuesta coincide con contrato;
- duplicado es 409;
- desconocido es 404 uniforme;
- acceso cross-tenant es 403/404 seguro.

### Flujo 3 - Event

**Objetivo:** registrar y listar un evento durable en `event-service`.

Pasos:

1. registrar dispositivo demo;
2. enviar `user.attention_started`;
3. verificar respuesta de aceptacion;
4. consultar por eventId/deviceId/type;
5. reiniciar event-service;
6. consultar de nuevo;
7. repetir el mismo eventId;
8. enviar payload invalido.

Aceptacion:

- evento permanece tras reinicio;
- no hay duplicado;
- filtros funcionan;
- payload invalido es 400;
- error de DB no se presenta como 200.

### Flujo 4 - Heartbeat durable

**Estado:** bloqueado hasta implementar fuente canónica durable.

Pasos futuros:

1. enviar `device.heartbeat`;
2. verificar evento persistido;
3. verificar `lastSeen` del device;
4. reiniciar bridge/device-service;
5. consultar ultimo heartbeat;
6. simular expiracion y verificar offline.

Aceptacion:

- timestamps del dispositivo y servidor diferenciados;
- estado sobrevive reinicio;
- evento repetido no duplica;
- bridge RAM no es la fuente de verdad.

### Flujo 5 - Dashboard real

**Objetivo:** probar que jarvis-web presenta datos persistidos.

Pasos:

1. preparar device/event demo mediante API;
2. abrir Admin Mode;
3. consultar dispositivos;
4. consultar eventos;
5. verificar identificadores/fechas;
6. detener un backend;
7. verificar loading/error/retry;
8. abrir Client Mode.

Aceptacion:

- flujo principal no usa `platformSeed`;
- mock/demo esta etiquetado;
- Client Mode no muestra JSON, ESP32 ni microservicios;
- error no se confunde con empty state.

### Flujo 6 - Security baseline

**Estado:** bloqueado hasta implementar JWT, tenant y ownership.

Casos:

- sin token -> 401;
- token invalido/expirado -> 401;
- CLIENT accede a recurso propio;
- CLIENT no accede a recurso ajeno;
- ADMIN actua solo dentro de scope;
- tenant A no accede a tenant B;
- `X-User-Id` no altera identidad;
- endpoint interno no es accesible externamente;
- origen CORS no permitido es rechazado.

### Flujo 7 - Device auth

**Estado:** bloqueado hasta credencial individual.

Casos:

- key valida y device coincidente;
- key invalida;
- key revocada;
- device desconocido;
- header y payload no coinciden;
- replay de eventId;
- limite de frecuencia;
- respuesta uniforme sin enumeracion.

### Flujo 8 - Local demo

**Objetivo:** ejecutar un recorrido reproducible desde checkout aprobado.

Pasos:

1. preparar ambiente;
2. levantar MySQL;
3. ejecutar schema/migraciones aprobadas;
4. levantar servicios P0;
5. validar health;
6. cargar datos demo;
7. enviar evento desde simulador;
8. verificar persistencia;
9. abrir frontend;
10. verificar device/event real;
11. probar error controlado;
12. probar Conversation API solo si cumple gates;
13. archivar evidencia.

Aceptacion:

- otra persona puede repetir la guia;
- no usa PII ni secrets reales;
- el resultado identifica commit y ambiente;
- no activa servicios congelados.

## 5. Matriz de integracion

| Flujo | Servicios | Entrada | Salida esperada | Datos | Prioridad | Estado actual | Bloqueo | Criterio |
|---|---|---|---|---|---|---|---|---|
| Health | MySQL + servicio | GET health | UP/readiness real | Ninguno | P0 | Parcial | Build/Compose | Dependencia caida se refleja |
| Device create/get | device-service + MySQL | Device JSON | 201 + GET consistente | Device demo | P0 | Faltante | Sin tests/build | Persistencia y errores |
| Event ingest/list | event-service + MySQL | Event JSON | Aceptado + listado | Evento demo | P0 | Faltante | Sin tests/build | Durable/idempotente |
| Heartbeat | ESP32/bridge/device/event | heartbeat | lastSeen/event durable | Device demo | P0 | Bloqueado | RAM/no contrato final | Sobrevive reinicio |
| Dashboard | frontend + device/event | API responses | UI real | Dataset demo | P0 | Seed | APIs/capa frontend | No seed principal |
| Conversation | frontend + ai-gateway + MySQL | Mensaje | Historial durable | Chat sintetico | P0 condicional | Parcial unit | Identity/tenant | Reinicio/ownership |
| Security | identity + APIs | JWT/casos negativos | 401/403/404 | Dos tenants demo | P0 futuro | Faltante | JWT/tenant | Sin cross-tenant |
| Device auth | ESP32 + gateway/API | Key/event | Aceptado/rechazado | Key de test | P0 futuro | Parcial | Key compartida | Revocacion/replay |
| Commercial | frontend/Core/MySQL | prospect/pilot/evidence | Datos persistidos | Empresa ficticia | P1 | Desconectado | Core runtime/ADR | Trazabilidad |
| Local-demo | stack aprobado | Guion | Flujo completo | Dataset demo | P0 gate | Faltante | Todos anteriores | Repetible |

## 6. Arquitectura de entorno de prueba

### Unit

- Sin red.
- Clock/UUID controlables cuando importe.
- Repositorios y providers mock.

### Integration de servicio

- Aplicacion Spring real.
- MySQL efimero preferido.
- Provider/downstream stub.
- Schema/migraciones reales aprobadas.

### Integration multi-servicio

- Compose canónico.
- Red aislada.
- Dataset demo.
- URLs por variables.
- Logs recolectados y redactados.

### Frontend E2E

- Backend real/stub contractual segun fase.
- No interceptar como exito una API que debe ser real.
- Viewports desktop/mobile.

## 7. Simuladores

### Simulador ESP32 permitido

Puede:

- enviar heartbeat y eventos;
- generar eventId;
- probar device ID/key de test;
- producir batch controlado;
- simular backend no disponible.

Debe:

- retornar exit code;
- permitir assertions o salida estructurada;
- no tener key por defecto;
- usar eventos actuales `device.heartbeat` y
  `user.attention_started`;
- limitar flood a ambiente aislado.

El simulador actual contiene eventos legacy como clap/motion/temp. No deben
confundirse con el contrato P0 del firmware `0.4.0-attention`.

### Mocks permitidos

- provider IA;
- timeout/error downstream;
- clock;
- UUID;
- browser API en component tests;
- hardware en unit tests.

### Mocks prohibidos para aceptacion

- persistencia MySQL;
- Device/Event API del flujo principal;
- identity/tenant una vez implementados;
- heartbeat durable;
- dashboard real;
- local-demo.

### Reemplazo

Un mock se retira del gate cuando:

1. existe contrato aprobado;
2. provider real compila;
3. ambiente de integracion existe;
4. hay fixture seguro;
5. error/fallback esta definido.

## 8. Errores a validar

| Caso | Status esperado | Asercion |
|---|---:|---|
| Payload invalido | 400 | campos seguros y correlation ID |
| Sin credencial | 401 | sin detalle de existencia |
| Token/key invalido | 401 | error uniforme |
| Rol insuficiente | 403 | sin datos |
| Tenant incorrecto | 403/404 | no fuga cross-tenant |
| Device desconocido | 404/401 segun frontera | uniforme |
| Duplicado | 409 | sin segunda persistencia |
| Rate limit | 429 | `Retry-After` |
| MySQL no disponible | 503 | no 200 |
| Downstream 500 | 502/503 | body crudo no expuesto |
| Timeout | 504/503 | retry controlado |
| Provider IA caido | error controlado | no fallback oculto |

## 9. Pruebas de reinicio

Obligatorias para cualquier capacidad declarada durable:

- evento;
- dispositivo/lastSeen;
- conversacion/mensajes;
- idempotency key;
- piloto/evidencia;
- auditoria.

Procedimiento:

1. crear dato;
2. guardar ID;
3. reiniciar solo el servicio;
4. consultar;
5. reiniciar MySQL de forma no destructiva;
6. consultar;
7. confirmar orden y metadata.

No ejecutar `down -v` sobre datos no descartables.

## 10. Contract compatibility

Por cada cambio API:

- validar ejemplo del contrato;
- campo nuevo opcional;
- no cambiar semantica de status sin version;
- frontend tolera campos adicionales;
- firmware tolera respuesta minima;
- error mantiene envelope;
- documentar version `/api/v1`.

No se necesita una plataforma compleja de consumer-driven contracts en P0.
JSON schema/OpenAPI y tests HTTP pueden cubrir el primer gate.

## 11. Evidencia de prueba

Plantilla:

```text
TEST EXECUTION REPORT

Test ID:
Fecha:
Ejecutor:
Commit:
Rama:
Ambiente:
Servicios/versiones:
Comando:
Precondiciones:
Datos de prueba:
Endpoint/flujo:
Request sanitizado:
Status/response sanitizado:
Resultado esperado:
Resultado observado:
Logs relevantes:
Captura/enlace:
Defecto relacionado:
Estado: PASS | FAIL | BLOCKED
Notas:
```

Reglas:

- no adjuntar tokens, passwords, WiFi o `.env`;
- redactar PII;
- payload completo solo si es sintetico;
- capturas con ambiente y fecha;
- un `BLOCKED` no cuenta como `PASS`;
- conservar evidencia junto a HU/release.

## 12. Trazabilidad

Cada test debe enlazar:

- requisito/contrato;
- riesgo;
- servicio owner;
- caso positivo/negativo;
- defecto;
- commit de correccion;
- resultado por ambiente.

IDs sugeridos:

- `BVT-*`: build verification;
- `SMK-*`: smoke;
- `API-*`: endpoint;
- `INT-*`: integration;
- `SEC-*`: security;
- `PRV-*`: privacy;
- `WEB-*`: frontend;
- `IOT-*`: firmware;
- `DEM-*`: local-demo.

## 13. Orden de implementacion

1. Maven Wrapper y builds.
2. Smoke health.
3. API tests de device-service.
4. API tests de event-service.
5. MySQL integration para devices/events.
6. Error model y downstream failures.
7. Dashboard real.
8. Conversation API durable.
9. JWT/tenant/ownership.
10. Device auth.
11. Firmware + simulador contractual.
12. Local-demo acceptance.

## 14. Fuera de alcance P0

- Learning observando automaticamente.
- Recomendaciones.
- Automatizaciones ejecutadas.
- Tools/MCP.
- Audio.
- ML.
- Cloud demo.
- Load test de millones de usuarios.
- Chaos engineering.


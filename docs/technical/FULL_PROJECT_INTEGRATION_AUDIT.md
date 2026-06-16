# FULL PROJECT INTEGRATION AUDIT

Fecha de auditoria: 2026-06-13  
Proyecto: Cognitaria Systems / Maximo Core  
Alcance: repositorio completo `MPV`  
Tipo: auditoria estatica, de integracion, arquitectura, producto, seguridad y operacion  
Regla aplicada: no se modifico codigo ni configuracion. Este documento es el unico artefacto creado.

## 1. Resumen ejecutivo

El repositorio contiene una base tecnica valiosa, pero no representa hoy un unico
producto integrado. Coexisten cuatro lineas:

1. El stack IoT historico: `device-service`, `event-service`,
   `automation-service` y simuladores.
2. La experiencia conversacional actual: `jarvis-web` y `ai-gateway`, con chat
   persistente en MySQL.
3. El backend de negocio: `cognitaria-core-service`, con validacion comercial,
   dispositivos, eventos, conocimiento y un motor de aprendizaje.
4. Una arquitectura enterprise y de IA mucho mas amplia, principalmente
   documental y SQL, que aun no tiene runtime ni datos suficientes.

La conexion real mas completa es:

```text
jarvis-web
  -> ai-gateway :8087
  -> MySQL (conversaciones)
  -> proveedor IA OpenAI/Ollama/mock
  -> event-service :8082 y device-service :8081 mediante tools

ESP32
  -> ai-gateway /api/v1/bridge/esp32
  -> event-service para eventos genericos
  -> MySQL
```

Esta ruta es parcial:

- El frontend activo solo conecta de forma real el chat.
- La mayoria del dashboard usa datos semilla.
- El heartbeat ESP32 se conserva en memoria del `ai-gateway`, no en el registro
  de dispositivos.
- `automation-service` no recibe eventos de `event-service` entre procesos.
- `cognitaria-core-service` no esta desplegado por ningun Compose.
- No existe identidad real, autorizacion por usuario ni aislamiento de datos.
- El repositorio Git solo rastrea nueve documentos; casi todo el producto esta
  sin versionar y no existe remote configurado.

Veredicto: la vision de Cognitaria es coherente en sus ADR y en varios dominios,
pero el runtime, los datos, la documentacion y el despliegue aun no obedecen una
sola arquitectura. El mayor riesgo no es falta de componentes, sino exceso de
implementaciones paralelas sin una fuente de verdad operativa.

## 2. Metodo y limites

Se revisaron:

- estructura y estado Git;
- POM padre y POM de cada modulo;
- controladores, servicios, entidades, repositorios y configuraciones;
- frontend activo, APIs, navegacion, datos semilla y codigo no alcanzable;
- firmware, dependencias, pines, eventos y flujo HTTP;
- ambos archivos Compose y Dockerfiles;
- los ocho scripts SQL;
- documentacion raiz, `docs/`, CKS y `context/`;
- utilidades en `tools/` y toolchain local en `.tools/`;
- configuraciones de seguridad y secretos de ejemplo.

Validaciones ejecutadas:

| Validacion | Resultado |
|---|---|
| `npm.cmd run build` en `frontend/jarvis-web` | Exitoso, Vite 8.0.14 |
| `pio run` en `esp32/firmware` | Exitoso |
| Uso de firmware | RAM estatica 14.4%, flash 74.1% |
| `docker compose config --services` raiz | Exitoso |
| `docker compose -f deployment/docker-compose.yml config --services` | Exitoso con advertencias |
| Build Maven completo | No ejecutable: no hay Maven ni Maven Wrapper |
| Runtime Docker | No ejecutable: Docker Engine no disponible |

Por lo anterior, los fallos de compilacion o arranque identificados solo por
codigo se marcan como riesgos estaticos. No se presentan como ejecucion
confirmada.

## 3. Estado del repositorio

### 3.1 Git

- Rama actual observada: `docs/HU-000-CAVY-industrial-workflow`.
- Ultimo commit: `f2fdbb7`, 2026-06-10.
- No existe remote Git configurado.
- Solo hay nueve archivos rastreados, todos documentales:
  - cuatro en `docs/deployment/`;
  - cuatro en `docs/development/`;
  - `docs/security/security-baseline.md`.
- Backend, frontend, firmware, Compose, SQL, README y casi toda la documentacion
  aparecen como untracked.

Impacto: no hay trazabilidad confiable del producto, no se puede reproducir una
version, revisar cambios, revertir defectos ni construir CI sobre el estado real.
Este es un riesgo P0.

### 3.2 Carpetas productivas y generadas

| Ruta | Clasificacion | Estado |
|---|---|---|
| `backend/` | Fuente productiva/transicional | Ocho modulos Maven |
| `frontend/jarvis-web/` | Fuente productiva principal | Compila |
| `esp32/firmware/` | Fuente productiva de firmware | Compila |
| `deployment/` | Infraestructura transicional | Compose divergente y parcialmente roto |
| `docs/CKS/` | Documentacion canonica propuesta | Amplia, parcialmente vacia |
| `docs/technical/`, `docs/iot/`, etc. | Auditorias y anexos | Utiles, con snapshots obsoletos |
| `context/` | Contexto consumido por IA | Activo pero desactualizado |
| `tools/` | Utilidades de desarrollo/demo | Varias generaciones superpuestas |
| `.tools/` | Toolchain local generado | PlatformIO 6.1.19, no es producto |
| `**/target/` | Build generado | No debe versionarse |
| `frontend/jarvis-web/node_modules/` | Dependencias instaladas | No debe versionarse |
| `frontend/jarvis-web/dist/` | Build generado | No debe versionarse |
| `esp32/firmware/.pio/` | Build/cache generado | No debe versionarse |
| `tools/simulator/target/` | Build generado | No debe versionarse |
| `test-audio.wav` | Fixture manual | Debe moverse a fixtures o eliminarse |
| `deployment/mysql/init/seed.sql/` | Directorio vacio anomalo | Debe eliminarse |

## 4. Estructura y mapa de modulos

```text
MPV/
|-- backend/
|   |-- shared
|   |-- device-service
|   |-- event-service
|   |-- automation-service
|   |-- ai-service
|   |-- ai-gateway
|   |-- user-service
|   `-- cognitaria-core-service
|-- frontend/
|   `-- jarvis-web
|-- esp32/
|   `-- firmware
|-- deployment/
|   |-- docker-compose.yml
|   `-- mysql/init/*.sql
|-- docs/
|   |-- CKS
|   |-- technical, iot, frontend, security, database, ai...
|   `-- documentos historicos en raiz
|-- context/
|-- tools/
|   |-- simulator
|   |-- jarvis-chat
|   `-- jarvis-console
|-- .tools/platformio
|-- docker-compose.yml
|-- README.md
|-- STATUS.md
|-- TODO.md
`-- QUICK_START.md
```

## 5. Mapa de servicios backend

| Modulo | Puerto | Responsabilidad real | Persistencia | Estado |
|---|---:|---|---|---|
| `shared` | N/A | DTO y entidades legacy compartidas | N/A | Libreria; incluye `Device` duplicado |
| `device-service` | 8081 | CRUD, status, heartbeat y actividad de dispositivos legacy | `devices` | Implementado, sin auth |
| `event-service` | 8082 | Ingreso, idempotencia basica y consulta de eventos | `events` | Implementado |
| `automation-service` | 8083 | CRUD de reglas, SpEL y ejecuciones | `automation_rules`, `rule_executions` | Aislado del bus de eventos |
| `user-service` | 8084 | Solo health de identidad | Ninguna intencional | Placeholder |
| `ai-service` | 8085 | Proxy IA historico | Hereda JPA sin necesidad clara | Clientes mock, fuera del runtime objetivo |
| `ai-gateway` | 8087 | Chat, agente, proveedores, tools, bridge ESP32, MCP facade | Conversaciones y ejecuciones | Principal entrada IA |
| `cognitaria-core-service` | 8090 | Negocio, validacion, Core Device/Event, conocimiento, learning | `core_*`, `cle_*` | Amplio, no desplegado |

### 5.1 Dependencias backend detectadas

Base comun heredada por todos los hijos desde `backend/pom.xml`:

- Java 21;
- Spring Boot 3.3.0;
- Spring Web;
- Spring Data JPA;
- Spring Security;
- Validation;
- Actuator;
- MySQL Connector 8.0.33;
- Flyway, aunque esta desactivado;
- Jackson;
- Lombok;
- MapStruct;
- Springdoc OpenAPI;
- JUnit/Spring Test/Testcontainers.

Dependencias especificas:

- `event-service`: WebSocket starter, NetworkNT JSON Schema, Spring Cloud Config.
- `automation-service`: Spring Expression, WebFlux, Resilience4j.
- `ai-service`: WebFlux, Resilience4j, OkHttp.
- `ai-gateway`: Web MVC y WebFlux simultaneamente.
- `frontend`: React 18.3.1, TypeScript 5.6.3, Vite 8.0.14,
  `lucide-react`.
- firmware: Arduino ESP32, ArduinoJson 6.21.6, Adafruit GFX, SSD1306,
  WiFi, HTTPClient, Wire e I2S.

Problema: el POM padre agrega web, JPA, seguridad, MySQL y OpenAPI a todos los
modulos. Esto hace servicios pesados, ambiguos y sensibles a configuraciones que
no necesitan. `user-service`, por ejemplo, hereda JPA/MySQL aunque solo tiene un
health endpoint y no define datasource.

### 5.2 Fallos y brechas backend

#### Criticos

1. `automation-service` importa
   `com.maximo.event.service.EventService.EventCreatedEvent`, pero su POM no
   depende de `event-service`. Un build limpio puede fallar por clase no
   disponible.
2. Aunque compilara, Spring `ApplicationEventPublisher` solo publica dentro del
   proceso de `event-service`; un listener en otro microservicio nunca recibira
   esos eventos.
3. No existe autenticacion real. `X-User-Id` es confiado desde el navegador y
   por defecto vale `1`.
4. `device-service`, `event-service` y casi todo `cognitaria-core-service`
   permiten acceso sin autenticacion.

#### Altos

1. `user-service` es un placeholder y puede fallar al arrancar por la herencia
   global de DataSource/JPA sin URL configurada.
2. `device-service` y `cognitaria-core-service` exponen dos modelos y dos APIs
   de dispositivos.
3. `event-service` y `cognitaria-core-service` exponen dos almacenes y dos APIs
   de eventos.
4. `ai-service` y `ai-gateway` duplican la responsabilidad de proveedores IA.
5. `MemoryService` y `LearningService` del gateway siguen en memoria, a pesar de
   existir conversaciones persistentes y un learning engine separado.
6. Flyway esta incluido pero desactivado. El esquema depende de scripts de
   inicializacion que solo se ejecutan con una base vacia.

#### Medios

1. `BackendHttpClient` usa WebClient con `.block()`.
2. La seleccion de tools en `AiOrchestratorService` se basa en palabras clave.
3. El device por defecto se fija en `esp32_01`.
4. Actuadores devuelven `QUEUED/simulated`; no existe adaptador de hardware.
5. `event-service` conserva logging SQL DEBUG y bind TRACE en la configuracion
   base.
6. La documentacion de WebSocket no corresponde a una implementacion visible.

## 6. Mapa de IA

### 6.1 Implementado

- Registro de proveedores: OpenAI, Ollama, Gemini reservado y mock.
- Fallback de proveedor.
- STT OpenAI y mock.
- Context loader desde `context/`.
- Registro y validacion de tools.
- Confirmacion para tools peligrosas.
- Persistencia de:
  - `chat_conversations`;
  - `chat_messages`;
  - `agent_runs`;
  - `agent_tool_calls`.
- Idempotencia de mensajes por conversacion.
- Persistencia de error del agente.
- Ownership logico por `userId`.

### 6.2 Parcial o desconectado

- El ownership no es seguridad porque el cliente controla `X-User-Id`.
- `chat_feedback` existe en SQL, pero no se observo flujo integrado equivalente.
- La memoria STM de `/api/v1/ai/memory/query` sigue en RAM.
- `/api/v1/learning` del gateway usa heuristicas/memoria y duplica el learning
  engine persistente del Core.
- El MCP es una facade HTTP, no un servidor MCP productivo independiente.
- No existe evaluacion formal de calidad, costo, seguridad o regresion de
  prompts/proveedores.

## 7. Mapa frontend

### 7.1 Aplicacion activa

Entrada:

```text
App.tsx
  -> CognitariaApp
  -> AppShell
  -> AdminMode | ClientMode
```

Navegacion:

- 16 rutas admin, una oculta.
- 4 rutas cliente.
- Enrutamiento por `window.location.hash`, sin React Router.

Conexiones reales:

- `CodexChat` usa `useChatSession`.
- Intenta listar/crear/recuperar conversaciones desde `ai-gateway`.
- Envia mensajes a la API persistente.
- Si falla, usa `/api/v1/ai/chat`.
- Si todo el backend falla, produce respuestas locales basadas en datos semilla.
- Conserva copia limitada en `localStorage`.

### 7.2 Datos simulados

`platformSeed.ts` alimenta:

- metricas;
- dispositivos;
- eventos;
- servicios;
- pilotos;
- automatizaciones;
- historial inicial;
- archivo interno.

Los datos muestran 32 dispositivos, 11 pilotos y servicios online, pero no
provienen del backend. Estan fechados al 2026-06-04 y pueden inducir a interpretar
un prototipo visual como estado operativo real.

### 7.3 Codigo frontend desconectado

Existe una generacion anterior:

- `src/admin/AdminDashboard.tsx`;
- `src/admin/adminData.ts`;
- `src/api/coreApi.ts`;
- `src/components/ChatWindow.tsx`;
- `Composer.tsx`;
- `Sidebar.tsx`;
- `RightDrawer.tsx`;
- `Esp32Panel.tsx`;
- `SystemStatus.tsx`;
- `ToolsPanel.tsx`;
- `LearningLab.tsx`;
- `MaximoNodeEventsView.tsx`.

`AdminDashboard.tsx` si conecta `cognitaria-core-service`, pero no forma parte
del arbol renderizado actual. El resto de ese conjunto pertenece a la consola
anterior o solo se referencia entre si.

### 7.4 Riesgos frontend

- No hay login, sesion, token ni autorizacion.
- `VITE_DEV_USER_ID` permite seleccionar identidad desde el cliente.
- Botones visibles no tienen accion real.
- Admin y cliente pueden alternarse sin permiso.
- No hay tests unitarios, de componentes ni E2E.
- No existe Dockerfile ni inclusion del frontend en Compose.
- El fallback local puede ocultar una caida del backend y presentar informacion
  semilla como respuesta util.

## 8. Mapa ESP32

### 8.1 Archivos

- `esp32/firmware/platformio.ini`
- `esp32/firmware/src/main.cpp`
- `.pio/` generado localmente.

### 8.2 Hardware y pines

Pines activos en el flujo actual:

| Funcion | Pin |
|---|---:|
| Boton de atencion | GPIO 33 |
| LED de grabacion/actividad | GPIO 23 |
| LED de respuesta | GPIO 2 |
| OLED SDA | GPIO 21 |
| OLED SCL | GPIO 22 |

Pines declarados para audio, pero no inicializados en el flujo actual:

| Funcion | Pin |
|---|---:|
| INMP441 WS | GPIO 25 |
| INMP441 SCK | GPIO 26 |
| INMP441 SD | GPIO 32 |
| MAX98357A LRC | GPIO 13 |
| MAX98357A BCLK | GPIO 14 |
| MAX98357A DIN | GPIO 27 |

Sensores realmente usados: boton digital.  
Actuadores realmente usados: dos LED y OLED.  
No se usan DHT22, PIR, relay, clap analogico ni sensores ambientales, aunque
aparecen en documentacion historica.

### 8.3 Eventos y endpoints

Eventos activos:

- `user.attention_started` a
  `/api/v1/bridge/esp32/events`;
- `device.heartbeat` a
  `/api/v1/bridge/esp32/heartbeat`.

Codigo legado presente pero no activo:

- grabacion WAV;
- upload multipart `user.audio`;
- microfono I2S;
- amplificador/parlante I2S;
- estados de grabacion y respuesta de audio.

### 8.4 Riesgos IoT

- WiFi, API key y URL requieren flags manuales de build.
- No hay provisioning persistente, portal cautivo ni `Preferences`.
- No hay OTA, rollback, firma de firmware ni secure boot.
- Solo se admite un `deviceId` esperado en el gateway.
- HTTP local no ofrece TLS.
- El heartbeat no actualiza `device-service`; queda en memoria del gateway.
- El codigo muerto de audio aumenta complejidad y uso de flash.
- `DNSServer` y `WebServer` estan declarados pero no usados.
- No hay pruebas automatizadas ni validacion de larga duracion.

## 9. Mapa de datos

Se detectaron ocho scripts y 88 tablas:

| Script | Tablas | Proposito |
|---|---:|---|
| `schema.sql` | 8 | usuarios, dispositivos, eventos, reglas, tokens, auditoria |
| `02-ai-mvp2-schema.sql` | 4 | memoria y auditoria IA legacy |
| `03-business-learning-schema.sql` | 16 | organizaciones, contactos, pilotos, aprendizaje y ML |
| `04-feature-store-schema.sql` | 10 | feature store |
| `05-enterprise-data-foundation-schema.sql` | 18 | fundacion enterprise |
| `06-cognitaria-core-foundation-schema.sql` | 17 | dominios `core_*` |
| `07-chat-conversations-schema.sql` | 5 | conversaciones y agente |
| `08-cognitaria-learning-engine-schema.sql` | 10 | motor `cle_*` |

### 9.1 Duplicaciones

- `devices` frente a `core_devices`.
- `events` frente a `core_device_events`.
- organizaciones/clientes/pilotos legacy frente a `core_*`.
- `learning_observations`, `core_learning_observations` y
  `cle_learning_observations`.
- memoria/decisiones/insights en tres generaciones.
- `ml_*`, `fs_*` y `cle_*` para datasets, features y experimentos.

### 9.2 Riesgos de datos

- No hay migraciones versionadas ni rollback.
- Los scripts solo inicializan volumenes nuevos.
- Naming mezclado: camelCase y snake_case.
- No hay estrategia decidida de tenant/empresa.
- `api_tokens` contempla token plano y hash.
- La mayor parte del esquema enterprise/ML no tiene servicio que lo use.
- No hay retencion ni particionamiento operativo de eventos.
- Hay modelo adelantado a la evidencia comercial y al volumen de datos real.

## 10. Mapa de despliegue y DevOps

### 10.1 Compose raiz

Servicios:

- MySQL;
- event-service;
- device-service;
- ai-gateway.

Es el Compose mas cercano al flujo actual de chat + ESP32, pero:

- no incluye frontend;
- no incluye Core;
- no incluye identidad;
- no incluye automation-service;
- el gateway consulta automation-service y ai-service, por lo que reportara
  estado degradado;
- publica MySQL al host;
- usa defaults de desarrollo.

### 10.2 `deployment/docker-compose.yml`

Servicios:

- MySQL;
- phpMyAdmin;
- Nginx;
- event-service;
- device-service;
- automation-service;
- ai-service;
- ai-gateway.

Problemas:

- referencia `deployment/nginx/nginx.conf`, que no existe;
- comenta un frontend `frontend/dashboard`, que no existe;
- no incluye `cognitaria-core-service`;
- no incluye `user-service`;
- contiene credenciales fijas;
- usa atributo `version` obsoleto;
- conserva `ai-service`, contrario al ADR-0003;
- no existe health/dependency completa del gateway hacia sus backends.

### 10.3 Dockerfiles

- `backend/Dockerfile`: patron generico valido para construir un modulo con sus
  dependencias.
- `backend/ai-gateway/Dockerfile`: valido y especifico.
- `backend/device-service/Dockerfile`: obsoleto/roto si se usa desde el modulo;
  busca `/app/target/*.jar`, pero el jar esta en el submodulo.

### 10.4 CI/CD y observabilidad

- No se detecto pipeline CI activo.
- No hay Maven Wrapper.
- No hay estrategia de imagen/version/tag.
- Actuator existe, pero no hay colector de metricas.
- No hay logs centralizados, tracing distribuido ni alertas.
- Documentos de CI/CD existen, pero el producto no esta rastreado en Git.

## 11. Mapa de scripts y herramientas

| Herramienta | Funcion | Estado |
|---|---|---|
| `tools/simulator/simulator.py` | Genera eventos por HTTP | Util, apunta por defecto a `localhost:8080` inexistente en Compose raiz |
| `tools/simulator` Java | Segunda implementacion del simulador | Duplicada y mas costosa |
| `tools/simulator/simulate.sh` | Wrapper Bash | Historico, orientado a stack Nginx |
| `tools/jarvis-chat/chat.py` | CLI del gateway | Util, usa endpoint legacy `/api/v1/ai/chat` |
| `tools/jarvis-chat/web/` | Chat web estatico | Duplicado por `jarvis-web` |
| `tools/jarvis-console/` | Consola estatica operativa | Duplicada por `jarvis-web` |
| `demo.sh` | Demo MVP1 | Obsoleto, endpoints y topologia antiguos |
| scripts PowerShell de consolas | Servidores HTTP locales | Utiles solo para demo |

## 12. Mapa documental

Se detectaron 147 archivos en `docs/`:

| Area | Cantidad |
|---|---:|
| raiz de `docs/` | 39 |
| CKS | 57 |
| technical | 14 |
| iot | 7 |
| ai | 7 |
| frontend | 6 |
| deployment | 4 |
| development | 4 |
| architecture | 2 |
| business | 2 |
| security | 2 |
| backend | 1 |
| database | 1 |
| gobierno adicional | 1 |

### 12.1 Fortalezas

- CKS propone gobierno, trazabilidad y fuentes canonicas.
- Existen ADR para Cognitaria Core, Maximo Node y runtime minimo.
- Hay auditorias especializadas de backend, frontend, datos, seguridad e IoT.
- La documentacion empresarial reconoce la falta de evidencia real.

### 12.2 Problemas

- Mezcla JARVIS, Proyecto Maximo, Maximo Core y Cognitaria.
- `README.md`, `STATUS.md`, `QUICK_START.md` y `context/` contradicen el codigo.
- `TODO.md` es mas cercano al estado actual, pero no cubre identidad,
  consolidacion de servicios ni saneamiento de datos/documentacion.
- Hay documentos con mojibake.
- Auditorias del 3 y 4 de junio ya quedaron parcialmente obsoletas:
  conversaciones e idempotencia ahora si estan persistidas.
- `context/` es consumido por la IA, por lo que su obsolescencia puede hacer que
  el agente responda con arquitectura, hardware y estado falsos.
- CKS es la mejor candidata canonica, pero varias carpetas solo contienen README
  y plantillas.

## 13. Conexiones reales entre capas

| Origen | Destino | Conexion | Estado |
|---|---|---|---|
| `jarvis-web` | `ai-gateway` | REST conversaciones | Real |
| `jarvis-web` | `cognitaria-core-service` | `coreApi.ts` | Desconectada del UI activo |
| `ai-gateway` | MySQL | JPA conversaciones/agente | Real por codigo |
| `ai-gateway` | proveedor IA | HTTP OpenAI/Ollama | Real si se configura |
| `ai-gateway` | `event-service` | REST tools/event bridge | Real por codigo |
| `ai-gateway` | `device-service` | REST devices/health | Real por codigo |
| `ai-gateway` | `automation-service` | REST solo si `dryRun=false` | Parcial |
| `ai-gateway` | `ai-service` | Health heredado | Redundante |
| ESP32 | `ai-gateway` | HTTP + API key | Real por codigo |
| bridge ESP32 | `event-service` | POST de eventos | Real para `/events` |
| bridge heartbeat | `device-service` | Ninguna | Faltante |
| `event-service` | `automation-service` | Spring event local | No funciona entre procesos |
| `cognitaria-core-service` | frontend activo | Ninguna | Faltante |
| `cognitaria-core-service` | Compose | Ninguna | Faltante |
| frontend | Compose | Ninguna | Faltante |

### 13.1 Conexiones faltantes

1. Identidad real entre usuario, frontend, gateway y datos.
2. Frontend activo hacia APIs de negocio de Cognitaria Core.
3. Heartbeat ESP32 hacia el registro durable de dispositivos.
4. Transporte valido de eventos hacia automatizaciones.
5. Cognitaria Core y frontend dentro del runtime desplegable.
6. Learning/feedback del gateway hacia el motor persistente.
7. Auditoria y correlacion de extremo a extremo.

## 14. Que esta duplicado

1. IA: `ai-service` vs `ai-gateway`.
2. Dispositivos: `shared.Device`, `device-service.Device`,
   `cognitaria-core-service.Device`.
3. Eventos: legacy `events` vs `core_device_events`.
4. Learning: gateway en memoria, `core_*`, `cle_*`, `ai_memory_*`.
5. Frontend: UI activa, dashboard admin anterior, chat estatico y consola.
6. Simulador: Python, Java y Bash.
7. Compose: raiz y `deployment/`, con topologias distintas.
8. Documentacion: raiz historica, auditorias, CKS y `context/`.
9. Datos: modelos legacy, Core, enterprise, feature store y learning engine.

## 15. Que esta incompleto o puede romper el proyecto

### 15.1 Riesgos tecnicos

- Build backend no reproducible en el entorno actual.
- Posible fallo de compilacion de `automation-service` por dependencia de una
  clase de `event-service` no declarada.
- Posible fallo de arranque de `user-service` por JPA/DataSource heredados.
- Compose de deployment con archivo Nginx inexistente.
- Esquemas dependientes de inicializacion de volumen y no de migraciones.
- Firmware con codigo muerto y provisioning manual.

### 15.2 Riesgos de arquitectura

- Multiples fuentes de verdad para dispositivos, eventos y aprendizaje.
- Core implementado como servicio desplegable aunque ADR-0001 lo define primero
  como bounded context, no como microservicio obligatorio.
- ADR-0003 no esta reflejado por ninguno de los Compose.
- Frontend, negocio e IoT evolucionan contra contratos diferentes.
- Arquitectura enterprise adelantada respecto a runtime, usuarios y evidencia.

### P0

- Casi todo el producto no esta versionado.
- No existe identidad ni autorizacion real.
- `automation-service` tiene acoplamiento de compilacion y un bus entre procesos
  que no puede funcionar.
- No hay una topologia de despliegue que incluya el producto completo.
- `context/` puede inducir respuestas incorrectas del agente.

### P1

- Backend sin build reproducible local por falta de Maven Wrapper.
- `user-service` es placeholder con dependencias heredadas innecesarias.
- Core y frontend administrativo no estan conectados.
- Heartbeat no actualiza el registro durable de dispositivos.
- Dos fuentes de verdad para dispositivos y eventos.
- 88 tablas sin gobierno de migraciones.
- Firmware sin provisioning ni seguridad de produccion.

### P2

- UI operativa basada en seeds.
- Sin suite E2E ni pruebas de seguridad.
- Dependencias globales sobredimensionadas.
- Nombres y contratos historicos mezclados.
- Logs SQL excesivos.
- Herramientas/demo antiguas apuntan a Nginx 8080 inexistente.

## 16. Riesgos de seguridad

| Riesgo | Severidad | Evidencia |
|---|---|---|
| Suplantacion de usuario | Critica | `X-User-Id` controlado por frontend |
| APIs de datos abiertas | Critica | `permitAll` en servicios |
| Cambio libre Admin/Cliente | Alta | Selector local sin autorizacion |
| API ESP32 de un solo secreto | Alta | Un device/key global |
| Sin TLS IoT | Alta fuera de red local | HTTP |
| Credenciales DB por defecto | Alta fuera de local | YAML y Compose |
| MySQL/phpMyAdmin publicados | Alta | Compose |
| Simulacion ESP32 sin auth | Media | `/simulate` abierto |
| Logging de SQL/binds | Media/Alta | event-service |
| Token plano previsto | Alta | `api_tokens` |
| Sin rate limiting general | Alta | Solo limite puntual de audio |
| Sin auditoria transversal | Alta | Tablas/clases parciales |

No se debe exponer este runtime a Internet ni usar datos reales de clientes antes
de implementar identidad, ownership, secretos por entorno, TLS, auditoria y
politicas de datos.

## 17. Alineacion con Cognitaria

### Alineado

- Cognitaria Core como coordinador y no autoridad IA autonoma.
- Maximo Node como edge gobernado.
- Separacion del proveedor IA respecto al dispositivo.
- Conversaciones durables, idempotentes y auditables.
- Tools con permisos, confirmacion y dry-run.
- Dominios de validacion comercial, pilotos, evidencia y aprendizaje.
- CKS como sistema de conocimiento y trazabilidad.
- Enfoque humano en el circuito para acciones fisicas.

### Fuera de foco o prematuro

- Marca JARVIS dominante frente a Cognitaria/Maximo.
- Domotica historica de clap, DHT22, PIR y relay como narrativa central.
- `ai-service` mock.
- Feature store, model registry y fundacion enterprise antes de contar con datos,
  usuarios y pilotos reales.
- Multiples UIs de prueba.
- Automatizaciones fisicas sin conectividad bidireccional segura.
- Redis, MQTT, WebSocket, Kubernetes y cloud descritos como si fueran actuales.
- Microservicios adicionales antes de estabilizar el monolito modular operativo.

## 18. Oportunidades

1. Consolidar un vertical funcional: cliente -> chat -> agente -> evento ->
   Maximo Node -> evidencia.
2. Usar el chat persistente como primera fuente de telemetria de producto.
3. Convertir `ai-gateway` en BFF y frontera de identidad para frontend.
4. Mantener `device-service` y `event-service` como adaptadores transitorios,
   con plan de convergencia hacia Core.
5. Reutilizar el dominio de validacion para convertir pilotos reales en
   evidencia comercial.
6. Reducir 88 tablas a un esquema MVP gobernado.
7. Regenerar `context/` desde fuentes canonicas para mejorar respuestas IA.
8. Convertir CKS en indice de decisiones y evidencias, no en una segunda copia
   de todo el repositorio.
9. Extraer el codigo de audio del firmware hasta que exista un caso de uso
   validado; esto reduce flash y riesgo.
10. Adoptar pruebas de contrato entre firmware, gateway y event-service.

## 19. Decision exacta: que conservar, migrar, archivar y eliminar

Estas acciones son recomendaciones. No fueron ejecutadas.

### 19.1 Conservar como base

| Elemento | Decision |
|---|---|
| `frontend/jarvis-web` | Unica aplicacion web |
| `backend/ai-gateway` | BFF, conversaciones, agente, providers y bridge |
| esquema `07-chat-conversations-schema.sql` | Base del chat durable |
| `esp32/firmware` flujo attention + heartbeat | Primer vertical fisico |
| `cognitaria-core-service` validacion/conocimiento/learning | Backend de negocio |
| `device-service` y `event-service` | Adaptadores transitorios para IoT |
| ADR-0001, ADR-0002 y ADR-0003 | Decisiones rectoras |
| `docs/CKS` | Fuente documental canonica |
| simulador Python | Simulador principal |

### 19.2 Migrar

1. Migrar la conexion de `src/admin/AdminDashboard.tsx` y `coreApi.ts` hacia los
   modulos activos de `AdminMode`.
2. Migrar identidad de `X-User-Id` a un principal autenticado emitido por una
   solucion real de identidad.
3. Migrar heartbeat ESP32 para actualizar `device-service` o el Device Domain
   elegido.
4. Migrar el evento entre `event-service` y automatizaciones a REST explicito,
   outbox/broker o integracion dentro de un monolito modular.
5. Migrar scripts SQL a Flyway con baseline, orden, checksum y rollback
   operativo.
6. Migrar los datos validos de tablas legacy a un modelo Core elegido; no
   mantener escritura doble.
7. Migrar feedback/learning del gateway al learning engine persistente o
   eliminar esa facade.
8. Migrar `jarvis-chat` al contrato durable de conversaciones si se conserva
   como CLI.
9. Migrar informacion vigente de README, STATUS, QUICK_START y `context/` a una
   unica descripcion del runtime.
10. Migrar `test-audio.wav` a `tools/fixtures/audio/` solo si sigue siendo un
    fixture de prueba.
11. Migrar secretos de build ESP32 a entornos PlatformIO privados y agregar un
    flujo de provisioning.
12. Migrar la topologia a un unico Compose que incluya frontend, gateway,
    MySQL, event/device transitorios y Core cuando sea necesario.

### 19.3 Eliminar del runtime

| Elemento | Condicion |
|---|---|
| `backend/ai-service` | Retirar ya del Compose; borrar modulo cuando se confirme que ningun contrato lo consume |
| health de `ai-service` en `BackendHttpClient` | Al retirar `ai-service` |
| `deployment/docker-compose.yml` divergente | Reemplazar por el Compose canonico |
| Nginx incompleto | Eliminar hasta que exista necesidad y configuracion real |
| `backend/device-service/Dockerfile` | Usar solo Dockerfile generico |
| Spring event entre servicios | Reemplazar por integracion valida |
| `shared.Device` | Borrar tras confirmar que no hay consumidores |
| dependencias padre no usadas | Declararlas solo por modulo |

### 19.4 Eliminar codigo y herramientas duplicadas despues de migrar

- `frontend/jarvis-web/src/admin/AdminDashboard.tsx`;
- `frontend/jarvis-web/src/admin/adminData.ts`;
- componentes legacy `ChatWindow`, `Composer`, `Sidebar`, `RightDrawer`,
  `Esp32Panel`, `SystemStatus`, `ToolsPanel`, `LearningLab` y
  `MaximoNodeEventsView`;
- `tools/jarvis-chat/web/`;
- `tools/jarvis-console/`;
- simulador Java y `simulate.sh`, si Python cubre los escenarios requeridos;
- `demo.sh`;
- `deployment/mysql/init/seed.sql/`.

La eliminacion del dashboard anterior solo debe ocurrir despues de portar la
integracion util con Core al UI activo.

### 19.5 Eliminar artefactos generados del workspace distribuible

- `.tools/`;
- todos los `target/`;
- `frontend/jarvis-web/node_modules/`;
- `frontend/jarvis-web/dist/`;
- `esp32/firmware/.pio/`;
- `tools/simulator/target/`.

Ya estan cubiertos por `.gitignore`; deben regenerarse, no conservarse como
producto.

### 19.6 Archivar, no borrar sin revision

- `STATUS.md` actual;
- primera mitad historica de `QUICK_START.md`;
- documentos JARVIS/MVP1 de raiz;
- auditorias anteriores a esta;
- documentos de clap, audio y domotica que sirvan como evidencia historica;
- esquemas enterprise/feature store no usados.

Destino recomendado: `docs/archive/YYYY-MM/` con una cabecera que indique que no
representan el runtime actual. El contenido util debe migrarse antes de archivar.

## 20. Arquitectura objetivo inmediata recomendada

```mermaid
flowchart LR
    UI[jarvis-web] -->|HTTPS + identidad| GW[ai-gateway / BFF]
    ESP[Maximo Node] -->|device credential + eventId| GW
    GW --> CHAT[(MySQL chat)]
    GW --> IA[Provider IA]
    GW --> EVT[Event adapter]
    GW --> DEV[Device adapter]
    UI -->|admin business APIs| CORE[Cognitaria Core modular]
    CORE --> DB[(MySQL Core)]
    EVT --> DB
    DEV --> DB
    CORE --> LEARN[Learning gobernado]
```

Reglas:

- una identidad;
- una UI;
- un contrato de chat;
- un registro canonico de dispositivos;
- un store canonico de eventos;
- un learning engine;
- un Compose;
- CKS como documentacion canonica;
- ninguna accion fisica sin policy, confirmacion y auditoria.

## 21. Proximos pasos priorizados

### P0: control del producto

1. Versionar el repositorio completo, revisar secretos y configurar remote.
2. Agregar Maven Wrapper y ejecutar build/test limpio de todos los modulos.
3. Elegir y documentar el Compose canonico.
4. Corregir/eliminar el acoplamiento imposible entre Event y Automation.
5. Implementar identidad y ownership antes de cualquier exposicion externa.
6. Actualizar `context/` para que la IA no use estado falso.

### P1: vertical integrado

1. Incluir `jarvis-web` en el runtime.
2. Conectar AdminMode al Core real.
3. Persistir heartbeat y estado del Maximo Node.
4. Definir la fuente canonica de dispositivos y eventos.
5. Ejecutar prueba E2E: boton -> gateway -> evento -> DB -> UI.
6. Crear tests de contrato e idempotencia.

### P2: consolidacion

1. Retirar `ai-service`.
2. Retirar UIs y simuladores duplicados.
3. Adoptar Flyway y reducir modelos de datos duplicados.
4. Extraer codigo de audio no activo del firmware.
5. Consolidar documentacion historica bajo CKS.
6. Agregar CI para backend, frontend, firmware y Compose.

### P3: evolucion

Solo despues de P0-P2:

- provisioning y credenciales por dispositivo;
- OTA segura;
- MQTT si el volumen lo justifica;
- observabilidad y SLO;
- learning con evidencia y revision humana;
- feature store o ML cuando existan datos, consentimiento y evaluacion.

## 22. Conclusion

Cognitaria no necesita mas modulos para demostrar su vision. Necesita convertir
las piezas existentes en una sola cadena verificable, versionada y segura.

La mejor base actual es:

- `jarvis-web`;
- `ai-gateway`;
- MySQL para conversaciones;
- ESP32 attention/heartbeat;
- `event-service` y `device-service` como transicion;
- `cognitaria-core-service` para negocio;
- CKS como fuente documental.

El trabajo inmediato debe concentrarse en identidad, reproducibilidad, un solo
runtime, persistencia IoT, integracion Core y eliminacion controlada de
duplicaciones. Feature store, agentes avanzados, nuevos microservicios y
automatizacion fisica deben esperar.

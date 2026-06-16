# REPOSITORY ORGANIZATION PLAN

**Proyecto:** Cognitaria Systems / Maximo Core  
**Fecha de referencia:** 13 de junio de 2026  
**Estado:** plan de organizacion; no ejecutado  
**Fuente arquitectonica principal:** `docs/architecture/CONNECTED_SYSTEM_ARCHITECTURE.md`

> **ADVERTENCIA CRITICA**
>
> No debe reorganizarse fisicamente este repositorio antes de versionarlo correctamente.
>
> La auditoria encontro solo nueve archivos rastreados por Git, casi todo el producto sin
> versionar y ningun remote configurado. Mover, renombrar o eliminar rutas en este estado
> puede provocar perdida de codigo, documentacion, firmware, configuraciones o evidencia
> sin una forma confiable de recuperar el estado anterior.
>
> Antes de cualquier reorganizacion se debe revisar `.gitignore`, proteger secretos y
> generados, agregar Maven Wrapper, validar builds, crear un commit base, configurar un
> remote y abrir una rama exclusiva de reorganizacion.

---

## 1. Executive Summary

El objetivo de este plan es organizar Cognitaria Systems / Maximo Core como un monorepo
profesional sin reemplazar la arquitectura conectada ya definida ni romper el runtime que
existe hoy.

La reorganizacion propuesta parte de cuatro hechos:

1. El runtime real se concentra en `frontend/jarvis-web`, `backend/ai-gateway`,
   `backend/event-service`, `backend/device-service`, MySQL y `esp32/firmware`.
2. El repositorio no esta protegido por un versionamiento suficiente.
3. El backend no tiene Maven Wrapper y no pudo reconstruirse durante la auditoria.
4. Varias rutas describen estados ideales, legacy o parciales que no equivalen al runtime.

Por tanto, este plan no recomienda mover servicios productivos de inmediato. La primera
reorganizacion debe ser de gobierno:

- asegurar Git;
- asegurar builds;
- declarar ownership;
- crear indices y READMEs;
- clasificar runtime, soporte, legacy, generado y contexto;
- normalizar documentacion de forma gradual;
- unificar deployment en una rama con pruebas;
- mover herramientas solo despues de comprobar referencias.

La estructura objetivo MVP conserva las rutas que ya funcionan. La estructura escalable
introduce separaciones futuras como `learning-service`, `web-dashboard`, `client-app`,
`shared-ui` y despliegues cloud, pero ninguna debe crearse como servicio vacio ni sustituir
componentes actuales.

**Decision ejecutiva:** no reorganizar fisicamente todavia. Primero versionar, agregar
Maven Wrapper, asegurar builds, crear rama y documentar ownership.

---

## 2. Inputs Used

Este plan usa las siguientes fuentes:

### 2.1 Documentos y archivos inspeccionados

- `docs/architecture/CONNECTED_SYSTEM_ARCHITECTURE.md`
- `docs/technical/FULL_PROJECT_INTEGRATION_AUDIT.md`
- `README.md`
- `STATUS.md`
- `TODO.md`
- `.gitignore`
- `docker-compose.yml`
- `deployment/docker-compose.yml`
- `backend/pom.xml`
- `frontend/jarvis-web/package.json`
- `esp32/firmware/platformio.ini`
- contenido actual de `context/`

### 2.2 Estructuras inspeccionadas

- raiz del repositorio;
- `backend/`;
- `frontend/`;
- `esp32/`;
- `deployment/`;
- `docs/`;
- `tools/`;
- `.tools/`;
- `context/`.

### 2.3 Hallazgos de auditoria utilizados

- auditoria completa del 13 de junio de 2026;
- nueve archivos rastreados por Git;
- ausencia de remote;
- ausencia de Maven Wrapper;
- frontend y firmware compilables;
- backend no reconstruido durante la auditoria;
- Docker Engine no disponible durante la auditoria;
- dos Compose divergentes;
- `deployment/nginx/nginx.conf` inexistente;
- Core fuera de Compose;
- `ai-service` legacy/mock;
- automatizacion desconectada entre procesos;
- contexto IA desactualizado;
- 88 tablas con modelos solapados.

### 2.4 Limites de esta inspeccion

- No se ejecuto una reconstruccion backend porque no existe Maven Wrapper.
- No se levanto el stack Docker.
- No se validaron datos existentes dentro de volumenes MySQL.
- No se determino si `test-audio.wav` contiene datos sensibles o tiene valor de fixture.
- No se modifico ni probo ningun movimiento.
- El contenido generado o ignorado se clasifico, pero no se altero.

---

## 3. Current Repository Structure

### 3.1 Estructura raiz real

```text
MPV/
|-- .git/
|-- .tools/
|   `-- platformio/
|-- backend/
|   |-- ai-gateway/
|   |-- ai-service/
|   |-- automation-service/
|   |-- cognitaria-core-service/
|   |-- device-service/
|   |-- event-service/
|   |-- shared/
|   |-- user-service/
|   |-- Dockerfile
|   |-- Dockerfile.test
|   `-- pom.xml
|-- context/
|   |-- api_contracts.md
|   |-- architecture.md
|   |-- current_state.md
|   |-- esp32_protocol.md
|   |-- event_schema.md
|   |-- hardware_map.md
|   |-- memory.md
|   |-- project_context.md
|   |-- roadmap.md
|   |-- security_policies.md
|   `-- tool_definitions.json
|-- deployment/
|   |-- mysql/
|   |   `-- init/
|   `-- docker-compose.yml
|-- docs/
|   |-- 00-GOBIERNO-PROYECTO/
|   |-- ai/
|   |-- architecture/
|   |-- backend/
|   |-- business/
|   |-- CKS/
|   |-- database/
|   |-- deployment/
|   |-- development/
|   |-- frontend/
|   |-- iot/
|   |-- security/
|   |-- technical/
|   `-- multiples documentos Markdown en la raiz de docs/
|-- esp32/
|   `-- firmware/
|       |-- .pio/
|       |-- src/main.cpp
|       `-- platformio.ini
|-- frontend/
|   `-- jarvis-web/
|       |-- dist/
|       |-- node_modules/
|       |-- src/
|       |-- package.json
|       |-- package-lock.json
|       `-- vite.config.ts
|-- tools/
|   |-- jarvis-chat/
|   |-- jarvis-console/
|   `-- simulator/
|-- .env
|-- .env.example
|-- .gitignore
|-- demo.sh
|-- docker-compose.yml
|-- QUICK_START.md
|-- README.md
|-- SIMULATED_USERS_REPORT.md
|-- STATUS.md
|-- test-audio.wav
`-- TODO.md
```

### 3.2 Rutas esperadas que no existen actualmente

| Ruta | Estado |
|---|---|
| `backend/learning-service/` | No existe. Learning esta dentro de Core y parcialmente en `ai-gateway`. |
| `frontend/web-dashboard/` | No existe. El dashboard vive dentro de `jarvis-web`. |
| `frontend/client-app/` | No existe. Client Mode vive dentro de `jarvis-web`. |
| `frontend/shared-ui/` | No existe como paquete independiente. |
| `esp32/maximo-node/` | No existe. El firmware esta en `esp32/firmware/`. |
| `esp32/docs/` | No existe. La documentacion esta principalmente en `docs/iot/`. |
| `deployment/docker/` | No existe como carpeta. |
| `deployment/local-demo/` | No existe como carpeta. |
| `deployment/cloud-demo/` | No existe como carpeta. |
| `deployment/scripts/` | No existe como carpeta. |
| `deployment/nginx/nginx.conf` | No existe aunque el Compose de deployment lo referencia. |
| `docs/product/` | No existe con ese nombre. Hay `docs/business/` y `docs/CKS/`. |
| `docs/fondo-emprender/` | No existe con ese nombre. El contenido esta en `docs/CKS/08_FONDO_EMPRENDER/` y archivos raiz. |
| `docs/pilots/` | No existe con ese nombre. Hay contenido en `docs/business/` y `docs/CKS/06_PILOTOS/`. |
| `docs/validation/` | No existe con ese nombre. |
| `docs/testing/` | No existe con ese nombre. |
| `docs/audits/` | No existe con ese nombre. Auditorias estan en `docs/technical/`, `docs/security/` y gobierno. |
| `docs/roadmap/` | No existe con ese nombre. |
| `.tools/prompts/` | No existe. |
| `.tools/agents/` | No existe. |
| `.tools/codex/` | No existe. |
| `.tools/claude/` | No existe. |
| `.tools/workflows/` | No existe. |
| `.tools/context/` | No existe. |
| `context/PROJECT_CURRENT_STATE.md` | No existe. |
| `context/ARCHITECTURE_DECISIONS.md` | No existe. |
| `context/AI_CONTEXT_RULES.md` | No existe. |
| `context/LEGACY_CONTEXT_ARCHIVE.md` | No existe. |
| `backend/mvnw` y `backend/mvnw.cmd` | No existen. |

### 3.3 Clasificacion de alto nivel

| Ruta | Clasificacion actual | Observacion |
|---|---|---|
| `backend/` | Productiva y parcialmente integrada | Contiene servicios runtime, desconectados y legacy. |
| `frontend/` | Productiva | `jarvis-web` es el frontend real actual. |
| `esp32/` | Productiva | Firmware compilable y conectado al bridge. |
| `deployment/` | Productiva/parcial | SQL activo y Compose divergente. |
| `docs/` | Soporte critico | Memoria amplia, casi toda sin versionar y con duplicacion documental. |
| `tools/` | Soporte ejecutable | Contiene CLI, consola y simulador reales. |
| `.tools/` | Local/generada; viola convencion objetivo | Contiene un entorno PlatformIO, no activos IA. |
| `context/` | Productiva por consumo de runtime, pero desactualizada | Se monta en `ai-gateway`; puede inducir respuestas falsas. |
| `node_modules/`, `dist/`, `.pio/`, logs | Generada/temporal | No deben versionarse ni moverse como fuente. |
| `test-audio.wav` | Sospechosa/fixture no clasificado | Debe verificarse origen, privacidad y uso. |
| `demo.sh` | Herramienta ejecutable en ubicacion raiz | Candidato futuro a `tools/deployment/` o `tools/dev/`. |

---

## 4. Runtime-Relevant Paths

### 4.1 Rutas que participan en el runtime real

| Ruta | Papel actual | Prioridad |
|---|---|---:|
| `frontend/jarvis-web/` | Frontend real; chat conectado y dashboard parcialmente semilla. | Critica |
| `backend/ai-gateway/` | Chat, conversaciones, proveedores IA y bridge ESP32. | Critica |
| `backend/event-service/` | Recepcion y persistencia de eventos. | Critica |
| `backend/device-service/` | Registro, estado y endpoints de heartbeat. | Critica |
| `deployment/mysql/init/` | Inicializacion de MySQL y sus 88 tablas definidas. | Critica |
| `esp32/firmware/` | Firmware 0.4.0-attention compilable. | Critica |
| `context/` | Contexto montado en `ai-gateway` como `/context`. | Critica, con riesgo |
| `docker-compose.yml` | Topologia mas cercana al runtime actual. | Critica, parcial |
| `backend/shared/` | Tipos compartidos usados por modulos Java. | Alta |
| `backend/pom.xml` | Reactor Maven de todos los modulos. | Alta |

### 4.2 Flujo runtime comprobado o parcialmente comprobado

```text
frontend/jarvis-web
    -> backend/ai-gateway
    -> MySQL / chat_* / agent_*

esp32/firmware
    -> backend/ai-gateway bridge
    -> backend/event-service segun ruta
    -> MySQL

backend/device-service
    -> MySQL / devices
```

### 4.3 Compose actual

El `docker-compose.yml` de la raiz es el candidato a autoridad temporal porque contiene:

- MySQL;
- `event-service`;
- `device-service`;
- `ai-gateway`;
- montura de `context/`.

No constituye un stack completo porque no incluye:

- `jarvis-web`;
- identidad real;
- `cognitaria-core-service`;
- automatizacion corregida.

No debe moverse ni reemplazarse antes de crear y validar una alternativa en una rama.

---

## 5. Non-Runtime or Partially Integrated Paths

### 5.1 Backend

| Ruta | Estado | Decision de organizacion |
|---|---|---|
| `backend/cognitaria-core-service/` | Importante, implementado, fuera de Compose | Mantener ruta. Definir ownership y fronteras antes de integrarlo. |
| `backend/automation-service/` | Parcial y roto entre procesos | Mantener ruta. Corregir contrato y dependencia antes de reorganizar. |
| `backend/ai-service/` | Legacy/mock | Mantener ruta y marcar deprecado. No agregar funciones. |
| `backend/user-service/` | Placeholder | Mantener ruta; candidato a identidad minima tras decision formal. |
| learning dentro de Core | Implementado parcialmente | No extraer aun a `learning-service`. |
| learning de `ai-gateway` | Heuristico/parcial | No tratarlo como servicio canonico. |

### 5.2 Frontend

| Ruta | Estado | Decision |
|---|---|---|
| `frontend/jarvis-web/src/modules/chat/` | Conectado | Proteger. |
| `frontend/jarvis-web/src/shared/services/platformSeed.ts` | Semilla runtime | Mantener hasta reemplazo por modulo y pruebas. |
| `frontend/jarvis-web/src/modes/admin/` | Interfaz real, datos parciales | Evolucionar dentro de `jarvis-web`. |
| `frontend/jarvis-web/src/modes/client/` | Interfaz real, datos parciales | Evolucionar dentro de `jarvis-web`. |
| `frontend/jarvis-web/src/admin/` | Camino anterior/parcial | Auditar antes de mover o eliminar. |

### 5.3 Documentacion y contexto

| Ruta | Estado | Decision |
|---|---|---|
| `docs/` | Amplia, dispersa y casi toda sin versionar | Convertir en memoria oficial despues del commit base. |
| `docs/CKS/` | Biblioteca estructurada de gobierno/producto | No aplanar. Mapear ownership y duplicados primero. |
| documentos en `docs/` raiz | Mezcla de temas | Clasificar y mover gradualmente despues de versionar. |
| `context/` | Consumido por IA, pero obsoleto | No mover. Crear reemplazos canonicos antes de archivar lo viejo. |
| `.tools/` | PlatformIO local | Viola la convencion objetivo y esta totalmente ignorada. |
| `tools/` | Herramientas ejecutables reales | Conceptualmente correcto, pero sin subclasificacion. |

### 5.4 Generados, locales o sospechosos

| Ruta | Tipo | Tratamiento futuro |
|---|---|---|
| `frontend/jarvis-web/node_modules/` | Dependencia generada | Ignorar y regenerar con `npm ci`. |
| `frontend/jarvis-web/dist/` | Build generado | Ignorar y regenerar. |
| logs y `tsconfig.tsbuildinfo` del frontend | Local/generado | Ignorar. |
| `esp32/firmware/.pio/` | Build/dependencias generadas | Ignorar y regenerar. |
| `.tools/platformio/` | Entorno Python/PlatformIO local | Sustituir por setup reproducible; no versionar binarios. |
| `.env` | Secreto/local | Nunca versionar. |
| `test-audio.wav` | Fixture no gobernado | Verificar privacidad, licencia y consumidores. |
| `demo.sh` | Script ejecutable | Mover mas adelante a `tools/deployment/local-demo/`. |

---

## 6. Repository Problems Detected

### 6.1 Git y recuperacion

- Solo nueve documentos estan rastreados.
- El codigo fuente, firmware, Compose y la mayor parte de docs estan sin versionar.
- No hay remote configurado.
- `.gitignore` existe, pero debe revisarse antes de incluir el producto.
- `.tools/` se ignora por completo, lo cual entra en conflicto con la nueva convencion
  que reserva esa ruta para prompts y reglas IA potencialmente versionables.

### 6.2 Build

- No existe Maven Wrapper.
- El backend depende de Maven instalado globalmente.
- El backend no pudo reconstruirse durante la auditoria.
- El POM raiz agrega todos los modulos, incluso legacy y parciales.
- No existe evidencia reciente de build limpio de todos los servicios.

### 6.3 Deployment

- Hay dos Docker Compose divergentes.
- El Compose de `deployment/` referencia un `nginx.conf` inexistente.
- El Compose de `deployment/` incluye `ai-service` legacy.
- El Compose raiz no incluye frontend, Core ni identidad.
- Ninguno representa un runtime completo aprobado.
- Credenciales por defecto y fijas requieren tratamiento seguro.

### 6.4 Backend

- Core duplica conceptos de dispositivos y eventos.
- `automation-service` usa un mecanismo entre procesos que no funciona.
- `automation-service` referencia una clase Java sin dependencia declarada.
- `ai-service` compite conceptualmente con `ai-gateway`.
- `user-service` no implementa identidad productiva.
- Learning aparece en mas de un lugar.

### 6.5 Frontend

- `jarvis-web` es productivo, pero solo el chat esta realmente conectado.
- Dashboard, pilotos, dispositivos, servicios y metricas usan principalmente semilla.
- Hay caminos de UI actuales y anteriores dentro del mismo proyecto.
- Separar fisicamente Admin/Client ahora aumentaria riesgo sin resolver integracion.

### 6.6 Firmware

- El firmware compila y debe protegerse.
- La ruta se llama `firmware`, no `maximo-node`.
- Existe codigo de audio inactivo.
- `.pio/` ocupa espacio local y no es fuente.
- La instalacion local de PlatformIO esta dentro de `.tools/`.

### 6.7 Documentacion y contexto

- `docs/` mezcla documentos en raiz y carpetas tematicas.
- Existen posibles duplicados entre `docs/`, `docs/technical/` y `docs/CKS/`.
- `README.md` y `STATUS.md` describen estados anteriores o idealizados.
- `context/current_state.md` afirma disponibilidad de componentes no verificada.
- El contexto esta montado directamente por `ai-gateway`.

### 6.8 Riesgo principal

Mover archivos antes de estabilizar Git, builds y referencias puede:

- romper imports;
- romper rutas de Docker build;
- romper volumenes Compose;
- romper enlaces documentales;
- romper scripts;
- romper PlatformIO;
- perder archivos no rastreados;
- ocultar la diferencia entre runtime real y estructura ideal.

---

## 7. Folder Ownership Rules

### 7.1 `backend/`

Debe contener:

- servicios Java/Spring Boot ejecutables;
- modulo parent Maven;
- librerias Java compartidas estables;
- Dockerfiles de build backend;
- pruebas de backend;
- OpenAPI propio de cada servicio cuando corresponda.

No debe contener:

- frontend;
- firmware;
- binarios de Maven;
- instalaciones locales;
- scripts SQL globales de inicializacion;
- documentacion empresarial;
- secretos;
- implementaciones compartidas entre servicios por conveniencia.

Reglas:

- cada servicio tiene propietario funcional;
- cada servicio tiene `README.md`, POM, source, tests y configuracion;
- `shared/` contiene contratos o utilidades estables, no clases internas de servicios;
- un servicio no importa clases de implementacion de otro;
- legacy se marca explicitamente y no recibe funciones nuevas.

### 7.2 `frontend/`

Debe contener:

- aplicaciones web o moviles;
- paquetes UI compartidos cuando existan dos consumidores reales;
- pruebas frontend;
- configuracion de build frontend.

No debe contener:

- servicios backend;
- fixtures productivos disfrazados de API;
- binarios generados;
- secretos;
- copias de contratos backend mantenidas manualmente si pueden generarse.

Reglas:

- `jarvis-web` sigue siendo el frontend principal;
- Admin Mode y Client Mode se separan primero por modulos y permisos, no por repositorios;
- `shared-ui` se crea solo cuando haya reutilizacion real;
- `web-dashboard` o `client-app` son futuros, no sustitutos inmediatos.

### 7.3 `esp32/`

Debe contener:

- proyectos PlatformIO de dispositivos;
- codigo fuente del firmware;
- configuracion de placa;
- pruebas de firmware;
- archivos de hardware estrictamente ligados al firmware.

No debe contener:

- `.pio/`;
- credenciales WiFi;
- API keys;
- instalacion local de PlatformIO;
- documentacion general duplicada.

Reglas:

- conservar `esp32/firmware/` durante el MVP;
- renombrar a `maximo-node/` solo en una migracion propia;
- documentacion de arquitectura IoT oficial permanece en `docs/esp32/` o `docs/iot/`
  hasta normalizar nombres.

### 7.4 `deployment/`

Debe contener:

- Compose, overlays y perfiles;
- Dockerfiles de infraestructura si no pertenecen a un servicio;
- SQL de inicializacion y migraciones operativas;
- scripts de despliegue;
- configuracion de proxy;
- plantillas de variables;
- runbooks ligados al despliegue.

No debe contener:

- secretos reales;
- volumenes de datos;
- copias completas divergentes del mismo stack;
- codigo de aplicacion;
- imagenes o artefactos compilados.

Reglas:

- una topologia base;
- diferencias por override/perfil;
- health checks;
- variables documentadas;
- local-demo y cloud-demo derivan de la misma definicion.

### 7.5 `docs/`

Debe ser la memoria oficial versionada del proyecto:

- arquitectura;
- auditorias;
- backend;
- frontend;
- ESP32;
- datos;
- deployment;
- seguridad;
- testing;
- producto;
- pilotos;
- validacion;
- fondo emprender;
- roadmap.

No debe:

- afirmar que una propuesta esta implementada sin evidencia;
- mantener duplicados sin indicar autoridad;
- mezclar documentos actuales y legacy sin estado;
- incluir secretos o datos personales no autorizados.

Reglas:

- cada documento incluye estado, fecha, owner y fuente;
- indices por area;
- ADR para decisiones;
- auditorias inmutables salvo correcciones identificadas;
- documentos obsoletos se archivan, no se reescriben como si fueran actuales.

### 7.6 `tools/`

Convencion obligatoria:

> `tools/` contiene herramientas ejecutables reales del proyecto.

Debe contener:

- scripts dev;
- utilidades de base de datos;
- herramientas de firmware;
- seed data;
- testing;
- simuladores;
- deployment;
- comandos de demo local;
- automatizaciones tecnicas ejecutables.

Debe ser reproducible y seguro:

- scripts pequenos y documentados;
- dependencias declaradas;
- sin secretos;
- sin toolchains binarios completos;
- sin prompts de agentes.

### 7.7 `.tools/`

Convencion obligatoria:

> `.tools/` contiene asistencia IA y contexto operativo de agentes.

Debe contener:

- prompts;
- definiciones de agentes;
- instrucciones de Codex;
- instrucciones de Claude;
- workflows de asistencia;
- auditorias de IA;
- plantillas de trabajo;
- contexto operativo para agentes.

No debe contener:

- PlatformIO;
- virtualenvs;
- binarios;
- scripts productivos;
- migraciones SQL;
- secretos;
- artefactos de build.

### 7.8 `context/`

Debe contener exclusivamente contexto canonico, reducido y validado que puede ser montado
por el runtime de `ai-gateway`.

Debe diferenciarse de `.tools/context/`:

| Ruta | Consumidor | Contenido |
|---|---|---|
| `context/` | Runtime de Cognitaria | Estado actual aprobado, decisiones, contratos y reglas IA. |
| `.tools/context/` | Agentes de desarrollo | Contexto de tareas, prompts y material operativo no montado en produccion. |

Reglas:

- ninguna afirmacion de estado sin fecha;
- distinguir `CURRENT`, `PARTIAL`, `PLANNED`, `LEGACY`;
- validar contra auditoria y codigo;
- no montar contexto historico como verdad actual;
- archivar sin borrar hasta comprobar consumidores.

---

## 8. .tools vs tools Decision

### 8.1 Decision

Se adopta la siguiente convencion:

```text
.tools = asistencia IA, agentes, prompts, contexto operativo y workflows de trabajo
tools  = scripts y utilidades ejecutables reales del proyecto
```

### 8.2 Estado actual

| Ruta actual | Cumple | Motivo |
|---|---|---|
| `tools/jarvis-chat/` | Si, con reclasificacion futura | Es un cliente ejecutable de desarrollo. |
| `tools/jarvis-console/` | Si, con reclasificacion futura | Es una consola ejecutable local. |
| `tools/simulator/` | Si | Es una herramienta real de prueba IoT. |
| `.tools/platformio/` | No | Es un entorno local ejecutable, no asistencia IA. |
| `.gitignore` con `.tools/` completo | No para la convencion objetivo | Impediria versionar prompts y reglas seguras. |

### 8.3 Ejemplos correctos para `tools/`

```text
tools/dev/jarvis-chat/
tools/dev/jarvis-console/
tools/db/validate-schema.ps1
tools/firmware/setup-platformio.ps1
tools/firmware/build-maximo-node.ps1
tools/seed/demo-data/
tools/testing/event-simulator/
tools/testing/fixtures/audio/
tools/deployment/local-demo/
```

### 8.4 Ejemplos que no deben ir en `tools/`

- prompts;
- instrucciones de agentes;
- archivos de memoria de IA;
- binarios de PlatformIO;
- `node_modules`;
- secretos;
- informes de auditoria no ejecutables.

### 8.5 Ejemplos correctos para `.tools/`

```text
.tools/prompts/repository-audit.md
.tools/agents/backend-reviewer.md
.tools/codex/INSTRUCTIONS.md
.tools/claude/CLAUDE.md
.tools/workflows/release-review.md
.tools/context/repository-map.md
```

### 8.6 Tratamiento recomendado de `.tools/platformio`

No mover el virtualenv completo a `tools/`.

Proceso futuro:

1. documentar version exacta de PlatformIO;
2. crear script reproducible en `tools/firmware/`;
3. configurar PlatformIO para usar su home de usuario o cache externa;
4. validar que el firmware compila;
5. eliminar la instalacion local de `.tools/platformio/` en una tarea aprobada;
6. reutilizar `.tools/` para asistencia IA.

### 8.7 Ajuste futuro de `.gitignore`

Despues del commit base, `.gitignore` debe permitir versionar contenido seguro de `.tools/`
y excluir solo:

```text
.tools/cache/
.tools/tmp/
.tools/secrets/
.tools/**/.env
```

No se debe hacer este ajuste hasta inventariar el contenido y escanear secretos.

---

## 9. Target MVP Repository Structure

La estructura MVP debe priorizar estabilidad. No debe crear servicios vacios ni renombrar
rutas runtime.

```text
MPV/
|-- backend/
|   |-- README.md
|   |-- ai-gateway/                  # runtime
|   |-- event-service/               # runtime, eventos canonicos
|   |-- device-service/              # runtime, dispositivos canonicos
|   |-- automation-service/          # parcial, corregir antes de activar
|   |-- cognitaria-core-service/     # integrar con fronteras
|   |-- user-service/                # identidad MVP futura
|   |-- ai-service/                  # legacy, sin funciones nuevas
|   |-- shared/
|   |-- .mvn/wrapper/
|   |-- mvnw
|   |-- mvnw.cmd
|   |-- Dockerfile
|   `-- pom.xml
|-- frontend/
|   |-- README.md
|   `-- jarvis-web/                  # frontend real; Admin y Client internos
|-- esp32/
|   |-- README.md
|   `-- firmware/                    # conservar nombre durante MVP
|-- deployment/
|   |-- README.md
|   |-- mysql/init/
|   |-- local-demo/                  # scripts/overrides futuros
|   |-- cloud-demo/                  # documentacion/overrides futuros
|   `-- scripts/
|-- docs/
|   |-- README.md
|   |-- architecture/
|   |-- technical/
|   |-- ai/
|   |-- backend/
|   |-- frontend/
|   |-- esp32/                       # normalizacion futura de docs/iot
|   |-- database/
|   |-- deployment/
|   |-- security/
|   |-- testing/
|   |-- audits/
|   |-- roadmap/
|   |-- product/
|   |-- fondo-emprender/
|   |-- validation/
|   |-- pilots/
|   `-- CKS/                         # conservar hasta mapear y decidir
|-- tools/
|   |-- README.md
|   |-- dev/
|   |-- db/
|   |-- firmware/
|   |-- seed/
|   |-- testing/
|   `-- deployment/
|-- .tools/
|   |-- README.md
|   |-- prompts/
|   |-- agents/
|   |-- codex/
|   |-- claude/
|   |-- workflows/
|   `-- context/
|-- context/
|   |-- README.md
|   |-- PROJECT_CURRENT_STATE.md
|   |-- ARCHITECTURE_DECISIONS.md
|   |-- AI_CONTEXT_RULES.md
|   `-- LEGACY_CONTEXT_ARCHIVE.md
|-- docker-compose.yml               # autoridad temporal MVP
|-- .env.example
|-- .gitignore
|-- README.md
|-- STATUS.md
`-- TODO.md
```

### 9.1 Notas del objetivo MVP

- `jarvis-web` no se reemplaza.
- `esp32/firmware` no se renombra.
- `ai-service` permanece en su ruta mientras se valida su retiro.
- Core permanece en su ruta.
- No se crea `learning-service`.
- No se crea `web-dashboard`, `client-app` ni `shared-ui`.
- El Compose raiz permanece como autoridad temporal hasta tener reemplazo probado.
- Las carpetas nuevas de docs pueden crearse progresivamente, no todas vacias.
- `.tools/` cambia de proposito solo despues de sacar el toolchain local de forma segura.

---

## 10. Target Scalable Repository Structure

Esta estructura es una evolucion futura. No representa componentes implementados.

```text
MPV/
|-- backend/
|   |-- cognitaria-core-service/
|   |-- device-service/
|   |-- event-service/
|   |-- automation-service/
|   |-- ai-gateway/
|   |-- identity-service/            # evolucion validada de user-service
|   |-- learning-service/            # solo si requiere ciclo independiente
|   |-- shared/
|   `-- legacy/
|       `-- ai-service/              # solo durante ventana de retiro
|-- frontend/
|   |-- jarvis-web/                  # puede seguir como shell principal
|   |-- web-dashboard/               # futuro, si hay despliegue separado
|   |-- client-app/                  # futuro, si hay producto separado
|   `-- shared-ui/                   # solo con consumidores multiples
|-- esp32/
|   |-- maximo-node/
|   |-- shared/
|   `-- docs/
|-- deployment/
|   |-- docker/
|   |   |-- docker-compose.local.yml
|   |   |-- docker-compose.local-demo.yml
|   |   `-- docker-compose.cloud-demo.yml
|   |-- local-demo/
|   |-- cloud-demo/
|   |-- scripts/
|   `-- observability/
|-- docs/
|   |-- architecture/
|   |-- technical/
|   |-- ai/
|   |-- product/
|   |-- fondo-emprender/
|   |-- pilots/
|   |-- validation/
|   |-- database/
|   |-- frontend/
|   |-- backend/
|   |-- esp32/
|   |-- deployment/
|   |-- security/
|   |-- testing/
|   |-- audits/
|   `-- roadmap/
|-- tools/
|   |-- dev/
|   |-- db/
|   |-- firmware/
|   |-- seed/
|   |-- testing/
|   `-- deployment/
|-- .tools/
|   |-- prompts/
|   |-- agents/
|   |-- codex/
|   |-- claude/
|   |-- workflows/
|   `-- context/
|-- context/
|   |-- PROJECT_CURRENT_STATE.md
|   |-- ARCHITECTURE_DECISIONS.md
|   |-- AI_CONTEXT_RULES.md
|   `-- LEGACY_CONTEXT_ARCHIVE.md
`-- ...
```

### 10.1 Condiciones para adoptar la estructura escalable

| Elemento futuro | Condicion minima |
|---|---|
| `learning-service` | Ownership, datos y despliegue independientes demostrados. |
| `identity-service` | Identidad MVP estable y necesidad de servicio separado. |
| `web-dashboard` | Admin requiere build/deploy separado de `jarvis-web`. |
| `client-app` | Producto cliente tiene ciclo, UX o canal independiente. |
| `shared-ui` | Dos aplicaciones reales comparten componentes. |
| `esp32/maximo-node` | Firmware estabilizado, referencias actualizadas y build protegido. |
| `backend/legacy/ai-service` | Cero consumidores runtime y POM/Compose desacoplados. |
| Compose bajo `deployment/docker` | Reemplazo validado de todos los comandos y docs raiz. |

### 10.2 Estructura futura no prioritaria

No son prioridades MVP:

- crear multiples frontends;
- extraer learning;
- mover todos los Compose;
- introducir un directorio `legacy/` fisico;
- crear paquetes UI compartidos;
- separar repositorios;
- introducir infraestructura cloud completa;
- renombrar Maximo Node;
- reorganizar CKS de forma masiva.

---

## 11. What Should Be Moved Later

Ninguno de estos movimientos debe ejecutarse antes del commit base y las validaciones.

| Ruta actual | Ruta sugerida | Razon | Riesgo | Prerequisito |
|---|---|---|---|---|
| `tools/jarvis-chat/` | `tools/dev/jarvis-chat/` | Clasificar herramienta de desarrollo. | Scripts y docs pueden usar ruta actual. | Buscar referencias y probar arranque. |
| `tools/jarvis-console/` | `tools/dev/jarvis-console/` | Clasificar consola local. | Enlaces y scripts pueden romperse. | Inventario de referencias. |
| `tools/simulator/` | `tools/testing/event-simulator/` | Es herramienta de prueba IoT. | Comandos documentados cambian. | Build/ejecucion reproducible y enlaces actualizados. |
| `demo.sh` | `tools/deployment/local-demo/demo.sh` | Sacar script ejecutable de raiz. | README y usuarios pueden invocarlo desde raiz. | Probar script y actualizar docs. |
| `test-audio.wav` | `tools/testing/fixtures/audio/test-audio.wav` | Gobernar fixture de prueba. | Puede contener datos privados o no tener licencia. | Verificar origen, consentimiento y consumidores. |
| `.tools/platformio/` | Home externo de PlatformIO; script en `tools/firmware/` | Cumplir convencion y evitar toolchain binario en repo. | Firmware puede dejar de compilar localmente. | Script reproducible y build exitoso. |
| documentos sueltos en `docs/` | Carpetas tematicas | Crear memoria oficial navegable. | Enlaces, contexto y referencias pueden romperse. | Indice documental y mapa de enlaces. |
| `docs/00-GOBIERNO-PROYECTO/` | `docs/product/governance/` o conservar | Normalizar idioma/ownership. | Puede duplicar gobierno CKS. | Decision documental y matriz de autoridad. |
| documentos Fondo Emprender en raiz/CKS | `docs/fondo-emprender/` o mantener CKS canonico | Facilitar acceso por area. | Duplicar evidencia o romper trazabilidad. | Elegir una fuente canonica; usar enlaces, no copias. |
| documentos de pilotos | `docs/pilots/` | Agrupar ejecucion y evidencia. | CKS ya tiene estructura propia. | Definir relacion `docs/pilots` vs `docs/CKS/06_PILOTOS`. |
| `docs/iot/` | `docs/esp32/` | Alinear nombre con estructura objetivo. | Muchos enlaces actuales usan `iot`. | Inventario de enlaces y redireccion documental. |
| `deployment/docker-compose.yml` | Override/archivo legacy bajo `deployment/docker/` | Eliminar segunda autoridad completa. | Puede ser usado manualmente. | Compose unico validado y comandos documentados. |
| `docker-compose.yml` raiz | `deployment/docker/docker-compose.local.yml` | Centralizacion futura. | Rompe comandos, CI y docs. | Solo despues de estabilizar Compose y actualizar consumidores. |
| `esp32/firmware/` | `esp32/maximo-node/` | Nombre de producto estable. | Rompe PlatformIO, scripts y docs; firmware funciona hoy. | Tag, build reproducible, busqueda de referencias y migracion aislada. |
| contexto viejo | Referencia desde `context/LEGACY_CONTEXT_ARCHIVE.md` o archivo legacy | Evitar que IA lo use como verdad. | Perder historia o romper loader. | Nuevos archivos canonicos y prueba del ContextLoader. |
| `backend/ai-service/` | `backend/legacy/ai-service/` o retiro | Marcar deprecacion fisica. | POM, Compose o clientes pueden depender. | Cero referencias, pruebas y ADR de retiro. |

### 11.1 Movimientos que requieren `git mv`

Una vez versionado, todos los movimientos de archivos rastreados deben usar `git mv` o una
operacion equivalente que preserve trazabilidad. Cada lote debe:

- tener un unico objetivo;
- actualizar referencias;
- ejecutar builds;
- ejecutar pruebas;
- evitar cambios funcionales simultaneos.

---

## 12. What Must Not Be Moved Yet

### 12.1 Runtime protegido

No mover:

- `frontend/jarvis-web/`;
- `backend/ai-gateway/`;
- `backend/event-service/`;
- `backend/device-service/`;
- `esp32/firmware/`;
- `deployment/mysql/init/`;
- `docker-compose.yml`;
- `backend/pom.xml`;
- `backend/shared/`.

Motivo:

Estas rutas participan directa o estructuralmente en el runtime actual y todavia no existe
una linea base versionada ni una validacion backend completa.

### 12.2 Componentes pendientes de decision

No mover:

- `backend/cognitaria-core-service/`;
- `backend/automation-service/`;
- `backend/ai-service/`;
- `backend/user-service/`;
- learning dentro de Core;
- codigo learning de `ai-gateway`.

Motivo:

Su destino depende de decisiones de integracion, identidad, learning y retiro legacy.

### 12.3 Contexto

No mover ni eliminar `context/` porque:

- esta montado por Compose;
- es leido por `ai-gateway`;
- un movimiento rompe el runtime;
- primero debe existir una version actualizada y validada.

### 12.4 Generados

No "mover" generados como si fueran fuente:

- `node_modules/`;
- `dist/`;
- `.pio/`;
- logs;
- `target/`;
- virtualenv de PlatformIO.

Se deben regenerar o eliminar de forma segura en una fase posterior.

### 12.5 Compose

No modificar ni mover ninguno de los dos Compose hasta:

1. tener commit base;
2. tener Maven Wrapper;
3. validar builds;
4. documentar que Compose usa cada equipo;
5. crear reemplazo en una rama;
6. ejecutar `docker compose config`;
7. levantar y probar el stack;
8. actualizar runbooks.

---

## 13. Migration Plan

### Fase 0: congelar y versionar

Objetivo: proteger el activo antes de reorganizar.

Acciones:

1. revisar `.gitignore`;
2. identificar secretos en `.env`, YAML, scripts y docs;
3. excluir `node_modules`, `target`, `dist`, `.pio`, logs, caches y toolchains;
4. decidir tratamiento de `.tools/`;
5. versionar codigo fuente, firmware, SQL, docs y configuraciones seguras;
6. agregar Maven Wrapper;
7. documentar comandos de build;
8. validar build por servicio;
9. validar frontend y firmware;
10. configurar remote privado;
11. crear commit base;
12. crear tag de auditoria;
13. abrir rama de reorganizacion.

Criterio de salida:

- `git status` entendido;
- ningun secreto rastreado;
- remote configurado;
- commit recuperable;
- wrapper disponible;
- evidencia de build o bloqueos documentados.

### Fase 1: documentar ownership de carpetas

Crear, sin mover codigo:

- `backend/README.md`;
- `frontend/README.md`;
- `esp32/README.md`;
- `deployment/README.md`;
- `docs/README.md`;
- `tools/README.md`;
- `.tools/README.md`;
- `context/README.md`.

Cada README debe incluir:

- proposito;
- owner;
- contenido permitido;
- contenido prohibido;
- comandos;
- estado runtime;
- reglas de cambio.

Criterio de salida:

- cada ruta raiz tiene responsabilidad no ambigua.

### Fase 2: normalizar `docs/`

Acciones:

1. crear inventario documental;
2. asignar estado y owner;
3. identificar duplicados;
4. crear indices;
5. elegir fuente canonica por tema;
6. mover documentos en lotes pequenos;
7. actualizar enlaces;
8. conservar auditorias como evidencia;
9. no duplicar CKS y docs tematicos.

Orden sugerido:

1. auditorias;
2. arquitectura;
3. backend/frontend/ESP32;
4. database/deployment/security/testing;
5. producto/pilotos/validacion;
6. Fondo Emprender;
7. roadmap.

Criterio de salida:

- cada documento se encuentra desde un indice;
- no hay dos documentos marcados como fuente actual del mismo tema.

### Fase 3: preparar `deployment/`

Acciones:

1. identificar Compose usado realmente;
2. conservar `docker-compose.yml` raiz como autoridad temporal;
3. crear alternativa en rama;
4. proponer:
   - `docker-compose.local.yml`;
   - `docker-compose.local-demo.yml`;
   - `docker-compose.cloud-demo.yml`;
5. documentar variables;
6. agregar health checks;
7. corregir o retirar referencia a `nginx.conf`;
8. incluir frontend, Core e identidad cuando sus decisiones esten implementadas;
9. excluir `ai-service` solo despues de validar consumidores;
10. probar local-demo completo.

Criterio de salida:

- un Compose base;
- overrides claros;
- ningun archivo referenciado inexistente;
- comandos reproducibles.

### Fase 4: ordenar backend

Acciones:

1. mantener `ai-gateway`, `event-service` y `device-service`;
2. declarar fuentes canonicas en ADR y codigo;
3. corregir dependencia y transporte de automatizacion;
4. marcar `ai-service` como legacy;
5. decidir integracion de Core;
6. implementar identidad minima en `user-service` o decision alternativa;
7. mantener learning en Core durante MVP;
8. no extraer servicios sin necesidad operativa.

Criterio de salida:

- build limpio;
- ownership de datos;
- servicios runtime definidos;
- legacy sin trafico;
- Core sin doble escritura.

### Fase 5: ordenar frontend

Acciones:

1. mantener `jarvis-web`;
2. conectar dispositivos y eventos reales;
3. sustituir semillas por modulo;
4. separar Admin Mode y Client Mode por permisos y modulos internos;
5. consolidar APIs;
6. clasificar frontend antiguo;
7. crear `shared-ui` solo con reutilizacion real.

Criterio de salida:

- vistas reales;
- semillas solo como fixtures;
- roles aplicados;
- ningun segundo frontend vacio.

### Fase 6: actualizar `context/`

Acciones:

1. crear `PROJECT_CURRENT_STATE.md`;
2. crear `ARCHITECTURE_DECISIONS.md`;
3. crear `AI_CONTEXT_RULES.md`;
4. identificar contexto obsoleto;
5. crear `LEGACY_CONTEXT_ARCHIVE.md`;
6. actualizar loader y referencias solo despues;
7. probar respuestas del `ai-gateway`;
8. prohibir uso de contexto viejo sin validacion.

Criterio de salida:

- IA distingue real, parcial, legacy y futuro;
- no afirma que automatizacion, Core o identidad estan conectados si no lo estan.

---

## 14. Recommended Reorganization Order

El orden recomendado es obligatorio para reducir riesgo:

1. **Git y versionamiento.**  
   Proteger secretos, clasificar generados, configurar remote y crear linea base.

2. **Maven Wrapper.**  
   Agregar wrapper fijado y dejar de depender de Maven global.

3. **Build backend.**  
   Validar reactor y cada servicio; documentar fallos.

4. **Validar frontend y firmware.**  
   Confirmar `jarvis-web` y firmware antes de mover referencias.

5. **README por carpeta.**  
   Definir ownership sin cambios fisicos.

6. **Normalizar docs.**  
   Crear indices y mover por lotes trazables.

7. **Unificar Compose en rama.**  
   Crear reemplazo, probarlo y solo despues retirar divergencias.

8. **Definir identity/auth.**  
   Implementacion minima real y contratos.

9. **Definir fuentes canonicas en codigo.**  
   Eventos en `event-service`, dispositivos en `device-service`, conversaciones en
   `ai-gateway`, learning temporal en Core.

10. **Conectar dashboard a datos reales.**  
    Sustituir semilla gradualmente.

11. **Migrar o retirar legacy.**  
    `ai-service`, duplicados backend, docs obsoletos y tablas solo despues de validacion.

12. **Actualizar context.**  
    Reflejar exclusivamente el estado ya implementado y probado.

### 14.1 Principio de ejecucion

Cada fase debe cumplir:

```text
commit base
  -> cambio estructural pequeno
  -> actualizar referencias
  -> build
  -> pruebas
  -> revision
  -> commit
```

No combinar en un mismo commit:

- movimiento de carpetas;
- refactor funcional;
- cambios de base de datos;
- cambios de contratos;
- cambios de deployment.

---

## 15. Risks

### 15.1 Riesgos criticos

| Riesgo | Impacto | Mitigacion |
|---|---|---|
| Perder archivos no versionados | Critico | Commit base y remote antes de mover. |
| Versionar secretos | Critico | Escaneo y revision de `.env`, YAML y docs. |
| Romper runtime funcional | Critico | Proteger rutas runtime y probar cada lote. |
| Reorganizar sin Maven Wrapper | Alto | Wrapper y build antes del refactor. |
| Mover `jarvis-web` | Alto | Mantener ruta durante MVP. |
| Romper firmware compilable | Alto | Conservar `esp32/firmware`; build antes/despues. |
| Eliminar `ai-service` con consumidores | Alto | Busqueda de referencias, exclusion progresiva y ADR. |
| Mover Core antes de decidir fronteras | Alto | Mantener ruta y definir ownership primero. |
| Alterar `context/` y confundir IA | Alto | Crear fuente nueva, probar loader y archivar. |
| Unificar Compose sin Docker validado | Alto | Rama, `config`, health checks y E2E. |
| Mover SQL o cambiar orden de init | Alto | Inventario de 88 tablas y pruebas en BD desechable. |
| Crear estructura ideal desconectada | Alto | Solo crear rutas con consumidor/owner real. |

### 15.2 Riesgos de `.tools`

- mover PlatformIO puede romper el comando de firmware;
- versionar `.tools` sin revisar puede incluir caches o secretos;
- mantener `.tools/` ignorado impide gobernar prompts;
- mezclar contexto runtime y contexto de agentes genera respuestas inconsistentes.

Mitigacion:

- setup reproducible;
- cache externa;
- allowlist de contenido versionable;
- READMEs separados;
- `context/` como fuente runtime y `.tools/context/` como soporte de desarrollo.

### 15.3 Riesgos documentales

- mover documentos rompe enlaces;
- copiar en lugar de mover crea dos verdades;
- CKS puede perder trazabilidad;
- documentos antiguos pueden parecer actuales;
- auditorias pueden ser reescritas y perder valor probatorio.

Mitigacion:

- indices;
- estados;
- enlaces relativos validados;
- fuente canonica por tema;
- archivos legacy;
- movimientos pequeños.

### 15.4 Riesgos de estructura escalable prematura

Crear ahora `learning-service`, `web-dashboard`, `client-app` o `shared-ui` puede:

- fragmentar ownership;
- agregar builds vacios;
- aumentar Compose;
- duplicar modelos;
- desviar trabajo de heartbeat, identidad y dashboard real.

Esas rutas deben crearse solo cuando exista una responsabilidad y un consumidor reales.

---

## 16. Final Recommendation

No reorganizar fisicamente todavia.

La recomendacion concreta es:

1. **Versionar.**  
   Revisar `.gitignore`, excluir secretos y generados, incluir fuente y documentacion segura.

2. **Agregar Maven Wrapper.**  
   Fijar la herramienta de build y evitar Maven global.

3. **Asegurar build.**  
   Validar backend por servicio, frontend y firmware.

4. **Crear commit base y remote.**  
   Hacer recuperable el estado auditado del 13 de junio de 2026.

5. **Crear rama de reorganizacion.**  
   No trabajar directamente sobre la linea base.

6. **Documentar ownership.**  
   Agregar READMEs por carpeta sin mover rutas.

7. **Reorganizar por fases.**  
   Primero docs y tools; despues deployment; finalmente componentes legacy o nombres runtime.

### 16.1 Decisiones tomadas en este plan

- `jarvis-web` permanece como frontend real.
- `ai-gateway`, `event-service` y `device-service` permanecen como prioridades backend.
- `cognitaria-core-service` permanece en su ruta hasta decidir integracion.
- `ai-service` permanece en su ruta y se marca legacy/mock.
- `automation-service` permanece en su ruta hasta corregir integracion.
- `esp32/firmware` permanece sin renombrar.
- el Compose raiz permanece como autoridad temporal.
- `context/` permanece como ruta de runtime hasta crear contexto canonico nuevo.
- `tools/` sera para ejecutables reales.
- `.tools/` sera para asistencia IA.
- `.tools/platformio` debe sustituirse por setup reproducible, no trasladarse como binario.
- `learning-service`, `web-dashboard`, `client-app` y `shared-ui` son futuros.

### 16.2 Siguiente fase recomendada

La siguiente fase no es mover carpetas.

Debe ser:

1. revisar `.gitignore`;
2. preparar versionamiento;
3. agregar Maven Wrapper;
4. validar builds;
5. crear commit base;
6. configurar remote;
7. abrir rama de reorganizacion.

### 16.3 Criterio de autorizacion para comenzar movimientos

No se debe autorizar un primer movimiento hasta que exista evidencia de:

- remote configurado;
- commit base;
- tag o referencia de auditoria;
- secretos excluidos;
- Maven Wrapper funcional;
- build backend registrado;
- build frontend exitoso;
- build firmware exitoso;
- inventario de referencias a la ruta que se movera;
- plan de rollback.


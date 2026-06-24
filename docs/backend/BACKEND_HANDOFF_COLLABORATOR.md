# Backend Handoff para Nuevo Colaborador

**Proyecto:** Proyecto Maximo / Cognitaria  
**Proposito:** entregar contexto puntual del backend a un colaborador tecnico sin perder control del proyecto.  
**Estado de este documento:** guia de onboarding y reestructuracion; no mueve codigo ni cambia contratos.  

## 1. Como mandarle la informacion

La forma profesional recomendada es darle acceso a un repositorio privado en GitHub y enviarle este documento como punto de entrada. Evita enviar una carpeta suelta por WhatsApp o correo como fuente principal, porque se pierde historial, control de cambios y trazabilidad.

Si todavia no hay remote configurado, el orden recomendado es:

1. Crear un repositorio privado en GitHub.
2. Subir el estado actual como baseline.
3. Invitar al colaborador con permisos de lectura o escritura segun confianza.
4. Pedirle que trabaje en una rama propia.
5. Usar Pull Requests para cada cambio.

No enviar nunca:

- `.env` real.
- API keys, passwords, tokens, credenciales WiFi o llaves privadas.
- `node_modules/`, `target/`, `dist/`, `.pio/`, caches o logs.
- dumps de base de datos con datos reales.
- archivos de audio o evidencia si no se conoce su origen y permiso de uso.

Si necesitas mandarlo antes de GitHub, envia solo un ZIP temporal con:

- `backend/`
- `docs/backend/`
- `docs/technical/API_CONTRACTS_MASTER.md`
- `docs/technical/REPOSITORY_ORGANIZATION_PLAN.md`
- `docs/LOCAL_RUNBOOK.md`
- `docker-compose.yml`
- `.env.example`
- `README.md`

Ese ZIP debe ser temporal. La fuente real de trabajo debe pasar a GitHub.

## 2. Mensaje corto para enviarle

Puedes enviarle algo asi:

```text
Te comparto el backend actual del proyecto. Lo importante es empezar por docs/backend/BACKEND_HANDOFF_COLLABORATOR.md.

El backend es Java 21 + Spring Boot 3.3 con varios servicios. Para MVP P0 los modulos validos son shared, device-service, event-service, ai-gateway, user-service y cognitaria-core-service. Automation esta versionado pero excluido del build P0 porque no compila y su integracion por Spring Events no sirve entre procesos separados.

Por favor no hagas refactor masivo ni muevas carpetas todavia. Primero valida el build controlado:

.\mvnw.cmd -f backend\pom.xml -pl shared,device-service,event-service,ai-gateway,user-service,cognitaria-core-service -am test

La prioridad es ordenar contratos, GitHub, seguridad minima, eventos, heartbeat durable y fuente real de datos para el dashboard.
```

## 3. Foto actual verificada

Estado local observado:

- Rama actual: `docs/HU-000-CAVY-industrial-workflow`.
- Ultimos commits:
  - `0280a06 chore(baseline): version project foundation and build setup`
  - `f2fdbb7 docs(HU-000): define industrial workflow and environment strategy`
- Archivos rastreados por Git: `640`.
- `git status --short`: estaba limpio antes de crear este documento de handoff.
- Remote Git: no configurado.
- Maven Wrapper: existe en la raiz (`mvnw`, `mvnw.cmd`).

Build backend controlado ejecutado:

```powershell
.\mvnw.cmd -f backend\pom.xml -pl shared,device-service,event-service,ai-gateway,user-service,cognitaria-core-service -am test
```

Resultado:

- `BUILD SUCCESS`.
- 15 pruebas ejecutadas.
- 15 exitosas.
- 0 fallidas.
- Modulos incluidos:
  - `shared`
  - `device-service`
  - `event-service`
  - `ai-gateway`
  - `user-service`
  - `cognitaria-core-service`

Advertencia importante: el reactor completo sigue parcial porque `automation-service` esta excluido del MVP P0.

## 4. Stack tecnico

Backend:

- Java 21.
- Spring Boot 3.3.0.
- Maven Wrapper.
- MySQL 8.
- Spring Web, JPA, Security, Validation, Actuator.
- OpenAPI/Springdoc en varios servicios.
- Docker Compose para runtime local.

IA:

- `ai-gateway` es la frontera principal.
- Ollama local recomendado para desarrollo.
- OpenAI queda como proveedor opcional por variables de entorno.
- `ai-service` existe, pero debe tratarse como legacy/congelado hasta ADR.

Frontend y dispositivos relacionados:

- `frontend/jarvis-web` consume parte del backend.
- `esp32/firmware` llama al bridge del `ai-gateway`.
- `context/` es leido por `ai-gateway` y no debe moverse sin cambiar configuracion.

## 5. Mapa de servicios backend

| Servicio | Puerto | Estado | Rol recomendado |
|---|---:|---|---|
| `ai-gateway` | 8087 | Activo P0 | Frontera IA, conversaciones, providers, bridge ESP32 temporal. |
| `device-service` | 8081 | Activo P0 parcial | Owner recomendado de dispositivos, heartbeat y salud. |
| `event-service` | 8082 | Activo P0 parcial | Owner recomendado de eventos IoT persistidos. |
| `cognitaria-core-service` | 8090 | Compila, no integrado en Compose raiz | Dominio comercial, validacion, evidencia y learning controlado. No debe absorber dispositivos/eventos. |
| `user-service` | 8084 | Placeholder | Futuro owner de identidad, roles y ownership. Hoy solo health. |
| `automation-service` | 8083 | Excluido P0 | No compila en reactor completo. No usar para MVP hasta corregir contrato. |
| `ai-service` | 8085 | Legacy/congelado | Proxy IA anterior. No ampliar mientras `ai-gateway` sea frontera principal. |
| `shared` | n/a | Libreria | Debe terminar siendo contratos tecnicos livianos. Hoy contiene entidades JPA duplicadas. |

## 6. Contratos y endpoints principales

Endpoints existentes detectados:

- `device-service`
  - `POST /api/v1/devices`
  - `GET /api/v1/devices`
  - `GET /api/v1/devices/{deviceId}`
  - `PUT /api/v1/devices/{deviceId}`
  - `DELETE /api/v1/devices/{deviceId}`
  - `PATCH /api/v1/devices/{deviceId}/status`
  - `GET /api/v1/devices/{deviceId}/health`
  - `POST /api/v1/devices/{deviceId}/heartbeat`
  - `POST /api/v1/devices/{deviceId}/activity`

- `event-service`
  - `POST /api/v1/events`
  - `GET /api/v1/events`
  - `GET /api/v1/events/{eventId}`

- `ai-gateway`
  - `POST /api/v1/ai/chat`
  - `GET /api/v1/ai/providers/status`
  - `GET /api/v1/ai/system/status`
  - `GET /api/v1/ai/tools/available`
  - `POST /api/v1/ai/tools/call`
  - `GET /api/v1/ai/context`
  - `POST /api/v1/ai/memory/query`
  - `POST /api/v1/conversations`
  - `GET /api/v1/conversations`
  - `GET /api/v1/conversations/{conversationId}`
  - `POST /api/v1/conversations/{conversationId}/messages`
  - `POST /api/v1/bridge/esp32/heartbeat`
  - `POST /api/v1/bridge/esp32/events`
  - `POST /api/v1/bridge/esp32/audio`

- `cognitaria-core-service`
  - Validacion comercial: `potential-customers`, `interviews`, `pain-points`, `opportunities`, `letters-of-intent`, `pilots`, `pilot-metrics`, `validation-evidence`.
  - Learning/knowledge: observaciones, feedback, insights, decisions, recommendations y patterns.
  - Tambien expone dispositivos y eventos, pero eso debe tratarse como duplicidad pendiente de ADR.

Documento principal de contratos:

- `docs/technical/API_CONTRACTS_MASTER.md`

OpenAPI disponible:

- `backend/cognitaria-core-service/src/main/resources/openapi/cognitaria-core-v1.yaml`

## 7. Documentos que el colaborador debe leer

Lectura en orden:

1. `docs/backend/BACKEND_HANDOFF_COLLABORATOR.md`
2. `README.md`
3. `docs/technical/BUILD_STATUS.md`
4. `docs/backend/AUTOMATION_MVP_EXCLUSION_ADR.md`
5. `docs/backend/BACKEND_SERVICE_BOUNDARIES.md`
6. `docs/technical/API_CONTRACTS_MASTER.md`
7. `docs/technical/REPOSITORY_ORGANIZATION_PLAN.md`
8. `docs/LOCAL_RUNBOOK.md`
9. `docs/security/SECRET_SCAN_REPORT.md`
10. `.env.example`

Lectura posterior, si va a tocar IA o ESP32:

- `docs/ai/AI_GATEWAY_DEEP_ARCHITECTURE.md`
- `docs/technical/AI_GATEWAY_CONTRACT.md`
- `docs/technical/ESP32_BACKEND_CONTRACT.md`
- `docs/ESP32_CONNECTION_RUNBOOK.md`
- `context/api_contracts.md`
- `context/architecture.md`

## 8. Como correr/verificar backend

Build controlado P0:

```powershell
.\mvnw.cmd -f backend\pom.xml -pl shared,device-service,event-service,ai-gateway,user-service,cognitaria-core-service -am test
```

No usar el reactor completo como criterio P0 hasta corregir Automation:

```powershell
.\mvnw.cmd -f backend\pom.xml clean test
```

El comando completo puede fallar por `automation-service`.

Runtime local recomendado para P0:

```powershell
docker compose --env-file .env up -d --build mysql event-service device-service ai-gateway
```

Validaciones basicas:

```powershell
curl.exe http://localhost:8087/actuator/health
curl.exe http://localhost:8087/api/v1/ai/providers/status
curl.exe http://localhost:8082/actuator/health
curl.exe http://localhost:8081/actuator/health
```

Para Ollama local:

```powershell
curl.exe http://localhost:11434/api/tags
```

## 9. Deudas criticas que no deben ocultarse

1. No hay remote Git configurado.
2. `automation-service` queda fuera del MVP P0 porque no compila y su integracion por Spring Events no funciona entre procesos.
3. Hay dos Compose: `docker-compose.yml` raiz y `deployment/docker-compose.yml`. El de raiz es mejor candidato temporal P0. El de `deployment/` incluye piezas divergentes como nginx, automation y ai-service.
4. `ai-gateway` y `ai-service` duplican parte del acceso a proveedores IA. Se recomienda mantener `ai-gateway`.
5. `device-service` y `cognitaria-core-service` duplican conceptos de dispositivos.
6. `event-service` y `cognitaria-core-service` duplican conceptos de eventos.
7. `shared` contiene entidades JPA y no solo contratos tecnicos.
8. No existe identidad real productiva: hay `permitAll`, usuario fijo o `X-User-Id` en varias zonas.
9. Flyway esta deshabilitado y la base depende de scripts globales de init.
10. El dashboard aun puede usar datos semilla y no siempre representa backend real.
11. El heartbeat del bridge no debe ser la fuente final; debe persistirse en `device-service`.
12. Errores downstream no deben viajar como HTTP 200 con `accepted:false`.

## 10. Acuerdos de trabajo con el colaborador

Reglas recomendadas:

- No mover carpetas todavia.
- No borrar servicios legacy sin ADR.
- No crear repos separados por microservicio hasta tener contratos estables.
- No agregar nuevas tablas para dispositivos, eventos, learning o IA sin owner.
- No meter secretos en Git.
- No confiar en `.env` compartido por chat.
- Todo cambio debe ir por rama y Pull Request.
- Cada PR debe decir que servicio toca, que contrato cambia y como se probo.
- El build controlado P0 debe pasar antes de fusionar.

Ramas sugeridas:

- `main`: estable.
- `develop`: integracion.
- `p0/backend-stabilization`: estabilizacion backend MVP.
- `docs/backend-handoff`: documentacion.
- `feature/<servicio>-<objetivo>`: trabajo puntual.

Primeras tareas buenas para el colaborador:

1. Levantar entorno local desde `.env.example`.
2. Ejecutar el build controlado P0.
3. Leer boundaries y API contracts.
4. Revisar `device-service` y `event-service`.
5. Proponer un contrato P0 para heartbeat durable.
6. Proponer estrategia minima de errores y correlation ID.
7. No tocar `automation-service` salvo que la tarea sea corregir su contrato formalmente.

## 11. Plan para GitHub profesional

Paso 1: crear repositorio baseline privado.

Repositorio recomendado inicial:

```text
cognitaria-platform
```

Motivo: todavia hay dependencias cruzadas, duplicidades y Compose compartido. Separar todo ahora puede volver mas dificil estabilizar.

Paso 2: configurar el remote:

```powershell
git remote add origin <URL_DEL_REPO_PRIVADO>
git push -u origin docs/HU-000-CAVY-industrial-workflow
```

Paso 3: crear rama estable inicial:

```powershell
git switch -c main
git push -u origin main
```

Paso 4: proteger `main`:

- Pull Request obligatorio.
- Build obligatorio.
- Sin pushes directos.
- Review obligatoria.
- Secret scanning activado en GitHub.

Paso 5: crear estructura de colaboracion:

- `CODEOWNERS`
- `CONTRIBUTING.md`
- PR template.
- Issue templates.
- GitHub Actions para backend P0.
- Dependabot o revision periodica de dependencias.

## 12. Plan para carpeta limpia y repos futuros

No reestructurar fisicamente la carpeta actual como primer paso. Primero crear baseline recuperable.

Carpeta limpia sugerida:

```text
C:\Users\Manuel\Desktop\Proyecto Maximo\Cognitaria-Workspace\
```

Repos futuros sugeridos dentro de esa carpeta:

```text
Cognitaria-Workspace/
  cognitaria-platform/          # baseline monorepo o repo de integracion
  cognitaria-backend/           # futuro backend si se decide separar
  cognitaria-frontend/          # jarvis-web
  maximo-node-firmware/         # ESP32
  cognitaria-deployment/        # compose/infra/runbooks
  cognitaria-docs/              # docs centrales si se separan
```

Orden recomendado:

1. Subir baseline actual a `cognitaria-platform`.
2. Estabilizar backend P0.
3. Definir contracts y ADRs.
4. Separar frontend y firmware solo cuando el baseline compile y tenga CI.
5. Separar backend por servicio solo si cada servicio tiene:
   - build propio;
   - README propio;
   - Dockerfile propio;
   - contratos versionados;
   - CI propio;
   - deployment independiente;
   - owner claro de datos.

No recomiendo un repositorio por microservicio todavia. Primero recomiendo un repo plataforma o, como maximo, un repo backend. El proyecto aun necesita consolidar ownership antes de fragmentarse.

## 13. Criterios para empezar la reestructuracion real

Antes de mover carpetas o separar repos, deben cumplirse estos criterios:

- Remote privado configurado.
- `main` protegido.
- Commit baseline recuperable.
- `.env` y secretos fuera de Git.
- Build backend P0 en CI.
- Frontend build en CI.
- Compose P0 validado.
- Documento de ownership backend aprobado.
- ADR de `ai-gateway` vs `ai-service`.
- ADR de dispositivos.
- ADR de eventos.
- ADR de Automation.
- ADR de identidad.
- Lista de documentos canonicos y legacy.

## 14. Decision practica

Para el companero, no mandes "todo el proyecto sin explicacion". Mandale:

1. Acceso al repo privado.
2. Este documento.
3. La rama actual.
4. El comando de build P0.
5. La lista de deudas criticas.
6. Una primera tarea concreta y pequena.

La primera meta conjunta debe ser estabilizar el backend P0, no reestructurar todo de inmediato. La reestructuracion profesional empieza cuando el baseline esta en GitHub, protegido, compilando y con responsabilidades claras.

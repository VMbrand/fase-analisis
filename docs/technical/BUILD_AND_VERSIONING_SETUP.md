# Build and Versioning Setup

**Proyecto:** Cognitaria Systems / Maximo Core  
**Fecha de cierre:** 2026-06-15  
**Ambiente:** Windows 11, PowerShell, Java 21  
**Gate:** Fase 0 - `PARTIAL CONTROLADO`

## 1. Resumen ejecutivo

La Fase 0 deja una base operativa para ejecutar builds sin depender de Maven
global:

- `.gitignore` ampliado para secretos, builds y datos locales.
- Maven Wrapper oficial agregado en modo `only-script`.
- Backend ejecutado con el Wrapper.
- Frontend validado con TypeScript y Vite.
- Firmware validado con PlatformIO.
- Docker y ambos Compose validados sintacticamente.
- Secret scan basico ejecutado sin exponer valores.

Gate 0 no es `PASS` porque:

- el reactor backend completo falla en `automation-service`;
- no existe remote;
- el commit base no fue creado;
- 627 archivos del producto siguen sin seguimiento.

No se modifico logica backend, frontend, firmware, Compose, SQL ni
autenticacion.

## 2. Definition of Ready aplicada

| Elemento | Estado |
|---|---|
| Objetivo funcional | Preparar baseline seguro y reproducible |
| Actor | CTO, Release Manager, equipo tecnico |
| Reglas | Sin cambios funcionales ni secretos |
| Criterios | Gate 0 definido en el roadmap |
| Endpoints afectados | Ninguno |
| Entidades afectadas | Ninguna |
| Validaciones | Git, secretos, Wrapper y builds |
| Riesgos | Codigo no rastreado, secretos, builds rotos |
| Dependencias | Java 21, Node/npm, Docker, PlatformIO |
| Datos de prueba | No aplica; builds estaticos/unitarios |
| Ambientes | Local development |

## 3. Estado Git

Estado al cierre:

| Dato | Resultado |
|---|---|
| Rama | `docs/HU-000-CAVY-industrial-workflow` |
| HEAD | `f2fdbb7 docs(HU-000): define industrial workflow and environment strategy` |
| Archivos rastreados | 9 |
| Archivos no rastreados, no ignorados | 627 |
| Remote | No configurado |
| Riesgo de perdida | Alto hasta crear baseline y remote |

Los nueve archivos rastreados pertenecen al workflow documental HU-000. El
codigo del producto, manifests y gran parte de la documentacion permanecen sin
seguimiento.

No usar:

```powershell
git add .
```

El primer staging debe hacerse por rutas explicitas y despues de revisar su
salida.

## 4. Estado de `.gitignore`

Se agregaron reglas para:

- `.env` y variantes, conservando `!.env.example`.
- claves y almacenes: `*.key`, `*.pem`, `*.p12`, `*.jks`, `*.keystore`.
- `secrets/`, `credentials/` y `*.secret`.
- Maven/Spring: `target/`, clases y paquetes binarios.
- Node/Vite: `node_modules/`, `dist/`, `build/`, `.vite/`, `coverage/`.
- PlatformIO: `.pio/`, `.pioenvs/`, `.piolibdeps/`, binarios y mapas.
- herramientas locales en `.tools/`.
- logs, caches, datos Docker/MySQL y backups.
- `test-audio.wav`, tratado como evidencia local no versionable.

No se ignoran:

- `pom.xml`.
- `package.json` y `package-lock.json`.
- `platformio.ini`.
- Dockerfiles y Compose.
- codigo fuente.
- documentacion.
- `.env.example`.
- scripts del Maven Wrapper.

`.mvn/wrapper/maven-wrapper.jar` esta ignorado porque el Wrapper generado usa
`distributionType=only-script`; no necesita ese JAR para funcionar.

## 5. Secret scan

### Alcance

Se revisaron archivos no generados, excluyendo:

- `.git/`.
- `.tools/`.
- `node_modules/`.
- `target/`.
- `.pio/`.
- `dist/`.
- `build/`.

Patrones revisados:

- password, secret, token, credential y API key;
- `OPENAI`, `GEMINI`, `CLAUDE`, `MYSQL_PASSWORD`, `JWT_SECRET`;
- firmas de claves privadas;
- patrones comunes de AWS, GitHub, OpenAI, Google y Slack.

### Resultado

- Existe `.env` real en la raiz.
- `.env` esta ignorado.
- Contiene valores no vacios de proveedor y dispositivo; no fueron impresos ni
  copiados a documentacion.
- `.env.example` no contiene una firma de secreto real y debe versionarse.
- No se detectaron firmas de alto riesgo fuera del `.env` ignorado.
- Los Compose y varios `application.yml` contienen contrasenas locales de
  ejemplo o defaults de desarrollo.
- Java y firmware usan referencias configurables o placeholders, no firmas de
  secretos detectadas.

### Riesgo residual

El scan es basado en patrones, no sustituye Gitleaks/TruffleHog ni revision
humana. Antes del commit de producto se debe ejecutar un scanner dedicado sobre
el staging.

Nunca agregar:

```text
.env
.tools/
target/
node_modules/
.pio/
dist/
test-audio.wav
```

## 6. Estructura Maven detectada

El backend es un reactor Maven multi-modulo:

```text
backend/pom.xml
  shared
  device-service
  event-service
  automation-service
  ai-service
  ai-gateway
  user-service
  cognitaria-core-service
```

No es necesario ejecutar Maven de forma independiente en cada servicio para el
build normal. El reactor controla orden y dependencias.

Requisitos:

- Java 21.
- Maven 3.9.9 mediante Wrapper.
- Acceso inicial a Maven Central.

## 7. Maven Wrapper

Archivos agregados:

```text
mvnw
mvnw.cmd
.mvn/wrapper/maven-wrapper.properties
```

Configuracion:

```properties
wrapperVersion=3.3.4
distributionType=only-script
distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip
```

Validacion:

```powershell
.\mvnw.cmd -v
```

Resultado: Maven 3.9.9 y Java 21.0.9.

## 8. Comandos de backend

Desde la raiz:

```powershell
.\mvnw.cmd -f backend\pom.xml clean test
```

Resultado actual: `FAIL` en `automation-service`.

Para validar temporalmente los modulos omitidos sin afirmar que el reactor
completo pasa:

```powershell
.\mvnw.cmd -f backend\pom.xml `
  -pl ai-service,ai-gateway,user-service,cognitaria-core-service `
  -am test
```

Resultado actual: `PASS`.

No convertir el segundo comando en el build oficial. Solo sirve para clasificar
el alcance del fallo.

## 9. Comandos de frontend

Desde `frontend/jarvis-web`:

```powershell
npm.cmd ci
npm.cmd run lint
npm.cmd run build
```

En esta maquina `npm.ps1` esta bloqueado por la politica de ejecucion de
PowerShell. Usar `npm.cmd` evita modificar esa politica.

Resultado actual:

- lockfile presente;
- TypeScript `PASS`;
- Vite production build `PASS`.

## 10. Comandos de firmware

Proyecto:

```text
esp32/firmware/platformio.ini
```

Comando estandar cuando `pio` esta en PATH:

```powershell
cd esp32\firmware
pio run
```

Comando validado en esta maquina:

```powershell
cd esp32\firmware
& '..\..\.tools\platformio\Scripts\pio.exe' run
```

Resultado: `PASS`.

No establecer `PLATFORMIO_CORE_DIR` dentro del proyecto actual. El toolchain
Xtensa 8.4.0 falla con `CreateProcess` cuando sus paquetes quedan bajo la ruta
`Proyecto Maximo`, que contiene espacios. El directorio global de PlatformIO,
sin espacios, compila correctamente.

`.tools/platformio` sigue siendo una instalacion local no reproducible y esta
ignorada. Su normalizacion queda para una tarea posterior.

## 11. Docker

Versiones detectadas:

```text
Docker 29.3.1
Docker Compose v5.1.1
```

Validacion sin levantar servicios:

```powershell
docker compose config --quiet
docker compose -f deployment\docker-compose.yml config --quiet
```

Ambos archivos son sintacticamente validos. El Compose de `deployment/`
advierte que el atributo `version` es obsoleto. No se modifico por restriccion
de Fase 0.

## 12. Archivos que deben versionarse

Como minimo para el setup de Gate 0:

```text
.gitignore
.env.example
mvnw
mvnw.cmd
.mvn/wrapper/maven-wrapper.properties
docs/technical/BUILD_AND_VERSIONING_SETUP.md
docs/technical/BUILD_STATUS.md
docs/technical/IMPLEMENTATION_SUMMARY.md
docs/roadmap/SCALABLE_IMPLEMENTATION_PLAN.md
docs/roadmap/TECHNICAL_PRIORITIES.md
docs/roadmap/NEXT_30_DAYS_PLAN.md
```

Un baseline real tambien debe incluir el codigo fuente, manifests y
documentacion vigente del producto. Como existen 627 archivos no rastreados,
ese alcance requiere una revision explicita adicional antes de staging.

## 13. Archivos que no deben versionarse

```text
.env
.tools/
**/target/
**/node_modules/
**/.pio/
**/dist/
*.log
test-audio.wav
datos Docker/MySQL locales
claves, certificados y almacenes privados
```

## 14. Preparacion del commit

Primero revisar:

```powershell
git status --short
git diff -- .gitignore
git add -n .gitignore .env.example mvnw mvnw.cmd .mvn `
  docs/technical/BUILD_AND_VERSIONING_SETUP.md `
  docs/technical/BUILD_STATUS.md `
  docs/technical/IMPLEMENTATION_SUMMARY.md `
  docs/roadmap/SCALABLE_IMPLEMENTATION_PLAN.md `
  docs/roadmap/TECHNICAL_PRIORITIES.md `
  docs/roadmap/NEXT_30_DAYS_PLAN.md
```

Commit recomendado:

```powershell
git add .gitignore .env.example mvnw mvnw.cmd .mvn `
  docs/technical/BUILD_AND_VERSIONING_SETUP.md `
  docs/technical/BUILD_STATUS.md `
  docs/technical/IMPLEMENTATION_SUMMARY.md `
  docs/roadmap/SCALABLE_IMPLEMENTATION_PLAN.md `
  docs/roadmap/TECHNICAL_PRIORITIES.md `
  docs/roadmap/NEXT_30_DAYS_PLAN.md

git commit -m "chore(baseline): prepare repository build and versioning foundation"
```

Este commit prepara el build, pero no protege por si solo los 627 archivos no
rastreados. Antes de llamarlo baseline del producto se debe agregar y revisar
el codigo fuente en un commit separado o ampliar conscientemente el alcance.

## 15. Remote y siguiente rama

No existe remote.

Cuando se disponga del repositorio oficial:

```powershell
git remote add origin <URL_OFICIAL>
git remote -v
git push -u origin docs/HU-000-CAVY-industrial-workflow
```

No ejecutar push antes de revisar el staging y confirmar que el destino es el
repositorio oficial de Cognitaria.

Siguiente rama recomendada, solo despues del baseline y remote:

```powershell
git checkout -b feature/HU-001-p0-events-heartbeat
```

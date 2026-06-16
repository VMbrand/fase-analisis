# Baseline File Inventory

Fecha: 2026-06-15

## Resumen ejecutivo

Este inventario clasifica los archivos no rastreados antes de crear el commit base del proyecto Cognitaria Systems / Maximo Core. El objetivo es versionar el producto real sin incluir secretos, dependencias descargadas, artefactos generados ni datos locales.

## Estado observado

- Rama actual: `docs/HU-000-CAVY-industrial-workflow`
- HEAD observado: `f2fdbb7`
- Remote: no configurado
- Archivos no rastreados detectados con `git ls-files --others --exclude-standard`: 627
- Archivos staged al momento del inventario: 0

## Distribucion por carpeta raiz

| Grupo | Cantidad | Recomendacion |
| --- | ---: | --- |
| `.env.example` | 1 | Versionar como plantilla segura |
| `.gitignore` | 1 | Versionar |
| `.mvn/` | 1 | Versionar configuracion del Maven Wrapper |
| `backend/` | 345 | Versionar codigo fuente y configuracion segura |
| `context/` | 11 | Versionar como contexto historico, no como fuente de verdad |
| `demo.sh` | 1 | Versionar si no contiene secretos |
| `deployment/` | 9 | Versionar Compose/configuracion segura y SQL base |
| `docker-compose.yml` | 1 | Versionar si no contiene secretos reales |
| `docs/` | 183 | Versionar |
| `esp32/` | 2 | Versionar firmware fuente y `platformio.ini` |
| `frontend/` | 49 | Versionar codigo fuente y manifiestos |
| `mvnw` | 1 | Versionar |
| `mvnw.cmd` | 1 | Versionar |
| `QUICK_START.md` | 1 | Versionar |
| `README.md` | 1 | Versionar |
| `SIMULATED_USERS_REPORT.md` | 1 | Versionar como evidencia documental |
| `STATUS.md` | 1 | Versionar |
| `TODO.md` | 1 | Versionar |
| `tools/` | 16 | Versionar scripts seguros |

## Distribucion por extension

| Extension | Cantidad |
| --- | ---: |
| `.java` | 325 |
| `.md` | 203 |
| `.tsx` | 31 |
| `.ts` | 12 |
| `.xml` | 10 |
| `.yml` | 10 |
| `.sql` | 8 |
| `.json` | 5 |
| Sin extension | 4 |
| `.html` | 3 |
| `.py` | 2 |
| `.ps1` | 2 |
| `.sh` | 2 |
| `.css` | 1 |
| `.example` | 1 |
| `.cmd` | 1 |
| `.test` | 1 |
| `.properties` | 1 |
| `.gitignore` | 1 |
| `.prompt` | 1 |
| `.cpp` | 1 |
| `.ini` | 1 |
| `.yaml` | 1 |

## Clasificacion por tipo

### 1. Codigo fuente backend

- Ruta principal: `backend/`
- Cantidad detectada: 345 archivos no rastreados.
- Recomendacion: versionar.
- Riesgo: `automation-service` no compila dentro del reactor completo por dependencia a `EventService.EventCreatedEvent`.

### 2. Codigo fuente frontend

- Ruta principal: `frontend/jarvis-web/`
- Cantidad detectada: 49 archivos no rastreados.
- Recomendacion: versionar.
- Excluir: `node_modules/`, `dist/`, logs y cache local.

### 3. Firmware ESP32

- Ruta principal: `esp32/`
- Cantidad detectada: 2 archivos no rastreados.
- Recomendacion: versionar.
- Excluir: `.pio/`, binarios, mapas y artefactos de compilacion.

### 4. Documentacion

- Rutas principales: `docs/`, `README.md`, `STATUS.md`, `TODO.md`, `QUICK_START.md`, `SIMULATED_USERS_REPORT.md`.
- Cantidad estimada: 188 archivos documentales.
- Recomendacion: versionar.

### 5. Configuracion segura

- Rutas principales: `.gitignore`, `.env.example`, `.mvn/wrapper/maven-wrapper.properties`, manifiestos de proyecto.
- Recomendacion: versionar.
- No versionar `.env` ni variantes con valores reales.

### 6. Scripts

- Rutas principales: `tools/`, `demo.sh`.
- Cantidad detectada: 17.
- Recomendacion: versionar si no contienen secretos ni rutas locales sensibles.

### 7. Docker y Compose

- Rutas principales: `docker-compose.yml`, `deployment/`.
- Cantidad detectada: 10 archivos bajo Docker/deployment.
- Recomendacion: versionar si no contienen secretos reales.
- Riesgo: existen Compose divergentes; no se consolidan en Gate 0.

### 8. SQL y migraciones

- Rutas principales: `deployment/mysql/init/` y documentacion SQL relacionada.
- Cantidad por extension `.sql`: 8.
- Recomendacion: versionar SQL de producto y migraciones base si no contienen datos sensibles.
- Riesgo: existen duplicaciones de tablas reportadas por auditorias previas; no se limpian en Gate 0.

### 9. Archivos generados

- Ejemplos: `target/`, `dist/`, `build/`, `.pio/`, `*.class`, `*.jar`, `*.bin`, `*.elf`.
- Recomendacion: excluir via `.gitignore`.

### 10. Dependencias descargadas

- Ejemplos: `node_modules/`, `.tools/`, toolchains locales.
- Recomendacion: excluir.

### 11. Archivos locales

- Ejemplos: `.env`, `test-audio.wav`, logs, caches, datos locales.
- Recomendacion: excluir.

### 12. Secretos o archivos sensibles

- Archivos sensibles conocidos: `.env` y cualquier `*.key`, `*.pem`, `*.p12`, `*.jks`, `*.keystore`.
- Estado: `.env` esta ignorado.
- Resultado de escaneo: no se detectaron firmas de secretos reales en candidatos a versionar, pero el escaneo queda `PARTIAL` porque Gitleaks y TruffleHog no estan disponibles.

### 13. Archivos dudosos que requieren revision humana

- `context/`: puede contener contexto desactualizado. Se recomienda versionar por trazabilidad, pero no usarlo como fuente autoritativa.
- `ai-service`: reportado como legacy/mock. Se versiona para proteger baseline, no para expandir IA.
- `automation-service`: se versiona para no perder trabajo, pero queda excluido del reactor MVP P0 hasta corregir su contrato de eventos.
- `SIMULATED_USERS_REPORT.md`: versionar como evidencia, no como prueba de produccion.

## Rutas recomendadas para versionar

- `.gitignore`
- `.env.example`
- `.mvn/`
- `mvnw`
- `mvnw.cmd`
- `README.md`
- `STATUS.md`
- `TODO.md`
- `QUICK_START.md`
- `SIMULATED_USERS_REPORT.md`
- `demo.sh`
- `backend/`
- `frontend/`
- `esp32/`
- `deployment/`
- `docs/`
- `tools/`
- `context/`
- `docker-compose.yml`

## Rutas recomendadas para ignorar

- `.env`
- `.env.*` excepto `.env.example`
- `.tools/`
- `node_modules/`
- `target/`
- `dist/`
- `build/`
- `.pio/`
- logs
- dumps
- credenciales
- caches
- archivos temporales
- artefactos binarios de firmware

## Recomendacion de baseline

Crear un commit base local con todo el codigo fuente real, documentacion, configuracion segura, scripts seguros, Docker/Compose seguros, SQL base y firmware fuente.

No usar `git add .`. El staging debe ser selectivo y revisado.

```powershell
git add .gitignore .env.example mvnw mvnw.cmd .mvn README.md STATUS.md TODO.md QUICK_START.md SIMULATED_USERS_REPORT.md demo.sh docker-compose.yml backend frontend esp32 deployment docs tools context
```

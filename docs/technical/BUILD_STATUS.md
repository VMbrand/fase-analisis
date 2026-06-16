# Build Status

**Fecha de cierre:** 2026-06-15  
**Ambiente:** Windows 11, Java 21.0.9, Node 22.22.2  
**Estado final:** `PARTIAL CONTROLADO`

## Actualizacion Gate 0 - cierre de baseline

### Backend MVP P0 controlado

Comando ejecutado:

```powershell
.\mvnw.cmd -f backend\pom.xml -pl shared,device-service,event-service,ai-gateway,user-service,cognitaria-core-service -am test
```

Resultado: `PASS`

Servicios incluidos:

- `shared`
- `device-service`
- `event-service`
- `ai-gateway`
- `user-service`
- `cognitaria-core-service`

Pruebas:

- 15 ejecutadas
- 15 exitosas
- 0 fallidas

Notas:

- `automation-service` queda excluido formalmente del reactor MVP P0.
- El reactor completo sigue `PARTIAL` hasta corregir `automation-service`.
- La decision esta documentada en `docs/backend/AUTOMATION_MVP_EXCLUSION_ADR.md`.

### Secret scan

Resultado: `PARTIAL`

- Gitleaks no disponible.
- TruffleHog no disponible.
- Fallback por patrones ejecutado.
- Firmas de alto riesgo encontradas: 0.
- Reporte: `docs/security/SECRET_SCAN_REPORT.md`.

### Estado Gate 0

Resultado: `PARTIAL CONTROLADO`

Motivos:

- baseline preparado;
- build MVP P0 pasa;
- frontend y firmware ya estaban en `PASS`;
- remote Git sigue no configurado;
- scanner dedicado no disponible;
- reactor completo sigue bloqueado por Automation.

## Resumen

| Area | Estado | Resultado |
|---|---|---|
| Maven Wrapper | PASS | Wrapper 3.3.4, Maven 3.9.9 |
| Backend reactor completo | PARTIAL | Falla en `automation-service` |
| Backend restante | PASS | Modulos omitidos compilados y probados |
| Frontend lint | PASS | TypeScript sin errores |
| Frontend build | PASS | Vite production build |
| Firmware | PASS | PlatformIO build exitoso |
| Docker CLI | PASS | Docker y Compose disponibles |
| Compose raiz | PASS | Configuracion sintactica valida |
| Compose deployment | PASS con warning | `version` obsoleto |

## Herramientas

```text
Java: 21.0.9
Maven Wrapper: 3.3.4
Maven distribution: 3.9.9
Node: 22.22.2
npm: 10.9.7
Docker: 29.3.1
Docker Compose: v5.1.1
PlatformIO Core: 6.1.19
```

## Backend

### Wrapper

Comando:

```powershell
.\mvnw.cmd -v
```

Resultado: `PASS`.

### Reactor completo

Comando:

```powershell
.\mvnw.cmd -f backend\pom.xml clean test
```

Resultado: `FAIL`, clasificado como `PARTIAL` para Gate 0.

Modulos anteriores al fallo:

```text
proyecto-maximo-parent  SUCCESS
maximo-shared           SUCCESS
device-service          SUCCESS
event-service           SUCCESS
automation-service      FAILURE
```

Error exacto:

```text
EventReceivedListener.java:[30,73] package
com.maximo.event.service.EventService does not exist

EventReceivedListener.java:[32,50] package
com.maximo.event.service.EventService does not exist

EventReceivedListener.java:[33,55] package
com.maximo.event.service.EventService does not exist
```

Causa probable:

`automation-service` referencia la clase interna
`EventService.EventCreatedEvent` de otro modulo sin declarar una dependencia.
Aunque se agregara la dependencia, Spring Events no resolveria comunicacion
entre procesos.

Este fallo bloquea un reactor backend totalmente verde, pero no autoriza
corregir Automation en Fase 0.

### Modulos omitidos por el fallo

Comando:

```powershell
.\mvnw.cmd -f backend\pom.xml `
  -pl ai-service,ai-gateway,user-service,cognitaria-core-service `
  -am test
```

Resultado: `PASS`.

```text
maximo-shared              SUCCESS
ai-service                 SUCCESS
ai-gateway                 SUCCESS
user-service               SUCCESS
cognitaria-core-service    SUCCESS
```

Pruebas ejecutadas:

- `ai-gateway`: 4, todas PASS.
- `cognitaria-core-service`: 11, todas PASS.
- Total observado: 15 pruebas, 0 fallos, 0 errores.
- `shared`, `device-service`, `event-service`, `automation-service`,
  `ai-service` y `user-service` no aportaron pruebas ejecutables en estos
  comandos.

Warnings:

- APIs deprecated/unchecked en Automation y `BackendHttpClient`.
- Byte Buddy carga dinamica de agente; Java advierte que cambiara en versiones
  futuras.

## Frontend

Directorio:

```text
frontend/jarvis-web
```

Comandos:

```powershell
npm.cmd run lint
npm.cmd run build
```

Resultado: `PASS`.

```text
vite v8.0.14
1587 modules transformed
dist/index.html
dist/assets/*.css
dist/assets/*.js
built in 1.72s
```

No existen pruebas frontend configuradas en `package.json`. El script `lint`
ejecuta TypeScript, no ESLint.

## Firmware

Directorio:

```text
esp32/firmware
```

Primer intento con `PLATFORMIO_CORE_DIR` dentro del proyecto:

```powershell
$env:PLATFORMIO_CORE_DIR="<workspace>\.tools\platformio-home"
pio run
```

Resultado: `FAIL`.

Error:

```text
xtensa-esp32-elf-g++: error: CreateProcess: No such file or directory
```

Causa probable: toolchain Xtensa 8.4.0 bajo una ruta con espacios.

Comando final:

```powershell
& '..\..\.tools\platformio\Scripts\pio.exe' run
```

Resultado: `PASS`.

```text
Environment: esp32dev
Platform: espressif32 7.0.1
RAM: 14.4% (47348 / 327680 bytes)
Flash: 74.1% (971713 / 1310720 bytes)
SUCCESS
```

No se cargo firmware a hardware ni se ejecuto monitor serial.

## Docker

Comandos:

```powershell
docker --version
docker compose version
docker compose config --quiet
docker compose -f deployment\docker-compose.yml config --quiet
```

Resultado:

- Docker disponible.
- Ambos Compose pasan validacion sintactica.
- No se levantaron contenedores.
- `deployment/docker-compose.yml` usa `version`, atributo obsoleto.

## Secret scan

Resultado: `PASS` con riesgo residual documentado.

- `.env` real existe y esta ignorado.
- No se imprimieron sus valores.
- No se encontraron firmas conocidas de secretos fuera del `.env`.
- Existen passwords/defaults locales de ejemplo en configuracion.
- Se requiere scanner dedicado antes del staging de producto.

## Estado final

`PARTIAL`.

Motivos:

1. Reactor backend completo en rojo por `automation-service`.
2. No existe remote.
3. No existe commit base de producto.
4. 627 archivos permanecen no rastreados.

El frontend y firmware estan compilables. La mayoria de modulos backend compila
y las 15 pruebas existentes ejecutadas pasan.

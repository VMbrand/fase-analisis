# Gate 0 Baseline Status

Fecha: 2026-06-15

## Estado ejecutivo

Gate 0 queda en estado: `PARTIAL CONTROLADO`.

El baseline puede cerrarse localmente porque:

- `.gitignore` cubre secretos, dependencias y artefactos generados;
- Maven Wrapper existe;
- secret scan dedicado no encontro firmas de alto riesgo;
- frontend compila;
- firmware ESP32 compila;
- Docker/Compose valida sintaxis;
- backend MVP P0 compila excluyendo formalmente `automation-service`.

Gate 0 no queda como `PASS` completo porque:

- no existe remote Git configurado;
- no se ejecuto Gitleaks o TruffleHog;
- el reactor backend completo sigue fallando por `automation-service`;
- no se han levantado contenedores ni probado hardware fisico.

## Git

| Item | Estado |
| --- | --- |
| Rama | `docs/HU-000-CAVY-industrial-workflow` |
| HEAD inicial observado | `f2fdbb7` |
| Remote | No configurado |
| Staging inicial | Vacio |
| Commit base | Preparado mediante staging selectivo |
| Push | No ejecutado |

## Inventario

| Item | Resultado |
| --- | ---: |
| Archivos no rastreados iniciales | 627 |
| Archivos ignorados relevantes | `.env`, `.tools/`, `node_modules/`, `target/`, `.pio/`, `dist/`, logs |
| Archivos dudosos | `context/`, `ai-service`, `automation-service`, reportes simulados |

Detalle: `docs/technical/BASELINE_FILE_INVENTORY.md`.

## Secret scan

| Item | Resultado |
| --- | --- |
| Gitleaks | No disponible |
| TruffleHog | No disponible |
| Fallback regex | Ejecutado |
| Firmas de alto riesgo | 0 |
| Estado | `PARTIAL` |

Detalle: `docs/security/SECRET_SCAN_REPORT.md`.

## Maven Wrapper

| Item | Estado |
| --- | --- |
| `mvnw` | Presente |
| `mvnw.cmd` | Presente |
| `.mvn/wrapper/maven-wrapper.properties` | Presente |
| `maven-wrapper.jar` | No versionado; wrapper configurado como script |

## Backend

Estado: `PARTIAL CONTROLADO`.

### Reactor completo

- Estado: `PARTIAL`.
- Bloqueo: `automation-service`.
- Causa: referencia a `EventService.EventCreatedEvent`.

### Build MVP P0 controlado

Comando:

```powershell
.\mvnw.cmd -f backend\pom.xml -pl shared,device-service,event-service,ai-gateway,user-service,cognitaria-core-service -am test
```

Resultado:

- Build: `PASS`
- Pruebas: 15 ejecutadas, 15 exitosas
- Servicios incluidos: `shared`, `device-service`, `event-service`, `ai-gateway`, `user-service`, `cognitaria-core-service`
- Servicio excluido: `automation-service`

Decision formal: `docs/backend/AUTOMATION_MVP_EXCLUSION_ADR.md`.

## Frontend

Estado: `PASS`.

Validacion previa reportada:

- TypeScript: `PASS`
- Vite build: `PASS`

No se modifico frontend en esta fase.

## Firmware ESP32

Estado: `PASS`.

Validacion previa reportada:

- PlatformIO build: `PASS`
- RAM: 14.4%
- Flash: 74.1%

No se modifico firmware en esta fase.

## Docker

Estado: `PASS SINTACTICO`.

Validacion previa reportada:

- Docker disponible.
- Compose raiz y Compose en `deployment/` validan sintaxis.
- No se levantaron contenedores.

## Decision sobre Automation

`automation-service` queda excluido temporalmente del reactor MVP P0.

Motivo:

- el servicio no compila actualmente dentro del reactor completo;
- Automation esta congelado por roadmap;
- Spring Events no sirven como transporte entre procesos;
- el flujo critico MVP no depende de Automation.

## HU-001

No se abre la rama `feature/HU-001-p0-events-heartbeat` en este cierre porque el remote oficial no esta configurado.

HU-001 queda preparada para abrirse despues de:

1. confirmar o configurar remote oficial;
2. decidir si se trabajara temporalmente solo local;
3. crear la rama de implementacion desde el baseline.

## Alcance preparado para HU-001

HU-001 implementara:

- heartbeat durable;
- persistencia real de `device.heartbeat`;
- persistencia real de `user.attention_started`;
- endpoint de eventos recientes;
- endpoint de estado de dispositivo;
- correccion de errores HTTP 200 ante fallos downstream;
- pruebas minimas backend;
- actualizacion de contratos si cambia algo real.

HU-001 no debe implementar:

- JWT completo;
- Learning Engine avanzado;
- Automation;
- Cloud;
- ML;
- RAG;
- agentes;
- audio;
- camara;
- IA en ESP32.

## Estado final

Gate 0: `PARTIAL CONTROLADO`.

Siguiente decision requerida: configurar remote oficial o aprobar trabajo local temporal antes de abrir `feature/HU-001-p0-events-heartbeat`.

# Estrategia CI/CD

## Objetivo

Automatizar validaciones y despliegues reproducibles sin acoplar el proyecto a un proveedor antes de una ADR.

## Politica

- Todo PR ejecuta CI.
- `main` permanece protegida.
- Los despliegues cloud requieren aprobacion.
- El mismo commit produce el artefacto validado y desplegado.
- Secretos se inyectan desde el sistema CI/CD.
- La pipeline no imprime secretos.

## CI por Pull Request

### Backend

```powershell
cd backend
mvn -B -pl cognitaria-core-service -am clean verify
```

Validaciones:

- compilacion Java 21,
- unit tests,
- integration tests disponibles,
- empaquetado,
- chequeo de dependencias cuando se habilite una herramienta aprobada.

### Frontend

```powershell
cd frontend\jarvis-web
npm ci
npm run lint
npm run build
```

### Firmware

Solo cuando cambia `esp32/firmware/**`:

```powershell
cd esp32\firmware
pio run
```

### Documentacion

- Verificar rutas y enlaces internos.
- Buscar patrones de secretos.
- Confirmar que el diff respeta el alcance.

## Flujo de CD

```text
PR
  -> CI
  -> review
  -> merge a main
  -> build artefacto versionado
  -> deploy dev
  -> smoke tests
  -> aprobacion manual
  -> deploy cloud demo
  -> smoke tests
  -> DEPLOY REPORT
```

## Ambientes

| Trigger | Destino | Aprobacion |
|---|---|---|
| Pull Request | CI/test | No |
| Merge a `main` | `dev` | Segun politica |
| Tag `demo-*` o dispatch manual | `cloud` demo | Si |

## Artefactos

- JAR o imagen de `cognitaria-core-service`.
- Bundle del frontend.
- Firmware binario cuando aplica.
- Reportes de pruebas.
- SBOM cuando se incorpore tooling aprobado.

Cada artefacto debe incluir:

- commit SHA,
- fecha,
- version,
- ambiente objetivo.

## Secretos CI/CD

Guardar en GitHub Environments, secret manager o equivalente:

```text
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
CLOUD_DEPLOY_CREDENTIALS
```

No guardar secretos en:

- workflow YAML,
- Dockerfile,
- `application.yml`,
- README,
- artefactos,
- logs.

## Gates

### Gate PR

- Build verde.
- Pruebas verdes.
- Revision aprobada.
- Sin secretos detectados.
- Diff dentro de alcance.

### Gate dev

- Health `UP`.
- Smoke tests verdes.
- Migraciones validadas.
- Logs sin errores criticos.

### Gate cloud

- Checklist cloud completo.
- Aprobacion manual.
- Artefacto identificado.
- Rollback preparado.
- Presupuesto y expiracion definidos.

## Fallos

- Si CI falla, no integrar.
- Si deploy falla, detener promocion.
- Si health falla, ejecutar rollback.
- Si se detecta un secreto, revocarlo; eliminarlo del codigo no es suficiente.
- Registrar resultado en DEPLOY REPORT.

## Estado actual

Este documento define la estrategia. La HU-000 no agrega workflows ni modifica dependencias. La implementacion de pipelines debe realizarse en una HU posterior con proveedor, permisos y runners definidos.

# Architecture Review

Fecha: 2026-06-03

## Clean Architecture

Bien:
- `cognitaria-core-service` tiene capas `domain`, `application`, `infrastructure` y `web`.
- Los casos de uso estan en servicios de aplicacion.
- Repositorios estan aislados en infraestructura.

Mal:
- Entidades JPA se exponen directamente desde controladores.
- Algunos paquetes antiguos usan `interfaces/rest`, otros `web`; falta convencion unica.
- No hay puertos de entrada/salida reales en todos los dominios.

Refactor:
- Crear DTOs REST y mappers.
- Mantener entidades como modelo persistente interno.
- Normalizar nomenclatura de adapters.

## SOLID

Bien:
- Servicios con responsabilidades concretas por dominio.
- Repositorios pequenos y declarativos.

Mal:
- `ValidationService` concentra muchos subdominios: customer, pilot, evidence, commercial validation.
- Frontend concentra demasiada logica en `AdminDashboard`.

Refactor:
- Extraer servicios `CustomerValidationService`, `PilotService`, `EvidenceService` cuando el flujo real lo justifique.
- Extraer componentes de tabla/formulario en frontend.

## DDD

Bien:
- Boundaries reconocibles: validation, device, event, knowledge.
- Shared kernel existe.

Mal:
- Agregados aun son anemicos.
- No hay invariantes fuertes ni eventos de dominio publicados.
- `customer`, `pilot` y `evidence` existen como boundary, pero no estan funcionalmente separados.

Conservar:
- `cognitaria-core-service` como nucleo de coordinacion.
- `core_*` como tabla de transicion no destructiva.

## API First

Bien:
- Existe OpenAPI previo.
- Hay contratos documentados en `docs/technical/API_CONTRACTS.md`.

Mal:
- OpenAPI `cognitaria-core-v1.yaml` no esta sincronizado con todos los endpoints nuevos.

Refactor:
- Actualizar OpenAPI antes de ampliar API.
- Introducir contract tests.

## Event Driven Ready

Bien:
- Existe dominio de eventos y tabla `core_device_events`.
- Hay conceptos de outbox en documentacion y paquetes.

Mal:
- Eventos todavia se guardan sin bus, particionamiento ni outbox real.
- No hay idempotencia ni correlation IDs obligatorios.

## Security By Design

Bien:
- ESP32 no llama proveedores IA.
- El frontend no consume secretos.
- `.env` esta ignorado.

Mal:
- Core abierto con `permitAll`.
- Passwords dev en compose.
- No hay autorizacion por tenant.

## Privacy By Design

Bien:
- Documentacion reconoce privacidad, PII y aprendizaje anonimizado.
- Existen campos de evidencia y aprendizaje.

Mal:
- No hay redaccion automatica ni clasificacion obligatoria por dato.
- No hay politica de retencion implementada.

## Veredicto

Arquitectura en madurez 4/10. Correcta para base MVP y pilotos controlados, insuficiente para cientos de empresas o millones de eventos sin refactor de seguridad, contratos, datos y operacion.

# Backend Review

Fecha: 2026-06-03

## Alcance

Se revisaron entidades, repositorios, servicios, controladores, excepciones, validaciones y dominios `validation`, `device`, `event`, `knowledge`.

## Validation Domain

Fortalezas:
- Cubre clientes potenciales, entrevistas, dolores, oportunidades, cartas, pilotos, metricas y evidencias.
- Tiene APIs POST y GET con filtros basicos.

Problemas:
- `ValidationService` agrupa demasiadas responsabilidades.
- Entidades JPA salen como respuesta REST.
- Faltan reglas de negocio: estado valido, transiciones, ownership, aprobaciones.
- Faltan paginacion y filtros por fecha.

## Device Domain

Fortalezas:
- Estados alineados con Maximo Node.
- `DeviceHealth` permite base de monitoreo.

Problemas:
- No hay autenticacion por dispositivo en core.
- No hay ownership por empresa/cliente.
- No hay versionado formal de configuracion.

## Event Domain

Fortalezas:
- Soporta JSON de ESP32 con `timestamp`.
- Filtros por `deviceId`, `eventType` y combinacion.

Problemas:
- Sin idempotencia.
- Sin particionamiento.
- Sin correlacion obligatoria.
- Payload como `TEXT`, aceptable para MVP, limitado para analitica fuerte.

## Knowledge Domain

Fortalezas:
- Captura observaciones, decisiones, insights y lessons.
- No introduce IA avanzada.

Problemas:
- Categoria y confianza son basicas.
- Falta relacion con evidencia, entrevista, evento o piloto.
- No hay revision humana ni aprobacion.

## Excepciones y validaciones

Fortalezas:
- `ApiExceptionHandler` maneja errores basicos.
- Requests tienen `@NotBlank` y `@NotNull` principales.

Problemas:
- No hay errores con codigo de negocio.
- `IllegalArgumentException` se usa para not found y validacion.
- Faltan validaciones de rango, fecha, estado y enum string.

## Correcciones realizadas

- Se agregaron GETs y filtros de validacion.
- Se agrego filtro combinado de eventos.
- Se eliminaron defaults inseguros en simuladores.
- Se elimino seed de token API.

## Recomendaciones

1. Agregar Maven Wrapper y compilar.
2. Crear DTOs por endpoint.
3. Implementar auth minima para core.
4. Agregar paginacion.
5. Implementar idempotencia para eventos ESP32.
6. Separar `PilotService` y `EvidenceService` cuando se creen flujos reales.

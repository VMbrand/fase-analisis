# Event Domain

## Objetivo

Recibir, persistir y consultar eventos IoT simples para pilotos y aprendizaje posterior.

## Entidades

- `DeviceEvent`
- `EventType`
- `EventSource`
- `EventCategory`
- `EventMetadata`

## Contrato ESP32

Se soporta JSON con `deviceId`, `eventType`, `value` y `timestamp` Unix en segundos. Tambien se aceptan `payload`, `metadata`, `source`, `category` y `occurredAt`.

## Consultas

- Listado general.
- Filtro por `deviceId`.
- Filtro por `eventType`.
- Ultimos eventos con limite controlado.

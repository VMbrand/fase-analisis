# Device Domain

## Objetivo

Dar una base para Maximo Node y dispositivos ESP32 sin acoplar firmware a proveedores IA.

## Entidades

- `Device`
- `DeviceStatus`
- `DeviceConfiguration`
- `DeviceHealth`
- `DeviceFirmware`

## Estados

- `BOOT`
- `WIFI_CONFIG`
- `WIFI_CONNECTING`
- `ONLINE`
- `OFFLINE_RETRY`
- `FACTORY_RESET`

## APIs

- Registrar dispositivo.
- Listar dispositivos.
- Actualizar estado.
- Registrar health check.
- Consultar detalle con ultimo health.

## Firmware

El firmware mantiene el flujo existente de gateway local y agrega estado `nodeStatus` en heartbeat. No imprime contrasenas y no llama proveedores IA.

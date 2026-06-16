# ESP32 Review

Fecha: 2026-06-03

## Alcance

Firmware en `esp32/firmware/src/main.cpp`, eventos JSON, WiFi, logs y preparacion para provisioning.

## Fortalezas

- ESP32 no llama proveedores IA.
- Envia datos al gateway/backend local.
- Heartbeat incluye estado, firmware, heap y RSSI.
- Logs no imprimen password.
- API key ahora queda vacia por defecto y se debe inyectar por build privado.

## Debilidades

- No hay provisioning WiFi implementado.
- `DEVICE_ID` es constante fija.
- No hay almacenamiento seguro de credenciales.
- No hay backoff exponencial robusto.
- No hay firma de payload ni nonce/idempotencia.

## Eventos

El firmware envia heartbeat y audio al gateway. Para Maximo Core debe agregarse progresivamente:
- Eventos simples `clap_detected`.
- Health checks hacia `/api/v1/devices/{deviceId}/health`.
- Estado `BOOT`, `WIFI_CONFIG`, `WIFI_CONNECTING`, `ONLINE`, `OFFLINE_RETRY`, `FACTORY_RESET`.

## Seguridad

Corregido:
- Defaults de WiFi vacios.
- API key vacia por defecto.
- Header de auth se agrega solo si existe API key.

Pendiente:
- Provisioning seguro.
- Rotacion de claves.
- Credenciales por dispositivo.
- mTLS o firma HMAC en fase posterior.

## Recomendacion

No avanzar IA en ESP32. La siguiente fase IoT debe ser provisioning, identidad de dispositivo, health check y eventos pequenos verificables.

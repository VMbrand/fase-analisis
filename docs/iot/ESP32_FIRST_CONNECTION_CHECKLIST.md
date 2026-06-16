# Checklist: primera conexion fisica de Maximo Node

Fecha objetivo: 2026-06-05

## Alcance

Validar un unico flujo:

```text
ESP32 -> WiFi -> AI Gateway -> Event Service -> MySQL
```

Eventos:

- `device.heartbeat`
- `user.attention_started`

No probar todavia:

- Audio.
- STT.
- TTS.
- Comandos remotos.
- Rele.
- Automatizaciones.
- Portal de aprovisionamiento.
- OTA.

## Preparacion del PC

1. Instalar o habilitar la extension PlatformIO en VS Code.
2. Confirmar que Docker Desktop esta iniciado.
3. Confirmar que MySQL, Event Service y AI Gateway levantan.
4. Definir una `ESP32_API_KEY` no vacia en `.env`.
5. Permitir TCP entrante al puerto `8087` en la red privada.
6. Confirmar la IP del adaptador Hotspot de Windows. Normalmente:

```text
192.168.137.1
```

7. Verificar desde el PC:

```text
GET http://127.0.0.1:8087/actuator/health
```

## Preparacion de PlatformIO

Definir mediante entorno privado o flags locales:

```text
WIFI_SSID_VALUE
WIFI_PASSWORD_VALUE
ESP32_API_KEY_VALUE
BACKEND_BASE_URL_VALUE
```

No escribir credenciales directamente en `main.cpp` ni confirmar archivos que
las contengan.

## Secuencia de prueba

1. Compilar firmware.
2. Cargar firmware.
3. Abrir monitor serie a `115200`.
4. Confirmar conexion WiFi.
5. Confirmar que la URL del gateway es la IP del PC, no `localhost`.
6. Confirmar heartbeat HTTP 2xx.
7. Consultar:

```text
GET /api/v1/bridge/esp32/status
```

8. Presionar una vez el boton.
9. Confirmar ACK con el mismo `eventId`.
10. Consultar Event Service para `esp32_01`.
11. Confirmar una sola fila para el `eventId`.
12. Reiniciar el dispositivo y confirmar un nuevo heartbeat.

## Casos de error

### HTTP -1

- Revisar IP del gateway.
- Revisar firewall.
- Revisar que el ESP32 este en el mismo Hotspot.
- Revisar que AI Gateway exponga `8087`.

### HTTP 401

- Revisar `ESP32_API_KEY`.
- Revisar `X-Device-Id`.
- Confirmar que backend y firmware usan `esp32_01`.

### HTTP 400

- Revisar `schemaVersion`.
- Revisar presencia de `eventId`.
- Revisar formato `domain.action` de `eventType`.
- Revisar que `payload` sea objeto JSON.

### Evento recibido pero no persistido

- Revisar Event Service.
- Revisar MySQL.
- Revisar que el dispositivo exista en la tabla `devices`.
- Revisar respuesta `mode=bridge-only`.

## Criterios de aceptacion

- El dispositivo conecta sin usar Arduino IDE.
- El heartbeat aparece como `online`.
- El boton genera un evento persistido.
- Los reintentos conservan `eventId`.
- Un reintento no crea filas duplicadas.
- La API key no aparece en logs.
- El dispositivo no llama directamente a un proveedor de IA.


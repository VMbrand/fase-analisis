# ESP32 Current State

Fecha de analisis: 2026-06-04

Alcance: carpeta `esp32/` del proyecto MPV, con cruce minimo contra contratos existentes del `ai-gateway` y documentacion IoT relacionada. No se modifico firmware.

## Resumen ejecutivo

El firmware real actual esta en `esp32/firmware/src/main.cpp` y corresponde a un nodo ESP32 DevKit V1 orientado a audio I2S:

```text
boton -> graba WAV desde INMP441 -> POST al AI Gateway -> STT/JARVIS -> OLED + LED + beep
```

Aunque ya existe un `platformio.ini`, la migracion pendiente no es "crear PlatformIO desde cero"; es profesionalizar el proyecto PlatformIO: corregir dependencias, modularizar `main.cpp`, separar estados, agregar configuracion/provisioning y dejar pruebas.

Hallazgo critico: el firmware declara dos `enum` globales con enumeradores repetidos (`BOOT`, `WIFI_CONFIG`, `ONLINE`, `OFFLINE_RETRY`, `FACTORY_RESET`). En C++ esto normalmente produce error de compilacion por redefinicion de enumeradores. Debe corregirse antes de considerar estable cualquier build PlatformIO.

## Archivos encontrados en `esp32/`

```text
esp32/
  firmware/
    platformio.ini
    src/
      main.cpp
```

| Archivo | Estado | Observaciones |
| --- | --- | --- |
| `esp32/firmware/platformio.ini` | Existe | Configuracion PlatformIO minima para `esp32doit-devkit-v1`. Dependencias incompletas y algunas declaradas como librerias externas aunque pertenecen al core Arduino ESP32. |
| `esp32/firmware/src/main.cpp` | Existe | Firmware monolitico de 0.3.0. Mezcla WiFi, HTTP, OLED, I2S microfono, I2S speaker, boton, LEDs, estados, JSON manual, auth y manejo de errores. |

## Documentos relacionados consultados

Estos archivos no estan dentro de `esp32/`, pero afectan el contrato o contienen contexto:

| Archivo | Uso en este analisis |
| --- | --- |
| `docs/iot/ESP32_REVIEW.md` | Revision previa de seguridad y debilidades. |
| `docs/iot/MAXIMO_NODE_PLATFORMIO_PLAN.md` | Plan previo de modularizacion PlatformIO. |
| `docs/ESP32_AUDIO_MVP.md` | Pinout y flujo audio alineado con el firmware actual. |
| `docs/WINDOWS_HOTSPOT_BRIDGE.md` | Red local recomendada `192.168.137.1:8087`. |
| `context/esp32_protocol.md` | Contrato HTTP actual/futuro. |
| `context/hardware_map.md` | Documento historico con sensores antiguos; no coincide con el firmware actual. |
| `backend/ai-gateway/src/main/java/com/jarvis/aigateway/controller/Esp32BridgeController.java` | Endpoints reales del bridge ESP32. |
| `backend/ai-gateway/src/main/resources/application.yml` | Variables backend de device id, API key, stale timeout y limites de audio. |

## Plataforma y build

Configuracion actual en `platformio.ini`:

| Campo | Valor |
| --- | --- |
| PlatformIO env | `esp32dev` |
| Plataforma | `espressif32` |
| Board | `esp32doit-devkit-v1` |
| Framework | `arduino` |
| Upload speed | `921600` |
| Monitor speed | `115200` |
| Monitor filter | `esp32_exception_decoder` |
| Particiones | `default.csv` |
| Build flags | `CORE_DEBUG_LEVEL=3`, `ARDUINO_LOG_LEVEL_DEBUG` |

No hay `include/`, `lib/`, `test/`, `src/app.*`, `README` especifico del firmware ni configuracion de CI para PlatformIO.

## Dependencias declaradas

`platformio.ini` declara:

```ini
lib_deps =
    WiFi
    SPIFFS
    ArduinoJson @ ^6.21.0
    DNSServer
    WebServer
```

Evaluacion:

| Dependencia declarada | Uso real actual | Accion recomendada |
| --- | --- | --- |
| `WiFi` | Usada por `#include <WiFi.h>` | No declararla como `lib_deps`; viene del core Arduino ESP32. |
| `SPIFFS` | No usada | Eliminar del manifiesto actual. Si se necesita filesystem futuro, preferir `LittleFS` y declararlo en fase de provisioning/config. |
| `ArduinoJson @ ^6.21.0` | No usada en `main.cpp`; JSON se arma a mano | Mantener solo si se migra la construccion/parsing JSON a ArduinoJson. Corregir nombre a `bblanchon/ArduinoJson@^6.21.x`. |
| `DNSServer` | No usada | Eliminar por ahora; reintroducir solo en `provisioning_manager` para captive portal. |
| `WebServer` | No usada | Eliminar por ahora; reintroducir solo en `provisioning_manager`. |

## Librerias usadas por el codigo

`main.cpp` incluye:

| Include | Procedencia | Uso |
| --- | --- | --- |
| `<WiFi.h>` | Arduino ESP32 core | Conexion WiFi STA. |
| `<HTTPClient.h>` | Arduino ESP32 core | GET health, POST JSON, POST multipart. |
| `<Wire.h>` | Arduino core | Bus I2C para OLED. |
| `<Adafruit_GFX.h>` | Libreria externa | Base grafica para OLED. |
| `<Adafruit_SSD1306.h>` | Libreria externa | Pantalla OLED SSD1306 128x64. |
| `"driver/i2s.h"` | ESP-IDF incluido en Arduino ESP32 | I2S RX para microfono y TX para amplificador. |
| `<math.h>` | C/C++ standard | Generacion de tono sinusoidal para beep. |

Faltan en `lib_deps`:

```ini
adafruit/Adafruit GFX Library
adafruit/Adafruit SSD1306
adafruit/Adafruit BusIO
```

## Configuracion runtime actual

| Configuracion | Valor actual | Observacion |
| --- | --- | --- |
| `WIFI_SSID_VALUE` | `""` por defecto | Se espera inyeccion por build privado. No hay provisioning. |
| `WIFI_PASSWORD_VALUE` | `""` por defecto | Se espera inyeccion por build privado. No se imprime password. |
| `ESP32_API_KEY_VALUE` | `""` por defecto | Se agrega auth solo si existe valor. |
| `GATEWAY_BASE_URL` | `http://192.168.137.1:8087` | Hardcoded para Windows Hotspot Bridge. |
| `DEVICE_ID` | `esp32_01` | Hardcoded. |
| `FIRMWARE_VERSION` | `0.3.0` | Hardcoded. |
| `SCHEMA_VERSION` | `1.0` | Hardcoded. |
| `HEARTBEAT_INTERVAL_MS` | `30000` | Heartbeat cada 30 s cuando no graba. |
| `HTTP_TIMEOUT_MS` | `180000` | Timeout bloqueante de 180 s. |
| `MAX_HTTP_RETRIES` | `3` | Reintentos fijos sin backoff. |

## Pines utilizados

Fuente de verdad: `esp32/firmware/src/main.cpp`.

| Funcion | GPIO | Modo / bus | Componente |
| --- | --- | --- | --- |
| Microfono WS/LRCLK | GPIO25 | I2S RX, `I2S_NUM_0` | INMP441 |
| Microfono SCK/BCLK | GPIO26 | I2S RX, `I2S_NUM_0` | INMP441 |
| Microfono SD | GPIO32 | I2S RX data in, `I2S_NUM_0` | INMP441 |
| Speaker LRC/WS | GPIO13 | I2S TX, `I2S_NUM_1` | MAX98357A |
| Speaker BCLK | GPIO14 | I2S TX, `I2S_NUM_1` | MAX98357A |
| Speaker DIN | GPIO27 | I2S TX data out, `I2S_NUM_1` | MAX98357A |
| OLED SDA | GPIO21 | I2C | SSD1306 128x64 |
| OLED SCL | GPIO22 | I2C | SSD1306 128x64 |
| Boton | GPIO33 | `INPUT_PULLUP`, activo en LOW | Pulsador a GND |
| LED grabacion | GPIO23 | `OUTPUT` | LED externo |
| LED respuesta | GPIO2 | `OUTPUT` | LED onboard / azul |
| Serial | UART0 | 115200 baud | Monitor debug |

## Sensores, entradas y actuadores utilizados

### Sensores / entradas reales en firmware

| Componente | Tipo | Estado |
| --- | --- | --- |
| INMP441 | Microfono digital I2S | Activo. Captura audio 32-bit I2S, convierte a PCM 16-bit mono. |
| Boton en GPIO33 | Entrada digital | Activo. Primera pulsacion inicia grabacion, segunda detiene y envia. |
| WiFi RSSI | Telemetria interna | Activo en heartbeat. |
| Free heap ESP32 | Telemetria interna | Activo en heartbeat. |

### Actuadores / salidas reales en firmware

| Componente | Tipo | Estado |
| --- | --- | --- |
| OLED SSD1306 128x64 | Display I2C | Activo. Muestra boot, WiFi, errores y respuesta JARVIS. |
| MAX98357A | Amplificador I2S | Activo solo para beep de exito. No reproduce TTS. |
| LED GPIO23 | Indicador | Activo. Encendido/parpadeo durante grabacion. |
| LED GPIO2 | Indicador | Activo. Parpadea al mostrar respuesta. |

### Sensores documentados pero no presentes en firmware actual

Estos aparecen en `context/hardware_map.md`, pero no en `main.cpp` actual:

| Componente historico | Pines historicos | Decision |
| --- | --- | --- |
| PIR HC-SR501 | GPIO13 | No migrar ahora. GPIO13 ya esta usado por speaker LRC. |
| DHT22 | I2C 21/22 | No migrar ahora. El bus I2C esta usado por OLED; podria convivir, pero no existe codigo actual. |
| Relay 5V | GPIO5 | No migrar ahora. No existe codigo actual ni contrato activo de actuador fisico. |
| Clap analogico ADC | GPIO36 | No migrar ahora. El firmware actual usa INMP441 I2S, no ADC. |
| LED RGB | GPIO2 | No migrar como RGB. Firmware actual usa GPIO2 como LED simple. |
| Boton reset en GPIO0 | GPIO0 | No migrar. Firmware actual usa GPIO33 y evita GPIO15/GPIO0 para flujo de audio. |

## Audio

| Parametro | Valor |
| --- | --- |
| Sample rate | `16000` Hz |
| Bits por muestra WAV | `16` |
| Canales | `1` mono |
| Max recording | `5000` ms |
| Header WAV | `44` bytes |
| Max PCM bytes | `160000` bytes |
| Max WAV bytes | `160044` bytes |
| Minimo antes de enviar | `3200` bytes PCM |

Flujo:

1. `startRecording()` reinicia contadores y reserva espacio desde el buffer global ya asignado.
2. `readMicSamples()` lee bloques I2S de 128 muestras `int32_t`.
3. Cada muestra se desplaza `>> 14`, se satura a 16-bit y se escribe little-endian.
4. Se calculan `durationMs`, `avgAmplitude` y `peakToPeak`.
5. `writeWavHeader()` genera RIFF/WAVE PCM.
6. `postAudioWav()` construye multipart en memoria y lo envia al gateway.

Riesgo de memoria: durante envio existen simultaneamente `wavBuffer` (~160 KB) y otro buffer multipart de tamano similar. En ESP32 esto puede agotar heap o fragmentarlo, especialmente con WiFi/HTTP activos.

## Estados actuales

`DeviceState` mezcla conectividad con interaccion:

```text
BOOT
WIFI_CONFIG
WIFI_CONNECTING
ONLINE
OFFLINE_RETRY
FACTORY_RESET
RECORDING
SENDING
WAITING_AI
SHOWING_RESPONSE
ERROR_STATE
```

`NodeConnectivityState` intenta modelar conectividad:

```text
BOOT
WIFI_CONFIG
NODE_WIFI_CONNECTING
ONLINE
OFFLINE_RETRY
FACTORY_RESET
```

Problema: ambos son `enum` no scoped declarados en el mismo namespace global y repiten nombres. Deben reemplazarse por `enum class` o por enums en namespaces separados.

Separacion recomendada:

| Dominio | Estados |
| --- | --- |
| `ConnectivityState` | `BOOT`, `WIFI_CONFIG`, `WIFI_CONNECTING`, `ONLINE`, `OFFLINE_RETRY`, `FACTORY_RESET` |
| `InteractionState` | `IDLE`, `RECORDING`, `SENDING_AUDIO`, `WAITING_RESPONSE`, `SHOWING_RESPONSE`, `ERROR` |

## Endpoints usados por firmware

| Metodo | URL | Uso actual |
| --- | --- | --- |
| `GET` | `/actuator/health` | Verifica si el gateway esta online. |
| `POST` | `/api/v1/bridge/esp32/heartbeat` | Envia heartbeat JSON. |
| `POST` | `/api/v1/bridge/esp32/audio` | Envia WAV multipart. |

Endpoints existentes en backend pero no usados por este firmware:

| Metodo | URL | Estado |
| --- | --- | --- |
| `GET` | `/api/v1/bridge/esp32/status` | Usado por runbooks/dashboards, no por firmware. |
| `POST` | `/api/v1/bridge/esp32/events` | Disponible, pero el firmware actual no envia eventos genericos. |
| `POST` | `/api/v1/bridge/esp32/message` | Disponible para texto/audio summary legacy, no usado por firmware 0.3.0. |
| `POST` | `/api/v1/bridge/esp32/simulate` | Simulacion backend, no firmware. |

## Headers de autenticacion

Firmware agrega:

```http
X-Device-Id: esp32_01
Authorization: Bearer <ESP32_API_KEY>   # solo si ESP32_API_KEY no esta vacia
X-Device-Key: <ESP32_API_KEY>           # solo si ESP32_API_KEY no esta vacia
```

Backend espera:

| Variable backend | Default |
| --- | --- |
| `JARVIS_DEVICE_AUTH_REQUIRED` | `true` |
| `JARVIS_ESP32_DEVICE_ID` | `esp32_01` |
| `ESP32_API_KEY` | vacio |
| `ESP32_STALE_AFTER_MS` | `90000` |
| `ESP32_AUDIO_MAX_BYTES` | `262144` |
| `ESP32_AUDIO_MIN_INTERVAL_MS` | `3000` |

## Eventos enviados

### `device.heartbeat`

Transporte:

```text
POST /api/v1/bridge/esp32/heartbeat
Content-Type: application/json
```

Envelope actual:

```json
{
  "schemaVersion": "1.0",
  "firmwareVersion": "0.3.0",
  "deviceId": "esp32_01",
  "eventType": "device.heartbeat",
  "source": "esp32",
  "payload": {
    "uptimeMs": 0,
    "freeHeap": 0,
    "rssi": 0,
    "state": "ONLINE",
    "nodeStatus": "ONLINE"
  },
  "metadata": {
    "transport": "http",
    "location": "local_test",
    "networkMode": "windows_hotspot_bridge",
    "gatewayBaseUrl": "http://192.168.137.1:8087",
    "audioCapable": true
  }
}
```

### `user.audio`

Transporte:

```text
POST /api/v1/bridge/esp32/audio
Content-Type: multipart/form-data
```

Campos enviados:

| Campo | Valor |
| --- | --- |
| `schemaVersion` | `1.0` |
| `firmwareVersion` | `0.3.0` |
| `eventType` | `user.audio` |
| `contentFormat` | `wav` |
| `durationMs` | Calculado desde muestras |
| `avgAmplitude` | Promedio de amplitud absoluta |
| `peakToPeak` | `maxSample - minSample` |
| `audio` | `esp32-audio.wav`, `audio/wav` |

### Eventos no enviados actualmente

Aunque estan documentados o planeados, no salen del firmware actual:

```text
device.booted
device.wifi_config_started
device.provisioned
device.connection_failed
user.audio_summary
sound.clap_detected
motion.detected
temperature.changed
button.pressed
relay.state_changed
```

## Riesgos

1. Compilacion probablemente rota por enums globales duplicados.
2. `platformio.ini` no refleja las librerias reales: faltan Adafruit SSD1306/GFX/BusIO y sobran librerias no usadas.
3. `main.cpp` concentra demasiadas responsabilidades y no permite pruebas unitarias reales.
4. No hay provisioning WiFi; SSID/password/API key dependen de build flags o valores compilados.
5. `GATEWAY_BASE_URL`, `DEVICE_ID`, `location` y `networkMode` estan hardcoded.
6. No hay almacenamiento local de configuracion ni factory reset implementado.
7. JSON se arma y parsea manualmente con `String`; riesgo de errores, fragmentacion y parsing incompleto.
8. Envio multipart duplica el audio completo en memoria; riesgo alto de heap en ESP32.
9. HTTP es bloqueante con timeout de 180 s; durante espera se degrada la capacidad de reconexion/UI.
10. Reintentos fijos sin backoff, jitter ni cola local.
11. No hay `eventId`, timestamp confiable, nonce, firma HMAC ni idempotencia.
12. Transporte HTTP local sin TLS; aceptable para MVP local, no para despliegue externo.
13. Errores de `i2s_driver_install`, `i2s_set_pin` y OLED se loguean poco o no se controlan como fallo recuperable.
14. El firmware no valida formalmente el JSON de respuesta; extrae `response`/`error` por busqueda de texto.
15. Documentacion historica de hardware contradice pines actuales, especialmente GPIO13.

## Oportunidades

1. Convertir el proyecto PlatformIO actual en estructura profesional con `include/`, `lib/`, `src/` delgado y `test/`.
2. Crear modulos de bajo acoplamiento: `device_state`, `wifi_manager`, `provisioning_manager`, `event_client`, `oled_manager`, `audio_input`, `audio_output`, `button_manager`, `led_status`.
3. Usar `ArduinoJson` para construir envelopes y parsear respuestas.
4. Mover pines a `include/device_pins.h`.
5. Mover version, schema, device id y gateway a `include/build_info.h` / `app_config.h`.
6. Implementar provisioning con `Preferences` para SSID, password, gateway URL, device id y API key.
7. Agregar tests PlatformIO Unity para estados, serializacion de eventos y validacion de configuracion.
8. Reducir uso de heap con envio streaming/chunked o buffer reutilizable.
9. Agregar health/eventos de ciclo de vida: boot, WiFi conectado, gateway offline, audio enviado, audio rechazado.
10. Preparar contrato de transporte para MQTT futuro sin cambiar el envelope.
11. Separar documentacion "actual" de documentacion historica para evitar cableado incorrecto.

## Que se debe migrar

Migrar a la nueva estructura PlatformIO:

| Elemento actual | Destino recomendado | Nota |
| --- | --- | --- |
| `setup()` / `loop()` | `src/main.cpp` delgado + `App` | `main.cpp` debe inicializar y delegar. |
| Constantes de version/schema/device | `include/build_info.h` | Versionar por build flag. |
| Pines | `include/device_pins.h` | Fuente unica de pinout real. |
| Estados | `lib/device_state` | Usar `enum class` y separar conectividad/interaccion. |
| OLED | `lib/oled_manager` | Sin conocer WiFi ni HTTP. |
| WiFi STA/reconexion | `lib/wifi_manager` | Sin guardar secretos ni enviar eventos. |
| HTTP/auth/heartbeat | `lib/event_client` | Construir JSON con ArduinoJson. |
| Grabacion INMP441 | `lib/audio_input_inmp441` | Encapsular I2S RX, buffer y metricas. |
| Beep MAX98357A | `lib/audio_output_max98357` | Encapsular I2S TX. |
| Boton GPIO33 | `lib/button_manager` | Debounce y press/long press. |
| LEDs GPIO23/GPIO2 | `lib/led_status` | Patrones por estado. |
| Contrato `device.heartbeat` | `event_client` | Mantener endpoint actual. |
| Contrato `user.audio` | `audio_client` o `event_client` | Mantener endpoint actual, mejorar memoria. |
| Auth headers | `event_client` | Mantener `X-Device-Id`, `Authorization`, `X-Device-Key`. |
| `GATEWAY_BASE_URL` | Config/provisioning | Valor default puede seguir como fallback local. |
| Credenciales WiFi/API key | Build privado inicialmente; luego `Preferences` | Nunca commitear secretos. |

Dependencias a migrar/corregir en `platformio.ini`:

```ini
lib_deps =
    bblanchon/ArduinoJson@^6.21.5
    adafruit/Adafruit GFX Library@^1.11.11
    adafruit/Adafruit SSD1306@^2.5.11
    adafruit/Adafruit BusIO@^1.16.1
```

Mantener como core, no como `lib_deps`:

```text
WiFi
HTTPClient
Wire
WebServer
DNSServer
Preferences
driver/i2s.h
```

`WebServer` y `DNSServer` solo deben entrar cuando se implemente provisioning.

## Que debe eliminarse

Eliminar del alcance de migracion inmediata:

| Elemento | Motivo |
| --- | --- |
| `SPIFFS` en `lib_deps` | No se usa. |
| `WiFi` en `lib_deps` | Pertenece al core Arduino ESP32. |
| `DNSServer` en `lib_deps` actual | No se usa hasta provisioning. |
| `WebServer` en `lib_deps` actual | No se usa hasta provisioning. |
| JSON manual por concatenacion de `String` | Reemplazar por ArduinoJson. |
| Parser manual `extractJsonString()` | Reemplazar por ArduinoJson. |
| Enums globales duplicados | Reemplazar por `enum class` separados. |
| Mezcla de estados de conectividad e interaccion | Separar dominios. |
| `GATEWAY_BASE_URL` hardcoded como unica configuracion | Pasar a config/provisioning con fallback. |
| `DEVICE_ID` hardcoded como identidad definitiva | Mantener temporalmente como build flag; luego provisionar/registrar. |
| Duplicacion de audio en buffer multipart | Reemplazar por estrategia de menor memoria. |
| Comentarios OTA en manifiesto activo | Mover a roadmap hasta implementar OTA real. |
| Pines/sensores del MVP antiguo en `context/hardware_map.md` | No migrar al firmware actual sin validacion fisica. |

Eliminar o marcar como legado en documentacion de hardware:

| Item legado | Decision |
| --- | --- |
| PIR en GPIO13 | El firmware actual usa GPIO13 para MAX98357A LRC. |
| Relay GPIO5 | No hay codigo ni contrato fisico activo. |
| Clap analogico GPIO36 | Reemplazado por INMP441 I2S en firmware actual. |
| DHT22 como sensor activo | No existe codigo actual. |
| Boton GPIO0 | El firmware actual usa GPIO33. |
| LED RGB | El firmware actual usa LED simple en GPIO2 y LED grabacion en GPIO23. |

## Estado recomendado antes de tocar firmware

Antes de refactorizar:

1. Confirmar build actual con `pio run` y guardar log.
2. Corregir primero los enums duplicados si el build falla.
3. Corregir `platformio.ini` para que exprese dependencias reales.
4. Crear estructura modular sin cambiar comportamiento observable.
5. Migrar modulo por modulo con compilacion entre pasos.
6. Mantener endpoints actuales del AI Gateway hasta que exista contrato nuevo versionado.

## Decision arquitectonica

La fuente de verdad para la migracion debe ser `esp32/firmware/src/main.cpp` version `0.3.0`, no `context/hardware_map.md`.

El firmware que se migre debe seguir siendo un nodo de audio local controlado por backend:

```text
ESP32 = captura, UI local, heartbeat, envio seguro al gateway
Backend/AI Gateway = STT, IA, reglas, auditoria, seguridad
```

No se debe mover logica de negocio, proveedores IA, reglas ni herramientas de automatizacion al ESP32.

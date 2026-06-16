# Maximo Node V1 - PlatformIO Migration Plan

Fecha de referencia: 4 de junio de 2026.

Rol: Arquitecto IoT / PlatformIO.

Objetivo: preparar la migracion profesional del firmware ESP32 actual hacia **Maximo Node V1**, un firmware modular, mantenible y testeable en PlatformIO.

Restriccion de esta fase: no modificar backend, no reescribir firmware y no implementar modulos todavia. Este documento define el plan.

---

## 1. Estado actual detectado

Directorio actual:

```text
esp32/
  firmware/
    platformio.ini
    src/
      main.cpp
```

Estado observado:

- El proyecto ya tiene estructura minima PlatformIO.
- Existe `platformio.ini`.
- Existe un unico `src/main.cpp` grande.
- El firmware actual esta orientado a ESP32 DevKit V1.
- Version declarada en firmware: `0.3.0`.
- El firmware usa Arduino framework.
- El firmware incluye WiFi, HTTP, OLED SSD1306, audio I2S, boton, LEDs, heartbeat y subida WAV.
- El ESP32 cumple la regla critica: no llama proveedores IA directamente; se comunica con backend local / AI Gateway.

Responsabilidades mezcladas actualmente en `main.cpp`:

- configuracion WiFi,
- constantes de backend,
- pines,
- estado del dispositivo,
- OLED,
- HTTP client,
- heartbeat,
- audio I2S microfono,
- audio I2S speaker,
- boton,
- JSON manual,
- control de LEDs,
- manejo de errores.

Riesgos detectados:

- `main.cpp` concentra demasiadas responsabilidades.
- Hay dos enums de estado que se solapan conceptualmente.
- Los nombres `BOOT`, `WIFI_CONFIG`, `ONLINE`, `OFFLINE_RETRY` y `FACTORY_RESET` deben existir una sola vez como estado de conectividad principal.
- Las credenciales WiFi actuales dependen de build flags o valores compilados.
- No hay modulo separado para provisioning WiFi.
- No hay contrato unico de eventos del nodo.
- No hay tests unitarios PlatformIO.
- Las dependencias core de Arduino aparecen mezcladas con librerias externas.

---

## 2. Objetivo de migracion

Convertir el firmware actual en **Maximo Node V1**, primera version profesional del nodo IoT de Cognitaria.

El firmware debe quedar preparado para:

- provisionar WiFi sin recompilar,
- guardar credenciales localmente,
- reconectar automaticamente,
- emitir eventos JSON normalizados,
- mostrar estado en OLED,
- separar conectividad de logica de negocio,
- soportar audio futuro sin contaminar el nucleo,
- probar modulos con PlatformIO Unit Testing,
- crecer hacia MQTT sin romper HTTP MVP.

### Alcance funcional de Maximo Node V1

Maximo Node V1 debe conservar las capacidades actuales y organizarlas profesionalmente:

| Capacidad actual | Estado V1 esperado |
| --- | --- |
| Conexion WiFi | Separada en `wifi_manager` |
| Heartbeat | Separado en `event_client` |
| Eventos JSON | Normalizados en `event_contract.h` y `event_client` |
| OLED SSD1306 | Separado en `oled_manager` |
| Boton fisico | Orquestado desde `app`, sin mezclar HTTP/OLED |
| Audio I2S | Conservado como modulo futuro o feature aislada |
| Speaker I2S | Conservado como modulo futuro o feature aislada |
| Estado del nodo | Centralizado en `device_state` |
| Provisioning WiFi | Diseñado en `provisioning_manager`, implementacion posterior |

### No alcance de esta fase

- No modificar backend.
- No cambiar endpoints actuales.
- No implementar MQTT.
- No implementar IA en ESP32.
- No eliminar soporte de audio existente sin decision posterior.
- No grabar credenciales en repositorio.

---

## 3. Estructura objetivo PlatformIO

Estructura recomendada para Maximo Node V1:

```text
esp32/
  firmware/
    platformio.ini
    include/
      app_config.h
      build_info.h
      device_pins.h
      event_contract.h
      device_state.h
    src/
      main.cpp
      app.cpp
      app.h
    lib/
      wifi_manager/
        src/
          wifi_manager.cpp
          wifi_manager.h
      device_state/
        src/
          device_state.cpp
          device_state.h
      event_client/
        src/
          event_client.cpp
          event_client.h
      provisioning_manager/
        src/
          provisioning_manager.cpp
          provisioning_manager.h
      oled_manager/
        src/
          oled_manager.cpp
          oled_manager.h
test/
      test_device_state/
        test_device_state.cpp
      test_event_client/
        test_event_client.cpp
      test_wifi_manager/
        test_wifi_manager.cpp
```

Regla:

```text
src/main.cpp debe ser delgado.
main.cpp inicializa App y delega.
La logica real vive en modulos.
```

### Estructura `src`

Responsabilidad:

- Contener el entrypoint y orquestacion de alto nivel.
- No contener implementacion pesada de WiFi, HTTP, OLED o provisioning.

Archivos:

```text
src/
  main.cpp   Entry point Arduino: setup() y loop()
  app.h      Fachada principal del firmware
  app.cpp    Orquestacion de modulos y ciclo de estados
```

### Estructura `include`

Responsabilidad:

- Definir configuracion global, pines, versiones y contratos compartidos.
- Evitar constantes duplicadas en modulos.

Archivos:

```text
include/
  app_config.h      Timeouts, limites, constantes operativas
  build_info.h      Version firmware, schema version, device id default
  device_pins.h     Pines del ESP32 DevKit V1
  event_contract.h  Event types, categorias y schema base
  device_state.h    Enum publico de estados
```

### Estructura `lib`

Responsabilidad:

- Contener modulos independientes de PlatformIO.
- Cada modulo debe tener `src/*.h` y `src/*.cpp`.
- Cada modulo debe tener una responsabilidad clara.

Modulos:

```text
lib/
  wifi_manager/
  device_state/
  event_client/
  provisioning_manager/
  oled_manager/
```

### Estructura `test`

Responsabilidad:

- Probar logica pura sin depender de hardware cuando sea posible.
- Validar estados, builders JSON y reglas de configuracion.

Archivos iniciales:

```text
test/
  test_device_state/test_device_state.cpp
  test_event_client/test_event_client.cpp
  test_wifi_manager/test_wifi_manager.cpp
```

---

## 4. platformio.ini recomendado

Archivo recomendado para la siguiente fase:

```ini
; =============================================================================
; Maximo Node - Cognitaria
; ESP32 DevKit V1 professional firmware
; =============================================================================

[platformio]
default_envs = esp32dev

[env:esp32dev]
platform = espressif32
board = esp32doit-devkit-v1
framework = arduino

upload_speed = 921600
monitor_speed = 115200
monitor_filters =
    esp32_exception_decoder
    time

lib_ldf_mode = chain+

lib_deps =
    bblanchon/ArduinoJson@^6.21.5
    adafruit/Adafruit GFX Library@^1.11.11
    adafruit/Adafruit SSD1306@^2.5.11
    adafruit/Adafruit BusIO@^1.16.1

build_flags =
    -D CORE_DEBUG_LEVEL=3
    -D ARDUINO_LOG_LEVEL_DEBUG
    -D MAXIMO_FIRMWARE_VERSION=\"0.4.0\"
    -D MAXIMO_SCHEMA_VERSION=\"1.0\"
    -D MAXIMO_DEVICE_ID=\"esp32_01\"
    -D MAXIMO_DEFAULT_GATEWAY_URL=\"http://192.168.137.1:8087\"

board_build.filesystem = littlefs
board_build.partitions = default.csv

test_framework = unity

check_tool = cppcheck
check_flags =
    cppcheck: --enable=warning,style,performance,portability
```

Notas:

- `WiFi`, `HTTPClient`, `WebServer`, `DNSServer`, `Preferences`, `Wire` y drivers ESP32 pertenecen al framework/core Arduino ESP32; no deben declararse como `lib_deps` externos.
- `LittleFS` queda preparado para configuraciones futuras; para credenciales simples se recomienda `Preferences`.
- `MAXIMO_DEFAULT_GATEWAY_URL` es temporal. La configuracion final debe permitir cambiar gateway desde provisioning.
- `MAXIMO_DEVICE_ID` puede mantenerse como build flag MVP, pero en produccion debe provisionarse o registrarse por dispositivo.

---

## 5. Modulos objetivo

### 5.1 `device_state`

Responsabilidad:

- Definir estados del nodo.
- Controlar transiciones validas.
- Exponer nombre legible del estado.
- Evitar duplicidad de enums.

Header esperado:

```cpp
enum class DeviceState {
  BOOT,
  WIFI_CONFIG,
  WIFI_CONNECTING,
  ONLINE,
  OFFLINE_RETRY,
  FACTORY_RESET
};

const char* toString(DeviceState state);
bool isConnectedState(DeviceState state);
bool isProvisioningState(DeviceState state);
```

No debe:

- conectar WiFi,
- llamar HTTP,
- escribir OLED,
- leer botones.

### 5.2 `wifi_manager`

Responsabilidad:

- Conectar a WiFi.
- Reconectar cuando se pierda conexion.
- Reportar estado.
- Exponer RSSI, SSID y estado de conexion sin exponer password.

Funciones esperadas:

```cpp
class WifiManager {
public:
  void begin();
  bool connect(const char* ssid, const char* password, uint32_t timeoutMs);
  bool isConnected() const;
  void disconnect();
  int rssi() const;
  String currentSsid() const;
};
```

No debe:

- guardar credenciales,
- levantar portal AP,
- enviar eventos al backend.

### 5.3 `provisioning_manager`

Responsabilidad:

- Detectar si existen credenciales.
- Iniciar modo AP temporal si no existen credenciales.
- Pedir SSID, password y gateway URL al usuario.
- Guardar configuracion localmente.
- Permitir factory reset.

Tecnologias recomendadas:

- `Preferences` para credenciales y configuracion simple.
- `WebServer` para portal local MVP.
- `DNSServer` para captive portal basico.

Datos locales:

```text
wifi.ssid
wifi.password
gateway.base_url
device.id
provisioned_at
config.version
```

Reglas de seguridad:

- No imprimir password en Serial.
- No enviar password al backend.
- No guardar secretos en texto en repositorio.
- No exponer portal AP indefinidamente.
- No permitir reset remoto sin autenticacion.

### 5.4 `event_client`

Responsabilidad:

- Construir eventos JSON.
- Enviar eventos al backend.
- Enviar heartbeat.
- Aplicar headers de autenticacion.
- Reintentar con politica controlada.
- Preparar envio batch futuro.

Funciones esperadas:

```cpp
class EventClient {
public:
  void configure(const String& gatewayBaseUrl, const String& deviceId, const String& apiKey);
  bool sendHeartbeat(DeviceState state, int rssi);
  bool sendEvent(const char* eventType, const JsonDocument& payload);
  bool postJson(const String& path, const String& body);
};
```

No debe:

- leer sensores,
- controlar OLED,
- guardar credenciales,
- decidir estados de provisioning.

Contrato base:

```json
{
  "schemaVersion": "1.0",
  "deviceId": "esp32_01",
  "eventType": "device.heartbeat.received",
  "eventCategory": "SYSTEM_HEALTH",
  "source": {
    "sourceType": "HARDWARE_DEVICE",
    "sourceId": "esp32_01"
  },
  "payload": {},
  "metadata": {
    "firmwareVersion": "0.4.0",
    "transport": "HTTP"
  },
  "occurredAt": "device_time_or_backend_time"
}
```

### 5.5 `oled_manager`

Responsabilidad:

- Inicializar pantalla SSD1306.
- Mostrar estado del nodo.
- Mostrar errores compactos.
- Mostrar respuesta del backend si aplica.

Funciones esperadas:

```cpp
class OledManager {
public:
  bool begin();
  void showBoot();
  void showState(DeviceState state);
  void showMessage(const String& line1, const String& line2 = "");
  void showError(const String& message);
};
```

No debe:

- conocer password,
- llamar WiFi,
- llamar backend.

---

## 6. Estados requeridos

Estados principales:

| Estado | Significado | Entrada | Salida |
| --- | --- | --- | --- |
| `BOOT` | Nodo inicia hardware y configuracion minima. | `setup()` | `WIFI_CONFIG` o `WIFI_CONNECTING` |
| `WIFI_CONFIG` | Nodo levanta portal local para configurar red. | No hay credenciales o reset | `WIFI_CONNECTING` |
| `WIFI_CONNECTING` | Nodo intenta conectarse a red guardada. | Credenciales disponibles | `ONLINE` u `OFFLINE_RETRY` |
| `ONLINE` | Nodo conectado y backend disponible o parcialmente disponible. | WiFi conectado | `OFFLINE_RETRY` |
| `OFFLINE_RETRY` | Nodo perdio conexion o backend no responde. | Fallo WiFi/backend | `WIFI_CONNECTING` o `WIFI_CONFIG` |
| `FACTORY_RESET` | Nodo borra configuracion local. | Boton largo o comando local seguro | `BOOT` |

Diagrama:

```text
BOOT
  -> credenciales no existen -> WIFI_CONFIG
  -> credenciales existen    -> WIFI_CONNECTING

WIFI_CONFIG
  -> usuario guarda config   -> WIFI_CONNECTING

WIFI_CONNECTING
  -> WiFi OK                 -> ONLINE
  -> WiFi FAIL               -> OFFLINE_RETRY

ONLINE
  -> WiFi perdido            -> OFFLINE_RETRY
  -> reset solicitado        -> FACTORY_RESET

OFFLINE_RETRY
  -> retry OK                -> ONLINE
  -> retries agotados        -> WIFI_CONFIG

FACTORY_RESET
  -> borra config            -> BOOT
```

Estados actuales como `RECORDING`, `SENDING`, `WAITING_AI`, `SHOWING_RESPONSE` y `ERROR_STATE` deben separarse en otro dominio:

```text
InteractionState
  IDLE
  RECORDING
  SENDING_AUDIO
  WAITING_RESPONSE
  SHOWING_RESPONSE
  ERROR
```

No deben mezclarse con conectividad.

---

## 7. Plan de migracion por fases

### Fase 0 - No destructiva

Objetivo:

- Mantener firmware actual funcionando.
- Crear rama o respaldo antes de tocar firmware.
- Confirmar compilacion actual con PlatformIO.

Entregables:

- Log de `pio run`.
- Log de `pio test` si existe.
- Inventario de dependencias.

### Fase 0.1 - Mapeo del firmware actual

Objetivo:

- Mapear cada funcion actual de `main.cpp` a su modulo destino antes de mover codigo.

Mapeo recomendado:

| Funcion / bloque actual | Modulo destino |
| --- | --- |
| `initDisplay`, `showText`, mensajes OLED | `oled_manager` |
| `DeviceState`, `stateName`, `nodeStatusName` | `device_state` |
| `connectWiFi`, RSSI, estado WiFi | `wifi_manager` |
| `sendHeartbeat`, `postJson`, `addAuthHeaders` | `event_client` |
| credenciales, AP temporal, reset configuracion | `provisioning_manager` |
| pines | `include/device_pins.h` |
| version firmware, schema, device id | `include/build_info.h` |
| timeouts e intervalos | `include/app_config.h` |
| `setup`, `loop`, coordinacion | `src/app.cpp` |
| audio I2S y WAV | modulo futuro `audio_manager` o fase posterior |

### Fase 1 - Estado y configuracion

Objetivo:

- Extraer `DeviceState`.
- Crear `device_state`.
- Crear `app_config.h`, `device_pins.h`, `build_info.h`.
- Eliminar enums duplicados.

Validacion:

- Firmware compila.
- Estados se muestran igual que antes.

### Fase 2 - OLED

Objetivo:

- Extraer inicializacion y mensajes de OLED.
- Crear `oled_manager`.

Validacion:

- OLED muestra boot, WiFi, online y error.

### Fase 3 - WiFi

Objetivo:

- Extraer conexion WiFi.
- Crear `wifi_manager`.
- No implementar provisioning todavia.

Validacion:

- Nodo conecta con credenciales actuales.
- No imprime password.

### Fase 4 - Event Client

Objetivo:

- Extraer HTTP/JSON.
- Crear `event_client`.
- Mantener endpoints actuales.

Validacion:

- Heartbeat funciona.
- Evento/audio existente no se rompe.

### Fase 5 - Provisioning

Objetivo:

- Crear `provisioning_manager`.
- Guardar SSID/password/gateway URL con `Preferences`.
- AP temporal para configuracion.
- Boton largo para factory reset.

Validacion:

- Nodo sin credenciales entra en `WIFI_CONFIG`.
- Usuario configura red.
- Nodo reinicia o conecta sin recompilar.
- Si falla conexion, vuelve a retry/config segun politica.

### Fase 6 - Tests

Objetivo:

- Agregar tests PlatformIO para logica pura.

Tests iniciales:

- `DeviceState` toString.
- Transiciones validas.
- Event JSON builder.
- Validacion de config vacia.

---

## 8. Criterios de aceptacion

La migracion se considera correcta cuando:

- `main.cpp` solo inicializa y orquesta.
- WiFi, provisioning, estado, eventos y OLED estan separados.
- No hay credenciales hardcodeadas obligatorias.
- El nodo puede reconectarse sin recompilar.
- El backend no fue modificado.
- Los endpoints actuales siguen siendo compatibles.
- El firmware compila con PlatformIO.
- Hay tests unitarios para logica no dependiente de hardware.
- La estructura permite agregar MQTT sin reescribir todo.

---

## 9. Recomendacion tecnica

No iniciar por provisioning.

Orden correcto:

```text
1. Normalizar estados.
2. Extraer configuracion y pines.
3. Extraer OLED.
4. Extraer WiFi.
5. Extraer EventClient.
6. Implementar provisioning.
7. Agregar tests.
```

Razon:

Provisioning toca WiFi, estado, almacenamiento local, UI y seguridad. Si se implementa antes de modularizar, aumentaria el desorden del `main.cpp`.

---

## 10. Siguiente paso recomendado

Ejecutar una fase de verificacion no destructiva:

```text
cd esp32/firmware
pio run
```

Despues, iniciar Fase 1 con cambios pequenos:

- crear `include/device_state.h`,
- crear `lib/device_state`,
- reemplazar enums duplicados,
- mantener comportamiento observable.

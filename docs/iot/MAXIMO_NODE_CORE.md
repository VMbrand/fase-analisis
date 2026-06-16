# Maximo Node Core

Fecha de referencia: 4 de junio de 2026.

Rol: Arquitecto de sistemas embebidos.

Objetivo: definir el nucleo modular de **Maximo Node V1**, firmware profesional para ESP32 dentro de Cognitaria / Maximo Core.

Restriccion: este documento no implementa cambios. Define responsabilidades, interfaces y flujo completo.

---

## 1. Principio de diseno

Maximo Node Core debe separar conectividad, configuracion, estado, salud y comunicacion con backend.

Regla central:

```text
El ESP32 no decide negocio.
El ESP32 sensa, reporta estado, envia eventos JSON y ejecuta acciones permitidas.
El backend valida, persiste, audita y coordina IA/automatizacion.
```

El firmware no debe llamar proveedores IA directamente.

---

## 2. Modulos Core

```text
Maximo Node Core
  -> config_manager
  -> device_state
  -> wifi_manager
  -> event_client
  -> health_monitor
```

Relacion:

```text
App
  -> ConfigManager
  -> DeviceStateMachine
  -> WifiManager
  -> EventClient
  -> HealthMonitor
```

`App` orquesta. Los modulos no deben acoplarse entre si de forma circular.

---

## 3. Estructura recomendada

```text
esp32/
  firmware/
    include/
      app_config.h
      build_info.h
      device_pins.h
      event_contract.h
    src/
      main.cpp
      app.h
      app.cpp
    lib/
      config_manager/
        src/
          config_manager.h
          config_manager.cpp
      device_state/
        src/
          device_state.h
          device_state.cpp
      wifi_manager/
        src/
          wifi_manager.h
          wifi_manager.cpp
      event_client/
        src/
          event_client.h
          event_client.cpp
      health_monitor/
        src/
          health_monitor.h
          health_monitor.cpp
```

---

## 4. `device_state`

### Responsabilidad

Mantener el estado principal del nodo y controlar transiciones validas.

Estados principales:

```cpp
enum class DeviceState {
  BOOT,
  WIFI_CONFIG,
  WIFI_CONNECTING,
  ONLINE,
  OFFLINE_RETRY,
  FACTORY_RESET
};
```

### No debe hacer

- No conectar WiFi.
- No leer sensores.
- No enviar HTTP.
- No guardar configuracion.
- No escribir OLED directamente.

### Interfaz propuesta

```cpp
enum class DeviceState {
  BOOT,
  WIFI_CONFIG,
  WIFI_CONNECTING,
  ONLINE,
  OFFLINE_RETRY,
  FACTORY_RESET
};

enum class StateChangeReason {
  STARTUP,
  CONFIG_MISSING,
  CONFIG_LOADED,
  WIFI_CONNECTED,
  WIFI_FAILED,
  BACKEND_UNAVAILABLE,
  RETRY_EXHAUSTED,
  FACTORY_RESET_REQUESTED,
  FACTORY_RESET_COMPLETED
};

class DeviceStateMachine {
public:
  void begin();
  DeviceState current() const;
  DeviceState previous() const;
  bool transitionTo(DeviceState next, StateChangeReason reason);
  const char* currentName() const;
  const char* previousName() const;
  uint32_t enteredAtMs() const;
};

const char* toString(DeviceState state);
const char* toString(StateChangeReason reason);
```

### Reglas de transicion

| Desde | Hacia permitido |
| --- | --- |
| `BOOT` | `WIFI_CONFIG`, `WIFI_CONNECTING`, `FACTORY_RESET` |
| `WIFI_CONFIG` | `WIFI_CONNECTING`, `FACTORY_RESET` |
| `WIFI_CONNECTING` | `ONLINE`, `OFFLINE_RETRY`, `WIFI_CONFIG` |
| `ONLINE` | `OFFLINE_RETRY`, `FACTORY_RESET` |
| `OFFLINE_RETRY` | `WIFI_CONNECTING`, `WIFI_CONFIG`, `FACTORY_RESET` |
| `FACTORY_RESET` | `BOOT` |

### Eventos derivados

El modulo puede exponer cambios de estado para que `App` los envie mediante `event_client`:

- `device.booted`
- `device.status.changed`
- `device.wifi_config.started`
- `device.wifi.connected`
- `device.wifi.failed`
- `device.factory_reset.completed`

---

## 5. `config_manager`

### Responsabilidad

Gestionar configuracion persistente del nodo.

Datos:

- `deviceId`
- `gatewayBaseUrl`
- `wifiSsid`
- `wifiPassword`
- `apiKey`
- `configVersion`
- `provisionedAt`
- flags operativos

### Tecnologia recomendada

Para Maximo Node V1:

- `Preferences` para configuracion simple y credenciales.
- No usar archivos para secretos en esta fase.
- No guardar credenciales en repositorio.

### No debe hacer

- No levantar portal AP.
- No conectar WiFi.
- No llamar backend.
- No validar negocio.

### Interfaz propuesta

```cpp
struct NodeConfig {
  String deviceId;
  String gatewayBaseUrl;
  String wifiSsid;
  String wifiPassword;
  String apiKey;
  String configVersion;
  bool provisioned;
};

class ConfigManager {
public:
  bool begin();
  bool load(NodeConfig& outConfig);
  bool save(const NodeConfig& config);
  bool clear();

  bool isProvisioned() const;
  bool hasWifiCredentials() const;
  bool hasGatewayConfig() const;

  String deviceId() const;
  String gatewayBaseUrl() const;
  String apiKey() const;

  void printSafeSummary(Stream& out) const;
};
```

### Seguridad minima

- `printSafeSummary` nunca imprime password ni API key.
- `clear` borra credenciales y reinicia estado de provisionamiento.
- `save` valida que `gatewayBaseUrl` no este vacio.
- `load` debe aplicar valores default solo si son seguros.

---

## 6. `wifi_manager`

### Responsabilidad

Gestionar conexion WiFi usando credenciales entregadas por `config_manager`.

### No debe hacer

- No guardar password.
- No conocer API key.
- No enviar eventos.
- No levantar portal de provisioning.

### Interfaz propuesta

```cpp
enum class WifiStatus {
  DISCONNECTED,
  CONNECTING,
  CONNECTED,
  FAILED
};

struct WifiConnectionInfo {
  WifiStatus status;
  String ssid;
  IPAddress localIp;
  int32_t rssi;
  uint32_t connectedAtMs;
  uint32_t lastAttemptAtMs;
  uint8_t failedAttempts;
};

class WifiManager {
public:
  void begin();
  bool connect(const String& ssid, const String& password, uint32_t timeoutMs);
  void disconnect();
  void loop();

  bool isConnected() const;
  WifiStatus status() const;
  WifiConnectionInfo info() const;
  int32_t rssi() const;
};
```

### Politica de reintentos

Valores recomendados:

```text
connect timeout: 15s
retry delay inicial: 5s
retry delay maximo: 60s
failed attempts before WIFI_CONFIG: 5
```

La decision de pasar a `WIFI_CONFIG` la toma `App` usando estado de `wifi_manager`.

---

## 7. `event_client`

### Responsabilidad

Enviar eventos JSON y heartbeat al backend local / gateway.

### No debe hacer

- No decidir estados.
- No guardar credenciales.
- No leer sensores directamente.
- No llamar IA externa.
- No implementar logica de automatizacion.

### Interfaz propuesta

```cpp
enum class EventSendResult {
  OK,
  WIFI_NOT_CONNECTED,
  HTTP_ERROR,
  BACKEND_UNAVAILABLE,
  INVALID_CONFIG,
  TIMEOUT
};

struct EventClientConfig {
  String gatewayBaseUrl;
  String deviceId;
  String apiKey;
  String firmwareVersion;
  String schemaVersion;
};

struct EventEnvelope {
  String eventType;
  String eventCategory;
  JsonDocument* payload;
  JsonDocument* metadata;
};

class EventClient {
public:
  bool begin(const EventClientConfig& config);

  EventSendResult sendHeartbeat(
    DeviceState state,
    const WifiConnectionInfo& wifiInfo,
    const HealthSnapshot& health
  );

  EventSendResult sendEvent(
    const String& eventType,
    const String& eventCategory,
    JsonDocument& payload,
    JsonDocument& metadata
  );

  EventSendResult checkBackendHealth();

private:
  void addAuthHeaders(HTTPClient& http);
};
```

### Contrato JSON base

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
  }
}
```

### Endpoints actuales a conservar

```text
POST /api/v1/bridge/esp32/heartbeat
POST /api/v1/bridge/esp32/events
POST /api/v1/bridge/esp32/audio
GET  /actuator/health
```

Para V1 Core, audio no pertenece al Core; se conserva como integracion futura mediante modulo `audio_manager`.

---

## 8. `health_monitor`

### Responsabilidad

Medir salud local del nodo y entregar snapshots para heartbeat, diagnostico y soporte.

### Datos monitoreados

- uptime,
- free heap,
- minimum free heap,
- WiFi RSSI,
- estado actual,
- intentos fallidos WiFi,
- latencia backend,
- ultimo heartbeat exitoso,
- ultimo error HTTP,
- contador de eventos enviados,
- contador de eventos fallidos.

### No debe hacer

- No enviar heartbeat.
- No conectar WiFi.
- No guardar configuracion.
- No decidir automatizaciones.

### Interfaz propuesta

```cpp
struct HealthSnapshot {
  uint32_t uptimeMs;
  uint32_t freeHeap;
  uint32_t minFreeHeap;
  int32_t wifiRssi;
  uint32_t lastHeartbeatAtMs;
  uint32_t lastBackendLatencyMs;
  uint32_t eventsSent;
  uint32_t eventsFailed;
  uint32_t wifiReconnects;
  String lastErrorCode;
};

class HealthMonitor {
public:
  void begin();
  void loop();

  void recordHeartbeatSuccess(uint32_t latencyMs);
  void recordHeartbeatFailure(const String& errorCode);
  void recordEventSent();
  void recordEventFailed(const String& errorCode);
  void recordWifiReconnect();

  HealthSnapshot snapshot(DeviceState state, const WifiConnectionInfo& wifiInfo) const;
};
```

### Uso

`App` obtiene `HealthSnapshot` y lo entrega a `EventClient::sendHeartbeat`.

---

## 9. Flujo completo

### 9.1 Arranque

```text
setup()
  -> App.begin()
    -> DeviceStateMachine.begin()
    -> ConfigManager.begin()
    -> HealthMonitor.begin()
    -> ConfigManager.load()
    -> si config no existe:
         state = WIFI_CONFIG
       si config existe:
         state = WIFI_CONNECTING
```

### 9.2 Configuracion disponible

```text
WIFI_CONNECTING
  -> WifiManager.connect(config.ssid, config.password)
  -> si conecta:
       state = ONLINE
       EventClient.begin(config)
       EventClient.checkBackendHealth()
       EventClient.sendHeartbeat()
  -> si falla:
       state = OFFLINE_RETRY
```

### 9.3 Sin configuracion

```text
WIFI_CONFIG
  -> App no debe bloquear indefinidamente
  -> Provisioning futuro capturara SSID/password/gateway
  -> ConfigManager.save()
  -> state = WIFI_CONNECTING
```

Nota: `provisioning_manager` queda fuera de Maximo Node Core solicitado en este documento, pero debe consumir `ConfigManager`.

### 9.4 Operacion online

```text
ONLINE
  -> App.loop()
    -> WifiManager.loop()
    -> HealthMonitor.loop()
    -> cada HEARTBEAT_INTERVAL_MS:
         snapshot = HealthMonitor.snapshot(...)
         result = EventClient.sendHeartbeat(...)
         si OK:
           HealthMonitor.recordHeartbeatSuccess(...)
         si falla:
           HealthMonitor.recordHeartbeatFailure(...)
    -> si WiFi se pierde:
         state = OFFLINE_RETRY
```

### 9.5 Envio de evento

```text
Sensor / boton / sistema produce senal
  -> App construye payload
  -> EventClient.sendEvent(eventType, category, payload, metadata)
  -> si OK:
       HealthMonitor.recordEventSent()
  -> si falla:
       HealthMonitor.recordEventFailed()
       App decide retry o cola futura
```

### 9.6 Retry offline

```text
OFFLINE_RETRY
  -> WifiManager.connect(...)
  -> si conecta:
       HealthMonitor.recordWifiReconnect()
       state = ONLINE
  -> si supera intentos:
       state = WIFI_CONFIG
```

### 9.7 Factory reset

```text
FACTORY_RESET
  -> ConfigManager.clear()
  -> WifiManager.disconnect()
  -> state = BOOT
```

---

## 10. Dependencias permitidas

| Modulo | Puede depender de | No debe depender de |
| --- | --- | --- |
| `device_state` | Arduino basico o nada | WiFi, HTTPClient, Preferences |
| `config_manager` | Preferences, Arduino String | WiFi, HTTPClient |
| `wifi_manager` | WiFi | Preferences, HTTPClient |
| `event_client` | HTTPClient, ArduinoJson | Preferences, OLED |
| `health_monitor` | ESP heap APIs, millis | HTTPClient, Preferences |
| `app` | todos los modulos | implementacion interna no publica |

---

## 11. Invariantes

- El password WiFi nunca se imprime.
- El API key nunca se imprime.
- El ESP32 nunca llama proveedores IA.
- `device_state` es la unica fuente del estado principal.
- `config_manager` es la unica fuente de configuracion persistente.
- `event_client` es la unica salida HTTP de eventos core.
- `health_monitor` no envia datos; solo mide.
- `App` decide transiciones y coordina modulos.

---

## 12. Eventos Core recomendados

| Evento | Categoria | Cuando se emite |
| --- | --- | --- |
| `device.booted` | `LIFECYCLE` | Arranque completo. |
| `device.status.changed` | `STATE_CHANGE` | Cambio de estado principal. |
| `device.heartbeat.received` | `SYSTEM_HEALTH` | Heartbeat periodico. |
| `device.wifi.connected` | `LIFECYCLE` | Conexion WiFi exitosa. |
| `device.wifi.failed` | `FAILURE` | Conexion fallida. |
| `device.factory_reset.completed` | `LIFECYCLE` | Configuracion borrada. |
| `system.backend.health_checked` | `SYSTEM_HEALTH` | Resultado de health check gateway. |

---

## 13. Criterios de aceptacion

Maximo Node Core estara bien disenado si:

- Cada modulo tiene una responsabilidad clara.
- No hay ciclos de dependencia.
- `main.cpp` queda reducido a `setup()` y `loop()`.
- Las credenciales viven solo en `config_manager`.
- WiFi vive solo en `wifi_manager`.
- HTTP/eventos viven solo en `event_client`.
- El estado vive solo en `device_state`.
- Las metricas viven solo en `health_monitor`.
- El flujo de arranque permite provisioning futuro.
- El backend actual no requiere cambios.

---

## 14. Siguiente paso recomendado

Implementar primero:

```text
device_state
config_manager
health_monitor
```

Despues:

```text
wifi_manager
event_client
```

Razon:

Estado, configuracion y salud son logica base. Si se estabilizan primero, WiFi y HTTP se integran con menos riesgo.


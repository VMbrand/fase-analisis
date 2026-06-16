# Plan ESP32 provisioning WiFi - Maximo Node

Fecha de referencia: 2 de junio de 2026.

Este documento disena la siguiente fase del firmware ESP32. No implementa audio ni IA. El objetivo es independizar Maximo Node de configuraciones manuales en codigo y permitir instalacion en campo con un flujo local, seguro y repetible.

## Objetivo

El ESP32 debe arrancar sin credenciales WiFi pregrabadas, abrir un modo de configuracion temporal, recibir SSID y contrasena desde el usuario, guardar credenciales de forma persistente y conectarse automaticamente en reinicios futuros. Si la conexion falla, vuelve a modo configuracion.

El dispositivo nunca debe enviar credenciales WiFi al backend ni imprimir contrasenas en logs.

## Estados del firmware

| Estado | Descripcion | Entrada | Salida |
| --- | --- | --- | --- |
| `BOOT` | Inicializa memoria, GPIO, sensores, LED y configuracion. | Encendido o reinicio. | Credenciales validas -> `WIFI_CONNECTING`; sin credenciales -> `WIFI_CONFIG`. |
| `WIFI_CONFIG` | Crea AP temporal y servidor local de configuracion. | No hay credenciales o fallo repetido. | Credenciales guardadas -> `WIFI_CONNECTING`; timeout -> seguir en config o reiniciar. |
| `WIFI_CONNECTING` | Intenta conectar a la red guardada. | Credenciales disponibles. | Conexion exitosa -> `ONLINE`; fallo -> `OFFLINE_RETRY`. |
| `ONLINE` | Envia heartbeat y eventos JSON al backend. | WiFi conectado y backend alcanzable. | Perdida de red -> `OFFLINE_RETRY`; reset controlado -> `FACTORY_RESET`. |
| `OFFLINE_RETRY` | Reintenta conexion con backoff. | WiFi o backend caido. | Reconecta -> `ONLINE`; supera limite -> `WIFI_CONFIG`. |
| `FACTORY_RESET` | Borra credenciales y configuracion local permitida. | Boton fisico largo o endpoint local protegido. | Limpieza completa -> `WIFI_CONFIG`. |

## Flujo de instalacion

1. Tecnico energiza Maximo Node.
2. Firmware entra en `BOOT`.
3. Si no hay credenciales, entra en `WIFI_CONFIG`.
4. ESP32 crea un AP temporal, por ejemplo `MAXIMO-NODE-esp32_01`.
5. Usuario se conecta desde celular o portatil.
6. Usuario abre una pagina local, por ejemplo `http://192.168.4.1`.
7. Usuario ingresa SSID, contrasena y URL del backend local.
8. ESP32 valida que los campos existan, guarda credenciales y no las imprime.
9. ESP32 cambia a `WIFI_CONNECTING`.
10. Si conecta, envia evento `device.provisioned` y luego `device.heartbeat`.
11. Si falla, reintenta con backoff y vuelve a `WIFI_CONFIG` si supera el limite.

## Datos guardados localmente

Guardar en NVS/Preferences:

| Dato | Sensible | Notas |
| --- | --- | --- |
| `deviceId` | No | Identidad estable del dispositivo. |
| `wifiSsid` | Medio | No imprimir completo en logs. |
| `wifiPassword` | Si | No imprimir, no enviar al backend. |
| `backendBaseUrl` | Medio | URL del servidor local. |
| `firmwareVersion` | No | Para auditoria. |
| `provisionedAt` | No | Fecha/hora si esta disponible. |
| `lastConnectionStatus` | No | Diagnostico local. |
| `failedConnectionCount` | No | Control de retorno a configuracion. |

No guardar:

- API keys de proveedores IA.
- Tokens de OpenAI, Gemini, Ollama u otros.
- Datos clinicos o comerciales del cliente.
- Credenciales enviadas por serial logs.

## Eventos JSON al backend

Todos los eventos deben conservar el formato de `context/event_schema.md`. Ejemplos:

### `device.booted`

```json
{
  "deviceId": "esp32_01",
  "eventType": "device.booted",
  "source": "hardware",
  "payload": {
    "firmwareVersion": "0.3.0",
    "bootReason": "power_on",
    "hasWifiCredentials": false
  },
  "metadata": {
    "transport": "http"
  }
}
```

### `device.wifi_config_started`

```json
{
  "deviceId": "esp32_01",
  "eventType": "device.wifi_config_started",
  "source": "hardware",
  "payload": {
    "apName": "MAXIMO-NODE-esp32_01",
    "reason": "missing_credentials"
  },
  "metadata": {
    "transport": "local_ap"
  }
}
```

### `device.provisioned`

```json
{
  "deviceId": "esp32_01",
  "eventType": "device.provisioned",
  "source": "hardware",
  "payload": {
    "backendConfigured": true,
    "wifiSsidHash": "sha256-prefix-or-hash",
    "provisioningMethod": "local_ap"
  },
  "metadata": {
    "transport": "http"
  }
}
```

### `device.connection_failed`

```json
{
  "deviceId": "esp32_01",
  "eventType": "device.connection_failed",
  "source": "hardware",
  "payload": {
    "failureType": "wifi",
    "attempt": 3,
    "willReturnToConfigMode": false
  },
  "metadata": {
    "transport": "http"
  }
}
```

## Seguridad minima

- No imprimir contrasena WiFi en Serial.
- No enviar SSID completo si no es necesario; preferir hash o version truncada.
- No enviar credenciales al backend.
- El AP temporal debe tener tiempo limite.
- El portal local debe aceptar configuracion solo mientras el estado sea `WIFI_CONFIG`.
- El endpoint de reset debe ser local y controlado.
- Factory reset preferido: boton fisico presionado por 8 a 10 segundos.
- El backend debe autenticar eventos por `deviceId` y token de dispositivo.
- El firmware no debe conectarse directo a OpenAI, Gemini, Ollama ni ningun proveedor IA.

## Endpoint local de configuracion

Solo disponible en modo AP:

| Metodo | Ruta | Uso |
| --- | --- | --- |
| `GET` | `/` | Formulario local. |
| `POST` | `/configure` | Recibe SSID, password y backend URL. |
| `GET` | `/status` | Devuelve estado actual sin secretos. |
| `POST` | `/reset` | Borra credenciales si se confirma localmente. |

Respuesta segura de `/status`:

```json
{
  "deviceId": "esp32_01",
  "state": "WIFI_CONFIG",
  "firmwareVersion": "0.3.0",
  "hasWifiCredentials": false,
  "backendConfigured": false,
  "failedConnectionCount": 0
}
```

## Reglas de fallback

| Condicion | Accion |
| --- | --- |
| No hay credenciales | Entrar a `WIFI_CONFIG`. |
| WiFi falla 5 veces | Entrar a `OFFLINE_RETRY` con backoff. |
| WiFi falla por mas de 3 ciclos largos | Volver a `WIFI_CONFIG`. |
| Backend no responde pero WiFi funciona | Mantener `ONLINE` degradado y enviar cuando vuelva. |
| Boton fisico largo | `FACTORY_RESET`. |

## Ruta de implementacion sugerida

1. Extraer configuracion WiFi hardcoded del firmware.
2. Crear modulo local `ProvisioningManager`.
3. Usar `Preferences` para persistencia.
4. Agregar maquina de estados.
5. Agregar AP temporal y formulario local.
6. Agregar eventos JSON de boot, configuracion, conexion y fallo.
7. Agregar factory reset por boton largo.
8. Probar sin hardware adicional, solo ESP32 y Serial.
9. Probar con backend local y dashboard.

## No alcance de esta fase

- Audio.
- STT.
- IA en firmware.
- MQTT.
- WebSocket.
- Agentes autonomos.
- Provisioning cloud.

Estas capacidades quedan para fases posteriores cuando el provisioning basico sea estable.


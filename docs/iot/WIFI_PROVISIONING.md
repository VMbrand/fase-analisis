# Maximo Node WiFi Provisioning

Version: 1.0  
Device: Maximo Node / ESP32  
Fecha: 2026-06-04  
Estado: Diseno para implementacion firmware

## 1. Objetivo

Permitir que cualquier cliente configure la red WiFi de Maximo Node sin tocar codigo, recompilar firmware ni editar secretos.

El dispositivo debe poder:

- Arrancar sin credenciales WiFi.
- Abrir un portal local de configuracion.
- Recibir SSID, password y backend local/cloud.
- Guardar configuracion de forma persistente y segura.
- Reconectar automaticamente en reinicios.
- Recuperarse de errores sin soporte tecnico avanzado.
- Permitir factory reset fisico.

Regla central:

```text
El cliente configura WiFi desde una interfaz local.
El firmware nunca expone ni envia la contrasena WiFi al backend.
```

## 2. Estados

Estados oficiales:

```text
BOOT
WIFI_CONFIG
WIFI_CONNECTING
ONLINE
OFFLINE_RETRY
FACTORY_RESET
```

## 3. Maquina de estados

```text
BOOT
  |-- credenciales validas ----------------> WIFI_CONNECTING
  |-- sin credenciales --------------------> WIFI_CONFIG
  |-- reset solicitado --------------------> FACTORY_RESET

WIFI_CONFIG
  |-- configuracion recibida y valida -----> WIFI_CONNECTING
  |-- timeout sin configurar --------------> WIFI_CONFIG
  |-- boton reset largo -------------------> FACTORY_RESET

WIFI_CONNECTING
  |-- WiFi conectado + backend ok ---------> ONLINE
  |-- WiFi conectado + backend no responde -> ONLINE degradado
  |-- WiFi falla --------------------------> OFFLINE_RETRY

ONLINE
  |-- heartbeat exitoso -------------------> ONLINE
  |-- WiFi cae ----------------------------> OFFLINE_RETRY
  |-- backend cae -------------------------> ONLINE degradado
  |-- boton reset largo -------------------> FACTORY_RESET

OFFLINE_RETRY
  |-- reconecta ---------------------------> ONLINE
  |-- fallos exceden limite ---------------> WIFI_CONFIG
  |-- boton reset largo -------------------> FACTORY_RESET

FACTORY_RESET
  |-- borra configuracion -----------------> WIFI_CONFIG
```

## 4. Descripcion de estados

| Estado | Responsabilidad | Entrada | Salida |
|---|---|---|---|
| `BOOT` | Inicializa GPIO, NVS/Preferences, LED, boton, sensores y configuracion. | Encendido, reinicio, watchdog. | `WIFI_CONNECTING`, `WIFI_CONFIG` o `FACTORY_RESET`. |
| `WIFI_CONFIG` | Crea AP temporal y portal local. | Sin credenciales o fallos repetidos. | Credenciales validas -> `WIFI_CONNECTING`. |
| `WIFI_CONNECTING` | Intenta conectar a WiFi guardado y validar backend. | Configuracion disponible. | Exito -> `ONLINE`; fallo -> `OFFLINE_RETRY`. |
| `ONLINE` | Envia heartbeat/eventos y opera normalmente. | WiFi conectado. | Perdida -> `OFFLINE_RETRY`; reset -> `FACTORY_RESET`. |
| `OFFLINE_RETRY` | Reintenta conexion con backoff. | WiFi/backend no disponible. | Reconecta -> `ONLINE`; limite excedido -> `WIFI_CONFIG`. |
| `FACTORY_RESET` | Borra credenciales y configuracion local permitida. | Boton largo o accion local confirmada. | Limpieza -> `WIFI_CONFIG`. |

## 5. Flujo completo de provisioning

### 5.1 Primer arranque

1. Cliente energiza Maximo Node.
2. Firmware entra en `BOOT`.
3. Firmware revisa NVS/Preferences.
4. Si no hay credenciales WiFi, entra a `WIFI_CONFIG`.
5. Maximo Node crea AP local:

```text
MAXIMO-NODE-<deviceId>
```

Ejemplo:

```text
MAXIMO-NODE-esp32_01
```

6. LED indica modo configuracion.
7. Cliente se conecta desde celular o portatil al AP.
8. Cliente abre:

```text
http://192.168.4.1
```

9. Portal muestra formulario.
10. Cliente ingresa:
    - SSID.
    - Password WiFi.
    - Backend URL.
    - Alias opcional del dispositivo.
11. Firmware valida campos.
12. Firmware guarda credenciales.
13. Firmware cambia a `WIFI_CONNECTING`.
14. Si conecta, cambia a `ONLINE`.
15. Envia `device.provisioned`.
16. Envia `device.heartbeat`.

### 5.2 Reinicio normal

1. Firmware entra a `BOOT`.
2. Encuentra credenciales guardadas.
3. Entra a `WIFI_CONNECTING`.
4. Conecta al WiFi.
5. Valida backend.
6. Entra a `ONLINE`.

### 5.3 Error de conexion

1. Firmware intenta conectar.
2. Si falla, entra a `OFFLINE_RETRY`.
3. Aplica backoff.
4. Reintenta.
5. Si supera el limite, vuelve a `WIFI_CONFIG`.
6. Cliente puede reconfigurar WiFi.

### 5.4 Factory reset

1. Cliente mantiene boton fisico presionado 8-10 segundos.
2. Firmware entra a `FACTORY_RESET`.
3. Borra:
   - SSID.
   - Password.
   - Backend URL.
   - estado de conexion.
   - contadores de fallo.
4. Conserva, si aplica:
   - `deviceId` de fabrica.
   - `firmwareVersion`.
5. Entra a `WIFI_CONFIG`.

## 6. UX del usuario

## 6.1 Indicadores fisicos

LED recomendado:

| Estado | LED |
|---|---|
| `BOOT` | Blanco o azul rapido por 1-2 segundos |
| `WIFI_CONFIG` | Azul parpadeo lento |
| `WIFI_CONNECTING` | Azul parpadeo rapido |
| `ONLINE` | Verde fijo o pulso lento |
| `OFFLINE_RETRY` | Amarillo/naranja parpadeo |
| `FACTORY_RESET` | Rojo rapido, luego azul lento |

Si solo hay un LED:

| Estado | Patron |
|---|---|
| `WIFI_CONFIG` | 1 parpadeo por segundo |
| `WIFI_CONNECTING` | 3 parpadeos por segundo |
| `ONLINE` | encendido fijo |
| `OFFLINE_RETRY` | doble parpadeo |
| `FACTORY_RESET` | parpadeo rapido 5 segundos |

## 6.2 Portal local

Pantalla inicial:

```text
Maximo Node Setup

Estado: WIFI_CONFIG
Dispositivo: esp32_01
Firmware: 0.3.0+

[SSID]
[Password]
[Backend URL]
[Guardar y conectar]
```

Textos recomendados:

- "Conectate a la red WiFi donde funcionara Maximo Node."
- "La contrasena se guarda solo dentro del dispositivo."
- "No compartimos tu contrasena WiFi con Cognitaria."
- "Si no conoces el backend URL, usa el valor sugerido por tu tecnico."

Backend URL sugerida para entorno local:

```text
http://192.168.137.1:8087
```

Backend URL sugerida para red local normal:

```text
http://<ip-servidor>:8087
```

## 6.3 Pantalla de resultado

Conexion exitosa:

```text
Maximo Node conectado.

Red: MiWiFi
Estado: ONLINE
Backend: alcanzable

Puedes cerrar esta pagina.
```

Error WiFi:

```text
No fue posible conectar a la red WiFi.

Revisa:
- Nombre de red.
- Contrasena.
- Cobertura.

Intenta nuevamente.
```

Error backend:

```text
WiFi conectado, pero el backend no responde.

El dispositivo seguira intentando.
Revisa que el servidor Cognitaria este encendido.
```

## 7. Endpoint local de configuracion

Estos endpoints solo existen en `WIFI_CONFIG`.

| Metodo | Ruta | Uso |
|---|---|---|
| `GET` | `/` | Renderiza formulario HTML. |
| `GET` | `/status` | Devuelve estado seguro sin secretos. |
| `POST` | `/configure` | Recibe SSID, password y backend URL. |
| `POST` | `/test` | Prueba conexion antes de guardar, opcional. |
| `POST` | `/reset` | Borra configuracion si se confirma localmente. |

## 8. Contrato `/configure`

Request:

```json
{
  "ssid": "MiWiFi",
  "password": "secret",
  "backendBaseUrl": "http://192.168.137.1:8087",
  "deviceAlias": "Sala principal"
}
```

Validaciones:

- `ssid` requerido.
- `password` requerido, salvo redes abiertas explicitamente permitidas.
- `backendBaseUrl` requerido.
- `backendBaseUrl` debe iniciar con `http://` o `https://`.
- Longitud maxima:
  - SSID: 32 bytes.
  - Password: 64 bytes.
  - URL: 160 caracteres.
- No aceptar strings vacios.
- No imprimir password.

Response:

```json
{
  "accepted": true,
  "nextState": "WIFI_CONNECTING",
  "message": "Configuracion recibida. Maximo Node intentara conectarse."
}
```

## 9. Contrato `/status`

Response:

```json
{
  "deviceId": "esp32_01",
  "state": "WIFI_CONFIG",
  "firmwareVersion": "0.3.0",
  "hasWifiCredentials": false,
  "backendConfigured": false,
  "failedConnectionCount": 0,
  "apName": "MAXIMO-NODE-esp32_01"
}
```

No incluir:

- Password.
- Token del dispositivo.
- API keys.
- Datos de cliente.

## 10. Almacenamiento seguro

## 10.1 Donde guardar

Usar NVS/Preferences del ESP32.

Namespaces sugeridos:

```text
maximo_node
wifi
backend
runtime
```

## 10.2 Datos permitidos

| Dato | Namespace | Sensible | Regla |
|---|---|---|---|
| `deviceId` | `maximo_node` | No | Puede conservarse tras factory reset si es identidad de fabrica. |
| `deviceAlias` | `maximo_node` | Bajo | No debe contener datos sensibles. |
| `wifiSsid` | `wifi` | Medio | No imprimir completo. |
| `wifiPassword` | `wifi` | Si | No imprimir, no enviar, no exponer. |
| `backendBaseUrl` | `backend` | Medio | Validar formato. |
| `provisionedAt` | `runtime` | Bajo | Guardar si hay tiempo disponible. |
| `lastConnectionStatus` | `runtime` | Bajo | Diagnostico. |
| `failedConnectionCount` | `runtime` | Bajo | Recuperacion. |

## 10.3 Datos prohibidos

No guardar:

- API keys de OpenAI, Gemini, Ollama u otros proveedores IA.
- Passwords administrativos.
- Secretos del backend.
- Datos clinicos.
- Datos comerciales del cliente.
- Tokens de usuario.
- Payloads de audio.

## 10.4 Protecciones

- No imprimir password en Serial.
- No exponer password en `/status`.
- No enviar password al backend.
- Evitar guardar logs con credenciales.
- Borrar credenciales en `FACTORY_RESET`.
- Validar longitud antes de guardar.
- Si se habilita secure boot/flash encryption en el futuro, usarlo.

## 11. Backend y eventos

El provisioning debe informar estado al backend solo despues de tener red.

Endpoint actual recomendado:

```text
POST /api/v1/bridge/esp32/heartbeat
```

Endpoint futuro opcional:

```text
POST /api/v1/devices/{deviceId}/provisioning-events
```

## 11.1 Evento `device.booted`

```json
{
  "schemaVersion": "1.0",
  "firmwareVersion": "0.3.0",
  "deviceId": "esp32_01",
  "eventType": "device.booted",
  "source": "esp32",
  "payload": {
    "bootReason": "power_on",
    "hasWifiCredentials": false,
    "state": "BOOT"
  },
  "metadata": {
    "transport": "http"
  }
}
```

## 11.2 Evento `device.wifi_config_started`

```json
{
  "schemaVersion": "1.0",
  "firmwareVersion": "0.3.0",
  "deviceId": "esp32_01",
  "eventType": "device.wifi_config_started",
  "source": "esp32",
  "payload": {
    "reason": "missing_credentials",
    "apName": "MAXIMO-NODE-esp32_01"
  },
  "metadata": {
    "transport": "local_ap"
  }
}
```

Nota: este evento puede quedarse en cola local si aun no hay WiFi.

## 11.3 Evento `device.provisioned`

```json
{
  "schemaVersion": "1.0",
  "firmwareVersion": "0.3.0",
  "deviceId": "esp32_01",
  "eventType": "device.provisioned",
  "source": "esp32",
  "payload": {
    "backendConfigured": true,
    "wifiSsidHash": "sha256-prefix",
    "provisioningMethod": "local_ap"
  },
  "metadata": {
    "transport": "http"
  }
}
```

No enviar SSID completo si no es necesario. Preferir hash o version truncada.

## 11.4 Evento `device.connection_failed`

```json
{
  "schemaVersion": "1.0",
  "firmwareVersion": "0.3.0",
  "deviceId": "esp32_01",
  "eventType": "device.connection_failed",
  "source": "esp32",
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

## 12. Recuperacion de errores

## 12.1 Reglas de fallback

| Condicion | Estado destino | Accion |
|---|---|---|
| Sin credenciales | `WIFI_CONFIG` | Abrir AP local. |
| Credenciales invalidas | `OFFLINE_RETRY` | Reintentar con backoff. |
| 5 fallos WiFi consecutivos | `OFFLINE_RETRY` | Backoff largo. |
| 3 ciclos largos fallidos | `WIFI_CONFIG` | Volver a portal de configuracion. |
| WiFi conectado pero backend caido | `ONLINE` degradado | Mantener WiFi, reintentar heartbeat. |
| Backend URL invalida | `WIFI_CONFIG` | Pedir correccion. |
| Boton largo 8-10s | `FACTORY_RESET` | Borrar configuracion. |
| NVS corrupta | `FACTORY_RESET` | Borrar claves controladas y reiniciar config. |

## 12.2 Backoff sugerido

```text
Intento 1: 2 s
Intento 2: 5 s
Intento 3: 10 s
Intento 4: 20 s
Intento 5: 30 s
Ciclo largo: 60 s
```

Despues de 3 ciclos largos fallidos:

```text
OFFLINE_RETRY -> WIFI_CONFIG
```

## 12.3 Online degradado

Si WiFi funciona pero el backend no responde:

- Mantener estado interno como `ONLINE_DEGRADED` dentro de `ONLINE`.
- Seguir intentando heartbeat.
- No borrar credenciales.
- No volver automaticamente a `WIFI_CONFIG`.
- Encolar eventos si hay memoria disponible.
- Mostrar LED de advertencia si existe.

## 12.4 Errores de usuario

| Error | Respuesta UX |
|---|---|
| Password incorrecto | "No fue posible conectar. Revisa la contrasena." |
| SSID inexistente | "No encontramos esa red. Revisa el nombre." |
| Backend apagado | "WiFi conectado. Servidor Cognitaria no responde." |
| URL invalida | "La URL debe iniciar con http:// o https://." |
| Timeout | "Seguiremos intentando. Puedes reconfigurar si lo deseas." |

## 13. Seguridad del portal AP

### 13.1 AP temporal

Recomendaciones:

- Nombre: `MAXIMO-NODE-<deviceId>`.
- Activar solo en `WIFI_CONFIG`.
- Timeout recomendado: 15 minutos.
- Si no se configura, mantener portal activo o reiniciar segun producto.
- No permitir acciones de operacion normal desde el portal.

### 13.2 Password del AP

Opciones:

1. MVP simple:
   - AP abierto.
   - Solo para pruebas controladas.

2. Recomendado:
   - AP con password impreso en etiqueta o derivado de deviceId.
   - Ejemplo: `MAXIMO-123456`.

3. Enterprise:
   - Codigo QR con SSID/password del AP.
   - Claim code de dispositivo.

### 13.3 Reset

Factory reset preferido:

```text
Boton fisico presionado 8-10 segundos.
```

Endpoint `/reset` solo debe estar disponible:

- En `WIFI_CONFIG`.
- Desde red local AP.
- Con confirmacion explicita.

## 14. UX de soporte

Checklist para cliente:

1. Encender Maximo Node.
2. Esperar parpadeo azul lento.
3. Conectarse a `MAXIMO-NODE-...`.
4. Abrir `http://192.168.4.1`.
5. Ingresar WiFi y backend URL.
6. Esperar LED verde.

Checklist para tecnico:

1. Confirmar que el backend responde.
2. Confirmar SSID y password.
3. Confirmar cobertura WiFi.
4. Revisar LED.
5. Revisar `/status` local si esta en config.
6. Revisar `/api/v1/bridge/esp32/status` si esta online.
7. Si falla, factory reset.

## 15. Criterios de exito

El sistema de provisioning esta listo cuando:

- Un cliente configura WiFi sin editar firmware.
- El dispositivo reinicia y reconecta solo.
- El portal no muestra secretos.
- El Serial no imprime password.
- El backend recibe `device.provisioned`.
- El backend recibe heartbeat.
- Un password incorrecto permite reintento.
- Backend caido no borra credenciales.
- Factory reset vuelve a `WIFI_CONFIG`.

## 16. No alcance

No incluir en esta fase:

- Audio.
- STT/TTS.
- IA en firmware.
- MQTT.
- Provisioning cloud.
- App movil obligatoria.
- Agentes.
- Comandos remotos.
- Actualizacion OTA.

## 17. Ruta de implementacion

1. Crear `ProvisioningManager`.
2. Crear enum de estados.
3. Extraer WiFi hardcoded.
4. Agregar NVS/Preferences.
5. Agregar AP temporal.
6. Agregar servidor local.
7. Crear formulario HTML minimo.
8. Implementar `/configure`.
9. Implementar `/status`.
10. Implementar factory reset por boton largo.
11. Implementar backoff.
12. Emitir eventos de provisioning.
13. Probar sin credenciales.
14. Probar credenciales correctas.
15. Probar credenciales incorrectas.
16. Probar backend caido.
17. Probar reset.


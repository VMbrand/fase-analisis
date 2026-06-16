# Windows Hotspot Bridge

This is the recommended network mode for the local ESP32 MVP.

## Physical Network

```text
Internet casa LAN
  -> PC Windows por Ethernet/LAN
  -> Hotspot Windows 192.168.137.1
  -> ESP32 192.168.137.xxx
  -> AI Gateway http://192.168.137.1:8087
```

The ESP32 is not connected directly to the home router. It is connected to the WiFi emitted by the PC.

## Correct Gateway URL

Use this in firmware:

```cpp
const char* GATEWAY_BASE_URL = "http://192.168.137.1:8087";
```

Do not use the Ethernet/LAN IP if the ESP32 is on the Windows hotspot:

```text
Wrong for hotspot mode: http://192.168.20.77:8087
Correct for hotspot mode: http://192.168.137.1:8087
```

## Why `HTTP code: -1` Happens

`HTTP -1` usually means the ESP32 could not open a TCP connection to the backend.

Common causes:

- ESP32 is connected to Windows hotspot but firmware calls the PC Ethernet IP.
- Windows Firewall blocks inbound TCP `8087`.
- Docker is not exposing `0.0.0.0:8087`.
- `ai-gateway` is not running.
- ESP32 and PC are not in the same subnet.
- Windows hotspot IP changed or hotspot is disabled.

## Windows Commands

Show IP addresses:

```powershell
ipconfig
```

Look for the hotspot adapter. Common names:

```text
Adaptador de LAN inalambrica Conexion de area local* ...
Mobile Hotspot
Wi-Fi Direct Virtual Adapter
```

Expected hotspot IP:

```text
IPv4 Address . . . . . . . . . . : 192.168.137.1
```

Test gateway locally:

```powershell
curl.exe http://localhost:8087/actuator/health
```

Test gateway through hotspot IP from the PC:

```powershell
curl.exe http://192.168.137.1:8087/actuator/health
```

Test ESP32 bridge status:

```powershell
curl.exe http://192.168.137.1:8087/api/v1/bridge/esp32/status
```

Check Docker port exposure:

```powershell
docker ps --filter "name=ai-gateway"
```

Expected ports:

```text
0.0.0.0:8087->8087/tcp
```

Open Windows Firewall:

```powershell
New-NetFirewallRule `
  -DisplayName "JARVIS AI Gateway 8087" `
  -Direction Inbound `
  -Action Allow `
  -Protocol TCP `
  -LocalPort 8087 `
  -Profile Any
```

## Firmware Checklist

```cpp
const char* WIFI_SSID = "NOMBRE_DE_LA_ZONA_WIFI_DE_LA_PC";
const char* WIFI_PASSWORD = "CLAVE_DE_LA_ZONA_WIFI";
const char* GATEWAY_BASE_URL = "http://192.168.137.1:8087";
const char* DEVICE_ID = "esp32_01";
const char* ESP32_API_KEY = "local_dev_esp32_key_change_me";
```

Serial Monitor should show:

```text
Connected SSID: ...
ESP32 IP: 192.168.137.xxx
Gateway base URL: http://192.168.137.1:8087
GET http://192.168.137.1:8087/actuator/health
Gateway health HTTP code: 200
Heartbeat URL: http://192.168.137.1:8087/api/v1/bridge/esp32/heartbeat
HTTP code: 200
```

OLED should show:

```text
Iniciando
Conectando WiFi
WiFi conectado
Gateway online
JARVIS listo
```

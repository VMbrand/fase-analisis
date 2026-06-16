# ESP32 Connection Runbook

Use this runbook when the ESP32 must connect to the local AI Gateway through the Windows hotspot.

## Priority Order

1. Get continuous ESP32 -> Gateway heartbeat.
2. Get simple ESP32 -> AI -> ESP32 text message/audio mock.
3. Get WAV upload -> STT mock -> AI -> OLED.
4. Enable OpenAI STT when billing/quota is available.
5. Add TTS/speaker response later.

## Backend Endpoints

```text
GET  /actuator/health
GET  /api/v1/bridge/esp32/status
POST /api/v1/bridge/esp32/heartbeat
POST /api/v1/bridge/esp32/message
POST /api/v1/bridge/esp32/audio
```

## Start Backend

```powershell
cd "C:\Users\Manuel\Desktop\Proyecto Maximo\MPV"
docker compose -f deployment\docker-compose.yml --env-file .env up -d --build ai-gateway
```

Check local health:

```powershell
curl.exe http://localhost:8087/actuator/health
```

Check hotspot health:

```powershell
curl.exe http://192.168.137.1:8087/actuator/health
```

## Check Provider

```powershell
curl.exe http://localhost:8087/api/v1/ai/providers/status
```

Expected local MVP:

```json
{
  "selectedProvider": "ollama",
  "selectedModel": "llama3.1",
  "selectedType": "real"
}
```

## Test Heartbeat From PC

Use the same headers the ESP32 uses:

```powershell
$headers = @{
  "Authorization" = "Bearer local_dev_esp32_key_change_me"
  "X-Device-Id" = "esp32_01"
  "X-Device-Key" = "local_dev_esp32_key_change_me"
}

$body = @{
  schemaVersion = "1.0"
  firmwareVersion = "0.3.0"
  deviceId = "esp32_01"
  eventType = "device.heartbeat"
  source = "esp32"
  payload = @{
    uptimeMs = 12345
    freeHeap = 220000
    rssi = -45
    state = "READY"
  }
  metadata = @{
    transport = "http"
    networkMode = "windows_hotspot_bridge"
    gatewayBaseUrl = "http://192.168.137.1:8087"
  }
} | ConvertTo-Json -Depth 8

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8087/api/v1/bridge/esp32/heartbeat `
  -Headers $headers `
  -ContentType "application/json" `
  -Body $body
```

Then check:

```powershell
curl.exe http://localhost:8087/api/v1/bridge/esp32/status
```

## ESP32 Serial Checklist

Serial Monitor:

```text
115200 baud
```

Expected boot:

```text
SSID: ...
Connected SSID: ...
ESP32 IP: 192.168.137.xxx
Gateway base URL: http://192.168.137.1:8087
GET http://192.168.137.1:8087/actuator/health
Gateway health HTTP code: 200
Heartbeat URL: http://192.168.137.1:8087/api/v1/bridge/esp32/heartbeat
HTTP code: 200
```

If you see:

```text
HTTP code: -1
```

Check:

- Firmware uses `http://192.168.137.1:8087`.
- PC hotspot is active.
- ESP32 IP starts with `192.168.137`.
- `curl.exe http://192.168.137.1:8087/actuator/health` works on PC.
- Docker exposes `0.0.0.0:8087`.
- Firewall rule for port `8087` exists.

## Test Message/Audio Path

Audio endpoint expects a WAV file:

```powershell
$headers = @{
  "Authorization" = "Bearer local_dev_esp32_key_change_me"
  "X-Device-Id" = "esp32_01"
  "X-Device-Key" = "local_dev_esp32_key_change_me"
}

$form = @{
  schemaVersion = "1.0"
  firmwareVersion = "0.3.0"
  eventType = "user.audio"
  contentFormat = "wav"
  audio = Get-Item ".\test-audio.wav"
}

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8087/api/v1/bridge/esp32/audio `
  -Headers $headers `
  -Form $form `
  -TimeoutSec 220
```

Expected response:

```json
{
  "accepted": true,
  "deviceId": "esp32_01",
  "traceId": "uuid",
  "transcript": "Audio recibido desde ESP32. STT mock activo.",
  "response": "respuesta de JARVIS",
  "provider": "ollama",
  "sttProvider": "mock",
  "attemptedProviders": ["ollama"],
  "actionsTaken": [],
  "error": ""
}
```

## Hardware Pins

INMP441:

```text
WS GPIO25
SCK GPIO26
SD GPIO32
VDD 3.3V
GND GND
L/R GND
```

OLED:

```text
SDA GPIO21
SCL GPIO22
VCC 3.3V
GND GND
```

MAX98357A:

```text
LRC GPIO13
BCLK GPIO14
DIN GPIO27
VIN 5V/VIN
GND GND
```

Button:

```text
GPIO33 with INPUT_PULLUP
button between GPIO33 and GND
```

LEDs:

```text
red LED GPIO23 with resistor
blue internal LED GPIO2
```

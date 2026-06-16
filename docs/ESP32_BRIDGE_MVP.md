# ESP32 Bridge MVP

This document defines the current direct bridge between the ESP32 and JARVIS.

Goal:

```text
ESP32 -> AI Gateway -> JARVIS/AI -> response -> ESP32/UI
```

The MVP does not upload raw audio and does not perform speech-to-text yet. The ESP32 captures audio level statistics and sends a safe summary to JARVIS.

## Current Scope

Real:

- ESP32 identity with `deviceId`.
- Per-device API key.
- HTTP heartbeat.
- HTTP message to JARVIS.
- Analog microphone level summary.
- Serial Monitor response.
- Web status through `GET /api/v1/bridge/esp32/status`.

Not real yet:

- Raw WAV upload.
- STT transcription.
- TTS response.
- Speaker output.
- MQTT.
- Bidirectional physical commands.

## Device Identity

```json
{
  "deviceId": "esp32_01",
  "firmwareVersion": "0.2.0",
  "schemaVersion": "1.0",
  "transport": "http",
  "auth": "X-Device-Key + Bearer token"
}
```

Required headers:

```http
Content-Type: application/json
Authorization: Bearer <ESP32_API_KEY>
X-Device-Id: esp32_01
X-Device-Key: <ESP32_API_KEY>
```

The API key must match `.env`:

```env
JARVIS_ESP32_DEVICE_ID=esp32_01
ESP32_API_KEY=change_this_key
JARVIS_DEVICE_AUTH_REQUIRED=true
ESP32_STALE_AFTER_MS=90000
```

Do not commit real WiFi passwords or real device keys.

## Endpoints

```text
GET  /api/v1/bridge/esp32/status
POST /api/v1/bridge/esp32/heartbeat
POST /api/v1/bridge/esp32/events
POST /api/v1/bridge/esp32/message
```

## Heartbeat

Endpoint:

```text
POST /api/v1/bridge/esp32/heartbeat
```

Payload:

```json
{
  "schemaVersion": "1.0",
  "firmwareVersion": "0.2.0",
  "deviceId": "esp32_01",
  "eventType": "device.heartbeat",
  "source": "esp32",
  "payload": {
    "uptimeMs": 30000,
    "freeHeap": 220000,
    "rssi": -45
  },
  "metadata": {
    "source": "esp32",
    "transport": "http",
    "location": "local_test",
    "audioCapable": true
  }
}
```

Expected response:

```json
{
  "accepted": true,
  "mode": "real-bridge"
}
```

## Text Message

Endpoint:

```text
POST /api/v1/bridge/esp32/message
```

Payload:

```json
{
  "schemaVersion": "1.0",
  "firmwareVersion": "0.2.0",
  "deviceId": "esp32_01",
  "eventType": "user.message",
  "source": "esp32",
  "payload": {
    "message": "Hola JARVIS desde ESP32"
  },
  "metadata": {
    "source": "esp32",
    "transport": "http",
    "location": "local_test"
  }
}
```

## Audio Summary

Endpoint:

```text
POST /api/v1/bridge/esp32/message
```

Payload:

```json
{
  "schemaVersion": "1.0",
  "firmwareVersion": "0.2.0",
  "deviceId": "esp32_01",
  "eventType": "user.audio_summary",
  "source": "esp32",
  "payload": {
    "message": "Recibi una grabacion desde el ESP32...",
    "durationMs": 4200,
    "sampleCount": 33600,
    "avgSignal": 2010,
    "avgAmplitude": 300,
    "peakToPeak": 1800,
    "transcriptionAvailable": false
  },
  "metadata": {
    "source": "esp32",
    "transport": "http",
    "input": "microphone",
    "location": "local_test",
    "note": "audio summary only, no raw audio uploaded yet",
    "signalStrength": -45
  }
}
```

Expected response:

```json
{
  "accepted": true,
  "mode": "ai-gateway",
  "deviceId": "esp32_01",
  "eventType": "user.audio_summary",
  "provider": "ollama",
  "response": "...",
  "actionsTaken": []
}
```

## Firmware

File:

```text
esp32/firmware/src/main.cpp
```

Current firmware:

```text
0.2.0
```

Wiring:

```text
Button:
  one side -> GPIO 0
  other    -> GND

Analog microphone:
  VCC      -> 3.3V
  GND      -> GND
  OUT/AO   -> GPIO 34

LED:
  built-in -> GPIO 2
```

Button behavior:

```text
press once  -> start recording summary
press again -> stop and send summary to JARVIS
```

LED behavior:

```text
solid on       -> WiFi connected
blinking       -> recording
brief off      -> sending
double blink   -> response received
fast blink     -> failed send
```

Important network note:

```text
localhost does not work from ESP32.
Use the PC IP in the same network as the ESP32.
For the recommended Windows hotspot bridge, use `http://192.168.137.1:8087`.
If ESP32 is `192.168.137.xxx`, do not call the PC Ethernet IP such as `192.168.20.77`.
```

## Run Locally

PowerShell:

```powershell
cd "C:\Users\Manuel\Desktop\Proyecto Maximo\MPV"

docker compose -f deployment\docker-compose.yml --env-file .env up -d --build ai-gateway

curl.exe http://localhost:8087/actuator/health
curl.exe http://localhost:8087/api/v1/ai/providers/status
curl.exe http://localhost:8087/api/v1/bridge/esp32/status
```

## Simulate Heartbeat Without ESP32

```powershell
$headers = @{
  "Authorization" = "Bearer local_dev_esp32_key_change_me"
  "X-Device-Id" = "esp32_01"
  "X-Device-Key" = "local_dev_esp32_key_change_me"
}

$body = @{
  schemaVersion = "1.0"
  firmwareVersion = "0.2.0"
  deviceId = "esp32_01"
  eventType = "device.heartbeat"
  source = "esp32"
  payload = @{
    uptimeMs = 30000
    freeHeap = 220000
    rssi = -45
  }
  metadata = @{
    source = "esp32"
    transport = "http"
    location = "powershell_test"
    audioCapable = $true
  }
} | ConvertTo-Json -Depth 8

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8087/api/v1/bridge/esp32/heartbeat `
  -Headers $headers `
  -ContentType "application/json" `
  -Body $body
```

## Simulate Audio Summary Without ESP32

```powershell
$headers = @{
  "Authorization" = "Bearer local_dev_esp32_key_change_me"
  "X-Device-Id" = "esp32_01"
  "X-Device-Key" = "local_dev_esp32_key_change_me"
}

$body = @{
  schemaVersion = "1.0"
  firmwareVersion = "0.2.0"
  deviceId = "esp32_01"
  eventType = "user.audio_summary"
  source = "esp32"
  payload = @{
    message = "Recibi una grabacion desde ESP32. Aun no hay STT activo. Confirma recepcion."
    durationMs = 4200
    sampleCount = 33600
    avgSignal = 2010
    avgAmplitude = 300
    peakToPeak = 1800
    transcriptionAvailable = $false
  }
  metadata = @{
    source = "esp32"
    transport = "http"
    input = "microphone"
    location = "powershell_test"
    signalStrength = -45
  }
} | ConvertTo-Json -Depth 8

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8087/api/v1/bridge/esp32/message `
  -Headers $headers `
  -ContentType "application/json" `
  -Body $body `
  -TimeoutSec 220
```

## Web Status

Run the web platform:

```powershell
cd frontend\jarvis-web
npm run dev
```

Open:

```text
http://localhost:5173
```

The ESP32 panel reads:

```text
GET http://localhost:8087/api/v1/bridge/esp32/status
```

It should show:

- `connected`
- `deviceId`
- `firmwareVersion`
- `schemaVersion`
- `transport`
- `lastHeartbeat`
- `lastEventType`
- `lastMessage`
- `rssi`
- `freeHeap`
- `audioCapable`
- last audio summary

## Roadmap

Phase A: current audio summary.

Phase B: short WAV capture on ESP32.

Phase C: `POST /api/v1/bridge/esp32/audio`.

Phase D: local or cloud STT.

Phase E: JARVIS response on display.

Phase F: TTS and speaker output.

## Safety Rules

- The ESP32 sends events and messages only.
- The ESP32 does not execute physical actions from AI output in this MVP.
- The AI proposes and explains.
- The backend validates.
- The user controls.
- The system audits progressively.

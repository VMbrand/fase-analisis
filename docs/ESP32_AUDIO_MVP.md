# ESP32 Audio MVP

Goal: enable a simple, repeatable audio conversation path.

```text
button -> ESP32 records WAV -> AI Gateway -> STT -> JARVIS -> OLED response
```

## Hardware

ESP32: NodeMCU Dev Module.

INMP441 microphone:

```text
WS  -> GPIO25
SCK -> GPIO26
SD  -> GPIO32
VDD -> 3.3V
GND -> GND
L/R -> GND
```

OLED I2C 0.96:

```text
SDA -> GPIO21
SCL -> GPIO22
VCC -> 3.3V
GND -> GND
```

MAX98357A:

```text
LRC  -> GPIO13
BCLK -> GPIO14
DIN  -> GPIO27
VIN  -> 5V/VIN
GND  -> GND
```

Button:

```text
GPIO33 -> button -> GND
Mode: INPUT_PULLUP
```

LEDs:

```text
Red recording LED -> GPIO23 with resistor
Blue internal LED -> GPIO2
```

Avoid GPIO15 for the button because it can affect boot behavior.

## Firmware

File:

```text
esp32/firmware/src/main.cpp
```

Current firmware:

```text
0.3.0
```

Edit these private values before flashing:

```cpp
const char* WIFI_SSID = "TU_WIFI";
const char* WIFI_PASSWORD = "TU_PASSWORD";
const char* GATEWAY_BASE_URL = "http://192.168.137.1:8087";
const char* ESP32_API_KEY = "local_dev_esp32_key_change_me";
```

Important:

```text
localhost does not work from ESP32.
Use the Windows Hotspot adapter IP when the ESP32 connects to the PC hotspot.
The recommended local MVP value is `http://192.168.137.1:8087`.
```

## Arduino IDE

Install:

- ESP32 board package by Espressif.
- `Adafruit SSD1306`.
- `Adafruit GFX Library`.

Board:

```text
ESP32 Dev Module
Baud: 115200
```

## Runtime Flow

```text
BOOTING
WIFI_CONNECTING
READY
RECORDING
SENDING
WAITING_AI
SHOWING_RESPONSE
READY
```

Button:

```text
press once  -> starts recording
press again -> stops and uploads WAV
```

Audio:

```text
format: WAV
sample rate: 16000 Hz
channels: mono
bits: 16-bit PCM
max duration: 5 seconds
max size: about 160 KB plus WAV header
```

## Backend Endpoint

```text
POST /api/v1/bridge/esp32/audio
Content-Type: multipart/form-data
```

Required headers:

```http
Authorization: Bearer <ESP32_API_KEY>
X-Device-Id: esp32_01
X-Device-Key: <ESP32_API_KEY>
```

Multipart fields:

```text
audio            file, esp32-audio.wav
schemaVersion    1.0
firmwareVersion  0.3.0
eventType        user.audio
contentFormat    wav
durationMs       optional
avgAmplitude     optional
peakToPeak       optional
```

Expected response:

```json
{
  "accepted": true,
  "deviceId": "esp32_01",
  "traceId": "...",
  "transcript": "texto transcrito",
  "response": "respuesta de JARVIS",
  "provider": "ollama",
  "model": "llama3.1",
  "sttProvider": "openai",
  "sttMock": false,
  "attemptedProviders": ["ollama"],
  "sttAttemptedProviders": ["openai"],
  "actionsTaken": [],
  "error": ""
}
```

If OpenAI STT is unavailable, the gateway falls back to mock STT:

```text
Audio recibido desde ESP32. STT mock activo.
```

## Environment

```env
OPENAI_API_KEY=
OPENAI_STT_MODEL=gpt-4o-mini-transcribe
JARVIS_STT_TIMEOUT_MS=90000

JARVIS_ESP32_DEVICE_ID=esp32_01
ESP32_API_KEY=change_this_key
ESP32_AUDIO_MAX_BYTES=262144
ESP32_AUDIO_MIN_INTERVAL_MS=3000
```

## PowerShell Checks

```powershell
curl.exe http://localhost:8087/actuator/health
curl.exe http://localhost:8087/api/v1/ai/providers/status
curl.exe http://localhost:8087/api/v1/bridge/esp32/status
```

## Test Audio Endpoint With A WAV File

Use any small mono WAV file:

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

## Troubleshooting

- HTTP `401`: `ESP32_API_KEY` or `X-Device-Id` does not match `.env`.
- HTTP `413` or `audio_too_large`: lower recording duration or increase `ESP32_AUDIO_MAX_BYTES`.
- HTTP `-1`: PC IP, firewall or WiFi network mismatch.
- OLED shows timeout: Ollama/OpenAI may be slow; keep response short.
- ESP32 has IP `172.x` and PC has `192.x`: they are not on the same network.

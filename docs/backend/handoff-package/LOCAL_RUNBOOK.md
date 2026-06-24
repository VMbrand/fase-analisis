# Local Runbook

Use this runbook to start JARVIS, test AI, test ESP32 status and test audio.

## 1. Start Ollama

```powershell
ollama list
ollama pull llama3.1
ollama run llama3.1
```

Validate:

```powershell
curl.exe http://localhost:11434/api/tags
```

## 2. Configure `.env`

Required minimum:

```env
JARVIS_AI_DEFAULT_PROVIDER=ollama
JARVIS_AI_TIMEOUT_MS=180000
AI_MOCK_FALLBACK=true

OLLAMA_ENABLED=true
OLLAMA_BASE_URL=http://host.docker.internal:11434
OLLAMA_MODEL=llama3.1
OLLAMA_MAX_OUTPUT_TOKENS=64
OLLAMA_CONTEXT_CHARS=500

JARVIS_ESP32_DEVICE_ID=esp32_01
ESP32_API_KEY=change_this_key
ESP32_AUDIO_MAX_BYTES=262144
ESP32_AUDIO_MIN_INTERVAL_MS=3000
```

Optional real STT:

```env
OPENAI_API_KEY=sk-...
OPENAI_STT_MODEL=gpt-4o-mini-transcribe
JARVIS_STT_TIMEOUT_MS=90000
```

If OpenAI quota/billing fails, STT falls back to mock.

## 3. Start AI Gateway

```powershell
cd "C:\Users\Manuel\Desktop\Proyecto Maximo\MPV"
docker compose -f deployment\docker-compose.yml --env-file .env up -d --build ai-gateway
```

## 4. Validate Backend

```powershell
curl.exe http://localhost:8087/actuator/health
curl.exe http://localhost:8087/api/v1/ai/providers/status
curl.exe http://localhost:8087/api/v1/bridge/esp32/status
```

If ESP32 connects through the Windows hotspot, also validate the hotspot IP:

```powershell
ipconfig
curl.exe http://192.168.137.1:8087/actuator/health
curl.exe http://192.168.137.1:8087/api/v1/bridge/esp32/status
docker ps --filter "name=ai-gateway"
```

If `192.168.137.1` does not respond, open firewall:

```powershell
New-NetFirewallRule `
  -DisplayName "JARVIS AI Gateway 8087" `
  -Direction Inbound `
  -Action Allow `
  -Protocol TCP `
  -LocalPort 8087 `
  -Profile Any
```

## 5. Start Web

```powershell
cd frontend\jarvis-web
npm install
npm run dev
```

Open:

```text
http://localhost:5173
```

## 6. Flash ESP32

Firmware:

```text
esp32/firmware/src/main.cpp
```

Arduino IDE:

```text
Board: ESP32 Dev Module
Serial Monitor: 115200
```

Install:

- Adafruit SSD1306
- Adafruit GFX Library
- ESP32 board package

Update:

```cpp
WIFI_SSID
WIFI_PASSWORD
GATEWAY_BASE_URL = "http://192.168.137.1:8087"
ESP32_API_KEY
```

## 7. Test ESP32

Expected Serial Monitor:

```text
ESP32 IP: ...
INMP441 ready.
MAX98357A ready.
HTTP code: 200
```

Expected OLED:

```text
JARVIS listo
Boton: grabar
```

Button flow:

```text
press once  -> Grabando...
press again -> Enviando audio...
            -> Esperando IA...
            -> response on OLED
```

## 8. Test Audio Without ESP32

Use a small local WAV named `test-audio.wav`:

```powershell
$headers = @{
  "Authorization" = "Bearer change_this_key"
  "X-Device-Id" = "esp32_01"
  "X-Device-Key" = "change_this_key"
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

Gateway offline:

```powershell
docker logs ai-gateway --tail 100
```

ESP32 timeout:

- Check Windows hotspot IP, usually `192.168.137.1`.
- Check ESP32 IP starts with `192.168.137`.
- Check Windows Firewall inbound port `8087`.
- Check Docker exposes `0.0.0.0:8087`.

STT mock:

- OpenAI key missing, invalid or no quota.
- This is acceptable for MVP.

Ollama slow:

- First response may take 60-120 seconds.
- Keep `OLLAMA_MAX_OUTPUT_TOKENS=64`.

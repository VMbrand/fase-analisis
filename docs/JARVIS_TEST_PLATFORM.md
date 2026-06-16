# JARVIS Test Platform

## Purpose

Local operating console for MVP #2 validation. It is not a landing page. It is a technical control surface for:

- Chatting with JARVIS through `ai-gateway`.
- Seeing the active AI provider.
- Checking backend service health.
- Listing tools, recent events and known devices.
- Reviewing proposed automations.
- Starting the Learning Lab feedback loop.

## Current UI

Location:

```text
tools/jarvis-console
```

Run:

```powershell
.\tools\jarvis-console\start-console.ps1
```

Open:

```text
http://localhost:8091
```

## Backend Required

Minimum:

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up --build ai-gateway
```

Health:

```powershell
Invoke-WebRequest -UseBasicParsing http://localhost:8087/actuator/health
```

## What Is Real

- `POST /api/v1/ai/chat`
- Provider selection in `ai-gateway`
- OpenAI call when `OPENAI_API_KEY` is configured
- Ollama call when `OLLAMA_ENABLED=true`
- Tool registry and RBAC validation
- Gateway health
- ESP32 HTTP bridge with per-device API key
- Event/device/automation service calls when those services are running

## What Is Simulated Or Partial

- Actuator tools are queued/simulated abstractions.
- Memory is in-process, not persistent.
- Learning Lab is heuristic/in-memory.
- `ai-service` still has mock/TODO clients and is secondary.
- Gemini is reserved in configuration but not implemented in `ai-gateway` yet.

## Main Endpoints Used

```text
GET  /actuator/health
GET  /api/v1/ai/providers/status
GET  /api/v1/ai/system/status
POST /api/v1/ai/chat
GET  /api/v1/ai/tools/available
POST /api/v1/ai/tools/call
GET  /api/v1/ai/devices
GET  /api/v1/learning/patterns
GET  /api/v1/learning/suggestions
POST /api/v1/learning/feedback
GET  /api/v1/bridge/esp32/status
POST /api/v1/bridge/esp32/heartbeat
POST /api/v1/bridge/esp32/events
POST /api/v1/bridge/esp32/message
```

## ESP32 Local Bridge Test

```powershell
$headers = @{ "X-Device-Id"="esp32_01"; "X-Device-Key"="cambia_esta_clave_local" }
$body = @{
  schemaVersion="1.0"
  firmwareVersion="0.1.0"
  deviceId="esp32_01"
  eventType="user.message"
  payload=@{ message="Hola JARVIS desde ESP32" }
  metadata=@{ source="esp32"; transport="http" }
} | ConvertTo-Json -Depth 10

Invoke-RestMethod `
  -Uri http://localhost:8087/api/v1/bridge/esp32/message `
  -Method Post `
  -Headers $headers `
  -ContentType "application/json" `
  -Body $body
```

## Troubleshooting

- Console shows gateway down: verify port `8087`.
- Provider shows mock: configure `.env` with OpenAI or Ollama.
- Events/devices show failed: start backend services or use simulator after services are running.
- ESP32 shows pending API key: set `ESP32_API_KEY` in `.env` and restart `ai-gateway`.
- Browser blocks requests: `ai-gateway` includes local CORS for `localhost` and `127.0.0.1`.

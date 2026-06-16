# AI Provider Setup

## Recommended Path

For MVP #2, use `ai-gateway` as the conversational entry point. `ai-service` remains available as a future proxy, but its provider clients are still scaffold/mock.

## Environment Variables

Create `.env` in the project root.

### Provider selection

```env
JARVIS_AI_DEFAULT_PROVIDER=ollama
JARVIS_AI_TIMEOUT_MS=180000
AI_MOCK_FALLBACK=true
```

For local MVP development, `ollama` is recommended as the main provider.

Future automatic mode:

```env
JARVIS_AI_DEFAULT_PROVIDER=auto
```

`auto` tries configured providers in this order:

```text
OpenAI -> Ollama -> mock
```

If OpenAI is configured but fails at runtime because of quota, billing, network, or a provider error, the gateway tries the next available provider. Keep Ollama enabled so JARVIS can continue working without paid API quota.

### OpenAI

```env
OPENAI_API_KEY=sk-...
OPENAI_MODEL=gpt-5-mini
OPENAI_BASE_URL=https://api.openai.com/v1
OPENAI_MAX_OUTPUT_TOKENS=900
OPENAI_STT_MODEL=gpt-4o-mini-transcribe
JARVIS_STT_TIMEOUT_MS=90000
```

`OPENAI_API_KEY` is used only by the backend. Never put it in firmware, frontend code or ESP32 storage.

For audio MVP, OpenAI STT is attempted first when the key is configured. If it fails because of quota, billing, timeout or network, the gateway uses mock STT so the ESP32 flow continues.

### Ollama

```env
OLLAMA_ENABLED=true
OLLAMA_BASE_URL=http://host.docker.internal:11434
OLLAMA_MODEL=llama3.1
OLLAMA_MAX_OUTPUT_TOKENS=64
OLLAMA_CONTEXT_CHARS=500
```

When running gateway outside Docker, use:

```env
OLLAMA_BASE_URL=http://localhost:11434
```

### Gemini

```env
GEMINI_API_KEY=...
GEMINI_MODEL=gemini-1.5-pro
```

Gemini is documented/reserved but not implemented in `ai-gateway` yet.

## Run AI Gateway

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up --build ai-gateway
```

## Test Provider Status

```powershell
Invoke-RestMethod http://localhost:8087/api/v1/ai/providers/status
```

Expected local Ollama mode:

```json
{
  "selectedProvider": "ollama",
  "selectedType": "real",
  "selectedModel": "llama3.1"
}
```

## Test Chat

```powershell
$body = @{
  message = "Hola, quien eres?"
  sessionId = "manual_test"
  userId = 1
  role = "OPERATOR"
  inputType = "text"
} | ConvertTo-Json

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8087/api/v1/ai/chat `
  -ContentType "application/json" `
  -Body $body
```

## Ollama External Steps

```powershell
ollama serve
ollama pull llama3.1
Invoke-RestMethod http://localhost:11434/api/tags
```

If `ollama` is not recognized but `curl.exe http://localhost:11434/api/tags` works, Ollama is running but not in your PowerShell PATH.

## Fallback Behavior

- OpenAI configured and healthy: response provider is `openai`.
- OpenAI configured but failing, Ollama enabled and healthy: response provider is `ollama`.
- No real provider healthy: response provider is `mock` or `none`, depending on available fallback.
- Provider attempts are returned in chat responses as `attemptedProviders`.
- STT attempts are returned in audio responses as `sttAttemptedProviders`.

When OpenAI returns `insufficient_quota`, add billing/credits in OpenAI Platform or continue locally with Ollama.

## Security And Scalability

See:

```text
docs/SECURITY_SCALABILITY_OPENAI.md
```

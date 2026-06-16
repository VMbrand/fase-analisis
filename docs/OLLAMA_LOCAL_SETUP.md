# Ollama Local Setup para JARVIS

## Objetivo

Usar Ollama local como proveedor principal de JARVIS, sin depender de credito OpenAI.

```text
JARVIS Web / CLI
  -> ai-gateway Docker
  -> Ollama en Windows
  -> modelo llama3.1
```

## 1. Verificar Ollama en Windows

En PowerShell:

```powershell
curl.exe http://localhost:11434/api/tags
```

Debe devolver una lista de modelos. Para este MVP debe aparecer `llama3.1` o `llama3.1:latest`.

Si el comando `ollama` esta en PATH:

```powershell
ollama list
ollama pull llama3.1
ollama run llama3.1
```

Si `ollama` no esta en PATH pero `curl.exe http://localhost:11434/api/tags` responde, Ollama esta corriendo y el gateway puede usarlo.

## 2. Configurar `.env`

En la raiz del proyecto:

```powershell
cd "C:\Users\Manuel\Desktop\Proyecto Maximo\MPV"
notepad .env
```

Modo Ollama principal:

```env
JARVIS_AI_DEFAULT_PROVIDER=ollama
JARVIS_AI_TIMEOUT_MS=180000

OLLAMA_ENABLED=true
OLLAMA_BASE_URL=http://host.docker.internal:11434
OLLAMA_MODEL=llama3.1
OLLAMA_MAX_OUTPUT_TOKENS=64
OLLAMA_CONTEXT_CHARS=500

OPENAI_API_KEY=
OPENAI_MODEL=gpt-5-mini

AI_MOCK_FALLBACK=true
```

`JARVIS_AI_TIMEOUT_MS=180000` se usa para desarrollo local con `llama3.1` en CPU. Si Ollama corre con GPU o ya esta caliente, puedes bajarlo a `60000`.

## 3. Por que Docker usa `host.docker.internal`

Cuando Ollama corre en Windows:

```text
localhost:11434
```

funciona desde PowerShell.

Pero `ai-gateway` corre dentro de Docker. Dentro del contenedor, `localhost` significa el contenedor, no Windows. Por eso el backend debe usar:

```env
OLLAMA_BASE_URL=http://host.docker.internal:11434
```

## 4. Levantar AI Gateway

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up -d --build ai-gateway
```

Health:

```powershell
curl.exe http://localhost:8087/actuator/health
```

Provider status:

```powershell
curl.exe http://localhost:8087/api/v1/ai/providers/status
```

Debe mostrar:

```json
{
  "selectedProvider": "ollama",
  "selectedType": "real",
  "selectedModel": "llama3.1"
}
```

## 5. Probar chat por API

```powershell
$body = @{
  message = "Hola, quien eres?"
  sessionId = "ollama_test"
  userId = 1
  role = "OPERATOR"
  inputType = "text"
} | ConvertTo-Json -Depth 10

Invoke-RestMethod `
  -Uri http://localhost:8087/api/v1/ai/chat `
  -Method Post `
  -ContentType "application/json" `
  -Body $body
```

La respuesta debe incluir:

```json
{
  "provider": "ollama",
  "model": "llama3.1",
  "attemptedProviders": ["ollama"]
}
```

## 6. Probar chat CLI

```powershell
python tools\jarvis-chat\chat.py
```

Comandos utiles:

```text
/provider
/estado
/tools
/memoria
/salir
```

## 7. Volver a OpenAI en el futuro

Modo automatico:

```env
JARVIS_AI_DEFAULT_PROVIDER=auto
OPENAI_API_KEY=sk-tu_clave
OLLAMA_ENABLED=true
OLLAMA_MODEL=llama3.1
AI_MOCK_FALLBACK=true
```

Orden:

```text
OpenAI -> Ollama -> mock
```

Si OpenAI falla por `insufficient_quota`, JARVIS intenta Ollama.

## Troubleshooting

| Sintoma | Causa probable | Solucion |
| --- | --- | --- |
| `selectedProvider=mock` | Ollama no esta habilitado | `OLLAMA_ENABLED=true` |
| `Ollama is not reachable` | Docker no llega a Ollama | usar `OLLAMA_BASE_URL=http://host.docker.internal:11434` |
| `model is not downloaded` | Falta modelo | `ollama pull llama3.1` |
| `insufficient_quota` | OpenAI sin credito | usar Ollama o agregar billing OpenAI |
| `ollama no se reconoce` | Ollama no esta en PATH | usar `curl.exe http://localhost:11434/api/tags` o reabrir terminal |

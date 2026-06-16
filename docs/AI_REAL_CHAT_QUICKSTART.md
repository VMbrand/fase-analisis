# JARVIS Real AI Chat Quickstart

Esta guia deja el MVP #2 en el punto minimo funcional: abrir el chat de JARVIS y conversar con una IA real usando el AI Gateway.

## Compose principal

Para esta fase usa:

```powershell
deployment\docker-compose.yml
```

El `docker-compose.yml` de la raiz pertenece al stack original MVP #1 y no es la fuente principal para el AI Gateway cognitivo.

## Configurar proveedor local recomendado

Crea o actualiza un archivo `.env` en la raiz del proyecto.

### Ollama como proveedor principal

```env
JARVIS_AI_DEFAULT_PROVIDER=ollama
JARVIS_AI_TIMEOUT_MS=180000
OLLAMA_ENABLED=true
OLLAMA_BASE_URL=http://host.docker.internal:11434
OLLAMA_MODEL=llama3.1
OLLAMA_MAX_OUTPUT_TOKENS=64
OLLAMA_CONTEXT_CHARS=500
AI_MOCK_FALLBACK=true
```

Usa este modo para conversar localmente con `llama3.1` sin depender de credito OpenAI.

### Seleccion automatica futura

```env
JARVIS_AI_DEFAULT_PROVIDER=auto
OPENAI_API_KEY=sk-...
OLLAMA_ENABLED=true
OLLAMA_MODEL=llama3.1
AI_MOCK_FALLBACK=true
```

En modo `auto`, JARVIS intenta OpenAI, luego Ollama local y finalmente mock. Esto permite seguir desarrollando aunque OpenAI no tenga cuota disponible.

### OpenAI

```env
OPENAI_API_KEY=sk-...
OPENAI_MODEL=gpt-5-mini
```

El gateway intenta OpenAI primero cuando `OPENAI_API_KEY` existe. Si OpenAI responde `insufficient_quota` u otro error, intentara Ollama si esta habilitado.

### Ollama local

```env
OLLAMA_ENABLED=true
OLLAMA_BASE_URL=http://host.docker.internal:11434
OLLAMA_MODEL=llama3.1
```

Usa `host.docker.internal` cuando el gateway corre en Docker y Ollama corre en Windows.

## Levantar AI Gateway

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up --build ai-gateway
```

Healthcheck:

```powershell
Invoke-WebRequest -UseBasicParsing http://localhost:8087/actuator/health
```

Proveedor:

```powershell
curl.exe http://localhost:8087/api/v1/ai/providers/status
```

Debe mostrar `selectedProvider=ollama` y `selectedModel=llama3.1`.

## Probar chat por API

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

## Probar chat por terminal

```powershell
python tools\jarvis-chat\chat.py
```

Dentro del CLI:

```text
/provider
Hola, quien eres?
```

Ejemplos:

```text
Hola, quien eres?
Que puedes hacer con Proyecto Maximo?
Consulta el estado del sistema
```

## Probar chat web

```powershell
.\tools\jarvis-chat\start-web.ps1
```

Luego abre:

```text
http://localhost:8090
```

## Fallback

Si no hay `OPENAI_API_KEY` ni `OLLAMA_ENABLED=true`, JARVIS usa mock fallback:

```text
No hay proveedor IA configurado.
```

La respuesta de chat incluye `provider`, `model` y `attemptedProviders` para confirmar que proveedor respondio.

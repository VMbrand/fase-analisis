# JARVIS Web Platform

## Decision

La plataforma web nueva vive en:

```text
frontend/jarvis-web
```

Se eligio esta ruta porque `tools/jarvis-console` es una consola estatica util para pruebas rapidas, mientras que la experiencia tipo ChatGPT necesita componentes, estado local, historial, paneles y una base mantenible. `frontend/dashboard` no existe como frontend estable en disco.

## Arquitectura

```text
Browser
  -> frontend/jarvis-web
  -> http://localhost:8087 ai-gateway
  -> Ollama / OpenAI / mock fallback
  -> backend tools / context / memory / ESP32 bridge
```

El navegador nunca llama a OpenAI y nunca lee `.env`.

## Endpoints usados

```text
GET  /actuator/health
GET  /api/v1/ai/providers/status
POST /api/v1/ai/chat
GET  /api/v1/ai/tools/available
POST /api/v1/ai/tools/call
GET  /api/v1/ai/context
POST /api/v1/ai/memory/query
GET  /api/v1/ai/devices
GET  /api/v1/bridge/esp32/status
POST /api/v1/bridge/esp32/simulate
GET  /api/v1/learning/suggestions
```

## Correr localmente

Desde la raiz:

```powershell
cd "C:\Users\Manuel\Desktop\Proyecto Maximo\MPV"
docker compose -f deployment\docker-compose.yml --env-file .env up -d ai-gateway
curl.exe http://localhost:8087/actuator/health
```

Frontend:

```powershell
cd frontend\jarvis-web
npm install
npm run dev
```

Abrir:

```text
http://localhost:5173
```

## Configurar proveedor IA

Modo recomendado actual:

```env
JARVIS_AI_DEFAULT_PROVIDER=ollama
JARVIS_AI_TIMEOUT_MS=180000
JARVIS_BACKEND_TIMEOUT_MS=3000

OLLAMA_ENABLED=true
OLLAMA_BASE_URL=http://host.docker.internal:11434
OLLAMA_MODEL=llama3.1
OLLAMA_MAX_OUTPUT_TOKENS=64
OLLAMA_CONTEXT_CHARS=500
```

OpenAI futuro/opcional:

Editar `.env`:

```env
OPENAI_API_KEY=sk-tu_clave_real
OPENAI_MODEL=gpt-5-mini
JARVIS_AI_DEFAULT_PROVIDER=auto
```

Reiniciar:

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up -d --build ai-gateway
```

Verificar:

```powershell
Invoke-RestMethod http://localhost:8087/api/v1/ai/providers/status
```

Debe mostrar `selectedProvider: ollama` para modo local, o `selectedProvider: openai` si cambiaste a `auto` y OpenAI tiene cuota disponible.

## Probar fallback mock

Dejar `OPENAI_API_KEY=` vacio y reiniciar `ai-gateway`.

La UI debe mostrar `mock` y el chat debe responder que no hay proveedor IA real configurado.

## Probar ESP32 o simulador

Sin hardware y sin secretos, desde la UI:

```text
Panel ESP32 Bridge -> Simular estado ESP32
```

Esto solo marca estado simulado en el backend.

Sin hardware, simulando un mensaje autenticado:

```powershell
$headers = @{
  "X-Device-Id" = "esp32_01"
  "X-Device-Key" = "local_dev_esp32_key_change_me"
}

$body = @{
  schemaVersion = "1.0"
  firmwareVersion = "0.1.0"
  deviceId = "esp32_01"
  eventType = "user.message"
  payload = @{ message = "Hola JARVIS desde ESP32" }
  metadata = @{ source = "esp32"; transport = "http" }
} | ConvertTo-Json -Depth 10

Invoke-RestMethod `
  -Uri http://localhost:8087/api/v1/bridge/esp32/message `
  -Method Post `
  -Headers $headers `
  -ContentType "application/json" `
  -Body $body
```

Con simulador, cuando `event-service` este levantado:

```powershell
python tools\simulator\simulator.py temp esp32_01 1
python tools\simulator\simulator.py clap esp32_01 1
```

## Que es real

- Chat via `ai-gateway`.
- OpenAI si `OPENAI_API_KEY` esta configurada.
- Ollama si se habilita.
- Mock fallback visible.
- Estado de gateway/proveedor/tools/contexto/memoria.
- Estado ESP32 bridge.
- Historial local en `localStorage`.

## Que sigue parcial

- Eventos y dispositivos dependen de levantar servicios backend adicionales.
- Learning Lab es heuristico/in-memory.
- No hay ejecucion fisica directa desde UI.
- Simular estado ESP32 desde UI es seguro y queda marcado como `simulated`.
- MQTT y comandos bidireccionales quedan para fases posteriores.

## Troubleshooting

- `Gateway offline`: `docker ps` y `curl.exe http://localhost:8087/actuator/health`.
- `selectedProvider=mock`: revisar `.env` y reiniciar `ai-gateway`.
- `selectedProvider=openai` pero el chat responde `insufficient_quota`: la integracion ya llego a OpenAI, pero falta cuota/billing disponible en la cuenta o proyecto.
- CORS: `ai-gateway` permite `localhost:*`.
- Pantalla en blanco: ejecutar `npm run build` para detectar errores TypeScript.
- Puerto ocupado: cambiar puerto con `npm run dev -- --port 5174`.

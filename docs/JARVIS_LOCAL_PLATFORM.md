# JARVIS Local Platform

## Objetivo

Levantar Proyecto Maximo / JARVIS localmente para:

- Abrir una consola visual operativa.
- Chatear con JARVIS.
- Ver proveedor IA activo.
- Ver eventos, dispositivos, tools y Learning Lab.
- Conectar ESP32 como puente fisico HTTP local.

## Puertos

| Componente | Puerto |
|------------|--------|
| AI Gateway | 8087 |
| JARVIS Console | 8091 |
| Event Service | 8082 |
| Device Service | 8081 |
| Automation Service | 8083 |
| AI Service | 8085 |
| MySQL | 3306 |
| phpMyAdmin | 8086 |

## Crear `.env`

```powershell
cd "C:\Users\Manuel\Desktop\Proyecto Maximo\MPV"
notepad .env
```

Proveedor recomendado actual con Ollama:

```env
JARVIS_AI_DEFAULT_PROVIDER=ollama
JARVIS_AI_TIMEOUT_MS=180000
JARVIS_BACKEND_TIMEOUT_MS=3000
AI_MOCK_FALLBACK=true

OLLAMA_ENABLED=true
OLLAMA_BASE_URL=http://host.docker.internal:11434
OLLAMA_MODEL=llama3.1
OLLAMA_MAX_OUTPUT_TOKENS=64
OLLAMA_CONTEXT_CHARS=500
```

ESP32:

```env
JARVIS_ESP32_DEVICE_ID=esp32_01
ESP32_STALE_AFTER_MS=90000
ESP32_API_KEY=cambia_esta_clave_local
JARVIS_DEVICE_AUTH_REQUIRED=true
```

OpenAI futuro/opcional:

```env
OPENAI_API_KEY=tu_api_key_aqui
OPENAI_MODEL=gpt-5-mini
JARVIS_AI_DEFAULT_PROVIDER=auto
```

## Levantar AI Gateway

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up --build ai-gateway
```

Health:

```powershell
Invoke-WebRequest -UseBasicParsing http://localhost:8087/actuator/health
```

Proveedor IA:

```powershell
Invoke-RestMethod http://localhost:8087/api/v1/ai/providers/status
```

## Abrir Consola Visual

```powershell
.\tools\jarvis-console\start-console.ps1
```

Abrir:

```text
http://localhost:8091
```

## Probar Chat

UI:

```text
Hola, quien eres?
Que puedes hacer con Proyecto Maximo?
Consulta el estado del sistema
Muestrame eventos recientes
Que sabes del ESP32?
Si la temperatura supera 30 grados, propon una automatizacion
```

CLI:

```powershell
python tools\jarvis-chat\chat.py
```

## Probar ESP32 Bridge Sin Hardware

Desde la web React puedes presionar `Simular estado ESP32`. Eso no toca hardware y queda marcado como `simulated`.

Heartbeat:

```powershell
$headers = @{
  "X-Device-Id" = "esp32_01"
  "X-Device-Key" = "cambia_esta_clave_local"
}

$body = @{
  schemaVersion = "1.0"
  firmwareVersion = "0.2.0"
  deviceId = "esp32_01"
  eventType = "device.heartbeat"
  payload = @{ uptimeMs = 1000 }
  metadata = @{ source = "powershell"; transport = "http" }
  source = "esp32"
} | ConvertTo-Json -Depth 8

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8087/api/v1/bridge/esp32/heartbeat `
  -Headers $headers `
  -ContentType "application/json" `
  -Body $body
```

Mensaje a JARVIS desde puente ESP32:

```powershell
$body = @{
  schemaVersion = "1.0"
  firmwareVersion = "0.2.0"
  deviceId = "esp32_01"
  eventType = "user.message"
  payload = @{ message = "Hola JARVIS desde ESP32" }
  metadata = @{ source = "powershell"; transport = "http" }
  source = "esp32"
} | ConvertTo-Json -Depth 8

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8087/api/v1/bridge/esp32/message `
  -Headers $headers `
  -ContentType "application/json" `
  -Body $body
```

## Probar Simulador

Cuando el stack de backend este disponible:

```powershell
python tools\simulator\simulator.py clap esp32_01 1
python tools\simulator\simulator.py temp esp32_01 1
```

## Que Es Real

- Chat via `ai-gateway`.
- OpenAI si `OPENAI_API_KEY` existe.
- Ollama si se habilita.
- ESP32 bridge HTTP local con API key.
- ESP32 firmware `0.2.0` para heartbeat, boton y resumen de audio.
- Provider status.
- Learning Lab inicial.
- Tools con errores controlados.

## Que Sigue Simulado o Parcial

- Actuadores fisicos.
- MQTT.
- Comandos bidireccionales seguros completos.
- Persistencia de memoria/aprendizaje.
- `ai-service` como proxy real.

## Troubleshooting

- `selectedProvider=mock`: falta `OPENAI_API_KEY` u Ollama.
- ESP32 `auth_failed`: revisa `ESP32_API_KEY` y `X-Device-Key`.

Documento completo del puente ESP32/audio summary: `docs/ESP32_BRIDGE_MVP.md`.
- Servicios backend `DOWN`: solo esta levantado `ai-gateway`.
- Eventos no aparecen: Event Service/MySQL no estan activos o no hay datos.

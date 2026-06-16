# JARVIS Web

Interfaz web local tipo ChatGPT para Proyecto Maximo / JARVIS.

Esta app conversa con el backend `ai-gateway`. No lee `.env`, no recibe `OPENAI_API_KEY` y no llama a OpenAI desde el navegador.

## Puertos

| Componente | Puerto |
| --- | --- |
| AI Gateway | `8087` |
| JARVIS Web | `5173` |

## 1. Levantar AI Gateway

Desde la raiz del proyecto:

```powershell
cd "C:\Users\Manuel\Desktop\Proyecto Maximo\MPV"
docker compose -f deployment\docker-compose.yml --env-file .env up -d ai-gateway
```

Validar salud:

```powershell
curl.exe http://localhost:8087/actuator/health
```

Validar proveedor:

```powershell
Invoke-RestMethod http://localhost:8087/api/v1/ai/providers/status
```

## 2. Configurar proveedor IA

Abre `.env` en la raiz:

```powershell
notepad .env
```

Modo recomendado actual con Ollama local:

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

OpenAI queda como opcion futura:

```env
OPENAI_API_KEY=sk-tu_clave_real
OPENAI_MODEL=gpt-5-mini
JARVIS_AI_DEFAULT_PROVIDER=auto
```

Reinicia `ai-gateway`:

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up -d --build ai-gateway
```

Si Ollama no esta disponible y OpenAI tampoco funciona, la UI mostrara `mock fallback`.

## 3. Instalar y correr la web

```powershell
cd frontend\jarvis-web
npm install
npm run dev
```

Abrir:

```text
http://localhost:5173
```

## 4. Primera interaccion

En el chat escribe:

```text
Hola, quien eres?
```

Luego prueba:

```text
Que puedes hacer con Proyecto Maximo?
Consulta el estado del sistema
Muestrame eventos recientes
Que sabes del ESP32?
Si la temperatura supera 30 grados, propon una automatizacion
```

## 5. Probar ESP32 y audio summary sin hardware

Desde la raiz del proyecto:

```powershell
$headers = @{
  "Authorization" = "Bearer <ESP32_API_KEY>"
  "X-Device-Id" = "esp32_01"
  "X-Device-Key" = "<ESP32_API_KEY>"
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
} | ConvertTo-Json -Depth 10

Invoke-RestMethod `
  -Uri http://localhost:8087/api/v1/bridge/esp32/message `
  -Method Post `
  -Headers $headers `
  -ContentType "application/json" `
  -Body $body `
  -TimeoutSec 220
```

Refresca la UI y revisa el panel `ESP32 Bridge`.

Tambien puedes usar el boton `Simular estado ESP32` dentro del panel. Esa accion solo marca estado simulado en el backend; no toca hardware ni usa secretos.

Firmware real:

- Archivo: `esp32/firmware/src/main.cpp`
- Version actual: `0.2.0`
- Boton: GPIO 0 a GND.
- Microfono analogico: OUT/AO a GPIO 34.
- LED: GPIO 2.
- Primer press: inicia captura.
- Segundo press: manda resumen de audio a JARVIS.
- Documentacion completa: `docs/ESP32_BRIDGE_MVP.md`.

## Seguridad

- La API key de OpenAI vive solo en `.env` y la consume el backend.
- El frontend no guarda secretos en `localStorage`.
- El historial local solo guarda conversaciones.
- Las tools peligrosas se muestran como requiring confirmation.
- La UI no ejecuta acciones fisicas directas.

## Troubleshooting

- `Gateway offline`: revisa `http://localhost:8087/actuator/health`.
- `Proveedor mock`: Ollama/OpenAI no estan disponibles o fallaron y el fallback fue usado.
- `Proveedor ollama lento`: normal en CPU con `llama3.1`; mantener `OLLAMA_MAX_OUTPUT_TOKENS=64` y `OLLAMA_CONTEXT_CHARS=500`.
- `insufficient_quota`: OpenAI recibio la solicitud, pero la cuenta/proyecto no tiene cuota o billing disponible.
- Eventos/dispositivos sin datos: normal si solo levantaste `ai-gateway`.
- ESP32 esperando: aun no recibio heartbeat, evento o mensaje autenticado.

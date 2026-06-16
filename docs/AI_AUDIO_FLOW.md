# AI Audio Flow

This MVP introduces the first real audio path for JARVIS.

## Current Flow

```text
ESP32 INMP441
  -> WAV multipart upload
  -> AI Gateway /api/v1/bridge/esp32/audio
  -> SpeechToTextService
  -> OpenAI STT or mock STT
  -> AiOrchestratorService
  -> Ollama/OpenAI/mock cognitive provider
  -> text response
  -> ESP32 OLED
```

## Why Multipart WAV For MVP

Selected strategy:

```text
HTTP multipart/form-data with a short WAV file
```

Reason:

- Easy to test with PowerShell and curl.
- Easy to inspect in backend logs.
- Compatible with OpenAI STT style providers.
- Works in local LAN without MQTT/WebSocket complexity.
- Safer than streaming for the first prototype because size and rate limits are simple.

Future strategies:

- Raw PCM with metadata headers.
- WebSocket streaming.
- MQTT binary payload or object storage handoff.

## STT Layer

Interface:

```java
SpeechToTextProvider
```

Implementations:

- `OpenAiSpeechToTextProvider`
- `MockSpeechToTextProvider`
- future `LocalSpeechToTextProvider`

Provider order:

```text
OpenAI STT -> mock STT
```

Mock transcript:

```text
Audio recibido desde ESP32. STT mock activo.
```

## AI Layer

The transcript is sent to the existing `AiOrchestratorService`.

The AI response uses the existing provider rules:

```text
ollama
openai
mock
```

Actual order depends on:

```env
JARVIS_AI_DEFAULT_PROVIDER=ollama
AI_MOCK_FALLBACK=true
```

## Response Contract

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

## TTS Future Contract

Future endpoint:

```text
POST /api/v1/bridge/esp32/tts
```

Possible response modes:

```json
{
  "mode": "text_only",
  "text": "Respuesta para OLED"
}
```

```json
{
  "mode": "temporary_audio_url",
  "text": "Respuesta para OLED",
  "audioUrl": "http://localhost:8087/api/v1/bridge/esp32/tts/audio/{id}",
  "expiresInSeconds": 60
}
```

```json
{
  "mode": "beep",
  "command": "success_beep"
}
```

For this MVP, OLED text is the priority. The MAX98357A only plays a success beep.

## Learning Path

This MVP should generate auditable events:

- device heartbeat
- audio upload
- STT provider used
- transcript
- response provider used
- user feedback later

Learning must not infer private traits from raw voice. Future learning should use explicit feedback, repeated commands and safe event patterns.

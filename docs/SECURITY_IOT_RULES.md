# Security IoT Rules

Baseline rules for ESP32 -> JARVIS local MVP.

## Principles

```text
JARVIS learns, suggests and explains.
The backend validates.
The user controls.
The system audits.
The device executes only allowed behavior.
```

## Device Authentication

Required headers:

```http
Authorization: Bearer <ESP32_API_KEY>
X-Device-Id: esp32_01
X-Device-Key: <ESP32_API_KEY>
```

Backend variables:

```env
JARVIS_DEVICE_AUTH_REQUIRED=true
JARVIS_ESP32_DEVICE_ID=esp32_01
ESP32_API_KEY=change_this_key
```

Rules:

- Do not commit real keys.
- Rotate `ESP32_API_KEY` before using another network.
- Use one key per device in future phases.
- Do not print keys in logs.

## Audio Limits

```env
ESP32_AUDIO_MAX_BYTES=262144
ESP32_AUDIO_MIN_INTERVAL_MS=3000
```

Rules:

- Audio must be short.
- Audio must be mono.
- Prefer WAV 16 kHz, 16-bit PCM.
- Reject empty audio.
- Reject oversized audio.
- Rate limit by device in the bridge.

## Network

This MVP is HTTP over trusted local LAN only.

Rules:

- ESP32 and PC must be in the same LAN/hotspot network.
- Windows Firewall must allow inbound traffic to `8087`.
- Do not expose `8087` to the public internet.
- Future external access needs TLS, per-device credentials and stronger auth.

## AI Safety

Rules:

- ESP32 never calls OpenAI/Ollama directly.
- Frontend never receives provider API keys.
- Backend owns provider selection and fallbacks.
- AI responses are text only for this MVP.
- AI cannot execute physical commands directly.
- Dangerous tools require backend/user approval.

## Privacy

Rules:

- Audio is uploaded only to the local backend.
- If OpenAI STT is enabled, audio may be sent to OpenAI for transcription.
- If this is not desired, leave `OPENAI_API_KEY` empty and use mock STT until a local STT provider exists.
- Do not use voice data for personality, health or psychological inference.

## Error Handling

ESP32 should show:

- WiFi disconnected.
- backend unavailable.
- auth failed.
- timeout.
- audio too large.
- invalid response.

Backend should return:

- `accepted`
- `traceId`
- `error`
- provider fields without secrets.

# ESP32 Protocol Context

Version: 1.0
Status: active HTTP contract for the first physical connection.

## Current Transport

- Version: ESP32 Connection V1
- Transport: HTTP POST
- Preferred gateway endpoints:
  - `POST /api/v1/bridge/esp32/heartbeat`
  - `POST /api/v1/bridge/esp32/events`
  - `POST /api/v1/bridge/esp32/message`
- Legacy event endpoint: `POST /api/v1/events`
- Typical local gateway URL: `http://192.168.137.1:8087`
- Auth header used by firmware: `Authorization: Bearer <apiKey>`
- Device headers: `X-Device-Id`, `X-Device-Key`
- Content type: `application/json`
- Every heartbeat and event includes a stable `eventId`.
- A retry sends the exact same body and the same `eventId`.

## Event Envelope

```json
{
  "schemaVersion": "1.0",
  "firmwareVersion": "0.1.0",
  "eventId": "evt_1716900000000_abcd1234",
  "deviceId": "esp32_01",
  "deviceType": "clap_detector",
  "eventType": "sound.clap_detected",
  "payload": {
    "value": 1,
    "confidence": 0.95
  },
  "metadata": {
    "location": "living_room",
    "batteryLevel": 100,
    "signalStrength": -55
  },
  "timestamp": "2026-05-29T19:00:00Z",
  "source": "esp32_firmware_v1.0"
}
```

`timestamp` is optional until the device has a reliable clock. The backend uses
its receive time when it is absent. `payload.uptimeMs`, `payload.sequence` and
`eventId` preserve ordering and idempotency during the local MVP.

## ACK

```json
{
  "accepted": true,
  "eventId": "evt_1716900000000_abcd1234",
  "receivedAt": "2026-06-05T02:10:00Z",
  "mode": "real-backend"
}
```

The device removes an event from its retry queue only when:

- HTTP status is 2xx.
- `accepted` is `true`.
- The returned `eventId` matches the submitted event.

## Retry policy

```text
Attempt 1: immediate
Attempt 2: 500 ms
Attempt 3: 1000 ms
Next heartbeat cycle: normal interval
```

An event retry must never create a new `eventId`.

## Compatibility Notes

- Firmware `0.4.0-attention` sends heartbeat and
  `user.attention_started`.
- Audio remains outside the first physical validation.
- Simulator sends clap, motion, temperature and button events.
- Event Service accepts payload/metadata as object or JSON string through `EventDTO`.
- Future MQTT should preserve the same event envelope.
- Bidirectional commands are not active yet; actuator tools remain controlled abstractions.

## Audio Upload Event

Current firmware sends multipart WAV:

```text
POST /api/v1/bridge/esp32/audio
Content-Type: multipart/form-data

audio=esp32-audio.wav
schemaVersion=1.0
firmwareVersion=0.3.0
eventType=user.audio
contentFormat=wav
```

The backend can transcribe audio, but this flow is not part of the first
connection acceptance criteria.

## Audio Summary Event

Legacy firmware can use a button and analog microphone to send a safe summary:

```json
{
  "schemaVersion": "1.0",
  "firmwareVersion": "0.2.0",
  "deviceId": "esp32_01",
  "eventType": "user.audio_summary",
  "source": "esp32",
  "payload": {
    "message": "Recibi una grabacion desde el ESP32...",
    "durationMs": 4200,
    "sampleCount": 33600,
    "avgSignal": 2010,
    "avgAmplitude": 300,
    "peakToPeak": 1800,
    "transcriptionAvailable": false
  },
  "metadata": {
    "source": "esp32",
    "transport": "http",
    "input": "microphone",
    "location": "local_test",
    "signalStrength": -45
  }
}
```

The backend stores the last summary in `/api/v1/bridge/esp32/status` and sends the natural-language message to JARVIS.

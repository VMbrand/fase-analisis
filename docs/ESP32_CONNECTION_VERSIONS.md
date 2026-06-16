# ESP32 Connection Versions

## Goal

Keep firmware, event schema, backend API and future transports coordinated.

## Version 1: HTTP Events

Status: current.

- Transport: HTTP POST.
- Event endpoint through AI Gateway: `POST http://<host>:8087/api/v1/bridge/esp32/events`.
- Heartbeat endpoint: `POST http://<host>:8087/api/v1/bridge/esp32/heartbeat`.
- Message endpoint: `POST http://<host>:8087/api/v1/bridge/esp32/message`.
- Legacy event endpoint through Nginx: `POST http://<host>:8080/api/v1/events`.
- Direct Event Service endpoint: `POST http://<host>:8082/api/v1/events`.
- Header: `Content-Type: application/json`.
- Headers: `Authorization: Bearer <ESP32_API_KEY>`, `X-Device-Id`, `X-Device-Key`.
- Firmware file: `esp32/firmware/src/main.cpp`.
- Retry/offline queue: firmware `0.2.0` uses limited HTTP retries; persistent offline queue is future work.
- Current firmware event types: `device.heartbeat`, `user.audio`.
- Legacy firmware event types: `sound.clap_detected`, `user.message`.
- Audio status: firmware `0.3.0` uploads short WAV multipart to AI Gateway; STT uses OpenAI when available or mock fallback.

Example:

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

Limitations:

- API key is configured in firmware build and must match `.env`.
- Queue is volatile and lost on reset.
- Commands from backend to ESP32 are not active.
- MQTT is not implemented yet.

## Version 2: MQTT Events

Status: future.

Suggested topics:

```text
jarvis/v1/devices/{deviceId}/events
jarvis/v1/devices/{deviceId}/heartbeat
jarvis/v1/devices/{deviceId}/state/reported
```

Recommended message format: same event envelope as V1.

QoS:

- Events: QoS 1.
- Heartbeat: QoS 0 or 1.
- Critical state changes: QoS 1.

Auth:

- Per-device credentials.
- TLS where possible.
- Rotatable tokens/certificates.

Simulator compatibility:

- Simulator should support HTTP first.
- MQTT mode should reuse the same generated event payloads.

## Version 3: Bidirectional Commands

Status: future.

Suggested topics:

```text
jarvis/v1/devices/{deviceId}/commands
jarvis/v1/devices/{deviceId}/commands/{commandId}/ack
jarvis/v1/devices/{deviceId}/state/desired
jarvis/v1/devices/{deviceId}/state/reported
```

Requirements:

- Command ID and idempotency key.
- Device acknowledgment.
- Execution result event.
- Human confirmation for risky actions.
- Heartbeat with firmware/schema/backend version.
- Device shadow: desired state vs reported state.

## Compatibility Matrix

| Firmware | Event Schema | Backend API | Transport | Status | Compatibility |
|----------|--------------|-------------|-----------|--------|---------------|
| `0.3.0` | `1.0` | `/api/v1/bridge/esp32/audio` | HTTP multipart | current | compatible for heartbeat/WAV audio/STT/JARVIS response |
| `0.2.0` | `1.0` | `/api/v1/bridge/esp32/*` | HTTP | supported | compatible for heartbeat/audio summary/message via gateway |
| `0.1.0` | `1.0` | `/api/v1/bridge/esp32/*` | HTTP | supported | compatible for heartbeat/events/message via gateway |
| `esp32_firmware_v1.0` | `event_schema_v2` | `/api/v1/events` | HTTP | legacy | compatible for clap events |
| `simulator_v1.0` | `event_schema_v2` | `/api/v1/events` | HTTP | current | compatible for clap/motion/temp/button |
| `esp32_firmware_v2.0` | `event_schema_v2` | MQTT ingest | MQTT | future | planned |
| `esp32_firmware_v3.0` | `event_schema_v3` | MQTT commands + shadow | MQTT | future | planned |

## Validation Commands

```powershell
Invoke-WebRequest -UseBasicParsing http://localhost:8087/actuator/health
python tools\simulator\simulator.py clap esp32_01 1
python tools\simulator\simulator.py temp esp32_01 1
```

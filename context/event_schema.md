# JARVIS Event Schema

Version: 2.0 MVP#2

## Envelope

```json
{
  "eventId": "evt_1716900000000_abcd1234",
  "deviceId": "esp32_01",
  "deviceType": "clap_detector",
  "eventType": "temperature.changed",
  "payload": {},
  "metadata": {},
  "timestamp": "2026-05-28T22:00:00Z",
  "source": "simulator|hardware|ai_gateway|automation_service"
}
```

## Supported MVP#2 Event Types

| Event Type | Payload | Cognitive Use |
|------------|---------|---------------|
| `sound.clap_detected` | `confidence`, `frequency`, `amplitude` | Intent pattern analysis |
| `motion.detected` | `motionDetected`, `motionIndex`, `durationMs` | Occupancy and activity context |
| `temperature.changed` | `temperature`, `humidity`, `unit` | Climate automation |
| `distance.changed` | `distance`, `unit` | Presence/proximity automation |
| `button.pressed` | `button`, `pressType`, `durationMs` | Manual intent signal |
| `device.heartbeat` | `uptime`, `signalStrength`, `batteryLevel` | Device health |
| `automation.executed` | `ruleId`, `status`, `result` | Memory and audit learning |
| `ai.decision_made` | `decisionId`, `reasoning`, `riskLevel` | Long-term AI memory |

## Validation Rules

- `deviceId` must be stable and map to Device Service.
- `eventType` uses `domain.action` format.
- `payload` must be JSON object or JSON string accepted by current backend.
- All events are append-only.
- AI-generated events must identify `source=ai_gateway`.

## Natural Language Mapping Examples

| User Intent | Event Type | Condition |
|-------------|------------|-----------|
| "Si la temperatura supera 30 grados" | `temperature.changed` | `#payload.temperature > 30` |
| "Si alguien se acerca a menos de 50 cm" | `distance.changed` | `#payload.distance < 50` |
| "Si detecta movimiento fuerte" | `motion.detected` | `#payload.motionIndex > 0.7` |
| "Si escuchas un aplauso claro" | `sound.clap_detected` | `#payload.confidence > 0.8` |

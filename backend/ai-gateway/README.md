# JARVIS AI Gateway

MVP#2 cognitive layer for JARVIS.

This service is not a chatbot. It is a controlled orchestration layer that:

- Loads project context from `/context`.
- Maintains an initial short-term memory facade.
- Exposes hardware-decoupled tools.
- Validates tool calls with role and risk policies.
- Converts natural language automation intents into executable rule contracts.
- Exposes an MCP-compatible JSON-RPC facade for tools/resources/prompts.

## Port

`8087`

## Core Endpoints

| Endpoint | Purpose |
|----------|---------|
| `POST /api/v1/ai/chat` | Cognitive entry point for text/events/dashboard |
| `POST /api/v1/ai/automation/create-from-intent` | Natural language to automation JSON |
| `GET /api/v1/ai/tools/available` | List tool registry |
| `POST /api/v1/ai/tools/call` | Execute guarded tool |
| `GET /api/v1/ai/context` | List loaded context documents |
| `GET /api/v1/ai/context/{document}` | Read a context document |
| `POST /api/v1/ai/memory/query` | Query initial STM facade |
| `POST /mcp` | JSON-RPC MCP facade |

## Example

```bash
curl -X POST http://localhost:8087/api/v1/ai/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Si la temperatura supera 30 grados, activa el ventilador",
    "sessionId": "demo",
    "role": "OPERATOR"
  }'
```

## Safety Model

Read tools run without confirmation. Dangerous actuator tools require `confirmed=true` and sufficient role.

```json
{
  "name": "activate_relay",
  "arguments": {"deviceId": "esp32_01", "relayId": "fan", "durationMs": 300000},
  "role": "ADMIN",
  "confirmed": true
}
```

## Current Scope

This is the MVP#2 foundation. Provider calls are routed through a mock cognitive provider by default so the architecture can be validated without OpenAI/Gemini/Claude/Ollama credentials.

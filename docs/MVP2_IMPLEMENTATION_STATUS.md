# MVP#2 Implementation Status

Date: 2026-05-28
Project: JARVIS

Update: 2026-05-29

## Current Delta

- `ai-gateway` now has real provider adapters for OpenAI and Ollama.
- Provider fallback remains mock, but it clearly reports when no real AI provider is configured.
- `tools/jarvis-console` provides a visual local control surface for chat, provider status, tools, events, devices and Learning Lab.
- Basic tools now attempt real backend calls and return controlled `real`, `dry-run`, `simulated` or `failed` modes.
- Learning scaffold started inside `ai-gateway` with heuristic endpoints:
  - `GET /api/v1/learning/patterns`
  - `GET /api/v1/learning/suggestions`
  - `POST /api/v1/learning/feedback`
- ESP32 protocol/versioning documented in `docs/ESP32_CONNECTION_VERSIONS.md` and `context/esp32_protocol.md`.

## Still Partial

- `ai-service` provider clients remain scaffold/mock and are secondary to `ai-gateway` for MVP #2.
- Full backend stack compose still depends on database/service readiness; the minimum verified path is `ai-gateway` plus the visual console.
- Memory and learning feedback are still in-memory.
- Actuator tools are not connected to real hardware adapters.

## Decision

MVP#1 is considered functional and validated. Hardware development and MVP#1 improvements are out of scope.

MVP#2 begins with the AI Cognitive Layer.

## Implemented Foundation

- `backend/ai-gateway`: new Spring Boot microservice scaffold.
- AI provider abstraction with a default mock cognitive provider.
- Context loader for `/context`.
- Short-term in-memory memory facade.
- Tool registry and guarded tool executor.
- Role and permission model.
- Natural language automation compiler for simple threshold rules.
- MCP JSON-RPC facade for tools, resources, and prompts.
- MVP#2 SQL schema extension for AI memory, decisions, tool audit, and context snapshots.
- Context files for security policies, event schema, and tool definitions.

## AI Gateway Endpoints

```text
POST /api/v1/ai/chat
POST /api/v1/ai/automation/create-from-intent
GET  /api/v1/ai/tools/available
POST /api/v1/ai/tools/call
GET  /api/v1/ai/context
GET  /api/v1/ai/context/{document}
POST /api/v1/ai/memory/query
POST /mcp
```

## Cognitive Flow

```mermaid
flowchart TD
    User[Usuario / Dashboard / Evento] --> Gateway[AI Gateway]
    Gateway --> Context[Context Layer]
    Gateway --> Memory[Memory Layer]
    Gateway --> Tools[Tool Layer]
    Gateway --> NLU[Natural Language Automation]
    Tools --> Security[Action Validator]
    Security --> Backend[Backend Services]
    Backend --> EventBus[Event System]
    EventBus --> Hardware[Hardware Gateway / Simulator]
```

## Natural Language Automation Example

Input:

```text
Si la temperatura supera 30 grados, activa el ventilador.
```

Generated rule:

```json
{
  "condition": "{\"eventType\":\"temperature.changed\",\"expression\":\"#payload.temperature > 30\"}",
  "action": "{\"type\":\"activate_relay\",\"deviceId\":\"virtual_actuator_01\",\"relayId\":\"fan\",\"duration\":300000}"
}
```

## Next Implementation Steps

1. Replace mock provider with real provider adapters.
2. Persist STM/LTM in Redis/MySQL.
3. Wire tool executor to real backend HTTP clients.
4. Add audit logging persistence.
5. Add tests for NLU, RBAC, tool registry, and MCP facade.
6. Add AI Gateway to Docker Compose once build tooling is available.

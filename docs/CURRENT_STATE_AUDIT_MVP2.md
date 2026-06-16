# Current State Audit - MVP #2

Date: 2026-05-29

## What Works Really

- `backend/ai-gateway` runs as the current cognitive entry point.
- `POST /api/v1/ai/chat` works.
- OpenAI provider adapter is implemented in `ai-gateway`.
- Ollama provider adapter is implemented in `ai-gateway`.
- Mock fallback works and clearly reports missing real provider configuration.
- Context files are loaded from `/context`.
- Short-term memory works in process.
- Tool registry and RBAC validation work.
- JARVIS CLI works through `tools/jarvis-chat/chat.py`.
- JARVIS Console exists at `tools/jarvis-console`.
- Learning endpoints exist in `ai-gateway`.

## Documented But Not Fully Implemented

- MCP is exposed as a lightweight facade, not a full production MCP server.
- Gemini is documented/reserved, but not implemented in `ai-gateway`.
- Persistent STM/LTM memory is designed, but not implemented.
- Full autonomous learning is designed, but only heuristic scaffold exists.
- MQTT for ESP32 is designed, not implemented.
- Bidirectional ESP32 commands are designed, not implemented.

## Mock, Simulated Or Partial

- `ai-service` clients for OpenAI/Gemini/Ollama are still mock/TODO.
- Actuator tools are queued/simulated abstractions.
- Learning feedback is in memory.
- Simulator events are valid test inputs, but should be shown as simulated.
- Current firmware sends only HTTP clap events.

## Duplicated Or Inconsistent

- `README.md` and `STATUS.md` originally described AI real integration as future MVP #3, while `ai-gateway` now has real OpenAI/Ollama adapters.
- Root `docker-compose.yml` is older MVP #1 oriented.
- `deployment/docker-compose.yml` is the correct MVP #2 compose, but full backend service readiness still depends on database/security/build cleanup.
- `ai-service` and `ai-gateway` both mention provider abstraction; current product path should use `ai-gateway`.

## Compose Source Of Truth

Use:

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up --build ai-gateway
```

Root `docker-compose.yml` remains historical/base stack context.

## AI Service Decision

For this phase, `ai-gateway` is primary. `ai-service` should remain as a secondary/future provider proxy until its TODO clients are implemented and its Docker path is verified.

## ToolExecutor Reality

Current tools now attempt real backend calls:

- `get_system_status`: real gateway/service health checks.
- `get_last_events`: calls Event Service when available.
- `read_temperature`: calls Event Service for latest `temperature.changed`.
- `read_distance`: calls Event Service for latest `distance.changed`.
- `create_automation`: dry-run by default; real POST when `dryRun=false`.

If services are unavailable, tools return controlled `FAILED` or `NO_DATA`.

## ESP32 Contract

- Current firmware uses HTTP POST.
- Event contract is `EventDTO` / `event_schema.md`.
- Simulator sends a broader set of events than firmware.
- MQTT and bidirectional commands are future versions documented in `ESP32_CONNECTION_VERSIONS.md`.

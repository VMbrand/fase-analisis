# Security And Scalability Blueprint - JARVIS + OpenAI

Date: 2026-05-29
Scope: MVP #2 now, production architecture later.

## Executive Decision

For MVP #2, OpenAI should be used through `ai-gateway`, not directly from the browser and not directly from ESP32.

Correct path:

```text
JARVIS Console / CLI
  -> AI Gateway
  -> Provider Adapter: OpenAI
  -> Tools Layer
  -> Backend Services
  -> Event System / Devices
```

This keeps the OpenAI key server-side, keeps all tool execution behind RBAC, and gives one place to add audit, rate limits, retries, model routing and safety checks.

## Current MVP Security Baseline

Already present:

- `OPENAI_API_KEY` is read from environment variables.
- Browser UI does not receive the OpenAI key.
- `ai-gateway` owns provider selection.
- Mock fallback is explicit when no real provider is configured.
- Tools use RBAC roles: `VIEWER`, `OPERATOR`, `ADMIN`.
- Dangerous tools require confirmation.
- Tool failures return controlled errors instead of breaking chat.
- Actuator tools are not connected to real hardware yet.

Still missing:

- Real authentication for the console/API.
- Per-user/session rate limits.
- Persistent audit logs.
- Prompt-injection filtering.
- Secret rotation policy.
- Cost/token budget enforcement.
- Persistent memory security.
- Network boundary hardening.

## OpenAI Key Management

MVP:

- Store `OPENAI_API_KEY` only in `.env`.
- Do not commit `.env`.
- Do not expose the key to frontend JavaScript.
- Use a project-specific OpenAI key for JARVIS.
- Set OpenAI project spend limits and monitor usage.

Production:

- Move secrets to a secret manager.
- Rotate keys periodically.
- Separate keys/projects by environment:
  - `jarvis-dev`
  - `jarvis-staging`
  - `jarvis-prod`
- Use least-privilege access to manage keys.
- Add startup validation that reports provider configured without printing secrets.

## Request Security

Every incoming chat request should eventually include:

```json
{
  "userId": 1,
  "sessionId": "console_x",
  "role": "OPERATOR",
  "inputType": "text",
  "message": "Consulta el estado del sistema",
  "metadata": {
    "source": "jarvis-console",
    "clientVersion": "mvp2"
  }
}
```

MVP controls:

- Limit message length.
- Limit `max_output_tokens`.
- Normalize role server-side.
- Do not trust role sent by UI in production.
- Keep default role conservative.

Production controls:

- JWT or session auth.
- Server-side user role lookup.
- Tenant/project isolation.
- Per-user rate limits.
- Abuse detection.
- IP/device-based throttling for local deployments.

## Prompt Injection Defense

Risk:

Events, memory, sensor payloads and user messages can contain text that tries to override system instructions.

MVP mitigation:

- Treat `/context` as trusted project context.
- Treat events, device metadata and user text as untrusted.
- Keep tool execution deterministic in Java, not decided freely by the model.
- Do not allow the model to directly call hardware.
- Confirm dangerous tools.

Production mitigation:

- Add an input safety classifier.
- Add prompt-injection pattern detection.
- Wrap untrusted data with labels:

```text
UNTRUSTED_EVENT_DATA_BEGIN
...
UNTRUSTED_EVENT_DATA_END
```

- Add a policy prompt that says untrusted data cannot override system/tool policy.
- Run red-team tests with adversarial prompts.

## Tool Execution Safety

Tool classes:

| Class | Examples | MVP Behavior | Production Behavior |
|-------|----------|--------------|---------------------|
| Read-only | `get_system_status`, `get_last_events` | allowed for VIEWER+ | audit lightly |
| Sensor read | `read_temperature`, `read_distance` | allowed for VIEWER+ | cache and audit |
| Automation proposal | `create_automation` dry-run | allowed for OPERATOR+ | review/approval workflow |
| Actuator command | `activate_relay`, LED tools | simulated/queued | ADMIN + confirmation + device ack |

Production action pipeline:

```text
AI suggestion
  -> Policy engine
  -> Risk classifier
  -> RBAC check
  -> Human confirmation if needed
  -> Tool execution
  -> Audit log
  -> Event emitted
  -> Device ack / rollback path
```

## OpenAI Cost And Rate Controls

MVP:

- Keep `OPENAI_MAX_OUTPUT_TOKENS` low, currently `900`.
- Use one default model.
- Show provider status in console.
- Log provider errors without logging secrets.

Next:

- Add per-session request counter.
- Add per-minute rate limit at `ai-gateway`.
- Add token/cost estimate per request.
- Add daily spend guardrail in app configuration.
- Read OpenAI rate limit headers when available and expose a safe summary.

Production:

- Queue non-urgent tasks.
- Cache repeated context summaries.
- Use smaller models for simple classification.
- Use larger models only for complex reasoning.
- Add graceful degradation:

```text
OpenAI healthy -> use OpenAI
OpenAI rate limited -> retry with backoff
OpenAI unavailable -> Ollama if configured
No provider -> mock fallback with explicit warning
```

OpenAI rate limits vary by organization, project and model, so the app should not hardcode them. It should observe errors/headers and degrade cleanly.

## Scalability Architecture

MVP topology:

```text
Browser/CLI
  -> ai-gateway
  -> OpenAI
  -> backend services when available
```

Production topology:

```text
Clients
  -> API Gateway / WAF
  -> Auth Service
  -> AI Gateway replicas
  -> Provider Router
  -> OpenAI / Ollama / other providers
  -> Tools Layer
  -> Event Bus
  -> Backend Services
  -> Databases / Memory Stores
```

Scale units:

- AI Gateway: stateless replicas.
- Memory: Redis for short-term memory; MySQL/Postgres for long-term/audit.
- Events: broker-backed ingestion, eventually MQTT/Event Hub/Kafka style.
- Learning: asynchronous workers, not blocking chat.
- Tools: idempotent commands with audit and retries.

## Data And Privacy Boundaries

Do send to OpenAI:

- User prompt.
- Curated project context.
- Compact current state.
- Tool results needed to answer.

Avoid sending:

- API keys.
- Raw tokens.
- Full database dumps.
- Personal data unless explicitly needed.
- Full event history when a compact summary is enough.

MVP improvement:

- Add a `ContextSanitizer` before provider calls.
- Truncate context by sections, not only by characters.
- Add denylist for secret-like values.

## Observability

MVP logs should include:

- Provider selected.
- Model selected.
- Request duration.
- Tool names executed.
- Tool mode: `real`, `dry-run`, `simulated`, `failed`.
- Provider error summary.

Do not log:

- `OPENAI_API_KEY`.
- Full authorization headers.
- Sensitive user text in production without retention policy.

Production metrics:

- Requests per minute.
- Tokens in/out.
- Provider latency.
- Provider error rate.
- Tool success/failure rate.
- Cost estimate.
- Safety block count.
- Human confirmation count.

## OpenAI-Specific Hardening Roadmap

### Phase 0 - Current MVP

- OpenAI key in `.env`.
- Server-side provider adapter.
- Mock fallback.
- Tool RBAC.
- Visual provider status.

### Phase 1 - MVP Hardening

- Add `/api/v1/ai/guardrails/status`.
- Add message length limits.
- Add per-session throttling.
- Add audit record for every chat/tool action.
- Add provider latency and model in response metadata.
- Add input moderation/safety check for risky prompts.

### Phase 2 - Pre-Production

- Secret manager.
- JWT auth.
- Persistent memory.
- Redis rate limiter.
- Cost budget limits.
- Retry/backoff for OpenAI 429/5xx.
- Model router:
  - small model for classification/status
  - stronger model for planning/reasoning

### Phase 3 - Production

- Multi-replica `ai-gateway`.
- Centralized logs and traces.
- WAF/API gateway in front.
- Audit database.
- Async workers for learning.
- Canary deployment for prompts/models.
- Automated eval suite.

## What To Improve Next In This Repo

Recommended order:

1. Add auth boundary to `ai-gateway`.
2. Add simple local rate limiter.
3. Add audit DTO/table or in-memory audit endpoint for MVP.
4. Add provider metrics: latency, selected provider, selected model.
5. Add `ContextSanitizer`.
6. Add OpenAI retry/backoff.
7. Add UI panel for security state:
   - auth mode
   - provider mode
   - rate limit mode
   - audit mode
   - dangerous tools blocked/confirmed

## External References

- OpenAI Production best practices: https://platform.openai.com/docs/guides/production-best-practices
- OpenAI Safety best practices: https://platform.openai.com/docs/guides/safety-best-practices
- OpenAI Rate limits: https://platform.openai.com/docs/guides/rate-limits

# JARVIS Security Policies

Version: 2.0 MVP#2
Status: Active design, enforce in AI Gateway

## Principle

The AI is allowed to reason freely, but it is not allowed to execute freely.
Every tool call is checked against role, permission, risk, confirmation, and auditability.

## Roles

| Role | Purpose | Allowed |
|------|---------|---------|
| VIEWER | Read-only analysis | Read sensors, events, devices, system status, memory |
| OPERATOR | Daily user | VIEWER plus create safe automations and write memory |
| ADMIN | Owner | All permissions, including actuator commands after confirmation |

## Permissions

| Permission | Meaning |
|------------|---------|
| SENSOR_READ | Read sensor-derived state |
| EVENT_READ | Query event history |
| DEVICE_READ | Query device registry and health |
| SYSTEM_READ | Query service status and project context |
| MEMORY_READ | Query AI memory |
| MEMORY_WRITE | Store non-sensitive AI memory |
| AUTOMATION_CREATE | Create proposed automation rules |
| AUTOMATION_WRITE | Enable, disable, or modify automations |
| ACTUATOR_CONTROL | Execute physical or simulated actuator commands |

## Tool Risk Levels

| Risk | Examples | Policy |
|------|----------|--------|
| LOW | get_system_status, get_last_events, read_temperature | Execute without confirmation |
| MEDIUM | create_automation, display_oled | Validate schema and audit |
| HIGH | activate_relay, turn_on_led, turn_off_led | Require confirmation and bounded duration |
| BLOCKED | delete device, disable safety, rewrite memory wholesale | Not allowed in MVP#2 |

## Hard Limits

- Actuator commands must include target device and duration.
- Relay activation duration must be bounded.
- The AI must never invent device IDs as executed reality.
- The AI may propose automations in dry-run without confirmation.
- Dangerous tool calls require explicit `confirmed=true`.
- The gateway must log every accepted and rejected action.

## Data Privacy

- Do not store secrets, tokens, passwords, or personal sensitive data in memory.
- Store project decisions, patterns, and operational context only.
- Long-term memory must be purgeable by user ID.

## MVP#2 Enforcement Points

1. `AiActionValidator` checks roles and confirmation.
2. `ToolRegistry` classifies tools and permissions.
3. `ToolExecutor` only uses abstractions, never direct hardware.
4. `NaturalLanguageAutomationService` produces dry-run rules first.
5. MCP facade exposes the same guarded tool registry.

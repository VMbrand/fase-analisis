# Security Baseline - JARVIS MVP

## Principios

JARVIS aprende, sugiere y explica.
El backend valida.
El usuario controla.
El sistema audita.
El dispositivo ejecuta solo lo permitido.

## Marcos de referencia

Este MVP toma como guia:

- NIST Cybersecurity Framework 2.0.
- NIST AI Risk Management Framework.
- ISO/IEC 42001.
- OWASP API Security Top 10 2023.
- OWASP Top 10 for LLM Applications.
- ETSI EN 303 645.
- NIST Privacy Framework.

No es certificacion formal; es baseline de diseño.

## Controles MVP

| Area | Control actual |
|------|----------------|
| Secretos | `.env`, no claves en codigo |
| IA | OpenAI/Ollama solo desde backend |
| UI | No recibe claves IA |
| ESP32 | API key por dispositivo via `ESP32_API_KEY` |
| Tools | Allowlist en `ToolRegistry` |
| Roles | `VIEWER`, `OPERATOR`, `ADMIN` |
| Acciones peligrosas | Requieren confirmacion |
| Errores | Respuestas controladas |
| CORS | Localhost/127.0.0.1 para plataforma local |
| Logs | No imprimir secrets |
| Learning | Sugerencias, no ejecucion autonoma |

## Reglas de IA

- La IA nunca ejecuta hardware directamente.
- La IA puede proponer automatizaciones.
- El backend valida permisos y riesgo.
- El usuario o politica segura aprueba.
- El ESP32 solo ejecuta comandos permitidos.

## Riesgos principales

| Riesgo | Mitigacion MVP | Futuro |
|--------|----------------|--------|
| API key expuesta | `.env`, backend only | Secret manager |
| Prompt injection | Tools deterministicas | Sanitizer y evaluaciones |
| Accion fisica peligrosa | Confirmacion requerida | Policy engine + audit |
| ESP32 suplantado | API key por dispositivo | mTLS/certificados |
| Abuso de IA | Timeout/tokens | Rate limits/costos |
| Datos sensibles al modelo | Contexto limitado | Privacy filter |

## Endpoints publicos locales

```text
GET  /actuator/health
POST /api/v1/ai/chat
GET  /api/v1/ai/providers/status
GET  /api/v1/bridge/esp32/status
POST /api/v1/bridge/esp32/heartbeat
POST /api/v1/bridge/esp32/events
POST /api/v1/bridge/esp32/message
```

Los endpoints `POST /api/v1/bridge/esp32/*` requieren:

```text
X-Device-Id: esp32_01
X-Device-Key: <ESP32_API_KEY>
Authorization: Bearer <ESP32_API_KEY>
```

## Backlog de hardening

1. JWT o auth local para la consola.
2. Rate limiting por IP/session/device.
3. Audit log persistente.
4. Context sanitizer antes de OpenAI.
5. Circuit breaker/retry para OpenAI/Ollama.
6. Token/cost budget por usuario.
7. mTLS o tokens rotables para ESP32.
8. Separar red interna/externa con API Gateway.
9. Firmar comandos bidireccionales.
10. Persistir feedback y decisiones de Learning Lab.

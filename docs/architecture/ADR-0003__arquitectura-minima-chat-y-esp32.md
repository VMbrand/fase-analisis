# ADR-0003: arquitectura minima para chat y ESP32

Estado: Propuesta aceptada para el MVP

Fecha: 2026-06-04

## Contexto

El repositorio tiene servicios superpuestos y varias capacidades simuladas. El
objetivo inmediato es tener un chat durable y conectar un ESP32 sin acoplar el
hardware al proveedor de IA.

## Decision

Adoptar una estrategia de monolito modular operativo, sin reescritura inmediata:

- `jarvis-web`: experiencia cliente y consola interna.
- `ai-gateway`: API de conversaciones, orquestacion del agente y adaptadores de
  proveedores.
- MySQL: conversaciones, mensajes, ejecuciones y llamadas de herramientas.
- `device-service`: registro y estado del dispositivo durante la transicion.
- `event-service`: ingreso y consulta de eventos durante la transicion.
- `cognitaria-core-service`: negocio, pilotos, evidencia y conocimiento.

`ai-service` deja de ser parte del runtime objetivo porque sus proveedores son
mock y su responsabilidad ya esta cubierta por `ai-gateway`.

## Diagrama

```mermaid
flowchart LR
    UI[Jarvis Web] -->|HTTPS| GW[AI Gateway]
    GW --> CHAT[(Conversaciones MySQL)]
    GW --> AGENT[Orquestador Maximo]
    AGENT --> PROVIDER[Proveedor IA]
    AGENT --> TOOLS[Herramientas autorizadas]
    TOOLS --> DEV[Device Service]
    TOOLS --> EVT[Event Service]
    ESP[Maximo Node ESP32] -->|API key + event ID| GW
    GW --> DEV
    GW --> EVT
    CORE[Cognitaria Core] --> BUSINESS[(Datos de negocio)]
```

## Limites

### Frontend

- No conoce API keys de IA.
- No decide permisos de herramientas.
- No conserva el historial como fuente de verdad.
- Presenta estados humanos, no detalles internos de infraestructura.

### Conversaciones

- Una conversacion pertenece a un usuario.
- Un mensaje pertenece a una conversacion.
- El mensaje del usuario se persiste antes de invocar al proveedor.
- El resultado o error se persiste siempre.
- Un `idempotencyKey` evita envios duplicados.

### Agente

- Recibe un request interno estable.
- Puede consultar herramientas permitidas.
- Nunca devuelve razonamiento interno.
- Registra proveedor, modelo, duracion, estado y trazabilidad.

### ESP32

- Envia heartbeat y eventos versionados.
- Usa credencial propia.
- No llama proveedores de IA.
- No interpreta texto como comando fisico.
- Cada evento tiene ID idempotente.

## Contratos minimos

```text
POST   /api/v1/conversations
GET    /api/v1/conversations
GET    /api/v1/conversations/{conversationId}
PATCH  /api/v1/conversations/{conversationId}
DELETE /api/v1/conversations/{conversationId}
POST   /api/v1/conversations/{conversationId}/messages
GET    /api/v1/conversations/{conversationId}/messages
```

Compatibilidad temporal:

```text
POST /api/v1/ai/chat
```

El endpoint temporal puede delegar internamente al mismo orquestador, pero no es
la fuente de verdad del historial.

## Modelo minimo

- `chat_conversations`
- `chat_messages`
- `agent_runs`
- `agent_tool_calls`
- `chat_feedback` en una fase posterior

No se almacena razonamiento interno.

## Fases

1. Crear esquema y API de conversaciones.
2. Conectar el frontend a la API durable.
3. Persistir ejecuciones del agente y errores.
4. Aplicar identidad real y ownership.
5. Introducir contrato ESP32 v1.
6. Consolidar servicios duplicados.

## Consecuencias

Positivas:

- Historial recuperable y auditable.
- Menor acoplamiento.
- Datos aptos para analitica futura.
- Camino claro para el ESP32.

Negativas:

- Durante la transicion permanecen varios procesos.
- La autenticacion inicial seguira limitada a desarrollo hasta implementar el
  proveedor de identidad.
- El esquema Docker existente requiere correccion.


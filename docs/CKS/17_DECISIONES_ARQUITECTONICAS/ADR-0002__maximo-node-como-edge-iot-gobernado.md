# ADR-0002 Maximo Node como edge IoT gobernado

## Estado

Aprobada para diseno base

## Fecha

2026-06-02

## Responsables

- Responsable principal: Arquitecto IoT
- Revisores: Ingeniero Electronico, CTO, Arquitecto Cloud, Arquitecto de Software Enterprise, Especialista en Proteccion de Datos, Product Manager

## Contexto

Maximo Node debe conectar eventos fisicos con Maximo Core. El riesgo es tratarlo como un prototipo ESP32 permanente o permitir que el dispositivo tome decisiones empresariales sin gobierno. La plataforma necesita un nodo evolucionable, seguro y operable durante los proximos 5 anos.

## Decision

Definir Maximo Node como edge IoT gobernado por Cognitaria Core y Device Domain. El nodo captura senales, reporta telemetria, recibe comandos autorizados y ejecuta firmware seguro. No contiene la inteligencia empresarial final ni decide automatizaciones criticas por si solo.

## Alternativas consideradas

| Alternativa | Ventajas | Desventajas | Motivo de descarte |
|---|---|---|---|
| ESP32 MVP permanente | Bajo costo y velocidad | Seguridad limitada, poca gestion remota, dificil escalar | No soporta vision enterprise |
| Gateway industrial desde el inicio | Mayor robustez | Alto costo inicial, menor velocidad de validacion | Prematuro para MVP |
| Familia evolutiva Maximo Node | Escala progresiva y control de costo | Requiere disciplina de versiones | Seleccionada |

## Impacto

- Empresarial: convierte hardware en capacidad estrategica de Maximo Core.
- Tecnico: separa edge, Device Domain, Event Domain y Cognitaria Core.
- Financiero: permite iniciar con MVP y evolucionar a hardware comercial sin reescribir todo.
- Comercial: habilita pilotos y luego ofertas enterprise por perfil de nodo.
- Legal: limita datos sensibles en el borde y exige politicas de telemetria.
- Escalabilidad: prepara gestion de flotas, OTA y zero-touch provisioning.
- Roadmap: crea trayectoria clara a 5 anos.

## Consecuencias

- El firmware debe implementarse como maquina de estados explicita.
- OTA, seguridad y monitoreo deben planearse desde el inicio aunque se habiliten por fases.
- Device Domain debe madurar antes de ventas masivas.
- Las acciones fisicas requieren autorizacion y auditoria.

## Evidencias

| Evidencia | Ubicacion | Nota |
|---|---|---|
| Diseno Maximo Node IoT | docs/CKS/10_HARDWARE/HW-007__maximo-node-iot-architecture.md | Documento fuente |
| Plan provisioning WiFi | docs/PLAN_ESP32_PROVISIONING_WIFI.md | Base MVP existente |
| Reglas seguridad IoT | docs/SECURITY_IOT_RULES.md | Base seguridad existente |

## Seguimiento

| Accion | Responsable | Fecha |
|---|---|---|
| Definir hardware G1 para pilotos | Ingeniero Electronico | Por definir |
| Definir contrato de telemetria productivo | Arquitecto IoT / Arquitecto de Software Enterprise | Por definir |
| Definir estrategia OTA | CTO / Arquitecto Cloud | Por definir |


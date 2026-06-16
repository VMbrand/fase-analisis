# ADR-0001 Cognitaria Core como nucleo de coordinacion

## Estado

Aprobada para diseno base

## Fecha

2026-06-02

## Responsables

- Responsable principal: Arquitecto de Software Enterprise
- Revisores: CTO, Arquitecto Empresarial, Arquitecto de IA, Arquitecto IoT, Product Manager, Especialista en Proteccion de Datos

## Contexto

Maximo Core necesita un nucleo que coordine hardware, software, personas, procesos empresariales, eventos, automatizaciones, IA, conocimiento y auditoria. El riesgo principal es convertir ese nucleo en un microservicio prematuro o en un modulo que absorba responsabilidades de todos los dominios.

## Decision

Definir Cognitaria Core como bounded context de coordinacion empresarial, no como microservicio. El Core concentra reglas transversales, memoria operacional, politicas, decisiones, intenciones de accion y trazabilidad. Los dominios Device, Event, Automation, Customer, Business, AI, Knowledge, Audit e Integration conservan responsabilidades propias.

## Alternativas consideradas

| Alternativa | Ventajas | Desventajas | Motivo de descarte |
|---|---|---|---|
| Core como microservicio independiente desde el inicio | Despliegue aislado y frontera tecnica clara | Complejidad operativa prematura, distribucion innecesaria, riesgo de latencia y consistencia | Cognitaria Core es primero limite conceptual y de negocio, no unidad de despliegue obligatoria |
| Core como modulo que contiene todo | Velocidad inicial | Alto acoplamiento, perdida de escalabilidad, dificil evolucion | Contradice vision de plataforma escalable |
| Core como orquestador sin estado | Baja complejidad de persistencia | Pierde memoria operacional y trazabilidad | Maximo Core requiere memoria operacional |
| Core como bounded context de coordinacion | Coherencia DDD, escalabilidad gradual, trazabilidad | Requiere disciplina documental y tecnica | Seleccionada |

## Impacto

- Empresarial: preserva coherencia de Maximo Core como plataforma de memoria operacional e inteligencia aplicada.
- Tecnico: permite arquitectura modular escalable sin forzar microservicios prematuros.
- Financiero: reduce costos iniciales de operacion distribuida y mantiene camino para escalar.
- Comercial: facilita explicar Maximo Core como plataforma empresarial, no como coleccion de componentes.
- Legal: centraliza politicas de consentimiento, privacidad, auditoria y trazabilidad.
- Escalabilidad: separa telemetria, IA, integraciones y automatizaciones del estado core.
- Roadmap: habilita evolucion progresiva por dominios.

## Consecuencias

- El equipo debe mantener limites DDD y evitar que el Core absorba implementaciones especificas.
- Todo evento relevante debe tener correlacion.
- Las acciones automatizadas deben pasar por politicas del Core.
- IA queda como dominio asistente, no autoridad final para decisiones criticas.

## Evidencias

| Evidencia | Ubicacion | Nota |
|---|---|---|
| Diseno DDD Cognitaria Core | docs/CKS/09_ARQUITECTURA/ARQ-008__cognitaria-core-ddd.md | Documento fuente |

## Seguimiento

| Accion | Responsable | Fecha |
|---|---|---|
| Convertir mapa DDD en contratos de eventos y comandos | Arquitecto de Software Enterprise | Por definir |
| Derivar backlog tecnico por dominio | CTO / Product Manager | Por definir |
| Validar politicas de datos personales | Especialista en Proteccion de Datos | Por definir |


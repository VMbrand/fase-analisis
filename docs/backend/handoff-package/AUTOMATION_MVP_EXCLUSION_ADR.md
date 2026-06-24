# ADR: Automation Service Exclusion From MVP P0 Reactor

Fecha: 2026-06-15

## Estado

Aceptada para Gate 0 y MVP P0.

## Contexto

El build del reactor backend completo queda en estado `PARTIAL` porque `automation-service` falla durante compilacion por una referencia a:

```text
EventService.EventCreatedEvent
```

El roadmap actual congela Automation para MVP P0. La prioridad inmediata es estabilizar:

- ingestacion de eventos ESP32;
- heartbeat durable;
- persistencia en MySQL;
- consulta para dashboard;
- health checks;
- seguridad minima.

Automation no debe recibir eventos mediante Spring Events si `event-service` y `automation-service` corren como procesos separados. Los Spring Events son un mecanismo en memoria dentro del mismo proceso JVM y no constituyen transporte entre servicios.

## Decision

Excluir formalmente `automation-service` del reactor MVP P0 hasta que exista un contrato de integracion estable.

Esta decision no elimina codigo, no cambia POMs y no implementa funcionalidad nueva. El servicio se mantiene versionado dentro del baseline para no perder trabajo, pero no se usa como criterio bloqueante para el build MVP P0.

## Alcance de la exclusion

Queda excluido temporalmente de:

- build controlado MVP P0;
- pruebas de release MVP P0;
- demos del flujo ESP32 a dashboard;
- integracion con Learning Engine;
- transporte de eventos en tiempo real.

No queda autorizado:

- borrar `automation-service`;
- implementar transporte real en Gate 0;
- crear reglas de automatizacion nuevas;
- simular comunicacion interservicio con Spring Events;
- ocultar el fallo del reactor completo.

## Build controlado autorizado

Para Gate 0 y MVP P0, el build backend controlado debe incluir:

```text
shared
device-service
event-service
ai-gateway
user-service
cognitaria-core-service
```

Comando:

```powershell
.\mvnw.cmd -f backend\pom.xml -pl shared,device-service,event-service,ai-gateway,user-service,cognitaria-core-service -am test
```

## Consecuencias

### Positivas

- Permite cerrar baseline sin mezclar Automation con P0.
- Evita introducir integracion apresurada.
- Mantiene foco en el flujo critico ESP32 -> backend -> DB -> frontend.
- Hace explicito que el reactor completo aun no esta verde.

### Negativas

- El backend completo sigue `PARTIAL` mientras `automation-service` no compile.
- Automation no puede considerarse listo para MVP.
- Cualquier demo de automatizaciones debe declararse fuera de alcance.

## Criterios para reactivar Automation

### Ruta MVP simple

- contrato REST controlado;
- polling sobre eventos persistidos;
- job programado;
- outbox simple.

### Ruta escalable

- outbox pattern;
- broker real;
- RabbitMQ, Kafka, MQTT o bus equivalente;
- contrato versionado de eventos;
- pruebas de integracion.

## Condiciones minimas de retorno

- `automation-service` compila sin depender de clases internas de `event-service`.
- No se usan Spring Events como integracion entre procesos.
- Existe contrato claro de evento consumible.
- Existen pruebas minimas de recepcion o procesamiento.
- La integracion no ejecuta acciones autonomas sin reglas y supervision.

## Estado para Gate 0

Automation queda excluido formalmente del build MVP P0. Gate 0 puede avanzar como `PARTIAL CONTROLADO` si el baseline se versiona, el secret scan queda sin secretos reales y el build controlado MVP P0 pasa.

# Auditoria real de Cognitaria

Fecha: 2026-06-04

## Resumen ejecutivo

Cognitaria contiene piezas funcionales, pero actualmente mezcla tres productos:

1. Una plataforma IoT inicial basada en `device-service`, `event-service` y
   `automation-service`.
2. Un segundo backend de negocio llamado `cognitaria-core-service` que vuelve a
   implementar dispositivos y eventos.
3. Una capa experimental de IA dividida entre `ai-service` y `ai-gateway`.

La experiencia cliente visible en `frontend/jarvis-web` compila, pero la mayoria
de sus datos operativos siguen siendo datos semilla. El chat llama a
`ai-gateway`, aunque su historial durable solo existe en `localStorage` y la
memoria del backend desaparece al reiniciar el proceso.

La recomendacion es consolidar el MVP alrededor de:

- `frontend/jarvis-web` como unica aplicacion web.
- `ai-gateway` como backend for frontend del chat y orquestador del agente.
- MySQL como persistencia de conversaciones.
- `device-service` y `event-service` como contratos temporales para el ESP32.
- `cognitaria-core-service` reservado para negocio y validacion comercial,
  evitando que duplique dispositivos y eventos.

## Estado verificado

| Area | Estado | Evidencia |
|---|---|---|
| Frontend principal | Compila | `npm.cmd run build` genera `dist` correctamente |
| Chat cliente | Parcial | `modules/chat/CodexChat.tsx` y `useChatSession.ts` |
| Historial durable | No implementado | Solo `localStorage` en `useChatSession.ts` |
| Llamada real al agente | Implementada con fallback | `api/jarvisClient.ts` -> `POST /api/v1/ai/chat` |
| Memoria backend | Solo RAM | `ai-gateway/memory/MemoryService.java` usa `CopyOnWriteArrayList` |
| Proveedor OpenAI | Implementado en gateway | `OpenAiCognitiveProvider.java` |
| Proveedor Ollama | Implementado en gateway | `OllamaCognitiveProvider.java` |
| Servicio IA antiguo | Mock | `ai-service` devuelve respuestas mock en sus clientes |
| Dispositivos | Duplicados | `device-service` y `cognitaria-core-service` exponen `/api/v1/devices` |
| Eventos | Duplicados | `event-service` y `cognitaria-core-service` exponen `/api/v1/events` |
| Seguridad de usuario | No funcional | IDs hardcodeados y `permitAll` |
| Seguridad ESP32 | Parcial | `DeviceApiKeyValidator` existe en `ai-gateway` |
| Migraciones | No gobernadas | Flyway desactivado; scripts Docker de inicializacion |
| Pruebas frontend | Ausentes | No hay archivos test/spec |
| Pruebas backend | Muy limitadas | Cuatro pruebas en `cognitaria-core-service` |
| Build backend | No verificado | Maven no esta instalado en el entorno |
| Compose principal | Roto/desactualizado | Referencias a `deployment/nginx`, `frontend/dashboard` y `my.cnf` inexistentes |

## Hallazgos por severidad

### Critica

#### C-01: no existe aislamiento real entre usuarios

- Evidencia:
  - `frontend/jarvis-web/src/api/jarvisClient.ts` envia `userId: 1`.
  - `device-service` contiene varios TODO para obtener el usuario autenticado.
  - `cognitaria-core-service/platform/security/SecurityConfig.java` permite
    cualquier request.
  - `event-service/config/EventServiceSecurityConfig.java` permite lectura y
    escritura de eventos.
- Consecuencia: cualquier usuario o cliente podria acceder a datos ajenos cuando
  el sistema se publique.
- Recomendacion: no exponer el sistema a Internet hasta implementar identidad,
  ownership y autorizacion por recurso.

#### C-02: no hay persistencia real de conversaciones

- Evidencia:
  - El frontend guarda sesiones en `localStorage`.
  - `MemoryService` guarda mensajes en una lista dentro del proceso.
- Consecuencia: las conversaciones no pueden recuperarse desde otro dispositivo,
  se pierden al borrar datos del navegador o reiniciar el gateway y no forman una
  base confiable para analitica.
- Recomendacion: implementar conversaciones y mensajes en MySQL antes de ML,
  embeddings o memoria avanzada.

### Alta

#### A-01: responsabilidades duplicadas

- `ai-service` y `ai-gateway` representan dos entradas de IA.
- `device-service` y `cognitaria-core-service` representan dos registros de
  dispositivos.
- `event-service` y `cognitaria-core-service` representan dos almacenes de
  eventos.
- El frontend conserva componentes de una interfaz de chat anterior
  (`components/ChatWindow.tsx`, `Sidebar.tsx`, `RightDrawer.tsx`) junto al chat
  actual.

Consecuencia: contratos ambiguos, cambios duplicados y dificultad para saber cual
implementacion es la valida.

Decision recomendada:

- Mantener `ai-gateway`; retirar `ai-service` del runtime del MVP.
- Mantener temporalmente `device-service` y `event-service` para el nodo.
- Limitar `cognitaria-core-service` a negocio, pilotos, evidencia y conocimiento.
- Eliminar el frontend de chat anterior cuando se confirme que no tiene imports
  desde la aplicacion activa.

#### A-02: despliegue no reproducible

- `docker-compose.yml` referencia:
  - `deployment/nginx/nginx.conf`, inexistente.
  - `frontend/dashboard/Dockerfile`, inexistente.
  - `deployment/mysql/my.cnf`, inexistente.
- No incluye `06-cognitaria-core-foundation-schema.sql`.
- Flyway esta desactivado en los servicios.

Consecuencia: un entorno nuevo no puede levantarse de forma confiable y el
esquema depende del orden manual de scripts.

#### A-03: el orquestador decide herramientas por palabras clave

`AiOrchestratorService` busca palabras como `estado`, `evento`, `temperatura` o
`distancia`. Ademas fija `esp32_01` en varias llamadas.

Consecuencia: falsos positivos, imposibilidad de seleccionar un dispositivo real
y comportamiento dificil de evaluar.

Recomendacion: mantener esta logica solo como compatibilidad temporal y mover la
seleccion de herramientas a un contrato explicito, autorizado y testeable.

#### A-04: razonamiento interno expuesto

`AiChatResponse` incluye `reasoning` y el frontend lo modela.

Consecuencia: fuga de detalles internos del proveedor y contrato inestable.

Recomendacion: eliminar `reasoning` de la respuesta publica. Guardar solo
metadatos operativos permitidos, nunca cadenas de razonamiento.

### Media

#### M-01: interfaz administrativa principalmente simulada

`AdminMode.tsx` consume `platformSeed.ts`; varias rutas muestran `Roadmap` y
botones sin accion.

Recomendacion: reducir la navegacion a modulos funcionales o etiquetar el modo
como prototipo interno. No presentar botones sin comportamiento.

#### M-02: soporte y chat duplican la misma experiencia

`SupportPanel` vuelve a renderizar `CodexChat`.

Recomendacion: una sola ruta de chat con una accion para escalar a soporte
humano. Eliminar la duplicacion cuando exista ese flujo.

#### M-03: configuracion insegura para produccion

Hay usuarios y contrasenas de base de datos por defecto en YAML y Compose.

Recomendacion: permitir defaults solo para desarrollo local, validar secretos al
iniciar en perfiles no locales y evitar publicar puertos internos.

#### M-04: observabilidad incompleta

Existen Actuator y algunos IDs de traza en el bridge, pero no hay un contrato
transversal de correlacion, metricas de conversaciones ni auditoria persistente
del agente.

### Baja

- Nombres mezclados: Jarvis, Maximo, Maximo Core y Cognitaria.
- Archivos con texto mal codificado.
- Dependencias globales en el POM padre que se heredan en servicios que no las
  necesitan.
- Documentacion extensa con estados que ya no representan el runtime.

## Matriz declarado contra implementado

| Declaracion | Realidad |
|---|---|
| Memoria cognitiva | Memoria corta en RAM y tablas no conectadas al servicio |
| Machine learning | Esquemas y documentos; no existe pipeline productivo |
| Automatizaciones | CRUD parcial, acciones con TODO y dry-run en gateway |
| Dashboard operativo | Principalmente datos semilla |
| Microservicios escalables | Multiples servicios, pero contratos y ownership duplicados |
| Seguridad y RBAC | Clases iniciales; no hay autenticacion integral |
| Event sourcing | Tabla de eventos y snapshots; no se verifico reconstruccion de estado |
| Despliegue Docker | Archivos y rutas faltantes |

## Modulos que no deben ampliarse ahora

- `ai-service`.
- Laboratorio de IA visible.
- Learning service en memoria.
- Feature store.
- Automatizaciones fisicas.
- Streaming y WebSockets para chat.
- RAG y embeddings.
- Configurador visual de dispositivos.
- Metricas comerciales avanzadas.

## Prioridades

1. Persistir conversaciones y mensajes.
2. Definir un unico contrato de chat.
3. Eliminar `reasoning` de la API publica.
4. Implementar idempotencia al enviar mensajes.
5. Recuperar historial desde backend, no desde `localStorage`.
6. Establecer ownership de conversaciones.
7. Corregir el Compose del runtime real.
8. Definir contrato ESP32 v1 e idempotencia de eventos.
9. Consolidar servicios duplicados.
10. Agregar pruebas de integracion y seguridad.

## Lo que no debe desarrollarse todavia

- Machine learning entrenado con conversaciones.
- Memoria vectorial.
- Acciones autonomas sobre hardware.
- Multiagente.
- Aplicaciones moviles.
- Microservicios adicionales.
- Analitica avanzada antes de tener eventos y conversaciones confiables.


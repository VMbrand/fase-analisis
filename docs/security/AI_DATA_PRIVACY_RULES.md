# AI Data Privacy Rules - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Estado: reglas obligatorias previas a activar IA con datos reales

## 1. Proposito

Definir reglas de privacidad para cualquier uso de IA en Cognitaria. Complementa
`docs/ai/AI_SECURITY_RULES.md` y no modifica la decision de mantener Learning,
recomendaciones y automatizaciones congeladas.

## 2. Reglas obligatorias

1. Frontend nunca llama directamente a proveedores IA.
2. ESP32 nunca llama directamente a proveedores IA.
3. AI Gateway es la unica salida IA recomendada para el MVP.
4. Identidad, rol, tenant y ownership se validan antes de construir contexto.
5. `X-User-Id` no es identidad confiable.
6. No se envian datos sensibles sin finalidad y consentimiento/base aprobada.
7. No se incluyen tokens, passwords, API keys o credenciales WiFi en prompts.
8. No se exponen ni almacenan razonamientos internos del modelo.
9. No se registran cuerpos crudos de proveedores.
10. Fallback queda desactivado por defecto si cambia privacidad o proveedor.
11. Mock/fallback debe etiquetarse; nunca ocultar degradacion.
12. Ninguna recomendacion se ejecuta automaticamente.
13. Tool calling critico permanece deshabilitado.
14. IA no cambia dispositivos, permisos, pagos, configuracion o datos criticos.
15. Seeds, mocks, RAM y localStorage no son contexto canónico.
16. Heartbeat volatil no es historial operacional confiable.
17. Audio permanece fuera del MVP.
18. Toda interaccion externa registra metadata minima, no secretos.

## 3. Estado real

- AI Gateway integra providers y chat, pero no tiene identidad global confiable.
- Conversation API guarda historial en MySQL e idempotencia.
- Las conversaciones no tienen tenant.
- `/api/v1/ai/chat` y `MemoryService` usan memoria volatil.
- `LearningService` guarda feedback en `CopyOnWriteArrayList`.
- Frontend guarda sesiones/mensajes en `localStorage`.
- Context, memory, tools, MCP y provider status tienen superficie expuesta.
- Errores OpenAI/Ollama/STT pueden incorporar cuerpos crudos.
- `ai-service` duplica providers y queda legacy/congelado.
- Fallback/mock puede ocultar una degradacion.

## 4. Datos permitidos para IA

Solo despues de autorizacion:

| Contexto | Contenido permitido | Condicion |
|---|---|---|
| Usuario | ID interno seudonimo, idioma, rol | Derivado del principal |
| Tenant | ID interno y politica aplicable | Membership vigente |
| Dispositivo | Estado simple del dispositivo propio | Ownership confirmado |
| Eventos | Tipo, fecha y resumen normalizado | Device/tenant autorizado |
| Piloto | Objetivo, estado y metricas aprobadas | Rol y finalidad |
| Evidencia | Metadatos o extracto redactado | Clasificacion y permiso |
| Chat | Ventana minima de conversacion propia | Retencion y consentimiento |
| Soporte | Resumen necesario para el caso | Sin adjuntos completos por defecto |
| Comercial | Datos aprobados y minimizados | Finalidad explicita |

El contexto se construye server-side. El cliente no puede declarar su tenant,
rol, dispositivos ni permisos.

## 5. Datos prohibidos para IA

- Tokens, passwords, secrets, API keys y connection strings.
- Credenciales WiFi o claves de dispositivos.
- Datos de otros clientes o conversaciones.
- Documentos privados completos si un extracto basta.
- Logs crudos, stack traces y cuerpos de error.
- Datos sensibles sin autorizacion explicita.
- Audio o voz en el MVP.
- Datos de menores sin revision juridica especifica.
- Seeds/mocks presentados como hechos.
- Memoria RAM como fuente historica.
- Prompts del sistema internos y razonamiento interno.
- Datos cuyo consentimiento fue revocado.
- Información marcada para supresion, reclamo o bloqueo.

## 6. Redaccion y anonimizacion

Antes de proveedor externo:

1. clasificar el dato;
2. verificar finalidad y consentimiento;
3. eliminar secretos mediante denylist estructurada;
4. sustituir nombres, emails, telefonos e IDs externos;
5. excluir campos no necesarios;
6. limitar historial y tamaño;
7. registrar version de politica de redaccion;
8. bloquear la solicitud si no puede sanearse con certeza.

La seudonimizacion mantiene un vinculo reversible y sigue siendo dato personal.
La anonimizacion debe documentar metodo, riesgo de reidentificacion y evidencia
de validacion.

## 7. Proveedores externos

### Configuracion

- API keys solo en variables/secret store.
- `AI_PROVIDER`, modelo y proveedores permitidos se gobiernan por ambiente.
- Proveedores externos deshabilitados por defecto en test con datos reales.
- No registrar variables sensibles ni incluirlas en health/status.
- Rotar claves y limitar permisos/cuota.

### Ejecucion

- Timeout estricto.
- Rate limit por usuario y tenant.
- Limite de tokens y tamaño.
- Model allowlist.
- Sin fallback silencioso.
- Contrato y ubicacion de tratamiento revisados antes de datos personales.
- Auditoria de proveedor/modelo, no del secreto.

### Errores

- No retornar cuerpo crudo del proveedor.
- Mapear a codigo interno: `AI_TIMEOUT`, `AI_RATE_LIMITED`,
  `AI_PROVIDER_UNAVAILABLE`, `AI_RESPONSE_BLOCKED`.
- No devolver HTTP 200 para fallo.
- Correlation ID en cliente y detalle restringido en logs.

## 8. Historial y retencion

Historial canónico candidato:

- `chat_conversations`;
- `chat_messages`;
- `agent_runs`;
- `agent_tool_calls`, solo con payload redactado;
- `chat_feedback`, cuando exista API y ownership seguro.

Requisitos faltantes:

- tenant;
- finalidad/consentimiento;
- retencion;
- sensibilidad;
- acceso y exportacion;
- supresion/bloqueo;
- auditoria de lectura/descarga;
- redaccion de tool payloads.

No son historial canónico:

- `/api/v1/ai/chat`;
- `MemoryService`;
- `LearningService.feedbackMemory`;
- `localStorage`.

## 9. Separacion por modo

### Admin Mode

Puede ver estado de proveedor, uso, latencia y errores redactados dentro de su
scope. No ve prompts completos, secretos, datos cross-tenant ni razonamiento.

### Client Mode

Ve respuesta, historial propio y mensaje humano de error. No ve provider,
modelo, tokens, context document, tools, MCP, logs ni metadata interna.

## 10. Auditoria IA

Registrar:

- interaction/run ID y correlation ID;
- usuario, tenant, rol y finalidad;
- conversacion y mensaje referenciados;
- clases de contexto usadas, no contenido completo;
- politica de redaccion y consentimiento;
- provider/modelo;
- timestamp, latencia, resultado y error code;
- tools propuestas/ejecutadas;
- aprobacion humana cuando aplique.

No registrar:

- API key;
- prompt completo por defecto;
- razonamiento;
- audio;
- cuerpo crudo de error;
- datos sensibles no indispensables.

## 11. Checklist antes de activar IA

- [ ] JWT/OIDC activo.
- [ ] Tenant y ownership probados.
- [ ] Conversation API es namespace canónico aprobado.
- [ ] Historial durable validado tras reinicio.
- [ ] Consentimiento y finalidad definidos.
- [ ] Redaccion automatica y casos de bloqueo probados.
- [ ] Provider/model allowlist.
- [ ] Variables fuera del repo y logs.
- [ ] Fallback deshabilitado o aprobado.
- [ ] Errores normalizados.
- [ ] Rate limit por usuario/tenant.
- [ ] CORS y endpoints internos restringidos.
- [ ] Tools, MCP, Learning y audio bloqueados.
- [ ] Human-in-the-loop aplicado.

## 12. Fases

| Fase | Alcance | Gate |
|---|---|---|
| 0 | Documentacion y ADR | Aprobacion |
| 1 | Baseline Git, builds y secret scan | Runtime reproducible |
| 2 | Identidad, tenant y ownership | Pruebas negativas |
| 3 | Historial y errores seguros | Reinicio y redaccion |
| 4 | Un provider configurable | Consentimiento y allowlist |
| 5 | Contexto minimo | Linaje y minimizacion |
| 6 | Feedback durable | API/owner aprobado |
| 7 | Analitica supervisada | Datos limpios |

## 13. Que no activar

- Multiagente.
- RAG, embeddings o memoria vectorial.
- Fine-tuning con datos reales.
- Audio/STT productivo.
- Tool calling operativo.
- Automatizaciones o cambios de hardware.
- Recomendaciones automáticas.
- Fallback entre proveedores sin evaluacion.
- `ai-service` en paralelo con AI Gateway.

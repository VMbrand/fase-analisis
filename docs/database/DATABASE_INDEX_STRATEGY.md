# Database Index Strategy — Cognitaria / Maximo Core

## Control documental

| Campo | Valor |
|---|---|
| Estado | Recomendación; no implementada |
| Fecha de corte | 2026-06-14 |
| Motor | MySQL 8.0 |
| Alcance | Consultas e índices candidatos; no contiene DDL ejecutable |
| Dependencia | Canonicidad y ownership deben aprobarse antes de crear índices |

## 1. Propósito

Definir una estrategia de índices guiada por consultas reales para la memoria operacional, comercial, cognitiva y analítica. Las recomendaciones no autorizan cambios SQL. Cada índice deberá validarse con datos representativos, `EXPLAIN`, métricas de latencia y costo de escritura.

## 2. Principios

1. Crear un índice solo cuando responda a una consulta o restricción real.
2. Priorizar P0: dispositivos, heartbeat, eventos y conversaciones.
3. Evitar sobreindexar tablas de alta escritura.
4. Indexar claves foráneas y revisar que el orden de columnas soporte los filtros reales.
5. Usar timestamps junto con la clave de partición lógica: tenant, dispositivo, conversación o piloto.
6. Preferir índices compuestos sobre índices aislados de baja cardinalidad como `status`.
7. Aplicar la regla del prefijo izquierdo de MySQL.
8. Usar orden estable con un identificador como desempate para paginación por cursor.
9. Evitar `OFFSET` profundo en eventos, mensajes y auditoría.
10. No indexar indiscriminadamente JSON; primero definir campos consultables y normalizados.
11. No añadir índices a tablas congeladas hasta resolver su canonicidad.
12. Medir lecturas, escrituras, tamaño y selectividad antes de optimización masiva.

### 2.1 Estado de índices existente

- Las 88 tablas declaran al menos 291 índices o restricciones indexadas dentro de su definición.
- `events` ya tiene índices por dispositivo, tipo, fecha y combinaciones dispositivo/tipo/fecha.
- `schema.sql` agrega índices adicionales por dispositivo/fecha y tipo/fecha.
- Chat ya indexa conversación/fecha, usuario/actualización e idempotencia.
- El modelo comercial legacy ya incluye índices básicos por organización, piloto, contacto, fecha y estado.
- Existen numerosos índices aislados por `status`, privacidad o borrado lógico. Su utilidad debe medirse porque tienen baja cardinalidad.
- No se verificó el esquema físico ejecutado; estas observaciones provienen de scripts, no de `SHOW INDEX`.

## 3. Índices P0 recomendados

Las expresiones siguientes describen forma y orden conceptual. No son comandos SQL.

### 4.1 Dispositivos

| Consulta | Cobertura actual | Recomendación | Decisión |
|---|---|---|---|
| Detalle por `deviceId` | PK existente | Conservar | P0 |
| Dispositivos de un usuario | `userId` existente | Mantener mientras identidad sea provisional | P0 |
| Dispositivos por tenant y estado | Tenant no existe | Futuro `(organization_id, status, deleted_at, device_id)` | P0 después de identidad |
| Dispositivos con heartbeat vencido | Índices separados en `status` y `lastHeartbeat` | Evaluar `(status, lastHeartbeat, deviceId)` si el job offline lo usa | P0 |
| Lista por tipo | `deviceType` existente | Conservar solo si la consulta es real | P1 |

No crear un índice adicional sobre `deviceId`: la PK ya lo cubre.

### 4.2 Heartbeat

Ruta recomendada P0:

- El evento `device.heartbeat` se persiste en `events`.
- `devices.lastHeartbeat` es una proyección del último heartbeat aceptado.

| Consulta | Índice recomendado | Estado |
|---|---|---|
| Último heartbeat por dispositivo | Existente `(deviceId, eventType, createdAt)`; validar plan | Cubierto conceptualmente |
| Dispositivos offline por umbral | `(status, lastHeartbeat, deviceId)` o `(lastHeartbeat, deviceId)` según filtro real | Candidato |
| Serie de heartbeat por dispositivo | Existente `(deviceId, eventType, createdAt)` | Cubierto conceptualmente |
| Health estructurado futuro | `(device_id, checked_at, id)` en una tabla solo si ADR la aprueba | P1 futuro |

### 4.3 Eventos

| Consulta | Cobertura actual | Recomendación | Prioridad |
|---|---|---|---|
| Eventos recientes de un dispositivo | `(deviceId, createdAt)` adicional | Conservar y paginar por cursor | P0 |
| Eventos por dispositivo y tipo | `(deviceId, eventType, createdAt)` | Conservar | P0 |
| Eventos recientes por tipo | `(eventType, createdAt)` adicional | Conservar si dashboard lo usa | P0 |
| Evento idempotente por ID | PK `eventId` | Conservar | P0 |
| Feed global reciente | `createdAt` existente | Evaluar `(createdAt, eventId)` para orden estable | P0 |
| Eventos por tenant | No existe tenant | Futuro `(organization_id, created_at, event_id)` | P0 después de tenant |
| Eventos pendientes de proceso | `processedAt` no expresa estado | Definir primero modelo de procesamiento; no indexar aún | Pendiente |

El crecimiento de `events` debe revisarse antes de particionar. Particionamiento MySQL, FKs, retención y archivado requieren ADR y pruebas; no son una acción P0 automática.

### 4.4 Conversaciones

| Consulta | Cobertura actual | Recomendación | Prioridad |
|---|---|---|---|
| Conversaciones recientes por usuario | `(user_id, updated_at)` | Añadir ID como desempate al migrar si la paginación lo exige | P0 |
| Conversaciones por tenant/usuario | Tenant ausente | Futuro `(organization_id, user_id, updated_at, id)` | P0 |
| Conversaciones activas | `status` aislado | Preferir tenant/usuario/status/fecha si existe consulta | P0/P1 |
| Mensajes por conversación | `(conversation_id, created_at)` | Conservar; cursor con `id` si es necesario | P0 |
| Idempotencia de mensajes | Unique `(conversation_id, idempotency_key)` | Conservar; impedir múltiples `NULL` según contrato | P0 |
| Ejecuciones de agente | `(conversation_id, created_at)`, uniques de mensaje y trace | Conservar | P0 |
| Feedback por mensaje/usuario | Unique `(message_id, user_id)` | Conservar | P2 |

No indexar contenido completo del chat en el MVP. La búsqueda full-text requiere caso de uso, política de privacidad y ADR.

### 4.5 Identidad y auditoría

| Consulta | Cobertura actual | Recomendación | Prioridad |
|---|---|---|---|
| Login por email | Unique email más índice duplicado `idx_email` | Revisar y retirar duplicidad solo mediante migración aprobada | P0 |
| Token por hash | `tokenHash` indexado; token plano unique | Migrar consultas solo a hash y eliminar token plano en fase aprobada | P0 |
| Auditoría por actor y fecha | Índices separados | Candidato `(userId, createdAt, logId)` | P0 |
| Auditoría por entidad y fecha | `(entityType, entityId)` sin fecha | Candidato `(entityType, entityId, createdAt, logId)` | P0 |
| Auditoría por correlation ID | Campo ausente en `audit_logs` | Añadir campo antes del índice | P0/P1 |
| Sesiones por usuario/estado | Tabla ausente | Definir contrato de identidad antes de indexar | P0 |

## 4. Índices P1/P2

### 4.1 Índices comerciales P1

| Consulta | Módulo consumidor | Tabla candidata | Filtros/orden | Índice recomendado | Observación |
|---|---|---|---|---|---|
| Prospectos por estado y fecha | Admin/Validación | `organizations` | status, deleted, created | `(status, deletedAt, createdAt, organizationId)` | Validar selectividad de status |
| Contactos de organización | Clientes | `customer_contacts` | organization, deleted | `(organizationId, deletedAt, contactId)` | Ya existe prefijo de organización |
| Entrevistas por organización | Entrevistas | `customer_interviews` | organization, fecha | `(organizationId, interviewDate, interviewId)` | Reemplaza paginación por offset |
| Dolores por organización/categoría | Validación | `pain_points` | organization, category, severity | `(organizationId, category, severity, painPointId)` | Solo si se filtra así |
| Pilotos por organización/estado | Pilotos | `pilot_projects` | organization, status, deleted | `(organizationId, status, deletedAt, pilotId)` | Índice actual solo por organización |
| Pilotos por dispositivo | Pilotos/IoT | `pilot_projects` | installedDeviceId, status | `(installedDeviceId, status, pilotId)` | FK ya indexada por dispositivo |
| Métricas cronológicas | Pilotos | `pilot_metrics` | pilot, metric, measured | `(pilotId, metricName, measuredAt, metricId)` | Índice actual omite fecha |
| Evidencias de una entidad | Evidencias | `project_evidence` | type/id/status/fecha | `(relatedEntityType, relatedEntityId, status, createdAt, evidenceId)` | Referencia polimórfica |
| Cartas por organización/estado | Cartas | `letters_of_intent` | organization, status | Existente `(organizationId, status)` | Conservar |
| Cartas próximas a expirar | Cartas | `letters_of_intent` | status, expiresAt | Candidato `(status, expiresAt, letterId)` | Si existe alerta |
| Métricas Fondo Emprender | Reportes | Fuentes comerciales | tenant, estado, fecha | Índices de tablas fuente, no del view | No contar seeds |

Si una ADR elige `core_*`, los índices equivalentes deberán aplicarse al modelo canónico elegido, no a ambos conjuntos.

### 4.2 Índices cognitivos P1/P2

| Consulta | Tabla candidata | Índice recomendado | Prioridad |
|---|---|---|---|
| Observaciones por fuente | `learning_observations` | `(sourceEntityType, sourceEntityId, createdAt, observationId)` | P2 |
| Cola de revisión por tenant | `learning_observations` | `(organizationId, reviewed, createdAt, observationId)` | P2 |
| Feedback por tenant y fecha | `feedback_events` | `(organizationId, createdAt, feedbackId)` | P1/P2 |
| Feedback por fuente | `feedback_events` | `(sourceType, sourceEntityType, sourceEntityId, createdAt)` | P2 |
| Knowledge por tipo/fecha | `knowledge_items` | `(knowledgeType, createdAt, knowledgeId)` | P2 |
| Insights por estado | Modelo pendiente | `(organization_id, status, created_at, id)` | P2 después de ADR |
| Recomendaciones por estado | Modelo pendiente | `(organization_id, status, created_at, id)` | P2 después de ADR |
| Revisión por actor/fecha | Modelo pendiente | `(reviewed_by, reviewed_at, id)` | P2 |

No crear índices en `core_learning_*` y `cle_*` mientras permanezcan congeladas.

### 4.3 Índices analíticos P2/P3

| Consulta | Tabla existente | Índice actual/recomendado | Estado |
|---|---|---|---|
| Dataset por nombre/versión | `ml_datasets` | Unique existente | Congelado |
| Feature por dataset/nombre | `ml_features` | `(datasetId, featureName)` existente | Congelado |
| Valor de feature por entidad/tiempo | `fs_feature_values` | `(entityType, entityId, featureTimestamp)` existente | Congelado |
| Valor por feature/tiempo | `fs_feature_values` | `(featureId, featureTimestamp)` existente | Congelado |
| Materialización por dataset/versión | `fs_dataset_materializations` | Unique existente | Congelado |
| Métrica por entidad/periodo | `metric_values` | `(entityType, entityId, periodStart)` existente | Congelado |
| Auditoría de calidad | `data_quality_checks` | índices por check, entidad, estado y tabla | Congelado |
| Experimentos por estado | `cle_model_experiments` | `(status)`, `(created_at)` separados | No ampliar |

Las tablas analíticas no deben optimizarse antes de tener pipeline, volumen y consultas reales.

## 5. Consultas esperadas

| Consulta | Módulo consumidor | Tabla | Filtros | Índice recomendado | Prioridad |
|---|---|---|---|---|---|
| Ver mi dispositivo | Client Mode | `devices` | tenant, owner, device ID | PK + ownership/tenant | P0 |
| Ver última conexión | Client/Admin | `devices` | device ID | PK; `lastHeartbeat` como dato proyectado | P0 |
| Eventos recientes | Admin | `events` | tenant/device/type/time | Compuestos existentes más tenant futuro | P0 |
| Dispositivos offline | Admin/job | `devices` | status/lastHeartbeat | `(status, lastHeartbeat, deviceId)` | P0 |
| Historial de chat | Client/Admin autorizado | `chat_messages` | conversation/time | Existente conversación/fecha | P0 |
| Lista de conversaciones | Chat | `chat_conversations` | tenant/user/time | Índice futuro tenant/user/fecha | P0 |
| Pilotos activos | Admin/Fondo | `pilot_projects` | organization/status | Organización/estado/deleted | P1 |
| Evidencias validadas | Admin/Fondo | `project_evidence` | entidad/status/fecha | Entidad/status/fecha | P1 |
| Cartas firmadas | Admin/Fondo | `letters_of_intent` | organization/status/date | Existente más fecha si se mide | P1 |
| Entrevistas por periodo | Admin/Fondo | `customer_interviews` | organization/date | Organización/fecha | P1 |
| Observaciones por revisar | Learning futuro | Modelo aprobado | tenant/status/time | Tenant/estado/fecha | P2 |
| Auditoría de actor | Seguridad | `audit_logs` | actor/time | Actor/fecha | P0/P1 |

### 5.1 Estrategia para tablas de alto crecimiento

### Eventos y mensajes

- Paginación por cursor.
- Retención aprobada y archivado antes de particionar.
- Evitar índices redundantes que multipliquen costo de ingestión.
- Medir tamaño por tenant, dispositivo y día.
- Mantener payload fuera de índices.
- Considerar particionamiento solo después de ADR, pruebas de FK y restauración.

### Auditoría

- Append-only.
- Índices por actor, entidad, tenant y fecha.
- Separar payload sensible de metadatos consultables.
- Retención de largo plazo sujeta a revisión legal.

### Métricas y features

- No almacenar agregados duplicados sin fuente/hash.
- Materializaciones con versión y cutoff.
- Archivar antes de escalar a warehouse; no crear warehouse todavía.

## 6. Riesgos

| Riesgo | Impacto | Mitigación documental |
|---|---|---|
| Índices duplicados | Escrituras más lentas y espacio innecesario | Comparar `SHOW INDEX` y consultas antes de migrar |
| Índices de baja cardinalidad | Poco beneficio | Combinar estado con tenant/fecha cuando la consulta lo exija |
| Sobreindexar `events` | Reduce capacidad de ingestión | Mantener solo rutas P0 medidas |
| Falta de tenant | Consultas inseguras y escaneos amplios | Tenant antes de exposición multi-cliente |
| Offset profundo | Latencia creciente | Cursor por fecha + ID |
| JSON no indexado | Filtros costosos | Normalizar solo campos de consulta autorizados |
| Particionamiento prematuro | Complejidad con FKs y operación | ADR, benchmark y restore test |
| Retención ausente | Crecimiento ilimitado | Política legal y jobs auditables |
| Optimizar tablas congeladas | Consolida arquitectura duplicada | Esperar ADR de canonicidad |

## 7. Validación requerida antes de implementar

1. Levantar una copia reproducible del esquema.
2. Ejecutar `SHOW INDEX` para comparar scripts con la base real.
3. Capturar consultas reales del backend y frontend.
4. Definir cardinalidad y volumen esperado.
5. Ejecutar `EXPLAIN`/`EXPLAIN ANALYZE` con datos representativos.
6. Medir impacto de inserción.
7. Crear migración versionada.
8. Probar rollback operativo o forward fix y restauración.
9. Revisar privacidad de columnas indexadas.
10. Documentar resultado y owner.

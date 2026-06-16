# Database Migration Plan — Cognitaria / Maximo Core

## Control documental

| Campo | Valor |
|---|---|
| Estado | Plan propuesto; no ejecutado |
| Fecha de corte | 2026-06-14 |
| Motor objetivo del MVP | MySQL 8.0 |
| Herramienta recomendada | Flyway, sujeta a ADR |
| Restricción | No borrar, renombrar ni fusionar tablas en esta fase |

## 1. Propósito

Definir cómo evolucionar la base de datos sin romper datos, servicios, demos ni trazabilidad. El plan transforma una inicialización basada en scripts globales en migraciones pequeñas, versionadas, auditables y recuperables.

## 2. Estado actual

- MySQL 8.0 es el motor vigente.
- Existen ocho scripts con 88 `CREATE TABLE`.
- Los modelos legacy, enterprise, `core_*`, chat, AI, feature store y CLE se superponen.
- Los scripts se montan en `/docker-entrypoint-initdb.d`.
- La inicialización de MySQL solo procesa esos scripts cuando el directorio de datos está vacío.
- Flyway está en el `pom.xml`, pero aparece deshabilitado en `ai-gateway`, `event-service` y `cognitaria-core-service`; Compose también lo deshabilita.
- Hibernate usa `ddl-auto: validate` en servicios inspeccionados.
- `schema.sql` incluye seeds de usuarios y dispositivos.
- `seed.sql` es un directorio vacío.
- Los scripts 04 y 05 incluyen seeds de catálogos, features y políticas.
- No existe ownership final para todas las familias de tablas.
- Builds y Compose no están validados.
- No hay remote oficial ni baseline Git versionado.

## 3. Reglas de migración

1. No borrar tablas sin ADR, inventario de dependencias, backup y ventana aprobada.
2. No renombrar tablas/columnas sin compatibilidad temporal y plan de consumidores.
3. No alterar datos existentes manualmente sin ticket, script versionado y evidencia.
4. No usar Hibernate para crear o actualizar esquema en entornos compartidos.
5. Mantener `ddl-auto: validate` después de estabilizar migraciones.
6. Elegir una sola herramienta: Flyway o Liquibase.
7. Se recomienda Flyway porque ya existe como dependencia y configuración.
8. Las migraciones deben ser pequeñas, monotónicas e idempotentes cuando sea razonable.
9. MySQL puede hacer auto-commit de DDL; el rollback debe ser operacional, no asumirse transaccional.
10. Cada cambio requiere backup, prueba de restore y forward fix documentado.
11. Separar esquema, catálogos controlados, seed demo y datos reales.
12. No reescribir una migración aplicada; crear una nueva.
13. No ejecutar varios migradores de servicios concurrentemente sobre el mismo esquema.
14. Mientras exista una base compartida, un módulo/owner central de migraciones controla la secuencia.
15. Toda migración debe declarar dominio owner, sensibilidad y consumidores.
16. No cambiar MySQL por PostgreSQL; un cambio futuro de motor requiere ADR.

### 3.1 Estrategia recomendada de versionamiento

#### 3.1.1 Herramienta

**Recomendación:** Flyway.

Motivos:

- ya está declarado en el backend;
- encaja con migraciones SQL explícitas;
- facilita checksum, orden y tabla de historial;
- reduce la introducción de otra herramienta.

La decisión final debe registrarse en ADR. No se debe activar Flyway hasta validar el esquema real y construir un baseline seguro.

#### 3.1.2 Ubicación y ownership futuro

Propuesta conceptual:

- Un único módulo/directorio de migraciones para el esquema compartido del MVP.
- Owner: plataforma/database con aprobación del owner de dominio afectado.
- Los servicios consumen el esquema, pero no compiten ejecutando migraciones.
- A largo plazo, los bounded contexts pueden separar schemas o bases mediante ADR; no se hace ahora.

#### 3.1.3 Convención conceptual

Cada migración futura debe incluir:

- versión secuencial;
- nombre descriptivo;
- dominio;
- issue/ADR asociado;
- precondiciones;
- cambio forward;
- validación;
- estrategia de recuperación;
- impacto en datos;
- clasificación de privacidad.

No se definen nombres ejecutables ni archivos de migración en este documento.

## 4. Fases

### Fase 0 — Auditoría documental

**Objetivo:** establecer el mapa antes de tocar datos.

- Crear estos cuatro documentos.
- Confirmar 88 tablas y ocho scripts.
- Inventariar entidades, FKs, índices, views, procedures y seeds.
- Clasificar canónico, provisional, legacy, congelado y pendiente de ADR.
- No modificar SQL.

**Criterio de salida:** documentos aprobados por CTO y owners.

### Fase 1 — Baseline Git

**Objetivo:** asegurar trazabilidad de cualquier cambio futuro.

1. Revisar `.gitignore`.
2. Remover del alcance de Git secretos, volúmenes, dumps y `.env`.
3. Agregar Maven Wrapper.
4. Validar builds.
5. Crear commit base.
6. Configurar remote oficial.
7. Abrir rama P0 específica.

**Criterio de salida:** commit reproducible y remote protegido.

### Fase 2 — Baseline DB

**Objetivo:** conocer la realidad física, no solo los scripts.

1. Validar ambos Compose sin modificarlos inicialmente.
2. Crear una base desechable desde cero.
3. Registrar orden efectivo de scripts.
4. Capturar errores, warnings y tiempos.
5. Obtener dump de solo estructura.
6. Comparar tablas, columnas, FKs, índices, views y procedures con scripts.
7. Identificar drift entre entornos.
8. Confirmar encoding, collation, timezone y `sql_mode`.
9. Probar que JPA `validate` funciona para servicios activos.
10. Verificar que chat sobrevive reinicios.

**Criterio de salida:** inventario físico firmado y reproducible.

### Fase 3 — ADR de ownership

**Objetivo:** impedir nuevas duplicidades.

- Decidir tablas canónicas de dispositivos.
- Decidir tablas canónicas de eventos.
- Decidir Conversation API y tablas de chat.
- Decidir modelo comercial legacy frente a `core_*`.
- Decidir ownership de Learning.
- Clasificar `ai_*`, `fs_*`, `ml_*` y `cle_*` como retenidas, archivadas o futuras.
- Definir quién migra el esquema compartido.

**Criterio de salida:** ADRs aprobadas y matriz owner/escritura/lectura.

### Fase 4 — Migraciones versionadas

**Objetivo:** activar un historial formal sin recrear ni corromper la base.

1. Elegir Flyway o Liquibase mediante ADR.
2. Tomar backup y probar restauración.
3. Definir baseline para bases existentes.
4. No copiar ciegamente los ocho scripts como migraciones sobre una base ya poblada.
5. Registrar checksum del estado inicial.
6. Activar migrador en un solo punto controlado.
7. Mantener scripts actuales como evidencia histórica durante la transición.
8. Separar nuevos cambios en migraciones pequeñas.
9. Validar desde base vacía y desde copia con datos.

**Criterio de salida:** dos rutas verificadas: instalación limpia y upgrade.

### Fase 5 — Correcciones P0

**Objetivo:** estabilizar memoria operacional y conversación.

Orden recomendado:

1. identidad mínima y reemplazo de `X-User-Id`;
2. tenant/ownership mínimo;
3. credenciales sin token plano;
4. heartbeat durable;
5. eventos idempotentes y estables;
6. Conversation API segura;
7. campos de auditoría/correlation;
8. índices P0 medidos;
9. frontend conectado a datos reales.

Cada cambio se implementa con compatibilidad hacia atrás y prueba de datos.

### Fase 6 — Retención y anonimización

**Objetivo:** gobernar datos personales y crecimiento.

- Aprobar clasificación de datos.
- Aprobar finalidades y consentimientos.
- Definir retención por categoría y ambiente.
- Separar anonimización de seudonimización.
- Crear proceso de acceso, corrección, revocación y eliminación cuando aplique.
- Definir archivado de eventos y auditoría.
- Proteger backups con las mismas políticas.
- Validar que datos demo no contienen PII.

Las filas seed de `data_retention_policies` no se ejecutan como política legal hasta revisión jurídica.

### Fase 7 — Consolidación comercial

**Objetivo:** soportar validación y Fondo Emprender con una sola memoria.

- Migrar o mapear `core_*` hacia el modelo comercial aprobado.
- Conservar IDs y relaciones mediante tabla de correspondencia si hace falta.
- Distinguir `REAL`, `DEMO`, `SEED`, `IMPORT` y `DERIVED`.
- Validar cartas, pilotos, métricas y evidencias.
- Crear read models de Fondo Emprender desde fuentes canónicas.
- Reconciliar conteos antes de retirar escrituras duplicadas.

No eliminar tablas antiguas en esta fase; primero detener escrituras y observar.

### Fase 8 — Learning supervisado

**Objetivo:** habilitar únicamente observaciones reales revisadas.

- Aprobar owner y modelo canónico.
- Migrar fuentes y linaje.
- Exigir tenant, consentimiento, sensibilidad y revisión humana.
- Mantener recomendaciones sin ejecución.
- No activar ML, embeddings, RAG o automatización autónoma.

### Fase 9 — Analytical future

**Objetivo:** preparar analítica cuando existan datos limpios y suficientes.

- Elegir una sola familia de datasets/features.
- Definir calidad, cutoff y linaje.
- Materializar en entorno separado cuando el volumen lo justifique.
- Evaluar warehouse solo con caso de negocio y ADR.
- Mantener datos sensibles fuera de entrenamiento no autorizado.

### 4.1 Plan seguro para baseline

### Bases nuevas

1. Crear imagen/entorno desechable.
2. Ejecutar la cadena actual una vez para conocer el comportamiento.
3. Corregir fallos mediante futuras migraciones, no editando evidencia histórica sin decisión.
4. Probar la cadena Flyway desde cero.

### Bases existentes

1. Bloquear cambios manuales durante inventario.
2. Backup lógico y, si aplica, snapshot del volumen.
3. Dump de estructura y conteos.
4. Comparar con baseline aprobado.
5. Resolver drift caso por caso.
6. Marcar baseline solo después de verificar que representa el estado real.
7. Aplicar primera migración no destructiva.

### Entornos con datos demo

- Etiquetar el entorno como demo.
- No copiar a producción.
- No usar datos demo en reportes oficiales.
- Reemplazar credenciales y hashes de prueba.
- Mantener un proceso reproducible de reset sin afectar datos reales.

### 4.2 Separación seed, demo y real

### Estado actual

- `schema.sql` incluye usuarios y dispositivos de prueba.
- `04-feature-store-schema.sql` incluye catálogos y definiciones de features.
- `05-enterprise-data-foundation-schema.sql` incluye catálogos, tags y políticas de retención.
- `seed.sql` es una carpeta vacía.

### Modelo futuro

| Tipo | Uso | Ambiente permitido | Regla |
|---|---|---|---|
| Schema | Estructura versionada | Todos | Sin datos personales |
| Reference data | Catálogos controlados | Todos | Versionados y aprobados |
| Demo seed | Escenarios ficticios | Local/demo | Marcados y sin PII |
| Test fixtures | Pruebas automatizadas | Test | Aislados |
| Real data | Operación | Ambientes autorizados | Nunca en repo |
| Derived data | Métricas/learning | Ambientes autorizados | Linaje y consentimiento |

Campos o metadatos futuros deben identificar `data_origin` y ambiente cuando exista riesgo de mezcla.

### 4.3 Estrategia de datos y compatibilidad

### Expand and contract

Para cambios incompatibles:

1. **Expandir:** añadir estructura nueva sin retirar la anterior.
2. **Backfill:** copiar/transformar con lotes auditables.
3. **Dual read controlado:** comparar resultados, evitando dual write permanente.
4. **Cambiar consumidor:** desplegar servicio compatible.
5. **Observar:** medir errores y reconciliar.
6. **Contraer:** detener uso antiguo.
7. **Retirar:** solo con ADR, backup y periodo de seguridad.

Dual write simultáneo entre tablas duplicadas debe evitarse porque crea divergencia. Si es inevitable temporalmente, requiere outbox/idempotencia y reconciliación.

### Backfills

Todo backfill debe:

- ser reanudable;
- usar lotes;
- registrar rango y conteos;
- preservar IDs o mapearlos;
- validar checksums/conteos;
- no imprimir PII;
- tener límite de carga;
- separar errores para revisión;
- poder repetirse sin duplicar.

### 4.4 Backups y recuperación

### Requisitos mínimos

- Backup antes de cada migración.
- Cifrado en tránsito y reposo.
- Acceso limitado y auditado.
- Política de retención de backups aprobada.
- Copia separada del host primario.
- Prueba periódica de restauración.
- Inventario de secretos fuera del backup cuando corresponda.
- Evidencia de restore, no solo evidencia de backup.

### Decisiones pendientes

- RPO y RTO por ambiente.
- Frecuencia de backups.
- Retención legal y operacional.
- Procedimiento point-in-time recovery.
- Owner de restauración y comunicaciones.

### 4.5 Rollback y recuperación

No asumir `down migrations` automáticas para DDL MySQL.

La estrategia preferida es:

- migración compatible;
- feature flag cuando aplique;
- forward fix;
- restauración desde backup para corrupción grave;
- scripts de reconciliación;
- documentación del punto de no retorno.

Una migración destructiva futura requiere ensayo completo sobre una copia de datos.

## 5. ADRs requeridas

1. ADR de motor de base de datos: confirmar MySQL para MVP y criterios de revisión futura.
2. ADR de legacy frente a `core_*`.
3. ADR de ownership de dispositivos.
4. ADR de ownership de eventos.
5. ADR de ownership de conversaciones.
6. ADR de ownership del Learning Engine.
7. ADR de herramienta y owner de migraciones.
8. ADR de identidad, tenant y ownership.
9. ADR de datos demo frente a datos reales.
10. ADR de retención, anonimización y borrado.
11. ADR de heartbeat como evento + proyección o tabla especializada.
12. ADR de particionamiento/archivado de eventos cuando exista volumen.
13. ADR de auditoría y correlation IDs.
14. ADR de fuente canónica comercial y Fondo Emprender.

### 5.1 Campos obligatorios futuros

No todos aplican a todas las tablas. Deben evaluarse por dominio:

- `organization_id` o relación de tenant no ambigua;
- owner/subject ID;
- `created_at`, `updated_at`;
- `created_by`, `updated_by` o service actor;
- `deleted_at` para entidades mutables;
- estado controlado;
- `correlation_id`;
- `idempotency_key`;
- `data_origin`;
- clasificación de sensibilidad;
- consentimiento/finalidad;
- source ID/version/hash;
- revisor, estado y fecha de revisión;
- schema/version de payload.

## 6. Qué no hacer todavía

- Borrar tablas.
- Fusionar tablas.
- Renombrar columnas o prefijos.
- Cambiar MySQL.
- Activar varios migradores.
- Crear tablas productivas de ML.
- Crear particionamiento avanzado.
- Crear data warehouse.
- Conectar dashboards analíticos.
- Usar datos sensibles para IA.
- Convertir seeds en datos reales.
- Ejecutar políticas de borrado sembradas.
- Ampliar `ai-service`.
- Crear `learning-service`.
- Hacer dual write indefinido.
- Declarar la base validada sin levantar y comparar el esquema.

## 7. Matriz de implementación futura

| Orden | Acción | Dependencia | Resultado esperado |
|---:|---|---|---|
| 1 | Baseline Git | `.gitignore`, Wrapper, builds | Trazabilidad |
| 2 | Validar Compose/DB desechable | Docker disponible | Esquema físico conocido |
| 3 | ADRs de ownership | Documentos aprobados | Fuentes canónicas |
| 4 | Backup/restore test | Entorno DB | Recuperación demostrada |
| 5 | Activar migraciones versionadas | ADR Flyway/Liquibase | Upgrades reproducibles |
| 6 | Identidad/tenant | Contratos auth | Aislamiento |
| 7 | Heartbeat/eventos | Owners P0 | Memoria operacional |
| 8 | Conversation API segura | Identidad y privacidad | Chat durable confiable |
| 9 | Comercial/Fondo | ADR comercial | Evidencia trazable |
| 10 | Learning supervisado | Datos limpios/consentidos | Observaciones revisadas |
| 11 | Analítica | Volumen y caso real | Datasets gobernados |

## 8. Criterios de finalización por migración

Una migración no está terminada hasta que:

- fue revisada por owner de dominio y Database Architect;
- tiene backup y procedimiento de recuperación;
- pasó instalación limpia;
- pasó upgrade desde baseline;
- conserva o reconcilia datos;
- JPA valida;
- contratos consumidores siguen funcionando;
- índices fueron medidos;
- logs no exponen PII/secretos;
- documentación y ADR están enlazadas;
- existe evidencia en Git y CI.

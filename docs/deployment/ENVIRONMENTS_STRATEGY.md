# Environments Strategy — Cognitaria / Maximo Core

## Control documental

| Campo | Valor |
|---|---|
| Estado | Estrategia propuesta, no implementada |
| Fecha de corte | 2026-06-14 |
| Motor de datos MVP | MySQL 8.0 |
| Alcance | `local`, `local-demo`, `test`, `dev` y `cloud` |
| Restricción | No valida builds, Docker, perfiles ni despliegues |
| Owners | DevOps, Cloud Architecture, CTO, Security y owners de servicio |

## 1. Propósito

Definir cómo Cognitaria debe separar configuración, datos, acceso y criterios de aceptación entre desarrollo diario, demo local, pruebas automatizadas, integración compartida y demo cloud.

La estrategia evita que:

- un ambiente local se trate como cloud;
- los seeds se presenten como evidencia real;
- una respuesta HTTP implique que todo el sistema está saludable;
- secretos locales lleguen a Git;
- URLs `localhost` se filtren a cloud;
- servicios congelados se conviertan en dependencias obligatorias;
- una demo se promueva sin build, health check y commit identificable.

## 2. Estado actual resumido

- MySQL continúa como motor del MVP.
- Se auditaron 88 tablas; las migraciones no están versionadas.
- Docker Compose no fue validado ejecutablemente.
- Los builds backend y frontend no fueron ejecutados en esta fase.
- No existe Maven Wrapper.
- El remote Git no está configurado.
- No existe commit base del estado actual.
- Seeds, datos demo y datos reales aún requieren separación formal.
- `X-User-Id` continúa siendo una identidad insegura.
- El heartbeat no está validado como durable.
- IA avanzada, Learning y automatizaciones permanecen congeladas.
- Existen dos Compose divergentes.
- El Compose raíz incluye MySQL, `event-service`, `device-service` y `ai-gateway`.
- El Compose de `deployment` incluye componentes legacy y referencia `deployment/nginx/nginx.conf`, que no existe.
- Ningún Compose despliega conjuntamente frontend, Core e identidad.
- No existe Dockerfile para `frontend/jarvis-web`.
- No existen `docker-compose.override.yml` ni `.dockerignore`.
- Existe `.env` local y está ignorado por Git; no se inspeccionó su contenido.
- `.env.example` existe, pero cubre principalmente AI Gateway/ESP32 y no la matriz completa de ambientes.
- Solo `event-service` define perfiles Spring `dev`, `test` y `prod`.
- No existen perfiles uniformes `local`, `local-demo` o `cloud`.
- Los servicios usan puertos fijos y no están configurados de forma uniforme para `PORT`.
- Frontend usa actualmente `VITE_JARVIS_GATEWAY_URL`, `VITE_CORE_API_URL` y `VITE_DEV_USER_ID`.

## 3. Ambientes definidos

### 3.1 `local`

| Aspecto | Definición |
|---|---|
| Objetivo | Desarrollo diario, depuración y cambios rápidos controlados |
| Usuarios | Desarrolladores |
| Servicios | Solo los necesarios para la tarea; MySQL en Docker, backend y frontend locales |
| Base de datos | MySQL local/contenerizado, descartable y aislado |
| Datos permitidos | Fixtures sintéticos, seeds identificados y datos manuales ficticios |
| Datos prohibidos | PII real, secretos compartidos, dumps cloud y evidencia comercial real |
| Variables | Archivo `.env` local ignorado o variables de sesión |
| Perfil objetivo | `local`; actualmente no existe de forma uniforme |
| CORS | Solo orígenes locales explícitos |
| Logs | `DEBUG` selectivo; nunca secretos, tokens ni payloads sensibles |
| Health | Actuator por servicio y prueba de dependencia MySQL |
| Swagger | Permitido localmente si no expone secretos |
| Riesgos | Defaults inseguros, puertos ocupados, drift de configuración y dependencia de localhost |

Checklist:

- [ ] Rama y commit base identificados.
- [ ] `.env` ignorado y no staged.
- [ ] Java 21, Node/NPM, Docker y Maven Wrapper disponibles.
- [ ] MySQL saludable.
- [ ] Servicio objetivo compila y arranca.
- [ ] Health responde con dependencias mínimas.
- [ ] Frontend consume URLs configuradas.
- [ ] Logs no contienen secretos.
- [ ] Datos son sintéticos.

### 3.2 `local-demo`

| Aspecto | Definición |
|---|---|
| Objetivo | Mostrar un flujo estable sin depender de internet o cloud |
| Usuarios | Equipo Cognitaria, evaluadores y aliados en un equipo controlado |
| Servicios | MySQL, owners P0, frontend; Core solo cuando esté validado; AI opcional |
| Base de datos | MySQL local separada del desarrollo diario |
| Datos permitidos | Dataset demo sintético, determinista, realista y etiquetado |
| Datos prohibidos | Datos personales reales, seeds invisibles, credenciales reales |
| Variables | Configuración exclusiva de demo local |
| Perfil objetivo | `local-demo`; aún no existe |
| CORS | Frontend local concreto, no wildcard |
| Logs | `INFO`, con correlation ID y errores resumidos |
| Health | MySQL + cada servicio del guion + verificación funcional mínima |
| Swagger | Solo si forma parte de la demostración técnica y está controlado |
| Riesgos | Presentar mocks como reales, reset destructivo y dependencia de un proveedor IA |

Checklist:

- [ ] Build backend y frontend exitosos.
- [ ] Commit de demo identificado.
- [ ] Base demo recreable sin tocar datos locales importantes.
- [ ] Datos demo cargados por mecanismo reproducible.
- [ ] Frontend etiqueta cualquier mock restante.
- [ ] Dispositivo y eventos demo persistidos realmente.
- [ ] Pilotos/evidencias provienen de API real o se declaran no disponibles.
- [ ] Chat solo se muestra si historial durable fue probado.
- [ ] Guion, contingencia y reporte post-demo preparados.

### 3.3 `test`

| Aspecto | Definición |
|---|---|
| Objetivo | Pruebas automatizadas y reproducibles |
| Usuarios | CI y desarrolladores |
| Servicios | Unidad: ninguno externo; integración: dependencias efímeras |
| Base de datos | Aislada y efímera; MySQL/Testcontainers es el objetivo para compatibilidad |
| Datos permitidos | Fixtures sintéticos deterministas |
| Datos prohibidos | Secrets reales, APIs pagas, bases compartidas y datos demo manuales |
| Variables | Valores de prueba no sensibles |
| Perfil | `test`; solo `event-service` tiene uno y usa H2 actualmente |
| CORS | No aplica a unidad; orígenes de prueba explícitos en integración |
| Logs | Reducidos por defecto; detalle solo en fallo |
| Health | Pruebas de contexto y dependencias efímeras |
| Riesgos | H2 puede ocultar diferencias con MySQL, pruebas no existentes y fixtures divergentes |

Checklist:

- [ ] Pruebas no dependen de red externa.
- [ ] Base se crea y elimina automáticamente.
- [ ] No se reutiliza `.env` local.
- [ ] No se registran secretos.
- [ ] Se valida comportamiento MySQL para consultas/migraciones críticas.
- [ ] Resultados son repetibles.

### 3.4 `dev`

| Aspecto | Definición |
|---|---|
| Objetivo | Integración compartida previa a demo |
| Usuarios | Equipo técnico y producto |
| Servicios | Runtime P0 aprobado; servicios congelados excluidos por defecto |
| Base de datos | MySQL compartida exclusiva del ambiente |
| Datos permitidos | Demo sanitizada y datos técnicos sintéticos |
| Datos prohibidos | PII real no autorizada y copias de producción futura |
| Variables | Secret store o variables protegidas del ambiente |
| Perfil | `dev`; solo existe parcialmente en `event-service` |
| CORS | Dominios dev explícitos y localhost solo si está justificado |
| Logs | `INFO` con trazas temporales controladas |
| Health | Liveness, readiness y smoke tests |
| Swagger | Restringido al equipo |
| Riesgos | Configuración compartida sin identidad, datos de prueba persistentes y costos |

Checklist:

- [ ] Artefactos ligados a commit.
- [ ] Variables separadas de local/cloud.
- [ ] Migraciones o scripts validados.
- [ ] Smoke tests verdes.
- [ ] CORS y Swagger restringidos.
- [ ] Backup y reset controlado.
- [ ] Datos con origen `DEMO`/`TEST`.

### 3.5 `cloud`

| Aspecto | Definición |
|---|---|
| Objetivo | Demo remota temporal y controlada |
| Usuarios | Evaluadores, aliados y equipo autorizado |
| Servicios | Solo componentes requeridos por el guion aprobado |
| Base de datos | MySQL cloud/administrada o instancia temporal aprobada |
| Datos permitidos | Dataset demo sintético y sanitizado |
| Datos prohibidos | PII real, dumps locales, secrets en imágenes y seeds presentados como validación |
| Variables | Secret manager o configuración protegida del proveedor |
| Perfil objetivo | `cloud`; no existe actualmente |
| CORS | Solo URL exacta del frontend cloud |
| Logs | `INFO/WARN`, redacción activa, sin cuerpos sensibles |
| Health | Endpoint público mínimo y readiness interna |
| Swagger | Deshabilitado o protegido por decisión explícita |
| Riesgos | Exposición pública, costos, ausencia de auth/tenant, rollback y drift |

Checklist:

- [ ] Local build y local demo aprobados.
- [ ] Docker/runtime reproducible.
- [ ] Remote y commit base disponibles.
- [ ] Identidad y tenant mínimos implementados.
- [ ] TLS y secretos gestionados.
- [ ] CORS exacto.
- [ ] `PORT` soportado.
- [ ] Base MySQL con backup/restore.
- [ ] Health no revela detalles internos.
- [ ] Rollback y fecha de apagado definidos.

## 4. Variables por ambiente

Leyenda: `R` requerida, `O` opcional, `-` no usar. Los nombres marcados como **objetivo** aún pueden no estar implementados.

| Variable | local | local-demo | test | dev | cloud | Obligatoria | Sensible | Observaciones |
|---|---|---|---|---|---|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `local` objetivo | `local-demo` objetivo | `test` | `dev` | `cloud` | R | No | Perfiles no existen uniformemente |
| `PORT` | O | O | O | R según runtime | R | Cloud | No | Servicios usan puertos fijos actualmente |
| `DATABASE_URL` | O | O | O | O | Según proveedor | No directa | Sí | Puede requerir transformación a JDBC |
| `SPRING_DATASOURCE_URL` | R | R | R | R | R | R | Sí parcial | Nombre real usado por algunos servicios |
| `DB_HOST` | O | O | O | O | O | Según adapter | No | Modelo conceptual |
| `DB_PORT` | O | O | O | O | O | Según adapter | No | Default MySQL 3306 no debe hardcodearse en cloud |
| `DB_NAME` | R | R | R | R | R | R | No | Base separada por ambiente |
| `DB_USERNAME` / `SPRING_DATASOURCE_USERNAME` | R | R | R | R | R | R | Sí | No usar defaults cloud |
| `DB_PASSWORD` / `SPRING_DATASOURCE_PASSWORD` | R | R | R | R | R | R | Sí | Secret manager en dev/cloud |
| `JWT_SECRET` | Pendiente | Pendiente | Sintético | R futuro | R futuro | Tras auth | Sí | No existe autenticación real |
| `CORS_ALLOWED_ORIGINS` | R objetivo | R objetivo | Según prueba | R | R | R | No | No usar `*` en cloud |
| `AI_PROVIDER` | O | O | - | O | O | Si chat real | No | Nombre conceptual; actual usa `JARVIS_AI_DEFAULT_PROVIDER` |
| `OPENAI_API_KEY` | O | O | - | O | O | Según provider | Sí | Solo AI Gateway |
| `GEMINI_API_KEY` | O | O | - | O | O | Según provider | Sí | Solo AI Gateway; Gemini reservado |
| `ANTHROPIC_API_KEY` | - | - | - | - | Futuro | No | Sí | No implementada |
| `OLLAMA_BASE_URL` | O | O | - | O | O | Según provider | No | `localhost` no funciona automáticamente en cloud |
| `AI_GATEWAY_URL` | O objetivo | O objetivo | O | R | R | Según topología | No | Backend/service discovery |
| `DEVICE_API_KEY` | O objetivo | R demo | Sintético | R | R | Para dispositivos | Sí | Actual usa `ESP32_API_KEY` |
| `VITE_API_BASE_URL` | Objetivo | Objetivo | Test | R | R | Frontend | No | Variable objetivo general |
| `VITE_AI_GATEWAY_URL` | Objetivo | Objetivo | Test | R | R | Chat | No | Actual usa `VITE_JARVIS_GATEWAY_URL` |
| `VITE_JARVIS_GATEWAY_URL` | R actual | R actual | Test | R actual | R actual | Actual | No | Debe contener URL accesible por navegador |
| `VITE_CORE_API_URL` | R actual | R actual | Test | R actual | R actual | Actual | No | Core no está en Compose |
| `VITE_APP_MODE` | O objetivo | R objetivo | O | R | R | UX | No | `ADMIN`, `CLIENT` o modo aprobado |
| `VITE_ENABLE_MOCKS` | O objetivo | R=`false` salvo etiqueta | O | `false` | `false` | Gate demo | No | No existe actualmente |
| `VITE_ENV_NAME` | O objetivo | R objetivo | O | R | R | UI/telemetría | No | Debe hacer visible el ambiente internamente |
| `VITE_DEV_USER_ID` | Temporal | No confiable | Sintético | Prohibida | Prohibida | No | No | Hereda riesgo `X-User-Id` |

## 5. Reglas de configuración

### Secretos

- `.env` local permanece ignorado.
- `.env.example` puede versionarse únicamente con placeholders.
- Dev/cloud usan variables protegidas o secret manager.
- No subir secretos a Git, imágenes, documentación, issues, capturas o reportes.
- No imprimir secretos, URLs con credenciales ni cuerpos de proveedor en logs.
- Todo secreto expuesto debe revocarse; eliminarlo del archivo no es suficiente.

### Spring

- `application.yml` conserva defaults locales no sensibles.
- Cada perfil futuro define diferencias de ambiente, no lógica de negocio.
- `SPRING_PROFILES_ACTIVE` debe estar explícito en dev/cloud.
- `PORT` debe mapearse al puerto del servidor antes de usar plataformas PaaS.
- No habilitar Flyway hasta aprobar baseline y ADR.
- Swagger se habilita por ambiente, no globalmente.

### Frontend

- Variables públicas usan prefijo `VITE_`.
- Ninguna variable `VITE_` contiene secretos.
- La URL debe ser accesible desde el navegador, no un hostname interno de Docker.
- No usar fallback `localhost` en cloud.
- Los mocks deben ser configurables y visibles como demo.

### CORS

- Local: orígenes concretos `localhost`/`127.0.0.1` necesarios.
- Dev/cloud: lista exacta de dominios HTTPS.
- No usar wildcard en cloud.
- No permitir origen `null` en ambientes compartidos o públicos.
- CORS no reemplaza autenticación ni autorización.

### Datos

- `local`, `test` y `local-demo` no contienen PII real.
- Cada ambiente usa base y credenciales distintas.
- Datos demo se identifican como `DEMO`, no como validación real.
- Los 88 scripts actuales no constituyen una estrategia de migración.
- Un reset con eliminación de volumen solo se permite en ambientes descartables confirmados.

## 6. Puertos y topología observada

| Componente | Puerto actual | Estado de configuración |
|---|---:|---|
| MySQL | 3306 | Expuesto por ambos Compose |
| `device-service` | 8081 | Fijo |
| `event-service` | 8082 | Fijo |
| `automation-service` | 8083 | Fijo |
| `user-service` | 8084 | No incluido en Compose |
| `ai-service` | 8085 | Legacy; solo Compose amplio |
| phpMyAdmin | 8086 | Solo Compose amplio; no cloud público |
| `ai-gateway` | 8087 | Fijo |
| `cognitaria-core-service` | 8090 | No incluido en Compose |
| Vite dev | 5173 | Frontend local |
| Vite preview | 4173 | Preview local, no servidor cloud productivo |
| Nginx | 8080 host | Configuración referenciada ausente |

Los puertos fijos son aceptables localmente. Cloud requiere que cada proceso respete el puerto asignado o que exista un adapter explícito.

## 7. Health y readiness

Un health check válido debe distinguir:

- **liveness:** proceso responde;
- **readiness:** dependencias necesarias están disponibles;
- **functional smoke:** operación mínima del guion funciona.

No se considera saludable:

- HTTP 200 con error downstream;
- Actuator `UP` mientras MySQL o el owner requerido está caído;
- mock fallback presentado como proveedor real;
- endpoint de lista usado como health sin validar semántica;
- contenedor marcado healthy por una herramienta (`curl`/`wget`) ausente.

El endpoint público cloud debe ser mínimo. Detalles de componentes y métricas deben quedar restringidos.

## 8. Orden de madurez

1. **Local build:** backend y frontend compilan desde un commit limpio.
2. **Local Docker DB:** MySQL inicia de forma reproducible.
3. **Local backend:** owners P0 arrancan y validan JPA.
4. **Local frontend:** consume APIs configuradas y maneja errores.
5. **Local demo:** datos demo reales, health y guion reproducible.
6. **Docker runtime estable:** Compose canónico, imágenes y health validados.
7. **Dev compartido:** integración con secretos y datos aislados.
8. **Cloud demo:** TLS, CORS, auth, backup, rollback y reporte.
9. **Release:** artefacto promovido, no reconstruido de forma distinta.

No se salta un nivel por urgencia comercial. Una demo cloud con local inestable aumenta costo, exposición y pérdida de trazabilidad.

## 9. Decisiones pendientes

- Compose canónico.
- Estrategia de frontend cloud.
- Perfiles Spring uniformes.
- Soporte `PORT`.
- Identity/tenant.
- Herramienta de migración.
- Proveedor y región cloud.
- Servicio de MySQL cloud.
- Estrategia de logs/monitorización.
- CI/CD y protección de ramas.
- Política de Swagger.
- Liveness/readiness por servicio.
- Caducidad y presupuesto de la demo.


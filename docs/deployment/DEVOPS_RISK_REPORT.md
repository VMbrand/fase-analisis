# DevOps Risk Report — Cognitaria / Maximo Core

## Control documental

| Campo | Valor |
|---|---|
| Estado | Auditoría documental |
| Fecha de corte | 2026-06-14 |
| Alcance | Builds, configuración, Compose, Dockerfiles, secretos, demos y cloud |
| Validación ejecutable | No realizada |
| Escala | Crítica, Alta, Media, Baja |

## 1. Propósito

Documentar riesgos actuales de deployment, ambientes, builds, secretos y demos. El reporte prioriza condiciones que pueden producir pérdida de trazabilidad, exposición de datos, demos engañosas o despliegues irreproducibles.

## 2. Estado observado

### Repositorio

- Rama actual: `docs/HU-000-CAVY-industrial-workflow`.
- Remote no configurado.
- No existe commit base del contenido actual.
- Casi todo el proyecto continúa sin seguimiento.
- `.gitignore` existe y excluye `.env`, outputs y herramientas.
- `.env` existe, está ignorado y no fue leído.
- `.env.example` está sin seguimiento.

### Build

- Java objetivo: 21.
- Maven Wrapper ausente.
- Dockerfiles backend usan una imagen Maven durante el build.
- No se ejecutaron builds ni pruebas.
- Existen `target/classes`, pero no prueban reproducibilidad del estado actual.
- Frontend tiene scripts `dev`, `build`, `preview` y `lint`.

### Docker

- Dos Compose divergentes.
- Compose raíz: cuatro componentes operativos.
- Compose de `deployment`: MySQL, phpMyAdmin, Nginx, servicios legacy y AI Gateway.
- `deployment/nginx/nginx.conf` no existe.
- No existe Dockerfile frontend.
- No existe `.dockerignore`.
- No existe Compose override.
- Core y user-service no están desplegados.
- El Compose raíz no define health check para `device-service`.

### Configuración

- Puertos backend fijos.
- `PORT` no está integrado.
- Solo `event-service` tiene perfiles `dev/test/prod`.
- Credenciales MySQL fijas aparecen en configuraciones legacy.
- Localhost está extendido en backend, frontend y documentación.
- CORS de AI Gateway admite origen `null` y localhost.
- Core permite localhost fijo.
- Swagger está habilitado en varios servicios.
- Actuator no es uniforme.

### Datos y producto

- MySQL inicializa 88 tablas mediante scripts.
- No hay migraciones versionadas activas.
- `schema.sql` mezcla DDL y seeds.
- Frontend usa seeds y fallbacks mock.
- Chat usa localStorage y `X-User-Id`.
- Heartbeat no está validado como durable.
- AI mock fallback puede ocultar degradación.

## 3. Riesgos críticos

1. Sin remote oficial.
2. Sin commit base.
3. Sin Maven Wrapper.
4. Builds y pruebas no validados.
5. Docker Compose no validado y divergente.
6. Referencia a Nginx inexistente.
7. Identidad basada en `X-User-Id`/`permitAll`.
8. Tokens en claro en el modelo de datos.
9. Secrets/defaults presentes en archivos de configuración y scripts.
10. CORS no apto para cloud.
11. Seeds y mocks confundibles con datos reales.
12. Migraciones no versionadas.
13. Cloud prematuro.

## 4. Matriz de riesgos

| Riesgo | Severidad | Impacto | Probabilidad | Evidencia | Mitigación | Owner recomendado | Prioridad |
|---|---|---|---|---|---|---|---|
| Sin remote | Crítica | Pérdida de respaldo y colaboración | Alta | `git remote -v` vacío | Configurar remote oficial después de baseline | CTO/Release | P0 |
| Sin commit base | Crítica | No existe rollback ni versión de demo | Alta | Worktree sin seguimiento | Revisar alcance y crear baseline | Release Manager | P0 |
| Sin Maven Wrapper | Alta | Builds dependen de máquina | Alta | `mvnw*` ausente | Agregar Wrapper aprobado | Backend Lead | P0 |
| Backend no validado | Crítica | Fallo al empaquetar o arrancar | Alta | No se ejecutó Maven | Build por módulos y tests | Backend Lead | P0 |
| Frontend no validado | Alta | Demo puede no compilar | Alta | No se ejecutó NPM build | `npm ci`, lint y build | Frontend Lead | P0 |
| Compose divergente | Crítica | Entornos ejecutan topologías distintas | Alta | Dos Compose con servicios diferentes | Elegir Compose canónico mediante ADR | DevOps | P0 |
| Nginx ausente | Crítica | Compose amplio no puede montar config | Alta | Ruta inexistente | Excluir o crear config en fase posterior | DevOps | P0 |
| Frontend fuera de Compose | Alta | No hay stack completo reproducible | Alta | Sin servicio/Dockerfile frontend | Definir estrategia estática o contenedor | Frontend/DevOps | P1 |
| Core fuera de Compose | Alta | APIs comerciales no disponibles | Alta | No está en ambos Compose | Esperar ADR y build antes de integrar | Core Owner | P1 |
| Identity fuera de runtime | Crítica | Suplantación y acceso cruzado | Alta | `X-User-Id`, permitAll | Implementar auth/tenant P0 | Security/Backend | P0 |
| Health incompleto | Alta | Orquestador acepta servicio no listo | Alta | Device sin health en Compose raíz | Liveness/readiness uniformes | DevOps/Owners | P0 |
| Tool de health ausente | Alta | Contenedor queda unhealthy | Media | Compose amplio usa `curl`; Alpine no lo declara | Verificar o usar mecanismo incluido | DevOps | P0 |
| Puertos fijos | Alta | PaaS cloud falla | Alta | `server.port` fijo | Soportar `PORT` por perfil | Backend/DevOps | P1 |
| Localhost hardcodeado | Alta | Cloud no conecta | Alta | YAML y frontend defaults | Externalizar URLs | Owners | P0/P1 |
| CORS local/`null` | Crítica | Exposición o bloqueo cloud | Alta | `WebCorsConfig` | Variable exacta por ambiente | Security | P0 |
| Swagger global | Alta | Superficie pública innecesaria | Media | Springdoc habilitado | Perfil/restricción | Security/Owners | P1 |
| Passwords por defecto | Crítica | Acceso predecible | Alta | Compose/YAML legacy | Secretos por ambiente, sin defaults cloud | Security/DevOps | P0 |
| `.env` accidental | Crítica | Fuga de claves | Media | Archivo local existe | Ignore, secret scan y revisión staged | Security/Release | P0 |
| Sin `.dockerignore` | Alta | Contexto grande o secretos en build | Media | Archivo ausente | Crear en fase de implementación | DevOps | P1 |
| Secretos en documentación/scripts | Alta | Copia y reutilización insegura | Alta | Tokens/passwords de ejemplo | Sustituir por placeholders en HU posterior | Security/Docs | P0/P1 |
| AI fallback activo | Alta | Mock presentado como IA real | Alta | `AI_MOCK_FALLBACK=true` | Desactivar/etiquetar en demo | AI Owner/Product | P0 |
| Seeds como producto | Alta | Evidencia comercial falsa | Alta | Frontend y SQL seeds | Dataset demo separado y etiquetado | Product/Data | P0 |
| Migraciones no versionadas | Crítica | Drift y pérdida de datos | Alta | Flyway deshabilitado | Baseline y herramienta aprobada | DBA/Backend | P0 |
| Reset destructivo | Crítica | Pérdida de datos | Media | Runbooks usan `down -v` | Limitar a base descartable confirmada | DevOps/DBA | P0 |
| H2 en test | Media | Diferencias frente a MySQL | Alta | Perfil test de event-service | Testcontainers/MySQL para integración | QA/Backend | P1 |
| Logs DEBUG/SQL | Alta | PII y secretos en logs | Media | Niveles DEBUG/TRACE | Perfil cloud limpio y redacción | Security/Owners | P1 |
| MySQL expuesto | Alta | Acceso externo no necesario | Alta si se copia Compose | Puerto 3306 publicado | Red privada en dev/cloud | Cloud/DBA | P0 cloud |
| phpMyAdmin público | Crítica | Superficie administrativa | Media | Puerto 8086 | Excluir de cloud | Security/DevOps | P0 cloud |
| `ai-service` desplegado | Alta | Duplicidad de providers | Alta en Compose amplio | Servicio legacy presente | Excluir del runtime MVP | AI Owner | P0 |
| Automation desplegada | Alta | Flujo entre procesos no funciona | Alta | Spring Events separados | Congelar/excluir | Backend/CTO | P0 |
| Heartbeat no durable | Alta | Demo de estado engañosa | Alta | Auditorías previas | Persistencia y restart test | Device/Event Owners | P0 |
| Chat no seguro | Crítica | Exposición de conversaciones | Alta | localStorage, sin tenant | Auth, ownership, retención | AI/Security | P0 |
| Cloud sin local estable | Crítica | Costos y fallos públicos | Alta | Gates pendientes | Prohibir promoción | CTO/Release | P0 |

## 5. Riesgos por ambiente

### Local

- defaults MySQL predecibles;
- `.env` con secretos;
- puertos ocupados;
- servicios usando URLs localhost distintas;
- logs DEBUG/TRACE;
- base compartida entre tareas;
- outputs antiguos confundidos con builds actuales.

Controles:

- secretos locales únicos;
- base descartable por proyecto;
- verificación de puertos;
- build limpio;
- logs revisados;
- no copiar `.env`.

### Local-demo

- datos seed presentados como reales;
- fallback mock silencioso;
- frontend desconectado;
- scripts MVP#1 obsoletos;
- reset de volumen;
- dependencia de internet/AI;
- Client Mode con lenguaje técnico.

Controles:

- dataset demo versionado;
- mocks etiquetados;
- smoke test completo;
- guion y contingencia;
- base exclusiva;
- provider AI opcional.

### Test

- H2 distinto a MySQL;
- ausencia de pruebas;
- fixtures no gobernados;
- APIs externas;
- pruebas que dependen de orden/estado local.

Controles:

- aislamiento;
- MySQL efímero para integración;
- sin proveedores externos;
- fixtures deterministas;
- limpieza automática.

### Dev

- datos compartidos sin tenant;
- secretos distribuidos manualmente;
- Swagger/Actuator accesibles;
- drift entre despliegues;
- costos y recursos sin owner.

Controles:

- secret manager;
- auth/tenant;
- CI y artefactos;
- acceso restringido;
- backups y presupuesto.

### Cloud

- exposición pública;
- CORS abierto;
- puertos incompatibles;
- MySQL público;
- ausencia de TLS/rollback;
- secretos en variables/logs;
- escalado de costos;
- proveedor elegido sin ADR.

Controles:

- gates previos;
- red privada;
- TLS;
- CORS exacto;
- `PORT`;
- health/readiness;
- presupuesto, expiración y rollback.

## 6. Riesgos de secretos

### Variables sensibles

- `MYSQL_ROOT_PASSWORD`;
- `MYSQL_PASSWORD`;
- `SPRING_DATASOURCE_PASSWORD`;
- `DB_PASSWORD`;
- `JWT_SECRET`;
- `OPENAI_API_KEY`;
- `GEMINI_API_KEY`;
- `ANTHROPIC_API_KEY`;
- `ESP32_API_KEY`/`DEVICE_API_KEY`;
- credenciales de deployment/registry;
- tokens de Git/CI.

### Archivos prohibidos en Git

- `.env`;
- `.env.local`;
- dumps de base;
- keystores y claves privadas;
- exports de proveedor;
- logs con headers;
- capturas de paneles con secretos;
- configuraciones Wi-Fi reales.

### Logs prohibidos

- `Authorization`;
- cookies/JWT;
- URLs JDBC con password;
- variables completas;
- requests/responses de provider sin redacción;
- conversaciones o entrevistas completas;
- payload de herramientas con secretos.

### Evidencia y documentación prohibida

- claves con formato real;
- tokens reutilizables;
- passwords operativos;
- URLs administrativas con credenciales;
- capturas de secret managers;
- dumps de `.env`.

### Respuesta a exposición

1. Revocar/rotar.
2. Detener acceso afectado.
3. Preservar evidencia sanitizada.
4. Identificar alcance en Git/logs/artefactos.
5. Limpiar historia cuando corresponda, sin asumir que basta.
6. Registrar incidente.

## 7. Riesgos de demo

| Riesgo | Efecto | Gate |
|---|---|---|
| Demo con seeds | Destruye credibilidad | Etiqueta + dataset demo |
| Datos falsos como reales | Riesgo comercial/legal | Disclosure explícito |
| Frontend desconectado | Experiencia de maqueta | Network/API smoke |
| Backend caído | Fallo visible | Health y contingencia |
| Health falso | Se muestra sistema roto como sano | Readiness + smoke |
| Chat no durable | Se pierde historial | Restart test |
| AI mock | Se atribuye capacidad inexistente | Badge/disable |
| CORS roto | Frontend no accede | Preflight test |
| ESP32 falla | Flujo físico se detiene | Simulador aprobado |
| Datos sensibles | Exposición en pantalla | Sanitización |
| Cambios en vivo | Estado irreproducible | Commit congelado |

## 8. Riesgos específicos de archivos actuales

### `docker-compose.yml`

- no incluye frontend, Core ni identity;
- device-service no tiene health check;
- AI Gateway espera device `service_started`, no readiness;
- defaults de password son aptos solo para local descartable;
- scripts SQL se aplican solo a volumen nuevo;
- AI mock fallback está activo por defecto.

### `deployment/docker-compose.yml`

- credenciales fijas;
- phpMyAdmin expuesto;
- Nginx config ausente;
- incluye `ai-service` y automation congelados;
- health checks usan `curl` sin demostrar su presencia;
- frontend comentado apunta a `frontend/dashboard`, no a `jarvis-web`;
- no incluye Core ni user-service;
- no es candidato cloud.

### Dockerfiles

- backend genérico usa Maven y omite tests;
- no hay `.dockerignore`;
- Dockerfile específico de `device-service` ejecuta build desde un contexto que puede no corresponder al módulo;
- no existe Dockerfile frontend;
- imágenes no incluyen metadata de commit ni usuario no-root documentado.

### Scripts

- `demo.sh` pertenece a MVP#1;
- usa Nginx/puerto 8080 y tokens/passwords de ejemplo;
- instala dependencias con pip durante ejecución;
- continúa si servicios no se vuelven ready;
- usa borrado de volumen como reset;
- no representa el runtime actual.

## 9. Plan de mitigación

Orden recomendado:

1. Revisar `.gitignore` y realizar secret scan.
2. Agregar Maven Wrapper.
3. Validar build backend por módulos.
4. Validar frontend con instalación limpia.
5. Ejecutar validación sintáctica de ambos Compose.
6. Elegir Compose canónico mediante ADR.
7. Crear commit base.
8. Configurar remote oficial.
9. Completar `.env.example` sin valores reales.
10. Definir perfiles y variables por ambiente.
11. Uniformar health/readiness.
12. Separar datos demo/seeds.
13. Validar local demo.
14. Implementar identidad/tenant.
15. Validar Docker runtime.
16. Seleccionar cloud mediante ADR.
17. Ejecutar cloud demo y Deploy Report.

## 10. Gates de promoción

| Promoción | Condiciones mínimas |
|---|---|
| Código -> local | Build y configuración local |
| Local -> local-demo | Datos demo, health, frontend real, commit |
| Local-demo -> dev | CI/smoke, secretos protegidos, base aislada |
| Dev -> cloud | Auth/tenant, TLS, CORS, backup, rollback, presupuesto |
| Cloud -> release | Reporte aprobado, observabilidad, soporte y ownership |

## 11. Riesgo residual aceptable para MVP

Puede aceptarse temporalmente:

- puertos fijos en local;
- un único MySQL para servicios P0;
- despliegue manual de demo;
- AI desactivada o mock etiquetada;
- frontend estático separado;
- observabilidad básica.

No puede aceptarse:

- secretos en Git;
- cloud sin auth/tenant;
- CORS wildcard;
- datos reales en demo;
- despliegue sin commit;
- migración destructiva sin backup;
- mock presentado como real;
- MySQL/phpMyAdmin públicos;
- health que oculta fallos.

## 12. Qué no implementar todavía

- Kubernetes.
- Multi-región.
- Service mesh.
- Autoscaling complejo.
- Kafka/RabbitMQ/MQTT por anticipación.
- Data warehouse.
- Learning/ML en cloud.
- Automatizaciones IA.
- Tool calling operativo.
- Infraestructura productiva.
- Cambio de motor de base de datos.


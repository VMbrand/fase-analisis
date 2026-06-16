# Cloud Demo Plan — Cognitaria / Maximo Core

## Control documental

| Campo | Valor |
|---|---|
| Estado | Plan propuesto; cloud bloqueado |
| Fecha de corte | 2026-06-14 |
| Alcance | Demo cloud temporal, no producción |
| Motor de datos | MySQL 8.0 |
| Decisión de proveedor | Pendiente de ADR |

## 1. Propósito

Definir cómo preparar una demo cloud segura, gradual, reversible y trazable. La demo cloud no es un ambiente productivo ni una forma de evitar los gates locales.

## 2. Estado actual

Cloud no debe ejecutarse todavía porque:

- falta validar build backend;
- falta validar build frontend;
- falta validar Docker Compose e imágenes;
- no existe Maven Wrapper;
- no existe remote oficial;
- no existe commit base;
- falta identidad real y tenant;
- falta separar seeds, demo y datos reales;
- los perfiles cloud no existen;
- los servicios no soportan `PORT` uniformemente;
- CORS está orientado a localhost;
- existen URLs localhost por defecto;
- no existe Dockerfile de frontend;
- el Compose amplio referencia Nginx inexistente;
- migraciones y backups no están validados;
- heartbeat y runtime P0 no están estabilizados.

## 3. Arquitectura mínima objetivo

```text
Internet
  -> TLS administrado
  -> Frontend estático
      -> API pública controlada
          -> AI Gateway / servicios P0 requeridos
              -> servicios privados owners
                  -> MySQL cloud privado
```

Principios:

- un solo punto público de API cuando sea posible;
- servicios internos por red privada;
- MySQL no expuesto a internet;
- frontend separado del backend;
- secretos inyectados por runtime;
- servicios congelados fuera del despliegue;
- datos demo sintéticos;
- fecha de expiración y presupuesto.

## 4. Opciones de cloud

La comparación es conceptual. Costos, regiones, límites y servicios disponibles deben confirmarse al crear la ADR.

| Opción | Ventajas para demo | Riesgos/limitaciones | Encaje actual |
|---|---|---|---|
| Render | PaaS simple, despliegue desde Git o imagen, variables, health path, TLS y rollback de plataforma | Requiere `PORT`, remote, build estable y revisar soporte MySQL elegido | Candidato de simplicidad |
| Railway | Servicios, variables, ambientes, Dockerfiles, health checks, networking y opción MySQL | Costos/recursos deben controlarse; requiere topología y artefactos estables | Candidato de simplicidad |
| VPS | Control total sobre Docker, Nginx y MySQL | Mayor carga operativa, hardening, backups, TLS, parches y monitoreo | No recomendado para primera demo sin owner DevOps |
| AWS | Amplia capacidad mediante App Runner/ECS/EC2/RDS y controles empresariales | Más decisiones, IAM, red, costos y operación | Adecuado después de baseline y ADR |

### Recomendación condicionada para MVP

Evaluar primero una plataforma PaaS como Render o Railway, no porque esté aprobada, sino porque reduce operación inicial frente a un VPS o una arquitectura AWS completa.

Condiciones:

1. remote y commit base disponibles;
2. Docker/build local reproducible;
3. soporte confirmado para MySQL sin cambiar de motor;
4. presupuesto y expiración;
5. red privada entre servicios;
6. backups y exportación;
7. `PORT`, health y secretos soportados;
8. aprobación mediante ADR.

No se selecciona proveedor definitivo en este documento.

Referencias oficiales consultadas:

- Render Web Services: <https://render.com/docs/web-services>
- Railway Services: <https://docs.railway.com/services>
- AWS App Runner: <https://docs.aws.amazon.com/apprunner/latest/dg/what-is-apprunner.html>
- AWS EC2 Security Groups: <https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-security-groups.html>

## 5. Requisitos antes de cloud

### Repositorio y release

- [ ] Remote oficial configurado.
- [ ] Rama protegida y commit base.
- [ ] Commit candidato de demo identificado.
- [ ] Historial sin secretos.
- [ ] CI disponible o validación reproducible equivalente.

### Build

- [ ] Maven Wrapper disponible.
- [ ] Backend compila.
- [ ] Frontend compila.
- [ ] Pruebas disponibles pasan.
- [ ] Docker build pasa, si se usa contenedor.
- [ ] Artefacto contiene versión/commit.

### Runtime

- [ ] Compose canónico o topología cloud equivalente aprobada.
- [ ] `PORT` respetado.
- [ ] URLs internas y públicas separadas.
- [ ] Health/readiness definidos.
- [ ] Apagado ordenado y reinicio probados.

### Seguridad

- [ ] Identidad mínima.
- [ ] Tenant/ownership.
- [ ] TLS.
- [ ] CORS exacto.
- [ ] Secretos fuera del repo.
- [ ] Swagger deshabilitado o protegido.
- [ ] Actuator no revela detalles.
- [ ] Rate limits básicos.
- [ ] Endpoints permitAll revisados.

### Datos

- [ ] MySQL cloud aprobado.
- [ ] Migración/baseline validado.
- [ ] Datos demo separados.
- [ ] Backup y restore probados.
- [ ] Retención y fecha de eliminación.
- [ ] Sin PII real.

### Operación

- [ ] Owner técnico.
- [ ] Owner de costos.
- [ ] Presupuesto/alerta.
- [ ] Ventana de soporte.
- [ ] Rollback.
- [ ] Reporte post-deploy.
- [ ] Fecha de apagado.

## 6. Variables cloud

Los ejemplos son placeholders y no deben copiarse como secretos reales.

| Variable | Propósito | Sensible | Obligatoria | Ejemplo seguro | Dónde configurarla |
|---|---|---:|---:|---|---|
| `SPRING_PROFILES_ACTIVE` | Activar perfil cloud | No | Sí | `<cloud>` | Variables del servicio |
| `PORT` | Puerto asignado por plataforma | No | Sí en PaaS | `<provider-port>` | Inyectada por proveedor |
| `SPRING_DATASOURCE_URL` | JDBC MySQL | Sí parcial | Sí | `<jdbc:mysql://private-host/db>` | Secret/config del backend |
| `DB_HOST` | Host MySQL conceptual | Sí parcial | Según adapter | `<private-db-host>` | Secret/config |
| `DB_PORT` | Puerto MySQL | No | Según adapter | `<3306>` | Config |
| `DB_NAME` | Base del ambiente | No | Sí | `<cognitaria_demo>` | Config |
| `DB_USERNAME` | Usuario mínimo privilegio | Sí | Sí | `<demo_app_user>` | Secret manager |
| `DB_PASSWORD` | Password DB | Sí | Sí | `<secret>` | Secret manager |
| `JWT_SECRET` | Firma de identidad | Sí | Tras auth | `<generated-secret>` | Secret manager |
| `CORS_ALLOWED_ORIGINS` | Frontend autorizado | No | Sí | `<https://demo.example>` | Config backend |
| `AI_PROVIDER` | Provider aprobado | No | Si chat real | `<approved-provider>` | Config AI Gateway |
| `OPENAI_API_KEY` | Clave OpenAI | Sí | Condicional | `<secret>` | Secret manager AI Gateway |
| `GEMINI_API_KEY` | Clave Gemini | Sí | Condicional | `<secret>` | Secret manager AI Gateway |
| `ANTHROPIC_API_KEY` | Clave futura | Sí | No | `<not-configured>` | No configurar todavía |
| `OLLAMA_BASE_URL` | Provider local/remoto | Sí parcial | Condicional | `<private-url>` | Config AI Gateway |
| `AI_GATEWAY_URL` | URL interna/pública | No | Según topología | `<service-url>` | Config consumidores |
| `DEVICE_API_KEY` | Credencial dispositivo | Sí | Condicional | `<rotatable-secret>` | Secret manager |
| `ESP32_API_KEY` | Nombre actual de credencial | Sí | Condicional | `<rotatable-secret>` | Secret manager AI Gateway |
| `VITE_API_BASE_URL` | API pública objetivo | No | Frontend | `<https://api-demo.example>` | Build frontend |
| `VITE_AI_GATEWAY_URL` | AI Gateway público objetivo | No | Si chat | `<https://api-demo.example>` | Build frontend |
| `VITE_JARVIS_GATEWAY_URL` | Nombre actual AI Gateway | No | Actualmente | `<https://api-demo.example>` | Build frontend |
| `VITE_CORE_API_URL` | URL Core actual | No | Si Core se expone | `<https://api-demo.example>` | Build frontend |
| `VITE_APP_MODE` | Modo UI | No | Sí objetivo | `<CLIENT>` | Build frontend |
| `VITE_ENABLE_MOCKS` | Gate de mocks | No | Sí objetivo | `<false>` | Build frontend |
| `VITE_ENV_NAME` | Etiqueta del ambiente | No | Sí objetivo | `<cloud-demo>` | Build frontend |

Notas:

- `DATABASE_URL` entregada por un proveedor puede no tener formato JDBC.
- Variables Vite se incorporan al bundle y son públicas.
- No usar `VITE_DEV_USER_ID` en cloud.
- No repetir secretos entre local, dev y cloud.

## 7. Health checks

### Endpoint esperado

Objetivo mínimo:

```text
GET /actuator/health
```

La ruta puede variar por servicio, pero debe ser uniforme en el gateway público.

### Frecuencia inicial

- Intervalo de plataforma: 15-30 segundos, sujeto al proveedor.
- Timeout corto.
- Umbral de fallos consecutivos antes de reemplazar/reiniciar.
- No ejecutar consultas costosas.

### Healthy significa

- proceso listo;
- configuración cargada;
- MySQL disponible cuando sea dependencia obligatoria;
- schema válido;
- dependencias P0 requeridas disponibles;
- sin modo de migración incompleta.

### No significa healthy

- proveedor IA disponible;
- todos los servicios enterprise activos;
- datos demo cargados;
- chat durable validado;
- flujo de dispositivo funcional.

Esos puntos requieren smoke tests separados.

### Exposición

- Público: estado mínimo sin detalles.
- Privado/admin: componentes, versión y latencia.
- Métricas: endpoint restringido.

## 8. CORS

Reglas:

- permitir únicamente la URL HTTPS exacta del frontend cloud;
- separar frontend local, dev y cloud;
- prohibir `*` con credenciales;
- prohibir origen `null`;
- limitar métodos y headers a contratos reales;
- revisar preflight;
- no usar CORS como autorización.

Estado actual:

- AI Gateway permite patrones localhost, `127.0.0.1` y `null`.
- Core permite solo `localhost:5173` y `127.0.0.1:5173`.
- No existe variable uniforme `CORS_ALLOWED_ORIGINS`.

Cloud queda bloqueado hasta externalizar esta configuración.

## 9. Logs y observabilidad

### Obligatorio

- timestamp UTC;
- ambiente;
- servicio;
- versión/commit;
- correlation ID;
- nivel;
- error code normalizado;
- duración.

### Prohibido

- claves API;
- passwords;
- JWT;
- device keys;
- cuerpos de error crudos de proveedores;
- mensajes completos sensibles;
- PII de entrevistas o soporte;
- variables de entorno completas.

### Mínimo operativo

- logs centralizados del proveedor;
- retención definida;
- alerta por reinicios y health fallido;
- revisión post-deploy;
- presupuesto y uso.

## 10. Estrategia de despliegue gradual

### Fase 0 — Bloqueadores locales

- `.gitignore`;
- Maven Wrapper;
- builds;
- Compose canónico;
- commit base;
- remote.

### Fase 1 — Local demo

- datos demo;
- health;
- P0 real;
- frontend conectado;
- reporte local.

### Fase 2 — Dev compartido

- perfil `dev`;
- secretos protegidos;
- MySQL aislado;
- smoke tests;
- CORS restringido.

### Fase 3 — Cloud mínima

- frontend estático;
- API/Gateway;
- owners P0;
- MySQL;
- TLS;
- auth/tenant;
- rollback.

### Fase 4 — Ampliación controlada

- Core comercial después de ADR;
- AI real opcional;
- observabilidad;
- backup/restore;
- costos.

Learning, automation, tools y audio siguen fuera.

## 11. Plantilla Deploy Report

```markdown
# DEPLOY REPORT

- Servicio:
- URL:
- Commit:
- Rama:
- Ambiente:
- Proveedor/region:
- Perfil activo:
- Fecha/hora:
- Responsable:

## Validacion

- Build:
- Tests:
- Health:
- Endpoints probados:
- Persistencia:
- Frontend:
- Datos demo:

## Configuracion

- Variables configuradas (solo nombres):
- Secretos gestionados:
- CORS:
- Swagger:
- TLS:

## Operacion

- Errores:
- Logs revisados:
- Alertas:
- Costos/presupuesto:
- Fecha de apagado:

## Rollback

- Version anterior:
- Backup:
- Procedimiento:
- Resultado:

## Cierre

- Pendientes:
- Estado final: SUCCESS | PARTIAL | ROLLED_BACK | FAILED
```

## 12. Rollback básico

1. Detener promoción y tráfico nuevo.
2. Volver al artefacto/commit anterior identificado.
3. Restaurar variables anteriores desde configuración versionada sin valores secretos.
4. No revertir DDL destructivo automáticamente.
5. Restaurar backup si existe corrupción o migración incompatible.
6. Si hay fuga, apagar acceso público y revocar secretos primero.
7. Revisar logs sanitizados.
8. Documentar incidente y estado de datos.
9. Validar health y smoke tests de la versión restaurada.

## 13. Cierre de demo

- revocar accesos temporales;
- rotar secretos operativos si procede;
- exportar evidencia sanitizada;
- eliminar datos según política;
- apagar recursos;
- conservar reportes;
- registrar costos;
- registrar aprendizajes;
- decidir continuidad mediante ADR.

## 14. Qué no hacer todavía

- Elegir proveedor solo por rapidez.
- Desplegar el Compose actual sin validación.
- Publicar phpMyAdmin.
- Exponer todos los microservicios.
- Usar un VPS sin hardening/owner.
- Cambiar MySQL por PostgreSQL.
- Activar Swagger público.
- Usar datos reales.
- Permitir CORS wildcard.
- Depender de localhost.
- Desplegar Learning, automation o `ai-service`.
- Crear cloud antes de local demo estable.


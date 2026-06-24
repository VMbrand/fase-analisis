# API Security Plan - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Estado: plan documental; no se modifico Spring Security

## 1. Proposito

Definir el plan de seguridad para APIs publicas, autenticadas, administrativas,
de cliente, de dispositivo, internas y restringidas a cloud.

## 2. Principios

- Denegar por defecto.
- Identidad derivada del backend.
- Autorizacion por rol, tenant y ownership.
- Menor privilegio.
- Device auth separada de user auth.
- Service-to-service separado de frontend.
- Validacion estructural antes de negocio.
- Errores seguros y correlation ID.
- Rate limit por actor y recurso.
- Auditoria de acciones criticas.
- Ningun secreto en URL, body de respuesta o logs.

## 3. Clasificacion de endpoints

| Categoria | Actor | Ejemplos | Control minimo |
|---|---|---|---|
| Publico | Anonimo | readiness muy limitada, login futuro | Sin datos internos, rate limit |
| Autenticado | Usuario | perfil, conversaciones propias | JWT, tenant, ownership |
| Admin | Equipo autorizado | pilotos, evidencia, health agregado | JWT, rol, scope, auditoria |
| Cliente | Cliente final | mi dispositivo, historial, soporte | JWT, tenant, ownership |
| Dispositivo | Maximo Node | heartbeat, eventos | Device credential, replay, rate limit |
| Interno | Servicio | llamadas backend/backend | Service identity, network policy |
| Cloud-restricted | Operacion | Swagger, metrics, provider status | Red privada/admin o deshabilitado |

`/actuator/health` puede exponer solo `UP/DOWN` sin dependencias, secretos,
versiones o detalles. Readiness interna puede ser mas rica.

## 4. Controles por categoria

| Control | Publico | Autenticado | Admin | Cliente | Dispositivo | Interno | Cloud-restricted |
|---|---|---|---|---|---|---|---|
| JWT/OIDC | No | Si | Si | Si | No | Opcional service JWT | Si |
| Rol | No | Basico | `ADMIN` | `CLIENT` | Device scope | Service scope | Ops/admin |
| Tenant | No | Si | Si | Si | Derivado del device | Si | Segun recurso |
| Ownership | No | Si | Segun scope | Estricto | Device propio | Contrato | Estricto |
| API key device | No | No | No | No | Si MVP | No | No |
| Service token | No | No | No | No | No | Si | Si |
| CORS | No aplica/limitado | Allowlist | Allowlist | Allowlist | No browser | No browser | No browser |
| Rate limit | Si | Si | Si | Si | Si | Cuota interna | Si |
| Auditoria | Abuso | Acciones | Todas criticas | Cambios/descargas | Ingesta/auth | Llamadas criticas | Acceso |

## 5. Endpoints de riesgo

### Login futuro

- Publico y rate-limited.
- Password hash fuerte o IdP.
- Respuesta uniforme para usuario inexistente.
- MFA futuro para admin.
- Refresh token rotatorio si aplica.
- Audit login success/failure sin password.

### Chat y conversations

- Reemplazar `X-User-Id`.
- Usuario/tenant desde JWT.
- Consulta por conversation ID + owner + tenant.
- Limite de tamaño, frecuencia e historial.
- Consentimiento antes de proveedor externo.
- No exponer provider/modelo al cliente salvo decision de producto.

### Devices

- Lectura cliente solo para dispositivos propios.
- Escritura administrativa con rol.
- Heartbeat no usa JWT de usuario; usa device auth.
- Borrado/logical decommission auditado.
- Eliminar `userId = 1L`.

### Events

- POST solo dispositivo o servicio autorizado.
- GET solo admin/cliente con tenant y device ownership.
- Filtros no pueden ampliar el tenant.
- Idempotencia y replay protection.
- Paginacion y limites obligatorios.

### Health, metrics y Swagger

- Liveness publica minima si el proveedor cloud lo requiere.
- Readiness, metrics, prometheus y Swagger internos/admin.
- Nunca retornar variables, connection strings o provider keys.

### Pilots, interviews, evidence

- Core no puede conservar `permitAll`.
- Roles y finalidades por modulo.
- Evidencias mediante referencias/URLs temporales.
- Descargas auditadas.
- Consentimiento y sensibilidad verificados.

### AI Gateway

- Provider status solo Admin/Ops.
- `/context`, `/memory/query`, `/mcp` y `/tools/*` internos o congelados.
- `/simulate` solo local-demo.
- Learning y automation congelados.
- Ninguna respuesta IA autoriza accion.

## 6. Estado actual y destino

| Area | Estado actual | Destino P0 |
|---|---|---|
| Identity | Header/default/fijo | JWT/OIDC |
| Roles | `OPERATOR` hardcodeado | Claims verificados |
| Tenant | Ausente | Claim + membership/FK |
| Ownership | Parcial por userId suplantable | Backend query scoped |
| Device auth | Key compartida | Key unica revocable |
| Service auth | No observada | Service credential |
| CORS | Local amplio/incompleto | Allowlist por ambiente |
| Errors | Inconsistentes | Envelope estandar |
| Rate limit | No observado | Actor/endpoint |
| Audit | Tablas/metadata parciales | Registro append-only |

## 7. Modelo JWT conceptual

Claims minimos:

```json
{
  "sub": "user-id",
  "tenant_id": "organization-id",
  "roles": ["CLIENT"],
  "scopes": ["chat:use", "devices:read"],
  "iat": 0,
  "exp": 0,
  "jti": "token-id"
}
```

Reglas:

- firma, issuer, audience y expiracion validados;
- no aceptar algoritmo inseguro;
- tenant no viene de query/header libre;
- roles no vienen del frontend;
- revocacion/rotacion definida;
- admin cross-tenant requiere scope excepcional y auditoria;
- service/device tokens usan audiencia y scopes diferentes.

## 8. CORS

Local:

- origen exacto del frontend;
- metodos/headers minimos;
- `null` solo si una demo file-based aprobada lo necesita; preferencia: no.

Cloud:

- URL exacta HTTPS;
- nunca `*` con credenciales;
- sin patrones localhost;
- preflight probado;
- APIs device/internal no habilitan CORS.

## 9. Validacion y abuso

- Bean Validation y validacion de negocio.
- Limites de body, archivo, audio y JSON depth.
- Allowlist de enum/event types.
- Paginacion con maximo.
- Rate limit por IP, user, tenant y device.
- Idempotency key para mensajes/eventos.
- Timeouts y circuit breaker controlados.
- Archivos con tipo/tamaño/antimalware futuro.
- No mass assignment.
- No IDs secuenciales como autorizacion.

## 10. Manejo de errores

Modelo:

```json
{
  "timestamp": "2026-06-14T12:00:00Z",
  "status": 403,
  "error": "FORBIDDEN",
  "message": "No tienes permiso para realizar esta accion",
  "path": "/api/v1/devices/device-1",
  "correlationId": "uuid"
}
```

Reglas:

- sin stack trace;
- sin cuerpo crudo downstream;
- sin secretos, SQL o URL interna;
- no HTTP 200 para fallo;
- 401 para credencial ausente/invalida;
- 403 para identidad valida sin permiso;
- 404 uniforme cuando revelar existencia aumenta riesgo;
- 409 para conflicto/idempotencia;
- 422 o 400 para validacion segun contrato;
- 429 con `Retry-After`;
- 502/503/504 para downstream.

## 11. Auditoria

Acciones obligatorias:

- login success/failure y refresh/revocacion;
- creacion, rotacion y revocacion de dispositivo;
- evento recibido/rechazado;
- cambio de estado;
- acceso/descarga de evidencia;
- creacion/cambio de piloto;
- envio a IA y resultado;
- tool propuesta/denegada;
- feedback y recomendacion;
- aprobacion/rechazo humano;
- cambio de configuracion;
- acceso administrativo;
- error critico e incidente.

Campos:

- `auditId`, timestamp, correlation ID;
- actor type/id, tenant, rol y servicio;
- action, resource type/id;
- outcome y error code;
- source IP/device ID cuando sea necesario;
- metadata redactada;
- no guardar secreto ni contenido completo por defecto.

## 12. Seguridad service-to-service

MVP:

- red interna no publica;
- service token distinto por servicio;
- audience/scope;
- rotacion;
- timeout;
- correlation ID;
- allowlist de rutas.

Futuro:

- workload identity o mTLS;
- network policy;
- gateway/API management si la escala lo justifica.

La red Docker no es autenticacion.

## 13. Fases de implementacion

### Fase 0 - Auditoria documental

- Aprobar estos documentos y ADRs.

### Fase 1 - Baseline Git y secret scan

- Revisar `.gitignore`.
- Ejecutar scan.
- Maven Wrapper, builds, commit y remote.

### Fase 2 - Identity baseline

- Login/IdP, JWT, roles y denegacion por defecto.
- Eliminar autoridad de `X-User-Id`.

### Fase 3 - Tenant y ownership

- Memberships y consultas scoped.
- Pruebas cross-tenant.

### Fase 4 - Device auth

- Key unica, hash, revocacion, idempotencia y rate limit.

### Fase 5 - AI security

- Restringir context/tools/MCP; redaccion y consentimiento.

### Fase 6 - Audit logs

- Envelope comun y eventos append-only.

### Fase 7 - Cloud hardening

- TLS, CORS, secrets, backup/restore, metrics privadas y rollback.

## 14. Matriz P0

| Orden | Cambio | Criterio de salida |
|---:|---|---|
| 1 | Baseline/scan/builds | Runtime reproducible |
| 2 | SecurityFilterChain por servicio | Deny by default |
| 3 | JWT/OIDC | `X-User-Id` sin autoridad |
| 4 | Tenant/ownership | Pruebas negativas pasan |
| 5 | Device auth | Key individual/revocable |
| 6 | Errors/correlation | Sin falsos 200 ni raw body |
| 7 | Logs | Sin secretos/PII |
| 8 | Audit | Acciones criticas trazables |
| 9 | Backup/restore | Restore probado |
| 10 | Cloud gate | Checklist aprobado |

## 15. Que no implementar todavia

- Gateway empresarial complejo.
- Service mesh.
- Multi-region.
- Autorizacion ABAC avanzada antes de RBAC/tenant.
- Tool calling y automation.
- Audio.
- Learning autonomo.
- Cloud publico antes de P0.

# Security Baseline

## Objetivo

Establecer controles minimos para Cognitaria / Maximo Core en desarrollo, demos y cloud. Esta baseline aplica a backend, frontend, firmware, datos, CI/CD y operacion.

Referencias:

- OWASP Top 10:2025: https://owasp.org/Top10/2025/
- OWASP ASVS 5.0.0: https://owasp.org/www-project-application-security-verification-standard/
- OWASP Secrets Management Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html

## Baseline OWASP

| Riesgo OWASP 2025 | Control minimo Cognitaria |
|---|---|
| A01 Broken Access Control | Denegar por defecto, RBAC, aislamiento por tenant, pruebas 401/403 |
| A02 Security Misconfiguration | Perfiles separados, endpoints administrativos restringidos, defaults seguros |
| A03 Software Supply Chain Failures | Lockfiles, dependencias revisadas, artefactos trazables, CI protegido |
| A04 Cryptographic Failures | TLS en cloud, passwords no reversibles, secretos fuera del codigo |
| A05 Injection | Validacion, consultas parametrizadas/JPA, no construir SQL o comandos con entrada |
| A06 Insecure Design | DoR con amenazas, limites de dominio, aprobacion para acciones fisicas |
| A07 Authentication Failures | Tokens con expiracion, credenciales por dispositivo, rate limiting progresivo |
| A08 Software or Data Integrity Failures | Builds reproducibles, checksums/firmas cuando aplique, fuentes confiables |
| A09 Security Logging and Alerting Failures | Auditoria, correlation ID, alertas, logs sin secretos |
| A10 Mishandling of Exceptional Conditions | GlobalExceptionHandler, respuestas controladas, fail-safe y timeouts |

## Identidad y autorizacion

- Cada endpoint debe declarar si es publico, autenticado o administrativo.
- Las decisiones de autorizacion se validan en backend.
- El frontend no es un control de seguridad.
- Los dispositivos usan credenciales individuales y rotables.
- No compartir una API key entre todos los clientes en cloud.
- Acciones fisicas o de riesgo requieren politica y confirmacion.

## Secretos

- `.env` permanece fuera de Git.
- No incluir secretos reales en YAML, README, issues, capturas o logs.
- Usar variables de entorno en local/dev.
- Usar secret manager o secretos protegidos en cloud/CI.
- Rotar un secreto si pudo quedar expuesto.
- Nunca enviar credenciales WiFi del ESP32 al backend.
- El ESP32 nunca se conecta directamente a proveedores IA.

## API y backend

- Validar DTO con Bean Validation y reglas de dominio.
- No exponer entidades JPA.
- Usar `GlobalExceptionHandler`.
- No retornar stack traces o mensajes SQL.
- Limitar tamanos de payload y archivos.
- Configurar timeouts para llamadas externas.
- Aplicar idempotencia donde una repeticion tenga impacto.
- Mantener Actuator limitado a endpoints necesarios.
- Swagger/OpenAPI no debe quedar publico sin control en cloud.

## Datos y privacidad

- Clasificar datos: `PUBLIC`, `INTERNAL`, `CONFIDENTIAL`, `SENSITIVE`.
- Minimizar datos personales.
- Usar datos sinteticos o sanitizados en demos.
- No mezclar datos de clientes entre ambientes.
- Auditar acceso a datos sensibles.
- Definir retencion, backup y eliminacion.
- MySQL usa usuarios con minimo privilegio por ambiente.

## Frontend

- No almacenar secretos en bundle o `localStorage`.
- Configurar API URL por ambiente.
- Escapar contenido no confiable.
- Evitar render HTML arbitrario.
- Manejar expiracion de sesion.
- Configurar CORS en backend con allowlist.

## ESP32 e IoT

- Credencial por dispositivo.
- Provisioning WiFi sin password hardcodeado.
- No imprimir password o token por Serial en builds de cliente.
- Validar comandos y expiracion.
- Mantener allowlist de acciones.
- Preferir TLS cuando el dispositivo sale de la red local.
- Preparar rotacion y firmware firmado en fases posteriores.

## Logs y auditoria

No registrar:

- passwords,
- tokens completos,
- API keys,
- credenciales WiFi,
- contenido sensible sin sanitizar.

Registrar:

- timestamp UTC,
- ambiente,
- componente,
- correlation ID,
- actor o device ID no sensible,
- resultado,
- codigo de error estable.

## CI/CD y repositorio

- Proteger `main`.
- Exigir CI y review.
- No permitir force push.
- Revisar secretos antes de commit.
- Usar dependencias fijadas y fuentes oficiales.
- Asociar despliegue con commit y artefacto.
- Restringir credenciales de deploy al ambiente.

## Checklist antes de merge

- [ ] No hay secretos.
- [ ] Autorizacion revisada.
- [ ] Entrada validada.
- [ ] Errores controlados.
- [ ] Logs sanitizados.
- [ ] Dependencias justificadas.
- [ ] Pruebas de seguridad aplicables ejecutadas.
- [ ] Datos de prueba no sensibles.

## Respuesta a incidentes

1. Contener acceso o despliegue.
2. Revocar y rotar credenciales.
3. Preservar evidencia sanitizada.
4. Identificar alcance.
5. Corregir y probar.
6. Documentar causa raiz.
7. Actualizar controles y runbooks.

## Excepciones

Toda excepcion a esta baseline requiere:

- riesgo documentado,
- responsable,
- control compensatorio,
- fecha de expiracion,
- aprobacion tecnica.

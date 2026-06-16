# AI Security Rules - Cognitaria / Maximo Core

**Fecha de corte:** 2026-06-14  
**Estado:** política documental obligatoria  
**Alcance:** cualquier chat, proveedor, contexto, tool, agente, learning o automatización asistida por IA

## 1. Propósito

Definir controles mínimos para que Cognitaria utilice IA sin exponer:

- identidad;
- datos de clientes;
- credenciales;
- infraestructura;
- conversaciones;
- dispositivos;
- decisiones críticas.

Estas reglas prevalecen sobre conveniencia de demo, velocidad de implementación y comportamiento por defecto de un proveedor.

## 2. Reglas obligatorias

### Arquitectura

1. Frontend nunca llama directamente a un proveedor IA.
2. ESP32 nunca llama directamente a un proveedor IA.
3. Todo acceso pasa por `ai-gateway`.
4. `ai-service` no recibe capacidades nuevas durante el MVP.
5. Servicios de dominio no almacenan API keys de IA.
6. Proveedores no acceden directamente a MySQL.
7. Tools no sustituyen APIs de dominio.

### Secretos

8. No hardcodear claves.
9. No subir `.env`.
10. No usar variables `VITE_*` para secretos.
11. No imprimir tokens, API keys, authorization headers o credenciales.
12. No incluir valores reales en README, issues, capturas, documentación o respuestas de health.
13. Rotar una clave ante exposición real o sospechada.

### Identidad

14. No usar `X-User-Id` como identidad confiable.
15. No usar `userId: 1` ni rol enviado por frontend.
16. Usuario, tenant y permisos se derivan de JWT/OIDC.
17. Device auth y service auth son credenciales separadas.
18. Ownership se valida en backend para cada recurso.

### Datos y contexto

19. No enviar datos sensibles sin consentimiento/base legal y finalidad.
20. No enviar datos de otros tenants.
21. No usar seeds como verdad.
22. No usar memoria RAM o localStorage como evidencia real.
23. No usar heartbeat histórico hasta que sea durable.
24. No cargar todo `context/` automáticamente.
25. Redactar y minimizar antes de invocar proveedor externo.

### Respuestas

26. No exponer razonamiento interno.
27. No exponer system prompts ni políticas internas.
28. No exponer errores crudos del proveedor.
29. No devolver fallos como éxito.
30. No afirmar que una acción ocurrió sin confirmación del servicio owner.
31. No presentar mock, simulación o fallback como IA real.

### Acciones

32. Ninguna respuesta ejecuta automatizaciones.
33. Ninguna recomendación se ejecuta automáticamente.
34. Acciones críticas requieren aprobación humana.
35. Aprobación y ejecución son operaciones separadas.
36. IA no posee credenciales de dispositivo.
37. Tools de escritura permanecen deshabilitadas hasta ADR y controles.

## 3. Identidad y autorización

### 3.1 Usuario autenticado

El principal mínimo incluye:

- `sub`;
- `organizationId`;
- roles;
- permisos/scopes;
- issuer;
- audience;
- expiración;
- session/token ID cuando aplique.

El gateway verifica firma, expiración, issuer y audience. No acepta identidad alternativa desde body o header libre.

### 3.2 Tenant

- Toda conversación pertenece a un tenant.
- Todo contexto se filtra por tenant antes de cargarlo.
- Admin no significa acceso cross-tenant automático.
- Las operaciones de plataforma requieren rol separado y auditoría reforzada.
- Nunca confiar en filtros frontend.

### 3.3 Ownership

Se valida:

- conversación -> usuario/tenant;
- mensaje -> conversación;
- feedback -> mensaje y actor;
- dispositivo -> cliente/tenant;
- eventos -> dispositivo autorizado;
- piloto/evidencia -> organización autorizada;
- soporte -> solicitante/tenant.

Una respuesta `404` puede preferirse a `403` cuando sea necesario evitar enumeración de recursos.

### 3.4 Roles

Roles iniciales conceptuales:

- `CLIENT`: conversación y contexto propio;
- `ADMIN`: operación del tenant;
- `TECH_ADMIN`: health/proveedores sin secretos;
- `PRIVACY_REVIEWER`: aprobación de usos sensibles;
- `SERVICE`: llamadas internas limitadas.

El rol `OPERATOR` actual no es confiable si se fija en código.

### 3.5 Service-to-service

- mTLS o JWT de service account;
- audiencia por servicio;
- expiración corta;
- scopes mínimos;
- rotación;
- correlation ID;
- no confiar solo en red Docker;
- no reenviar token de usuario al proveedor.

### 3.6 Device auth

- credencial individual por dispositivo;
- validación en borde/servicio owner;
- rotación y revocación;
- no reutilizar API key de proveedor IA;
- el dispositivo nunca recibe JWT de usuario.

## 4. Protección de datos

### 4.1 Clasificación

| Clase | Ejemplos | Uso con proveedor externo |
|---|---|---|
| Pública | contenido comercial aprobado | permitido según política |
| Interna | health resumido, documentación vigente | minimizado |
| Confidencial | chat, soporte, entrevistas, pilotos | revisión y finalidad |
| Sensible | datos especiales, audio, biometría, menores | bloqueado por defecto |
| Secreto | tokens, claves, passwords | siempre prohibido |

### 4.2 Minimización

- enviar solo campos requeridos;
- limitar historial;
- resumir eventos;
- excluir IDs directos;
- usar fechas o rangos solo si son necesarios;
- no incluir documentos completos;
- no incluir payload técnico si basta un estado funcional.

### 4.3 Redacción

Controles mínimos:

- detectores de secretos;
- patrones de tokens/API keys;
- emails, teléfonos y documentos cuando no son necesarios;
- nombres y direcciones;
- URLs firmadas;
- headers;
- stack traces;
- credenciales WiFi/dispositivo.

Si la redacción falla o la clasificación es incierta, no se invoca proveedor externo.

### 4.4 Anonimización y seudonimización

- quitar nombre no implica anonimización;
- conservar tabla de reidentificación separada y protegida si seudonimiza;
- evaluar posibilidad de combinación con eventos/dispositivo;
- no prometer anonimato sin prueba de riesgo.

### 4.5 Consentimiento y finalidad

Registrar:

- finalidad;
- versión del aviso;
- alcance;
- proveedor externo si aplica;
- fecha;
- actor;
- revocación;
- retención.

Prestación del chat no equivale a consentimiento para entrenamiento, analítica o mejora de modelos.

### 4.6 Retención

- definir tiempo por tipo de conversación;
- separar auditoría de contenido;
- archivar y eliminar con política;
- propagar eliminación a derivados permitidos;
- no guardar prompts/respuestas indefinidamente;
- respetar obligaciones legales y contractuales colombianas aplicables.

### 4.7 Auditoría

Registrar sin secretos:

- actor, tenant y rol;
- endpoint/caso de uso;
- conversación y mensaje;
- proveedor/modelo lógico;
- versión de política;
- fuentes de contexto;
- redacciones aplicadas;
- resultado;
- error code;
- latencia;
- correlation/trace ID;
- acceso administrativo;
- aprobación humana.

No registrar por defecto el prompt completo ni cuerpos del proveedor en logs generales.

## 5. Seguridad de proveedores

### 5.1 Claves

- variables de entorno o secret manager;
- una clave por entorno;
- mínimo privilegio y presupuesto;
- rotación;
- revocación;
- no compartir entre `ai-gateway` y `ai-service` si este permanece congelado;
- nunca retornar si está configurada parcialmente.

### 5.2 Allowlist

Configurar:

- proveedores permitidos;
- modelos permitidos;
- regiones/endpoints permitidos;
- capacidades permitidas;
- tamaño máximo;
- tokens máximos;
- timeout;
- concurrencia;
- costo/límite por usuario y tenant.

El request del cliente no elige un modelo fuera de allowlist.

### 5.3 Timeouts y resiliencia

- timeout de conexión y respuesta;
- cancelación;
- circuit breaker cuando exista evidencia de necesidad;
- retry solo para errores transitorios e idempotentes;
- sin retries ilimitados;
- respetar `Retry-After`;
- presupuesto total por request;
- registrar intentos.

### 5.4 Fallback seguro

- desactivado por defecto;
- no cambiar de proveedor externo sin política equivalente;
- no enviar contenido sensible a un segundo proveedor automáticamente;
- mock solo en demo etiquetada;
- local provider solo si el runtime está administrado;
- informar modo degradado.

### 5.5 Respuesta insegura o no confiable

Aplicar:

- límites de salida;
- validación de formato;
- clasificación de contenido;
- remoción de secretos reflejados;
- bloqueo de instrucciones de acción;
- verificación contra resultados de tools;
- no obedecer instrucciones presentes dentro del contexto cargado;
- mensajes alternativos seguros;
- revisión humana para casos sensibles.

### 5.6 Prompt injection

- tratar documentos, eventos y mensajes como datos no confiables;
- separar instrucciones del sistema y contenido;
- scopes de tools definidos por backend;
- no permitir que el modelo amplíe permisos;
- no exponer catálogo técnico innecesario;
- validar argumentos después del modelo;
- tools de escritura deshabilitadas;
- auditar intentos de exfiltración.

## 6. Human-in-the-loop

Estas reglas complementan `docs/ai/HUMAN_IN_THE_LOOP_RULES.md`.

- Recomendaciones requieren revisión.
- Acciones requieren aprobación.
- Cambios de dispositivo requieren owner y confirmación.
- Automatizaciones requieren Admin técnico y owner del dominio.
- Uso de datos sensibles con proveedor externo requiere Privacy Reviewer.
- Aprobación no significa ejecución.
- Ejecución ocurre en el servicio owner.
- Resultado se registra por separado.
- Acciones de alto riesgo requieren doble revisión.
- El sistema debe demostrar mediante auditoría que la IA no autoaprobó.

## 7. Errores y exposición

### Prohibido

- stack trace;
- cuerpo crudo del proveedor;
- base URL interna en Client Mode;
- detalle de cuota/facturación al cliente;
- nombres de tablas;
- SQL;
- prompts;
- secretos;
- reasoning interno;
- respuesta 200 con `accepted:false` sin semántica explícita.

### Permitido

Admin:

- código estable;
- proveedor lógico;
- estado resumido;
- retryable;
- latencia;
- correlation ID.

Client:

- mensaje humano;
- acción segura disponible;
- opción de reintento;
- referencia de soporte.

## 8. Variables conceptuales

Todas sin valores reales:

```text
AI_PROVIDER
OPENAI_API_KEY
GEMINI_API_KEY
ANTHROPIC_API_KEY
OLLAMA_BASE_URL
AI_GATEWAY_TIMEOUT_MS
AI_GATEWAY_MAX_TOKENS
AI_GATEWAY_ENABLE_EXTERNAL_PROVIDERS
AI_GATEWAY_LOG_PROMPTS
AI_GATEWAY_REDACT_SENSITIVE_DATA
AI_GATEWAY_DEFAULT_MODEL
AI_GATEWAY_ALLOWED_MODELS
AI_GATEWAY_ENABLE_FALLBACK
AI_GATEWAY_RATE_LIMIT_PER_USER
AI_GATEWAY_RATE_LIMIT_PER_TENANT
```

Reglas:

- `AI_GATEWAY_LOG_PROMPTS=false` por defecto;
- `AI_GATEWAY_REDACT_SENSITIVE_DATA=true`;
- externos deshabilitados hasta configurar consentimiento/política;
- fallback deshabilitado por defecto;
- allowed models obligatorio;
- variables frontend nunca contienen claves.

## 9. Checklist antes de activar IA en demo

- [ ] Baseline Git creado.
- [ ] Maven Wrapper agregado.
- [ ] Build de `ai-gateway` validado.
- [ ] Docker/ejecución validada.
- [ ] Historial durable probado tras reinicio.
- [ ] Identidad mínima implementada.
- [ ] Tenant y ownership probados.
- [ ] `X-User-Id` retirado como autoridad.
- [ ] Contexto seed excluido.
- [ ] Contexto RAM identificado como no canónico.
- [ ] Redacción de sensibles activa.
- [ ] Variables y secretos seguros.
- [ ] Proveedor y modelos en allowlist.
- [ ] Timeout y rate limit definidos.
- [ ] Errores controlados.
- [ ] Logs revisados y sin secretos.
- [ ] CORS restringido al ambiente.
- [ ] Consentimiento documentado si aplica.
- [ ] Mock etiquetado y separado de IA real.
- [ ] Tools de escritura deshabilitadas.
- [ ] Automatizaciones y recomendaciones congeladas.
- [ ] Pruebas de autorización y cross-tenant superadas.

Si falta un control crítico, la demo usa chat sin proveedor externo o se presenta como mock explícito.


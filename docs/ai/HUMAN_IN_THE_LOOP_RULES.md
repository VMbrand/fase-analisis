# Human-in-the-loop Rules — Cognitaria / Maximo Core

**Fecha de corte:** 2026-06-14  
**Estado:** política propuesta; requiere aprobación organizacional

## 1. Propósito

Definir las reglas para que el Learning Engine ayude a observar, explicar y proponer, pero no actúe solo. Estas reglas aplican a observaciones, patrones, insights, recomendaciones, datasets, experimentos y cualquier salida asistida por IA.

## 2. Principio central

**Ninguna recomendación se ejecuta sin aprobación humana.**

Reglas derivadas:

- El sistema puede capturar, normalizar y priorizar candidatos.
- Un modelo o proveedor IA nunca figura como aprobador.
- Quien propone no debe aprobar su propia recomendación de alto riesgo.
- Aprobar una recomendación no ejecuta una acción.
- Toda acción utiliza la autorización y controles del servicio dueño.
- Toda acción debe tener resultado, auditoría y rollback cuando sea aplicable.
- La ausencia de respuesta humana no equivale a aprobación.

## 3. Roles

| Rol | Puede | No puede |
|---|---|---|
| `SYSTEM` | Capturar, normalizar, deduplicar y crear candidatos; aplicar bloqueos automáticos | Validar evidencia, aprobar recomendaciones o ejecutar acciones |
| `CLIENT` | Entregar feedback/consentimiento, corregir datos propios y ver resultados aprobados | Ver candidatos internos, aprobar acciones técnicas o acceder a otros clientes |
| `OPERATOR` | Revisar observaciones operativas de bajo riesgo y registrar resultados | Aprobar cambios críticos, usos de datos o modelos |
| `REVIEWER` | Validar evidencia, observaciones, patrones e insights dentro de su dominio | Ejecutar acciones por el solo hecho de validar |
| `ADMIN` | Aprobar recomendaciones reversibles de riesgo bajo/medio dentro de su organización | Aprobar acceso cross-tenant, secretos o usos sensibles fuera de política |
| `SUPER_ADMIN` | Aprobar decisiones críticas de plataforma dentro de controles duales | Saltarse privacidad, consentimiento o doble revisión |
| `DATA_STEWARD` | Aprobar calidad, linaje, retención y publicación de datasets | Autorizar por sí solo entrenamiento con datos personales |
| `PRIVACY_REVIEWER` | Validar finalidad, consentimiento, minimización, anonimización y proveedor externo | Aprobar valor técnico o comercial sin reviewer de dominio |

`DATA_STEWARD` y `PRIVACY_REVIEWER` se agregan porque calidad y privacidad no deben quedar implícitas en permisos administrativos generales.

### Alcance de aprobación

- Los permisos siempre se limitan por organización, dominio, riesgo y tipo de acción.
- `SUPER_ADMIN` no debe tener acceso automático al contenido sensible; el acceso sigue el principio de mínimo privilegio.
- Los roles se derivan de identidad backend. `X-User-Id`, IDs enviados por formulario o usuarios fijos no son prueba válida.

## 4. Estados de revisión

| Estado | Descripción |
|---|---|
| `CAPTURED` | Registrado por sistema; no validado |
| `REVIEW_PENDING` | Listo para revisión humana |
| `VALIDATED` | Evidencia y clasificación aceptadas |
| `DISCARDED` | Rechazado por error, duplicación, irrelevancia o política |
| `BLOCKED_PRIVACY` | Uso detenido por consentimiento o sensibilidad |
| `INSUFFICIENT_EVIDENCE` | No permite conclusión; puede reevaluarse |
| `APPROVED` | Recomendación apta para una decisión humana |
| `REJECTED` | Recomendación no aceptada |
| `CONVERTED_TO_ACTION` | Una decisión humana creó una acción separada |
| `RESULT_RECORDED` | Resultado medido y vinculado |
| `ARCHIVED` | Conservado fuera del flujo activo |

### Transiciones

- `SYSTEM` solo puede llegar hasta `REVIEW_PENDING` o imponer `BLOCKED_PRIVACY`.
- `REVIEWER` puede validar o descartar observaciones, patrones e insights.
- `ADMIN` o `SUPER_ADMIN`, según riesgo, puede aprobar o rechazar recomendaciones.
- Solo el servicio dueño y un actor autorizado convierten una recomendación en acción.
- `RESULT_RECORDED` exige evidencia posterior; no se infiere por ausencia de error.

## 5. Reglas de aprobación

### Matriz mínima

| Caso | Aprobación mínima | Doble revisión |
|---|---|---|
| Observación operativa de bajo riesgo | `OPERATOR` o `REVIEWER` | No |
| Patrón o insight interno | `REVIEWER` de dominio | Si afecta varios clientes |
| Mejora reversible de UX/proceso | `ADMIN` + evidencia validada | Según impacto |
| Comunicación o recomendación a cliente | `ADMIN` de negocio | Si usa datos sensibles |
| Cambio de dispositivo o configuración | `OPERATOR` + `ADMIN` | Sí para flota, seguridad o riesgo físico |
| Automatización | `ADMIN` técnico + owner del dominio | Siempre |
| Dataset interno no personal | `DATA_STEWARD` | Según riesgo |
| Dataset con datos personales/sensibles | `DATA_STEWARD` + `PRIVACY_REVIEWER` + `SUPER_ADMIN` | Siempre |
| Envío a IA externa | `PRIVACY_REVIEWER` + owner de datos | Siempre |
| Entrenamiento/evaluación con datos de cliente | Consentimiento + privacy + data owner | Siempre |
| Acción cross-tenant o de plataforma | `SUPER_ADMIN` + segundo aprobador | Siempre |

### Criterios para aprobar

Una recomendación solo puede aprobarse si:

1. Tiene fuentes resolubles y evidencia suficiente.
2. Identifica organización y alcance.
3. Explica método, supuestos y confianza.
4. Declara impacto, riesgo y reversibilidad.
5. No usa seeds como evidencia real.
6. Cumple consentimiento y privacidad.
7. Tiene owner de ejecución identificado.
8. Define cómo se medirá el resultado.
9. Define rollback cuando la acción sea material.
10. El aprobador es humano, autenticado y autorizado.

### Descarte

Se descarta cuando la fuente es falsa, duplicada, revocada, fuera de finalidad, no representativa, sin evidencia, afectada por error técnico o cuando el riesgo supera el valor esperado.

### Escalamiento

Se escala cuando:

- afecta seguridad física, privacidad o disponibilidad;
- usa datos sensibles o IA externa;
- afecta varios clientes o tenants;
- implica automatización, dispositivos o configuración;
- la confianza es baja y el impacto alto;
- los reviewers discrepan;
- no existe rollback;
- puede crear obligación legal o comercial.

### Consentimiento

Se requiere consentimiento específico cuando el propósito excede la prestación necesaria del servicio, especialmente para analítica de comportamiento, mejora de modelos, entrenamiento, uso de chat/soporte, audio, evidencia personal y proveedores externos.

La revocación detiene nuevos usos y activa revisión de derivados según linaje y retención.

## 6. Reglas de privacidad

1. No enviar datos sensibles a IA externa sin consentimiento, finalidad y aprobación.
2. Minimizar y seudonimizar antes de analítica.
3. Separar datos reales, test, demo y seed.
4. No usar datos personales reales en demos.
5. No entrenar modelos con datos de clientes sin autorización.
6. No registrar secretos, tokens, credenciales o llaves WiFi en observaciones.
7. No copiar payloads completos si una métrica o referencia es suficiente.
8. Aplicar aislamiento por organización.
9. Definir retención y borrado antes de capturar.
10. Registrar proveedor, región, retención y política de no entrenamiento para IA externa.
11. No considerar “sin nombre” como anonimización automática.
12. El acceso a evidencia sensible requiere justificación y auditoría.

### Datos prohibidos por defecto

- Credenciales, secretos y tokens.
- Audio crudo permanente.
- Historias clínicas, biometría y datos de menores.
- Documentos de identidad y datos financieros completos.
- Datos de otros clientes.
- Logs de seguridad completos.
- Evidencia legal o comercial no minimizada.
- Ubicación precisa sin necesidad explícita.

## 7. Reglas para Admin Mode

Admin Mode podrá mostrar en el futuro, según rol:

- observaciones y su procedencia;
- patrones candidatos y ventana evaluada;
- insights y evidencia asociada;
- recomendaciones pendientes;
- confianza, impacto, riesgo y sensibilidad;
- estado de revisión;
- consentimiento aplicable;
- aprobadores requeridos;
- historial de cambios y decisiones;
- resultado de acciones aprobadas.

Admin Mode no debe:

- exponer secretos, tokens o credenciales;
- presentar seeds como resultados reales;
- permitir cambio libre de rol o tenant;
- ocultar que un contenido fue generado por regla o IA;
- mostrar texto sensible completo si basta un resumen;
- ejecutar desde el mismo control que aprueba;
- representar `APPROVED` como `IMPLEMENTED`.

### Diseño de revisión

Cada candidato debe mostrar:

1. Qué se observó.
2. De qué fuentes proviene.
3. Qué datos fueron excluidos.
4. Qué confianza tiene y por qué.
5. Qué riesgo y privacidad aplican.
6. Qué acción se propone.
7. Quién debe aprobar.
8. Cómo medir resultado y revertir.

## 8. Reglas para Client Mode

Client Mode puede mostrar:

- mensajes simples sobre el estado propio;
- recomendaciones aprobadas y aplicables al cliente;
- historial claro de interacciones;
- opciones de feedback, consentimiento y soporte;
- resultado confirmado de acciones autorizadas.

Client Mode no puede mostrar:

- razonamiento interno o prompts;
- patrones candidatos;
- scoring técnico o confianza interna;
- modelos, features o datasets;
- JSON, microservicios, IDs técnicos o logs;
- errores downstream crudos;
- datos de otros clientes;
- decisiones internas comerciales o técnicas;
- recomendaciones no aprobadas.

El lenguaje debe transformar conceptos internos:

| Interno | Cliente |
|---|---|
| `device.heartbeat` | Última conexión |
| ESP32 | Tu dispositivo |
| `ai-gateway` | Asistente |
| Error downstream | No pudimos completar la acción |
| PatternCandidate | No se muestra |
| RecommendationCandidate | Sugerencia, solo después de aprobación |

## 9. Auditoría

Toda captura, revisión, aprobación, descarte, escalamiento, conversión a acción y resultado debe registrar:

- ID y versión del objeto;
- actor humano o `SYSTEM`;
- identidad, rol y organización;
- timestamp;
- estado anterior y nuevo;
- razón obligatoria;
- evidencia consultada;
- política y consentimiento aplicados;
- correlation ID;
- servicio originador;
- acción creada, si aplica;
- resultado y rollback, si aplica.

### Requisitos adicionales

- Logs append-only o con protección equivalente.
- No almacenar cuerpos sensibles en logs generales.
- Las correcciones crean nueva versión; no borran silenciosamente la decisión anterior.
- Una aprobación revocada conserva historial.
- Los accesos a datos sensibles también se auditan.
- La auditoría debe poder demostrar que el sistema no ejecutó una recomendación por sí mismo.

## 10. Controles antes de implementación

- Autenticación real y RBAC.
- Separación efectiva de Admin y Client Mode.
- Ownership aprobado por ADR.
- Eventos y heartbeat confiables.
- Errores downstream normalizados.
- Evidencia estructurada.
- Consentimiento y privacidad versionados.
- Auditoría durable.
- Acción separada de aprobación.
- Pruebas de autorización, tenant y transiciones.

Hasta cumplirlos, el Learning Engine debe permanecer oculto al cliente y congelado para ejecución.

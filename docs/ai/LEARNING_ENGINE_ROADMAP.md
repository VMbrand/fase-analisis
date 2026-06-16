# Learning Engine Roadmap — Cognitaria / Maximo Core

**Fecha de corte:** 2026-06-14  
**Estado:** roadmap condicionado; no representa funcionalidad desplegada

## 1. Propósito

Definir una ruta progresiva para construir aprendizaje real sin sobrediseño. Cada fase tiene gates de entrada y salida. No se avanza por calendario: se avanza cuando la evidencia técnica, de datos, seguridad y producto cumple los criterios.

## 2. Estado actual

- Learning Engine no está desplegado ni conectado.
- Existen modelos, endpoints y tablas `cle_*` dentro de Core, pero Core está fuera de Compose y no fue validado.
- Existe learning heurístico en memoria dentro de `ai-gateway`; está duplicado y congelado.
- El dashboard usa principalmente seeds.
- El chat es parcialmente real, con identidad insegura.
- Los datos reales son insuficientes y no tienen gobierno unificado.
- Heartbeat no es durable como histórico.
- Errores downstream pueden aparecer dentro de HTTP 200.
- Backend, frontend y Compose no están validados ejecutablemente.
- Maven Wrapper, baseline Git y remote siguen pendientes.
- Los owners recomendados son `device-service` para dispositivos y `event-service` para eventos.
- La decisión de owner canónico de learning requiere ADR.

## 3. Fases

## Fase 0 — Auditoría y documentación

**Objetivo:** acordar límites antes de implementar.

Acciones:

- Aprobar `BACKEND_SERVICE_BOUNDARIES.md`.
- Aprobar documentos de frontend y modos.
- Aprobar estos documentos de learning.
- Registrar ADR pendiente de ownership de learning.
- Catalogar duplicaciones Core, knowledge, ai-gateway y SQL.

**Gate de entrada:** repositorio disponible para inspección.  
**Criterios de salida:**

- [ ] Boundaries aprobados por CTO/arquitectura.
- [ ] Learning declarado no funcional.
- [ ] Duplicaciones congeladas.
- [ ] Fuentes y owners documentados.
- [ ] Human-in-the-loop aceptado como regla obligatoria.
- [ ] No se creó código, tabla ni servicio nuevo.

## Fase 1 — Baseline técnico

**Objetivo:** hacer el repositorio reproducible antes de integrar datos.

Acciones:

- Revisar `.gitignore`.
- Proteger secretos y artefactos generados.
- Agregar Maven Wrapper.
- Validar builds por servicio.
- Validar frontend y firmware.
- Crear commit base.
- Configurar remote oficial.
- Crear rama P0.
- Definir comandos de ejecución documentados.

**Gate de entrada:** Fase 0 aprobada.  
**Criterios de salida:**

- [ ] Código fuente y configuración segura versionados.
- [ ] Remote configurado.
- [ ] Backend reconstruible sin Maven global.
- [ ] Frontend y firmware con resultado de build registrado.
- [ ] Compose validado al menos sintácticamente.
- [ ] No hay secretos en Git.

## Fase 2 — Datos confiables mínimos

**Objetivo:** estabilizar fuentes operativas antes de aprender.

Acciones:

- Hacer durable el heartbeat.
- Estabilizar contrato e idempotencia de eventos.
- Validar dispositivo y tenant.
- Corregir códigos HTTP y errores downstream.
- Conectar dashboard mínimo a datos reales.
- Implementar identidad mínima con JWT y roles.
- Definir auditoría y correlation IDs.

**Gate de entrada:** baseline reproducible.  
**Criterios de salida:**

- [ ] `device-service` es fuente canónica operativa de dispositivos.
- [ ] `event-service` es fuente canónica operativa de eventos.
- [ ] Heartbeat se persiste y puede consultarse históricamente.
- [ ] Seed/demo/real están diferenciados.
- [ ] No se usa `X-User-Id` como identidad confiable.
- [ ] Éxitos y fallos downstream son inequívocos.
- [ ] Dashboard muestra timestamp y fuente real.

## Fase 3 — Observaciones

**Objetivo:** crear memoria revisable sin ML.

Acciones:

- Aprobar ADR de ownership de learning.
- Elegir módulo Core aislado o servicio futuro, sin duplicación.
- Registrar `LearningSource` y `LearningObservation`.
- Asociar `sourceType`, `sourceId`, owner, tenant y timestamp.
- Aplicar deduplicación, privacidad y revisión humana.
- Auditar validación y descarte.

**Gate de entrada:** eventos, heartbeat, identidad y errores confiables.  
**Criterios de salida:**

- [ ] Toda observación resuelve una fuente real.
- [ ] No se crean observaciones desde seeds.
- [ ] Existen estados `CAPTURED`, `REVIEW_PENDING`, `VALIDATED` y `DISCARDED`.
- [ ] Reviewer se deriva de identidad backend.
- [ ] Consentimiento y sensibilidad bloquean usos no permitidos.
- [ ] Hay pruebas de idempotencia, tenant y autorización.

## Fase 4 — Feedback

**Objetivo:** incorporar aprendizaje explícito de clientes y operaciones.

Acciones:

- Definir owner canónico de feedback.
- Registrar canal, finalidad y consentimiento.
- Asociar feedback a piloto, cliente, conversación, soporte o dispositivo.
- Separar mensaje original de clasificación o sentimiento inferido.
- Permitir corrección, revocación y retención.

**Gate de entrada:** observaciones gobernadas.  
**Criterios de salida:**

- [ ] No hay feedback productivo solo en memoria.
- [ ] Autor y tenant son confiables.
- [ ] Consentimiento y finalidad están versionados.
- [ ] Chat, soporte y piloto no crean duplicados sin linaje.
- [ ] Datos sensibles no aparecen en logs.

## Fase 5 — Patrones simples

**Objetivo:** detectar regularidades explicables sin ML avanzado.

Acciones:

- Implementar reglas determinísticas y versionadas.
- Declarar población, ventana, umbral y evidencia.
- Medir falsos positivos.
- Mantener todo como `PatternCandidate`.
- Revisar manualmente antes de validar.

**Gate de entrada:** volumen mínimo y calidad de observaciones.  
**Criterios de salida:**

- [ ] Cada patrón es reproducible.
- [ ] La ventana y versión del detector están registradas.
- [ ] No se afirma causalidad.
- [ ] Patrones de muestra insuficiente se bloquean.
- [ ] El resultado no activa automatización.

## Fase 6 — Insights

**Objetivo:** producir interpretaciones con evidencia verificable.

Acciones:

- Vincular patrones y observaciones.
- Separar hechos, interpretación y supuestos.
- Registrar confianza y dominio.
- Exigir revisión de experto.
- Versionar correcciones y reemplazos.

**Gate de entrada:** patrones revisables y evidencia suficiente.  
**Criterios de salida:**

- [ ] Todo insight tiene evidencia estructurada.
- [ ] Un reviewer de dominio lo valida.
- [ ] La confianza tiene justificación.
- [ ] Seeds y datos revocados están excluidos.
- [ ] Client Mode no muestra insights internos.

## Fase 7 — Recomendaciones candidatas

**Objetivo:** proponer acciones sin ejecutarlas.

Acciones:

- Generar `RecommendationCandidate`.
- Registrar razón, evidencia, riesgo, impacto y reversibilidad.
- Definir aprobadores según la matriz HITL.
- Separar `APPROVED`, acción, resultado y cierre.
- Auditar cada transición.

**Gate de entrada:** insights validados e identidad/RBAC operativos.  
**Criterios de salida:**

- [ ] `requiresHumanApproval` es siempre verdadero.
- [ ] El sistema no puede ejecutar.
- [ ] Aprobar no cambia dispositivos ni configuración.
- [ ] Acciones de alto riesgo tienen doble revisión.
- [ ] Existe owner, medición y rollback.

## Fase 8 — Datasets

**Objetivo:** preparar datos reproducibles para análisis futuro.

Acciones:

- Definir propósito y owner de cada dataset.
- Catalogar fuentes y versiones.
- Aplicar anonimización o seudonimización apropiada.
- Separar real, test, demo y seed.
- Evaluar representatividad, leakage y sesgo.
- Registrar hash, esquema, retención y linaje.

**Gate de entrada:** datos gobernados y una hipótesis analítica concreta.  
**Criterios de salida:**

- [ ] Data Steward aprueba calidad y linaje.
- [ ] Privacy Reviewer aprueba usos personales/sensibles.
- [ ] Consentimiento cubre la finalidad.
- [ ] Dataset es reproducible.
- [ ] Split temporal evita leakage.
- [ ] No se interpreta la existencia de tablas `fs_*` como feature store operativo.

## Fase 9 — IA contextual

**Objetivo:** usar IA como asistente controlado sobre contexto permitido.

Acciones:

- Enviar solo contexto mínimo a través de `ai-gateway`.
- Aplicar redacción, clasificación y consentimiento.
- Registrar proveedor, modelo, prompt versionado y auditoría.
- Evaluar calidad, seguridad y costo.
- Mantener respuestas como borradores o candidatos.

**Gate de entrada:** datasets/contexto gobernados y gateway seguro.  
**Criterios de salida:**

- [ ] Ningún frontend llama directamente al proveedor.
- [ ] Datos sensibles están bloqueados o aprobados.
- [ ] El proveedor no usa datos para entrenamiento sin acuerdo.
- [ ] Salidas se evalúan con casos reales autorizados.
- [ ] IA no aprueba ni ejecuta.

## Fase 10 — ML futuro

**Objetivo:** evaluar modelos solo cuando aporten valor frente a reglas y baseline.

Acciones:

- Formular hipótesis y baseline.
- Ejecutar experimentos offline reproducibles.
- Evaluar rendimiento, sesgo, privacidad y drift.
- Definir monitoreo, rollback y aprobación.
- Pilotear con alcance limitado.

**Gate de entrada:** calidad, volumen, consentimiento, seguridad y beneficio demostrable.  
**Criterios de salida para considerar producción:**

- [ ] Baseline simple superado de forma significativa.
- [ ] Dataset y features versionados.
- [ ] Métricas de negocio y técnicas aprobadas.
- [ ] Evaluación de sesgo y privacidad completada.
- [ ] Monitoreo y rollback probados.
- [ ] Aprobación humana y organizacional documentada.
- [ ] La operación sigue siendo human-in-the-loop.

## 4. Qué no hacer todavía

- Crear agentes autónomos.
- Implementar RAG o embeddings.
- Crear una base vectorial.
- Exponer predicciones productivas.
- Mostrar recomendaciones sin revisión.
- Ejecutar automatizaciones por IA.
- Entrenar con datos reales de clientes.
- Construir dashboards avanzados de IA.
- Crear `learning-service` solo para reflejar una arquitectura ideal.
- Crear nuevas tablas o migrar las 88 tablas sin ADR.
- Activar el feature store preparado en SQL.
- Usar heartbeat no durable para tendencias.
- Tratar feedback en memoria como dato persistente.
- Integrar `ai-service` con nuevas funciones.
- Presentar el Learning Engine como funcional.

## 5. Criterios transversales para avanzar

Cada fase debe responder “sí” a estas preguntas:

### Producto

- [ ] Existe una decisión o problema real que la fase resuelve.
- [ ] La salida es comprensible y accionable por un humano.
- [ ] No se presenta demo como operación real.

### Datos

- [ ] Las fuentes tienen owner y contrato.
- [ ] Hay volumen y calidad suficientes.
- [ ] Seed, test y real están separados.
- [ ] Existe linaje y política de retención.

### Seguridad y privacidad

- [ ] Identidad y roles son confiables.
- [ ] Tenant y acceso están aislados.
- [ ] Consentimiento cubre la finalidad.
- [ ] Los datos están minimizados.
- [ ] Se auditan accesos y decisiones.

### Ingeniería

- [ ] Build y despliegue son reproducibles.
- [ ] Hay pruebas para contratos y estados.
- [ ] Los fallos downstream son observables.
- [ ] Existe rollback.
- [ ] No se agregó un owner duplicado.

### Human-in-the-loop

- [ ] El sistema no puede autoaprobar.
- [ ] Aprobar y ejecutar son operaciones separadas.
- [ ] El actor humano queda auditado.
- [ ] El resultado vuelve al ciclo de aprendizaje.

## 6. Prioridad inmediata

El siguiente paso no es implementar learning. El orden correcto es:

1. Aprobar boundaries y documentos.
2. Versionar el repositorio.
3. Agregar Maven Wrapper.
4. Validar builds y Compose.
5. Implementar identidad mínima.
6. Hacer durable heartbeat y estabilizar eventos.
7. Conectar dashboard a datos reales.
8. Aprobar ADR de ownership de learning.
9. Iniciar Fase 3 con observaciones simples y revisión humana.

Hasta completar los puntos 1 a 8, Learning Engine permanece congelado.

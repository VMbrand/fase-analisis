# Arquitectura de datos y aprendizaje - Cognitaria / Maximo Core

Documento base para estructurar la base de datos operacional, comercial y cognitiva del proyecto.

Fecha de referencia: 2 de junio de 2026.

Objetivo: definir como Cognitaria debe guardar informacion desde el inicio para convertir cada evento, piloto, cliente, instalacion, error, decision tecnica y feedback en conocimiento reutilizable para mejorar producto, ventas, soporte y futuros modelos de Machine Learning.

---

## 1. Principio rector

La empresa no debe construir IA sin datos propios, ni datos sin gobierno.

La base de datos debe servir a cuatro niveles:

```text
Nivel 1 - Operacion
  Guardar usuarios, dispositivos, eventos, reglas y auditoria.

Nivel 2 - Negocio
  Guardar clientes, pilotos, entrevistas, necesidades y oportunidades.

Nivel 3 - Conocimiento
  Guardar aprendizajes tecnicos, patrones, decisiones y documentacion reutilizable.

Nivel 4 - Machine Learning futuro
  Preparar datasets anonimizados, features, feedback y metricas de modelos.
```

La ruta correcta es primero capturar datos limpios, despues analizarlos, luego automatizar reglas, y solo despues entrenar o ajustar modelos.

---

## 2. Diferencia entre datos operativos, comerciales y cognitivos

| Tipo de dato | Ejemplo | Riesgo | Uso |
| --- | --- | --- | --- |
| Operativo IoT | `clap_detected`, temperatura, heartbeat | Bajo/medio | Automatizacion, monitoreo, soporte |
| Tecnico | firmware, errores, logs, versiones | Medio | Mantenimiento y mejora del producto |
| Comercial | nombre de negocio, contacto, necesidad | Medio | Ventas, segmentacion, seguimiento |
| Sensible | notas clinicas, datos psicologicos | Alto | Solo con consentimiento y controles reforzados |
| Feedback | "el dashboard no se entiende" | Bajo/medio | UX, ventas, producto |
| Aprendizaje interno | decision de arquitectura, error corregido | Bajo | Memoria institucional |
| Dataset anonimo | patrones de uso sin identidad personal | Bajo si esta bien anonimizado | ML, analitica, optimizacion |

Regla: ningun dato sensible debe enviarse a proveedores externos de IA sin autorizacion expresa, finalidad clara y control de trazabilidad.

---

## 3. Dominios de datos

### 3.1 Identidad y clientes

Guarda quien usa el sistema y bajo que contexto.

Entidades:

- `organizations`: empresa, hogar, consultorio o taller.
- `customer_contacts`: personas de contacto.
- `consents`: autorizaciones de tratamiento de datos.
- `subscriptions`: plan comercial y estado.

Uso:

- Segmentar mercado.
- Medir conversion.
- Gestionar clientes.
- Cumplir Habeas Data.

### 3.2 Pilotos y validacion

Guarda evidencia de mercado desde el inicio.

Entidades:

- `pilot_projects`: piloto por cliente o segmento.
- `customer_interviews`: entrevistas y necesidades.
- `pain_points`: problemas detectados.
- `value_hypotheses`: hipotesis de valor.
- `pilot_metrics`: metricas de exito.

Uso:

- Probar traccion.
- Preparar Fondo Emprender.
- Priorizar desarrollo.
- Construir casos de exito.

### 3.3 Operacion IoT

Ya existe una base inicial en el MVP.

Entidades existentes:

- `users`
- `devices`
- `events`
- `event_snapshots`
- `automation_rules`
- `rule_executions`
- `api_tokens`
- `audit_logs`

Uso:

- Registro de eventos.
- Estado de dispositivos.
- Automatizaciones.
- Seguridad.
- Trazabilidad.

### 3.4 Conocimiento del proyecto

Convierte decisiones y aprendizajes en memoria empresarial.

Entidades:

- `knowledge_items`: documento, decision, aprendizaje o patron.
- `project_evidence`: videos, fotos, anexos, cotizaciones.
- `technical_decisions`: decisiones de arquitectura.
- `incident_reports`: fallos y resoluciones.

Uso:

- Mejorar soporte.
- Evitar repetir errores.
- Documentar avances.
- Sustentar la postulacion.

### 3.5 Capa cognitiva y Machine Learning

Prepara el aprendizaje sin prometer IA prematura.

Entidades:

- `learning_observations`: observaciones limpias para analitica.
- `ml_datasets`: versionado de datasets.
- `ml_features`: variables calculadas.
- `model_registry`: modelos, versiones y estado.
- `model_evaluations`: metricas de rendimiento.
- `feedback_events`: validacion humana.

Uso:

- Detectar patrones de uso.
- Recomendar automatizaciones.
- Personalizar servicio por vertical.
- Medir si una sugerencia fue util o no.

---

## 4. Flujo de aprendizaje desde el inicio

```text
1. Cliente usa el sistema
2. Dispositivo genera evento
3. Backend persiste evento
4. Usuario corrige, aprueba, rechaza o comenta
5. Sistema guarda feedback
6. Analitica detecta patrones
7. Se genera sugerencia o mejora
8. Humano valida
9. Decision se guarda como aprendizaje
10. Producto se adapta al segmento
```

El aprendizaje no debe iniciar como "modelo autonomo". Debe iniciar como trazabilidad ordenada, analitica y feedback humano.

---

## 5. Modelo logico inicial

```text
organizations
  -> customer_contacts
  -> consents
  -> pilot_projects
      -> customer_interviews
      -> pain_points
      -> pilot_metrics
  -> users
      -> devices
          -> events
          -> event_snapshots
      -> automation_rules
      -> feedback_events

knowledge_items
  -> technical_decisions
  -> incident_reports
  -> project_evidence

learning_observations
  -> ml_features
  -> ml_datasets
      -> model_registry
          -> model_evaluations
```

---

## 6. Campos minimos por entidad nueva

### organizations

- `organizationId`
- `organizationType`: HOME, WORKSHOP, CLINIC, SME, INTERNAL
- `name`
- `city`
- `industry`
- `status`
- `metadata`
- `createdAt`

### customer_interviews

- `interviewId`
- `organizationId`
- `segment`
- `problemSummary`
- `currentWorkflow`
- `desiredOutcome`
- `willingnessToPay`
- `privacyConcerns`
- `rawNotes`
- `createdAt`

### pilot_projects

- `pilotId`
- `organizationId`
- `vertical`: HOME, TALLER, CARE, BUSINESS
- `objective`
- `successCriteria`
- `startDate`
- `endDate`
- `status`
- `resultSummary`

### feedback_events

- `feedbackId`
- `organizationId`
- `userId`
- `sourceType`: DASHBOARD, DEVICE, SUPPORT, INTERVIEW, AI_SUGGESTION
- `rating`
- `comment`
- `actionTaken`
- `createdAt`

### learning_observations

- `observationId`
- `organizationId`
- `sourceEntityType`
- `sourceEntityId`
- `observationType`: PATTERN, FAILURE, REQUEST, PREFERENCE, RISK, OPPORTUNITY
- `content`
- `confidence`
- `privacyLevel`
- `createdAt`

### ml_datasets

- `datasetId`
- `name`
- `purpose`
- `sourceTables`
- `anonymizationStatus`
- `version`
- `createdAt`

---

## 7. Politica de privacidad y seguridad de datos

### Clasificacion

| Nivel | Descripcion | Ejemplo | Control |
| --- | --- | --- | --- |
| PUBLIC | Informacion publicable | nombre comercial del producto | Sin restriccion critica |
| INTERNAL | Informacion interna | decisiones tecnicas | Acceso equipo |
| CONFIDENTIAL | Datos de cliente | contacto, negocio, instalacion | RBAC, auditoria |
| SENSITIVE | Datos sensibles | notas clinicas o psicologicas | Cifrado, consentimiento, acceso minimo |

### Reglas obligatorias

- Todo acceso sensible debe quedar en auditoria.
- Todo dataset para ML debe indicar finalidad.
- Todo dato personal debe tener autorizacion.
- Todo dato usado para entrenamiento debe anonimizarse si no es estrictamente necesario identificarlo.
- El ESP32 nunca debe enviar datos directamente a proveedores IA.
- Las APIs externas de IA solo se consumen desde backend controlado.
- Los pilotos de consultorios no deben mezclar datos clinicos con datos comerciales.

---

## 8. Machine Learning: enfoque correcto por fases

### Fase A: Datos historicos

No hay entrenamiento. Solo recoleccion limpia.

Objetivo:

- Capturar eventos.
- Registrar feedback.
- Medir uso.
- Detectar problemas.

### Fase B: Analitica descriptiva

Objetivo:

- Saber que eventos son frecuentes.
- Saber que reglas se usan.
- Saber que fallos se repiten.
- Saber que clientes tienen mayor interes.

### Fase C: Recomendaciones simples

Objetivo:

- Sugerir automatizaciones.
- Recomendar configuraciones por vertical.
- Priorizar soporte.
- Agrupar clientes por necesidad.

### Fase D: Modelos supervisados

Objetivo:

- Predecir abandono.
- Clasificar intenciones.
- Identificar patrones de uso.
- Recomendar planes.

### Fase E: Agentes y autonomia controlada

Objetivo:

- Ejecutar herramientas bajo permisos.
- Explicar decisiones.
- Aprender con aprobacion humana.
- Bloquear acciones riesgosas.

---

## 9. Como esto fortalece Fondo Emprender

Esta arquitectura permite argumentar que Cognitaria no solicita recursos solo para "hacer codigo". Solicita recursos para construir una unidad productiva basada en datos, hardware, software y empleo formal.

Argumentos clave:

- El codigo es propiedad intelectual.
- El hardware es producto fisico instalable.
- El servidor local es infraestructura de entrega.
- La base de datos es memoria operacional.
- Los datos de pilotos validan mercado.
- El aprendizaje mejora retencion y ventas.
- La seguridad habilita uso en sectores sensibles.
- La nomina se justifica por desarrollo, instalacion, soporte y comercializacion.

---

## 10. Entregables inmediatos

1. Crear migracion SQL inicial: `deployment/mysql/init/03-business-learning-schema.sql`.
2. Registrar entrevistas de validacion en formato estructurado.
3. Definir politica de datos para pilotos.
4. Documentar 3 pilotos objetivo.
5. Crear diccionario de datos inicial.
6. Preparar dashboard futuro de metricas Fondo Emprender:
   - pilotos activos,
   - empleos proyectados,
   - clientes interesados,
   - eventos procesados,
   - dispositivos instalados,
   - ingresos proyectados.


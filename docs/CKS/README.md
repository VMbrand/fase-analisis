# Cognitaria Knowledge System (CKS)

## Proposito

El Cognitaria Knowledge System es la estructura documental de largo plazo para Cognitaria Systems S.A.S. y Maximo Core. Su objetivo es conservar trazabilidad empresarial, tecnica, financiera, comercial, legal y de aprendizaje durante al menos 10 anos de crecimiento.

## Principios

- Separar vision, producto, arquitectura y ejecucion.
- Mantener evidencia verificable para cada afirmacion critica.
- Conectar decisiones con documentos fuente, responsables, fechas y consecuencias.
- Evitar conocimiento informal no registrado.
- Preparar la documentacion para auditoria, Fondo Emprender, inversion, clientes enterprise y escalamiento.
- Mantener seguridad y privacidad por diseno.
- Tratar IA como evolucion progresiva del sistema, no como dependencia prematura.

## Estructura

```text
docs/CKS/
  00_GOBIERNO_CKS/
  01_EMPRESA/
  02_MERCADO/
  03_CLIENTES/
  04_ENTREVISTAS/
  05_CARTAS_INTENCION/
  06_PILOTOS/
  07_EVIDENCIAS/
  08_FONDO_EMPRENDER/
  09_ARQUITECTURA/
  10_HARDWARE/
  11_SOFTWARE/
  12_IA/
  13_APP/
  14_ROADMAP/
  15_FINANZAS/
  16_LEGAL/
  17_DECISIONES_ARQUITECTONICAS/
  18_APRENDIZAJES/
  _templates/
```

## Convencion de nombres

Formato recomendado:

```text
YYYY-MM-DD__DOMINIO__descripcion-corta__vNN.md
YYYY-MM-DD__EVIDENCIA__cliente-o-evento__tipo__vNN.ext
ADR-0001__titulo-decision.md
```

Ejemplos:

```text
2026-06-02__ENTREVISTA__restaurante-demo__v01.md
2026-06-02__PILOTO__maximo-core-restaurante__v01.md
ADR-0001__event-driven-operational-memory.md
```

## Metadatos obligatorios

Cada documento operativo debe incluir:

- ID documental.
- Dominio CKS.
- Fecha de creacion.
- Ultima actualizacion.
- Responsable principal.
- Estado: borrador, en revision, aprobado, archivado.
- Version.
- Fuente o dependencia.
- Evidencias asociadas.
- Decisiones relacionadas.
- Riesgos asociados.

## Flujo documental

1. Crear documento desde una plantilla.
2. Registrar responsable y dependencias.
3. Asociar evidencia cuando exista.
4. Vincular decisiones, roadmap o riesgos.
5. Revisar por el rol correspondiente.
6. Marcar estado aprobado o archivado.
7. Actualizar matriz de trazabilidad.

## Roles permanentes

- Arquitecto Empresarial: coherencia entre estrategia, capacidades y modelo operativo.
- CTO: viabilidad tecnologica y evolucion de plataforma.
- Arquitecto de Software Enterprise: modularidad, contratos, integracion y mantenibilidad.
- Arquitecto Cloud: infraestructura, seguridad, disponibilidad y costos cloud.
- Arquitecto IoT: dispositivos, conectividad, telemetria y operacion fisica.
- Ingeniero Electronico: hardware, firmware, sensores, energia y manufactura.
- Arquitecto de IA: datos, modelos, automatizacion, evaluacion y gobernanza IA.
- Consultor Fondo Emprender: alineacion con plan de negocio y evidencias exigibles.
- CFO: sostenibilidad financiera, costos, unit economics y proyecciones.
- Estratega Comercial: mercado, ventas, pricing, canales y validacion.
- Especialista en Proteccion de Datos: privacidad, habeas data, consentimiento y riesgos legales.
- Product Manager: usuario, problema, roadmap, priorizacion y aprendizaje.


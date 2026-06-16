# Roadmap de preparacion para Machine Learning

## Etapa 0 - Evidencia trazable

Requisitos: fuentes, fechas, relaciones, estados, revision humana y seguridad.

Criterio de avance: al menos 95% de registros con origen valido, cero recomendaciones autoejecutadas y cola de revision operativa.

## Etapa 1 - Calidad y gobierno

Implementar consentimiento, clasificacion, retencion, borrado, seudonimizacion, catalogo, propietarios y controles de calidad.

Criterio de avance: datasets reproducibles, pruebas de calidad aprobadas y ningun dato sensible sin finalidad/base legal.

## Etapa 2 - Analitica descriptiva

Medir frecuencias, tendencias, cohortes, resultados de pilotos y calidad de dispositivos. No inferir causas automaticamente.

Criterio de avance: metricas estables, definiciones acordadas y reconciliacion con fuentes transaccionales.

## Etapa 3 - Analitica diagnostica

Comparar segmentos, versiones, ventanas y condiciones con hipotesis revisadas por especialistas.

Criterio de avance: hipotesis reproducibles y validacion humana documentada.

## Etapa 4 - Recomendaciones basadas en reglas

Operar reglas deterministas con explicacion y medir precision, utilidad, riesgo y rechazo.

Criterio de avance: baseline suficientemente estable para comparar un modelo.

## Etapa 5 - ML supervisado offline

Crear `DatasetRecord`, `FeatureRecord` y `ModelExperiment`; separar train/validation/test por tiempo o entidad; evaluar sesgo, fuga de datos, calibracion y drift.

Criterio de avance: mejora significativa contra baseline, aprobacion de privacidad/seguridad/negocio, rollback y monitoreo.

## Etapa 6 - Inferencia asistida

El backend controlado ejecuta inferencia y crea candidatos revisables. No hay acciones autonomas.

Criterio de avance: SLO, monitoreo, explicacion, trazabilidad de version y supervision humana demostrada.

## Datos necesarios

- eventos IoT normalizados y con reloj confiable;
- contexto de dispositivo, firmware y entorno;
- objetivos y metricas de pilotos;
- feedback con consentimiento;
- decisiones, resultados y etiquetas humanas;
- incidentes confirmados y falsos positivos;
- versiones de esquema, features y datasets.


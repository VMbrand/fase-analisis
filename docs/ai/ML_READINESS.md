# ML Readiness

Fecha: 2026-06-03

## Regla de esta fase

No se crean modelos IA, agentes ni automatizaciones avanzadas. Esta revision evalua si la base soporta aprendizaje futuro.

## Capacidad actual

- Capturar datos: parcial. Eventos, observaciones, entrevistas, pilotos y evidencias existen.
- Almacenar datos: parcial. SQL incluye tablas operacionales, cognitivas, analiticas y feature store.
- Clasificar datos: inicial. Hay categorias de aprendizaje y tipos de evento.
- Generar datasets: conceptual. Existen tablas `ml_datasets` y feature store, pero no pipeline.
- Generar features: conceptual. Hay estructura, no proceso validado.

## Que falta

- Politica de privacidad y anonimizado ejecutable.
- Calidad de datos: completitud, duplicados, validacion, lineage.
- Relacion fuerte entre fuente y aprendizaje.
- Pipeline ETL/ELT.
- Feature definitions gobernadas.
- Consentimiento y base legal por cliente.
- Evaluacion humana antes de usar datos sensibles.

## Que sobra o debe congelarse

- Model registry y feature store avanzados no deben crecer hasta tener datos reales y governance.
- Agentes IA deben permanecer fuera del alcance hasta cerrar seguridad y validacion.

## Que construir despues

1. Data quality checks.
2. Anonymization service.
3. Dataset builder manual supervisado.
4. Feature catalog minimo.
5. Evaluacion offline con datos anonimizados.
6. Solo despues, modelos o agentes.

## Veredicto

ML readiness: 4/10. La base conceptual existe, pero aun no hay datos gobernados ni pipeline confiable.

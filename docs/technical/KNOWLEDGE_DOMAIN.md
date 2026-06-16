# Knowledge Domain

## Objetivo

Capturar aprendizaje supervisado y trazable sin introducir IA avanzada todavia.

## Entidades

- `LearningObservation`
- `LearningCategory`
- `DecisionRecord`
- `Insight`
- `LessonLearned`

## APIs

- Crear y listar observaciones.
- Crear y listar decisiones.
- Crear insights.
- Listar aprendizajes.

## Regla inicial

Cuando se crea un insight, se genera una `LessonLearned` derivada para alimentar el tablero de aprendizajes.

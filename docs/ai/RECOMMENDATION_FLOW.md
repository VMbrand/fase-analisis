# Flujo de recomendaciones supervisadas

## Estados

`PENDING_REVIEW -> APPROVED | REJECTED -> IMPLEMENTED | ARCHIVED`

La API actual implementa creacion, aprobacion y rechazo. `IMPLEMENTED` exige en una fase posterior una accion humana registrada y evidencia del resultado.

## Creacion

Una recomendacion puede ser creada manualmente con evidencia o por una regla determinista. El detector actual:

1. Cuenta eventos por `deviceId + eventType`.
2. Exige un umbral minimo.
3. Crea o actualiza un `PatternCandidate`.
4. Al duplicar el umbral, propone investigar el evento.
5. Mantiene la recomendacion en `PENDING_REVIEW`.

El conteo prueba repeticion, no causalidad. La descripcion nunca debe afirmar causa raiz sin investigacion.

## Revision humana

El revisor verifica:

- fuentes accesibles y coherentes;
- finalidad y consentimiento;
- cantidad y ventana temporal de evidencia;
- falsos positivos o datos faltantes;
- impacto, riesgo y reversibilidad;
- responsable y plan de validacion.

La identidad del revisor y fecha quedan registradas. Aprobar solo autoriza planificar; no llama Automation Domain ni Device Domain.

## API protegida

`/api/v1/learning/**` exige `X-Cognitaria-Admin-Key`, comparada con `COGNITARIA_LEARNING_API_KEY`. Si la variable no existe, la API responde 503. Esta barrera es temporal: cloud requiere OIDC, RBAC, rotacion en secret manager y auditoria por usuario.

## Evidencia de resultado

Tras una implementacion humana se debe registrar una `DecisionRecord`, las metricas antes/despues y el resultado. Solo entonces puede medirse precision:

- tasa de aprobacion;
- tasa de implementacion;
- beneficio observado;
- recomendaciones revertidas;
- falsos positivos;
- tiempo hasta revision.


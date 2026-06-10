# Code Review y Checklist de Pull Request

## Objetivo

La revision valida comportamiento, arquitectura, seguridad y operabilidad. No es una inspeccion de estilo superficial.

## Contenido obligatorio del PR

```text
HU:
Objetivo:
Ambientes afectados:
Cambios:
No incluye:
APIs/tablas afectadas:
Pruebas ejecutadas:
Resultados:
Evidencias:
Riesgos:
Rollback:
Pendientes:
```

## Checklist del autor

### Alcance

- [ ] El PR implementa una sola HU.
- [ ] Solo contiene archivos relacionados.
- [ ] No modifica servicios legacy sin necesidad aprobada.
- [ ] No crea microservicios.
- [ ] No cambia dependencias sin justificacion.

### Backend

- [ ] Controllers delgados.
- [ ] Logica de negocio fuera de controllers.
- [ ] DTO y mappers; no entidades JPA expuestas.
- [ ] Validacion declarativa y de dominio.
- [ ] Errores controlados.
- [ ] Consultas y transacciones revisadas.
- [ ] OpenAPI actualizado.

### Seguridad

- [ ] Autorizacion verificada por endpoint.
- [ ] No hay secretos ni datos sensibles en codigo, logs o evidencias.
- [ ] No hay `localhost` ni URLs cloud hardcodeadas en Java.
- [ ] Se revisaron inyeccion, control de acceso y configuracion insegura.
- [ ] Dependencias y artefactos provienen de fuentes confiables.

### Pruebas

- [ ] Unit tests para reglas.
- [ ] Integration tests para persistencia/contratos cuando aplica.
- [ ] Casos exitosos y fallidos.
- [ ] Health check validado.
- [ ] Comandos y resultados incluidos.

## Checklist del revisor

- [ ] La HU cumple DoR y criterios de aceptacion.
- [ ] La responsabilidad pertenece a `cognitaria-core-service` o al modulo existente correcto.
- [ ] No existe duplicacion con servicios legacy.
- [ ] El modelo de dominio conserva invariantes.
- [ ] Los nombres expresan lenguaje de negocio.
- [ ] Los errores no filtran detalles internos.
- [ ] La configuracion es externa al codigo.
- [ ] Los cambios son compatibles con `local`, `test`, `dev` y `cloud`.
- [ ] Las pruebas realmente verifican el comportamiento.
- [ ] La documentacion permite reproducir la validacion.

## Severidad de hallazgos

| Nivel | Significado | Accion |
|---|---|---|
| Blocker | Secreto, perdida de datos, bypass de seguridad, arquitectura incorrecta | No integrar |
| Major | Regla rota, contrato incorrecto, prueba critica faltante | Corregir antes de integrar |
| Minor | Mantenibilidad, claridad o cobertura no critica | Corregir o registrar |
| Suggestion | Mejora opcional | A criterio del autor |

## Aprobacion

El PR se integra cuando:

- CI esta verde.
- No quedan `Blocker` ni `Major`.
- Existe al menos una aprobacion independiente para cambios productivos.
- El autor respondio los comentarios.
- Las evidencias no contienen secretos.

## Cambios documentales

Un PR solo documental puede omitir pruebas de codigo, pero debe validar:

- enlaces y rutas,
- consistencia entre documentos,
- comandos existentes,
- ausencia de secretos,
- alcance exacto de archivos.

# Definition of Ready

## Proposito

Una historia de usuario solo puede entrar a desarrollo cuando el equipo entiende el cambio, su alcance y como verificarlo. La DoR evita programar sobre supuestos y protege `cognitaria-core-service` de responsabilidades duplicadas.

## Checklist obligatorio

### Objetivo y alcance

- [ ] La historia tiene identificador, titulo y objetivo funcional.
- [ ] Se identifica el actor o rol beneficiado.
- [ ] El resultado esperado esta descrito en lenguaje de negocio.
- [ ] El alcance incluido y excluido esta escrito.
- [ ] Se confirma que no crea un microservicio ni duplica una capacidad existente.
- [ ] El bounded context responsable esta identificado.

### Reglas y aceptacion

- [ ] Las reglas de negocio estan enumeradas.
- [ ] Los criterios de aceptacion son observables y verificables.
- [ ] Se describen escenarios exitosos, errores y casos limite.
- [ ] Se define el comportamiento ante datos inexistentes, duplicados o invalidos.
- [ ] Se define si la operacion requiere autorizacion, auditoria o consentimiento.

### Contratos y datos

- [ ] Los endpoints afectados estan identificados.
- [ ] Los DTO de entrada y salida esperados estan definidos.
- [ ] Las entidades, agregados, tablas y migraciones afectadas estan identificadas.
- [ ] Las validaciones de entrada estan definidas.
- [ ] La compatibilidad hacia atras fue evaluada.
- [ ] Los eventos de dominio o integracion afectados estan identificados.
- [ ] La clasificacion de privacidad de los datos esta definida.

### Dependencias y ambientes

- [ ] Se conocen las dependencias internas y externas.
- [ ] Se confirma que MySQL sigue siendo suficiente o existe una ADR aprobada.
- [ ] El ambiente afectado esta marcado: `local`, `test`, `dev` o `cloud`.
- [ ] Las variables de entorno requeridas estan documentadas sin valores secretos.
- [ ] Existen datos de prueba reproducibles y no sensibles.
- [ ] Los riesgos tecnicos, operativos y de seguridad estan registrados.

### Plan de validacion

- [ ] Se definieron pruebas unitarias, integracion y API necesarias.
- [ ] Se identificaron health checks afectados.
- [ ] Se definio evidencia de aceptacion: logs sanitizados, respuestas HTTP, reporte o captura sin secretos.
- [ ] Se conoce el comando de compilacion y prueba.
- [ ] El Product Owner o responsable funcional acepta la historia para desarrollo.

## Gate

Una historia esta `READY` solo cuando todos los puntos aplicables estan completos. Los puntos no aplicables deben marcarse como `N/A` con justificacion.

Si falta una regla de negocio, contrato, validacion, dato de prueba o responsable, la historia vuelve a refinamiento.

## Plantilla de refinamiento

```text
HU:
Objetivo:
Actor:
Bounded context:
Incluye:
No incluye:
Reglas de negocio:
Criterios de aceptacion:
Endpoints:
DTO:
Entidades/tablas:
Validaciones:
Eventos:
Dependencias:
Datos de prueba:
Ambiente:
Riesgos:
Evidencia esperada:
Responsable de aceptacion:
```

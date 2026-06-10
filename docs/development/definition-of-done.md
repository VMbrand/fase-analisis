# Definition of Done

## Proposito

Una historia esta terminada cuando el cambio es verificable, mantenible, seguro y operable. "Funciona en mi equipo" no es un criterio de cierre.

## Checklist obligatorio

### Implementacion

- [ ] El alcance implementado coincide con la historia aprobada.
- [ ] No se crearon microservicios ni responsabilidades duplicadas.
- [ ] Los controllers son delgados.
- [ ] La logica de negocio vive en servicios de aplicacion o dominio.
- [ ] Las entidades JPA no se exponen como request o response.
- [ ] Se usan DTO, mappers y validacion de entradas.
- [ ] Los errores se manejan mediante `GlobalExceptionHandler` o mecanismo equivalente.
- [ ] No hay URLs, credenciales ni secretos hardcodeados.
- [ ] Los valores variables por ambiente usan variables de entorno.

### Calidad

- [ ] El backend compila con Java 21.
- [ ] Las pruebas nuevas y existentes aplicables pasan.
- [ ] Los endpoints principales fueron probados.
- [ ] Los casos invalidos retornan errores controlados.
- [ ] No se introdujeron archivos generados, logs o basura.
- [ ] No se cambiaron dependencias sin justificacion y revision.
- [ ] Swagger/OpenAPI fue actualizado cuando cambia un contrato.

### Seguridad

- [ ] Autenticacion y autorizacion fueron verificadas.
- [ ] No se registran tokens, passwords, API keys ni datos sensibles.
- [ ] La entrada se valida y la salida no expone datos internos.
- [ ] Se revisaron riesgos OWASP aplicables.
- [ ] Los secretos permanecen fuera de Git.
- [ ] `.env` no esta staged.

### Operacion y ambientes

- [ ] El health check sigue funcional.
- [ ] El ambiente afectado esta documentado.
- [ ] Existen comandos claros para ejecucion local y Docker.
- [ ] Las variables nuevas aparecen en documentacion o `.env.example` sin secretos.
- [ ] Existe rollback o estrategia de desactivacion cuando aplica.

### Documentacion y Git

- [ ] La documentacion tecnica y operativa esta actualizada.
- [ ] Las decisiones importantes tienen ADR.
- [ ] El diff contiene una sola funcionalidad coherente.
- [ ] `git status` fue revisado.
- [ ] La rama sigue la convencion del proyecto.
- [ ] El commit usa Conventional Commits.
- [ ] El PR contiene resumen, pruebas, riesgos y evidencias.
- [ ] La revision de codigo fue aprobada.

## Comandos minimos

Desde la raiz del monorepo:

```powershell
cd backend
mvn -pl cognitaria-core-service -am clean verify
```

Frontend, cuando aplica:

```powershell
cd frontend\jarvis-web
npm ci
npm run lint
npm run build
```

Firmware, cuando aplica:

```powershell
cd esp32\firmware
pio run
```

## Gate

Una historia esta `DONE` cuando:

1. Cumple criterios de aceptacion.
2. Compila y pasa las pruebas aplicables.
3. Tiene errores controlados y documentacion actualizada.
4. No contiene secretos ni cambios fuera de alcance.
5. Tiene evidencia revisable.
6. Puede ejecutarse en el ambiente declarado.

Los pendientes conocidos deben quedar registrados con responsable y prioridad; no pueden ocultar un criterio de aceptacion incumplido.

# Demo Cloud

## Objetivo

Publicar una demostracion remota, temporal y controlada de Cognitaria sin convertirla implicitamente en produccion.

## Principios

- Proveedor cloud neutral hasta que exista ADR.
- MySQL se mantiene para el MVP.
- Infraestructura separada de `local`, `test` y `dev`.
- Ningun secreto se almacena en Git.
- Todo endpoint publico usa TLS.
- Acceso y costos tienen limites.

## Arquitectura minima

```text
Internet
  -> TLS / reverse proxy
  -> cognitaria-core-service
  -> MySQL
```

Frontend estatico:

```text
CDN o hosting estatico
  -> API cloud configurada por ambiente
```

Los servicios legacy solo se despliegan si el guion los requiere.

## Checklist antes de cloud

### Gobierno

- [ ] Existe ADR o decision de proveedor/region.
- [ ] Responsable tecnico y responsable de costos definidos.
- [ ] Fecha de expiracion de la demo definida.
- [ ] Datos permitidos documentados.

### Seguridad

- [ ] TLS activo.
- [ ] Secretos en secret manager o variables protegidas.
- [ ] Credenciales distintas de local/dev.
- [ ] Acceso administrativo restringido.
- [ ] CORS limitado al dominio de demo.
- [ ] Swagger no esta expuesto publicamente sin control.
- [ ] Logs no contienen secretos ni PII.
- [ ] Backups y eliminacion de datos definidos.

### Aplicacion

- [ ] Imagen/artefacto corresponde a un commit identificado.
- [ ] CI esta verde.
- [ ] Perfil `cloud` activo.
- [ ] Health check funcional.
- [ ] Migraciones/esquema validados.
- [ ] Smoke tests ejecutados.
- [ ] Rollback preparado.

### Operacion

- [ ] Dominio/URL documentado internamente.
- [ ] Alertas basicas activas.
- [ ] Limites de presupuesto configurados.
- [ ] Ventana de demo y soporte acordados.
- [ ] Plan de contingencia disponible.

## Despliegue

El mecanismo concreto depende del proveedor aprobado. El pipeline debe inyectar:

```text
SPRING_PROFILES_ACTIVE=cloud
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
CORS_ALLOWED_ORIGINS
```

No usar comandos con passwords visibles en historial.

## Smoke tests

```text
GET /actuator/health
GET <endpoint publico de lectura aprobado>
POST <endpoint de demo con datos sinteticos>
```

Resultado esperado:

- TLS valido.
- Health `UP`.
- Autorizacion aplicada.
- Respuestas sin detalles internos.
- Persistencia MySQL confirmada.

## Rollback

1. Conservar artefacto anterior identificado.
2. Detener trafico hacia version defectuosa.
3. Restaurar version anterior.
4. No revertir migraciones destructivas automaticamente.
5. Registrar incidente y resultado.

## Plantilla DEPLOY REPORT

```markdown
# DEPLOY REPORT

## Identificacion
- Fecha/hora:
- Ambiente: cloud
- Proveedor/region:
- Responsable:
- Rama:
- Commit:
- Version/artefacto:

## Alcance
- HU incluidas:
- Componentes desplegados:
- Cambios de base de datos:
- Variables agregadas o modificadas (solo nombres):

## Validacion
- CI:
- Health check:
- Smoke tests:
- URLs verificadas:
- Resultado:

## Seguridad
- TLS validado:
- Secretos gestionados:
- CORS validado:
- Logs revisados:
- Datos usados:

## Riesgos y observaciones
- Riesgos conocidos:
- Incidentes:
- Mitigaciones:

## Rollback
- Version anterior:
- Procedimiento:
- Resultado del rollback, si se ejecuto:

## Aprobacion
- Responsable tecnico:
- Responsable funcional:
- Estado: SUCCESS | PARTIAL | ROLLED_BACK | FAILED
```

## Cierre de demo

- Revocar accesos temporales.
- Rotar secretos expuestos operativamente.
- Exportar evidencia sanitizada.
- Eliminar datos temporales segun politica.
- Apagar recursos innecesarios.
- Registrar costos e incidentes.

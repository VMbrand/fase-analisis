# Git Workflow

## Objetivo

Mantener cambios pequenos, auditables y reversibles. `main` representa una linea estable; no se trabaja directamente sobre ella.

## Ramas

| Tipo | Convencion | Ejemplo |
|---|---|---|
| Documentacion | `docs/<HU>-<descripcion>` | `docs/HU-000-CAVY-industrial-workflow` |
| Funcionalidad | `feature/<HU>-<descripcion>` | `feature/HU-010-device-registration` |
| Correccion | `fix/<HU>-<descripcion>` | `fix/HU-021-event-validation` |
| Seguridad | `security/<HU>-<descripcion>` | `security/HU-030-token-redaction` |
| Mantenimiento | `chore/<descripcion>` | `chore/update-local-runbook` |

No usar ramas genericas como `cambios`, `prueba` o `final`.

## Flujo

1. Verificar DoR.
2. Actualizar la rama base sin reescribir historia compartida.
3. Crear una rama por historia.
4. Implementar una sola funcionalidad.
5. Ejecutar pruebas y revisar secretos.
6. Crear commits pequenos y coherentes.
7. Publicar la rama.
8. Abrir Pull Request.
9. Resolver comentarios sin force push.
10. Integrar mediante squash merge o estrategia aprobada.
11. Eliminar la rama remota despues del merge.

## Comandos

```powershell
git status --short --branch
git switch main
git pull --ff-only
git switch -c docs/HU-000-CAVY-industrial-workflow
```

Agregar solo archivos del alcance:

```powershell
git add docs/development/definition-of-ready.md
git add docs/development/definition-of-done.md
git diff --cached
```

Commit:

```powershell
git commit -m "docs(HU-000): define industrial workflow and environment strategy"
```

Publicacion:

```powershell
git push -u origin docs/HU-000-CAVY-industrial-workflow
```

## Conventional Commits

Formato:

```text
<type>(<scope>): <descripcion>
```

Tipos permitidos:

- `feat`
- `fix`
- `docs`
- `test`
- `refactor`
- `security`
- `chore`
- `ci`

## Reglas de proteccion

- No trabajar directamente sobre `main`.
- No hacer `git push --force` sobre ramas compartidas.
- No usar `git reset --hard` para descartar trabajo ajeno.
- No mezclar documentacion, refactor y funcionalidad no relacionada.
- No subir `.env`, llaves, dumps, logs ni artefactos.
- No aprobar el propio PR como unica revision para cambios de riesgo.
- No integrar con CI fallando.

## Repositorio oficial recomendado

El monorepo debe publicarse en un repositorio dedicado, no reutilizar repositorios personales de otros proyectos.

Nombre recomendado:

```text
pilo77/cognitaria-maximo-core
```

Para presentacion a Fondo Emprender:

- Usar una descripcion clara del producto.
- Mantener README ejecutivo y tecnico.
- Excluir secretos y datos de clientes.
- Publicar evidencia sanitizada.
- Conservar historial de HU, PR, pruebas y releases.

## Estrategia inicial

Si el repositorio remoto esta vacio, primero se crea una linea base revisada en `main`. Las HU posteriores se publican por ramas y PR.

No se debe crear como primer commit remoto una rama aislada que contenga solo una parte del monorepo sin definir antes la linea base.

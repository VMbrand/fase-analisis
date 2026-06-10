# Estrategia de Ambientes

## Objetivo

Definir configuracion reproducible para `local`, `test`, `dev` y `cloud` sin hardcodear valores ni secretos.

## Matriz

| Ambiente | Proposito | Infraestructura | Datos | Perfil Spring |
|---|---|---|---|---|
| `local` | Desarrollo diario | Procesos locales y/o Docker | Sinteticos | `local` |
| `test` | Pruebas automatizadas | Testcontainers o recursos efimeros | Sinteticos y aislados | `test` |
| `dev` | Integracion compartida/local demo estable | Docker Compose o host controlado | Demo sanitizada | `dev` |
| `cloud` | Demo remota controlada | Servicios cloud aprobados | Demo sanitizada | `cloud` |

## Reglas comunes

- Todo valor variable usa variable de entorno.
- No se incluyen secretos reales en `application.yml`.
- `.env` es local y esta ignorado por Git.
- `.env.example` solo contiene nombres y valores ficticios.
- No se hardcodea `localhost` en clases Java.
- No se hardcodean URLs cloud.
- MySQL es la base del MVP salvo ADR aprobada.
- Cada ambiente usa credenciales y bases separadas.
- Los logs identifican ambiente, version y correlation ID, nunca secretos.

## Variables base

```text
SPRING_PROFILES_ACTIVE
SERVER_PORT
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
SPRING_FLYWAY_ENABLED
CORS_ALLOWED_ORIGINS
LOG_LEVEL
```

Variables de integraciones o IA solo se agregan al componente que las consume.

## Perfil `local`

- Desarrollo interactivo.
- MySQL local o contenedor.
- Datos descartables.
- Logs legibles.
- Swagger habilitado solo para desarrollo.
- CORS limitado al frontend local configurado por ambiente.

Ejemplo:

```powershell
$env:SPRING_PROFILES_ACTIVE="local"
$env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/maximo_db"
cd backend
mvn -pl cognitaria-core-service -am spring-boot:run
```

## Perfil `test`

- Sin dependencia de servicios compartidos.
- Base efimera o Testcontainers.
- Fixtures deterministas.
- No consume APIs pagas.
- No usa credenciales de `dev` o `cloud`.

```powershell
cd backend
mvn -pl cognitaria-core-service -am test -Dspring.profiles.active=test
```

## Perfil `dev`

- Integracion estable previa a demo.
- MySQL y servicios requeridos mediante Docker Compose.
- Datos de demostracion sanitizados.
- Health checks obligatorios.
- Acceso restringido al equipo.

## Perfil `cloud`

- Recursos separados de produccion futura.
- Secretos en secret manager o variables protegidas del runtime.
- TLS obligatorio en acceso publico.
- Base MySQL administrada o contenedor aprobado para demo temporal.
- Backups y procedimiento de eliminacion de datos.
- Acceso por minimo privilegio.
- Observabilidad y presupuesto configurados.

## Precedencia de configuracion

```text
Variables de entorno
  > secretos del runtime
  > application-<profile>.yml sin secretos
  > application.yml con defaults no sensibles
```

## Local development

Flujo recomendado:

1. Copiar `.env.example` a `.env`.
2. Completar valores locales sin compartir el archivo.
3. Levantar MySQL.
4. Ejecutar `cognitaria-core-service`.
5. Ejecutar pruebas.
6. Levantar frontend si aplica.
7. Verificar health y OpenAPI.

## Gate de ambiente

Un ambiente esta listo cuando:

- variables requeridas estan presentes,
- health check responde,
- migraciones/esquema estan validados,
- no comparte secretos con otro ambiente,
- datos son apropiados para su finalidad,
- existe comando reproducible de arranque y parada.

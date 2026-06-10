# Demo Local

## Objetivo

Ejecutar una demostracion estable en un equipo controlado, sin depender de internet salvo que una funcionalidad lo requiera expresamente.

## Alcance recomendado

- MySQL.
- `cognitaria-core-service` como nucleo productivo.
- Frontend React/Vite cuando forma parte del guion.
- ESP32 o simulador cuando forma parte de la demo.
- Servicios legacy solo si son indispensables y estan documentados.

## Preparacion

Desde la raiz:

```powershell
Copy-Item .env.example .env
docker compose -f deployment\docker-compose.yml --env-file .env up -d mysql
```

Backend:

```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE="dev"
mvn -pl cognitaria-core-service -am spring-boot:run
```

Frontend:

```powershell
cd frontend\jarvis-web
npm ci
npm run dev
```

Las variables reales se completan localmente. Nunca se pegan en la documentacion o evidencia.

## Checklist antes de demo local

### Repositorio

- [ ] Rama y commit de demo identificados.
- [ ] `git status` revisado.
- [ ] `.env` no esta staged.
- [ ] No hay archivos temporales, dumps o logs.

### Backend y datos

- [ ] MySQL esta saludable.
- [ ] `cognitaria-core-service` compila.
- [ ] El perfil activo es `dev` o el aprobado.
- [ ] El health check responde.
- [ ] Los datos de demo son sinteticos o sanitizados.
- [ ] Los endpoints del guion fueron probados.

### Frontend

- [ ] `npm run build` termina correctamente.
- [ ] No aparecen secretos en DevTools.
- [ ] Las URLs provienen de configuracion de ambiente.
- [ ] Estados vacio, carga y error son presentables.

### Dispositivo

- [ ] ESP32 o simulador esta identificado.
- [ ] WiFi y backend URL no estan hardcodeados para el cliente.
- [ ] Heartbeat/eventos funcionan.
- [ ] Existe plan de respaldo con simulador.

### Presentacion

- [ ] Guion de 5-10 minutos ensayado.
- [ ] Credenciales de demo funcionan.
- [ ] Notificaciones y ventanas innecesarias estan cerradas.
- [ ] Existe captura o video de respaldo.
- [ ] Se conoce el procedimiento de recuperacion.

## Validacion

```powershell
curl.exe http://localhost:8090/actuator/health
curl.exe http://localhost:8090/api-docs
```

Resultado esperado:

- Health HTTP `200`.
- Estado `UP`.
- OpenAPI disponible en ambiente de demo.

## Recuperacion

Si falla el backend:

1. Revisar MySQL.
2. Revisar variables de entorno.
3. Reiniciar solo el componente afectado.
4. Usar evidencia grabada si no se recupera en cinco minutos.

Si falla ESP32:

1. Verificar provisioning WiFi.
2. Usar simulador.
3. No editar firmware durante la presentacion.

## Evidencia posterior

- Fecha y responsable.
- Commit mostrado.
- Funcionalidades demostradas.
- Health check.
- Resultado.
- Incidentes y acciones.
- Capturas sanitizadas.

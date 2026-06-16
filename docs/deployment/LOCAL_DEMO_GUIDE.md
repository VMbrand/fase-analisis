# Local Demo Guide — Cognitaria / Maximo Core

## Control documental

| Campo | Valor |
|---|---|
| Estado | Guía objetivo, no validada |
| Fecha de corte | 2026-06-14 |
| Ambiente | `local-demo` |
| Datos | Sintéticos y etiquetados como demo |
| Restricción | Los comandos son secuencia futura; no fueron ejecutados |

## 1. Propósito

Definir cómo preparar y ejecutar una demo local reproducible, sin depender de cloud y sin presentar seeds, mocks o fallos silenciosos como producto funcional.

## 2. Estado actual

- La demo local aún no está validada.
- Frontend y backend no fueron compilados en esta fase.
- Docker y ambos Compose no fueron validados.
- No existe Maven Wrapper.
- Los datos demo no están separados formalmente.
- El dashboard usa principalmente `platformSeed.ts` y `adminData.ts`.
- Algunas pantallas hacen fallback a datos mock cuando la API falla.
- El chat conserva información en `localStorage`; el historial MySQL existe, pero identidad/tenant siguen inseguros.
- El Compose raíz no incluye frontend, Core ni identidad.
- El Compose de `deployment` usa servicios legacy y un Nginx ausente.
- `demo.sh` pertenece a MVP#1, usa rutas/credenciales fijas y no representa el runtime actual.
- El commit base y remote siguen pendientes.

Por lo anterior, esta guía no debe anunciarse como runbook ejecutable hasta completar los gates.

## 3. Requisitos previos

### Software

- Java 21.
- Maven Wrapper, pendiente de agregar.
- Node.js y NPM compatibles con `frontend/jarvis-web`.
- Docker Desktop con Engine disponible.
- Cliente HTTP para smoke tests.
- Git con remote oficial configurado antes de una demo formal.

### Repositorio

- Rama de demo identificada.
- Commit base existente.
- Worktree controlado.
- `.env` local ignorado.
- `.env.example` actualizado con nombres, no valores reales.
- Compose canónico aprobado.

### Infraestructura

- MySQL 8.0 en Docker.
- Base exclusiva de `local-demo`.
- Puertos libres.
- Backup o capacidad de recrear la base demo.
- Sin conexión a bases reales.

## 4. Arquitectura mínima de demo

```text
Navegador
  -> jarvis-web local
      -> ai-gateway, solo para chat aprobado
      -> device-service
      -> event-service
      -> cognitaria-core-service, solo cuando se valide su ownership comercial

Servicios backend
  -> MySQL local-demo

ESP32 o simulador
  -> event-service/endpoint aprobado
```

Componentes excluidos por defecto:

- `ai-service` legacy;
- Learning Engine;
- automatizaciones entre procesos;
- tool calling operativo;
- audio;
- feature store/ML;
- phpMyAdmin durante una presentación no técnica.

## 5. Flujo esperado de preparación

Esta secuencia describe el estado objetivo. Cada paso es un gate.

### Paso 1 — Verificar versión

- Confirmar rama y commit.
- Confirmar que no hay secretos staged.
- Registrar versión de Java, Node, NPM y Docker.
- Confirmar que el artefacto corresponde al commit.

### Paso 2 — Levantar MySQL

- Usar el Compose canónico solo para MySQL.
- Usar credenciales locales no reutilizadas.
- Confirmar health de MySQL.
- Ejecutar migraciones versionadas o, mientras no existan, la secuencia de scripts aprobada en una base nueva.
- No eliminar volúmenes sin confirmar que son descartables.

### Paso 3 — Levantar backend

Orden P0 recomendado:

1. `device-service`.
2. `event-service`.
3. `ai-gateway`, si el chat está dentro del guion.
4. `cognitaria-core-service`, solo para módulos comerciales aprobados.
5. `user-service`, cuando exista identidad real.

No levantar `ai-service`, Learning o automation por inercia.

### Paso 4 — Validar health

Para cada servicio:

- proceso vivo;
- conexión MySQL;
- esquema JPA válido;
- dependencias requeridas disponibles;
- versión/commit identificable;
- logs sin excepciones críticas.

Un endpoint funcional no sustituye Actuator. Actuator `UP` no sustituye el smoke test.

### Paso 5 — Levantar frontend

- Configurar URL de AI Gateway y Core mediante variables Vite.
- Deshabilitar mocks para las pantallas presentadas como reales.
- Mantener etiquetas visibles para módulos demo.
- Verificar loading, empty, error y retry.
- Confirmar que no se envían secretos al navegador.

### Paso 6 — Cargar datos demo

- Cargar un dataset determinista.
- Registrar su versión.
- No usar los seeds actuales como evidencia comercial.
- Confirmar que todas las entidades demo se pueden borrar sin afectar desarrollo.

### Paso 7 — Probar dispositivo demo

- Registrar un dispositivo sintético.
- Confirmar ownership demo.
- Emitir heartbeat/evento.
- Verificar persistencia tras reinicio cuando se implemente la prueba.
- Mostrar “Última conexión”, no detalles ESP32 en Client Mode.

### Paso 8 — Probar eventos demo

- Emitir `device.heartbeat`.
- Emitir `user.attention_started`.
- Confirmar respuesta, persistencia y consulta.
- Confirmar que frontend muestra fuente demo.

### Paso 9 — Probar pilotos y evidencias

- Solo después de aprobar el modelo comercial canónico.
- Crear cliente demo, piloto, métrica y evidencia sintética.
- Confirmar relaciones y estados.
- No mostrar conteos de Fondo Emprender derivados de seeds.

### Paso 10 — Probar Client Mode

- Inicio.
- Mi dispositivo + Asistente.
- Historial + Chat.
- Soporte.

No mostrar JSON, ESP32, microservicios, firmware o logs.

## 6. Datos demo

### Dataset mínimo recomendado

| Tipo | Cantidad sugerida | Características |
|---|---:|---|
| Usuarios demo | 2 | Admin y cliente, cuando exista auth |
| Organizaciones demo | 2 | Nombres ficticios explícitos |
| Dispositivos demo | 2 | Uno online y uno offline |
| Eventos demo | 10-20 | Heartbeat y atención con timestamps coherentes |
| Prospectos demo | 3 | Sin datos personales reales |
| Entrevistas demo | 3 | Notas sintéticas |
| Pilotos demo | 2 | Uno activo y uno planeado |
| Evidencias demo | 3 | Archivos o URIs ficticios identificados |
| Conversaciones demo | 1-2 | Contenido no sensible |

### Reglas

- Usar prefijo o metadato `DEMO`.
- Nombres, emails y teléfonos deben ser ficticios.
- No copiar conversaciones, entrevistas o evidencias reales.
- No usar secretos en payloads.
- No mezclar demo con datos de validación comercial.
- Mantener fecha de creación reproducible o documentada.
- Permitir reset seguro y acotado.

### Seeds frente a demo

| Seed | Demo |
|---|---|
| Facilita arranque técnico | Demuestra un caso de producto |
| Puede ser mínimo y genérico | Debe ser coherente entre pantallas |
| No constituye evidencia | Nunca se presenta como cliente real |
| Puede vivir en fixtures controlados | Requiere versión y guion |
| No debe aparecer silenciosamente | Debe identificarse como demo |

## 7. Variables locales conceptuales

No se incluyen valores reales.

```text
SPRING_PROFILES_ACTIVE=<local-demo>
SPRING_DATASOURCE_URL=<jdbc-mysql-local-demo>
SPRING_DATASOURCE_USERNAME=<local-demo-user>
SPRING_DATASOURCE_PASSWORD=<local-demo-secret>
CORS_ALLOWED_ORIGINS=<frontend-local-url>
JWT_SECRET=<local-demo-only-secret>
JARVIS_AI_DEFAULT_PROVIDER=<approved-provider-or-mock>
OPENAI_API_KEY=<optional-local-secret>
OLLAMA_BASE_URL=<optional-local-url>
ESP32_API_KEY=<local-demo-device-secret>
VITE_JARVIS_GATEWAY_URL=<browser-accessible-gateway-url>
VITE_CORE_API_URL=<browser-accessible-core-url>
VITE_APP_MODE=<approved-mode>
VITE_ENABLE_MOCKS=<false-for-real-demo-flows>
VITE_ENV_NAME=<local-demo>
```

Estas variables son objetivo. Algunas no están implementadas con esos nombres.

## 8. Checklist antes de demo local

### Git y configuración

- [ ] Remote oficial configurado.
- [ ] Commit exacto identificado.
- [ ] Worktree sin cambios inesperados.
- [ ] `.env` ignorado y no versionado.
- [ ] No hay secretos en README, scripts o capturas.

### Build

- [ ] Maven Wrapper disponible.
- [ ] Build backend OK.
- [ ] Pruebas disponibles OK.
- [ ] `npm ci` OK.
- [ ] Build frontend OK.
- [ ] Artefactos corresponden al mismo commit.

### MySQL

- [ ] Contenedor MySQL healthy.
- [ ] Esquema inicializado sin errores.
- [ ] Datos demo separados.
- [ ] Backup/reset documentado.
- [ ] No se usa una base real.

### Backend

- [ ] `device-service` health OK.
- [ ] `event-service` health OK.
- [ ] `ai-gateway` health OK si aplica.
- [ ] Core health OK si aplica.
- [ ] Swagger OK solo si se mostrará.
- [ ] Endpoints principales probados.
- [ ] Logs sin errores críticos.
- [ ] Ningún HTTP 200 oculta un fallo downstream.

### Frontend

- [ ] Consume backend real para las pantallas del guion.
- [ ] Mocks desactivados o etiquetados.
- [ ] Loading/error/empty visibles.
- [ ] Client Mode oculta lenguaje técnico.
- [ ] No hay tokens o secretos en DevTools.
- [ ] No se usa `VITE_DEV_USER_ID` como seguridad.

### Producto

- [ ] Dispositivo demo visible.
- [ ] Evento demo persistido.
- [ ] Piloto/evidencia real de demo, si están en alcance.
- [ ] Chat durable validado, si está en alcance.
- [ ] AI mock claramente etiquetada.
- [ ] Guion ensayado.
- [ ] Captura/video de contingencia sanitizado.

## 9. Guion de demo recomendado

### Demo 1 — Health + dashboard

Objetivo: demostrar que el sistema está disponible y que la UI distingue datos reales, demo y no disponibles.

- Mostrar health de los servicios del guion.
- Abrir dashboard.
- Explicar que el ambiente es `local-demo`.
- No mostrar métricas seed como tracción real.

### Demo 2 — Dispositivo demo

Objetivo: mostrar registro y estado simple.

- Abrir “Mi dispositivo”.
- Mostrar estado y última conexión.
- En Admin Mode, mostrar identificador y diagnóstico mínimo.

### Demo 3 — Evento demo

Objetivo: demostrar flujo físico/digital.

- Emitir evento sintético o desde Maximo Node.
- Confirmar persistencia.
- Ver evento reciente en Admin.
- Mostrar actualización simple en Client Mode.

### Demo 4 — Piloto y evidencia

Objetivo: conectar producto con validación empresarial.

- Abrir piloto demo.
- Mostrar objetivo, estado, métrica y evidencia.
- Identificar todo como demo.

### Demo 5 — Chat

Solo si:

- identidad mínima funciona;
- historial MySQL sobrevive reinicio;
- tenant/ownership está controlado;
- AI real o mock está claramente identificada;
- no hay datos sensibles.

## 10. Contingencias

| Fallo | Respuesta |
|---|---|
| MySQL no inicia | No continuar; revisar volumen/puerto y usar evidencia grabada |
| Backend no compila | Cancelar promoción; no editar en vivo |
| Health falla | Reiniciar solo componente y revisar logs sanitizados |
| Frontend no conecta | Revisar variables Vite/CORS; no cambiar URLs en código |
| ESP32 falla | Usar simulador aprobado |
| AI falla | Desactivar módulo o mostrar estado no disponible |
| Chat pierde historial | No demostrar chat como funcional |
| Datos demo inconsistentes | Detener y recargar dataset versionado |

## 11. Evidencia posterior

Registrar:

- fecha y responsable;
- rama y commit;
- ambiente;
- servicios mostrados;
- health checks;
- datos demo usados;
- endpoints probados;
- resultado por demo;
- incidentes;
- logs revisados;
- capturas sanitizadas;
- pendientes y decisión de repetir.

## 12. Qué no hacer todavía

- Ejecutar `demo.sh` como fuente oficial sin actualizarlo y validarlo.
- Usar el Compose amplio como runtime canónico.
- Mostrar Learning, recomendaciones o automatización como reales.
- Depender de OpenAI/Gemini para completar el guion.
- Resetear volúmenes sin confirmar el ambiente.
- Mostrar phpMyAdmin a un cliente final.
- Presentar seeds como pilotos o clientes reales.
- Modificar código, firmware o configuración durante la presentación.


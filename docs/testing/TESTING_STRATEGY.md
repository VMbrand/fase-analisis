# Testing Strategy - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Estado: estrategia documental; no se ejecutaron builds ni pruebas

## 1. Proposito

Definir una estrategia de calidad que permita validar el MVP de Cognitaria sin
frenar el avance con pruebas excesivas. La estrategia prioriza riesgos reales,
flujos demostrables y evidencia reproducible antes que porcentajes de cobertura.

El orden obligatorio es:

1. build reproducible;
2. smoke tests;
3. endpoints criticos;
4. integracion local;
5. seguridad y privacidad P0;
6. frontend;
7. firmware;
8. local-demo;
9. cloud, solo despues de aprobar local-demo.

## 2. Estado actual resumido

- No existe Maven Wrapper.
- No hay build backend validado.
- No hay build frontend validado.
- Docker y ambos Compose no estan validados.
- No hay remote oficial ni baseline Git completo.
- No se ejecutaron pruebas en esta fase.
- Se encontraron 15 metodos `@Test` en seis clases:
  - cuatro pruebas unitarias de Conversation API en `ai-gateway`;
  - cuatro pruebas de device/event/validation en Core;
  - siete pruebas de Learning en Core, dominio congelado.
- Las pruebas actuales usan mocks y no demuestran arranque Spring, HTTP, MySQL,
  seguridad, contratos o integracion entre procesos.
- El parent `pom.xml` declara Spring Test, Security Test y Testcontainers.
- No se encontraron usos de `@SpringBootTest`, `MockMvc`, `@WebMvcTest`,
  `@DataJpaTest`, `@Container` o `MySQLContainer`.
- Failsafe incluye `*IT.java`, pero no se encontraron integration tests.
- No existe configuracion JaCoCo ni reporte de cobertura.
- `device-service`, `event-service`, `user-service`, `shared`,
  `automation-service` y `ai-service` no tienen tests observados.
- Frontend no tiene Vitest/Jest/Testing Library/Playwright; solo `build` y
  verificacion TypeScript mediante `lint`.
- Firmware no tiene tests unitarios/hardware-in-the-loop; su build previo no se
  repitio en esta fase.
- No existe CI en `.github`.
- Dashboard sigue usando principalmente seeds.
- Heartbeat del bridge no es durable.
- `X-User-Id` es inseguro; JWT, tenant y ownership son P0.
- AI, Learning, tools y automatizaciones estan congelados.
- Cloud permanece bloqueado.

### 2.1 Inventario de pruebas existentes

| Area | Clase | Metodos | Tipo | Valor actual | Limitacion |
|---|---|---:|---|---|---|
| Chat | `ConversationServiceTest` | 4 | Unit con Mockito | Ownership por `userId`, persistencia conceptual e idempotencia | No HTTP, MySQL, JWT ni tenant |
| Device Core duplicado | `DeviceTest` | 1 | Unit dominio | Estado BOOT -> ONLINE | No prueba `device-service` canónico |
| Event Core duplicado | `EventApplicationServiceTest` | 1 | Unit con mock | Mapeo de evento | Dominio Core congelado |
| Event Core duplicado | `DeviceEventServiceTest` | 1 | Unit con mock | Serializacion de payload | No prueba `event-service` canónico |
| Validacion | `ValidationServiceTest` | 1 | Unit con mock | Crear cliente potencial | No controller, DB ni seguridad |
| Learning | `LearningApplicationServiceTest` | 7 | Unit con mock | Human review y modelos | Learning congelado; no cuenta como P0 |

Las pruebas existentes deben conservarse si compilan, pero no pueden usarse
para declarar listo el runtime actual.

## 3. Principios de testing

1. **Primero build.** Una suite no aporta si el modulo no compila.
2. **Primero riesgo P0.** Devices, events, chat durable, errores e identidad.
3. **Prueba el owner canónico.** No duplicar cobertura en Core congelado.
4. **Smoke antes que cobertura.** Arranque y health preceden metricas.
5. **MySQL para integracion.** H2 puede servir en unit/slice, no certifica
   compatibilidad MySQL.
6. **No cobertura artificial.** No fijar 80% global en el MVP.
7. **Errores son parte del contrato.** Un fallo downstream no puede parecer 200.
8. **Pruebas negativas obligatorias.** Usuario, tenant y dispositivo incorrectos.
9. **Datos sinteticos.** Nunca PII, secretos o credenciales reales.
10. **Evidencia reproducible.** Commit, ambiente, comando y resultado.
11. **Congelado no equivale a funcional.** Learning, tools y Automation no son
    criterios de salida.
12. **Flaky test es defecto.** Debe aislarse, corregirse o retirarse del gate con
    decision documentada.
13. **Manual donde aporta.** UX, dispositivo fisico y demo requieren checklist.
14. **Cloud no corrige local.** No promover si local-demo falla.

## 4. Piramide de pruebas recomendada

| Capa | Objetivo | Volumen relativo | Velocidad | Gate MVP |
|---|---|---:|---|---|
| Unit | Reglas y transformaciones | Alto | Segundos | Si, focalizado |
| API/controller | Status, validacion, errores, auth | Medio | Segundos/minutos | Si |
| Integration | Spring + MySQL + servicios criticos | Bajo/medio | Minutos | Si |
| Contract | Compatibilidad consumidor/proveedor | Bajo | Minutos | Si en P0 critico |
| Frontend component | Estados y lenguaje | Medio | Segundos | P0 progresivo |
| Frontend E2E | Flujos Admin/Client | Bajo | Minutos | Local-demo |
| Firmware host/manual | Payload/estado/retry | Medio | Variable | Si |
| Hardware-in-loop | WiFi, boton y backend | Bajo | Manual | Antes de demo fisica |
| Smoke | Arranque y endpoints esenciales | Muy bajo | Minutos | Siempre |
| Manual QA | UX y demo completa | Checklist | Manual | Antes de demo |

La piramide no exige instalar todas las herramientas al mismo tiempo. Cada
dependencia de testing debe introducirse en una HU posterior y aprobada.

## 5. Build verification

### P0

- Java 21 disponible.
- Maven Wrapper agregado y versionado.
- Parent y modulos activos compilan desde checkout limpio.
- Frontend instala dependencias de lockfile y ejecuta TypeScript/build.
- Firmware compila con configuracion sin secretos.
- Compose canónico pasa validacion de sintaxis.
- Artefactos identifican commit.

### Resultado esperado

| Componente | Gate | Evidencia |
|---|---|---|
| Backend | `mvnw verify` o matriz de modulos aprobada | log y resumen por modulo |
| Frontend | `npm ci`, lint y build | log y directorio generado |
| Firmware | `pio run` | environment, version y resultado |
| Compose | config valida | archivo/commit evaluado |

No se ejecuta ninguna de estas acciones en este prompt.

## 6. Smoke tests

Smoke P0, sin verificar negocio profundo:

- MySQL acepta conexion y schema esperado.
- Cada servicio activo arranca.
- Liveness responde.
- Readiness distingue dependencia caida.
- `device-service`, `event-service` y `ai-gateway` responden en su puerto.
- Conversation API puede acceder a MySQL si se incluye en runtime.
- Frontend carga sin error fatal.
- No aparecen secretos en logs.

Un Actuator `UP` no reemplaza una operacion de negocio minima.

## 7. Backend testing

### 7.1 P0

#### device-service

- Crear dispositivo valido.
- Rechazar identificador duplicado.
- Consultar dispositivo propio.
- Retornar 404 uniforme para desconocido.
- Validar payload y estados.
- Registrar heartbeat cuando sea durable.
- Confirmar `lastSeen` despues de persistir y reiniciar.
- No usar `userId = 1L` despues de identity baseline.

#### event-service

- Registrar `device.heartbeat`.
- Registrar `user.attention_started`.
- Rechazar event type/payload invalido.
- Idempotencia por `deviceId + eventId`.
- Listar por device, type y fecha.
- Persistencia tras reinicio.
- No devolver 200 cuando persistencia/downstream falla.

#### ai-gateway / Conversation API

- Crear conversacion.
- Enviar y persistir mensaje.
- Repetir idempotency key sin segunda ejecucion.
- Listar solo conversaciones propias.
- Persistir mensaje de error seguro.
- Recuperar historial tras reinicio.
- No considerar `/api/v1/ai/chat` RAM como canónico.
- No usar localStorage como fuente de verdad.

#### Core comercial

- Crear cliente potencial demo.
- Crear piloto demo.
- Registrar evidencia demo.
- Validaciones obligatorias.
- Respuesta de error estandar.
- Solo cuando Core tenga owner/runtime aprobado.

#### error handling

- 400 para validacion.
- 401 para credencial ausente/invalida.
- 403 para permiso insuficiente.
- 404 sin enumeracion sensible.
- 409 para conflicto/idempotencia.
- 429 para rate limit futuro.
- 502/503/504 para downstream.
- Correlation ID presente.

### 7.2 P1

- Repository tests con MySQL efimero.
- Paginacion y orden estable.
- Concurrencia de idempotencia.
- Rotacion/revocacion de device credential.
- Retencion y archivado de conversaciones.
- Auditoria de acciones criticas.
- Descarga autorizada de evidencia.
- Pruebas de migraciones cuando exista baseline versionado.

### 7.3 P2

- Performance baseline de eventos.
- Resiliencia/circuit breaker.
- Recuperacion de backups.
- Compatibilidad de versiones de API.
- Learning solo como observaciones supervisadas, despues del ADR.

No son P0: recomendaciones, aprobaciones Learning, ML, tools o Automation.

## 8. Frontend testing

### 8.1 P0

- Render de vistas principales.
- Navegacion Admin Mode.
- Navegacion Client Mode.
- Separacion logica y visual Admin/Client.
- Loading, empty, error, offline, retry y success.
- API real para devices/events cuando exista.
- Client Mode no muestra ESP32, JSON, firmware, microservicios o logs.
- Seeds/mocks tienen etiqueta y no aparentan datos reales.
- Error backend se traduce a mensaje humano.
- Chat usa Conversation API durable cuando se declare canónico.
- Recarga del navegador no convierte localStorage en historial autoritativo.
- Build frontend como gate.

### 8.2 P1

- Component tests para tablas, formularios y validaciones.
- Accesibilidad basica: teclado, focus, labels y contraste.
- Responsive en viewports mobile/desktop.
- Permisos ocultan y bloquean acciones.
- Abort/timeout de requests.
- CORS/preflight en ambiente local-demo.

### 8.3 P2

- E2E estable de flujos completos.
- Visual regression de pantallas criticas.
- Performance de carga.
- Compatibilidad de navegadores definida.

No se selecciona framework en este documento. Vitest/Testing Library y
Playwright son candidatos, sujetos a una HU que modifique dependencias.

## 9. ESP32 testing

### 9.1 P0

- Compilar firmware objetivo.
- Configuracion vacia falla de forma clara sin imprimir password/key.
- Estado BOOT y conexion WiFi controlada.
- Manejo de WiFi no disponible.
- Boton produce un solo evento por accion.
- JSON cumple contrato.
- Envia `device.heartbeat`.
- Envia `user.attention_started`.
- Incluye `eventId`, deviceId y firmware.
- No llama proveedores IA.
- No imprime password WiFi ni API key.
- Backend no disponible produce retry con backoff/control.
- No entra en loop agresivo.

### 9.2 P1

- Replay/idempotencia.
- Key revocada.
- Dispositivo desconocido.
- Payload maximo.
- Reinicio durante envio.
- Recuperacion despues de perdida WiFi.
- Factory reset y reprovisioning.

### 9.3 P2

- Hardware-in-loop automatizado.
- Secure boot/flash encryption.
- OTA firmada y rollback.
- Pruebas de larga duracion.

Audio no se prueba como capacidad funcional del MVP; se verifica que quede
deshabilitado/no anunciado.

## 10. Contract tests

Contratos P0:

- ESP32 -> Event API.
- ESP32 -> heartbeat durable.
- Frontend -> Device API.
- Frontend -> Event API.
- Frontend -> Conversation API.
- AI Gateway -> event/device service.
- Modelo estandar de errores.

Cada contrato debe fijar:

- metodo/path/version;
- headers;
- schema request/response;
- status codes;
- ejemplos;
- campos opcionales;
- compatibilidad hacia atras.

El consumidor no debe depender de campos internos no documentados.

## 11. Seguridad y privacidad

### Antes de implementar JWT

- Prueba de caracterizacion que demuestra que `X-User-Id` es inseguro.
- Inventario de endpoints `permitAll`.
- Verificacion estatica de secretos/logs.
- CORS local documentado.

### Despues de implementar JWT P0

- Sin token -> 401.
- Token invalido/expirado -> 401.
- Rol insuficiente -> 403.
- Tenant A no accede a tenant B.
- Usuario no accede a conversacion/dispositivo ajeno.
- Frontend no puede sobrescribir `sub`, rol o tenant.
- Device key invalida/revocada -> respuesta uniforme.
- Endpoint interno no es accesible por cliente.
- CORS rechaza origen no permitido.
- Logs no contienen token, password, WiFi, prompt o PII innecesaria.

### Privacidad

- Datos demo son sinteticos.
- Consentimiento requerido bloquea uso no autorizado.
- Revocacion bloquea nuevos usos.
- IA externa recibe contexto minimizado.
- Seeds no alimentan Learning ni metricas reales.
- Descarga/exportacion queda auditada.

## 12. Datos de prueba

| Tipo | Uso | Ejemplo | Regla |
|---|---|---|---|
| Fixture unitario | Regla aislada | device/event in-memory | Determinista |
| Seed estructural | Catalogos | estados/tipos | No evidencia |
| Demo sintetica | Local-demo | empresa/persona ficticia | Etiqueta `DEMO` |
| MySQL efimero | Integracion | dataset por suite | Se destruye al terminar |
| Stub externo | Provider/downstream | timeout/429/500 | No llamar proveedor real |
| Hardware fixture | ESP32 | device ID de laboratorio | Key no real/rotatoria |

Datos demo minimos:

- usuario admin demo;
- usuario client demo;
- tenant demo;
- dispositivo demo;
- heartbeat/eventos demo;
- cliente potencial y piloto demo;
- evidencia sintetica sin PII.

Prohibido:

- datos personales reales;
- documentos o audio reales;
- API keys de providers;
- passwords de ambientes;
- `.env` versionado;
- copiar base cloud/produccion;
- respuestas IA reales como golden test no determinista.

## 13. Local demo acceptance y cloud readiness

### 13.1 Local demo acceptance tests

La local-demo se valida como sistema, no como suma de unit tests.

Casos obligatorios:

- arranque desde instrucciones limpias;
- MySQL y servicios P0 healthy;
- dataset demo identificado;
- crear/consultar dispositivo;
- enviar/persistir/listar evento;
- frontend consume datos reales;
- Client Mode no muestra lenguaje tecnico;
- fallo de backend produce error y retry;
- reinicio conserva datos declarados durables;
- logs no contienen secretos;
- segunda persona reproduce el guion.

La aceptacion usa `docs/testing/MVP_ACCEPTANCE_CRITERIA.md`.

### 13.2 Cloud readiness tests

Cloud no se ejecuta en P0 documental. Antes de promover deben existir pruebas
para:

- artefacto/imagen construido desde commit aprobado;
- puerto dinamico y perfil cloud;
- TLS;
- CORS con origen exacto;
- secrets configurados fuera del repositorio;
- JWT, tenant, ownership y device auth;
- liveness/readiness desde la plataforma;
- MySQL cloud privado y backup;
- restore probado;
- logs sin PII/secrets;
- Swagger/metrics restringidos;
- rollback a version anterior;
- smoke post-deploy.

Un PASS local no implica PASS cloud. La promocion requiere reporte independiente
y sigue bloqueada hasta completar seguridad P0.

## 14. Regression tests

Una correccion P0 debe agregar una prueba que falle antes y pase despues.

Suite de regresion minima:

- idempotencia de eventos y mensajes;
- ownership de conversaciones;
- tenant isolation;
- errores no retornan 200;
- heartbeat persiste tras reinicio;
- Client Mode no muestra lenguaje tecnico;
- secrets no aparecen en logs;
- dashboard no vuelve a seeds en flujo principal.

## 15. Manual QA checklist

- [ ] Version/commit identificable.
- [ ] Ambiente y datos demo identificados.
- [ ] Servicios activos y health correcto.
- [ ] Admin Mode navega.
- [ ] Client Mode navega.
- [ ] Dispositivo demo visible.
- [ ] Evento demo persistido y visible.
- [ ] Errores muestran mensaje controlado.
- [ ] Reinicio no pierde datos declarados durables.
- [ ] Logs revisados sin secretos.
- [ ] No hay PII real.
- [ ] Learning/tools/Automation no aparentan estar activos.
- [ ] Chat se etiqueta segun capacidad real.
- [ ] Evidencia de prueba archivada.

## 16. Quality gates por fase

| Gate | Condicion | Bloquea |
|---|---|---|
| Q0 Baseline | Git, remote, Wrapper, lockfiles | Cualquier implementacion P0 |
| Q1 Build | Backend/frontend/firmware compilan | Smoke |
| Q2 Smoke | DB/servicios/health | Integracion |
| Q3 Core APIs | devices/events/chat/error | Local-demo |
| Q4 Security | JWT/tenant/ownership/device auth | Cloud |
| Q5 Product | Admin/Client y datos reales demo | Demo externa |
| Q6 Recovery | backup/restore/rollback | Cloud |

## 17. Cobertura

No fijar porcentaje global antes de Q1-Q3. Despues:

- medir cobertura como diagnostico;
- exigir pruebas sobre cambios P0 y defectos;
- observar branch coverage en reglas de negocio;
- excluir codigo generado/configuracion con criterio;
- no usar cobertura para declarar integracion o seguridad.

Meta inicial sugerida, no gate contractual: cobertura significativa de casos
criticos, no un numero global.

## 18. Que no probar todavia como funcional

- Learning Engine.
- Recomendaciones y aprobaciones.
- Automatizaciones reales.
- ML, datasets, features o entrenamiento.
- Tools y MCP operativos.
- Cloud demo.
- Chat avanzado/contextual.
- Audio/STT.
- Multi-provider fallback.

Se pueden crear pruebas de bloqueo para asegurar que esas capacidades no se
presenten o ejecuten.

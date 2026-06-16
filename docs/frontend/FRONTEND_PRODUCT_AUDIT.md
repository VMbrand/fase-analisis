# Frontend Product Audit - Cognitaria / Maximo Core

**Fecha de referencia:** 13 de junio de 2026  
**Estado:** auditoria documental; no implementada  
**Frontend auditado:** `frontend/jarvis-web`  
**Restriccion:** no se ejecutaron builds, pruebas, frontend ni Docker en esta fase.

## 1. Proposito del documento

Este documento audita `jarvis-web` como experiencia de producto, no solamente
como interfaz visual. El objetivo es determinar:

- que pantallas representan capacidad real;
- que pantallas usan datos semilla;
- que flujos son demostraciones;
- que componentes estan desconectados;
- que debe ver el equipo interno;
- que debe ver el cliente final;
- que condiciones deben cumplirse antes de conectar APIs.

La presencia de una ruta, tarjeta, tabla o boton no demuestra que exista una
capacidad productiva. Una pantalla se considera real solo si:

1. consume una API con owner aprobado;
2. el contrato esta documentado;
3. maneja loading, empty, error y permisos;
4. no oculta fallos mediante datos mock silenciosos;
5. su dato es durable cuando el caso de uso lo requiere;
6. fue validada mediante build y prueba funcional.

Esta auditoria no declara el frontend validado porque no se ejecuto su build.

## 2. Estado actual resumido

### 2.1 Estado confirmado

- `frontend/jarvis-web` es el frontend activo.
- El shell actual separa visualmente Admin Mode y Client Mode.
- La navegacion usa rutas hash definidas en `platformSeed.ts`.
- El dashboard activo usa principalmente datos semilla.
- Dispositivos, eventos, health, pilotos, automatizaciones y alertas visibles
  usan datos semilla.
- El chat intenta usar conversaciones persistentes de `ai-gateway`.
- Si el backend no esta disponible, el chat conserva sesiones en
  `localStorage` y genera respuestas locales.
- Existe un dashboard administrativo anterior con cliente de Core, formularios
  y estados de carga/error, pero no participa en el render activo.
- Existen componentes de una consola JARVIS anterior que no participan en el
  render activo.

### 2.2 Estado backend relevante

- `docs/backend/BACKEND_SERVICE_BOUNDARIES.md` ya documenta los service
  boundaries.
- `device-service` es el owner recomendado de dispositivos y heartbeat.
- `event-service` es el owner recomendado de eventos.
- `cognitaria-core-service` es el candidato para validacion comercial, pilotos,
  evidencias y conocimiento revisado.
- `ai-gateway` es la frontera recomendada para IA y conversaciones.
- `ai-service` esta congelado como legacy/mock.
- El learning duplicado esta congelado.
- Los dominios device/event dentro de Core estan congelados.

### 2.3 Estado de validacion

- No se ejecutaron builds en esta fase.
- No se ejecuto el frontend.
- No se ejecutaron pruebas.
- No se ejecuto Maven.
- No se ejecuto Docker.
- El backend y Docker Compose siguen sin validacion completa.
- La rama actual es `docs/HU-000-CAVY-industrial-workflow`.
- No existe remote configurado.
- El commit base del producto sigue pendiente.
- `docs/backend/BACKEND_SERVICE_BOUNDARIES.md` aparece sin seguimiento.

### 2.4 Clasificacion del producto actual

| Area | Clasificacion |
|---|---|
| Shell, layout y navegacion | Implementacion visual activa |
| Dashboard Admin | Demo con datos semilla |
| Dispositivos Admin | Demo con datos semilla |
| Eventos Admin | Demo con datos semilla |
| Pilotos Admin | Demo con datos semilla |
| Health de servicios | Demo con datos semilla |
| Client Home | Demo con datos semilla y chat parcialmente real |
| Client Device | Demo con datos semilla |
| Client History/Chat | Chat parcialmente real; contexto del dispositivo es seed |
| Client Support | Chat parcialmente real; panel de contexto es seed |
| Learning y recomendaciones | Mock/experimental; congelar |
| Dashboard administrativo anterior | Desconectado del render activo |

## 3. Mapa del frontend

### 3.1 Estructura principal

```text
frontend/jarvis-web/
|-- src/
|   |-- admin/
|   |   |-- AdminDashboard.tsx
|   |   |-- adminData.ts
|   |   `-- types.ts
|   |-- api/
|   |   |-- coreApi.ts
|   |   `-- jarvisClient.ts
|   |-- app/
|   |   `-- CognitariaApp.tsx
|   |-- components/
|   |   |-- ChatWindow.tsx
|   |   |-- Composer.tsx
|   |   |-- Esp32Panel.tsx
|   |   |-- LearningLab.tsx
|   |   |-- MaximoNodeEventsView.tsx
|   |   |-- MessageBubble.tsx
|   |   |-- RightDrawer.tsx
|   |   |-- Sidebar.tsx
|   |   |-- SystemStatus.tsx
|   |   `-- ToolsPanel.tsx
|   |-- design-system/
|   |   |-- icons.tsx
|   |   `-- tokens.ts
|   |-- layouts/
|   |   `-- AppShell.tsx
|   |-- modes/
|   |   |-- admin/AdminMode.tsx
|   |   `-- client/ClientMode.tsx
|   |-- modules/
|   |   |-- automations/
|   |   |-- chat/
|   |   |-- devices/
|   |   |-- events/
|   |   |-- integrations/
|   |   `-- support/
|   |-- shared/
|   |   |-- components/
|   |   |-- hooks/
|   |   |-- services/platformSeed.ts
|   |   `-- types/platform.ts
|   |-- styles/app.css
|   |-- types/jarvis.ts
|   |-- App.tsx
|   `-- main.tsx
|-- package.json
|-- package-lock.json
|-- vite.config.ts
`-- README.md
```

### 3.2 Arbol de render activo

```text
main.tsx
  -> App.tsx
     -> CognitariaApp
        -> usePlatformNavigation
        -> AppShell
           -> AdminMode o ClientMode
```

El archivo `src/admin/AdminDashboard.tsx` no es el `AdminDashboard` que se
renderiza desde `AdminMode.tsx`. Existe una funcion local con el mismo nombre en
`AdminMode.tsx`. Esta duplicidad nominal aumenta el riesgo de modificar el
dashboard equivocado.

### 3.3 Rutas activas

La navegacion usa `window.location.hash`, no un router con guards.

#### Admin

| Ruta | Vista actual | Fuente actual |
|---|---|---|
| `/admin/dashboard` | Dashboard, metricas, health y eventos | Seed |
| `/admin/devices` | Cards, tabla y diagnostico | Seed |
| `/admin/events` | Monitor de eventos | Seed |
| `/admin/services` | Health de servicios | Seed |
| `/admin/logs` | Placeholder `Roadmap` | Ninguna |
| `/admin/pilots` | Tabla de pilotos | Seed |
| `/admin/clients` | Placeholder `Roadmap` | Ninguna |
| `/admin/usage` | Placeholder `Roadmap` | Ninguna |
| `/admin/device-config` | Placeholder `Roadmap` | Ninguna |
| `/admin/health` | Health de servicios | Seed |
| `/admin/esp32` | Diagnostico tecnico | Seed |
| `/admin/automations` | Lista de automatizaciones | Seed |
| `/admin/integrations` | Placeholder `Roadmap` | Ninguna |
| `/admin/ai-lab` | Mensaje experimental | Ninguna |
| `/admin/audit` | Tabla definida en componente | Seed local |
| `/admin/internal-archive` | Referencias internas | Seed local |

#### Cliente

| Ruta | Vista actual | Fuente actual |
|---|---|---|
| `/client/home` | Metricas, dispositivo, chat compacto, eventos y alertas | Seed; chat parcialmente real |
| `/client/device` | Dispositivo, diagnostico y automatizaciones | Seed |
| `/client/activity` | Chat e historial de conversaciones | API + local fallback; dispositivo/eventos seed |
| `/client/support` | Chat y contexto de soporte | API + local fallback; contexto seed |

### 3.4 Layout y navegacion

`AppShell` aporta:

- sidebar;
- selector Admin/Cliente;
- topbar;
- titulo de ruta;
- descripcion;
- navegacion responsive basica.

Riesgos:

- cualquier visitante puede cambiar a Admin Mode;
- no existen guards ni roles reales;
- la ruta tecnica se muestra en el topbar;
- Client Mode ve la marca interna `Maximo Core`;
- la nota de seguridad del sidebar usa lenguaje tecnico;
- los botones Buscar y Actualizar no tienen accion conectada;
- la ruta por defecto es Admin Dashboard.

La separacion actual es visual, no de seguridad ni producto.

### 3.5 Componentes activos principales

| Componente | Uso | Estado |
|---|---|---|
| `AppShell` | Shell Admin/Client | Activo |
| `AdminMode` | Resolver vistas Admin | Activo |
| `ClientMode` | Resolver vistas Client | Activo |
| `MetricGrid` | Metricas | Activo, seed |
| `MaximoNodeCard` | Resumen de dispositivo | Activo, seed |
| `DeviceTable` | Inventario | Activo, seed |
| `DeviceDiagnostics` | Diagnostico | Activo, seed |
| `EventMonitor` | Eventos | Activo, seed |
| `ServiceHealthCards` | Health | Activo, seed |
| `AutomationList` | Automatizaciones | Activo, seed |
| `AlertsPanel` | Alertas cliente | Activo, seed local |
| `CodexChat` | Chat e historial | Activo, parcialmente real |
| `SupportPanel` | Chat y contexto | Activo, parcialmente real |

### 3.6 Componentes duplicados o desconectados

| Componente/ruta | Problema | Decision recomendada |
|---|---|---|
| `src/admin/AdminDashboard.tsx` | Dashboard anterior con Core API; no esta en render activo | Congelar y evaluar rescate de patrones, no conectar en paralelo |
| `AdminDashboard` local en `AdminMode.tsx` | Mismo nombre, implementacion diferente | Renombrar solo en fase de refactor posterior |
| `coreApi.ts` | Cliente de Core usado solo por dashboard desconectado | Congelar hasta aprobar contratos Core |
| `ChatWindow` + `Composer` | Chat anterior no usado por app activa | Congelar |
| `Sidebar` + `RightDrawer` | Shell JARVIS anterior desconectado | Congelar |
| `Esp32Panel` | Panel tecnico realista, pero desconectado | Candidato exclusivo Admin despues de heartbeat durable |
| `LearningLab` | Learning heuristico desconectado | Congelar |
| `SystemStatus` | Estado tecnico desconectado | Candidato Admin |
| `ToolsPanel` | Tools/agente desconectado | Congelar; no mostrar a cliente |
| `MaximoNodeEventsView` | Consulta API, pero solo vive en dashboard desconectado | Rescatar patron despues de definir cliente API |

No se recomienda eliminar estos componentes ahora. Primero deben estar
versionados y debe existir una decision de consolidacion.

### 3.7 Servicios API existentes

#### `jarvisClient.ts`

Capacidades:

- conversaciones persistentes;
- chat legacy;
- health del gateway;
- estado de proveedor;
- tools;
- contexto y memoria;
- estado/simulacion ESP32;
- learning heuristico;
- dispositivos mediante facade IA;
- eventos mediante tool.

Problemas:

- agrega `X-User-Id` controlado por frontend;
- usa `VITE_DEV_USER_ID`;
- envia `userId: 1` y `role: OPERATOR`;
- usa `VITE_JARVIS_GATEWAY_URL` o construye puerto `8087`;
- no implementa timeout con `AbortController`;
- no detecta cuerpos HTTP 200 con `accepted: false`;
- mezcla chat, IoT, learning, tools y sistema en un solo cliente;
- `archiveConversation` duplica logica HTTP;
- expone contratos internos al navegador.

#### `coreApi.ts`

Capacidades:

- clientes potenciales;
- entrevistas;
- cartas de intencion;
- pilotos;
- dispositivos;
- eventos;
- evidencias;
- aprendizajes.

Problemas:

- esta ligado al dashboard desconectado;
- usa `VITE_CORE_API_URL` con fallback hardcodeado a `localhost:8090`;
- llama endpoints device/event duplicados de Core que estan congelados;
- no tiene timeout ni error envelope;
- no tiene autenticacion;
- transforma respuestas con defaults que pueden ocultar datos incompletos.

### 3.8 Hooks y estado

| Hook/estado | Uso | Evaluacion |
|---|---|---|
| `usePlatformNavigation` | Modo y rutas hash | Simple, sin guard ni autorizacion |
| `useChatSession` | Sesiones, mensajes, API y localStorage | Es la capa de estado mas completa |
| Estado local en `AppShell` | Sidebar mobile | Adecuado para UI |
| Estado local en dashboard anterior | API, loading, error, forms | Desconectado |
| Estado global | No existe | Aceptable para MVP si se definen boundaries claros |

No es necesario introducir una libreria global de estado antes de conectar las
primeras APIs. Primero deben separarse estado servidor, estado de formulario y
estado UI.

### 3.9 Assets, tipos y utilidades

- No se observo una carpeta de assets dentro de `src`.
- Los iconos provienen de `lucide-react`.
- Los tokens existen en `design-system/tokens.ts`, pero el CSS tambien contiene
  valores directos.
- `shared/types/platform.ts` modela datos semilla de plataforma.
- `types/jarvis.ts` modela contratos del gateway.
- No se observo generacion automatica de tipos OpenAPI.
- No se observaron pruebas frontend en el arbol inspeccionado.

## 4. Admin Mode actual

### 4.1 Que existe

- dashboard general;
- inventario de dispositivos;
- monitor de eventos;
- health de servicios;
- diagnostico ESP32;
- pilotos;
- automatizaciones;
- auditoria mock;
- archivo interno;
- placeholders de logs, clientes, metricas, configuracion e integraciones;
- laboratorio IA informativo.

### 4.2 Que usa datos reales

Ninguna vista del `AdminMode` activo consume directamente APIs reales.

Existe codigo desconectado que intenta consumir:

- Core mediante `coreApi.ts`;
- eventos mediante una tool de `ai-gateway`.

Ese codigo no convierte el Admin Mode activo en una experiencia conectada.

### 4.3 Que usa datos semilla

- metricas generales;
- dispositivos;
- eventos;
- servicios;
- pilotos;
- automatizaciones;
- auditoria;
- alertas derivadas;
- diagnostico.

### 4.4 Que esta desconectado

- clientes potenciales;
- entrevistas;
- cartas de intencion;
- evidencias;
- metricas de pilotos;
- logs;
- configuracion;
- estado real de APIs;
- alertas downstream;
- learning real;
- recomendaciones reales.

### 4.5 Que debe conservarse

- `AppShell`;
- separacion modular de `AdminMode`;
- tablas con scroll horizontal;
- cards de health;
- monitor de eventos;
- componentes de dispositivo;
- patrones loading/error del dashboard anterior;
- cliente de conversaciones y su idempotencia.

Conservar no significa declarar conectado.

### 4.6 Que debe congelarse

- laboratorio IA;
- learning visible;
- recomendaciones;
- automatizaciones visuales;
- integraciones futuras;
- configuracion de hardware;
- simulaciones presentadas sin etiqueta;
- dashboard anterior como segundo shell;
- endpoints device/event de `coreApi.ts`.

### 4.7 Que debe conectarse

Orden:

1. health;
2. dispositivos;
3. heartbeat durable;
4. eventos;
5. clientes potenciales;
6. entrevistas;
7. cartas de intencion;
8. pilotos y metricas;
9. evidencias;
10. chat autenticado.

Learning y recomendaciones esperan una fuente real aprobada.

## 5. Client Mode actual

### 5.1 Que existe

- Inicio;
- Mi Dispositivo;
- Chat/actividad;
- Soporte;
- resumen de estado;
- acciones visuales;
- eventos recientes;
- alertas;
- chat con historial;
- automatizaciones simples.

### 5.2 Que falta

- autenticacion;
- ownership del dispositivo;
- dato real de estado;
- ultima conexion durable;
- historial real filtrado por cliente;
- soporte/ticket real;
- permisos;
- estados de error en todas las pantallas;
- una promesa de valor simple en el primer viewport;
- evidencia de que botones de accion ejecutan algo.

### 5.3 Que puede confundir al cliente

- selector visible Admin/Cliente;
- acceso visual a Admin sin autenticacion;
- `Maximo Core` como nombre interno;
- ruta `/client/...` visible;
- `Device ID`;
- firmware;
- dBm;
- conteo de eventos;
- tipos como `device.heartbeat`;
- estado `stale`;
- automatizaciones;
- boton `Reinicio futuro`;
- errores de backend incluidos en mensajes de chat;
- `Modo local` sin explicar sus limites;
- chat duplicado en Inicio, Actividad y Soporte;
- eventos, alertas y acciones basadas en seed presentadas sin etiqueta.

### 5.4 Lenguaje tecnico que debe ocultarse

- ESP32;
- firmware;
- device ID;
- JSON;
- payload;
- heartbeat;
- RSSI/dBm;
- event-service;
- device-service;
- ai-gateway;
- Core;
- provider;
- tool;
- trace ID;
- HTTP status;
- downstream.

### 5.5 Experiencia que debe simplificarse

Client Mode debe limitarse a:

1. Inicio.
2. Mi Dispositivo + Asistente.
3. Historial + Chat.
4. Soporte.

El cliente debe responder en menos de 60 segundos:

- esta funcionando;
- cuando se conecto por ultima vez;
- que ocurrio recientemente;
- que accion puede realizar;
- como pedir ayuda.

## 6. Datos mock, seed y reales

| Pantalla | Tipo de dato | Fuente actual | Fuente esperada | Riesgo | Accion |
|---|---|---|---|---|---|
| Admin Dashboard | Metricas | `platformSeed.ts` | APIs owner + agregacion | Presenta operacion ficticia | Etiquetar demo y conectar por fases |
| Admin Devices | Dispositivos | `maximoNodes` seed | `device-service` | Estado falso | P0 real |
| Admin Events | Eventos | `eventStream` seed | `event-service` | Trazabilidad falsa | P0 real |
| Admin Services | Health | `serviceHealth` seed | Actuator/BFF health | Oculta caidas | P0 real |
| Admin ESP32 | Diagnostico | Nodo seed | `device-service` + bridge diagnostico | Heartbeat no durable | Esperar persistencia |
| Admin Pilots | Pilotos | `pilots` seed | Core | Gestion comercial ficticia | Conectar despues de Core |
| Admin Clients | Placeholder | Ninguna | Core | Modulo aparenta existir | Mantener como no disponible |
| Admin Audit | Array local | Componente | Servicio/auditoria aprobada | Evidencia falsa | Congelar |
| Admin Automations | Seed | `automations` | `automation-service` | Servicio no recibe eventos | Congelar |
| Admin AI Lab | Texto | Local | Learning/IA validado | Sobrepromesa | Congelar |
| Client Home | Metricas | Seed | Device/event/support APIs | Valor ficticio | Simplificar y conectar |
| Client Device | Estado | Seed | `device-service` con ownership | Puede mostrar nodo ajeno | Esperar identidad |
| Client Events | Eventos | Seed filtrado local | `event-service` filtrado en backend | Filtrado inseguro | No filtrar solo en frontend |
| Client Alerts | Alertas | Array local | Regla/servicio aprobado | Alertas inventadas | Etiquetar demo o congelar |
| Client Automations | Seed | `automations` | Automatizacion aprobada | Control ficticio | Retirar de Client P0 |
| Client Chat | Conversaciones | `ai-gateway` o localStorage | `ai-gateway` autenticado | Identidad insegura/fallback oculto | Conservar y endurecer |
| Client Support | Chat + contexto | API/local + seed | Chat/ticket + dispositivo real | Adjunta datos falsos | Conectar despues de identidad |
| Dashboard anterior | Datos Core o mock | `coreApi.ts` + `adminData.ts` | Core aprobado | Doble UI y doble owner | Congelar |
| Learning Lab anterior | Heuristico | `ai-gateway` | Learning canonico | Sugiere capacidad no real | Congelar |

### Regla de presentacion

Todo dato debe incluir internamente una procedencia:

```text
REAL_API | DEMO_SEED | SIMULATED | LOCAL_FALLBACK | UNAVAILABLE
```

Admin puede ver esta procedencia. Client no necesita ver codigos tecnicos, pero
si debe recibir mensajes honestos como "Datos de demostracion" o "No disponible
en este momento".

## 7. Riesgos UX

### 7.1 Criticos

1. **Parecer una maqueta.** Numeros, dispositivos y eventos cambian solo en
   codigo semilla.
2. **Admin y Client no estan realmente separados.** El selector permite cambiar
   de modo sin permisos.
3. **Acciones falsas.** Buscar, actualizar, probar nodo, soporte, exportar,
   configurar y reinicio futuro no tienen comportamiento verificable.
4. **Datos demo sin etiqueta.** El usuario puede creer que observa una operacion
   real.
5. **Lenguaje tecnico en Client Mode.** Se muestran IDs, firmware, dBm, tipos de
   evento y automatizaciones.

### 7.2 Altos

- Inicio cliente contiene demasiadas superficies: metricas, dispositivo,
  acciones, chat, eventos y alertas.
- El valor no se expresa mediante una unica respuesta clara de estado y accion.
- Chat aparece como experiencia central en mas de una ruta.
- Soporte presenta detalles tecnicos que el cliente no necesita.
- Error de chat puede mostrar mensaje tecnico crudo.
- Learning Engine puede parecer funcional sin estar desplegado.
- Recomendaciones pueden parecer basadas en datos reales.
- Automatizaciones pueden sugerir control disponible cuando no lo esta.

### 7.3 Medios

- Navegacion por hash limita guards, metadata y tratamiento de rutas invalidas.
- Etiquetas mezclan ingles y espanol.
- Estados `online`, `stale`, `processed` aparecen sin traduccion uniforme.
- La ruta tecnica visible ocupa atencion en Client Mode.
- Tablas dependen de scroll horizontal en movil.

## 8. Riesgos tecnicos frontend

### 8.1 APIs

- Las vistas activas de Admin no consumen APIs.
- `jarvisClient.ts` concentra demasiados dominios.
- `coreApi.ts` es una segunda capa HTTP con reglas diferentes.
- No existe cliente centralizado de errores.
- No hay timeout ni cancelacion general.
- No hay normalizacion de correlation ID.
- No se detecta `accepted: false` en HTTP 200.
- Los endpoints de Core para device/event no respetan boundaries aprobados.

### 8.2 Loading, error y empty

Existente:

- chat: loading inicial, sending y fallback;
- dashboard anterior: loading y error;
- eventos anterior: loading, error y empty.

Faltante en vistas activas:

- dashboard;
- dispositivos;
- eventos;
- health;
- pilotos;
- alertas;
- soporte;
- automatizaciones.

### 8.3 Seguridad

- No existe autenticacion real.
- `X-User-Id` viene del frontend.
- `VITE_DEV_USER_ID` determina identidad.
- `sendChatMessage` envia `userId: 1`.
- el frontend declara `role: OPERATOR`.
- el selector de modo simula autorizacion.
- el filtrado cliente de eventos se hace en memoria.

### 8.4 Manejo de formularios

- El frontend activo solo tiene formulario de chat.
- El dashboard anterior genera formularios desde metadata.
- La propiedad `required` se muestra con asterisco, pero `FieldControl` no la
  aplica al control HTML.
- No hay validacion por campo ni schema compartido.
- Los errores de guardado son un mensaje general.
- Los roles del dashboard anterior se seleccionan desde UI, no desde identidad.

### 8.5 Responsive

Existe CSS responsive para:

- 1220 px;
- 900 px;
- 640 px;
- sidebar mobile;
- grids de una columna;
- chat apilado;
- tablas con scroll.

Riesgos no validados:

- chat con altura minima de 580/640 px;
- panel de historial y contexto apilados;
- tablas con ancho minimo de 800 px;
- exceso de contenido en Client Home;
- acciones de ancho completo muy numerosas;
- accesibilidad y foco del drawer;
- comportamiento en dispositivos pequenos.

No se ejecutaron screenshots ni pruebas responsive en esta fase.

## 9. Prioridades frontend P0

El orden recomendado es:

1. **Confirmar estructura.**  
   Aprobar el arbol activo y congelar los shells anteriores.

2. **Separar Admin Mode y Client Mode.**  
   Definir navegacion, lenguaje y permisos; no depende de mover rutas.

3. **Identificar mocks.**  
   Inventariar cada export de `platformSeed.ts`, `adminData.ts` y arrays locales.

4. **Crear capa API clara.**  
   Un cliente HTTP, errores normalizados y adaptadores por dominio.

5. **Agregar loading/error/empty.**  
   Definir estados antes de reemplazar semillas.

6. **Conectar dispositivos reales.**  
   Usar `device-service` y heartbeat durable.

7. **Conectar eventos reales.**  
   Usar `event-service`, filtros y paginacion.

8. **Conectar pilotos y evidencias.**  
   Solo despues de integrar y validar Core.

9. **Conservar chat solo con persistencia real.**  
   La persistencia existe en codigo, pero debe validarse con build/runtime y
   reemplazar `X-User-Id` antes de considerarse productiva.

10. **Preparar demo local.**  
    Flujo reproducible, datos honestos y fallos visibles.

## 10. Que no implementar todavia

- rediseño visual masivo;
- animaciones avanzadas;
- app movil;
- segundo frontend;
- recomendaciones IA reales;
- Learning Engine visible como funcional sin despliegue;
- streaming de chat;
- WebSockets;
- paneles tecnicos para cliente final;
- automatizaciones visuales complejas;
- comandos fisicos;
- reinicio de dispositivo;
- OTA;
- MQTT productivo;
- nueva libreria global de estado sin necesidad;
- microfrontends;
- reemplazo de `jarvis-web`;
- eliminacion de componentes desconectados antes del baseline;
- cambios de rutas;
- integracion con endpoints device/event duplicados de Core.

La siguiente implementacion debe priorizar honestidad de estado, boundaries,
seguridad y conectividad real antes de mejorar apariencia.


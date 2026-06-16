# Cognitaria Systems / Maximo Core - Frontend Platform Architecture

Fecha: 2026-06-04

## Auditoria del frontend actual

Stack actual:

- Vite.
- React 18.
- TypeScript estricto.
- lucide-react para iconografia.
- Sin React Router ni libreria de estado global.
- Estilos globales en `src/styles/app.css`.

Estructura encontrada:

```text
frontend/jarvis-web/
  src/
    App.tsx
    main.tsx
    api/
      jarvisClient.ts
      coreApi.ts
    types/
      jarvis.ts
    components/
      ChatWindow.tsx
      Composer.tsx
      Esp32Panel.tsx
      LearningLab.tsx
      MaximoNodeEventsView.tsx
      MessageBubble.tsx
      RightDrawer.tsx
      Sidebar.tsx
      SystemStatus.tsx
      ToolsPanel.tsx
    admin/
      AdminDashboard.tsx
      adminData.ts
      types.ts
    styles/
      app.css
```

Observaciones:

- `components/` contiene la consola legacy de JARVIS: chat, estado de gateway, ESP32, tools y learning.
- `admin/` contenia un dashboard administrativo con modulos de clientes, entrevistas, cartas de intencion, pilotos, dispositivos, eventos, evidencias y aprendizajes.
- `api/jarvisClient.ts` es producto tecnico operativo: AI Gateway, ESP32 bridge, tools, eventos y learning.
- `api/coreApi.ts` ya apunta a Maximo Core y conserva endpoints de negocio, incluyendo modulos que no deben aparecer al cliente final.
- No habia separacion formal entre modo interno y modo cliente.
- No habia mapa de rutas ni layout de plataforma SaaS.

## Clasificacion de modulos

Producto principal:

- Maximo Node.
- Dispositivos.
- Estado de dispositivo.
- Eventos.
- Alertas.
- Automatizaciones simples.
- Chat con Cognitaria.
- Soporte.
- Health check.
- Diagnostico ESP32.
- Estado de servicios.
- Logs tecnicos.
- Pilotos activos.
- Clientes.
- Metricas de uso.
- Integraciones futuras.
- Laboratorio IA seguro.

Interno / Fondo Emprender / validacion empresarial:

- Cartas de intencion.
- Documentos Fondo Emprender.
- Evidencias empresariales.
- Validacion empresarial.
- Material corporativo de postulacion.

Decision:

- Estos modulos no se muestran en la navegacion principal de cliente.
- Se conservan en `docs/` y en la ruta interna oculta `/admin/internal-archive`.
- `src/admin/` queda como legado interno conservado, no como shell principal.

## Nueva arquitectura implementada

```text
src/
  App.tsx
  app/
    CognitariaApp.tsx
  layouts/
    AppShell.tsx
  modes/
    admin/
      AdminMode.tsx
    client/
      ClientMode.tsx
  modules/
    automations/
      AutomationList.tsx
    chat/
      CodexChat.tsx
      useChatSession.ts
    devices/
      DeviceDiagnostics.tsx
      DeviceTable.tsx
      MaximoNodeCard.tsx
    events/
      AlertsPanel.tsx
      EventMonitor.tsx
    integrations/
      ServiceHealthCards.tsx
    support/
      SupportPanel.tsx
  shared/
    components/
      AppButton.tsx
      MetricCard.tsx
      StatusBadge.tsx
      SurfaceCard.tsx
    hooks/
      usePlatformNavigation.ts
    services/
      platformSeed.ts
    types/
      platform.ts
  design-system/
    icons.tsx
    tokens.ts
  api/
    jarvisClient.ts
    coreApi.ts
  components/
    legacy JARVIS components
  admin/
    internal legacy admin dashboard
  styles/
    app.css
```

Responsabilidades:

- `src/app/CognitariaApp.tsx`: composicion principal de la plataforma.
- `src/layouts/AppShell.tsx`: shell, selector Admin/Cliente, sidebar y topbar.
- `src/modes/admin/AdminMode.tsx`: composicion de vistas internas.
- `src/modes/client/ClientMode.tsx`: composicion de vistas de cliente final.
- `src/modules/*`: modulos de producto reutilizables.
- `src/shared/components/*`: UI pura reutilizable.
- `src/shared/hooks/usePlatformNavigation.ts`: navegacion por hash, reemplazable por router futuro.
- `src/shared/services/platformSeed.ts`: datos semilla reemplazables por API.
- `src/shared/types/platform.ts`: contratos TypeScript compartibles con app movil.
- `src/design-system/*`: tokens e iconografia.
- `src/styles/app.css`: sistema visual de plataforma, responsive y preparado para componentes compartidos.

## Mapa de rutas

El proyecto sigue sin agregar dependencias de router. La navegacion usa hash routes para mantener bajo riesgo:

```text
#/admin/dashboard
#/admin/devices
#/admin/events
#/admin/services
#/admin/logs
#/admin/pilots
#/admin/clients
#/admin/usage
#/admin/device-config
#/admin/health
#/admin/esp32
#/admin/automations
#/admin/integrations
#/admin/ai-lab
#/admin/internal-archive

#/client/home
#/client/node
#/client/device-status
#/client/events
#/client/chat
#/client/automations
#/client/alerts
#/client/history
#/client/settings
#/client/support
```

## UX y navegacion

Admin Mode:

- Enfocado en operadores, desarrolladores y equipo interno.
- Sidebar denso con rutas tecnicas.
- Topbar con busqueda y accion de refresco.
- Vistas principales para dispositivos, eventos, servicios, ESP32 y automatizaciones.
- Archivo interno oculto para Fondo Emprender y evidencias empresariales.

Client Mode:

- Enfocado en claridad y confianza.
- Solo muestra Maximo Node, estado, eventos, chat, automatizaciones simples, alertas, historial, configuracion y soporte.
- No expone cartas de intencion, documentos de postulacion ni evidencia empresarial.

## Sistema visual

Regla 60/30/10:

- 60% base: `#f4f7fb`.
- 30% profundidad: `#101820`, `#17212b`, `#22303d`.
- 10% acento tecnologico: `#14b8a6`.

Colores de estado:

- Verde: salud y online.
- Ambar: atencion, stale o degradado.
- Rojo: critico u offline.
- Azul: informacion neutral.

Principios UI:

- Layout tipo developer tools.
- Cards con radio de 8px.
- Tablas densas y escaneables.
- Sidebar estable.
- Topbar sobria.
- Mobile responsive sin romper jerarquia.
- Sin landing page ni hero comercial.

## Componentes base implementados

- `CognitariaApp`.
- `AppShell`.
- `NavButton`.
- `MetricGrid`.
- `SurfaceCard`.
- `StatusBadge`.
- `AppButton`.
- `MaximoNodeCard`.
- `DeviceTable`.
- `DeviceDiagnostics`.
- `EventMonitor`.
- `CodexChat`.
- `AutomationList`.
- `ServiceHealthCards`.
- `SupportPanel`.

## Vistas implementadas

- Dashboard general Admin.
- Dispositivos / Prototipos Maximo Node.
- Eventos en tiempo real.
- Estado de servicios.
- Diagnostico ESP32.
- Automatizaciones.
- IA futura / modo laboratorio seguro.
- Archivo interno oculto.
- Inicio Cliente.
- Mi Maximo Node.
- Estado del dispositivo.
- Eventos recientes.
- Chat con Cognitaria.
- Alertas.
- Historial.
- Configuracion.
- Soporte.

## Migracion futura a app movil

Ruta recomendada:

1. Mantener `platform/types.ts` como contrato compartido.
2. Separar componentes presentacionales de datos remotos.
3. Crear una capa `services/` por dominio: devices, events, chat, automations, support.
4. Introducir React Router o Expo Router cuando existan deep links reales.
5. Extraer design tokens a `tokens.ts` o CSS variables compartibles.
6. Crear componentes cross-platform equivalentes: cards, badges, shell, lists, forms.
7. Para app movil, usar React Native/Expo y reutilizar tipos, servicios y reglas de negocio.
8. Mantener IA avanzada y proveedores externos fuera del cliente; todo debe pasar por backend.

## Proximos pasos tecnicos

- Conectar `platformData.ts` a `coreApi.ts` y `jarvisClient.ts` por vista.
- Agregar loading/error states por modulo.
- Agregar permisos reales por usuario.
- Persistir preferencia de modo Admin/Cliente.
- Incorporar router formal cuando haya autenticacion.
- Separar `src/components/legacy` para dejar explicito que JARVIS antiguo no es el shell principal.

# Frontend Review

Fecha: 2026-06-03

## Estructura

- React 18 + TypeScript + Vite.
- `AdminDashboard` concentra la consola administrativa.
- `adminData.ts` contiene mocks para modulos.
- `coreApi.ts` conecta endpoints reales con fallback mock.

## Fortalezas

- Build exitoso con `npm.cmd run build`.
- Vistas cubren clientes, entrevistas, cartas, pilotos, dispositivos, eventos, evidencias y aprendizajes.
- Estados de carga y error existen.
- Frontend no lee `.env` ni almacena claves.

## Debilidades

- `AdminDashboard.tsx` es demasiado grande.
- No hay router real ni rutas profundas.
- Formularios son genericos y aun tienen validacion limitada.
- Mapeo API esta muy acoplado a columnas de tabla.
- No hay pruebas frontend.

## UX

Adecuada para MVP interno. Todavia no es suficiente para multiempresa, auditoria o operacion recurrente:
- Faltan filtros persistentes.
- Faltan paginas de detalle.
- Faltan estados vacios y confirmaciones por flujo.
- Faltan mensajes por campo.

## Escalabilidad

Riesgos:
- Tablas sin paginacion real.
- Sin cache ni query management.
- Sin RBAC real desde backend.
- Sin separacion de dominios UI.

## Recomendaciones

1. Extraer `AdminTable`, `AdminForm`, `ModuleHeader`, `MetricsGrid`.
2. Introducir router cuando haya flujos de detalle.
3. Agregar validacion por campo.
4. Agregar pruebas de componentes criticos.
5. Integrar paginacion cuando backend la exponga.

# Cognitaria Design System V1

Fecha: 2026-06-04  
Producto: Cognitaria Platform / Maximo Core  
Objetivo visual: tecnologia, confianza, profesionalismo, simplicidad y escalabilidad

## 0. Principios

Inspiraciones de principio, no de copia:

- Codex: foco, claridad conversacional, superficies limpias.
- Notion: calma, estructura legible, baja friccion.
- Linear: precision, densidad elegante, jerarquia sobria.
- Stripe: confianza, pulido visual, claridad comercial.
- Vercel: contraste tecnico, minimalismo, sensacion de plataforma.

Principios Cognitaria:

1. La interfaz interpreta antes de mostrar datos.
2. El cliente ve claridad; Admin ve profundidad.
3. Un estado importante debe entenderse en menos de 3 segundos.
4. Una pantalla debe tener una accion primaria clara.
5. La tecnologia debe sentirse segura, no intimidante.
6. Las superficies deben ser sobrias, con acentos precisos.
7. Los detalles tecnicos viven en capas secundarias.

## 1. Paleta de colores 60 / 30 / 10

### Regla

- 60% base: fondos y superficies principales.
- 30% profundidad: sidebar, zonas tecnicas, contraste estructural.
- 10% acento: acciones, foco, estados positivos tecnologicos.

### Tokens principales

| Token | Color | Uso |
|---|---|---|
| `--base` | `#F4F7FB` | Fondo principal claro, Client Mode, areas de descanso visual. |
| `--base-2` | `#EAF1F7` | Fondo secundario, separacion de secciones. |
| `--surface` | `#FFFFFF` | Cards, paneles, inputs, modales. |
| `--surface-2` | `#F8FAFC` | Subcards, filas, estados pasivos. |
| `--depth` | `#0D151C` | Sidebar, areas admin, cabeceras tecnicas. |
| `--depth-2` | `#14212B` | Superficies elevadas oscuras. |
| `--depth-3` | `#22313D` | Gradientes sobrios y paneles tecnicos. |
| `--ink` | `#101827` | Texto principal. |
| `--muted` | `#617082` | Texto secundario. |
| `--line` | `#D7E1EA` | Bordes suaves. |
| `--accent` | `#14B8A6` | CTA, foco, estado activo. |
| `--accent-2` | `#38BDF8` | Acento de apoyo, brillo tecnico controlado. |

### Estados

| Estado | Color | Uso |
|---|---|---|
| Online / OK | `#15803D` | Confirmacion, conectado, exitoso. |
| Atencion | `#B45309` | Advertencia, stale, requiere revision. |
| Critico | `#B42318` | Offline, fallo, alerta importante. |
| Informativo | `#2563EB` | Info neutral, actividad, sistema. |

### Reglas de color

- No usar el acento en exceso; debe guiar, no decorar.
- No usar rojo sin explicacion accionable.
- Admin puede usar mas profundidad oscura.
- Cliente debe usar mas base clara y estados humanos.
- Evitar paletas monotono azules o verdes; el acento debe ser puntual.

## 2. Tipografia

### Familia

Usar stack de sistema:

```css
font-family:
  Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI",
  sans-serif;
```

Razon:

- Moderna.
- Legible.
- Compatible con web y futura app.
- No depende de carga externa.

### Escala

| Uso | Tamano | Peso | Line-height |
|---|---:|---:|---:|
| Page title | 20-24px | 700-800 | 1.15 |
| Section headline | 18-20px | 700 | 1.25 |
| Card title | 15-16px | 700 | 1.25 |
| Body | 14px | 400-500 | 1.5 |
| Small / metadata | 12px | 500-700 | 1.35 |
| Badge | 12px | 800-900 | 1 |

### Reglas

- No usar tracking negativo.
- No escalar texto con viewport width.
- Mantener texto tecnico en tamanos pequenos solo si no es informacion principal.
- Cliente: frases cortas y humanas.
- Admin: admitir mas densidad, pero no sacrificar legibilidad.

## 3. Espaciados

### Escala base

| Token | Valor | Uso |
|---|---:|---|
| `space-1` | 4px | Separacion minima, icono-texto pequeno. |
| `space-2` | 8px | Gap interno de controles. |
| `space-3` | 12px | Padding compacto. |
| `space-4` | 16px | Padding de cards. |
| `space-5` | 20px | Separacion entre grupos. |
| `space-6` | 24px | Padding de pagina. |
| `space-8` | 32px | Separacion de secciones grandes. |

### Reglas

- Cards: padding 14-16px.
- Page gutters desktop: 22-24px.
- Page gutters mobile: 12px.
- Gaps entre cards: 12-16px.
- Sidebar: 16px.
- Controles tactiles: minimo 36px, ideal 40-44px.

## 4. Cards

### Card base

```css
background: #ffffff;
border: 1px solid #d7e1ea;
border-radius: 8px;
box-shadow: 0 1px 0 rgba(15, 23, 42, 0.04);
padding: 14px;
```

### Tipos

| Tipo | Uso |
|---|---|
| Surface card | Panel estandar de contenido. |
| Metric card | KPI con valor, detalle y tono. |
| Device card | Estado del Maximo Node. |
| Chat card | Conversacion y contexto. |
| Alert card | Problema + accion recomendada. |
| Diagnostic card | Admin, datos tecnicos. |

### Reglas

- Radio maximo 8px para mantener lenguaje enterprise.
- No poner cards dentro de cards salvo subpaneles funcionales.
- Cada card debe tener titulo claro y una sola responsabilidad.
- En Cliente, una card debe responder una pregunta.
- En Admin, una card puede contener mayor densidad si conserva jerarquia.

## 5. Inputs

### Input base

```css
min-height: 40px;
border-radius: 8px;
border: 1px solid #d7e1ea;
background: #f8fafc;
padding: 0 12px;
```

### Estados

| Estado | Tratamiento |
|---|---|
| Default | Borde suave, fondo claro. |
| Focus | Borde acento + sombra sutil. |
| Error | Borde rojo + mensaje humano. |
| Disabled | Opacidad reducida, cursor no permitido. |
| Loading | Icono spinner o texto "Procesando". |

### Reglas

- Labels siempre visibles en formularios largos.
- Placeholder no reemplaza label.
- Mensajes de error deben decir como resolver.
- Cliente no debe llenar formularios tecnicos.

## 6. Chat

### Objetivo

El chat debe sentirse como acompanamiento inteligente, no como consola ni promesa de autonomia.

### Estructura

1. Context bar:
   - Estado del dispositivo.
   - Nombre del dispositivo.
   - Ultima conexion o senal simple.

2. Thread:
   - Bloques legibles.
   - Mensajes del usuario alineados a la derecha.
   - Mensajes Cognitaria alineados a la izquierda.

3. Quick actions:
   - "Revisar estado".
   - "Explicar alerta".
   - "Contactar soporte".

4. Composer:
   - Input inferior.
   - Boton enviar.

### Reglas

- Maximo 3 acciones rapidas visibles.
- No mencionar proveedor IA, modelo, tokens o backend en Cliente.
- Aclarar limite: no ejecuta cambios fisicos sin validacion.
- Respuestas cortas, accionables y tranquilas.
- Si hay error, traducirlo a lenguaje humano.

### Copy base

```text
Puedo ayudarte a entender el estado de tu dispositivo y contactar soporte.
No ejecuto cambios fisicos sin validacion de Cognitaria.
```

## 7. Sidebar

### Admin

Puede ser densa y tecnica.

Recomendado:

- Dashboard.
- Dispositivos.
- Eventos.
- Servicios.
- Diagnostico.
- Pilotos.
- Clientes.
- Automatizaciones.
- Auditoria.
- Integraciones.
- Laboratorio IA.
- Archivo interno oculto.

### Cliente

Debe ser simple.

Recomendado:

- Inicio.
- Mi dispositivo.
- Historial.
- Soporte.

### Reglas

- Mantener selector Admin/Cliente solo para usuarios internos o demos.
- Cliente real no deberia ver posibilidad de cambiar a Admin.
- Sidebar mobile debe colapsar.
- Icono + texto, no solo iconos.
- Item activo con acento izquierdo o fondo suave.

## 8. Navegacion

### Principios

- Organizar por tarea, no por entidad tecnica.
- En Cliente, reducir decisiones.
- En Admin, permitir profundidad progresiva.

### Cliente: mapa mental

| Pregunta del usuario | Destino |
|---|---|
| Esta funcionando? | Inicio / Mi dispositivo |
| Que paso? | Historial |
| Necesito ayuda | Soporte |
| Que puedo hacer? | Acciones en Inicio |

### Admin: mapa mental

| Pregunta del equipo | Destino |
|---|---|
| Que esta fallando? | Dashboard / Servicios |
| Que dispositivo revisar? | Dispositivos |
| Que paso? | Eventos / Logs |
| Que cliente esta afectado? | Clientes / Pilotos |
| Que accion se ejecuto? | Auditoria |

## 9. Estados online/offline

### Cliente

Usar lenguaje humano:

| Estado tecnico | Cliente |
|---|---|
| online | Conectado |
| stale | Sin reporte reciente |
| offline | Sin conexion |
| simulated | Modo demo |

### Admin

Puede mostrar:

- `online`.
- `stale`.
- `offline`.
- `simulated`.
- heartbeat age.
- RSSI.
- firmware.
- traceId.

### Patron visual

```text
[Badge] Conectado
Ultima revision: hace 42 segundos
Todo funciona correctamente.
```

### Reglas

- Estado debe incluir interpretacion.
- No mostrar solo un color.
- No usar rojo sin siguiente accion.
- Si es simulado, decirlo explicitamente.

## 10. Alertas

### Anatomia

1. Titulo humano.
2. Severidad.
3. Explicacion breve.
4. Accion recomendada.
5. Estado de seguimiento.

Ejemplo:

```text
Senal inestable detectada
Tu dispositivo sigue conectado, pero puede tardar en enviar datos.

Accion recomendada: revisa que este cerca del WiFi o contacta soporte.
```

### Niveles

| Nivel | Color | Copy |
|---|---|---|
| Info | Azul | Actividad normal o actualizacion. |
| Atencion | Ambar | Requiere revision, no critico. |
| Critica | Rojo | Requiere accion inmediata o soporte. |
| Exito | Verde | Prueba completada, conectado. |

### Reglas

- Alertas cliente deben ser pocas.
- Agrupar alertas repetidas.
- Mostrar accion recomendada.
- Admin puede ver detalle tecnico y payload resumido.
- Cliente ve consecuencia, no stack trace.

## Accesibilidad

### Contraste

- Texto principal debe cumplir WCAG AA.
- Texto muted no debe usarse para informacion critica.
- Badges deben combinar color + texto.

### Navegacion

- Todos los botones con labels claros.
- Estados activos visibles sin depender solo de color.
- Targets tactiles minimo 36px, ideal 44px en mobile.

### Lectura

- No usar parrafos largos en cards.
- Evitar all caps salvo badges muy cortos.
- Mensajes de error accionables.

### Movimiento

- Evitar animaciones innecesarias.
- Spinners solo cuando hay espera real.

## Responsive

### Desktop

- Sidebar fija.
- Contenido en grids de 2-4 columnas.
- Chat con ancho maximo legible.

### Tablet

- Sidebar colapsable.
- Grids de 1-2 columnas.
- Cards de dispositivo y chat priorizadas.

### Mobile

- Navegacion colapsada.
- Una columna.
- Acciones full width.
- Chat composer fijo o al final de la vista.
- Ocultar detalles tecnicos por defecto.

## Componentes V1

Componentes existentes o recomendados:

- `AppShell`.
- `ModeSelector`.
- `SurfaceCard`.
- `MetricCard`.
- `StatusBadge`.
- `AppButton`.
- `MaximoNodeCard`.
- `DeviceDiagnostics`.
- `DeviceTable`.
- `EventMonitor`.
- `AlertsPanel`.
- `CodexChat`.
- `AutomationList`.
- `ServiceHealthCards`.
- `SupportPanel`.

## Anti-patrones

Evitar:

- Dashboard cliente con demasiadas metricas.
- Mostrar datos crudos en primer nivel.
- Mezclar lenguaje Admin con Cliente.
- Usar acento en todos los elementos.
- Redondeos excesivos tipo consumer app.
- Gradientes decorativos sin funcion.
- Cards anidadas sin necesidad.
- Iconos sin texto.
- Estados que dependen solo de color.
- Chat que prometa control autonomo.

## Implementacion recomendada

### CSS tokens

Mantener tokens en:

```text
src/design-system/tokens.ts
src/styles/app.css
```

### Iconografia

Mantener registro en:

```text
src/design-system/icons.tsx
```

### Componentes base

Mantener UI pura en:

```text
src/shared/components
```

### Modulos de producto

Mantener composicion de dominio en:

```text
src/modules
```

## Criterio de exito visual

El sistema visual funciona si:

- Un cliente entiende su estado sin leer documentacion.
- Un admin identifica fallos sin abrir herramientas externas.
- La plataforma se siente premium pero no decorativa.
- Los estados son claros, accionables y accesibles.
- La UI escala sin perder consistencia.

Frase objetivo:

> Cognitaria se siente como una plataforma tranquila, inteligente y profesional para operar un dispositivo fisico sin exponer complejidad innecesaria.

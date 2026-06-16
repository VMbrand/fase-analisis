# Client Mode Architecture V2

Fecha: 2026-06-04  
Producto: Cognitaria Platform / Maximo Core  
Objetivo: que un usuario cliente domine la plataforma en menos de 5 minutos

## 1. Decision principal

Client Mode debe tener maximo 4 modulos.

Arquitectura recomendada:

1. Inicio.
2. Mi Dispositivo.
3. Actividad.
4. Soporte.

Cambio respecto a modulos base:

| Modulo base | Decision | Nombre final |
|---|---|---|
| Inicio | Mantener | Inicio |
| Mi Dispositivo + Asistente | Mantener, pero el asistente queda como bloque contextual, no como modulo separado | Mi Dispositivo |
| Historial + Chat | Fusionar parcialmente: historial/eventos/alertas van a Actividad; chat completo va a Soporte | Actividad |
| Soporte | Mantener y fortalecer con chat principal | Soporte |

Razonamiento:

- "Historial + Chat" mezcla dos intenciones cognitivas distintas: revisar que paso vs pedir ayuda.
- "Mi Dispositivo + Asistente" funciona si el asistente es contextual y no compite con soporte.
- "Eventos" debe renombrarse a "Actividad" para lenguaje cliente.
- "Soporte" debe ser el lugar natural del chat completo.

## 2. Arquitectura final

```text
Client Mode
  1. Inicio
     - Estado principal
     - Accion recomendada
     - Alerta principal
     - Actividad resumida
     - Entrada a soporte

  2. Mi Dispositivo
     - Estado del dispositivo
     - Prueba segura
     - Ultima conexion
     - Senal simplificada
     - Version
     - Asistente contextual compacto
     - Detalles tecnicos colapsados

  3. Actividad
     - Historial simple
     - Eventos recientes
     - Alertas
     - Pruebas realizadas
     - Conversaciones relevantes

  4. Soporte
     - Chat principal
     - Solicitar ayuda
     - Datos del dispositivo adjuntos
     - Recomendaciones
```

## 3. Evaluacion de modulos base

### 1. Inicio

Decision: mantener.

Debe ser el centro de orientacion y valor inmediato.

Pregunta que responde:

> Esta todo bien y que puedo hacer ahora?

Debe contener:

- Estado: Conectado / Requiere atencion / Sin conexion.
- Ultima revision.
- Una accion primaria: Probar dispositivo.
- Una accion secundaria: Contactar soporte.
- Alerta principal, si existe.
- Ultimas 3 actividades.

No debe contener:

- Datos tecnicos crudos.
- Muchas metricas.
- Automatizaciones.
- Configuracion.

### 2. Mi Dispositivo + Asistente

Decision: mantener, renombrar a "Mi Dispositivo".

El asistente no debe ser parte del nombre del modulo. Debe aparecer como ayuda contextual dentro de la pantalla.

Pregunta que responde:

> Como esta mi dispositivo y puedo revisarlo?

Debe contener:

- Nombre del dispositivo.
- Estado humano.
- Ultima conexion.
- Senal: Buena / Media / Baja.
- Version.
- Boton Probar dispositivo.
- Boton Contactar soporte.
- Detalles tecnicos colapsados.
- Asistente compacto con preguntas sugeridas.

No debe contener:

- Chat largo como foco principal.
- Logs.
- Payloads.
- Reinicio real.

### 3. Historial + Chat

Decision: dividir.

Historial pasa a "Actividad".  
Chat pasa a "Soporte".

Razon:

- Historial es consulta retrospectiva.
- Chat es ayuda/accion conversacional.
- Juntos crean ambiguedad: "vengo a revisar eventos o a hablar con alguien?"

### 4. Soporte

Decision: mantener.

Debe ser el lugar principal para resolver problemas.

Pregunta que responde:

> Como recibo ayuda?

Debe contener:

- Chat principal.
- Crear solicitud de soporte.
- Estado del dispositivo adjunto.
- Ultimos eventos relevantes.
- Mensaje de alcance: no ejecuta cambios fisicos sin validacion.

No debe contener:

- Configuracion avanzada.
- Debug tecnico.
- Promesas de autonomia.

## 4. Flujo de navegacion

### Flujo primario feliz

```text
Inicio
  -> ve "Conectado"
  -> clic "Probar dispositivo"
  -> prueba exitosa
  -> actividad queda registrada
```

Resultado esperado:

> El usuario confirma valor en menos de 60 segundos.

### Flujo con alerta

```text
Inicio
  -> ve "Requiere atencion"
  -> lee alerta resumida
  -> clic "Ver actividad"
  -> entiende que paso
  -> clic "Contactar soporte"
```

Resultado esperado:

> El usuario no entra en panico; sabe que hacer.

### Flujo de consulta

```text
Mi Dispositivo
  -> ve estado y ultima conexion
  -> abre asistente contextual
  -> pregunta "esta funcionando?"
  -> recibe respuesta breve
```

### Flujo de soporte

```text
Soporte
  -> abre chat
  -> contexto del dispositivo ya esta adjunto
  -> describe problema
  -> se crea solicitud o respuesta guiada
```

## 5. Wireframe conceptual

### Navegacion

```text
┌──────────────────────────────┐
│ Cognitaria                   │
│ Cliente                      │
├──────────────────────────────┤
│ Inicio                       │
│ Mi Dispositivo               │
│ Actividad                    │
│ Soporte                      │
└──────────────────────────────┘
```

### Inicio

```text
┌─────────────────────────────────────────────────────────┐
│ Tu dispositivo esta conectado                           │
│ Ultima revision: hace 42 segundos                       │
│ Todo funciona correctamente.                            │
│                                                         │
│ [Probar dispositivo] [Contactar soporte]                │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────┐ ┌─────────────────────────┐
│ Alerta principal            │ │ Actividad reciente       │
│ Sin alertas criticas        │ │ - Revision completada    │
│                             │ │ - Mensaje recibido       │
└─────────────────────────────┘ └─────────────────────────┘
```

### Mi Dispositivo

```text
┌─────────────────────────────────────────────────────────┐
│ Maximo Node A1                                          │
│ Estado: Conectado                                      │
│ Ultima conexion: hace 42 segundos                      │
│ Senal: Buena                                           │
│ Version: 0.3.0                                         │
│                                                         │
│ [Probar dispositivo] [Contactar soporte]                │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────┐ ┌─────────────────────────┐
│ Asistente rapido            │ │ Detalles tecnicos        │
│ "Que significa esto?"       │ │ colapsados               │
└─────────────────────────────┘ └─────────────────────────┘
```

### Actividad

```text
┌─────────────────────────────────────────────────────────┐
│ Actividad                                               │
│ [Hoy] [Semana] [Todo]                                   │
├─────────────────────────────────────────────────────────┤
│ 09:42 Revision completada                               │
│ 09:38 Mensaje recibido                                  │
│ 08:17 Senal tardia detectada                            │
│ 07:54 Prueba completada                                 │
└─────────────────────────────────────────────────────────┘
```

### Soporte

```text
┌─────────────────────────────────────────────────────────┐
│ Soporte Cognitaria                                      │
│ Tu dispositivo: Conectado                               │
│ Contexto adjunto automaticamente                        │
├─────────────────────────────────────────────────────────┤
│ Cognitaria: Como puedo ayudarte?                        │
│ Usuario: Tengo una duda sobre una alerta                │
│                                                         │
│ [ Escribe tu mensaje...                         Enviar ]│
└─────────────────────────────────────────────────────────┘
```

## 6. Estructura de datos

### ClientOverview

```ts
interface ClientOverview {
  accountName: string;
  device: DeviceSummary;
  primaryAlert: ClientAlert | null;
  recentActivity: ActivityItem[];
  recommendedAction: RecommendedAction;
}
```

### DeviceSummary

```ts
interface DeviceSummary {
  deviceId: string;
  displayName: string;
  status: "connected" | "attention" | "offline" | "demo";
  statusText: string;
  lastSeenAt: string;
  signalLabel: "good" | "medium" | "low" | "unknown";
  firmwareVersion: string;
  eventCount24h: number;
}
```

### ActivityItem

```ts
interface ActivityItem {
  id: string;
  type: "event" | "alert" | "test" | "support" | "message";
  title: string;
  description: string;
  occurredAt: string;
  severity: "info" | "attention" | "critical" | "success";
  status: "open" | "resolved" | "processed";
}
```

### ClientAlert

```ts
interface ClientAlert {
  id: string;
  title: string;
  message: string;
  severity: "attention" | "critical";
  recommendedAction: string;
  status: "open" | "resolved";
}
```

### SupportConversation

```ts
interface SupportConversation {
  id: string;
  deviceId: string;
  messages: SupportMessage[];
  contextAttached: boolean;
}

interface SupportMessage {
  id: string;
  author: "client" | "cognitaria";
  text: string;
  createdAt: string;
}
```

## 7. Llamadas API

### Inicio

```text
GET /api/v1/client/overview
POST /api/v1/client/devices/me/test
```

Consume:

- Estado del dispositivo.
- Alerta principal.
- Actividad reciente.
- Accion recomendada.

### Mi Dispositivo

```text
GET /api/v1/client/devices/me
GET /api/v1/client/devices/me/health
POST /api/v1/client/devices/me/test
```

Consume:

- Datos visibles del dispositivo.
- Health simplificado.
- Resultado de prueba segura.

### Actividad

```text
GET /api/v1/client/activity?range=today
GET /api/v1/client/activity?range=week
```

Consume:

- Eventos filtrados.
- Alertas.
- Pruebas.
- Mensajes relevantes.

### Soporte

```text
GET /api/v1/client/support/context
GET /api/v1/client/support/conversation
POST /api/v1/client/support/message
POST /api/v1/client/support/tickets
```

Consume:

- Contexto del dispositivo.
- Conversacion.
- Solicitudes.

### Chat opcional por AI Gateway

En MVP puede usar:

```text
POST /api/v1/ai/chat
```

Pero el frontend debe presentarlo como soporte asistido, no como autonomia.

## 8. Permisos

### Cliente

Puede:

- Ver su cuenta.
- Ver dispositivos asignados a su cuenta.
- Ver actividad filtrada por su cuenta.
- Ejecutar prueba segura.
- Crear mensajes o tickets de soporte.
- Editar preferencias basicas cuando exista V2.

No puede:

- Ver otros clientes.
- Ver logs tecnicos.
- Ver payloads completos.
- Ver rutas admin.
- Ejecutar comandos fisicos directos.
- Reiniciar hardware real.
- Aprobar automatizaciones.
- Configurar integraciones.
- Ver documentos internos.

### Modelo de permiso

```ts
type ClientPermission =
  | "client:view_overview"
  | "client:view_device"
  | "client:test_device"
  | "client:view_activity"
  | "client:create_support_request"
  | "client:send_support_message"
  | "client:update_preferences";
```

## 9. Comportamiento responsive

### Desktop

- Sidebar visible con 4 modulos.
- Inicio en 2 columnas despues del bloque principal.
- Soporte con chat central ancho y panel contextual lateral.
- Mi Dispositivo con card principal + detalles secundarios.

### Tablet

- Sidebar colapsable.
- Cards en 1-2 columnas.
- Acciones principales visibles arriba.
- Chat mantiene contexto del dispositivo sobre el thread.

### Mobile

- Navegacion inferior o drawer simple.
- 4 modulos maximo.
- Una columna.
- Estado del dispositivo primero.
- Botones full width.
- Chat ocupa pantalla completa.
- Detalles tecnicos colapsados.
- Actividad con filtros simples.

## 10. Dominio en menos de 5 minutos

El usuario debe aprender:

| Minuto | Aprendizaje |
|---|---|
| 0:00 - 0:10 | Se si mi dispositivo esta conectado. |
| 0:10 - 0:30 | Se que puedo probarlo. |
| 0:30 - 1:00 | Se donde ver que paso. |
| 1:00 - 2:00 | Se donde pedir ayuda. |
| 2:00 - 5:00 | Se que no necesito entender detalles tecnicos para usar la plataforma. |

## 11. Que debe cambiar en la UI actual

### Cambios P0

- Reducir `clientNavigation` a 4 items.
- Renombrar:
  - "Mi Maximo Node" -> "Mi Dispositivo".
  - "Eventos" / "Historial" -> "Actividad".
  - "Chat" integrado en "Soporte".
- Ocultar "Automatizaciones" en Client Mode MVP.
- Ocultar "Configuracion" como item principal.
- Cambiar "Probar nodo" por "Probar dispositivo".

### Cambios P1

- Agregar detalles tecnicos colapsados.
- Agregar estado humano: Conectado / Requiere atencion / Sin conexion.
- Agregar microcopy de seguridad en prueba.
- Adjuntar contexto del dispositivo en Soporte.

## 12. Criterio de exito

Un usuario domina Client Mode en menos de 5 minutos si puede:

- Saber si su dispositivo esta conectado.
- Probarlo sin miedo.
- Ver que paso recientemente.
- Pedir ayuda.
- Entender que Cognitaria monitorea y acompana.

La plataforma falla si el usuario siente que esta administrando un sistema tecnico.

## 13. Recomendacion final

La arquitectura definitiva de Client Mode debe ser:

```text
Inicio
Mi Dispositivo
Actividad
Soporte
```

Esta estructura es suficiente para el MVP, escala hacia V2 y mantiene la promesa principal:

> Un cliente no tecnico puede entender y controlar lo esencial sin capacitacion.

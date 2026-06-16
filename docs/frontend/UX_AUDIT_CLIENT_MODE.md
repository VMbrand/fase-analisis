# UX Audit - Cognitaria Platform Client Mode

Fecha: 2026-06-04  
Modo evaluado: Client Mode  
Perfil evaluado: usuario cliente no tecnico, sin capacitacion previa

## Veredicto ejecutivo

Un usuario no tecnico puede entender la intencion general de Cognitaria Platform, pero todavia no usaria toda la plataforma sin friccion. La experiencia transmite modernidad y control, pero la arquitectura de informacion actual mezcla demasiadas rutas de cliente, terminos tecnicos y estados que requieren interpretacion.

La direccion correcta es reducir Client Mode a cuatro espacios mentales:

1. Inicio.
2. Mi Dispositivo + Asistente.
3. Historial + Chat.
4. Soporte.

El cliente no deberia tener que decidir entre "Mi Maximo Node", "Estado", "Eventos", "Chat", "Alertas", "Historial", "Configuracion", "Automatizaciones" y "Soporte" como si fueran modulos equivalentes. Para un usuario no tecnico, eso se siente como administrar un sistema, no como usar un servicio.

## Calificacion UX

| Dimension | Nota | Lectura |
|---|---:|---|
| Simplicidad | 6.5 / 10 | Visualmente ordenada, pero demasiadas opciones para cliente final. |
| Claridad | 7.0 / 10 | Se entiende que hay un dispositivo y soporte, pero hay terminos tecnicos. |
| Confianza | 8.0 / 10 | La estetica sobria, estados y soporte generan seguridad. |
| Modernidad | 8.5 / 10 | Se siente como SaaS actual, limpio y premium. |
| Facilidad de uso | 6.8 / 10 | Las acciones principales existen, pero no siempre estan jerarquizadas. |

Promedio: 7.36 / 10.

Conclusion: buena base visual; necesita simplificacion fuerte de arquitectura y lenguaje para ser usable sin capacitacion.

## 1. Que entiende un cliente en los primeros 10 segundos

El cliente entiende:

- Esta en una plataforma profesional de Cognitaria.
- Tiene algo llamado Maximo Node asociado a su cuenta.
- El dispositivo puede estar online o requerir atencion.
- Hay eventos, alertas y un chat.
- Existe soporte.

Lo que percibe emocionalmente:

- La plataforma se ve seria.
- Parece tecnologica y confiable.
- Cognitaria esta monitoreando algo fisico.

Riesgo en los primeros 10 segundos:

- "Maximo Node" puede sonar a producto tecnico si no se acompana de una frase simple.
- "Eventos", "Automatizaciones" y "Firmware" pueden sentirse como terminos de equipo tecnico.
- El usuario puede pensar que debe aprender a administrar un dispositivo.

Mensaje que deberia quedar claro inmediatamente:

> Tu dispositivo Cognitaria esta conectado. Desde aqui puedes revisar su estado, hacer una prueba, ver actividad reciente y pedir ayuda.

## 2. Que entiende en los primeros 60 segundos

El cliente entiende:

- Hay un estado general del dispositivo.
- Puede probar el nodo.
- Puede ver actividad reciente.
- Puede abrir un chat.
- Puede ver alertas.
- Puede solicitar soporte.

Tambien empieza a inferir:

- Cognitaria usa el dispositivo para capturar o enviar senales/eventos.
- El chat probablemente puede ayudarle a interpretar alertas.
- El historial sirve para revisar actividad pasada.

Pero a los 60 segundos aparecen dudas:

- Cual es la diferencia entre "Eventos", "Historial" y "Alertas".
- Cual es la diferencia entre "Mi Maximo Node" y "Estado".
- Si "Chat" es soporte humano, asistente automatico o IA.
- Si "Automatizaciones" son configuraciones que el cliente debe manejar.
- Si puede romper algo al tocar "Probar nodo" o futuras acciones.

## 3. Que no entiende

### Terminos tecnicos

- Firmware.
- WiFi en dBm.
- Eventos enviados.
- Heartbeat.
- Health check.
- Automatizaciones.
- Maximo Node, si no se explica como "tu dispositivo Cognitaria".

### Diferencias entre secciones

- "Estado" vs "Mi Maximo Node".
- "Eventos" vs "Historial".
- "Alertas" vs "Eventos recientes".
- "Chat" vs "Soporte".

### Alcance del chat

El usuario no sabe si el chat:

- Solo responde preguntas.
- Abre tickets.
- Controla el dispositivo.
- Usa IA.
- Tiene soporte humano.
- Puede ejecutar acciones.

Debe aclararse que el chat ayuda a entender y solicitar soporte, pero no controla el dispositivo de forma autonoma.

## 4. Que lo confunde

### 1. Demasiadas rutas en Client Mode

La navegacion actual tiene demasiadas entradas para cliente final:

- Inicio.
- Mi Maximo Node.
- Estado.
- Eventos.
- Chat.
- Automatizaciones.
- Alertas.
- Historial.
- Configuracion.
- Soporte.

Para usuarios no tecnicos, esto aumenta carga cognitiva y crea decision fatigue. El cliente no quiere operar un panel; quiere saber si todo esta bien y que hacer si no lo esta.

### 2. Modulos con jerarquia similar

"Alertas", "Eventos" e "Historial" aparecen como areas separadas, pero para el usuario son variaciones de "que paso". Deberian integrarse bajo una narrativa de actividad.

### 3. Lenguaje de diagnostico

Terminos como firmware, WiFi dBm, eventos enviados y health check son utiles, pero deben estar en detalle secundario. En primer nivel deben aparecer etiquetas humanas:

- Conectado.
- Ultima conexion.
- Senal buena/media/baja.
- Version del dispositivo.
- Actividad reciente.

### 4. Automatizaciones visibles demasiado pronto

Para un MVP cliente, "Automatizaciones" puede generar ansiedad:

- Que automatiza?
- Puede cambiar el comportamiento del dispositivo?
- Tengo que configurarlo?
- Puede hacer algo sin mi permiso?

Deberia aparecer solo cuando haya reglas simples, aprobadas y explicadas en lenguaje natural.

## 5. Que eliminaria

No necesariamente eliminar del sistema, sino de la navegacion principal del cliente:

| Elemento | Decision |
|---|---|
| Automatizaciones | Ocultar en MVP o mover dentro de "Mi Dispositivo" como "Reglas activas" cuando exista valor real. |
| Estado separado | Fusionar con "Mi Dispositivo". |
| Eventos separado | Fusionar con "Historial" o "Actividad". |
| Alertas separado | Mostrar como bloque destacado en Inicio y dentro de Historial. |
| Configuracion | Mover a menu de cuenta o soporte; no en sidebar principal. |
| Firmware visible en primera capa | Mover a "Detalles tecnicos" colapsado. |
| WiFi dBm visible en primera capa | Traducir a "Senal buena/media/baja"; dBm solo en detalle. |

No eliminar:

- Soporte.
- Chat.
- Estado del dispositivo.
- Prueba del nodo.
- Alertas importantes.

## 6. Que simplificaria

### Navegacion recomendada

Reducir Client Mode a:

1. Inicio.
2. Mi Dispositivo.
3. Historial.
4. Soporte.

Y dentro de cada modulo:

#### Inicio

- Estado principal: "Tu dispositivo esta conectado".
- Una alerta si existe.
- Boton primario: "Probar dispositivo".
- Boton secundario: "Hablar con soporte".
- Actividad reciente resumida.

#### Mi Dispositivo

- Nombre del dispositivo.
- Estado: Conectado / Requiere atencion / Sin conexion.
- Ultima conexion.
- Senal: Buena / Media / Baja.
- Version.
- Boton "Probar dispositivo".
- Detalles tecnicos colapsados.

#### Historial

- Eventos recientes.
- Alertas.
- Pruebas realizadas.
- Conversaciones relevantes.
- Filtros simples: Hoy / Semana / Todo.

#### Soporte

- Chat central.
- Crear solicitud.
- Datos del dispositivo adjuntos automaticamente.
- Preguntas frecuentes.

### Lenguaje recomendado

| Actual | Recomendado cliente |
|---|---|
| Maximo Node | Tu dispositivo Cognitaria, con Maximo Node como subtitulo |
| Eventos | Actividad |
| Health check | Revision del dispositivo |
| Firmware | Version |
| RSSI / dBm | Senal |
| Automatizaciones | Reglas activas |
| Probar nodo | Probar dispositivo |
| Stale | Sin reporte reciente |

## 7. Que moveria

### Mover a segundo nivel

- Firmware.
- WiFi dBm.
- Event count.
- Identificador `esp32_01`.
- Automatizaciones.
- Configuracion.

### Mover a Inicio

- Estado del dispositivo.
- Alerta mas importante.
- Ultima conexion.
- Boton "Probar dispositivo".
- Entrada al chat/soporte.

### Mover a Soporte

- Chat completo.
- Solicitar ayuda.
- Datos utiles del dispositivo.
- Explicacion de alertas.

### Mover a Historial

- Eventos recientes.
- Alertas pasadas.
- Pruebas realizadas.
- Cambios de estado.

## 8. Que deberia estar mas visible

### 1. Estado humano del dispositivo

Debe ser el elemento mas visible:

> Conectado  
> Ultima conexion: hace 42 segundos  
> Todo funciona correctamente

No:

> online / heartbeat / firmware / -48 dBm

### 2. Proxima accion

El usuario debe saber que hacer:

- "Probar dispositivo".
- "Ver actividad".
- "Hablar con soporte".

### 3. Alertas accionables

Una alerta debe responder:

- Que pasa?
- Es grave?
- Que debo hacer?
- Cognitaria ya lo sabe?

Ejemplo:

> Senal inestable detectada. Tu dispositivo sigue conectado, pero puede tardar en enviar datos. Si vuelve a pasar, contacta soporte.

### 4. Alcance del chat

El chat debe decir claramente:

> Puedo ayudarte a entender el estado de tu dispositivo y contactar soporte. No ejecuto cambios fisicos sin validacion de Cognitaria.

## Analisis por criterio

## Navegacion

Fortalezas:

- Existe separacion Admin/Cliente.
- La navegacion usa iconos consistentes.
- Las secciones cubren necesidades reales.

Debilidades:

- Hay demasiadas opciones para cliente final.
- Varias secciones se solapan.
- La jerarquia no diferencia tareas frecuentes de detalles secundarios.

Recomendacion:

- Sidebar cliente con 4 items.
- Acciones frecuentes dentro de Inicio.
- Configuracion en topbar/account menu, no sidebar.

## Arquitectura de informacion

Fortalezas:

- Los dominios correctos existen: dispositivo, eventos, chat, soporte.
- No se exponen modulos de Fondo Emprender al cliente.

Debilidades:

- El sistema esta organizado mas por entidad tecnica que por tarea del usuario.
- Cliente ve conceptos que pertenecen al modelo operativo interno.

Recomendacion:

Organizar por preguntas del cliente:

- Esta funcionando?
- Que paso?
- Que puedo hacer?
- Como pido ayuda?

## Nomenclatura

Problemas principales:

- "Maximo Node" necesita contexto.
- "Eventos" es tecnico.
- "Automatizaciones" puede generar temor.
- "Health check" no es lenguaje cliente.

Recomendacion:

Usar nombres orientados a tarea:

- Mi dispositivo.
- Actividad.
- Ayuda.
- Preferencias.

## Iconografia

Fortalezas:

- Iconos lucide son limpios y modernos.
- CPU, chat, soporte y alerta son reconocibles.

Riesgos:

- CPU para cliente puede sentirse demasiado tecnico.
- RadioTower/eventos refuerza sensacion de panel tecnico.

Recomendacion:

- Usar iconos mas humanos en cliente: Home, Device/Hub, Clock/History, Message/Help.
- Reservar CPU, terminal, radio tower y shield para Admin.

## Flujo de usuario

Flujo esperado para cliente:

1. Entra.
2. Ve si todo esta bien.
3. Si hay alerta, entiende que pasa.
4. Puede probar el dispositivo.
5. Si no entiende, abre chat/soporte.
6. Puede revisar historial simple.

Problema actual:

- El flujo existe, pero esta distribuido entre demasiadas rutas.
- El chat y soporte compiten como destinos separados.

Recomendacion:

- Chat como componente principal dentro de Soporte.
- Chat compacto en Inicio solo como acceso rapido.
- Historial como lugar de "que paso".

## Percepcion de valor

El valor percibido actual:

- Cognitaria monitorea mi dispositivo.
- Puedo saber si esta conectado.
- Puedo pedir soporte.

Valor que falta hacer mas explicito:

- Cognitaria me avisa antes de que yo tenga que preocuparme.
- No tengo que entender tecnologia para usarlo.
- El dispositivo esta acompanado por soporte y trazabilidad.

Mensaje de valor recomendado:

> Tu dispositivo Cognitaria se revisa continuamente. Si algo requiere atencion, te lo diremos con una accion clara.

## Facilidad de aprendizaje

Actualmente:

- Un usuario podria aprender con exploracion.
- Pero no es inmediato sin capacitacion por la cantidad de secciones.

Para mejorar:

- Reducir navegacion.
- Usar textos de estado mas humanos.
- Mostrar solo una accion primaria por pantalla.
- Colapsar detalles tecnicos.
- Incluir microcopy contextual.

## Confianza

Fortalezas:

- UI sobria.
- Estados visibles.
- Soporte presente.
- No se muestran modulos internos al cliente.

Riesgos:

- Terminos tecnicos pueden hacer sentir al cliente responsable de diagnosticar.
- Automatizaciones visibles temprano pueden generar miedo a cambios no deseados.
- Chat sin alcance explicito puede prometer mas de lo que entrega.

Recomendacion:

- Aclarar limites del chat.
- Mostrar "Cognitaria ya esta monitoreando esto" cuando haya alertas.
- Usar "accion segura" y "no cambiaremos tu dispositivo sin validacion".

## Simplicidad

La simplicidad visual es buena; la simplicidad conceptual aun necesita trabajo.

La plataforma debe pasar de:

> Aqui estan todos los modulos que existen.

a:

> Esto es lo que necesitas saber y hacer ahora.

## Auditoria de primeros 10/60 segundos

### Primeros 10 segundos

Comprende:

- Tengo un dispositivo.
- Hay estado.
- Hay chat/soporte.
- La plataforma se ve confiable.

No comprende:

- Que es exactamente Maximo Node.
- Si debe revisar eventos o alertas.
- Si el chat controla algo.

### Primeros 60 segundos

Comprende:

- Puede probar el dispositivo.
- Puede ver actividad.
- Puede pedir ayuda.

No comprende:

- Diferencia entre varias secciones.
- Gravedad real de las alertas.
- Que debe hacer con automatizaciones.
- Que datos tecnicos importan y cuales no.

## Recomendacion de estructura final Client Mode

### Sidebar cliente

1. Inicio.
2. Mi Dispositivo.
3. Historial.
4. Soporte.

### Inicio

Debe mostrar:

- Estado principal.
- Ultima conexion.
- Alerta mas importante.
- Probar dispositivo.
- Contactar soporte.
- Actividad reciente de 3 items.

### Mi Dispositivo

Debe mostrar:

- Nombre del dispositivo.
- Estado conectado/desconectado.
- Ultima conexion.
- Senal simple.
- Version.
- Probar dispositivo.
- Detalles tecnicos colapsados.

### Historial

Debe mostrar:

- Actividad.
- Alertas.
- Pruebas.
- Conversaciones.
- Filtro simple.

### Soporte

Debe mostrar:

- Chat principal.
- Crear solicitud.
- Estado del dispositivo adjunto.
- Recomendaciones.

## Que no implementaria aun en Client Mode

- Automatizaciones como modulo principal.
- Configuracion tecnica.
- Firmware con detalles avanzados.
- WiFi en dBm como dato visible primario.
- IDs tecnicos como `esp32_01` en primer nivel.
- Payloads de eventos.
- Logs.
- Diagnostico avanzado.
- Integraciones.
- Laboratorio IA.
- Fondo Emprender.

## Recomendaciones priorizadas

### P0 - Antes de validar con clientes

1. Reducir sidebar cliente a 4 items.
2. Cambiar "Maximo Node" por "Mi dispositivo" en primer nivel.
3. Cambiar "Eventos" por "Actividad" o integrarlo en Historial.
4. Cambiar "Probar nodo" por "Probar dispositivo".
5. Ocultar Automatizaciones como modulo principal.
6. Aclarar alcance del chat.

### P1 - Despues del primer test de usabilidad

1. Crear estados humanos: Conectado / Requiere atencion / Sin conexion.
2. Agregar explicacion de alertas.
3. Colapsar detalles tecnicos.
4. Mostrar "Cognitaria esta monitoreando esto".
5. Agregar accion recomendada por alerta.

### P2 - V2

1. Historial unificado.
2. Preferencias basicas en menu de cuenta.
3. Automatizaciones simples como "Reglas activas".
4. Soporte con ticket y seguimiento.

## Respuesta final a la pregunta principal

Puede un usuario no tecnico usar Client Mode sin capacitacion?

Respuesta: parcialmente.

Puede entender el valor general y usar acciones basicas como ver estado, probar dispositivo y pedir soporte. Pero la navegacion actual todavia le exige distinguir demasiados conceptos. Para uso sin capacitacion, debe consolidarse en 4 modulos y traducir terminos tecnicos a lenguaje humano.

La plataforma ya se ve premium y confiable. El siguiente salto no es visual; es de arquitectura cognitiva y lenguaje.

# Cognitaria Client First Experience

Fecha: 2026-06-04  
Modo: Client Mode  
Objetivo: que el cliente perciba valor inmediato sin complejidad tecnica

## Principio rector

La primera experiencia no debe explicar la tecnologia. Debe hacer sentir al usuario:

> "Cognitaria ya esta cuidando esto por mi."

El cliente no abre la plataforma para administrar un sistema. La abre para saber:

- Si todo esta bien.
- Si algo requiere atencion.
- Que puede hacer ahora.
- Como pedir ayuda.

## Sensacion objetivo

| Sensacion | Como se logra |
|---|---|
| Simplicidad | Una pantalla inicial con un estado principal, una accion primaria y lenguaje humano. |
| Inteligencia | La plataforma interpreta el estado y lo resume, no obliga al usuario a leer datos tecnicos. |
| Confianza | Muestra que Cognitaria monitorea, registra y acompana. |
| Control | El usuario puede probar, revisar y pedir ayuda sin miedo a romper algo. |
| Utilidad | Cada pantalla responde una pregunta concreta y termina en una accion clara. |

## 1. Primera apertura

### Que debe ver

Una pantalla limpia con:

- Marca Cognitaria.
- Nombre del cliente o cuenta.
- Estado del dispositivo en lenguaje humano.
- Una frase de valor.
- Una accion principal.

Ejemplo:

```text
Tu dispositivo Cognitaria esta conectado
Ultima revision: hace 42 segundos

Todo funciona correctamente. Si quieres, puedes hacer una prueba ahora.

[Probar dispositivo]
[Hablar con soporte]
```

### Que debe sentir

- Alivio: "no tengo que revisar detalles tecnicos".
- Seguridad: "Cognitaria esta mirando el estado".
- Control: "puedo probar si quiero".

### Que debe entender

- Hay un dispositivo asociado a su cuenta.
- El sistema sabe si esta funcionando.
- No necesita configurar nada para empezar.

### Que debe lograr

- Confirmar si el dispositivo esta bien.
- Ejecutar una prueba o entrar a soporte.

### Que debe evitarse

- Mostrar `esp32_01` como informacion principal.
- Mostrar firmware, RSSI, heartbeat, payloads o logs.
- Pedir configuracion inicial si no es estrictamente necesaria.
- Mostrar muchos modulos al primer ingreso.

## 2. Primera pantalla

### Estructura ideal

La primera pantalla debe tener cuatro zonas:

1. Estado principal.
2. Accion recomendada.
3. Actividad reciente resumida.
4. Acceso a ayuda.

### Jerarquia visual

```text
[Estado principal grande]
Conectado / Requiere atencion / Sin conexion

[Microcopy de interpretacion]
Tu dispositivo envio datos correctamente hace menos de un minuto.

[Accion primaria]
Probar dispositivo

[Actividad reciente]
- Revision automatica completada
- Mensaje recibido
- Senal estable

[Soporte]
Quieres ayuda? Habla con Cognitaria.
```

### Que debe sentir

- Claridad inmediata.
- Sensacion de acompanamiento.
- Cero intimidacion tecnica.

### Que debe entender

- La plataforma ya interpreto el estado.
- Las alertas importantes apareceran destacadas.
- El historial existe, pero no compite con la accion principal.

### Que debe lograr

- Saber si todo esta bien en menos de 10 segundos.
- Encontrar una accion util sin explorar menus.

### Que debe evitarse

- Cards con demasiados datos equivalentes.
- Dashboard estilo admin.
- Colores de alerta sin explicacion.
- Etiquetas tecnicas como "Eventos", "Health check" o "Automatizaciones" en primer nivel.

## 3. Primer clic

### Clic ideal

El primer clic deberia ser:

```text
Probar dispositivo
```

### Que ocurre despues

El boton cambia por estados claros:

```text
Preparando prueba...
Enviando senal segura...
Dispositivo respondio correctamente.
```

Resultado:

```text
Prueba exitosa
Tu dispositivo respondio hace unos segundos. No necesitas hacer nada mas.
```

### Que debe sentir

- Control sin riesgo.
- Gratificacion inmediata.
- Confianza en que el sistema funciona.

### Que debe entender

- La prueba no cambia configuraciones.
- La prueba confirma conectividad.
- Cognitaria registra el resultado.

### Que debe lograr

- Validar que su dispositivo responde.
- Reducir ansiedad sobre si "esta conectado".

### Que debe evitarse

- Mensajes como "POST enviado", "heartbeat received", "HTTP 200".
- Botones peligrosos cerca de la accion principal.
- Multiples acciones primarias.
- Reinicio como accion disponible en MVP cliente.

## 4. Primera conversacion

### Entrada ideal al chat

El chat debe abrir con contexto y limites claros:

```text
Cognitaria
Puedo ayudarte a entender el estado de tu dispositivo y contactar soporte.
No ejecuto cambios fisicos sin validacion de Cognitaria.
```

Acciones rapidas:

- Que significa esta alerta?
- Probar mi dispositivo.
- Quiero hablar con soporte.

### Primer mensaje ideal del usuario

```text
Quiero saber si mi dispositivo esta funcionando.
```

### Respuesta ideal

```text
Si. Tu dispositivo esta conectado y envio datos hace menos de un minuto.
La senal se ve estable y no hay alertas criticas.

Puedes hacer una prueba si quieres confirmarlo ahora.
```

### Que debe sentir

- Acompanamiento.
- Inteligencia tranquila.
- Confianza sin exageracion.

### Que debe entender

- El chat conoce el contexto del dispositivo.
- El chat explica, no promete autonomia total.
- Soporte esta disponible si algo no se entiende.

### Que debe lograr

- Resolver una duda simple.
- Pasar de incertidumbre a certeza.

### Que debe evitarse

- Respuestas largas.
- Prometer "puedo controlar tu dispositivo".
- Mencionar modelos IA, proveedores, tokens o backend.
- Usar tono robotico o excesivamente tecnico.

## 5. Primera accion exitosa

### Accion recomendada

La primera accion exitosa debe ser una prueba segura del dispositivo.

### Flujo

1. Usuario toca "Probar dispositivo".
2. UI muestra progreso breve.
3. Backend valida.
4. Dispositivo o simulador responde.
5. UI muestra resultado humano.
6. Se agrega al historial como "Prueba completada".

### Mensaje de exito

```text
Prueba completada
Tu dispositivo respondio correctamente.

Resultado guardado en tu historial.
```

### Que debe sentir

- "Funciono".
- "No tuve que entender tecnologia".
- "Tengo control".
- "Cognitaria me acompana".

### Que debe entender

- El dispositivo esta vivo.
- La plataforma registra lo importante.
- Puede volver cuando necesite revisar o pedir ayuda.

### Que debe lograr

- Confirmar conectividad.
- Crear confianza en la plataforma.
- Entender el valor de Cognitaria en una accion concreta.

### Que debe evitarse

- Mostrar datos crudos como resultado principal.
- Requerir que el usuario interprete si la prueba fue buena.
- Mostrar errores tecnicos sin traduccion.

## Estados emocionales por momento

| Momento | Antes | Despues esperado |
|---|---|---|
| Primera apertura | Curiosidad / incertidumbre | Entiendo que Cognitaria cuida mi dispositivo |
| Primera pantalla | Busco orientacion | Se si todo esta bien |
| Primer clic | Quiero confirmar | Pude probar sin riesgo |
| Primera conversacion | Tengo una duda | Recibi explicacion clara |
| Primera accion exitosa | No se si funciona | Confio en que funciona |

## Copy recomendado

### Estado conectado

```text
Tu dispositivo esta conectado
Ultima revision: hace 42 segundos
Todo funciona correctamente.
```

### Estado con atencion

```text
Tu dispositivo requiere atencion
No ha enviado datos recientemente. Cognitaria puede ayudarte a revisarlo.
```

### Estado sin conexion

```text
No hemos recibido senal del dispositivo
Revisa que este encendido y conectado a WiFi. Si necesitas ayuda, contacta soporte.
```

### Prueba segura

```text
Esta prueba solo revisa si el dispositivo responde. No cambia configuraciones.
```

### Chat

```text
Puedo ayudarte a entender el estado de tu dispositivo y contactar soporte.
```

## Arquitectura de primera experiencia

### Navegacion inicial

Para la primera version cliente:

1. Inicio.
2. Mi dispositivo.
3. Historial.
4. Soporte.

No mostrar inicialmente:

- Automatizaciones.
- Configuracion avanzada.
- Eventos como modulo separado.
- Health check como etiqueta.
- Firmware en primer nivel.
- IDs tecnicos.

### Inicio como centro de valor

Inicio debe responder:

- Esta conectado?
- Paso algo importante?
- Que puedo hacer?
- Donde pido ayuda?

### Mi dispositivo como detalle simple

Mi dispositivo debe responder:

- Cual es mi dispositivo?
- Cuando se conecto?
- Tiene buena senal?
- Que version tiene?
- Puedo probarlo?

### Historial como memoria simple

Historial debe responder:

- Que paso recientemente?
- Que alertas hubo?
- Que pruebas hice?

### Soporte como acompanamiento

Soporte debe responder:

- Como pido ayuda?
- Que informacion necesita Cognitaria?
- Puedo chatear?

## Reglas de diseno emocional

1. Primero interpretar, despues mostrar datos.
2. Una accion principal por pantalla.
3. Los errores deben ser calmados y accionables.
4. El usuario nunca debe sentirse culpable de no entender tecnologia.
5. El sistema debe sonar competente, no espectacular.
6. La IA debe sentirse como acompanamiento, no como autonomia peligrosa.
7. Las alertas deben explicar consecuencia y accion.
8. Los detalles tecnicos deben vivir en capas secundarias.

## Errores a evitar

- Convertir Client Mode en un dashboard tecnico.
- Llamar "eventos" a todo sin explicar su significado.
- Mostrar "firmware", "RSSI", "heartbeat" y "ESP32" en primer plano.
- Hacer que soporte parezca separado del chat.
- Mostrar demasiadas cards en Inicio.
- Usar rojo sin explicar gravedad.
- Prometer que el sistema "aprende solo" o "controla todo".
- Pedir decisiones que el usuario no esta preparado para tomar.

## Criterio de exito

La primera experiencia es exitosa si, en menos de un minuto, el cliente puede decir:

```text
Se si mi dispositivo esta funcionando.
Se que Cognitaria me avisara si algo pasa.
Se como probarlo.
Se como pedir ayuda.
No necesito entender detalles tecnicos.
```

## Recomendacion final

Cognitaria debe sentirse como una capa de tranquilidad sobre un dispositivo inteligente, no como una consola de administracion.

El usuario debe recordar la primera experiencia asi:

> "Entre, vi que todo estaba bien, hice una prueba y supe donde pedir ayuda."

Ese es el momento de valor inicial.

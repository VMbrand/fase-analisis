# SIMULATED_USERS_REPORT

Fecha: 2026-06-04

Alcance: simulacion cualitativa de 100 usuarios distintos usando Cognitaria / Maximo Core, con foco en perfiles de baja experiencia tecnologica: dueno de taller, recepcionista, emprendedor, administrador y usuario general no tecnico.

Fuente de contexto: frontend `jarvis-web`, documentacion de producto, plan de piloto taller, auditorias tecnicas y estado actual del MVP.

## Resumen ejecutivo

Cognitaria tiene una base fuerte para validacion interna, pero aun no esta lista para usuarios de baja experiencia tecnologica sin acompanamiento. La principal barrera no es visual: es de comprension operativa.

Los usuarios entienden mejor la promesa cuando se formula asi:

```text
Presiono un boton.
Queda registrado que empezo una atencion.
Luego puedo ver un resumen claro del dia.
```

Se pierden cuando la interfaz habla en terminos como `heartbeat`, `firmware`, `RSSI`, `eventos`, `payload`, `gateway`, `servicios`, `pilotos`, `evidencias`, `automatizaciones` o `Admin Mode`. Para usuarios de taller, recepcion y administracion pequena, esos conceptos no son el trabajo. El trabajo es atender clientes, registrar actividad, evitar olvidos, demostrar que algo paso y tomar decisiones simples.

## Problemas criticos priorizados por impacto

| Prioridad | Problema | Usuarios afectados | Impacto | Por que importa |
| --- | --- | ---: | --- | --- |
| P0 | Propuesta de valor no aparece en lenguaje del usuario | 78/100 | Muy alto | Si el usuario no entiende para que sirve en 60 segundos, abandona o exige acompanamiento presencial. |
| P0 | Navegacion demasiado amplia para primer uso | 71/100 | Muy alto | Hay muchos modulos antes de tener una tarea clara. El usuario no sabe si empezar por Inicio, Eventos, Chat, Mi Maximo Node, Pilotos o Soporte. |
| P0 | No existe un flujo guiado de taller | 68/100 | Muy alto | El piloto real necesita registrar `user.attention_started`, pero la UI no conduce al usuario por ese caso de uso. |
| P0 | Lenguaje tecnico expuesto al cliente | 66/100 | Muy alto | Terminos tecnicos reducen confianza y obligan a soporte. |
| P1 | Formularios genericos y con poca validacion por campo | 59/100 | Alto | Usuarios no saben que poner en cliente, piloto, evidencia, evento, responsable o metrica. |
| P1 | Diferencia Admin/Cliente no es obvia para usuarios no tecnicos | 54/100 | Alto | Un dueno de taller puede entrar a modo admin y ver informacion innecesaria o sensible. |
| P1 | Falta de estados vacios y siguientes pasos accionables | 51/100 | Alto | Cuando no hay datos reales, la plataforma parece rota o incompleta. |
| P1 | Modulos placeholder generan expectativa falsa | 47/100 | Alto | "Listo para conectar" no ayuda al usuario final; parece una funcion que no sirve. |
| P2 | Chat no aterriza acciones concretas del negocio | 42/100 | Medio | Gusta como acompanante, pero abandona si no resuelve "que hago ahora". |
| P2 | Evidencia, aprendizajes y pilotos son potentes, pero abstractos | 39/100 | Medio | Sirven a Cognitaria/Fondo Emprender, pero no al usuario operativo si no se traducen a beneficios. |
| P2 | Reportes/exportaciones no muestran beneficio economico | 37/100 | Medio | Administradores y emprendedores quieren cierre diario, productividad, fallas y mejora visible. |
| P3 | Diagnostico tecnico no esta separado de soporte | 32/100 | Medio | El cliente no necesita ver RSSI/firmware si no sabe que accion tomar. |

## Patrones repetidos

1. Los usuarios no abandonan por falta de funciones; abandonan por no saber que hacer primero.
2. El boton fisico es la parte mas facil de entender.
3. "Evento" no es una palabra natural para taller o recepcion. Entienden mejor "registro", "atencion", "actividad" o "movimiento".
4. Los usuarios quieren ver resultados diarios, no telemetria.
5. El chat genera confianza inicial, pero solo si responde con pasos concretos.
6. Los modulos internos son utiles para Cognitaria, pero abruman al cliente.
7. Los administradores quieren control y reportes; los operarios quieren botones simples.
8. Los emprendedores entienden la vision, pero piden prueba de valor, precios y casos reales.
9. Los duenos de taller se interesan si reduce olvidos, discusiones o tareas manuales.
10. Las recepcionistas necesitan rapidez, historial y claridad; no quieren diagnostico tecnico.
11. Los usuarios de baja experiencia confunden fallas de red con fallas del producto.
12. Si no hay confirmacion visible de "quedo registrado", pierden confianza.
13. Si una pantalla muestra datos mock o placeholders sin aclaracion, se interpreta como sistema falso.
14. Los usuarios quieren soporte humano cuando algo no conecta.
15. La palabra "IA" crea expectativas que el MVP actual no debe prometer.

## Arquetipos sintetizados

### Dueno de taller

Busca control simple: saber cuantas atenciones hubo, quien hizo que, cuando empezo una actividad y si el negocio esta ordenado. Entiende el boton, la idea de registro y el resumen diario. No entiende diagnostico tecnico, eventos crudos ni arquitectura. Se pierde en modulos de admin, pilotos, servicios, logs y configuracion. Le gusta ver evidencia concreta, conteos diarios y alertas simples. Abandonaria si no ve utilidad en caja, operacion o clientes.

### Recepcionista

Busca registrar atenciones rapido, responder preguntas y encontrar historial. Entiende "cliente", "vehiculo", "hora", "estado", "pendiente" y "observacion". No entiende `deviceId`, `heartbeat`, `payload`, firmware ni gateway. Se pierde cuando debe elegir entre chat, eventos, historial y soporte. Le gusta que el sistema confirme acciones y muestre lo reciente primero. Abandonaria si registrar algo toma mas tiempo que una libreta o WhatsApp.

### Emprendedor

Busca validar si Cognitaria es negocio, cuanto cuesta, que problema resuelve, que evidencia puede mostrar y como venderlo. Entiende dashboard, pilotos, metricas y cartas de intencion. No entiende si la app es para clientes, para soporte interno o para inversionistas. Se pierde por mezcla de JARVIS, Maximo, Cognitaria, IA, IoT y Fondo Emprender. Le gusta la vision y trazabilidad. Abandonaria si no encuentra un demo comercial claro.

### Administrador

Busca supervision, reportes, responsables, alertas, exportacion y cierre de pendientes. Entiende clientes, pilotos, responsables, estado y evidencia. No entiende datos tecnicos sin accion asociada. Se pierde si no hay filtros, paginas de detalle, estados por responsable o reportes imprimibles. Le gusta la tabla, los estados y la trazabilidad. Abandonaria si no puede convertir datos en decisiones.

### Usuario con baja experiencia tecnologica

Busca que le digan que hacer, que paso y si todo esta bien. Entiende colores, botones, confirmaciones y frases cortas. No entiende modos, rutas, servicios, logs, APIs, permisos o automatizaciones. Se pierde en cualquier pantalla con muchas opciones similares. Le gusta ver "Conectado", "Registrado", "Necesita ayuda" y "Llamar soporte". Abandonaria si aparece un error tecnico o una pantalla sin datos.

## Simulacion de 100 usuarios

| ID | Perfil | Que busca | Que entiende | Que no entiende | Donde se pierde | Que le gusta | Que abandonaria |
| --- | --- | --- | --- | --- | --- | --- | --- |
| U001 | Dueno de taller | Saber cuantas atenciones hubo hoy | Boton y resumen diario | Heartbeat, firmware | Eventos tecnicos | Conteo visible | Si no ve beneficio en ventas o orden |
| U002 | Dueno de taller | Controlar llegada de vehiculos | Registro por hora | Device ID | Mi Maximo Node vs Eventos | Ultimas actividades | Si debe capacitar a todos mucho tiempo |
| U003 | Dueno de taller | Evitar discusiones con clientes | Evidencia con fecha | Payload | Tabla de eventos sin contexto | Historial | Si no puede buscar por cliente |
| U004 | Dueno de taller | Medir trabajo del dia | Total de registros | RSSI | Dashboard admin | Metricas grandes | Si los numeros no explican nada |
| U005 | Dueno de taller | Ver si el equipo usa el boton | Online/offline | Stale | Diagnostico ESP32 | Estado conectado | Si falla WiFi y no sabe que hacer |
| U006 | Dueno de taller | Probar si sirve antes de pagar | Demo simple | Piloto vs cliente | Modulos internos | Prueba de nodo | Si parece experimento tecnico |
| U007 | Dueno de taller | Reporte para cierre del dia | Exportar estado | Servicios core | Servicios | Boton exportar | Si no hay PDF/resumen |
| U008 | Dueno de taller | Saber quien atendio | Responsable | Owner como campo ambiguo | Pilotos | Responsables en tabla | Si no puede asignar persona |
| U009 | Dueno de taller | Reducir libreta manual | Registro automatico | IA futura | Laboratorio IA | Confirmacion visual | Si le prometen IA y no la ve |
| U010 | Dueno de taller | Comparar dias de trabajo | Eventos por fecha | Filtros tecnicos | Filtros inexistentes | Metricas | Si no puede filtrar ayer/hoy |
| U011 | Dueno de taller | Ver fallas de instalacion | Alerta simple | Latencia, gateway | Health check | Semaforo de salud | Si debe llamar al tecnico cada vez |
| U012 | Dueno de taller | Saber si hubo uso real | Total eventos | Evento crudo | Historial | Lista reciente | Si no se diferencia prueba de uso real |
| U013 | Dueno de taller | Controlar servicios pendientes | Pendiente/procesado | Procesado tecnico | Eventos | Estados | Si no se conecta a flujo de trabajo |
| U014 | Dueno de taller | Evaluar mensualidad | Valor operativo | Fondo Emprender | Archivo interno | Evidencia | Si no ve precio o paquete |
| U015 | Dueno de taller | Instalar sin complicarse | Conectado/no conectado | Provisionamiento | Config. dispositivos | Soporte | Si necesita editar IPs |
| U016 | Dueno de taller | Saber si dispositivo esta vivo | Online | Firmware viejo | Dispositivos | Tarjeta del nodo | Si no entiende que hacer con stale |
| U017 | Dueno de taller | Mostrar orden a socio | Reporte | Logs tecnicos | Logs | Auditoria simple | Si no puede compartir informe |
| U018 | Dueno de taller | Identificar horas pico | Grafico diario | Eventos raw | Metricas de uso placeholder | Conteos | Si no hay tendencias |
| U019 | Dueno de taller | Validar con empleado | Boton fisico | Automatizaciones | Automatizaciones | Simpleza del boton | Si teme control excesivo |
| U020 | Dueno de taller | Saber si vale comprar mas nodos | Comparacion | Multi-dispositivo tecnico | Dispositivos | Inventario | Si no muestra ROI |
| U021 | Recepcionista | Registrar atencion rapido | Boton "registrar" | Evento | Inicio con muchas tarjetas | Confirmacion | Si toma mas de 10 segundos |
| U022 | Recepcionista | Ver ultimos clientes | Lista reciente | Device ID | Eventos | Ultimas 24 horas | Si no hay buscador util |
| U023 | Recepcionista | Avisar que algo fallo | Soporte | RSSI | Diagnostico | Boton soporte | Si debe explicar terminos tecnicos |
| U024 | Recepcionista | Encontrar un registro | Fecha y hora | Payload | Historial/Eventos duplicados | Tabla simple | Si no puede buscar por palabra |
| U025 | Recepcionista | Saber si quedo guardado | Mensaje exitoso | Procesado | Alerta sin explicacion | "Registrado" | Si no hay confirmacion |
| U026 | Recepcionista | Usar desde celular | Botones grandes | Modo admin | Navegacion lateral | Acciones rapidas | Si el menu tapa contenido |
| U027 | Recepcionista | Corregir un registro | Editar | Auditoria | No ve detalle | Estados | Si no puede corregir errores |
| U028 | Recepcionista | Llamar soporte | Contacto directo | Health check | Soporte con poca accion | Canal soporte | Si no hay numero/WhatsApp |
| U029 | Recepcionista | Ver alertas importantes | Rojo/amarillo | Severidad tecnica | Alertas/Eventos | Colores | Si hay muchas alertas irrelevantes |
| U030 | Recepcionista | Registrar observacion | Nota simple | Evidencia URI | Evidencias | Campo resumen | Si pide datos que no tiene |
| U031 | Recepcionista | Saber que sigue | Siguiente paso | Piloto | Dashboard admin | Siguiente accion | Si no hay instruccion clara |
| U032 | Recepcionista | No equivocarse | Campos claros | Cliente ID numerico | Formularios genericos | Selects | Si sale error API sin detalle |
| U033 | Recepcionista | Atender mientras trabaja | Flujo corto | Metrica de exito | Pilotos | Botones | Si necesita leer mucho |
| U034 | Recepcionista | Consultar estado del equipo | Online | Firmware | Mi Maximo Node | Estado visible | Si ve palabras en ingles |
| U035 | Recepcionista | Enviar evidencia simple | Foto/captura | URL o referencia | Evidencias | Tipos de evidencia | Si no puede subir archivo |
| U036 | Recepcionista | Recibir recordatorio | Alerta | Automatizacion segura | Automatizaciones | Resumen diario | Si teme que el sistema haga cosas solo |
| U037 | Recepcionista | Entender problema de red | Internet caido | Gateway | Health check | Semaforo | Si no dice "revise WiFi" |
| U038 | Recepcionista | Trabajar sin tecnico | Pasos simples | Logs | Logs tecnicos | Modo cliente | Si aparece stack/error |
| U039 | Recepcionista | Cambiar datos de cliente | Nombre/contacto | Segmento | Clientes admin | Formulario | Si no sabe si guardo |
| U040 | Recepcionista | Usar chat como ayuda | Pregunta/respuesta | Contexto tecnico | Chat no accionable | Chat cercano | Si responde muy general |
| U041 | Emprendedor | Entender negocio | Pilotos/metricas | Mezcla de marcas | Docs y app con JARVIS/Maximo/Cognitaria | Vision | Si no hay narrativa unica |
| U042 | Emprendedor | Preparar pitch | Evidencia | Logs tecnicos | Archivo interno | CKS/evidencias | Si faltan casos reales |
| U043 | Emprendedor | Ver traccion | Clientes activos | Datos mock | Dashboard | Metricas | Si parecen datos ficticios |
| U044 | Emprendedor | Vender a taller | Caso de uso simple | Gateway | Admin tecnico | Piloto taller | Si demo no empieza en taller |
| U045 | Emprendedor | Calcular precio | Valor mensual | Eventos raw | Metricas de uso | Conteos | Si no hay disposicion de pago |
| U046 | Emprendedor | Conseguir carta de intencion | Flujo comercial | Evidencia tecnica | Cartas/pilotos separados | Plantillas | Si no hay paso a paso |
| U047 | Emprendedor | Ver riesgo legal | Consentimiento | Seguridad tecnica | Auditoria | Separacion cliente/admin | Si no ve privacidad clara |
| U048 | Emprendedor | Mostrar demo a gestor | Demo fisica | Mocks | Modulos preparados | Maximo Node | Si algo dice placeholder |
| U049 | Emprendedor | Medir validacion | Entrevistas | Learning system | Aprendizajes | Hipotesis | Si no hay datos reales |
| U050 | Emprendedor | Hacer onboarding comercial | Flujo cliente | Roles internos | Admin/Cliente | Modo cliente | Si debe explicar todo verbalmente |
| U051 | Emprendedor | Comparar segmentos | Clientes/pilotos | Core vs legacy | Documentacion duplicada | Tablas | Si no hay fuente unica |
| U052 | Emprendedor | Crear paquete vendible | Funciones basicas | IA avanzada | Laboratorio IA | Seguridad | Si promesa parece demasiado amplia |
| U053 | Emprendedor | Ver soporte necesario | Incidentes | RSSI | Diagnostico tecnico | Alertas | Si costos de soporte se ven altos |
| U054 | Emprendedor | Planear despliegue | Dispositivos | Provisionamiento | Config dispositivos placeholder | Inventario | Si instalacion depende del fundador |
| U055 | Emprendedor | Documentar aprendizaje | Decision | Categorias tecnicas | Aprendizajes | Trazabilidad | Si no conecta con acciones |
| U056 | Emprendedor | Exportar evidencia | Reporte | Datos sin fuente | Evidencias | Auditoria | Si no hay export formal |
| U057 | Emprendedor | Identificar ICP | Segmento | Datos mock | Clientes | Pipeline | Si no hay entrevistas reales |
| U058 | Emprendedor | Validar escalabilidad | Multiempresa | Servicios legacy | Arquitectura | Separacion conceptual | Si seguridad no esta lista |
| U059 | Emprendedor | Convencer cliente | Beneficio claro | Evento fisico abstracto | Pantallas tecnicas | Boton fisico | Si cliente pregunta "y esto para que" |
| U060 | Emprendedor | Saber siguiente fase | Roadmap | Modulos incompletos | Integraciones futuras | Orden del plan | Si no hay prioridades |
| U061 | Administrador | Supervisar operacion | Estados y responsables | Device ID | Dispositivos | Tablas | Si no puede asignar tareas |
| U062 | Administrador | Ver pendientes | Abierto/procesado | Payload | Eventos | Estados | Si no hay filtros por estado |
| U063 | Administrador | Exportar cierre | Exportar | API/servicios | Dashboard | Boton exportar | Si export no funciona |
| U064 | Administrador | Controlar clientes | Pipeline | Customer ID | Clientes | Resumen | Si clientes no tienen detalle |
| U065 | Administrador | Monitorear pilotos | Fase/salud | Score sin criterio | Pilotos | Siguiente accion | Si no hay historial del piloto |
| U066 | Administrador | Priorizar soporte | Alertas | RSSI sin accion | Health check | Semaforos | Si no sabe a quien llamar |
| U067 | Administrador | Medir productividad | Uso diario | Eventos tecnicos | Metricas de uso placeholder | Metricas | Si no hay graficas |
| U068 | Administrador | Controlar documentos | Evidencia validada | URL evidencia | Evidencias | Estados | Si no puede adjuntar archivo |
| U069 | Administrador | Ver auditoria | Quien hizo que | Logs tecnicos | Auditoria/logs separados | Trazabilidad | Si no hay usuario/fecha real |
| U070 | Administrador | Aprobar cambios | Cola de aprobacion | Firmware | Archivo interno | Riesgo por aprobar | Si no hay permisos reales |
| U071 | Administrador | Delegar responsables | Owner | Roles | Admin data | Responsables visibles | Si roles no se aplican |
| U072 | Administrador | Revisar errores | Error claro | Stack tecnico | Servicios | Health cards | Si error no tiene accion |
| U073 | Administrador | Evitar datos duplicados | Cliente unico | Legacy/core | Formularios | Estructura | Si se crean registros repetidos |
| U074 | Administrador | Seguir cartas | Vencimiento | Version tecnica | Cartas | Fechas | Si no hay recordatorios |
| U075 | Administrador | Registrar entrevista | Fecha/notas | Customer ID | Entrevistas | Formularios | Si requiere ID numerico |
| U076 | Administrador | Conectar evidencia con piloto | Asociacion | Pilot ID | Evidencias | Tabla | Si no hay selector de piloto |
| U077 | Administrador | Obtener resumen ejecutivo | Semaforo | Telemetria | Dashboard | MetricGrid | Si necesita armar informe manual |
| U078 | Administrador | Probar disponibilidad | Online/degraded | Latencia | Servicios | Health check | Si no hay recomendacion |
| U079 | Administrador | Coordinar equipo | Tareas | Modulos tecnicos | Overview | Siguiente accion | Si no hay asignacion real |
| U080 | Administrador | Evitar riesgos | Critico/alto | Seguridad interna | Auditoria | Trazabilidad | Si permisos estan abiertos |
| U081 | Baja experiencia tech | Saber si todo esta bien | Verde/rojo | Admin Mode | Selector Admin/Cliente | Estado online | Si entra al modo incorrecto |
| U082 | Baja experiencia tech | Hacer una prueba | Probar nodo | Diagnostico | Inicio | Boton probar | Si no confirma resultado |
| U083 | Baja experiencia tech | Pedir ayuda | Soporte | Health check | Soporte | Lenguaje simple | Si no hay contacto humano |
| U084 | Baja experiencia tech | Entender alerta | Alerta | Severidad | Alertas | Colores | Si no dice que hacer |
| U085 | Baja experiencia tech | Ver actividad reciente | Hoy/ayer | Eventos | Eventos/historial | Ultimos eventos | Si hay mucho texto tecnico |
| U086 | Baja experiencia tech | Hablar con sistema | Chat | Herramientas IA | Chat | Conversacion | Si no resuelve acciones |
| U087 | Baja experiencia tech | Cambiar preferencia | Email/notificacion | Configuracion avanzada | Settings | Frases simples | Si no puede guardar |
| U088 | Baja experiencia tech | Reconocer dispositivo | Nombre/foto | esp32_01 | Mi Maximo Node | Tarjeta del nodo | Si solo ve codigos |
| U089 | Baja experiencia tech | Saber si hay internet | Conectado | Gateway | Diagnostico | Semaforo | Si aparece HTTP o puerto |
| U090 | Baja experiencia tech | Ver instrucciones | Paso 1, 2, 3 | Piloto | No hay onboarding | Acciones rapidas | Si tiene que explorar |
| U091 | Baja experiencia tech | Evitar errores | Campos obligatorios | API 400 | Formularios | Labels | Si error no marca campo |
| U092 | Baja experiencia tech | Usar una sola pantalla | Inicio | Navegacion lateral | Sidebar | Dashboard simple | Si hay demasiadas secciones |
| U093 | Baja experiencia tech | Confirmar registro | Mensaje guardado | Procesado | Eventos | Estado procesado | Si no ve "guardado" |
| U094 | Baja experiencia tech | Saber que significa alerta | Explicacion corta | Stale | Alertas | Texto claro | Si dice stale |
| U095 | Baja experiencia tech | Entender costos | Plan simple | Servicios core | No hay pricing | Beneficio | Si no sabe cuanto cuesta |
| U096 | Baja experiencia tech | Usar desde tablet | Botones tactiles | Tabla ancha | Tablas | Botones | Si debe hacer scroll horizontal |
| U097 | Baja experiencia tech | Buscar un registro | Buscador | Filtros | Buscar sin resultado claro | Topbar buscar | Si buscar no funciona |
| U098 | Baja experiencia tech | Saber que es Cognitaria | Solucion concreta | Maximo/JARVIS/Core | Branding | Marca seria | Si hay nombres mezclados |
| U099 | Baja experiencia tech | Apagar una alarma | Resolver alerta | Automatizacion | Automatizaciones | Alertas | Si teme tocar algo peligroso |
| U100 | Baja experiencia tech | Ver resumen facil | Resumen diario | Metricas tecnicas | Dashboard | Tarjetas | Si el resumen no recomienda nada |

## Priorizacion por rol

| Rol | Principal razon de abandono | Problema a resolver primero |
| --- | --- | --- |
| Dueno de taller | No ve retorno operativo inmediato | Crear pantalla "Dia del taller" con atenciones, horas, pendientes y resumen. |
| Recepcionista | Registrar/consultar toma mas tiempo que metodo actual | Crear flujo de una accion: registrar atencion, confirmar, ver ultimos registros. |
| Emprendedor | No encuentra demo comercial limpio | Crear demo guiado de 3 minutos con caso taller y evidencia final. |
| Administrador | No puede convertir datos en decisiones | Agregar filtros, detalle, responsables, export y siguientes acciones. |
| Usuario baja experiencia | Se pierde por lenguaje y opciones | Crear modo simple con 3 acciones: Registrar, Ver actividad, Pedir ayuda. |

## Hallazgos de producto

### Lo que buscan

- Control del dia.
- Prueba de que una atencion ocurrio.
- Menos dependencia de libretas o WhatsApp.
- Reporte simple para cierre o supervision.
- Ayuda cuando el dispositivo falla.
- Evidencia para decidir si pagar.

### Lo que entienden

- Boton fisico.
- Estado conectado/desconectado.
- Colores de alerta.
- Registro con fecha y hora.
- Cliente, responsable, pendiente, completado.
- Resumen diario/semanal.

### Lo que no entienden

- `heartbeat`.
- `firmware`.
- `RSSI`.
- `gateway`.
- `payload`.
- `eventType`.
- `Admin Mode`.
- `stale`.
- `servicios core`.
- `laboratorio IA`.
- Diferencia entre evento, evidencia, aprendizaje y piloto.

### Donde se pierden

- Selector Admin/Cliente.
- Navegacion con demasiadas opciones.
- Eventos sin traduccion a lenguaje negocio.
- Formularios que piden IDs o campos abstractos.
- Modulos marcados como preparados pero no funcionales.
- Diagnostico tecnico sin accion recomendada.
- Datos mock mezclados con datos reales.

### Que les gusta

- Tarjetas de estado.
- Botones de accion rapida.
- Maximo Node como objeto fisico reconocible.
- Chat como acompanamiento.
- Semaforos de salud.
- Ultimos eventos recientes.
- Siguiente accion en pilotos.
- Idea de evidencia y trazabilidad.

### Que abandonarian

- Tener que entender tecnologia para usarlo.
- No ver confirmacion de registro.
- No poder buscar o exportar.
- Errores tecnicos sin solucion.
- Falta de flujo especifico para su negocio.
- Promesas de IA que no se materializan en acciones.
- Modulos visibles que aun no hacen nada.

## Recomendaciones priorizadas

### P0 - Antes de piloto con taller

1. Crear una pantalla "Taller hoy" en modo cliente.
   - Atenciones registradas hoy.
   - Ultima atencion.
   - Boton "Registrar atencion".
   - Boton "Ver resumen".
   - Boton "Necesito ayuda".

2. Traducir lenguaje tecnico.
   - `heartbeat` -> "ultima conexion".
   - `stale` -> "sin conexion reciente".
   - `deviceId` -> "codigo del dispositivo".
   - `eventos` -> "registros".
   - `payload` -> ocultar.
   - `firmware` -> "version del dispositivo" solo en soporte.

3. Agregar onboarding de 3 pasos.
   - Paso 1: Presiona el boton fisico.
   - Paso 2: Mira el registro en pantalla.
   - Paso 3: Revisa el resumen del dia.

4. Separar modo cliente real de modo interno.
   - Cliente no debe ver admin, logs, servicios, IA lab, archivo interno ni configuracion avanzada.

5. Mostrar confirmacion fuerte.
   - "Atencion registrada a las 10:42".
   - "Se guardo correctamente".
   - "Si no aparece, revisa WiFi o llama soporte".

### P1 - Para reducir soporte y abandono

6. Agregar estados vacios utiles.
   - "Aun no hay registros hoy. Presiona el boton del Maximo Node para crear el primero."

7. Agregar acciones recomendadas a cada alerta.
   - "Sin conexion reciente. Verifica que el dispositivo tenga energia y WiFi."

8. Mejorar formularios.
   - Validacion por campo.
   - Selectores reales para cliente/piloto.
   - Mensajes de error entendibles.

9. Agregar busqueda y filtros basicos.
   - Hoy, ayer, esta semana.
   - Cliente.
   - Tipo de registro.
   - Estado.

10. Distinguir datos reales, simulados y demo.
   - Nunca mezclar mock con operacion real sin etiqueta visible.

### P2 - Para conversion comercial

11. Crear reporte simple de valor.
   - Registros del periodo.
   - Dias con uso.
   - Problemas detectados.
   - Tiempo ahorrado estimado.
   - Siguiente mejora recomendada.

12. Crear demo comercial guiado.
   - Caso taller.
   - Boton fisico.
   - Registro en dashboard.
   - Resumen.
   - Evidencia para carta de intencion.

13. Consolidar marca en la interfaz.
   - Externamente: Cognitaria + Maximo Node.
   - Evitar JARVIS/Core/AI Lab frente a usuario final si no aporta.

14. Convertir "pilotos/evidencias/aprendizajes" en lenguaje cliente.
   - Piloto -> "prueba en tu negocio".
   - Evidencia -> "pruebas y resultados".
   - Aprendizaje -> "mejoras encontradas".

## Riesgo de abandono por pantalla

| Pantalla/modulo | Riesgo | Motivo |
| --- | --- | --- |
| Admin Dashboard | Alto para cliente | Demasiado tecnico y operativo interno. |
| Cliente Inicio | Medio | Buen punto de entrada, pero faltan tareas guiadas reales. |
| Mi Maximo Node | Medio | Util si traduce diagnostico a accion. |
| Eventos/Historial | Alto | "Eventos" no es lenguaje natural; falta contexto de negocio. |
| Chat | Medio | Atrae, pero debe responder con acciones. |
| Automatizaciones | Alto | Usuarios no tecnicos temen que haga cosas sin permiso. |
| Alertas | Medio | Gusta si cada alerta dice que hacer. |
| Soporte | Bajo/Medio | Buen modulo, pero necesita contacto claro y datos simples. |
| Servicios/Logs/IA Lab | Muy alto para cliente | Solo deben ser internos. |
| Pilotos/Evidencias/Aprendizajes | Medio para admin, alto para cliente | Valor alto para Cognitaria, pero lenguaje abstracto. |

## Decision recomendada

Para el primer piloto de taller, Cognitaria debe reducir la experiencia a un flujo minimo:

```text
Inicio del taller
  -> Registrar atencion
  -> Ver registros de hoy
  -> Ver resumen simple
  -> Pedir ayuda
```

Todo lo demas debe quedar en modo interno o detras de soporte. El producto ya tiene piezas suficientes para impresionar tecnicamente, pero la adopcion depende de hacer invisible la complejidad.

## Criterios de exito UX para siguiente validacion

1. 80% de usuarios entiende que hace Cognitaria en menos de 60 segundos.
2. 80% puede registrar o identificar una atencion sin ayuda.
3. 70% encuentra el ultimo registro en menos de 30 segundos.
4. 70% entiende una alerta sin soporte tecnico.
5. 60% puede explicar el valor del sistema con sus propias palabras.
6. 0 usuarios cliente ve `payload`, `gateway`, `RSSI`, `logs` o `servicios core` en su flujo principal.
7. 100% de registros creados muestran confirmacion clara.


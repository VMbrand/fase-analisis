# PILOT_PLAN_V1 - Piloto real Maximo Node

Fecha de referencia: 4 de junio de 2026.

Rol: Consultor Fondo Emprender.

Objetivo del documento: definir el primer piloto real de **Maximo Node** para obtener evidencia tecnica, metricas operativas, validacion comercial y carta de intencion para la formulacion de Cognitaria ante Fondo Emprender.

---

## 1. Resumen ejecutivo

El primer piloto real se ejecutara durante **30 dias** con un cliente del segmento **taller mecanico pequeno o mediano**.

La eleccion del segmento taller es estrategica:

- Tiene operacion fisica observable.
- Puede beneficiarse de trazabilidad simple.
- No involucra datos clinicos sensibles.
- Permite probar hardware, backend, dashboard y soporte.
- Produce evidencia visual clara para Fondo Emprender.
- Puede generar carta de intencion B2B con disposicion de pago.

El piloto no implementa IA, voz ni automatizacion autonoma. El objetivo es validar el flujo base:

```text
Maximo Node
  -> evento fisico por boton
  -> WiFi
  -> backend
  -> event-service
  -> MySQL
  -> vista de eventos
  -> feedback del cliente
```

Evento principal:

```text
user.attention_started
```

Uso operativo propuesto:

El tecnico o encargado del taller presiona el boton cuando inicia una atencion, revision, recepcion de vehiculo o actividad definida. El sistema registra el evento y lo muestra en la vista de piloto.

---

## 2. Datos del piloto

| Campo | Definicion |
| --- | --- |
| ID piloto | `PILOT-MN-V1-TALLER-001` |
| Producto | Maximo Node V1 |
| Segmento | Taller mecanico |
| Duracion | 30 dias calendario |
| Modalidad | Piloto tecnico-comercial presencial con seguimiento semanal |
| Cliente objetivo | Taller pequeno/mediano con 2 a 8 operarios |
| Responsable Cognitaria | Gerente / Director de Producto |
| Responsable tecnico | Ingeniero IoT / Backend |
| Responsable cliente | Administrador o jefe de taller |
| Estado inicial | Planeado |

---

## 3. Hipotesis del piloto

### Hipotesis principal

Un taller mecanico puede percibir valor comercial en un dispositivo fisico simple que registre eventos operativos y permita visualizar trazabilidad basica sin depender de procesos manuales.

### Hipotesis secundarias

| Hipotesis | Validacion esperada |
| --- | --- |
| H1 | El usuario entiende el uso del boton en menos de 10 minutos. |
| H2 | El taller genera al menos 30 eventos reales en 30 dias. |
| H3 | La vista de eventos ayuda a explicar trazabilidad operativa. |
| H4 | El cliente identifica al menos 2 mejoras o casos de uso adicionales. |
| H5 | El cliente acepta firmar carta de intencion si el piloto demuestra utilidad. |

---

## 4. Alcance

| Dimension | Incluido | Excluido |
| --- | --- | --- |
| Hardware | 1 Maximo Node con ESP32, boton, LED y montaje basico | Carcasa industrial final |
| Conectividad | WiFi del cliente o red local controlada | MQTT, LTE, BLE |
| Backend | AI Gateway bridge, Event Service, MySQL | Nuevos microservicios |
| Frontend | Vista minima de eventos Maximo Node | Dashboard comercial completo |
| Evento | `user.attention_started` | Voz, audio, IA, diagnosticos |
| Datos | Eventos, fecha, dispositivo, estado, feedback | Datos sensibles de clientes finales |
| Soporte | Instalacion, prueba inicial, seguimiento semanal | Soporte 24/7 |
| Comercial | Entrevista, disposicion de pago, carta de intencion | Contrato SaaS definitivo |

---

## 5. Arquitectura del piloto

```text
Boton fisico
  -> ESP32 / Maximo Node
  -> WiFi
  -> http://<gateway-local>:8087/api/v1/bridge/esp32/events
  -> AI Gateway bridge
  -> Event Service :8082
  -> MySQL maximo_db.events
  -> Frontend jarvis-web / Eventos Maximo Node
```

Reglas tecnicas:

- El ESP32 no llama IA.
- El ESP32 no envia voz.
- El ESP32 no envia credenciales WiFi al backend.
- El evento se registra como JSON.
- El backend asigna timestamp si el ESP32 no lo envia.
- La evidencia se obtiene desde la vista y desde MySQL/API.

---

## 6. Requerimientos previos

### Hardware

| Item | Cantidad | Estado |
| --- | --- | --- |
| ESP32 DevKit V1 | 1 | Requerido |
| Boton fisico | 1 | Requerido |
| LED indicador | 1 | Requerido |
| Cable USB / alimentacion | 1 | Requerido |
| Protoboard o soldadura basica | 1 | Requerido |
| Caja o montaje provisional | 1 | Recomendado |

### Software

| Item | Estado |
| --- | --- |
| Firmware con `user.attention_started` | Listo |
| Backend local | Requerido |
| Event Service | Requerido |
| MySQL | Requerido |
| Vista de eventos | Lista |
| Evidencia del flujo | Lista |

### Documentos

| Documento | Estado |
| --- | --- |
| Consentimiento de piloto | Pendiente |
| Formato entrevista inicial | Pendiente |
| Formato feedback semanal | Pendiente |
| Carta de intencion | Pendiente |
| Acta de cierre | Pendiente |

---

## 7. Cronograma de 30 dias

### Semana 0 - Preparacion

Duracion: 1 a 3 dias antes del inicio.

Actividades:

- Seleccionar taller.
- Realizar entrevista inicial.
- Confirmar responsable del cliente.
- Tomar fotos del punto de instalacion.
- Validar WiFi y energia.
- Preparar consentimiento.
- Preparar Maximo Node.
- Validar flujo local antes de instalar.

Evidencias:

- Registro de entrevista.
- Fotos del lugar.
- Checklist tecnico.
- Consentimiento firmado.

### Semana 1 - Instalacion y adopcion

Actividades:

- Instalar Maximo Node.
- Explicar uso del boton.
- Hacer prueba en vivo.
- Registrar primeros eventos.
- Grabar video corto del flujo.
- Verificar vista de eventos.

Metas:

- 5 eventos reales registrados.
- Usuario entiende el flujo.
- Cero uso de voz o IA.

Evidencias:

- Video ESP32 -> dashboard.
- Captura de eventos.
- Foto del montaje.
- Registro de prueba.

### Semana 2 - Uso operativo

Actividades:

- Monitorear eventos.
- Registrar problemas.
- Hacer llamada o visita corta de seguimiento.
- Preguntar si el evento representa una actividad util.

Metas:

- 10 eventos acumulados.
- 1 feedback operativo.
- 1 mejora identificada.

Evidencias:

- Captura de tabla de eventos.
- Feedback semanal.
- Registro de incidente si existe.

### Semana 3 - Validacion comercial

Actividades:

- Conversar sobre valor percibido.
- Preguntar disposicion de pago.
- Identificar funciones futuras deseadas.
- Validar si el cliente aceptaria plan mensual.

Metas:

- Rango de pago estimado.
- 2 dolores del cliente documentados.
- 2 oportunidades de mejora.

Evidencias:

- Entrevista comercial.
- Tabla de pain points.
- Registro de disposicion de pago.

### Semana 4 - Cierre y carta de intencion

Actividades:

- Presentar resumen del piloto al cliente.
- Mostrar metricas.
- Solicitar carta de intencion.
- Documentar decision posterior.
- Grabar testimonio corto si el cliente acepta.

Metas:

- 30 eventos acumulados o justificacion si hubo menos.
- Carta de intencion firmada o correo formal.
- Acta de cierre.
- Decision: continuar, ajustar o descartar.

Evidencias:

- Carta de intencion.
- Acta de cierre.
- Capturas finales.
- Video demo final.
- Lecciones aprendidas.

---

## 8. Metricas del piloto

| Metrica | Meta 30 dias | Fuente |
| --- | --- | --- |
| Eventos `user.attention_started` registrados | >= 30 | MySQL / Event Service |
| Dias con uso real | >= 10 dias | Eventos por fecha |
| Tiempo de instalacion | <= 90 minutos | Registro tecnico |
| Fallas criticas | 0 | Incidentes |
| Reconexiones o fallas WiFi documentadas | <= 5 o explicadas | Logs / feedback |
| Usuarios capacitados | >= 1 | Acta de instalacion |
| Feedbacks recibidos | >= 3 | Formato semanal |
| Dolores de cliente documentados | >= 3 | Entrevista |
| Mejoras identificadas | >= 2 | Acta de cierre |
| Disposicion de pago estimada | Si/No + rango | Entrevista comercial |
| Carta de intencion | 1 | Documento firmado/correo |

---

## 9. Evidencias requeridas

| Evidencia | Formato | Responsable |
| --- | --- | --- |
| Foto del prototipo instalado | JPG/PNG | Tecnico IoT |
| Video del boton disparando evento | MP4 | Gerente / tecnico |
| Captura dashboard eventos | PNG | Gerente |
| Consulta MySQL/API con eventos | Captura o log | Backend |
| Entrevista inicial | Markdown/PDF | Gerente |
| Feedback semanal | Formulario/Markdown | Soporte |
| Registro de incidentes | Markdown | Tecnico |
| Acta de cierre | PDF/Markdown | Gerente |
| Carta de intencion | PDF firmado o correo | Cliente |
| Testimonio opcional | Video/audio/texto | Cliente |

---

## 10. Preguntas de validacion comercial

### Entrevista inicial

1. Como registran actualmente el inicio de una atencion o servicio?
2. Que informacion se pierde durante el dia?
3. Que tarea administrativa les parece repetitiva?
4. Que tan util seria ver eventos de atencion en una pantalla?
5. Quien seria el usuario principal del sistema?

### Seguimiento semanal

1. El boton fue facil de usar?
2. En que momentos lo usaron realmente?
3. Que evento adicional quisieran registrar?
4. Hubo fallas de conexion o energia?
5. Que cambiaria para hacerlo mas util?

### Cierre comercial

1. El sistema resuelve un problema real o solo es interesante?
2. Lo recomendarian a otro taller?
3. Pagarian por un dispositivo instalado?
4. Pagarian una mensualidad por dashboard, soporte y reportes?
5. Que precio mensual seria razonable?
6. Firmarian una carta de intencion para continuar como cliente piloto?

---

## 11. Carta de intencion - estructura sugerida

La carta debe incluir:

- Nombre del taller.
- Nombre del responsable.
- Identificacion o NIT si aplica.
- Declaracion de participacion en piloto.
- Problema que el piloto busca validar.
- Interes en continuar evaluando o adquirir la solucion si cumple condiciones.
- Condiciones no vinculantes.
- Fecha.
- Firma o correo formal.

Texto base:

```text
Yo, [NOMBRE], en calidad de [CARGO] de [TALLER], manifiesto que he participado o estoy dispuesto a participar en un piloto de Maximo Node / Cognitaria, orientado a registrar eventos operativos mediante un dispositivo IoT conectado a una plataforma local de visualizacion.

La solucion busca mejorar la trazabilidad de actividades del taller y evaluar su utilidad para procesos futuros de reportes, seguimiento y automatizacion.

Esta carta expresa interes preliminar no vinculante en continuar evaluando la solucion y considerar su adquisicion o contratacion si el piloto demuestra utilidad tecnica, operativa y economica.

Fecha:
Nombre:
Firma:
Contacto:
```

---

## 12. Criterios de exito

El piloto se considera exitoso si cumple al menos 7 de 10 criterios:

| Criterio | Meta |
| --- | --- |
| Evento fisico registrado | Boton genera `user.attention_started` |
| Persistencia comprobada | Eventos aparecen en MySQL |
| Visualizacion comprobada | Eventos aparecen en dashboard |
| Uso real | >= 30 eventos o justificacion documentada |
| Adopcion | Usuario entiende uso en <= 10 minutos |
| Feedback | >= 3 feedbacks |
| Dolor validado | >= 3 problemas documentados |
| Valor percibido | Cliente reconoce utilidad |
| Disposicion comercial | Rango de pago o interes expresado |
| Carta de intencion | Carta/correo obtenido |

---

## 13. Riesgos y mitigacion

| Riesgo | Impacto | Mitigacion |
| --- | --- | --- |
| WiFi inestable | Perdida de eventos | Validar red antes, registrar fallas, plan offline futuro |
| Bajo uso del boton | Poca evidencia | Definir momento operativo exacto de uso |
| Cliente no entiende valor | Baja validacion comercial | Explicar trazabilidad y mostrar dashboard |
| Hardware provisional se ve informal | Riesgo de percepcion | Presentarlo como prototipo validable, no producto final |
| Sin carta de intencion | Menor fuerza para Fondo Emprender | Obtener al menos correo formal o testimonio |
| Eventos sin contexto | Datos poco utiles | Registrar manualmente el caso de uso asociado |
| Expectativa de IA inmediata | Desalineacion | Aclarar que piloto V1 valida base IoT/datos |

---

## 14. Entregable final del piloto

Al dia 30 se debe producir:

```text
PILOT-MN-V1-TALLER-001/
  01_consentimiento/
  02_fotos_instalacion/
  03_video_demo/
  04_capturas_dashboard/
  05_eventos_exportados/
  06_feedback_semanal/
  07_entrevista_comercial/
  08_carta_intencion/
  09_acta_cierre/
  10_lecciones_aprendidas/
```

Documento final:

```text
Informe de piloto Maximo Node V1 - Taller
```

Debe incluir:

- resumen,
- problema validado,
- fotos,
- metricas,
- feedback,
- riesgos,
- decision del cliente,
- carta de intencion,
- recomendacion para siguiente fase.

---

## 15. Decision posterior

Al cierre, elegir una de estas rutas:

| Resultado | Decision |
| --- | --- |
| Alta utilidad + carta | Preparar piloto comercial pagado |
| Utilidad media + mejoras claras | Ajustar firmware/dashboard y repetir piloto |
| Baja utilidad pero problema real | Cambiar caso de uso del taller |
| Sin uso ni interes | Descartar segmento o reformular propuesta |

---

## 16. Uso para Fondo Emprender

Este piloto aporta:

- evidencia fisica del prototipo,
- evidencia tecnica del flujo,
- evidencia de mercado,
- evidencia de usuario real,
- metricas de uso,
- validacion de dolor,
- disposicion comercial,
- carta de intencion,
- justificacion de empleo tecnico y soporte,
- soporte para compra de hardware, servidor local y desarrollo.

Mensaje para el gestor:

```text
El piloto demuestra que Cognitaria no es solo una idea de software. Es una unidad productiva que integra hardware IoT, backend, base de datos, dashboard, soporte y validacion comercial en un entorno real.
```


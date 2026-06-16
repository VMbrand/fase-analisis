# Modelo corporativo y ruta Fondo Emprender

Documento base para estructurar la empresa que respalda el MVP tecnico actual.

Fecha de referencia: 2 de junio de 2026.

Este documento no reemplaza la asesoria del gestor SENA, contador, abogado o Camara de Comercio. Su funcion es ordenar el proyecto como una unidad empresarial financiable, con evidencia tangible, nomina formal, activos tecnologicos y ruta de constitucion S.A.S.

---

## 1. Decision estrategica de nombre

### Recomendacion principal

**Cognitaria Systems S.A.S.**

Nombre comercial:

**Cognitaria**

Producto / plataforma:

**Maximo Core**

Dispositivo:

**Maximo Node**

Asistente por vertical:

- **Maximo Home**: hogares y domotica.
- **Maximo Taller**: talleres mecanicos y operaciones tecnicas.
- **Maximo Care**: consultorios y soporte documental privado.

### Por que esta estructura es mas fuerte

El nombre "Maximo" tiene valor emocional y ya esta asociado al prototipo, pero como razon social puede sonar mas personal que empresarial. La recomendacion es conservarlo como nombre de producto, dispositivo o motor interno, y usar una marca corporativa mas amplia para la S.A.S.

**Cognitaria** comunica conocimiento, cognicion, inteligencia aplicada y capacidad de adaptacion. No encierra la empresa en domotica, salud, talleres o asistentes de voz. Permite crecer hacia software, hardware, IA, edge computing, microservicios, automatizacion y consultoria tecnologica.

La arquitectura de marca queda asi:

```text
Cognitaria Systems S.A.S.      Empresa
  -> Cognitaria                Marca comercial
  -> Maximo Core               Plataforma backend/local server
  -> Maximo Node               Hardware ESP32 / edge device
  -> Maximo Home               Vertical hogares
  -> Maximo Taller             Vertical talleres
  -> Maximo Care               Vertical consultorios
```

### Alternativas de nombre

| Nombre | Lectura estrategica | Riesgo |
| --- | --- | --- |
| Cognitaria Systems S.A.S. | Empresa de inteligencia aplicada y sistemas cognitivos | Requiere validacion RUES y SIC |
| Meridio Systems S.A.S. | Orientacion, punto de referencia, tecnologia sobria | Existen usos internacionales similares |
| Maximo Intelligence S.A.S. | Conserva identidad original del prototipo | Puede sonar menos diferencial para B2B |
| Nodo Cognitivo S.A.S. | Explica arquitectura distribuida | Menos elegante como marca premium |
| Cognitiva Edge S.A.S. | IA + edge computing | Mas descriptivo, menos memorable |

### Validaciones obligatorias antes de adoptar el nombre

1. Consultar homonimia en RUES.
2. Consultar marca en la SIC, idealmente en clases relacionadas con software, hardware, SaaS, telecomunicaciones y servicios tecnologicos.
3. Verificar dominios disponibles: `.com`, `.co`, `.ai`, `.tech`.
4. Revisar redes sociales y posibilidad de identidad visual.
5. Validar que la razon social termine con "S.A.S." y que el nombre pueda registrarse ante Camara de Comercio.

Recomendacion: no registrar la S.A.S. antes de confirmar con el gestor SENA si la convocatoria exige que el postulante no tenga persona juridica constituida previamente.

---

## 2. Tesis empresarial

### Que se quiere crear

Una empresa colombiana de base tecnologica que ofrece un **Asistente de IA como Servicio**, compuesto por hardware, software, automatizacion y una capa cognitiva evolutiva.

El objetivo no es vender un asistente tipo Alexa. El objetivo es construir un sistema distribuido que conecte eventos fisicos, datos operativos, backend local, base de datos, dashboard, automatizaciones y modelos de IA.

### Que se vende

Cognitaria vendera una solucion integrada compuesta por:

- Dispositivo fisico instalado en el entorno del cliente.
- Servidor local o gateway local para operar con baja latencia y control de datos.
- Plataforma web / dashboard.
- API backend.
- Registro y trazabilidad de eventos.
- Suscripcion SaaS por uso de plataforma.
- Modulos de IA futuros por vertical.
- Soporte tecnico, parametrizacion e instalacion.

### Por que existe una oportunidad

Las pequenas empresas, profesionales independientes y hogares tienen procesos fisicos que todavia no se conectan de forma inteligente con software. Existen herramientas de IA genericas, pero no resuelven la integracion local con sensores, actuadores, reglas de negocio, privacidad, instalacion y soporte.

Cognitaria se posiciona como integrador local de IA, IoT y automatizacion. Su valor esta en convertir modelos fundacionales y software distribuido en soluciones operativas reales.

### Como se diferencia

| Solucion generica | Cognitaria |
| --- | --- |
| Chatbot aislado | Sistema fisico + backend + dashboard + IA futura |
| Domotica cerrada | Hardware personalizable y backend propio |
| IA sin contexto local | Eventos, memoria, reglas y datos del cliente |
| Software sin instalacion | Soporte tecnico y despliegue en campo |
| Dependencia de una API | Arquitectura multiproveedor y local-first |

---

## 3. Enfoque Fondo Emprender

### Lectura estrategica de Fondo Emprender

Fondo Emprender del SENA financia iniciativas empresariales con capital semilla para creacion y puesta en marcha de empresas, con enfasis en innovacion, sostenibilidad, impacto y generacion de empleo formal.

La ruta oficial contempla:

1. Presentacion de la idea ante un Centro de Desarrollo Empresarial SENA - SBDC.
2. Verificacion de requisitos del emprendedor.
3. Asignacion de gestor para formular y registrar el plan de negocio.
4. Evaluacion de viabilidad.
5. Aprobacion de recursos.
6. Contrato de cooperacion empresarial.
7. Formalizacion y puesta en marcha.
8. Seguimiento con indicadores de ventas, empleos y utilidad.
9. Posible condonacion si se cumplen las metas pactadas.

### Que debe probar este proyecto

Para ser financiable, el proyecto debe demostrar:

- Problema real y cliente identificable.
- Producto minimo funcional.
- Diferenciacion tecnologica.
- Potencial de mercado.
- Modelo de ingresos recurrentes.
- Capacidad operativa.
- Equipo minimo formal.
- Uso claro del capital semilla.
- Proyecciones financieras coherentes.
- Riesgos identificados y mitigados.
- Evidencia tecnica tangible.

### Tesis para Fondo Emprender

**Cognitaria Systems S.A.S. solicita capital semilla para formalizar una empresa de base tecnologica que comercializa soluciones de automatizacion inteligente mediante hardware IoT, servidor local, backend de microservicios y plataforma SaaS, orientada inicialmente a hogares, talleres mecanicos y consultorios profesionales.**

El capital semilla se destinara a convertir el MVP actual en un producto comercial instalable, con soporte tecnico, infraestructura local, documentacion, pruebas piloto y generacion inicial de empleo formal.

---

## 4. Evidencia tangible que se debe documentar

### Evidencia informatica ya existente

El repositorio actual funciona como activo tecnologico inicial de la futura empresa.

Activos existentes:

- Backend Java 21 / Spring Boot.
- Servicios desacoplados: device-service, event-service, automation-service, ai-service, ai-gateway.
- MySQL y Docker Compose.
- Frontend web local.
- Firmware ESP32.
- Simulador de eventos.
- Documentacion tecnica en `docs/` y `context/`.
- Contratos JSON.
- Estado MVP #1 validado.
- Ruta MVP #2 hacia capa cognitiva.

### Evidencia fisica a construir o anexar

Para fortalecer la postulacion, se recomienda producir estos anexos:

| Evidencia | Estado | Responsable |
| --- | --- | --- |
| Prototipo ESP32 funcional | Parcial / en desarrollo | Tecnico IoT |
| Video de evento ESP32 -> backend -> dashboard | Pendiente | Gerente / tecnico |
| Fotografias del circuito | Pendiente | Tecnico IoT |
| Diagrama electrico basico | Pendiente | Tecnico IoT |
| Manual de instalacion MVP | Pendiente | Backend / soporte |
| Demo local con Docker | Parcial | Backend |
| Dashboard de eventos | Parcial | Backend / frontend |
| Documento de arquitectura | Existente | Gerente / backend |
| Matriz de riesgos | Pendiente | Gerente |
| Cotizaciones de componentes | Pendiente | Gerente |
| Cartas de intencion de clientes piloto | Pendiente | Comercial |

### Evidencia comercial minima

Antes de presentar formalmente, se debe conseguir:

- 1 taller mecanico interesado en piloto.
- 1 hogar o usuario residencial interesado.
- 1 profesional independiente o consultorio interesado.
- Registro de entrevistas de validacion.
- Problemas detectados por segmento.
- Disposicion preliminar de pago.
- Cotizaciones de hardware y servidor local.

### Evidencia de datos y aprendizaje

Ademas del codigo y el prototipo fisico, el proyecto debe demostrar que esta construyendo una base de conocimiento propia. Esta base es importante porque convierte cada piloto, entrevista, evento de dispositivo, solicitud de cliente y ajuste tecnico en informacion reutilizable para mejorar el producto.

Evidencias recomendadas:

| Evidencia | Que demuestra | Uso empresarial |
| --- | --- | --- |
| Registro de entrevistas | Comprension del cliente real | Validacion de mercado |
| Registro de pilotos | Trazabilidad de despliegues | Soporte y mejora continua |
| Historial de eventos IoT | Datos reales de operacion | Automatizacion y analitica |
| Feedback del usuario | Aprendizaje sobre necesidades | Priorizacion comercial |
| Base de conocimiento tecnica | Reutilizacion del aprendizaje interno | Escalabilidad operativa |
| Dataset anonimo de patrones | Preparacion ML futura | Diferenciacion tecnologica |
| Auditoria de acciones | Seguridad y control | Confianza y cumplimiento |

---

## 5. Activo productivo principal

### Que se considera "tangible" para el plan

El activo tangible no es solo el codigo. La unidad productiva esta compuesta por:

```text
Codigo fuente
  + firmware ESP32
  + backend local
  + base de datos
  + dashboard
  + servidor local
  + dispositivo fisico
  + documentacion
  + metodologia de instalacion
  + soporte comercial
= producto vendible
```

### Servidor local tangible

El servidor local sera presentado como el componente fisico central de despliegue para clientes que requieren privacidad, continuidad operativa o baja dependencia de internet.

Opciones posibles:

- Mini PC local.
- Raspberry Pi o alternativa equivalente, si el rendimiento alcanza.
- Equipo x86 compacto para Docker.
- Servidor local del cliente con instalacion controlada.

Funcion:

- Ejecutar backend.
- Persistir eventos.
- Conectar dispositivos ESP32.
- Ejecutar dashboard.
- Integrarse en el futuro con Ollama u otros modelos locales.
- Sincronizar con nube cuando aplique.

### Por que esto ayuda a Fondo Emprender

El proyecto deja de ser solo software y se convierte en una solucion productiva instalable. Esto facilita justificar:

- Compra de equipos.
- Compra de componentes.
- Mano de obra tecnica.
- Soporte.
- Instalaciones piloto.
- Desarrollo de producto.
- Empleo formal.

### Diferencia entre codigo, hardware, servidor local y datos

Para presentar correctamente el proyecto ante Fondo Emprender, no se debe mezclar todo bajo la palabra "tecnologia". Cada componente cumple una funcion productiva diferente.

| Componente | Que es | Como se presenta ante Fondo Emprender | Evidencia tangible |
| --- | --- | --- | --- |
| Codigo fuente | Propiedad intelectual tecnica del producto | Activo de software que permite operar, vender y escalar la solucion | Repositorio, APIs, dashboard, pruebas, documentacion |
| Firmware ESP32 | Software embebido del dispositivo | Capa que conecta sensores fisicos con eventos JSON | Codigo, video de funcionamiento, serial logs |
| Hardware | Dispositivo fisico instalado | Producto tangible que se entrega o arrienda al cliente | ESP32, sensores, carcasa, fotos, diagrama electrico |
| Servidor local | Nodo de operacion en sitio | Infraestructura productiva para ejecutar backend, base de datos y dashboard | Mini PC, Docker, demo local, manual de instalacion |
| Base de datos | Memoria operacional y comercial | Activo de informacion para trazabilidad, soporte, analitica y aprendizaje | Esquema SQL, tablas, backups, politicas de acceso |
| Datos anonimizados | Insumo de analitica y ML | Base para mejorar automatizaciones y adaptar el servicio por vertical | Diccionario de datos, datasets, metricas |
| Seguridad | Control de acceso y confianza | Condicion habilitante para operar con clientes y datos sensibles | Roles, tokens, auditoria, politica de datos |

La empresa debe explicar que el valor no esta en una sola pieza. El valor esta en la integracion controlada:

```text
Hardware captura eventos
  -> Firmware convierte senales fisicas en JSON
  -> Servidor local recibe y procesa
  -> Base de datos guarda trazabilidad
  -> Dashboard muestra informacion
  -> Automatizacion ejecuta reglas
  -> IA futura aprende patrones permitidos
  -> Cliente recibe una solucion adaptable
```

### La base de datos como activo estrategico

La base de datos no debe verse solo como almacenamiento tecnico. Debe presentarse como el sistema de memoria empresarial y operacional de Cognitaria.

Su funcion sera guardar:

- Datos de clientes y pilotos.
- Dispositivos instalados.
- Eventos fisicos.
- Estados del sistema.
- Reglas de automatizacion.
- Feedback de usuarios.
- Problemas recurrentes.
- Decisiones tecnicas.
- Evidencias para Fondo Emprender.
- Datos anonimizados para analitica futura.

Esto fortalece la postulacion porque demuestra que la empresa no solo instala hardware, sino que construye un sistema que aprende del mercado y mejora su oferta con datos reales.

Documento tecnico asociado:

- `docs/ARQUITECTURA_DATOS_APRENDIZAJE_COGNITARIA.md`

---

## 6. Modelo de negocio

### Lineas de ingreso

1. **Venta de hardware inicial**
   - Dispositivo ESP32.
   - Sensores.
   - Relays.
   - Carcasa.
   - Instalacion.
   - Configuracion.

2. **Venta o arriendo de servidor local**
   - Mini servidor preconfigurado.
   - Docker stack.
   - Dashboard.
   - Base de datos local.

3. **Suscripcion SaaS**
   - Acceso a plataforma.
   - Soporte.
   - Actualizaciones.
   - Historial de eventos.
   - Automatizaciones.

4. **Consumo de IA futuro**
   - Bolsa mensual.
   - Cobro por excedentes.
   - Modulos premium.
   - IA local privada.

5. **Servicios profesionales**
   - Instalacion.
   - Parametrizacion.
   - Capacitacion.
   - Integraciones.

### Paquetes iniciales

| Plan | Cliente | Incluye | Ingreso esperado |
| --- | --- | --- | --- |
| Maximo Home | Hogares | 1 nodo, dashboard, reglas basicas | Hardware + suscripcion baja |
| Maximo Taller | Taller mecanico | Eventos, reportes, dashboard operativo | Hardware + SaaS profesional |
| Maximo Care | Consultorio | Registro privado, notas, control de acceso | SaaS profesional + privacidad |
| Maximo Business | Pyme | Varios nodos, servidor local, soporte | Implementacion + mensualidad |

### Modelo financiero base

Para Fondo Emprender, se debe construir un archivo financiero separado con:

- Costo por unidad de hardware.
- Costo de servidor local.
- Costo de instalacion.
- Salarios y prestaciones.
- Licencias o herramientas.
- Hosting o infraestructura.
- Marketing inicial.
- Ventas proyectadas.
- Punto de equilibrio.
- Flujo de caja a 12 y 24 meses.
- Margen bruto por linea.
- Meta de clientes piloto.

---

## 7. Nomina inicial y empleos formales

### Estructura minima recomendada

```text
Gerente General / Director de Producto
  -> Ingeniero Backend / Cloud
  -> Tecnico IoT / Instalacion
  -> Soporte Tecnico / Comercial
```

### Empleo 1: Gerente General / Director de Producto

Responsabilidades:

- Direccion de la S.A.S.
- Relacion con SENA, gestores, clientes y aliados.
- Priorizacion del producto.
- Validacion comercial.
- Gestion financiera.
- Roadmap.
- Cumplimiento y proteccion de datos.

Justificacion:

Este cargo convierte el proyecto tecnico en empresa. Asegura direccion, ventas, gestion del capital semilla y seguimiento de indicadores.

### Empleo 2: Ingeniero Backend / Cloud

Responsabilidades:

- Desarrollo Java 21 / Spring Boot.
- APIs REST.
- Microservicios.
- MySQL.
- Docker.
- Seguridad.
- Observabilidad.
- Integracion futura con IA.

Justificacion:

El backend es el nucleo de desacople entre hardware, dashboard, datos e IA. Sin este cargo, el producto no puede escalar ni mantenerse.

### Empleo 3: Tecnico IoT / Instalacion

Responsabilidades:

- Ensamble de dispositivos.
- Instalacion en campo.
- Pruebas electricas.
- Soporte de sensores, relays, OLED, audio futuro.
- Diagnostico de fallas.
- Inventario tecnico.

Justificacion:

El valor diferencial esta en llevar la IA al mundo fisico. Este cargo permite convertir el software en producto instalado.

### Empleo 4: Soporte Tecnico / Comercial

Responsabilidades:

- Atencion al cliente.
- Seguimiento posventa.
- Capacitacion.
- Levantamiento de necesidades.
- Renovacion de suscripciones.
- Soporte nivel 1.

Justificacion:

El modelo SaaS necesita retencion, acompaniamiento y validacion comercial continua.

### Recomendacion de postulacion

Si el presupuesto inicial es limitado, formular con 3 empleos directos y proyectar el cuarto en fase de crecimiento. Si la convocatoria permite mayor asignacion por mas empleos formales, formular 4 empleos desde el inicio, pero con una proyeccion financiera realista.

---

## 8. Ruta de constitucion S.A.S.

### Advertencia operativa

Antes de constituir la S.A.S., confirmar con el gestor SENA el momento correcto. Fondo Emprender suele orientarse a creacion y puesta en marcha de empresa, y puede exigir que el emprendedor no tenga persona juridica previamente constituida para ciertas lineas.

### Documentos societarios a preparar

1. Nombre propuesto.
2. Consulta de homonimia.
3. Actividad economica CIIU.
4. Objeto social.
5. Documento privado de constitucion.
6. Estatutos.
7. Capital autorizado, suscrito y pagado.
8. Representante legal.
9. Accionistas.
10. Domicilio.
11. Registro mercantil.
12. RUT.
13. Cuenta bancaria.
14. Resolucion de facturacion.
15. Politica de tratamiento de datos personales.
16. Contratos base de servicio.

### Objeto social sugerido

La sociedad tendra como objeto principal el desarrollo, integracion, comercializacion, implementacion, soporte y mantenimiento de soluciones tecnologicas basadas en software, hardware, internet de las cosas, inteligencia artificial, automatizacion, analitica de datos, edge computing, plataformas SaaS, aplicaciones web y moviles, servidores locales, sistemas embebidos, consultoria tecnologica, capacitacion, instalacion de dispositivos electronicos, integracion de APIs y servicios asociados.

La sociedad podra realizar cualquier actividad comercial o civil licita relacionada directa o indirectamente con su objeto principal.

### CIIU tentativos

Validar con contador o Camara de Comercio:

- 6201: Actividades de desarrollo de sistemas informaticos.
- 6202: Actividades de consultoria informatica.
- 6209: Otras actividades de tecnologia de informacion.
- 6311: Procesamiento de datos, alojamiento y actividades relacionadas.
- 7110 o similares solo si aplica diseno tecnico especializado.
- Codigos de comercio/instalacion electronica si se comercializa hardware de forma directa.

---

## 9. Cumplimiento y datos personales

### Principios obligatorios

La empresa debe operar con una politica de proteccion de datos alineada con la Ley 1581 de 2012 y el Decreto 1377 de 2013.

Implicaciones para el producto:

- Consentimiento informado.
- Finalidad clara del tratamiento.
- Minimizar datos recolectados.
- Permitir conocer, actualizar y rectificar datos.
- Controlar acceso por roles.
- Cifrado de datos sensibles.
- Registro de auditoria.
- Contratos con encargados de tratamiento.
- Separacion por cliente.
- Prohibicion de enviar datos sensibles a proveedores IA sin autorizacion.

### Riesgo especial en Maximo Care

El vertical de consultorios debe manejarse con mayor prudencia. El sistema no debe diagnosticar ni sustituir al profesional. Debe presentarse como asistente documental, organizador de contexto y herramienta de productividad privada.

---

## 10. Roadmap empresarial y tecnico

### Fase 0: Preparacion Fondo Emprender

Objetivo:

Preparar plan de negocio, evidencia, pilotos y documentos de postulacion.

Entregables:

- Este documento corporativo.
- Pitch deck.
- Modelo financiero.
- Video demo.
- Prototipo fisico documentado.
- Cotizaciones.
- Entrevistas de validacion.
- Cartas de intencion.
- Roadmap tecnico.

### Fase 1: MVP comercial instalable

Objetivo:

Producto minimo vendible con hardware, servidor local, backend, dashboard y soporte.

Entregables:

- Maximo Node v1.
- Maximo Core local.
- Dashboard.
- Manual de instalacion.
- Contrato de servicio.
- 3 pilotos.

### Fase 2: Plataforma SaaS

Objetivo:

Escalar clientes, multiusuario, control de planes y suscripciones.

Entregables:

- Gestion de clientes.
- Roles.
- Facturacion.
- Planes.
- Monitoreo.
- Backups.
- Seguridad reforzada.

### Fase 3: IA verticalizada

Objetivo:

Integrar OpenAI, Gemini, Ollama, Llama, DeepSeek o Qwen desde backend, nunca directo desde ESP32.

Entregables:

- AI Gateway.
- Proveedor multiproveedor.
- Memoria.
- Herramientas seguras.
- Resumenes y reportes por vertical.

### Fase 4: Sistema distribuido autonomo

Objetivo:

Evolucionar hacia microservicios, MQTT, agentes IA, voz, audio I2S, edge computing y automatizaciones inteligentes.

Entregables:

- MQTT broker.
- WebSocket.
- Agentes por dominio.
- Audio I2S.
- Automatizaciones aprobadas.
- Observabilidad.
- Despliegue cloud / local hibrido.

---

## 11. Matriz de documentos para presentar

| Documento | Objetivo | Prioridad |
| --- | --- | --- |
| Plan de negocio Fondo Emprender | Documento central de postulacion | Alta |
| Modelo financiero | Viabilidad, punto de equilibrio y uso de recursos | Alta |
| Pitch deck | Presentacion ejecutiva | Alta |
| Video demo MVP | Evidencia tangible del avance | Alta |
| Arquitectura tecnica | Demostrar escalabilidad y diferenciacion | Alta |
| Cotizaciones | Sustentar presupuesto | Alta |
| Cartas de intencion | Validar mercado | Alta |
| Politica de datos personales | Mitigar riesgo legal | Media |
| Manual de instalacion | Mostrar capacidad operativa | Media |
| Contrato SaaS | Preparar comercializacion | Media |
| Roadmap IA | Mostrar escalabilidad futura | Media |
| Identidad de marca | Logo, colores, propuesta visual | Media |

---

## 12. Pitch base

**Cognitaria Systems S.A.S. desarrolla Maximo Core, una plataforma colombiana de automatizacion inteligente que conecta dispositivos fisicos, servidores locales, backend de microservicios y modelos de inteligencia artificial para transformar eventos del mundo real en acciones, reportes y decisiones.**

El primer producto se implementa en hogares, talleres mecanicos y consultorios, con hardware propio basado en ESP32, dashboard local y suscripcion SaaS. La empresa solicita capital semilla para formalizar la S.A.S., fortalecer el MVP, producir pilotos comerciales, adquirir equipos, contratar personal tecnico y generar empleo formal.

---

## 13. Uso sugerido del capital semilla

Categorias:

- Nomina formal inicial.
- Componentes electronicos.
- Mini servidores locales.
- Herramientas de desarrollo.
- Pruebas piloto.
- Diseno de carcasa.
- Registro mercantil y gastos legales.
- Politicas de datos y contratos.
- Marketing inicial.
- Dominio, marca y sitio web.
- Equipos de computo.
- Infraestructura cloud controlada.

No se debe presentar el capital como gasto generico. Cada rubro debe conectarse con una meta:

- Construir prototipos.
- Instalar pilotos.
- Contratar equipo.
- Vender suscripciones.
- Medir traccion.
- Alcanzar punto de equilibrio.

---

## 14. Proximos documentos a crear

1. `docs/MODELO_FINANCIERO_FONDO_EMPRENDER.md`
2. `docs/PITCH_DECK_FONDO_EMPRENDER.md`
3. `docs/VALIDACION_MERCADO_PILOTOS.md`
4. `docs/IDENTIDAD_MARCA_COGNITARIA.md`
5. `docs/ANEXOS_TECNICOS_DEMO_MVP.md`

---

## 15. Fuentes base consultadas

- Fondo Emprender SENA: https://www.fondoemprender.com/SitePages/FondoEmprender.aspx
- Fondo Emprender - definicion: https://www.fondoemprender.com/SitePages/FondoEmprenderFE.aspx
- Paso a paso Fondo Emprender: https://www.fondoemprender.com/SitePages/FondoEmprenderQuienesPuedenSer.aspx
- Modelo de emprendimiento SENA: https://fondoemprender.com/DOCSContenido/Modelo%20de%20emprendimiento%20SENA.pdf
- Ley 1258 de 2008, S.A.S.: https://normas.cra.gov.co/gestor/docs/ley_1258_2008.htm
- Proteccion de datos personales, MinCIT: https://www.mincit.gov.co/minindustria/estrategia-transversal/regulacion/proteccion-de-datos-personales
- Consulta de nombre / homonimia CCB: https://www.ccb.org.co/es/servicios/crea-tu-empresa/constituye-tu-empresa/consulta-de-nombre

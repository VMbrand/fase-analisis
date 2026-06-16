# FE-001 Plan de negocio Cognitaria

## Metadatos

- ID documental: FE-001
- Dominio CKS: 08_FONDO_EMPRENDER
- Fecha de creacion: 2026-06-03
- Ultima actualizacion: 2026-06-03
- Version: v01
- Estado: Borrador
- Responsable principal: Consultor Fondo Emprender
- Corresponsables: Arquitecto Empresarial, CFO, Estratega Comercial, Product Manager, CTO
- Confidencialidad: Interno / Presentacion Fondo Emprender

## Referencias oficiales consultadas

- Fondo Emprender SENA: `https://www.fondoemprender.com/SitePages/FondoEmprender.aspx`
- Ruta Emprendedora SENA: `https://www.fondoemprender.com/SitePages/RutaEmprendedora.aspx`
- Requisitos Fondo Emprender: `https://www.fondoemprender.com/SitePages/FondoEmprenderRequisitos.aspx`
- Requisitos generales: validar siempre con gestor SENA, convocatoria vigente y plataforma Fondo Emprender antes de radicar.

## 1. Resumen ejecutivo

Cognitaria Systems S.A.S. es una empresa tecnologica colombiana proyectada para desarrollar **Maximo Core**, una plataforma de memoria operacional e inteligencia aplicada que conecta hardware, software, personas, procesos empresariales y modelos de IA para transformar eventos del mundo real en automatizaciones, conocimiento y decisiones.

El producto inicial se compone de:

- **Maximo Core**: plataforma backend/web para registrar eventos, coordinar procesos, generar trazabilidad y habilitar automatizaciones.
- **Maximo Node**: dispositivo IoT edge para capturar senales fisicas, operar en campo y conectar el entorno real con la plataforma.
- **Modulos por vertical**: Maximo Home, Maximo Taller y Maximo Care como rutas comerciales iniciales.

La oportunidad esta en pequenas empresas, profesionales independientes y unidades operativas que necesitan digitalizar eventos fisicos, reducir trabajo manual, mejorar trazabilidad y preparar sus procesos para IA sin depender de soluciones genericas, costosas o desconectadas del entorno local.

La solicitud a Fondo Emprender se orienta a financiar validacion comercial, desarrollo de producto, hardware inicial, infraestructura, formalizacion empresarial, generacion de empleo y ejecucion de pilotos.

## 2. Problema

Muchas micro, pequenas empresas y profesionales independientes en Colombia operan con procesos fisicos desconectados de los sistemas digitales. La informacion se pierde en conversaciones, notas manuales, hojas de calculo, dispositivos aislados o memoria personal del trabajador.

Dolores identificados:

| Dolor | Consecuencia |
|---|---|
| Eventos fisicos no registrados | Perdida de trazabilidad y decisiones reactivas |
| Procesos manuales repetitivos | Alto consumo de tiempo y errores |
| Herramientas digitales desconectadas | Doble digitacion y baja adopcion |
| Falta de memoria operacional | El negocio depende de personas especificas |
| IA generica sin contexto operativo | Respuestas utiles pero no accionables |
| Bajo acceso a automatizacion local | Barrera tecnica y economica |

Problema formulado:

> Las pequenas operaciones necesitan convertir eventos reales de su entorno en informacion, automatizaciones y conocimiento, pero no cuentan con una plataforma integrada de hardware, software, trazabilidad e IA progresiva que sea viable para su tamano y contexto.

## 3. Solucion

Cognitaria propone Maximo Core como una plataforma modular que conecta:

- Dispositivos IoT.
- Backend de eventos.
- Dashboard web.
- Memoria operacional.
- Automatizaciones gobernadas.
- IA progresiva.
- Evidencias y auditoria.

Funcionamiento base:

1. Maximo Node captura una senal o evento fisico.
2. Event Domain normaliza el evento.
3. Cognitaria Core valida contexto, politicas y trazabilidad.
4. Automation Domain ejecuta acciones autorizadas.
5. Knowledge Domain conserva aprendizaje y evidencia.
6. AI Domain aporta clasificacion, resumen o recomendacion cuando sea seguro.

## 4. Propuesta de valor

### Para clientes

- Convertir eventos fisicos en informacion util.
- Automatizar tareas repetitivas sin perder control humano.
- Tener trazabilidad de operaciones, decisiones y evidencias.
- Empezar con tecnologia local y escalar a IA progresiva.
- Reducir dependencia de procesos informales.
- Obtener una solucion adaptable por vertical.

### Diferenciadores

| Diferenciador | Valor |
|---|---|
| Hardware + software + IA progresiva | No es solo app ni solo asistente IA |
| Memoria operacional | El sistema conserva hechos, decisiones y aprendizajes |
| Seguridad por diseno | El dispositivo no llama proveedores IA ni expone secretos |
| Arquitectura modular | Preparada para crecer sin rehacer el producto |
| Enfoque local colombiano | Instalacion, soporte y casos de uso cercanos al mercado |
| Trazabilidad documental | Alineacion con pilotos, evidencia y Fondo Emprender |

## 5. Mercado

### Segmentos iniciales

| Segmento | Necesidad | Producto inicial |
|---|---|---|
| Hogares tecnificados | Automatizacion local, alertas, asistente contextual | Maximo Home |
| Talleres mecanicos y operaciones tecnicas | Registro de eventos, ordenes, alertas, trazabilidad | Maximo Taller |
| Consultorios y profesionales independientes | Memoria documental, seguimiento, asistencia administrativa | Maximo Care |

### Cliente objetivo inicial

Pequenas organizaciones o profesionales con:

- Operaciones fisicas recurrentes.
- Necesidad de registro y trazabilidad.
- Dolor por procesos manuales.
- Disposicion a pagar por instalacion, soporte y suscripcion.
- Interes en IA aplicada, pero con control y privacidad.

### Estrategia de entrada

1. Validar 3 verticales con entrevistas.
2. Seleccionar la vertical con mayor dolor, menor friccion legal y mejor disposicion de pago.
3. Ejecutar 2 a 3 pilotos controlados.
4. Convertir pilotos exitosos en cartas de intencion, testimonios y primeros contratos.
5. Escalar comercialmente con paquetes estandarizados.

## 6. Validacion

### Estado actual

| Tipo de validacion | Estado | Evidencia disponible |
|---|---|---|
| Prototipo tecnico | Parcial | Codigo backend/frontend/ESP32, Docker, docs tecnicos |
| Arquitectura | Avanzada documental | CKS, Cognitaria Core DDD, Maximo Node IoT |
| Mercado | Pendiente fuerte | Falta entrevistas estructuradas |
| Cartas de intencion | Pendiente | Falta obtener firmas o correos formales |
| Pilotos | Pendiente | Falta plan, instalacion y resultados |
| Modelo financiero | Preliminar | Falta cotizaciones y cifras validadas |

### Validacion requerida antes de presentacion fuerte

- Minimo 9 entrevistas: 3 Home, 3 Taller, 3 Care/profesionales.
- Minimo 3 cartas de intencion.
- Minimo 1 piloto funcional documentado.
- Video demo tecnico de 2 a 5 minutos.
- Cotizaciones de hardware, hosting, desarrollo, formalizacion y nomina.
- BOM de Maximo Node.
- Flujo de caja validado con contador o gestor.

## 7. Entrevistas

Objetivo: demostrar que el problema existe, que el cliente lo reconoce, que el caso de uso es prioritario y que hay disposicion de pago.

Plan minimo:

| Vertical | Entrevistas minimas | Perfil |
|---|---:|---|
| Home | 3 | Hogares interesados en automatizacion o seguridad |
| Taller | 3 | Talleres mecanicos, tecnicos o negocios operativos |
| Care | 3 | Consultorios, terapeutas, profesionales independientes |

Preguntas clave:

1. Que proceso fisico o repetitivo le genera perdida de tiempo?
2. Que informacion se pierde hoy?
3. Como registra eventos, tareas o decisiones?
4. Que costo tiene el problema?
5. Que automatizacion le seria util?
6. Que datos considera sensibles?
7. Pagaria instalacion y mensualidad por una solucion integrada?

## 8. Cartas de intencion

Objetivo: demostrar interes comercial no vinculante.

Contenido recomendado:

- Identificacion del cliente o prospecto.
- Problema que desea resolver.
- Interes en evaluar Maximo Core / Maximo Node.
- Alcance preliminar del piloto.
- Condicion no vinculante.
- Autorizacion de uso como evidencia ante Fondo Emprender, si el cliente acepta.

Meta antes de radicar:

- 3 cartas firmadas o correos formales.
- Al menos 1 carta de la vertical prioritaria.

## 9. Pilotos

### Piloto 1 recomendado: Maximo Taller

Razon: combina evento fisico, trazabilidad operativa y menor riesgo regulatorio que salud.

Objetivo:

Validar que Maximo Node y Maximo Core pueden registrar eventos operativos, generar trazabilidad y entregar valor visible en un proceso tecnico real.

Criterios de exito:

| Criterio | Meta |
|---|---|
| Instalacion funcional | Nodo conectado y reportando heartbeat |
| Registro de eventos | Minimo 30 eventos documentados |
| Disponibilidad piloto | 80% o superior durante ventana de prueba |
| Feedback usuario | Entrevista de cierre completada |
| Valor percibido | Cliente identifica al menos 2 beneficios |

### Piloto 2: Maximo Home

Objetivo:

Validar experiencia de instalacion, configuracion WiFi y eventos basicos en entorno residencial.

### Piloto 3: Maximo Care controlado

Objetivo:

Validar memoria documental administrativa sin diagnostico, sin decisiones clinicas y con consentimiento de datos.

## 10. Modelo de ingresos

Modelo mixto:

| Concepto | Descripcion |
|---|---|
| Instalacion inicial | Configuracion de Maximo Node, backend, dashboard y parametrizacion |
| Suscripcion mensual | Uso de plataforma, soporte basico, actualizaciones |
| Soporte avanzado | Bolsa de horas o plan premium |
| Modulos IA | Funcionalidades de clasificacion, resumen o recomendacion futuras |
| Hardware adicional | Nodos, sensores o actuadores por caso de uso |

Paquetes preliminares:

| Paquete | Cliente | Instalacion sugerida | Mensualidad sugerida |
|---|---|---:|---:|
| Piloto | Cliente validacion | COP 0 - 800.000 | COP 0 - 200.000 |
| Base | Microempresa/hogar | COP 1.500.000 - 2.500.000 | COP 250.000 - 450.000 |
| Pro | Taller/profesional | COP 2.500.000 - 4.500.000 | COP 450.000 - 900.000 |
| Enterprise inicial | Pyme con varias sedes | A cotizar | COP 1.500.000+ |

Estas cifras son preliminares y deben validarse con entrevistas, costos reales y cotizaciones.

## 11. Inversion solicitada

La inversion debe financiar la puesta en marcha, no solo desarrollo tecnico.

Rubros:

- Talento humano.
- Desarrollo de software.
- Hardware y prototipos.
- Equipos de computo.
- Infraestructura cloud/local.
- Legal y formalizacion.
- Comercial y marketing.
- Pilotos.
- Seguridad, datos y cumplimiento.
- Operacion administrativa.

Monto preliminar de trabajo:

> COP 200.000.000 como escenario base de planeacion, sujeto a topes, convocatoria vigente, validacion del gestor SENA y estructura financiera final.

## 12. Generacion de empleo

Meta preliminar 12-18 meses:

| Cargo | Tipo | Momento | Justificacion |
|---|---|---|---|
| Gerente / Product Manager | Directo | Mes 1 | Direccion, producto, clientes, Fondo Emprender |
| Desarrollador backend/fullstack | Directo | Mes 2 | Plataforma Maximo Core |
| Ingeniero IoT / Electronico | Directo | Mes 3 | Maximo Node, firmware, pilotos |
| Comercial / Customer Success | Directo | Mes 6 | Ventas, pilotos, soporte |
| Auxiliar administrativo/soporte | Directo o parcial | Mes 9 | Operacion, documentacion, seguimiento |

Meta: 4 a 5 empleos directos progresivos, mas servicios indirectos en diseno, contabilidad, legal, manufactura, instalacion y marketing.

## 13. Riesgos y mitigaciones

| Riesgo | Impacto | Mitigacion |
|---|---|---|
| Falta de validacion comercial | Alto | Ejecutar entrevistas y cartas antes de radicar |
| Hardware inestable en campo | Alto | Pilotos controlados y versionamiento de Maximo Node |
| Costos superiores a lo estimado | Alto | Cotizaciones y margen de contingencia |
| Riesgos de datos personales | Critico | Politicas, consentimiento y minimizacion de datos |
| IA prematura o riesgosa | Alto | IA progresiva, no decisiones criticas iniciales |
| Baja adopcion del cliente | Alto | Vertical prioritaria y UX simple |
| Dependencia de fundador | Medio | Documentacion CKS, procesos y contrataciones |
| Escalabilidad tecnica insuficiente | Alto | Arquitectura DDD, Device Domain, Event Domain y Core separados |

## 14. Estado de preparacion

Cognitaria tiene una base tecnica y estrategica fuerte, pero todavia necesita evidencia comercial y financiera para presentacion robusta.

Prioridad inmediata:

1. Entrevistas.
2. Cartas de intencion.
3. Piloto documentado.
4. Cotizaciones.
5. Flujo de caja validado.
6. Formalizacion legal segun recomendacion del gestor.

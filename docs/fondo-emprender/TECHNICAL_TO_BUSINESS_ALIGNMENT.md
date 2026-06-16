# Technical to Business Alignment - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Estado: alineacion producto-negocio basada en evidencia disponible

## 1. Proposito

Explicar como los componentes tecnicos de Cognitaria se conectan con evidencia
de negocio, validacion comercial y pitch, sin presentar diseños, seeds o
prototipos parciales como capacidades productivas validadas.

Este documento separa:

- estado actual comprobable en repositorio;
- MVP P0 que debe demostrarse;
- vision futura condicionada a evidencia.

## 2. Estado actual resumido

- El MVP tecnico esta clasificado como `BLOCKED`.
- No hay build backend reproducible validado.
- No hay build frontend vigente validado en esta fase.
- El firmware tiene una compilacion historica reportada, no revalidada en la
  fase actual.
- Docker y los dos Compose no estan validados.
- No se ha validado de extremo a extremo ESP32 -> backend -> MySQL -> frontend.
- El dashboard usa principalmente seeds.
- Heartbeat del bridge no es durable.
- Conversation API tiene persistencia MySQL, pero identidad insegura y sin
  tenant.
- AI Gateway esta documentado como frontera IA, no validado como producto final.
- Learning, Automation, tools, ML, audio y cloud permanecen congelados.
- Testing, seguridad, privacidad y deployment estan documentados, pero sus
  controles P0 no estan implementados ni probados.
- No hay remote oficial y el baseline versionado sigue incompleto.
- No se encontraron entrevistas, cartas, pilotos, facturas o metricas
  comerciales reales en las carpetas canónicas.
- Las finanzas, empleos y precios son escenarios preliminares.

## 3. Regla de evidencia

| Estado | Significado | Uso permitido |
|---|---|---|
| EXISTENTE | Archivo/codigo/artefacto inspeccionado | Mostrar como activo existente |
| PARCIAL | Capacidad o evidencia incompleta | Mostrar con limitacion expresa |
| DOCUMENTADO | Diseño, contrato, plan o arquitectura | Mostrar como preparacion |
| PENDIENTE | No existe evidencia verificable | Presentar como siguiente hito |
| NO VALIDO | Seed, mock, RAM o afirmacion no probada | No usar como traccion/funcionalidad |
| FUTURO | Vision condicionada | Roadmap, no capacidad actual |

## 4. Matriz tecnico-negocio

| Componente tecnico | Capacidad real actual | Evidencia de negocio que puede soportar | Estado | Riesgo | Que se puede decir en pitch | Que no se debe prometer | Prioridad |
|---|---|---|---|---|---|---|---|
| Maximo Node | Prototipo ESP32 y diseño IoT | Existencia de activo fisico/propuesta phygital | PARCIAL | Build/flujo fisico no revalidado | “Tenemos un prototipo de nodo IoT en estabilizacion” | Producto industrial listo | P0 |
| Firmware `0.4.0-attention` | Codigo envia heartbeat y attention event | Tangibilidad y captura de evento fisico | EXISTENTE/PARCIAL | Sin prueba actual E2E, HTTP y key compartida | “El firmware implementa el evento fisico base” | Flota segura/OTA/operacion de campo | P0 |
| device-service | CRUD/estado/heartbeat en codigo | Gestion futura de dispositivos instalados | PARCIAL | APIs abiertas, user fijo, sin tests | “Existe el servicio candidato owner” | Gestion segura multi-cliente | P0 |
| event-service | Ingesta/listado/persistencia en codigo | Trazabilidad operacional | PARCIAL | Sin build/integracion actual; endpoints abiertos | “Tenemos implementado el nucleo de eventos” | Trazabilidad validada en piloto | P0 |
| MySQL | Scripts y modelos amplios | Memoria operacional/comercial futura | PARCIAL | 88 tablas, duplicidad, sin migraciones | “El MVP usa MySQL y tiene modelo auditado” | Modelo productivo limpio/escalado | P0 |
| Flujo button -> event -> DB | Contrato y evidencia documental de implementacion | Demo tangible del problema/solucion | DOCUMENTADO/PENDIENTE DE REVALIDACION | El propio documento reporta servicios/Docker no disponibles | “El flujo esta implementado y pendiente de revalidacion reproducible” | Demo E2E aprobada | P0 |
| Heartbeat durable | Bridge RAM; device model parcial | Confiabilidad del dispositivo | NO VALIDO HOY | Estado se pierde/reinicia | “Es un hito P0” | Monitoreo confiable o SLA | P0 |
| jarvis-web | Frontend activo; chat conectado; dashboard seed | Experiencia de producto y narrativa visual | PARCIAL | Puede parecer maqueta | “Tenemos interfaz activa en migracion a APIs reales” | Dashboard con datos reales | P0 |
| Admin Mode | Diseño y vistas internas | Operacion de pilotos/evidencias | PARCIAL/DOCUMENTADO | Datos semilla y APIs pendientes | “La experiencia administrativa esta diseñada” | Centro operativo productivo | P0/P1 |
| Client Mode | Arquitectura UX documentada | Valor visible para cliente | DOCUMENTADO/PARCIAL | Puede exponer lenguaje tecnico/datos seed | “Tenemos definido el modo cliente simple” | Portal seguro multi-tenant | P1 |
| Conversation API | Persistencia, idempotencia y unit tests | Asistencia e historial | PARCIAL | `X-User-Id`, sin tenant, frontend localStorage | “Existe chat persistente en estabilizacion” | Chat seguro/canónico productivo | P0 condicional |
| AI Gateway | Providers, contratos y gobierno documentados | Diferenciacion IA controlada | PARCIAL | Endpoints abiertos, tools/context y errores | “La IA se integra por una frontera backend gobernada” | IA autonoma o acciones | P1 |
| ai-service | Legacy/mock | Ninguna evidencia nueva | CONGELADO | Duplicidad | No incluir en pitch principal | Segundo motor IA activo | Fuera MVP |
| Automation | Codigo separado sin bus funcional | Vision de automatizacion futura | CONGELADO | Spring Events no cruzan procesos | “Automatizacion gobernada es roadmap” | Automatizaciones operativas | Futuro |
| Learning Engine | Arquitectura supervisada y modelos duplicados | Innovacion progresiva | DOCUMENTADO/CONGELADO | Puede confundirse con IA funcional | “Diseñamos aprendizaje con revision humana” | El sistema aprende solo | P2/Futuro |
| Pilot/validation module | Modelos/Core y documentos | Trazabilidad futura de validacion | PARCIAL | Core fuera de runtime; sin datos reales | “Tenemos diseñado el sistema para registrar pilotos” | Pilotos ejecutados | P1 |
| Evidence module | Esquema/documentacion | Data room de evidencia futura | DOCUMENTADO | Sin anexos reales | “Existe metodologia de evidencia” | Evidencias de mercado existentes | P1 |
| Security docs | 32 hallazgos y plan | Madurez de gestion de riesgo | DOCUMENTADO | Controles no implementados | “Auditamos riesgos y tenemos plan P0” | Sistema seguro/certificado | P0 |
| Testing docs | Estrategia, integración y acceptance | Disciplina de ejecucion | DOCUMENTADO | MVP sigue `BLOCKED` | “Definimos gates verificables” | Producto validado | P0 |
| Deployment docs | Ambientes y demos definidos | Ruta de demostracion/release | DOCUMENTADO | Compose/build sin validar | “Existe plan de demo local y cloud futura” | Cloud listo | P0 |
| Documentacion CKS | Gobierno, arquitectura, FE y plantillas | Capacidad de planeacion y trazabilidad | EXISTENTE | Exceso documental frente a evidencia | “Tenemos sistema documental gobernado” | Traccion de mercado | P0/P1 |

## 5. Problema y solucion

### Problema propuesto

Pequenas operaciones y profesionales gestionan eventos fisicos, tareas,
decisiones y conocimiento mediante memoria humana, notas y herramientas
desconectadas. Esto reduce trazabilidad y dificulta automatizacion responsable.

### Evidencia actual del problema

- narrativa empresarial consistente;
- dominios y casos de uso documentados;
- plan estructurado de entrevistas;
- hipotesis de taller, hogar y servicio profesional.

### Evidencia faltante del problema

- entrevistas reales consentidas;
- frecuencia y costo del dolor;
- soluciones actuales usadas por el cliente;
- vertical prioritaria;
- disposicion de pago;
- segmentacion y mercado cuantificado.

El problema es una hipotesis razonable, no un problema comercial validado.

### Solucion propuesta

Maximo Node captura eventos; Maximo Core los persiste y presenta; una capa de IA
supervisada puede asistir posteriormente. El MVP P0 debe demostrar solo:

```text
evento fisico
  -> backend
  -> persistencia
  -> visualizacion simple
  -> evidencia de uso
```

### Evidencia actual de solucion

- firmware y hardware ESP32;
- event/device services;
- MySQL;
- frontend;
- contratos;
- evidencia documental de attention flow;
- arquitectura, seguridad y testing.

### Evidencia faltante de solucion

- build reproducible;
- video E2E actual;
- evento persistido y visible en frontend;
- heartbeat durable;
- piloto real;
- adopcion y valor percibido;
- costo por instalacion;
- soporte/operacion.

## 6. Innovacion

### 6.1 Demostrable hoy

- Integracion diseñada y parcialmente implementada de hardware, eventos,
  persistencia y frontend.
- Firmware enfocado en un evento fisico simple sin llamar IA.
- Arquitectura que separa dispositivo, evento, cliente, IA y evidencia.
- Gobierno documental, seguridad y Human-in-the-loop definidos.

Esta innovacion es de integración y diseño de sistema; aun requiere una demo
reproducible para convertirse en evidencia tecnica fuerte.

### 6.2 Documentada, no implementada

- memoria operacional completa;
- multi-tenant;
- IA contextual segura;
- Learning Engine supervisado;
- automatizaciones por event bus;
- provisioning y OTA gobernada;
- analitica de pilotos.

### 6.3 Futura

- recomendaciones basadas en patrones validados;
- modelos/feature store;
- flota masiva y operacion cloud;
- edge intelligence;
- verticales estandarizadas.

## 7. Evidencia por categoria

### 7.1 Evidencia tecnica existente

- codigo backend multi-servicio;
- frontend jarvis-web;
- firmware ESP32;
- SQL/MySQL;
- simulador;
- contratos y arquitectura;
- 15 metodos unitarios con mocks;
- documentos de seguridad/testing/deployment;
- evidencia IoT documental `ATTENTION_STARTED_FLOW_EVIDENCE.md`.

### 7.2 Evidencia tecnica pendiente

- logs de builds actuales;
- smoke tests;
- MySQL/Compose validado;
- video ESP32 -> DB -> frontend;
- reportes de pruebas;
- heartbeat durable;
- dashboard real;
- seguridad P0;
- BOM, fotos y diagrama del prototipo.

### 7.3 Evidencia comercial existente

No se encontro evidencia comercial verificable. Existen:

- hipotesis de segmentos;
- propuesta de valor;
- plan de entrevistas;
- plantilla de cartas;
- plan de piloto;
- precios preliminares.

Estos son activos de preparacion, no validacion comercial.

### 7.4 Evidencia comercial pendiente

- prospectos reales registrados;
- entrevistas consentidas;
- problemas repetidos por segmento;
- cartas firmadas/correos formales;
- piloto ejecutado;
- feedback;
- disposicion de pago;
- contratos/facturas, si llegan a existir;
- metricas reales.

### 7.5 Evidencia documental existente

- CKS y gobierno;
- arquitectura enterprise/DDD/IoT;
- planes Fondo Emprender;
- seguridad/privacidad;
- testing;
- deployment;
- base de datos;
- presupuesto, empleo y flujo preliminar;
- riesgos y roadmap.

### 7.6 Evidencia no valida todavia

- dashboard seed;
- datos SQL seed;
- mock/fallback IA;
- RAM del bridge/Learning;
- localStorage;
- unit tests aislados como prueba E2E;
- metas y cifras financieras como resultados;
- nombres “por definir”;
- planes de piloto como pilotos realizados.

### 7.7 Evidencia que no debe mostrarse aun

- endpoints context/tools/MCP;
- Automation;
- Learning funcional;
- audio;
- provider diagnostics;
- tablas/arquitectura compleja sin relacion con el pitch;
- errores o JSON tecnico al cliente.

### 7.8 Evidencia futura

- reportes de piloto;
- casos de exito;
- metricas de retencion/uso;
- clientes pagos;
- empleos creados;
- MRR;
- modelos supervisados;
- cloud estable.

## 8. Lo que si se puede mostrar

1. Maximo Node como prototipo en estabilizacion.
2. Firmware y evento `user.attention_started`.
3. Codigo y arquitectura de devices/events/chat.
4. Frontend como experiencia en migracion desde seed.
5. Documentacion de seguridad, testing y privacidad.
6. Plan de piloto Taller.
7. Modelo financiero como escenario preliminar.
8. Roadmap que congela capacidades de alto riesgo.
9. Limitaciones y plan P0.

Cada pieza debe tener etiqueta:

- `IMPLEMENTADO NO REVALIDADO`;
- `DOCUMENTADO`;
- `PENDIENTE`;
- `VISION FUTURA`.

## 9. Lo que no se debe mostrar todavia

- Learning Engine.
- Automation.
- IA con acciones/tools.
- Cloud demo.
- Heartbeat confiable.
- Dashboard seed como dato real.
- Chat seguro multi-tenant.
- Metricas de pilotos no ejecutados.
- Clientes, cartas, ventas o facturas no existentes.
- Mercado o pricing como “validado”.

## 10. Narrativa recomendada

> Cognitaria esta construyendo una plataforma que conecta un nodo IoT con
> servicios de dispositivos y eventos, MySQL y una experiencia web. Ya existe
> codigo, firmware y arquitectura gobernada; el MVP tecnico esta en
> estabilizacion para demostrar un flujo simple y trazable. La siguiente fase
> combina esa evidencia tecnica con entrevistas y un piloto real. IA y
> aprendizaje se incorporan progresivamente, con revision humana y privacidad
> por diseño.

## 11. Prioridad producto-negocio

| Orden | Entregable | Resultado de negocio |
|---:|---|---|
| 1 | Baseline/builds | Credibilidad de ejecucion |
| 2 | Flujo event durable | Prototipo demostrable |
| 3 | Dashboard real | Valor visible |
| 4 | Video/capturas/logs | Evidencia para terceros |
| 5 | Entrevistas | Problema validado |
| 6 | Vertical prioritaria | Foco comercial |
| 7 | Piloto | Uso real |
| 8 | Carta/intencion de pago | Interes comercial |
| 9 | Costos/cotizaciones | Factibilidad financiera |
| 10 | Pitch | Narrativa sustentada |

## 12. Referencia oficial Fondo Emprender

Fondo Emprender se presenta oficialmente como capital semilla para crear
empresas y generar empleo. La ruta indica acudir a un Centro de Desarrollo
Empresarial SENA-SBDC, verificar requisitos, trabajar con un gestor y aplicar a
una convocatoria abierta:

- https://www.fondoemprender.com/SitePages/FondoEmprenderFE.aspx
- https://www.fondoemprender.com/SitePages/FondoEmprenderQuienesPuedenSer.aspx

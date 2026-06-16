# MVP Evidence Plan - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Estado: plan de obtencion; no representa evidencia ya lograda

## 1. Proposito

Definir la evidencia necesaria para demostrar el MVP ante validacion tecnica,
comercial y Fondo Emprender. Cada evidencia debe ser verificable, fechada,
vinculada a un commit o actor y clasificada por origen.

## 2. Clasificacion

| Clase | Definicion | Ejemplo actual |
|---|---|---|
| EXISTENTE | Archivo o activo inspeccionado | Codigo, firmware, docs |
| PARCIAL | Existe sin validacion completa | Frontend, services, prototipo |
| PENDIENTE | Debe producirse | Build, video, entrevista |
| NO VALIDA | No prueba la afirmacion | Seed, mock, RAM |
| RECHAZADA | Falsa, sin origen o no consentida | Metrica/cliente inventado |

## 3. Estado actual de evidencia

### 3.1 Existente

- repositorio con backend, frontend y firmware;
- arquitectura conectada y service boundaries;
- contratos API/ESP32/frontend/AI;
- modelo de base de datos auditado;
- planes de seguridad, testing y deployment;
- plan de negocio FE-001;
- presupuesto, empleo, flujo y riesgos preliminares;
- plan detallado de piloto Taller;
- plantillas para entrevista, carta, piloto y evidencia;
- codigo del evento `user.attention_started`;
- documento de flujo IoT que incluye criterios y pruebas propuestas.

### 3.2 Parcial

- Maximo Node fisico;
- firmware;
- device/event services;
- Conversation API;
- jarvis-web;
- demo local;
- evidencia de flujo IoT;
- modelo financiero;
- estrategia comercial y pricing.

### 3.3 Pendiente

- builds actuales;
- Compose/DB/health;
- integration report;
- video E2E;
- fotos/BOM;
- dashboard real;
- entrevistas;
- cartas;
- piloto;
- cotizaciones;
- mercado cuantificado;
- modelo financiero editable/validado;
- pitch deck.

### 3.4 No valida

- seeds como usuarios/clientes/eventos reales;
- datos de dashboard sin fuente;
- respuesta mock IA;
- heartbeat en RAM;
- memoria de chat en localStorage/RAM;
- metas FE-004/005 como resultados;
- precios preliminares como disposicion de pago;
- plan de piloto como piloto ejecutado;
- unit tests como prueba de integracion.

## 4. Evidencia tecnica requerida

| ID | Evidencia | Metodo | Artefacto | Criterio | Estado |
|---|---|---|---|---|---|
| TEC-001 | Baseline Git | commit limpio/revisado | SHA + status | Alcance trazable | PENDIENTE |
| TEC-002 | Remote oficial | configurar/verificar | URL sin secretos | Respaldo oficial | PENDIENTE |
| TEC-003 | Build backend | Wrapper + verify | log por modulo | Exit 0 | PENDIENTE |
| TEC-004 | Build frontend | lockfile + lint/build | log | Exit 0 | PENDIENTE |
| TEC-005 | Build firmware | PlatformIO | log/version | Exit 0 | HISTORICO; REVALIDAR |
| TEC-006 | Compose/DB | config + start | report | MySQL healthy | PENDIENTE |
| TEC-007 | Health | smoke | respuestas | P0 ready | PENDIENTE |
| TEC-008 | Device demo | API | request/response/DB | Persistente | PENDIENTE |
| TEC-009 | Event demo | evento attention | response/row | Durable/idempotente | PENDIENTE |
| TEC-010 | Dashboard real | frontend/API | video/captura | Mismo evento real | PENDIENTE |
| TEC-011 | Heartbeat | restart test | report | Durable | PENDIENTE |
| TEC-012 | Errores | casos negativos | report | Sin falso 200/raw body | PENDIENTE |
| TEC-013 | Logs | revision | extracto redactado | Sin secretos | PENDIENTE |
| TEC-014 | Prototipo fisico | inspeccion | fotos/video/BOM | Identificable/funcional | PARCIAL |
| TEC-015 | Local-demo | segunda ejecucion | acceptance report | Reproducible | PENDIENTE |

### Paquete tecnico minimo

```text
evidence/technical/<date>-<commit>/
  01-build-backend.txt
  02-build-frontend.txt
  03-build-firmware.txt
  04-compose-health.md
  05-device-api.json
  06-event-api.json
  07-event-db.csv
  08-dashboard.png
  09-demo.mp4
  10-test-report.md
  11-log-review.md
  12-bom-quotes/
```

No crear esta carpeta en este prompt; es la estructura futura.

## 5. Evidencia comercial requerida

| ID | Evidencia | Minimo de trabajo | Validez | Estado |
|---|---|---:|---|---|
| COM-001 | Prospectos | Lista autorizada y trazable | Persona/empresa real | PENDIENTE |
| COM-002 | Entrevistas | 9 sugeridas, ajustar por aprendizaje | Consentimiento + notas | PENDIENTE |
| COM-003 | Problemas repetidos | Patron por segmento | Citas/parafrasis trazables | PENDIENTE |
| COM-004 | Disposicion de pago | Rango/condiciones | Pregunta directa | PENDIENTE |
| COM-005 | Cartas de intencion | 3 objetivo, no cuota artificial | Firma/correo verificable | PENDIENTE |
| COM-006 | Piloto | 1 piloto inicial | Acta/consentimiento | PENDIENTE |
| COM-007 | Metricas piloto | Segun plan aprobado | DB/log/formulario | PENDIENTE |
| COM-008 | Feedback | Inicial/semanal/cierre | Actor y fecha | PENDIENTE |
| COM-009 | Continuidad | Seguir/ajustar/no seguir | Acta/correo | PENDIENTE |
| COM-010 | Pago/factura | Solo si ocurre | Soporte contable | NO EXISTE CONFIRMACION |

No existe un numero magico de entrevistas o cartas que sustituya calidad. Las
metas internas ayudan a organizar, pero cada evidencia debe responder una
hipotesis.

## 6. Evidencia documental requerida

| Area | Existente | Accion |
|---|---|---|
| Arquitectura | Amplia | Crear resumen ejecutivo |
| Producto | Auditoria frontend/roadmaps | Definir MVP/vertical |
| Seguridad/privacidad | Amplia | Implementar P0 y politica legal |
| Testing | Estrategia completa | Ejecutar reportes |
| Deployment | Ambientes/demos | Validar local-demo |
| Base de datos | Audit/model/migration | Baseline/migraciones |
| Fondo Emprender | FE-001..010 | Actualizar con evidencia |
| Mercado | Narrativa/README | TAM/SAM/SOM con fuentes |
| Finanzas | Markdown preliminar | XLSX + contador + cotizaciones |
| Empleo | Proyeccion | Ajustar convocatoria/caja |
| Legal | README/checklist | Politica, consentimientos, contratos |
| Pitch | Narrativa dispersa | One-pager y deck |
| Riesgos | Varias matrices | Consolidar para evaluador |
| Roadmap | Tecnico amplio | Producto/comercial 6 meses |

## 7. Evidencia por fase

### Fase 0 - Baseline Git

Entregables:

- `.gitignore` revisado;
- secret scan;
- commit base;
- remote privado;
- inventario de artefactos.

Salida: evidencia atribuible a un commit.

### Fase 1 - Build reproducible

Entregables:

- Maven Wrapper;
- backend build;
- frontend build;
- firmware build;
- Compose config.

Salida: componentes compilables.

### Fase 2 - Flujo tecnico real

Entregables:

- MySQL;
- device/event APIs;
- attention event;
- persistencia;
- consulta;
- errores;
- logs limpios.

Salida: flujo backend real.

### Fase 3 - Demo local

Entregables:

- dashboard usa evento real;
- video 2-5 minutos;
- fotos de prototipo;
- acceptance report;
- guia reproducida por segunda persona.

Salida: evidencia tecnica presentable.

### Fase 4 - Validacion comercial

Entregables:

- entrevistas;
- vertical prioritaria;
- piloto;
- feedback;
- carta/intencion;
- costos y disposicion de pago.

Salida: problema y valor sustentados.

### Fase 5 - Pitch

Entregables:

- resumen ejecutivo;
- deck;
- mercado;
- modelo de negocio;
- finanzas;
- empleo;
- riesgos;
- anexos.

Salida: narrativa respaldada.

### Fase 6 - Cloud demo futura

Solo despues de:

- identidad/tenant;
- device auth;
- backup/restore;
- CORS/TLS;
- local-demo aprobada.

Cloud no es requisito para probar el primer valor del MVP.

## 8. Evidencia no valida

No aceptar:

- mocks sin etiqueta;
- seeds presentados como clientes/eventos reales;
- screenshots sin backend identificable;
- video editado sin secuencia verificable;
- metricas calculadas sin fuente;
- pilotos/clientes/cartas inventados;
- testimonios sin consentimiento;
- IA mock como provider real;
- Learning no conectado;
- Automation congelada;
- logs con secrets;
- archivos sin fecha/autor/commit;
- cotizaciones vencidas o sin proveedor;
- flujo financiero sin formulas/supuestos.

## 9. Cadena de custodia y trazabilidad

Cada evidencia debe registrar:

- ID;
- afirmacion que soporta;
- fecha;
- responsable;
- fuente;
- ambiente/commit;
- consentimiento;
- sensibilidad;
- hash o version;
- ubicacion;
- estado de revision;
- uso permitido.

Una misma evidencia puede soportar pitch y Fondo solo si su consentimiento lo
permite.

## 10. Matriz afirmacion-evidencia

| Afirmacion | Evidencia minima |
|---|---|
| “Existe prototipo IoT” | Foto, BOM, firmware build |
| “Registra eventos” | Video + API + DB |
| “Es durable” | Restart test |
| “Cliente entiende el valor” | Entrevista/piloto |
| “Hay interes comercial” | Carta/correo |
| “Hay disposicion de pago” | Respuesta documentada/oferta |
| “El negocio es viable” | Costos, precios, caja y escenarios |
| “Puede generar empleo” | Roles, cronograma y caja |
| “IA es diferencial responsable” | Arquitectura + controles + caso aprobado |
| “Escala” | Diseño + benchmark futuro; no prometer carga no probada |

## 11. Criterio de evidencia suficiente para pitch inicial

- demo tecnica local aprobada;
- una hipotesis de cliente priorizada;
- entrevistas reales;
- al menos un interesado verificable;
- plan de piloto acordado o piloto iniciado;
- costos preliminares soportados;
- riesgos y limitaciones explicitos.

Esto permite un pitch honesto; no equivale a readiness de radicacion.

## 12. Criterio de evidencia suficiente para Fondo Emprender

Depende de convocatoria y gestor. Como baseline interno:

- elegibilidad confirmada;
- convocatoria abierta identificada;
- plan formulado con gestor;
- problema/mercado validados;
- prototipo demostrado;
- presupuesto con cotizaciones;
- modelo financiero editable;
- metas de empleo coherentes;
- legal/privacidad minima;
- anexos trazables.

La ruta oficial exige verificar requisitos en un Centro SENA-SBDC, recibir
acompañamiento de gestor y postular a convocatoria abierta:

https://www.fondoemprender.com/SitePages/FondoEmprenderQuienesPuedenSer.aspx


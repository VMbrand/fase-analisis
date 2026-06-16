# DOCUMENT_AUDIT - Auditoria documental Cognitaria Systems

Fecha: 2026-06-04  
Alcance: carpeta `docs/` del proyecto Cognitaria Systems / Maximo Core  
Comite: Evaluador Fondo Emprender, Arquitecto Empresarial, CTO, Consultor financiero, Consultor juridico colombiano, Especialista startups SaaS, Auditor documental.

## 1. Veredicto ejecutivo

La documentacion actual demuestra una base tecnica y estrategica muy superior a un MVP improvisado, pero todavia no soporta por si sola una presentacion robusta ante Fondo Emprender, inversionistas o constitucion empresarial sin trabajo de consolidacion y evidencia real.

La carpeta `docs/` contiene 122 documentos Markdown. El principal problema no es ausencia de pensamiento, sino exceso de documentos paralelos, duplicados y con distinto nivel de madurez. Existen dos capas documentales:

1. Documentacion historica/MVP: raiz de `docs/`, `docs/iot`, `docs/technical`, `docs/business`, `docs/security`, etc.
2. Documentacion gobernada: `docs/CKS`, que debe convertirse en la fuente canonica.

## 2. Evaluacion por objetivo

| Objetivo | Estado | Evaluacion del comite | Decision |
|---|---|---|---|
| Presentacion ante Fondo Emprender | Parcial | Hay plan, presupuesto, riesgos, empleo y matriz de evidencias. Faltan evidencias reales, gestor SENA, convocatoria vigente, entrevistas, cartas, piloto y cotizaciones. | ACTUALIZAR |
| Pitch inicial | Parcial alto | Hay narrativa fuerte, arquitectura y problema. Falta pitch deck corto, one-pager y demo visual. | ACTUALIZAR |
| Validacion comercial | Debil | La documentacion reconoce la necesidad, pero no hay entrevistas reales, cartas firmadas ni pilotos cerrados. | PENDIENTE |
| Constitucion futura de la SAS | Parcial | Hay modelo corporativo y nombre recomendado. Faltan RUES, SIC, minuta, CIIU, estatutos, objeto social validado y pacto de socios si aplica. | PENDIENTE |
| Escalabilidad tecnologica | Fuerte documentalmente | Arquitectura DDD, Core, IoT, datos, IA y backend productivo estan bien planteados. Falta implementacion productiva validada y pruebas. | CONSERVAR / ACTUALIZAR |
| Obtencion de inversion | Parcial bajo | Hay vision y arquitectura, pero falta traccion, mercado cuantificado, unit economics validado, data room y evidencia comercial. | ACTUALIZAR |

## 3. Referencias externas usadas para contraste

- Fondo Emprender convocatoria nacional No. 153 2026: `https://www.fondoemprender.com/SitePages/FondoEmprenderConv1532026.aspx`
- Fondo Emprender requisitos: `https://www.fondoemprender.com/SitePages/FondoEmprenderRequisitos.aspx`
- Fondo Emprender / que es: `https://www.fondoemprender.com/SitePages/FondoEmprenderFE.aspx`
- Quienes pueden postular / gestor SENA-SBDC: `https://www.fondoemprender.com/SitePages/FondoEmprenderQuienesPuedenSer.aspx`
- Ley 1258 de 2008 SAS: `https://www.funcionpublica.gov.co/eva/gestornormativo/norma.php?i=34130`
- Guia MinJusticia SAS: `https://www.minjusticia.gov.co/programas-co/LegalApp/Paginas/Que-debo-hacer-si-quiere-constituir-una-sociedad-de-acciones-simplificada-SAS.aspx`

Nota: la convocatoria 153 muestra cierre el 2026-04-09. Al 2026-06-04, no debe usarse como convocatoria objetivo sin verificar una convocatoria abierta vigente.

## 4. Criterios de clasificacion

| Clasificacion | Significado |
|---|---|
| CONSERVAR | Documento util, vigente o canonico. Mantener. |
| ACTUALIZAR | Documento util pero requiere revision, fecha, evidencia, cifras, estado tecnico o alineacion. |
| UNIFICAR | Documento duplicado o solapado. Consolidar en una fuente canonica. |
| ELIMINAR | Documento no canonico, personal, obsoleto o redundante. Eliminar solo despues de respaldar o migrar contenido util. |
| PENDIENTE | Documento incompleto, placeholder o que apunta a trabajo no realizado. |

## 5. Riesgos documentales principales

| Riesgo | Impacto | Mitigacion |
|---|---|---|
| Duplicidad de arquitectura entre raiz `docs/` y `docs/CKS` | Confusion ante evaluador/inversionista | Declarar `docs/CKS` como fuente canonica y mover historicos a archivo |
| Uso mezclado de nombres JARVIS, Proyecto Maximo, Maximo Core y Cognitaria | Debilita marca y claridad comercial | Unificar naming: Cognitaria Systems, Maximo Core, Maximo Node |
| Documentos de Fondo Emprender sin evidencia real | Riesgo alto de rechazo o baja calificacion | Priorizar entrevistas, cartas, piloto, cotizaciones y gestor |
| Finanzas preliminares sin hoja de calculo ni cotizaciones | Riesgo para Fondo e inversion | Crear modelo financiero editable y soportado |
| Legal solo en checklist | Riesgo juridico y de datos | Crear politica de datos, consentimientos, minuta SAS, contratos base |
| Documentacion tecnica avanzada sin pruebas productivas | Riesgo CTO/inversion | Agregar build status, pruebas, demo, evidencias reproducibles |
| CKS con muchos README pero sin documentos obligatorios creados | Sensacion de estructura vacia | Crear documentos minimos por area critica |
| Documentos familiares/WhatsApp dentro de CKS | Ruido documental | Mover a carpeta externa de entregables, no a gobierno |

## 6. Duplicados y documentos a unificar

| Grupo duplicado | Documentos involucrados | Fuente canonica recomendada | Accion |
|---|---|---|---|
| Cognitaria Core / DDD | `docs/COGNITARIA_CORE_DDD.md`, `docs/CKS/09_ARQUITECTURA/ARQ-008__cognitaria-core-ddd.md`, `ADR-0001` | `ARQ-008` + `ADR-0001` | UNIFICAR |
| Arquitectura enterprise | `ARCHITECTURE.md`, `MULTI_ENVIRONMENT_ARCHITECTURE.md`, `COGNITARIA_ENTERPRISE_ARCHITECTURE.md`, `ARQ-008/009/010` | CKS arquitectura | UNIFICAR |
| Maximo Node / ESP32 | `ESP32_*`, `PLAN_ESP32_PROVISIONING_WIFI.md`, `docs/iot/*`, `HW-007` | `HW-007` + `docs/iot/*` como anexos operativos | UNIFICAR |
| Fondo Emprender | `MODELO_CORPORATIVO_FONDO_EMPRENDER.md`, `CHECKLIST_*`, `docs/business/FONDO_EMPRENDER_READINESS.md`, `FE-001..FE-010` | `docs/CKS/08_FONDO_EMPRENDER` | UNIFICAR |
| Validacion comercial | `COGNITARIA_VALIDATION_DOMAIN_DDD.md`, `FE-008`, `business/PILOT_PLAN_V1.md`, CKS carpetas de entrevistas/cartas/pilotos | CKS + `PILOT_PLAN_V1` | UNIFICAR |
| Datos / aprendizaje / feature store | `ARQUITECTURA_DATOS_*`, `DICCIONARIO_DATOS_*`, `ARQ-009`, `ARQ-010`, `IA-008` | `ARQ-009`, `ARQ-010`, `IA-008`, diccionario | UNIFICAR |
| Auditorias tecnicas | `technical/*_AUDIT*`, `backend/`, `frontend/`, `database/`, `security/` | `docs/technical/FULL_REPOSITORY_AUDIT.md` como indice | UNIFICAR |
| Plataforma JARVIS | `JARVIS_*`, `OLLAMA_*`, `AI_*` | Documentos IA y software CKS | ACTUALIZAR / UNIFICAR |

## 7. Vacio documental critico

| Area | Documento faltante | Prioridad | Motivo |
|---|---|---|---|
| Fondo Emprender | Convocatoria objetivo vigente | Critica | Sin convocatoria no hay marco de evaluacion |
| Fondo Emprender | Acta/correo de gestor SENA-SBDC | Critica | La ruta requiere acompanamiento/formulacion |
| Validacion | 9 entrevistas reales | Critica | Hoy la validacion es planeada, no evidenciada |
| Validacion | 3 cartas de intencion | Critica | Falta interes comercial verificable |
| Validacion | 1 piloto cerrado con evidencias | Critica | Falta prueba en campo |
| Finanzas | Modelo financiero editable `.xlsx` | Critica | Flujo Markdown no basta para comite |
| Finanzas | Cotizaciones de hardware, servicios, legal, cloud | Critica | Presupuesto no esta soportado |
| Legal | Minuta/estatutos SAS | Alta | Constitucion futura incompleta |
| Legal | Consulta RUES y SIC | Alta | Nombre no validado |
| Legal | Politica de tratamiento de datos | Critica | IoT/IA/clientes requieren privacidad |
| Legal | Consentimientos entrevistas/pilotos | Critica | Evidencias comerciales pueden contener datos personales |
| Comercial | One-pager pitch | Alta | Falta pieza corta para terceros |
| Comercial | Pitch deck 10 diapositivas | Alta | No existe deck inversion/Fondo |
| Producto | Roadmap producto real con fechas | Alta | CKS roadmap aun es placeholder |
| Producto | Pricing validado | Alta | Precios actuales son supuestos |
| Tecnologia | Video demo reproducible | Alta | Evaluador/inversionista necesita evidencia visual |
| Tecnologia | Estado de build/test actual | Alta | Hay auditorias, pero debe haber prueba actualizada |

## 8. Clasificacion por area

### 8.1 Gobierno documental y CKS

| Documento | Area | Clasificacion | Accion |
|---|---|---|---|
| docs/CKS/README.md | Gobierno | CONSERVAR | Fuente del sistema documental |
| docs/CKS/00_GOBIERNO_CKS/README.md | Gobierno | CONSERVAR | Mantener |
| docs/CKS/00_GOBIERNO_CKS/CKS-GOV-001__politica-documental.md | Gobierno | CONSERVAR | Mantener |
| docs/CKS/00_GOBIERNO_CKS/CKS-GOV-002__matriz-trazabilidad.md | Gobierno | ACTUALIZAR | Agregar todos los docs clave y evidencias |
| docs/CKS/00_GOBIERNO_CKS/CKS-GOV-003__catalogo-decisiones.md | Gobierno | ACTUALIZAR | Registrar decisiones recientes de BD/backend/feature store |
| docs/CKS/00_GOBIERNO_CKS/CKS-GOV-004__registro-riesgos.md | Gobierno | ACTUALIZAR | Incluir riesgos de Fondo, SAS, datos e inversion |
| docs/CKS/00_GOBIERNO_CKS/CKS-GOV-005__mapa-documental.md | Gobierno | ACTUALIZAR | Incorporar docs no CKS y politica de archivo |
| docs/CKS/00_GOBIERNO_CKS/CKS-GOV-006__politica-versionamiento.md | Gobierno | CONSERVAR | Mantener |
| docs/CKS/_templates/TPL-001__documento-base.md | Plantilla | CONSERVAR | Mantener |
| docs/CKS/_templates/TPL-002__entrevista-cliente.md | Plantilla | CONSERVAR | Usar inmediatamente |
| docs/CKS/_templates/TPL-003__carta-intencion.md | Plantilla | CONSERVAR | Usar inmediatamente |
| docs/CKS/_templates/TPL-004__plan-piloto.md | Plantilla | CONSERVAR | Usar inmediatamente |
| docs/CKS/_templates/TPL-005__evidencia.md | Plantilla | CONSERVAR | Usar inmediatamente |
| docs/CKS/_templates/TPL-006__adr.md | Plantilla | CONSERVAR | Mantener |
| docs/CKS/_templates/TPL-007__aprendizaje.md | Plantilla | CONSERVAR | Mantener |
| docs/CKS/_templates/TPL-008__evaluacion-propuesta.md | Plantilla | CONSERVAR | Mantener |
| docs/CKS/_templates/TPL-009__roadmap-item.md | Plantilla | CONSERVAR | Mantener |
| docs/CKS/_templates/TPL-010__registro-cliente.md | Plantilla | CONSERVAR | Usar inmediatamente |

### 8.2 Empresa, mercado, clientes, validacion y pitch

| Documento | Area | Clasificacion | Accion |
|---|---|---|---|
| docs/CKS/01_EMPRESA/README.md | Empresa | PENDIENTE | Crear documentos EMP-001 a EMP-006 |
| docs/CKS/01_EMPRESA/EMP-007__mensaje-whatsapp-familia-cognitaria.md | Empresa/familiar | ELIMINAR | Mover fuera de docs canonicos o dejar en entregables |
| docs/CKS/02_MERCADO/README.md | Mercado | PENDIENTE | Crear segmentos, TAM/SAM/SOM, pricing |
| docs/CKS/03_CLIENTES/README.md | Clientes | PENDIENTE | Crear registro de prospectos |
| docs/CKS/04_ENTREVISTAS/README.md | Entrevistas | PENDIENTE | Crear registros reales |
| docs/CKS/05_CARTAS_INTENCION/README.md | Cartas | PENDIENTE | Crear cartas reales |
| docs/CKS/06_PILOTOS/README.md | Pilotos | PENDIENTE | Crear plan piloto y evidencias |
| docs/CKS/07_EVIDENCIAS/README.md | Evidencias | PENDIENTE | Registrar evidencias reales |
| docs/CKS/18_APRENDIZAJES/README.md | Aprendizajes | PENDIENTE | Llenar cuando haya entrevistas/pilotos |
| docs/COGNITARIA_VALIDATION_DOMAIN_DDD.md | Validacion DDD | UNIFICAR | Integrar con FE-008 y SW backend |
| docs/business/PILOT_PLAN_V1.md | Pilotos | CONSERVAR | Es el piloto mas accionable; mover a CKS/06_PILOTOS |
| docs/business/FONDO_EMPRENDER_READINESS.md | Fondo/Pitch | UNIFICAR | Integrar en FE-002/FE-003 |

### 8.3 Fondo Emprender y empresa

| Documento | Area | Clasificacion | Accion |
|---|---|---|---|
| docs/CKS/08_FONDO_EMPRENDER/README.md | Fondo | CONSERVAR | Mantener |
| docs/CKS/08_FONDO_EMPRENDER/FE-001__plan-negocio-cognitaria.md | Fondo | ACTUALIZAR | Agregar convocatoria vigente, cifras validadas y evidencia real |
| docs/CKS/08_FONDO_EMPRENDER/FE-002__checklist-requisitos.md | Fondo | ACTUALIZAR | Ajustar a convocatoria abierta y gestor |
| docs/CKS/08_FONDO_EMPRENDER/FE-003__matriz-evidencias-fondo-emprender.md | Fondo | ACTUALIZAR | Convertir pendientes en evidencias reales |
| docs/CKS/08_FONDO_EMPRENDER/FE-004__presupuesto-solicitado.md | Fondo/Finanzas | ACTUALIZAR | Soportar con cotizaciones |
| docs/CKS/08_FONDO_EMPRENDER/FE-005__metas-indicadores-empleo.md | Fondo/Empleo | ACTUALIZAR | Validar salarios, prestaciones y empleos exigidos |
| docs/CKS/08_FONDO_EMPRENDER/FE-006__riesgos-y-mitigaciones.md | Fondo/Riesgos | ACTUALIZAR | Incluir riesgos de convocatoria cerrada y constitucion |
| docs/CKS/08_FONDO_EMPRENDER/FE-007__historial-versiones-plan.md | Fondo | CONSERVAR | Mantener |
| docs/CKS/08_FONDO_EMPRENDER/FE-008__validacion-entrevistas-cartas-pilotos.md | Fondo/Validacion | ACTUALIZAR | Llenar con datos reales |
| docs/CKS/08_FONDO_EMPRENDER/FE-009__flujo-caja-e-inversion.md | Fondo/Finanzas | ACTUALIZAR | Pasar a `.xlsx`, corregir caja negativa |
| docs/CKS/08_FONDO_EMPRENDER/FE-010__evidencia-faltante-y-plan-obtencion.md | Fondo | CONSERVAR | Usar como plan de ejecucion 30 dias |
| docs/MODELO_CORPORATIVO_FONDO_EMPRENDER.md | Empresa/Fondo | UNIFICAR | Integrar en EMP y FE-001 |
| docs/CHECKLIST_FONDO_EMPRENDER_COGNITARIA.md | Fondo | UNIFICAR | Reemplazado por FE-002/FE-003 |

### 8.4 Legal y finanzas

| Documento | Area | Clasificacion | Accion |
|---|---|---|---|
| docs/CKS/15_FINANZAS/README.md | Finanzas | PENDIENTE | Crear modelo financiero real |
| docs/CKS/16_LEGAL/README.md | Legal | PENDIENTE | Crear politica datos, minuta, contratos, consentimientos |
| docs/DICCIONARIO_DATOS_COGNITARIA.md | Datos/Legal | ACTUALIZAR | Alinear con politica de datos personales y BD real |
| docs/ARQUITECTURA_DATOS_APRENDIZAJE_COGNITARIA.md | Datos/Fondo | UNIFICAR | Integrar con ARQ-009, ARQ-010 y diccionario |

### 8.5 Arquitectura, software, datos, IA y escalabilidad

| Documento | Area | Clasificacion | Accion |
|---|---|---|---|
| docs/CKS/09_ARQUITECTURA/README.md | Arquitectura | ACTUALIZAR | Crear ARQ-001 a ARQ-007 o marcar reemplazos |
| docs/CKS/09_ARQUITECTURA/ARQ-008__cognitaria-core-ddd.md | Arquitectura | CONSERVAR | Canonico para Core |
| docs/CKS/09_ARQUITECTURA/ARQ-009__base-datos-cognitiva-cognitaria.md | Datos/IA | CONSERVAR | Mantener |
| docs/CKS/09_ARQUITECTURA/ARQ-010__base-datos-enterprise-cognitaria.md | Datos/Enterprise | CONSERVAR | Mantener |
| docs/CKS/11_SOFTWARE/README.md | Software | PENDIENTE | Crear documentos SW obligatorios |
| docs/CKS/11_SOFTWARE/SW-008__backend-productivo-v1-cognitaria-core.md | Software | CONSERVAR | Canonico para backend productivo |
| docs/CKS/12_IA/README.md | IA | PENDIENTE | Crear estrategia IA y evaluacion modelos |
| docs/CKS/12_IA/IA-008__feature-store-cognitaria.md | IA/Datos | CONSERVAR | Mantener, pero no ejecutar sin datos reales |
| docs/CKS/13_APP/README.md | App | PENDIENTE | Crear vision producto, flujos, UX y backlog |
| docs/CKS/14_ROADMAP/README.md | Roadmap | PENDIENTE | Crear roadmap real 30/60/90/180 dias |
| docs/CKS/17_DECISIONES_ARQUITECTONICAS/README.md | ADR | CONSERVAR | Mantener |
| docs/CKS/17_DECISIONES_ARQUITECTONICAS/ADR-0000__indice-adr.md | ADR | ACTUALIZAR | Agregar nuevas decisiones BD/backend |
| docs/CKS/17_DECISIONES_ARQUITECTONICAS/ADR-0001__cognitaria-core-nucleo-coordinacion.md | ADR | CONSERVAR | Mantener |
| docs/CKS/17_DECISIONES_ARQUITECTONICAS/ADR-0002__maximo-node-como-edge-iot-gobernado.md | ADR | CONSERVAR | Mantener |
| docs/CKS/17_DECISIONES_ARQUITECTONICAS/ADR-TPL__plantilla.md | ADR | CONSERVAR | Mantener |
| docs/COGNITARIA_CORE_DDD.md | Arquitectura | UNIFICAR | Reemplazado por ARQ-008 |
| docs/COGNITARIA_ENTERPRISE_ARCHITECTURE.md | Arquitectura | UNIFICAR | Resumir en ARQ roadmap enterprise |
| docs/COGNITARIA_IMPLEMENTATION_ROADMAP_CTO.md | Roadmap tecnico | ACTUALIZAR | Convertir en roadmap 60/180 dias |
| docs/COGNITARIA_LEARNING_SYSTEM.md | Aprendizaje | UNIFICAR | Integrar en Knowledge/IA CKS |
| docs/COGNITARIA_AI_INTELLIGENCE_ROADMAP.md | IA | UNIFICAR | Integrar en IA CKS |
| docs/EVENT_DOMAIN_COGNITARIA.md | Event Domain | UNIFICAR | Integrar con ARQ/SW |
| docs/KNOWLEDGE_DOMAIN_COGNITARIA.md | Knowledge Domain | UNIFICAR | Integrar con CKS Knowledge |
| docs/PLAN_BACKEND_NEGOCIO_COGNITARIA.md | Backend/Negocio | UNIFICAR | Integrar en SW-008 |
| docs/ARCHITECTURE.md | Arquitectura historica | UNIFICAR | Archivo historico; no fuente canonica |
| docs/MULTI_ENVIRONMENT_ARCHITECTURE.md | Arquitectura historica | UNIFICAR | Integrar en arquitectura cloud futura |
| docs/IMPLEMENTATION_GUIDE.md | Implementacion historica | ACTUALIZAR | Mantener solo si refleja stack actual |
| docs/LOCAL_RUNBOOK.md | Operacion local | ACTUALIZAR | Mantener como runbook si los comandos siguen vigentes |
| docs/MVP2_ARQUITECTURA_IA_COGNITIVA.md | IA historica | UNIFICAR | Muy extenso; resumir en IA/Knowledge |
| docs/AI_INTEGRATION_ROADMAP.md | IA historica | UNIFICAR | Integrar con IA roadmap CKS |
| docs/LEARNING_AUTOMATION_ROADMAP.md | Learning historico | UNIFICAR | Integrar con Cognitaria Learning |
| docs/CURRENT_STATE_AUDIT_MVP2.md | Auditoria historica | ACTUALIZAR | Marcar como snapshot de mayo 2026 |
| docs/MVP2_IMPLEMENTATION_STATUS.md | Estado historico | ACTUALIZAR | Marcar snapshot |

### 8.6 IoT, Maximo Node y firmware

| Documento | Area | Clasificacion | Accion |
|---|---|---|---|
| docs/CKS/10_HARDWARE/README.md | Hardware | ACTUALIZAR | Crear HW-001 a HW-006 o marcar reemplazos |
| docs/CKS/10_HARDWARE/HW-007__maximo-node-iot-architecture.md | IoT | CONSERVAR | Canonico Maximo Node |
| docs/iot/MAXIMO_NODE_CORE.md | IoT | ACTUALIZAR | Anexo operativo reciente; enlazar desde HW-007 |
| docs/iot/MAXIMO_NODE_PLATFORMIO_PLAN.md | IoT | ACTUALIZAR | Anexo firmware; validar contra codigo |
| docs/iot/WIFI_PROVISIONING.md | IoT | ACTUALIZAR | Anexo operativo; unir con provisioning canonico |
| docs/iot/ESP32_CURRENT_STATE.md | IoT | ACTUALIZAR | Snapshot actual; mantener con fecha |
| docs/iot/ESP32_REVIEW.md | IoT | ACTUALIZAR | Integrar a auditoria tecnica |
| docs/iot/ATTENTION_STARTED_FLOW_EVIDENCE.md | Evidencia IoT | CONSERVAR | Evidencia util para piloto |
| docs/PLAN_ESP32_PROVISIONING_WIFI.md | IoT historico | UNIFICAR | Base de HW-007; archivar como fuente |
| docs/ESP32_BRIDGE_MVP.md | IoT historico | UNIFICAR | Archivar como MVP |
| docs/ESP32_AUDIO_MVP.md | IoT historico | UNIFICAR | Archivar como MVP audio |
| docs/ESP32_CONNECTION_RUNBOOK.md | IoT runbook | ACTUALIZAR | Mantener si sigue funcionando |
| docs/ESP32_CONNECTION_VERSIONS.md | IoT versiones | ACTUALIZAR | Alinear con firmware real |
| docs/WINDOWS_HOTSPOT_BRIDGE.md | IoT runbook | ACTUALIZAR | Mantener como soporte local |
| docs/SECURITY_IOT_RULES.md | Seguridad IoT | ACTUALIZAR | Integrar en seguridad canonica |

### 8.7 IA, proveedores y plataforma JARVIS

| Documento | Area | Clasificacion | Accion |
|---|---|---|---|
| docs/ai/ML_READINESS.md | IA | ACTUALIZAR | Correcto como diagnostico; enlazar con IA-008 |
| docs/AI_AUDIO_FLOW.md | IA/audio | UNIFICAR | Integrar con IoT/AI actual |
| docs/AI_PROVIDER_SETUP.md | IA setup | ACTUALIZAR | Mantener si sigue vigente |
| docs/AI_REAL_CHAT_QUICKSTART.md | IA quickstart | ACTUALIZAR | Cambiar naming JARVIS/Cognitaria |
| docs/OLLAMA_LOCAL_SETUP.md | IA local | ACTUALIZAR | Mantener como runbook |
| docs/JARVIS_LOCAL_PLATFORM.md | Plataforma historica | UNIFICAR | Renombrar hacia Cognitaria/Maximo |
| docs/JARVIS_WEB_PLATFORM.md | Plataforma historica | UNIFICAR | Integrar en App/SW |
| docs/JARVIS_TEST_PLATFORM.md | Plataforma historica | UNIFICAR | Integrar en testing |

### 8.8 Seguridad

| Documento | Area | Clasificacion | Accion |
|---|---|---|---|
| docs/security/SECURITY_AUDIT.md | Seguridad | ACTUALIZAR | Convertir en plan de remediacion |
| docs/SECURITY_BASELINE.md | Seguridad | ACTUALIZAR | Unificar con auditoria actual |
| docs/SECURITY_SCALABILITY_OPENAI.md | Seguridad/IA | UNIFICAR | Integrar con politica IA y datos |

### 8.9 Auditorias tecnicas y reportes de estado

| Documento | Area | Clasificacion | Accion |
|---|---|---|---|
| docs/technical/FULL_REPOSITORY_AUDIT.md | Auditoria tecnica | CONSERVAR | Fuente tecnica de auditoria |
| docs/technical/REPO_AUDIT.md | Auditoria tecnica | UNIFICAR | Integrar en FULL_REPOSITORY_AUDIT |
| docs/technical/EXECUTIVE_TECHNICAL_REPORT.md | Reporte tecnico | CONSERVAR | Util para pitch tecnico |
| docs/technical/DOCUMENTATION_STATUS.md | Documentacion | ACTUALIZAR | Actualizar tras este audit |
| docs/technical/BUILD_STATUS.md | Build | ACTUALIZAR | Revalidar build actual |
| docs/technical/NEXT_STEPS.md | Roadmap corto | UNIFICAR | Integrar en matriz 60 dias |
| docs/technical/API_CONTRACTS.md | API | ACTUALIZAR | Alinear con backend actual |
| docs/technical/BACKEND_FOUNDATION.md | Backend | UNIFICAR | Integrar en SW-008 |
| docs/technical/DATABASE_MODEL.md | Datos | UNIFICAR | Integrar en ARQ-009/010 |
| docs/technical/DEVICE_DOMAIN.md | Device | UNIFICAR | Integrar en ARQ/SW |
| docs/technical/EVENT_DOMAIN.md | Event | UNIFICAR | Integrar en Event Domain |
| docs/technical/KNOWLEDGE_DOMAIN.md | Knowledge | UNIFICAR | Integrar en Knowledge Domain |
| docs/technical/VALIDATION_DOMAIN.md | Validation | UNIFICAR | Integrar en Validation Domain |
| docs/architecture/ARCHITECTURE_REVIEW.md | Revision arquitectura | ACTUALIZAR | Mantener como diagnostico tecnico |
| docs/backend/BACKEND_REVIEW.md | Backend review | ACTUALIZAR | Revalidar contra codigo actual |
| docs/frontend/FRONTEND_REVIEW.md | Frontend review | ACTUALIZAR | Revalidar contra codigo actual |
| docs/database/DATABASE_AUDIT.md | DB audit | ACTUALIZAR | Revalidar con schema actual |

## 9. Estado de soporte por comite

### Evaluador Fondo Emprender

La documentacion tiene buena narrativa y evidencia tecnica parcial, pero no esta lista para radicar. Faltan soportes externos y evidencia de mercado. La matriz FE-003 y FE-010 son correctas, pero describen pendientes, no pruebas logradas.

### Arquitecto Empresarial

La vision esta bien formulada: Cognitaria Systems, Maximo Core y Maximo Node tienen coherencia. El riesgo es que la carpeta `docs` mezcle vision canonica con historicos JARVIS/MVP, diluyendo el mensaje.

### CTO

La arquitectura objetivo es fuerte. Hay DDD, IoT, datos, IA, backend y escalabilidad. Falta cerrar brecha entre diseno y estado real de codigo, builds, pruebas y demo reproducible.

### Consultor financiero

El presupuesto y flujo de caja son preliminares. El flujo actual evidencia caja negativa si no se ajusta pricing, ventas o contratacion. Se requiere modelo financiero editable, supuestos, cotizaciones y escenarios.

### Consultor juridico colombiano

Para SAS hay base conceptual, pero no documentos juridicos. Se requiere validacion RUES/SIC, objeto social, CIIU, estatutos/minuta, politica de datos, consentimientos, contratos piloto y terminos de servicio.

### Especialista startups SaaS

Hay vision de plataforma y arquitectura enterprise, pero para inversion faltan traccion, mercado cuantificado, CAC/LTV, pricing validado, primeros usuarios, pipeline, one-pager, pitch deck y data room.

### Auditor documental

La documentacion debe pasar por saneamiento: declarar CKS como fuente canonica, mover historicos a archivo, crear indice ejecutivo y reducir duplicados antes de compartir con terceros.

## 10. Matriz de prioridades - proximos 60 dias

| Prioridad | Dias | Entregable | Responsable | Documentos afectados | Resultado esperado |
|---|---:|---|---|---|---|
| P0 | 1-3 | Declarar fuente canonica `docs/CKS` y politica de archivo | Auditor documental | CKS-GOV-001/005 | Evitar confusion documental |
| P0 | 1-5 | Crear indice ejecutivo para terceros | Arquitecto Empresarial | Nuevo `00_RESUMEN_EJECUTIVO.md` | Documento simple para familia, gestor, inversionista |
| P0 | 1-7 | Validar gestor SENA y convocatoria vigente | Consultor Fondo Emprender | FE-002, FE-010 | Saber si se puede presentar y bajo que reglas |
| P0 | 1-10 | Validar nombre en RUES y marca en SIC | Juridico | LEG pendientes, FE-003 | Reducir riesgo de marca/SAS |
| P0 | 1-15 | Ejecutar 9 entrevistas | Product Manager / Comercial | 04_ENTREVISTAS, FE-008 | Evidencia comercial inicial |
| P0 | 1-15 | Crear consentimientos para entrevistas/pilotos | Juridico | 16_LEGAL, FE-003 | Evidencia usable legalmente |
| P1 | 10-20 | Obtener 3 cartas de intencion | Comercial | 05_CARTAS_INTENCION, FE-003 | Traccion comercial |
| P1 | 10-25 | Ejecutar piloto Maximo Node V1 | CTO / IoT | business/PILOT_PLAN_V1, 06_PILOTOS | Fotos, video, logs, acta |
| P1 | 15-25 | Crear BOM Maximo Node y cotizaciones | IoT / CFO | HW, FE-004 | Costos soportados |
| P1 | 15-30 | Convertir flujo de caja a `.xlsx` | CFO | FE-009 | Modelo financiero editable |
| P1 | 20-30 | Grabar demo 2-5 minutos | CTO / Producto | FE-003, iot evidence | Evidencia visual |
| P2 | 25-35 | Crear pitch deck 10 slides | Especialista SaaS | FE-001, arquitectura, finanzas | Pitch inicial listo |
| P2 | 25-35 | Crear one-pager comercial | Comercial | FE-001 | Envio rapido a prospectos |
| P2 | 30-40 | Crear politica tratamiento de datos | Juridico | 16_LEGAL | Cumplimiento minimo |
| P2 | 30-45 | Crear minuta/estatutos SAS borrador | Juridico | 01_EMPRESA, 16_LEGAL | Preparacion constitucion |
| P2 | 35-45 | Consolidar documentos duplicados | Auditor documental | Todos los UNIFICAR | Reducir ruido |
| P3 | 40-50 | Actualizar build/test status real | CTO | technical/BUILD_STATUS | Credibilidad tecnica |
| P3 | 40-55 | Crear data room inversion inicial | Especialista SaaS / CFO | FE, finanzas, pitch | Preparacion inversion |
| P3 | 45-60 | Crear roadmap producto/comercial 6 meses | Product Manager | 14_ROADMAP | Ejecucion ordenada |
| P3 | 45-60 | Version v02 del paquete Fondo Emprender | Consultor FE | FE-001..FE-010 | Paquete radicable si hay convocatoria |

## 11. Orden recomendado de unificacion

1. Fondo Emprender: consolidar todo en `docs/CKS/08_FONDO_EMPRENDER`.
2. Validacion comercial: mover piloto real y entrevistas a CKS.
3. Arquitectura: dejar `ARQ-008`, `ARQ-009`, `ARQ-010`, `SW-008`, `HW-007` como canonicos.
4. IoT: dejar `docs/iot` como anexos operativos y `HW-007` como estrategia.
5. IA/JARVIS: renombrar o archivar docs JARVIS para que la marca externa sea Cognitaria/Maximo.
6. Auditorias tecnicas: crear un indice unico que apunte a reportes actuales.

## 12. Decision documental final

La carpeta `docs` si soporta la tesis de que Cognitaria es un proyecto serio, con pensamiento tecnico y empresarial avanzado.

Pero no soporta aun, sin trabajo adicional, una radicacion solida ante Fondo Emprender ni una ronda de inversion. La brecha principal no es escribir mas arquitectura; es conseguir evidencia real y ordenar lo existente.

Decision del comite:

- CONSERVAR CKS como sistema documental canonico.
- ACTUALIZAR Fondo Emprender con convocatoria, gestor y evidencia real.
- UNIFICAR documentos historicos/MVP para reducir duplicidad.
- ELIMINAR del canon documentos personales o historicos una vez respaldados.
- PENDIENTE: legal, finanzas editables, validacion comercial y pitch.

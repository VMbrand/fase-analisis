# Checklist Fondo Emprender - Cognitaria Systems S.A.S.

Fecha de referencia: 2 de junio de 2026.

Este checklist organiza lo que debe estar listo antes de presentar Cognitaria / Maximo Core ante un gestor SENA. No reemplaza la revision del gestor, contador, abogado o Camara de Comercio.

## 1. Documentos legales y societarios

| Item | Estado sugerido | Evidencia |
| --- | --- | --- |
| Validacion de requisitos del emprendedor ante SENA | Pendiente | Acta o correo del gestor. |
| Consulta de homonimia en RUES para Cognitaria Systems S.A.S. | Pendiente | Captura o certificado de consulta. |
| Consulta de marca ante SIC | Pendiente | Busqueda preliminar por clases. |
| Definicion de razon social y nombre comercial | Parcial | `docs/MODELO_CORPORATIVO_FONDO_EMPRENDER.md`. |
| Objeto social propuesto | Parcial | Seccion de objeto social del modelo corporativo. |
| CIIU tentativos validados | Pendiente | Concepto de contador o Camara de Comercio. |
| Estatutos o minuta S.A.S. | Pendiente | Borrador revisado. |
| Politica de tratamiento de datos personales | Pendiente | Documento legal y operativo. |
| Contrato base de servicio / SaaS / soporte | Pendiente | Plantilla contractual. |
| Formatos de consentimiento de pilotos | Pendiente | Formato firmado o digital. |

## 2. Evidencias tecnicas

| Item | Estado sugerido | Evidencia |
| --- | --- | --- |
| Repositorio con codigo fuente organizado | Parcial | README, backend, frontend, firmware. |
| Arquitectura tecnica documentada | Parcial | `docs/ARCHITECTURE.md`, `context/architecture.md`. |
| Docker Compose funcional | Parcial | `deployment/docker-compose.yml`. |
| Backend Spring Boot documentado | Parcial | Servicios y controllers existentes. |
| Base de datos MySQL 8 estandarizada | Parcial | `deployment/mysql/init/*.sql`. |
| Diccionario de datos | Listo | `docs/DICCIONARIO_DATOS_COGNITARIA.md`. |
| Seguridad IoT y tokens documentados | Parcial | `docs/SECURITY_BASELINE.md`, `docs/SECURITY_IOT_RULES.md`. |
| Demo local reproducible | Parcial | `QUICK_START.md`, `docs/LOCAL_RUNBOOK.md`. |
| Registro de eventos ESP32 en JSON | Parcial | `context/event_schema.md`, firmware. |
| Dashboard local o web funcional | Parcial | `frontend/jarvis-web/`. |
| Plan de provisioning WiFi ESP32 | Listo | `docs/PLAN_ESP32_PROVISIONING_WIFI.md`. |

## 3. Evidencias fisicas

| Item | Estado sugerido | Evidencia |
| --- | --- | --- |
| Prototipo ESP32 ensamblado | Parcial | Fotos, video, lista de componentes. |
| Diagrama electrico basico | Pendiente | Imagen o documento tecnico. |
| Carcasa o montaje demostrable | Pendiente | Fotos o cotizacion. |
| Servidor local o mini PC definido | Pendiente | Cotizacion y ficha tecnica. |
| Video ESP32 -> backend -> dashboard | Pendiente | Video demo de 2 a 5 minutos. |
| Manual de instalacion piloto | Pendiente | Documento operativo. |
| Inventario de componentes por unidad | Pendiente | BOM y costos. |

## 4. Evidencias comerciales

| Item | Estado sugerido | Evidencia |
| --- | --- | --- |
| 1 entrevista segmento Home | Pendiente | Registro estructurado. |
| 1 entrevista segmento Taller | Pendiente | Registro estructurado. |
| 1 entrevista segmento Care o profesional independiente | Pendiente | Registro estructurado. |
| 3 dolores de cliente por segmento | Pendiente | Tabla `pain_points`. |
| Disposicion de pago preliminar | Pendiente | Entrevistas y notas. |
| Cartas de intencion | Pendiente | PDF firmado o correo formal. |
| Definicion de paquetes comerciales | Parcial | Modelo corporativo. |
| Estrategia de precios inicial | Pendiente | Modelo financiero. |
| Video pitch comercial | Pendiente | Guion y grabacion. |

## 5. Modelo financiero

| Item | Estado sugerido | Evidencia |
| --- | --- | --- |
| Costo unitario Maximo Node | Pendiente | BOM, sensores, carcasa, mano de obra. |
| Costo servidor local | Pendiente | Cotizaciones. |
| Costo instalacion y soporte | Pendiente | Horas, transporte, herramientas. |
| Nomina y prestaciones | Pendiente | Proyeccion 12 y 24 meses. |
| Proyeccion de ventas | Pendiente | Clientes, planes, mensualidades. |
| Punto de equilibrio | Pendiente | Hoja financiera. |
| Uso detallado del capital semilla | Pendiente | Rubros conectados a metas. |
| Flujo de caja | Pendiente | Archivo financiero. |

## 6. Pilotos

| Item | Estado sugerido | Evidencia |
| --- | --- | --- |
| Piloto Home definido | Pendiente | Objetivo, criterios de exito, consentimiento. |
| Piloto Taller definido | Pendiente | Objetivo, criterios de exito, consentimiento. |
| Piloto Care definido con riesgo controlado | Pendiente | Enfoque documental, no diagnostico. |
| Metricas por piloto | Pendiente | `pilot_metrics`. |
| Evidencia de instalacion | Pendiente | Fotos, video, logs. |
| Feedback de usuario | Pendiente | `feedback_events`. |

## 7. Datos y seguridad

| Item | Estado sugerido | Evidencia |
| --- | --- | --- |
| Clasificacion de privacidad por tabla | Listo | Diccionario de datos. |
| Consentimiento para datos personales | Pendiente | Formato y `data_consents`. |
| Prohibicion de IA externa sin autorizacion | Parcial | Documentos de seguridad. |
| Separacion entre datos crudos y sanitizados | Listo en esquema | `sanitizedNotes`, `sanitizedComment`, `sanitizedContent`. |
| Politica de anonimizado | Pendiente | Documento operativo. |
| Backups y restauracion | Pendiente | Runbook. |
| Control de acceso por roles | Parcial | MVP con tokens; falta RBAC completo. |

## 8. Material de presentacion

| Item | Estado sugerido | Evidencia |
| --- | --- | --- |
| Plan de negocio Fondo Emprender | Pendiente | Documento central. |
| Pitch deck | Pendiente | Presentacion ejecutiva. |
| Video demo tecnico | Pendiente | Demo local. |
| Video pitch comercial | Pendiente | Problema, solucion, mercado, equipo. |
| Anexos tecnicos | Parcial | Docs y esquemas. |
| Cotizaciones | Pendiente | Hardware, servidor, herramientas. |
| Roadmap tecnico y empresarial | Parcial | Docs existentes. |

## 9. Mensaje clave para el gestor

Cognitaria no es solo una aplicacion. La unidad productiva integra codigo fuente, firmware ESP32, hardware instalable, servidor local, base de datos, dashboard, soporte y datos anonimizados para aprendizaje futuro. La IA se plantea como evolucion controlada desde backend, no como promesa prematura ni conexion directa desde el dispositivo.


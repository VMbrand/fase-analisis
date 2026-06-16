# Pilot Validation Plan - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Estado: plan; no confirma pilotos ejecutados

## 1. Proposito

Definir como validar Cognitaria mediante pilotos reales, con alcance pequeño,
consentimiento, metricas verificables y sin inventar evidencia.

El piloto no busca demostrar toda la vision. Busca responder:

1. ¿El problema existe?
2. ¿El evento elegido representa una actividad util?
3. ¿El flujo tecnico funciona de forma suficiente?
4. ¿La persona entiende la interfaz?
5. ¿Existe interes en continuar o pagar?

## 2. Estado actual

- No se encontraron pilotos ejecutados con evidencia verificable.
- `PILOT_PLAN_V1.md` define un piloto Taller de 30 dias; es plan, no resultado.
- FE-008 contiene filas “Por definir” y estados pendientes.
- No se encontraron consentimientos firmados.
- No se encontraron fotos/videos/exports/actas de piloto en `docs`.
- Evidencia comercial permanece pendiente.
- Demo tecnica y local-demo permanecen pendientes.
- MVP esta `BLOCKED`.
- Heartbeat no es durable.
- Dashboard usa seeds.
- Flujo IoT esta implementado/documentado, pero no revalidado E2E.

## 3. Hipotesis de piloto

### Hipotesis principal

Una operacion pequeña con actividad fisica repetitiva obtiene valor al registrar
un evento simple mediante Maximo Node y visualizarlo con fecha y trazabilidad.

### Hipotesis secundarias

- El usuario aprende el flujo en menos de una sesion corta.
- El evento elegido corresponde a una necesidad real.
- La conectividad es suficiente o revela requisitos offline.
- El dashboard facilita revisar actividad.
- El cliente propone extensiones concretas.
- Existe voluntad de continuar bajo condiciones definidas.

Estas hipotesis se validan o rechazan; no se redactan como conclusiones previas.

## 4. Perfil de piloto ideal

| Perfil posible | Problema observable | Ventaja | Riesgo | Recomendacion |
|---|---|---|---|---|
| Taller mecanico | Inicio/recepcion/estado de actividad | Operacion fisica clara, B2B | WiFi, adopcion, evento sin contexto | Primera opcion |
| Recepcion/negocio pequeño | Llamado, atencion, entrega | Flujo simple y frecuente | Puede requerir integracion POS | Segunda opcion |
| Pyme operativa | Incidente/checkpoint/solicitud | Dolor y capacidad de pago | Scope puede crecer | Limitar a un proceso |
| Consultorio/servicio profesional | Tarea administrativa | Valor documental | Datos sensibles/regulacion | Solo administracion; no criterio profesional |
| Hogar inteligente basico | Alerta/boton/estado | Instalacion visible | Menor ticket y soporte disperso | Exploratorio |

No usar nombres reales hasta tener autorizacion y registro formal.

## 5. Seleccion de vertical

Puntuar 1-5:

| Criterio | Peso |
|---|---:|
| Dolor actual y frecuente | 20% |
| Evento medible | 15% |
| Acceso a decisor | 15% |
| Bajo riesgo legal | 15% |
| Facilidad de instalacion | 10% |
| Disposicion de pago | 15% |
| Potencial de repeticion | 10% |

La vertical se elige despues de entrevistas, no por preferencia tecnica.

## 6. Criterios para aceptar un piloto

El candidato debe tener:

- problema actual descrito por el responsable;
- evento/flujo concreto;
- responsable del piloto;
- decisor o patrocinador identificado;
- autorizacion escrita;
- consentimiento para datos/evidencia;
- ubicacion y conectividad revisadas;
- duracion definida;
- horario/soporte acordado;
- metricas minimas;
- datos permitidos/prohibidos;
- riesgo y contingencia;
- criterio de cierre;
- acuerdo sobre costos, aunque sea piloto sin cobro.

Rechazar o aplazar si:

- espera IA autonoma;
- exige diagnostico/decision profesional;
- requiere seguridad productiva no implementada;
- quiere datos de terceros sin autorizacion;
- depende de heartbeat durable antes de implementarlo;
- no permite evidencia minima;
- no hay responsable.

## 7. Alcance minimo recomendado

### Incluido

- un Maximo Node;
- un boton/evento;
- WiFi controlado;
- `user.attention_started` o evento redefinido con contrato;
- event-service/MySQL;
- vista simple de historial;
- soporte en horario acordado;
- entrevista inicial/cierre.

### Excluido

- voz/audio;
- IA externa con datos del cliente;
- recomendaciones;
- Automation;
- actuadores;
- Learning;
- cloud publico;
- SLA productivo;
- integraciones ERP/POS;
- datos sensibles.

## 8. Criterios de entrada tecnica

Antes de instalar:

- [ ] Backend/frontend/firmware builds verdes.
- [ ] Compose/DB validado.
- [ ] Device/event smoke tests.
- [ ] Evento persiste tras reinicio.
- [ ] Dashboard consume API real.
- [ ] Error downstream no es 200.
- [ ] Logs sin secrets.
- [ ] Device ID/key de piloto controlados.
- [ ] Heartbeat etiquetado o durable.
- [ ] Manual de instalacion.
- [ ] Plan de rollback/retiro.

Sin estos gates se permite una demo interna, no un piloto con tercero.

## 9. Metricas de piloto

No asignar resultados antes de ejecutar.

### Tecnicas

| Metrica | Definicion | Fuente |
|---|---|---|
| Eventos enviados | Intentos del dispositivo | Serial seguro |
| Eventos aceptados | Persistencia confirmada | API/DB |
| Duplicados | Mismo eventId repetido | DB |
| Disponibilidad observada | Ventanas con flujo util | Checklist/log |
| Tiempo de respuesta | Boton a visualizacion | Timestamp medido |
| Fallos | Incidentes por categoria | Registro |
| Reconexiones | Perdidas/recuperaciones | Log |
| Tiempo instalacion | Inicio a prueba aprobada | Acta |

### Producto

| Metrica | Metodo |
|---|---|
| Comprension | Tarea sin ayuda tras capacitacion |
| Claridad dashboard | Escala + comentario |
| Utilidad percibida | Entrevista |
| Eventos relevantes | Relevantes/total |
| Mejoras solicitadas | Lista priorizada |
| Frecuencia de uso | Dias/usuarios/eventos |

### Comerciales

| Metrica | Metodo |
|---|---|
| Intencion de continuar | Si/no/condiciones |
| Disposicion de pago | Rango y modalidad |
| Decisor | Identificado/no |
| Carta de intencion | Obtenida/no |
| Referencia | Dispuesto a recomendar/no |
| Siguiente paso | Pago, segundo piloto, ajuste o cierre |

No convertir satisfacción en venta ni interes en contrato.

## 10. Evidencias del piloto

- consentimiento/autorizacion;
- ficha del cliente y responsable;
- plan aprobado;
- foto del prototipo;
- foto de instalacion;
- video continuo de demo;
- capturas del dashboard con fuente;
- requests/responses sanitizados;
- export de eventos;
- logs limpios;
- incidentes;
- entrevista inicial;
- feedback semanal;
- entrevista de cierre;
- acta de cierre;
- carta/correo, si el cliente decide emitirlo;
- costos reales;
- lecciones aprendidas.

Cada evidencia debe usar `TPL-005__evidencia.md` o registro equivalente.

## 11. Privacidad y consentimiento

El consentimiento debe especificar:

- responsable y contacto;
- finalidad;
- datos recolectados;
- fotos/video/testimonio;
- uso ante Fondo Emprender/pitch;
- uso interno;
- plazo;
- revocacion;
- proveedores externos;
- firma/correo verificable.

No capturar:

- datos de clientes finales del piloto;
- placas, historias, conversaciones o documentos innecesarios;
- voz;
- credenciales WiFi;
- secrets/tokens;
- imagen de terceros no autorizados.

## 12. Riesgos

| Riesgo | Impacto | Mitigacion | Evidencia |
|---|---|---|---|
| Falla tecnica | Interrumpe piloto | Prueba interna, rollback, soporte | Incidente |
| WiFi inestable | Eventos perdidos | Survey, retry controlado, registrar | Log |
| Heartbeat volatil | Estado engañoso | No mostrar o hacerlo durable | Restart test |
| Datos sensibles | Incumplimiento | Minimizacion/consentimiento | Checklist |
| Expectativa excesiva | Decepcion | Alcance escrito | Acta inicial |
| IA sobredimensionada | Pitch falso | IA fuera del piloto | Material |
| Hardware provisional | Percepcion baja | Etiquetar prototipo | Brief |
| Bajo uso | Poca evidencia | Evento ligado a rutina concreta | Seguimiento |
| Soporte insuficiente | Abandono | Responsable/horario | Plan |
| Seguridad | Acceso indebido | Red aislada/keys/logs | Review |
| Sesgo de fundador | Conclusiones optimistas | Preguntas neutrales/datos | Entrevista |

## 13. Plan minimo de piloto

1. Preparar y aprobar demo local.
2. Validar flujo tecnico y restart.
3. Ejecutar entrevistas de descubrimiento.
4. Seleccionar candidato real.
5. Definir evento y criterio de valor.
6. Obtener autorizacion y consentimiento.
7. Instalar prototipo.
8. Registrar eventos/incidentes.
9. Recoger feedback.
10. Documentar evidencia.
11. Evaluar continuidad y pago.
12. Decidir siguiente fase.

## 14. Cronograma sugerido

| Etapa | Duracion | Gate |
|---|---:|---|
| Preparacion tecnica | 1 semana | Acceptance local PASS |
| Descubrimiento/seleccion | 1-2 semanas | Problema/candidato |
| Preparacion legal/operativa | 2-5 dias | Consentimiento |
| Piloto corto | 1-2 semanas inicialmente | Uso suficiente |
| Cierre | 2-3 dias | Acta/evidencia |
| Extension | Hasta 30 dias | Solo si aporta aprendizaje |

El plan de 30 dias existente puede usarse, pero un piloto corto permite detectar
fallos antes de comprometer una instalacion larga.

## 15. Decisiones al cierre

| Resultado | Decision |
|---|---|
| Problema + uso + interes | Piloto pagado/segunda iteracion |
| Problema + fallos tecnicos | Estabilizar y repetir |
| Uso sin disposicion de pago | Revisar comprador/modelo |
| Interes sin uso | Redefinir evento/propuesta |
| Sin problema/interes | Descartar segmento |
| Riesgo legal alto | Detener/reformular |

## 16. Definition of Done del piloto

- evidencia completa y consentida;
- metricas calculadas desde fuentes;
- incidentes abiertos/cerrados;
- resultados comparados con hipotesis;
- costos registrados;
- decision del cliente documentada;
- lecciones incorporadas al roadmap;
- ninguna cifra inventada;
- ninguna capacidad futura presentada como usada.

## 17. Uso ante Fondo Emprender

El piloto puede demostrar:

- prototipo;
- ejecucion;
- problema;
- interaccion con cliente;
- aprendizaje;
- costo;
- interes.

No demuestra por si solo:

- mercado total;
- escalabilidad masiva;
- rentabilidad;
- seguridad productiva;
- ventas recurrentes.

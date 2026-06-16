# Technical Priorities - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Estado: backlog priorizado; no representa trabajo ejecutado

## 1. Proposito

Definir prioridades tecnicas reales segun riesgo, capacidad de desbloquear el
MVP, evidencia de negocio y preparacion para Fondo Emprender. La prioridad no
se asigna por novedad tecnologica sino por dependencia, impacto y reduccion de
incertidumbre.

## 2. Criterio de puntuacion

Cada iniciativa se evalua por:

- desbloquea build o runtime;
- desbloquea demo;
- reduce riesgo critico;
- genera evidencia real;
- habilita piloto;
- mejora readiness Fondo Emprender;
- elimina ambiguedad de ownership;
- mejora seguridad;
- costo relativo frente al impacto.

Estados:

- `READY`: puede iniciarse al cumplir la disciplina de rama/issue;
- `PARTIAL`: existe una base, falta estabilizacion;
- `BLOCKED`: depende de un gate anterior;
- `FUTURE`: no debe entrar al MVP actual.

## 3. Matriz de prioridades

| # | Prioridad | Iniciativa | Razon | Impacto MVP | Impacto negocio | Riesgo que reduce | Esfuerzo | Dependencia | Estado | Fase |
|---:|---|---|---|---|---|---|---|---|---|---|
| 1 | P0 | Revisar `.gitignore` y ejecutar secret scan | Protege activos antes del baseline | Alto | Alto | Fuga de secretos | Bajo | Aprobacion baseline | READY | 0 |
| 2 | P0 | Agregar Maven Wrapper | Build backend independiente de maquina | Alto | Medio | Build irreproducible | Bajo | Secret scan | READY | 0 |
| 3 | P0 | Build backend por modulo | Descubre fallos reales y dependencias | Critico | Alto | Roadmap basado en supuestos | Medio | Wrapper | BLOCKED | 0 |
| 4 | P0 | Build frontend | Confirma que la interfaz puede demostrarse | Alto | Alto | Demo rota | Bajo | Lockfile/Node | READY | 0 |
| 5 | P0 | Build firmware | Confirma prototipo fisico | Alto | Alto | Evidencia hardware obsoleta | Bajo | Toolchain | READY | 0 |
| 6 | P0 | Validar ambos Compose y aprobar uno canonico | Unifica runtime | Critico | Alto | Topologias divergentes | Medio | Builds/inventario | BLOCKED | 0-1 |
| 7 | P0 | Crear commit base trazable | Habilita rollback y evidencia | Critico | Alto | Perdida de trazabilidad | Medio | Scan/alcance | BLOCKED | 0 |
| 8 | P0 | Configurar remote oficial | Respaldo y colaboracion | Critico | Alto | Perdida del proyecto | Bajo | Commit base | BLOCKED | 0 |
| 9 | P0 | Uniformar health/readiness P0 | Permite saber si el runtime funciona | Alto | Medio | Falsos positivos | Medio | Runtime local | BLOCKED | 1 |
| 10 | P0 | Estabilizar Device API | Fuente canonica de dispositivos | Critico | Alto | Ownership duplicado | Medio | Builds/DB | BLOCKED | 2 |
| 11 | P0 | Estabilizar Event API | Fuente canonica de eventos | Critico | Alto | Eventos no verificables | Medio | Builds/DB | BLOCKED | 2 |
| 12 | P0 | Heartbeat durable | Estado confiable | Critico | Alto | Demo engañosa | Medio | ADR/device owner | BLOCKED | 2 |
| 13 | P0 | Corregir manejo de errores | No ocultar fallos como exito | Alto | Alto | Diagnostico y confianza | Medio | Contrato error | BLOCKED | 2 |
| 14 | P0 | Crear pruebas API e integracion P0 | Evidencia de devices/events | Critico | Alto | Regresion/E2E desconocido | Medio | Runtime | BLOCKED | 2 |
| 15 | P0 | Conectar dashboard a devices/events reales | Demuestra valor del flujo | Critico | Critico | Producto percibido como maqueta | Medio | Device/Event PASS | BLOCKED | 3 |
| 16 | P0 | Implementar loading/error/empty states | UX honesta ante fallos | Alto | Alto | Estado falso/confusion | Bajo | API client | BLOCKED | 3 |
| 17 | P0 | Implementar JWT y roles | Sustituye identidad manipulable | Critico | Alto | Suplantacion | Alto | ADR identity | BLOCKED | 4 |
| 18 | P0 | Implementar tenant y ownership | Separa datos por cliente | Critico | Critico | Acceso cruzado | Alto | JWT/modelo datos | BLOCKED | 4 |
| 19 | P0 | Device auth individual y revocable | Protege ingestion IoT | Critico | Alto | Spoofing/replay | Alto | Identity/device ADR | BLOCKED | 4 |
| 20 | P0 | Auditoria y error model minimo | Trazabilidad operativa | Alto | Alto | Incidentes sin evidencia | Medio | Identity/correlation | BLOCKED | 4 |
| 21 | P1 | Resolver ADR comercial legacy vs `core_*` | Evita ampliar duplicidad | Medio | Alto | Doble fuente de verdad | Medio | Owners aprobados | READY documental | 5 |
| 22 | P1 | Integrar validation/pilots/evidence | Registra evidencia comercial | Medio | Critico | Validacion fuera del producto | Alto | Security + ADR | BLOCKED | 5 |
| 23 | P1 | Local demo reproducible | Habilita pitch y pruebas | Critico | Critico | Demo artesanal | Medio | Gates 0-5 | BLOCKED | 7 |
| 24 | P1 | Generar paquete de evidencia tecnica | Sustenta MVP y pitch | Alto | Critico | Promesas sin prueba | Bajo | Local-demo | BLOCKED | 7 |
| 25 | P1 | Ejecutar entrevistas y validar problema | Confirma demanda | Bajo tecnico | Critico | Construir sin mercado | Medio | Guion/consentimiento | READY parcial | 8 |
| 26 | P1 | Obtener LOI y preparar piloto real | Valida interes y operacion | Medio | Critico | Readiness bloqueado | Alto | Demo + prospectos | BLOCKED | 8-9 |
| 27 | P1 | Corregir costos, pricing y flujo de caja | Sustenta factibilidad | Bajo tecnico | Critico | Modelo financiero inviable | Medio | Cotizaciones/entrevistas | READY | 8 |
| 28 | P1 | Chat basico seguro | Diferencial asistido | Medio | Medio-alto | PII/localStorage/provider | Alto | Fase 4 | BLOCKED | 6 |
| 29 | P2 | Cloud demo | Acceso remoto controlado | Medio | Medio | Exposicion prematura | Alto | Local-demo/security | FUTURE | 10 |
| 30 | P2 | Activar Learning base supervisado | Memoria cognitiva gobernada | Bajo MVP | Medio futuro | Aprender de datos invalidos | Alto | Pilotos/ADR/datos | FUTURE | 11 |
| 31 | P2 | Recomendaciones candidatas | Apoyo a decisiones | Ninguno MVP | Futuro | Autonomia prematura | Muy alto | Learning estable | FUTURE | 12 |

## 4. P0 - MVP tecnico local

P0 contiene solo lo necesario para declarar un MVP tecnico local demostrable:

1. repositorio seguro y respaldado;
2. builds reproducibles;
3. Compose/runtime local definido;
4. health real;
5. `device-service` sobre `devices`;
6. `event-service` sobre `events`;
7. heartbeat durable o explicitamente fuera de la afirmacion de producto;
8. errores HTTP correctos;
9. flujo persistido y prueba de reinicio;
10. dashboard principal con datos reales;
11. identidad backend;
12. tenant, ownership y device auth;
13. local-demo repetible;
14. evidencia ligada a commit.

No es P0:

- Core comercial completo;
- chat avanzado;
- cloud;
- Learning;
- Automation;
- broker;
- IA con tools.

### Orden P0 estricto

| Orden | Resultado requerido | Gate |
|---:|---|---|
| 1 | Secret scan y alcance Git | 0 |
| 2 | Wrapper y builds clasificados | 1 |
| 3 | Compose canonico y MySQL | 2 |
| 4 | Device/Event + heartbeat | 3 |
| 5 | Dashboard real | 4 |
| 6 | JWT/tenant/ownership/device auth | 5 |
| 7 | Acceptance local-demo | 6 |

Si una tarea falla, se registra el bloqueo y se corrige antes de iniciar una
dependencia posterior. No se reemplaza la salida con mocks silenciosos.

## 5. P1 - Demo, validacion y pilotos

P1 convierte el MVP tecnico en aprendizaje comercial:

- resolver ADR del modelo comercial;
- conectar prospectos, entrevistas, pilotos, evidencias y metricas;
- separar datos demo y reales;
- estabilizar chat solo si identidad e historial son seguros;
- producir video, capturas y reportes;
- ejecutar entrevistas;
- validar costos y precio;
- obtener cartas de intencion verificables;
- ejecutar un piloto controlado;
- actualizar readiness y pitch.

P1 no autoriza cloud ni inteligencia avanzada. Una LOI no sustituye un piloto y
un piloto no sustituye validacion financiera.

## 6. P2 - Escalabilidad e inteligencia progresiva

P2 inicia despues de una demo local estable y evidencia real:

- cloud demo con backup y rollback;
- migraciones versionadas maduras;
- observabilidad y CI/CD;
- LearningObservation con lineage;
- insights revisados;
- patrones y recomendaciones candidatas;
- evaluacion de broker/particionamiento solo por volumen medido.

Escalar no significa multiplicar servicios. Antes de crear uno nuevo se debe
demostrar necesidad por carga, seguridad, lifecycle o ownership.

## 7. No prioridades actuales

- agentes autonomos;
- ML y modelos propios;
- audio avanzado;
- RAG;
- embeddings;
- tool calling operativo;
- app movil;
- microservicios nuevos;
- Kafka/RabbitMQ/MQTT sin caso medido;
- migracion inmediata a PostgreSQL;
- limpieza masiva de tablas;
- rediseño visual completo;
- streaming/WebSockets;
- automatizaciones complejas;
- multi-region;
- Kubernetes.

## 8. Reglas para aceptar trabajo al backlog

Una iniciativa debe indicar:

1. gate que desbloquea;
2. owner tecnico y owner de producto;
3. contrato o ADR aplicable;
4. datos/tablas afectados;
5. amenaza de seguridad;
6. prueba y evidencia esperada;
7. definicion de terminado;
8. rollback;
9. impacto en pitch o piloto;
10. capacidades expresamente fuera de alcance.

Las tareas que no desbloquean un gate, no reducen riesgo ni generan evidencia
se posponen aunque sean tecnicamente atractivas.

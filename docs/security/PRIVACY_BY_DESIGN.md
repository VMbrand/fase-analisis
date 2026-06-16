# Privacy by Design - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Estado: politica arquitectonica propuesta; requiere revision juridica colombiana

## 1. Proposito

Definir como Cognitaria debe proteger datos personales, comerciales,
operativos y cognitivos desde el diseño. Este documento no reemplaza una
politica legal de tratamiento ni asesoria juridica.

## 2. Principios

1. **Finalidad:** cada dato tiene una finalidad informada y verificable.
2. **Minimizacion:** solo se recolecta lo necesario.
3. **Libertad y consentimiento:** el uso adicional requiere autorizacion
   previa, expresa e informada cuando aplique.
4. **Transparencia:** el titular puede conocer que se guarda y para que.
5. **Calidad:** los datos deben ser exactos, actuales y no engañosos.
6. **Acceso restringido:** usuario, rol, tenant y ownership limitan el acceso.
7. **Seguridad:** controles tecnicos, humanos y administrativos.
8. **Confidencialidad:** acceso y divulgacion solo por actores autorizados.
9. **Retencion limitada:** no conservar indefinidamente por comodidad.
10. **Anonimizacion verificable:** eliminar capacidad razonable de
    reidentificacion; seudonimizar no equivale a anonimizar.
11. **Separacion por cliente:** ningun tenant consume datos de otro.
12. **Acceso minimo necesario:** Admin no implica acceso global.
13. **Auditoria:** tratamiento, exportacion y cambios criticos dejan evidencia.
14. **Privacidad por defecto:** lo mas restrictivo se aplica sin accion del
    usuario.

## 3. Clasificacion de datos

La retencion indicada es un punto de decision, no una politica legal aprobada.

| Tipo de dato | Ejemplo | Sensibilidad | Uso permitido | Uso prohibido | Retencion recomendada | Consentimiento |
|---|---|---|---|---|---|---|
| Usuario | nombre, email, rol | CONFIDENTIAL | Cuenta, soporte, seguridad | Marketing o IA no informado | Relacion + periodo legal aprobado | Segun finalidad |
| Credencial | password hash, token | RESTRICTED | Autenticacion | Logs, frontend, texto plano | Minima; revocar/rotar | No sustituye controles |
| Cliente/prospecto | empresa y contacto | CONFIDENTIAL | Validacion y relacion comercial | Compartir o enriquecer sin base | Ciclo comercial + politica | Contacto y comunicaciones |
| Entrevista | respuestas, dolor, notas | CONFIDENTIAL/SENSITIVE | Validacion autorizada | Demo publica, IA/ML no autorizado | Hasta cierre de finalidad | Si |
| Piloto | alcance, participantes | CONFIDENTIAL | Ejecutar y medir piloto | Reutilizar fuera del acuerdo | Contrato + obligaciones | Si hay datos personales |
| Evidencia | fotos, archivos, firmas | CONFIDENTIAL/SENSITIVE | Prueba acordada | Exposicion publica por defecto | Segun contrato/legal | Si identifica personas |
| Carta de intencion | firmantes, condiciones | CONFIDENTIAL | Evidencia comercial | Publicacion sin autorizacion | Periodo societario/legal | Segun documento |
| Evento IoT | tipo, hora, deviceId | INTERNAL/CONFIDENTIAL | Operacion autorizada | Inferir conducta no informada | Ventana operativa definida | Segun contexto |
| Heartbeat | estado, RSSI, uptime | INTERNAL | Salud tecnica | Perfilado de persona | Corto plazo + agregados | Normalmente no, validar contexto |
| Chat | mensajes e historial | CONFIDENTIAL/SENSITIVE | Asistencia solicitada | Entrenamiento o proveedor externo no informado | Ventana configurable | Uso adicional si |
| Soporte | caso, adjuntos, contacto | CONFIDENTIAL/SENSITIVE | Resolver caso | Analitica identificable no informada | Cierre + periodo aprobado | Segun contenido |
| Logs | actor, accion, IP, error | INTERNAL/CONFIDENTIAL | Seguridad y soporte | Prompts, tokens o payloads completos | Corto/medio segun riesgo | Base legal/finalidad |
| Metricas | conteos agregados | INTERNAL | Operacion y evidencia | Reidentificacion | Segun utilidad | No si anonimas de verdad |
| Datos demo | identidades ficticias | PUBLIC/INTERNAL | Demostracion | Mezclarlos con reales | Recreables | No usar personas reales |
| Seeds | catalogos/fixtures | INTERNAL | Inicializacion controlada | Presentarlos como evidencia real | Versionados | No aplica |
| Datos IA | prompt, respuesta, metadata | CONFIDENTIAL | Respuesta autorizada y auditoria minima | Razonamiento interno, secretos, cross-tenant | Politica especifica | Si uso externo/adicional |
| Audio | voz y transcripcion | SENSITIVE | Caso aprobado futuro | MVP actual, grabacion silenciosa | Minima y explicita | Explicito |

## 4. Reglas por modo

### Admin Mode

Puede ver:

- datos del tenant y alcance asignados;
- dispositivos, eventos y health necesarios;
- pilotos, evidencias y metricas autorizadas;
- errores tecnicos redactados;
- auditoria segun rol.

No puede ver:

- passwords, tokens, API keys o credenciales WiFi;
- conversaciones completas sin finalidad y permiso;
- datos de otros tenants;
- payloads crudos si un resumen basta;
- datos sensibles por el solo hecho de ser `ADMIN`;
- razonamiento interno del modelo.

### Client Mode

Puede ver:

- su perfil y recursos propios;
- “Mi dispositivo”, ultima conexion y estado simple;
- historial y chat propios;
- soporte propio;
- avisos y controles de privacidad aplicables.

No puede ver:

- otros clientes o dispositivos;
- ESP32, JSON, microservicios, logs o providers;
- IDs internos innecesarios;
- stack traces o errores downstream;
- configuracion, secretos o auditoria interna.

## 5. Datos demo, seed y reales

| Clase | Identificacion | Ambiente permitido | Regla |
|---|---|---|---|
| Seed estructural | `source=SEED` | local/test | Catalogo o fixture, nunca evidencia |
| Demo sintetica | `source=DEMO`, tenant demo | local-demo/dev controlado | Personas y empresas ficticias |
| Mock UI | etiqueta visible `MOCK` | desarrollo | No mezclar con respuesta API |
| Real | tenant y owner reales | ambiente autorizado | Consentimiento, finalidad y acceso |
| Anonimizado | metodo/version/evidencia | analitica autorizada | Validar riesgo de reidentificacion |

Reglas obligatorias:

- bases o esquemas separados por ambiente;
- no copiar produccion a demo;
- no usar emails, telefonos, firmas, voz o documentos reales en fixtures;
- toda exportacion debe registrar actor, finalidad y destino;
- las seeds no alimentan Learning ni reportes de Fondo Emprender.

## 6. Consentimiento

Debe existir prueba consultable de:

- titular o representante;
- finalidad y alcance;
- datos cubiertos;
- fecha, canal y version del aviso;
- estado `GRANTED`, `REVOKED` o `EXPIRED`;
- actor que registro la evidencia;
- proveedor externo o transferencia aplicable.

Se requiere revision de consentimiento para:

- entrevistas y grabaciones;
- evidencias con personas identificables;
- chat usado para analitica o mejora;
- soporte usado fuera de resolver el caso;
- datos enviados a IA externa;
- aprendizaje o entrenamiento;
- analisis comercial no necesario para la relacion;
- audio, voz o datos sensibles.

Prestacion del servicio no equivale a autorizacion para entrenamiento.
Revocacion debe bloquear usos futuros; la eliminacion debe respetar obligaciones
legales y conservar solo auditoria minima cuando corresponda.

## 7. Retencion y eliminacion

Cada clase de dato necesita:

- owner;
- finalidad;
- plazo;
- evento de inicio del plazo;
- accion: conservar, archivar, anonimizar o eliminar;
- excepcion legal;
- mecanismo de bloqueo por reclamo;
- evidencia de ejecucion.

No se deben activar automaticamente los seeds de
`data_retention_policies`; son propuestas tecnicas. La politica final requiere
aprobacion juridica, financiera y operativa.

El proceso futuro debe soportar:

1. consulta del titular;
2. correccion y actualizacion;
3. prueba de autorizacion;
4. revocacion o supresion cuando proceda;
5. bloqueo por reclamo;
6. exportacion legible;
7. auditoria de respuesta.

## 8. Privacidad en arquitectura

- Identidad y tenant se derivan del backend.
- Recursos se consultan por `tenant + owner + id`.
- Datos sensibles se cifran en transito y, donde aplique, en reposo.
- Logs referencian IDs; no copian contenido completo.
- AI Gateway recibe contexto minimizado y redactado.
- Eventos IoT separan telemetria tecnica de inferencias sobre personas.
- Evidencias pesadas usan almacenamiento con acceso temporal, no URLs publicas.
- Backups conservan el mismo nivel de proteccion y retencion.
- Analitica futura usa datasets versionados, autorizados y con linaje.

## 9. Auditoria minima de privacidad

Registrar:

- actor, rol, tenant y servicio;
- accion y recurso;
- finalidad declarada;
- consentimiento/base aplicable;
- timestamp y correlation ID;
- resultado;
- exportacion, descarga, cambio o eliminacion;
- proveedor externo cuando exista;
- sin incluir secreto ni contenido sensible innecesario.

## 10. Riesgos actuales

- `X-User-Id` invalida aislamiento por usuario.
- No hay tenant en chat, devices o events.
- LocalStorage conserva conversaciones.
- Core expone datos comerciales con `permitAll`.
- Consentimientos existen en SQL, no como capacidad operativa confirmada.
- Audio puede recolectar un dato sensible sin gobierno.
- Datos demo/seeds pueden confundirse con evidencia.
- No hay retencion ni backup/restauracion validados.

## 11. Plan gradual

1. Inventario y clasificacion de datos.
2. Identity baseline y tenant.
3. Ownership y pruebas cross-tenant.
4. Politica legal y avisos de privacidad.
5. Consentimiento versionado y revocable.
6. Retencion, consulta y supresion.
7. Redaccion de logs y errores.
8. Backups cifrados y restore.
9. IA externa solo bajo controles aprobados.
10. Analitica anonimizada con linaje.

## 12. Referencia colombiana

La Ley 1581 de 2012 define autorizacion previa, expresa e informada; principios
de finalidad, libertad, calidad, transparencia, acceso restringido, seguridad y
confidencialidad; derechos de consulta, correccion y supresion; y deberes de
responsables y encargados:

https://www.funcionpublica.gov.co/eva/gestornormativo/norma.php?i=49981

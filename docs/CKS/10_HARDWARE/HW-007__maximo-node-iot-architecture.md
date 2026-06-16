# HW-007 Maximo Node IoT Architecture

## Metadatos

- ID documental: HW-007
- Dominio CKS: 10_HARDWARE
- Fecha de creacion: 2026-06-02
- Ultima actualizacion: 2026-06-02
- Version: v01
- Estado: Borrador
- Responsable principal: Arquitecto IoT
- Corresponsables: Ingeniero Electronico, CTO, Arquitecto Cloud, Arquitecto de Software Enterprise, Especialista en Proteccion de Datos, Product Manager
- Confidencialidad: Interno

## Proposito

Definir Maximo Node como el nodo IoT fisico de Maximo Core. Maximo Node conecta eventos del mundo real con Cognitaria Core mediante hardware confiable, firmware seguro, telemetria controlada, provisioning repetible, actualizaciones OTA, monitoreo y gestion remota.

## Vision IoT

Maximo Node no es "un ESP32 con sensores". Es el punto de presencia fisica de Maximo Core en una sede, proceso o activo operacional.

Debe evolucionar desde un nodo MVP basado en ESP32 hasta una familia de dispositivos administrables, seguros, auditables y aptos para despliegues empresariales con miles o millones de nodos.

## Responsabilidades de Maximo Node

1. Capturar senales fisicas autorizadas.
2. Convertir senales locales en eventos IoT normalizados.
3. Mantener identidad de dispositivo.
4. Operar con conectividad intermitente.
5. Reportar estado, salud, version y errores.
6. Ejecutar comandos remotos solo si estan autorizados por la plataforma.
7. Proteger credenciales, llaves, firmware y configuracion.
8. Recibir actualizaciones OTA controladas.
9. Permitir provisioning seguro en campo.
10. No tomar decisiones empresariales autonomas de alto impacto.

## Lo que Maximo Node no debe hacer

- No ejecutar modelos IA de negocio en fases iniciales.
- No llamar proveedores IA directamente.
- No almacenar datos personales o comerciales innecesarios.
- No decidir automatizaciones criticas sin autorizacion del backend/Core.
- No exponer credenciales WiFi, tokens o llaves en logs.
- No depender de un unico canal de comunicacion para toda la vida del producto.
- No mezclar firmware experimental con firmware productivo.
- No transmitir telemetria cruda ilimitada sin politica.

## Hardware

### Generacion 0: MVP tecnico

Objetivo: validar conexion, provisioning, heartbeat y eventos basicos.

Componentes:

| Componente | Recomendacion | Uso |
|---|---|---|
| MCU | ESP32 DevKit o similar | WiFi, firmware MVP, pruebas de campo |
| Conectividad | WiFi 2.4 GHz | LAN local y hotspot |
| Entrada audio | Microfono analogico o I2S segun disponibilidad | Nivel de audio, no audio crudo por defecto |
| Indicador | LED RGB o LED simple | Estado local |
| Boton | Boton fisico | Factory reset y modo config |
| Energia | USB 5V | Laboratorio y pilotos |
| Carcasa | Prototipo impreso o caja generica | Proteccion basica |

Restricciones:

- No apto aun para ambientes industriales.
- No asumir seguridad fisica fuerte.
- No usar como actuador critico.

### Generacion 1: Pilotos controlados

Objetivo: operar en clientes piloto con mayor confiabilidad.

Componentes:

| Componente | Recomendacion | Uso |
|---|---|---|
| MCU | ESP32-S3 o ESP32-C6 segun disponibilidad | Mejor memoria, seguridad y conectividad |
| Conectividad | WiFi + opcion BLE para provisioning | Instalacion en campo |
| Seguridad | Secure boot y flash encryption si la placa lo soporta | Proteccion firmware |
| Sensores | Modulares por caso de uso | Audio nivel, presencia, boton, ambiente, relays controlados |
| Almacenamiento | NVS segura y particiones OTA | Configuracion y actualizaciones |
| Energia | Fuente certificada 5V/USB-C | Estabilidad electrica |
| Indicadores | LED RGB + boton fisico | Diagnostico local |
| Carcasa | Carcasa con etiqueta QR | Instalacion y soporte |

### Generacion 2: Producto comercial temprano

Objetivo: administrar flotas, OTA estable y seguridad por dispositivo.

Componentes:

| Componente | Recomendacion | Uso |
|---|---|---|
| MCU | ESP32-S3/C6 o SoC IoT equivalente | Firmware productivo |
| Seguridad | Elemento seguro opcional: ATECC608A o equivalente | Llaves por dispositivo |
| Conectividad | WiFi, BLE provisioning, opcion Ethernet/PoE por vertical | Confiabilidad |
| Energia | Fuente certificada, proteccion contra picos | Operacion continua |
| Watchdog | Hardware/software watchdog | Recuperacion automatica |
| Sensores | Placas hijas o puertos modulares | Casos de uso por industria |
| Identidad fisica | QR, serial, lote, revision hardware | Inventario y soporte |
| Diagnostico | LED RGB, boton, puerto debug protegido | Operacion en campo |

### Generacion 3: Escala empresarial

Objetivo: miles de nodos por cliente y administracion centralizada.

Componentes:

- Variantes por entorno: oficina, retail, industria ligera, energia/bateria, gateway.
- Conectividad adicional: LTE-M/NB-IoT donde aplique.
- Certificaciones segun mercado: electricas, radio, seguridad, EMC.
- Secure element por defecto.
- Firmware firmado obligatorio.
- OTA por anillos y rollback automatico.
- Inventario de hardware y firmware desde la plataforma.

## Firmware

### Capas del firmware

| Capa | Responsabilidad |
|---|---|
| Boot Layer | Inicializacion, particiones, version, boot reason, watchdog |
| State Machine | Control de estados obligatorios del nodo |
| Connectivity Layer | WiFi, BLE config, DNS, NTP, reconexion |
| Provisioning Layer | Portal local, QR, payload config, validaciones |
| Security Layer | Identidad, llaves, firma firmware, almacenamiento seguro |
| Telemetry Layer | Heartbeat, metricas, eventos, buffer offline |
| Command Layer | Recepcion y ejecucion de comandos autorizados |
| OTA Layer | Verificacion, descarga, instalacion, rollback |
| Diagnostics Layer | Logs seguros, codigos LED, errores, health checks |
| Sensor/Actuator Layer | Lectura de sensores y salida fisica permitida |

### Versionamiento firmware

Formato:

```text
MAJOR.MINOR.PATCH+hardwareRevision
```

Ejemplo:

```text
0.3.0+esp32devkit
1.0.0+node-g1-r01
```

Reglas:

- `MAJOR`: cambio incompatible de protocolo, particiones o seguridad.
- `MINOR`: nueva capacidad compatible.
- `PATCH`: correccion segura.
- Cada build productivo debe tener hash, fecha, entorno y firma.

## Estados obligatorios

Maximo Node debe implementar una maquina de estados explicita. Los estados minimos obligatorios son:

```text
BOOT
WIFI_CONFIG
WIFI_CONNECTING
ONLINE
OFFLINE_RETRY
FACTORY_RESET
```

### Tabla de estados

| Estado | Proposito | Entrada | Salida valida | Eventos emitidos |
|---|---|---|---|---|
| BOOT | Inicializar hardware, memoria, version, watchdog, sensores y configuracion. | Encendido, reinicio, OTA rollback. | `WIFI_CONNECTING`, `WIFI_CONFIG`, `FACTORY_RESET`. | `device.booted` |
| WIFI_CONFIG | Abrir modo local de configuracion cuando no hay credenciales o fueron borradas. | Sin credenciales, reset, fallo persistente. | `WIFI_CONNECTING`, `FACTORY_RESET`. | `device.config_mode_started`, `device.provisioning_attempted` |
| WIFI_CONNECTING | Intentar conexion a red configurada. | Credenciales disponibles. | `ONLINE`, `OFFLINE_RETRY`, `WIFI_CONFIG`. | `device.wifi_connecting`, `device.wifi_connected`, `device.wifi_failed` |
| ONLINE | Operar normalmente, enviar heartbeat, telemetria y recibir comandos. | WiFi y backend alcanzables. | `OFFLINE_RETRY`, `FACTORY_RESET`. | `device.online`, `device.heartbeat`, `device.telemetry_reported` |
| OFFLINE_RETRY | Recuperar conectividad con backoff y buffer local limitado. | Perdida WiFi/backend. | `ONLINE`, `WIFI_CONFIG`, `FACTORY_RESET`. | `device.offline`, `device.retrying`, `device.buffered_events` |
| FACTORY_RESET | Borrar credenciales, configuracion local permitida y estado operativo no esencial. | Boton fisico largo, comando local protegido, politica remota autorizada. | `WIFI_CONFIG`, `BOOT`. | `device.factory_reset_started`, `device.factory_reset_completed` |

### Transiciones

```text
BOOT
  -> WIFI_CONNECTING      si hay credenciales validas
  -> WIFI_CONFIG          si no hay credenciales
  -> FACTORY_RESET        si boton reset esta presionado al arrancar

WIFI_CONFIG
  -> WIFI_CONNECTING      si recibe configuracion valida
  -> FACTORY_RESET        si usuario confirma reset

WIFI_CONNECTING
  -> ONLINE               si WiFi y backend responden
  -> OFFLINE_RETRY        si WiFi o backend fallan
  -> WIFI_CONFIG          si credenciales fallan sobre limite definido

ONLINE
  -> OFFLINE_RETRY        si se pierde red, backend o autenticacion temporal
  -> FACTORY_RESET        si se activa reset autorizado

OFFLINE_RETRY
  -> ONLINE               si recupera conexion
  -> WIFI_CONFIG          si excede limite de fallos persistentes
  -> FACTORY_RESET        si se activa reset autorizado

FACTORY_RESET
  -> WIFI_CONFIG          despues de limpieza exitosa
  -> BOOT                 si requiere reinicio completo
```

### Indicadores locales

| Estado | LED sugerido | Comportamiento |
|---|---|---|
| BOOT | Blanco | Pulso rapido |
| WIFI_CONFIG | Azul | Parpadeo lento |
| WIFI_CONNECTING | Amarillo | Parpadeo medio |
| ONLINE | Verde | Encendido o pulso lento |
| OFFLINE_RETRY | Naranja/Rojo | Parpadeo doble |
| FACTORY_RESET | Morado/Rojo | Parpadeo rapido hasta reinicio |

## Provisioning

### Objetivo

Permitir instalacion en campo sin recompilar firmware y sin exponer credenciales al backend.

### Flujo MVP

1. Nodo arranca en `BOOT`.
2. Si no tiene credenciales, entra en `WIFI_CONFIG`.
3. Crea AP temporal con nombre:

```text
MAXIMO-NODE-<shortDeviceId>
```

4. Tecnico se conecta por celular o portatil.
5. Portal local solicita SSID, password, URL backend y codigo de instalacion si aplica.
6. Nodo valida campos y guarda configuracion en NVS.
7. Nodo pasa a `WIFI_CONNECTING`.
8. Si conecta, emite `device.provisioned`.
9. Plataforma asocia deviceId con tenant, sede y responsable.

### Evolucion de provisioning

| Fase | Mecanismo | Uso |
|---|---|---|
| MVP | AP temporal + portal local | Laboratorio y pilotos |
| Pilotos | AP temporal + QR + codigo instalacion | Campo controlado |
| Producto | BLE provisioning + app/web autorizada | Mejor UX y seguridad |
| Enterprise | Zero-touch provisioning por lote | Instalaciones masivas |

### Datos locales permitidos

| Dato | Sensible | Regla |
|---|---|---|
| deviceId | No | Estable, no editable por usuario final |
| hardwareRevision | No | Para soporte |
| firmwareVersion | No | Para OTA y monitoreo |
| wifiSsid | Medio | No imprimir completo |
| wifiPassword | Si | No imprimir, no enviar al backend |
| backendBaseUrl | Medio | Validar formato |
| tenantBinding | Medio | Solo despues de asociacion autorizada |
| deviceKey/certificate | Si | Almacenamiento seguro |
| provisioningStatus | No | Diagnostico |

## Seguridad

### Principios

- Identidad unica por dispositivo.
- Credenciales por dispositivo, nunca compartidas por flota.
- Firmware firmado antes de OTA productiva.
- Almacenamiento seguro para secretos.
- Comunicacion cifrada en produccion.
- Comandos remotos autorizados por plataforma.
- Minimo dato sensible en el borde.
- Auditoria de provisioning, OTA, comandos y reset.

### Seguridad por fase

| Fase | Seguridad minima |
|---|---|
| MVP local | API key por dispositivo, LAN confiable, no exponer backend a internet |
| Piloto | TLS, llave por dispositivo, rotacion manual, logs sanitizados |
| Producto | Certificado por dispositivo, secure boot, flash encryption, OTA firmado |
| Enterprise | mTLS, secure element, rotacion automatica, atestacion, politicas por tenant |

### Reglas obligatorias

1. El nodo nunca imprime passwords, API keys, certificados o tokens.
2. El nodo nunca llama proveedores IA.
3. El nodo nunca ejecuta comandos fisicos no autorizados.
4. El nodo debe validar firma de firmware antes de activar OTA.
5. El nodo debe rechazar configuracion incompleta o insegura.
6. El backend debe poder revocar un dispositivo.
7. El factory reset no debe borrar identidad de fabrica si esta protegida.
8. Todo comando remoto debe tener correlacion, origen y expiracion.

## Actualizaciones OTA

### Objetivo

Actualizar firmware sin retirar dispositivos de campo, manteniendo rollback y control de riesgo.

### Modelo OTA

| Elemento | Regla |
|---|---|
| Particiones | A/B o dual OTA donde sea posible |
| Firma | Firmware firmado en piloto avanzado y obligatorio en produccion |
| Descarga | HTTPS en produccion |
| Activacion | Solo despues de verificacion |
| Rollback | Automatico si no reporta health despues de ventana definida |
| Anillos | laboratorio, piloto interno, cliente piloto, produccion parcial, produccion total |
| Auditoria | Cada intento OTA genera evento |

### Estados OTA logicos

```text
OTA_IDLE
OTA_AVAILABLE
OTA_DOWNLOADING
OTA_VERIFYING
OTA_READY_TO_REBOOT
OTA_APPLYING
OTA_CONFIRMED
OTA_ROLLED_BACK
OTA_FAILED
```

Estos estados no reemplazan la maquina principal; viven como subestado dentro de `ONLINE` u operacion controlada.

### Politicas OTA

- No actualizar durante operacion critica.
- No actualizar si energia es inestable cuando exista medicion.
- No actualizar si el nodo esta en `OFFLINE_RETRY`.
- No desplegar a toda la flota sin canary.
- Mantener compatibilidad de protocolo durante al menos una version anterior.

## Monitoreo

### Health del dispositivo

| Metrica | Frecuencia sugerida | Uso |
|---|---|---|
| heartbeat | 30-90 segundos MVP; configurable en produccion | Saber si esta vivo |
| uptime | Cada heartbeat | Diagnostico |
| firmwareVersion | Cada heartbeat | OTA e inventario |
| state | Cada heartbeat y cambio de estado | Operacion |
| wifiRssi | Cada heartbeat | Calidad red |
| heapFree | Cada heartbeat o cada N heartbeats | Salud firmware |
| resetReason | En boot | Diagnostico |
| failedConnectionCount | En retry | Soporte |
| bufferedEventCount | En offline/reconnect | Perdida de datos |
| commandFailures | Por evento | Confiabilidad |

### Alertas

| Alerta | Condicion | Accion |
|---|---|---|
| DeviceOffline | Sin heartbeat sobre umbral | Notificar soporte o responsable |
| WeakSignal | RSSI bajo persistente | Recomendar reubicacion o red |
| FirmwareOutdated | Version menor a politica | Programar OTA |
| RebootLoop | Multiples boots en ventana corta | Bloquear OTA y escalar |
| ProvisioningFailed | Fallos repetidos de WiFi | Soporte instalacion |
| CommandRejected | Comando invalido o no autorizado | Auditoria y revision |
| SecurityAnomaly | Firma invalida, token revocado, endpoint sospechoso | Bloquear dispositivo |

## Telemetria

### Tipos

| Tipo | Descripcion | Destino |
|---|---|---|
| Heartbeat | Estado basico periodico | Device/Event Domain |
| DeviceHealth | Salud tecnica | Monitoring/Audit |
| OperationalSignal | Senal fisica procesada | Event Domain |
| CommandResult | Resultado de comando | Automation/Audit |
| SecurityEvent | Auth, reset, firma, provisioning | Audit/Security |
| OTAEvent | Estado de actualizacion | Device/Audit |

### Contrato base

```json
{
  "schemaVersion": "1.0",
  "deviceId": "node_001",
  "tenantId": "tenant_demo",
  "eventType": "device.heartbeat",
  "timestamp": "2026-06-02T00:00:00Z",
  "correlationId": "corr_123",
  "firmwareVersion": "0.3.0+esp32devkit",
  "hardwareRevision": "esp32devkit",
  "state": "ONLINE",
  "payload": {
    "uptimeMs": 123456,
    "wifiRssi": -62,
    "heapFree": 123456,
    "batteryMv": null,
    "bufferedEventCount": 0
  }
}
```

### Reglas de telemetria

- Telemetria cruda de alta frecuencia no vive en Cognitaria Core.
- El Event Domain normaliza y filtra antes de convertir a evento de negocio.
- El Core recibe hechos operacionales relevantes, no ruido.
- Todo dato personal capturado por sensores debe tener politica legal y consentimiento.
- La frecuencia debe ser configurable por tenant, piloto o tipo de dispositivo.

## Gestion remota

### Capacidades

| Capacidad | Fase | Descripcion |
|---|---|---|
| Ver estado | MVP | Consultar online/offline, version y ultimo heartbeat |
| Reiniciar nodo | Piloto | Comando remoto autorizado |
| Cambiar intervalo heartbeat | Piloto | Configuracion controlada |
| Rotar credencial | Producto | Renovar llave/certificado |
| Programar OTA | Producto | Actualizar por lote/anillo |
| Revocar dispositivo | Producto | Bloquear acceso a plataforma |
| Cambiar backend | Producto | Migracion controlada |
| Diagnostico remoto | Producto | Reporte tecnico sin secretos |
| Gestion por flota | Enterprise | Operaciones masivas por tenant/sede/lote |

### Comandos remotos permitidos

| Comando | Riesgo | Requiere aprobacion |
|---|---|---|
| `device.ping` | Bajo | No |
| `device.set_heartbeat_interval` | Bajo/Medio | Politica |
| `device.restart` | Medio | Si en produccion |
| `device.rotate_credentials` | Alto | Si |
| `device.schedule_ota` | Alto | Si |
| `device.revoke` | Alto | Si |
| `device.factory_reset` | Critico | Aprobacion fuerte y evidencia |
| `device.execute_physical_action` | Variable | Siempre segun riesgo |

### Regla de oro

La gestion remota no reemplaza la gobernanza de Cognitaria Core. Todo comando con impacto operacional debe pasar por intencion, politica, autorizacion y auditoria.

## Integracion con dominios

| Dominio | Interaccion |
|---|---|
| Device Domain | Administra identidad, inventario, estado, firmware y flota de Maximo Node. |
| Event Domain | Recibe telemetria y senales; normaliza eventos antes de Core. |
| Automation Domain | Envia comandos aprobados al nodo y recibe resultados. |
| Customer Domain | Asocia nodo a tenant, sede, contrato y responsable. |
| Business Domain | Define procesos que el nodo observa o afecta. |
| AI Domain | Puede analizar patrones de telemetria o eventos autorizados; nunca accede directo al nodo. |
| Knowledge Domain | Conserva aprendizajes, manuales, fallos y runbooks. |
| Audit Domain | Registra provisioning, OTA, comandos, reset, eventos de seguridad. |
| Integration Domain | Aisla servicios externos de IoT, mensajeria, cloud y webhooks. |
| Cognitaria Core | Coordina politicas, acciones, memoria operacional y autorizaciones. |

## Evolucion a 5 anos

### Ano 1: MVP funcional y pilotos controlados

Objetivo: demostrar utilidad de Maximo Node en campo sin sobreconstruir.

Capacidades:

- ESP32 con provisioning WiFi.
- Estados obligatorios completos.
- Heartbeat y eventos JSON.
- API key por dispositivo.
- Logs sanitizados.
- Factory reset fisico.
- Primer tablero de estado.
- OTA experimental solo en laboratorio o piloto interno.

Riesgo principal:

- Confundir prototipo con producto comercial.

Decision de arquitectura:

- Mantener firmware simple, modular y preparado para seguridad superior.

### Ano 2: Producto piloto administrable

Objetivo: operar multiples nodos por cliente piloto.

Capacidades:

- Identidad por dispositivo.
- Asociacion tenant/sede/dispositivo.
- Provisioning con QR y codigo de instalacion.
- TLS obligatorio fuera de LAN local.
- OTA con rollback en pilotos.
- Monitoreo de salud.
- Alertas basicas.
- Gestion remota limitada.
- Inventario de hardware y firmware.

Riesgo principal:

- Crecimiento de flota sin herramientas de operacion.

Decision de arquitectura:

- Crear Device Domain robusto antes de escalar ventas.

### Ano 3: Producto comercial

Objetivo: vender e instalar con proceso repetible.

Capacidades:

- Firmware firmado.
- Secure boot y flash encryption donde el hardware lo permita.
- Certificado o llave unica por dispositivo.
- OTA por anillos.
- Revocacion remota.
- Diagnostico remoto.
- BLE provisioning o app asistida.
- Politicas de telemetria por tenant.
- Variantes de hardware por caso de uso.

Riesgo principal:

- Costos de soporte por mala instalacion o mala conectividad.

Decision de arquitectura:

- Estandarizar instalacion, indicadores fisicos, runbooks y soporte remoto.

### Ano 4: Escala empresarial

Objetivo: soportar grandes clientes con flotas distribuidas.

Capacidades:

- Gestion por flota, lote, sede y tenant.
- mTLS en despliegues enterprise.
- Secure element en versiones criticas.
- Certificaciones relevantes.
- Edge buffering controlado.
- Politicas de comandos por riesgo.
- Analitica de salud de flota.
- Integracion con sistemas externos mediante Integration Domain.

Riesgo principal:

- Mezclar necesidades enterprise con hardware de bajo costo sin segmentacion.

Decision de arquitectura:

- Crear familia de Maximo Nodes y separar perfiles de riesgo.

### Ano 5: Plataforma IoT escalable

Objetivo: operar miles o millones de nodos con gobernanza, automatizacion y aprendizaje.

Capacidades:

- Zero-touch provisioning por lote.
- Atestacion de dispositivo.
- Rotacion automatica de credenciales.
- OTA inteligente por riesgo y salud.
- Digital twin operacional.
- Deteccion de anomalias de flota asistida por IA.
- Modelos edge ligeros solo para preprocesamiento seguro.
- Integracion con multiples clouds o brokers sin acoplar el Core.
- Cumplimiento y auditoria por industria.

Riesgo principal:

- Que el nodo se vuelva dependencia critica sin redundancia ni gobernanza.

Decision de arquitectura:

- Mantener Maximo Node como edge confiable, no como cerebro empresarial. La inteligencia empresarial permanece gobernada por Cognitaria Core.

## Roadmap tecnico resumido

| Horizonte | Enfoque | Resultado |
|---|---|---|
| 0-6 meses | MVP firmware + provisioning + heartbeat | Nodo instalable en laboratorio/piloto |
| 6-12 meses | Pilotos, seguridad basica, monitoreo | Nodo operable en cliente controlado |
| 12-24 meses | OTA, QR, inventario, TLS | Producto piloto administrable |
| 24-36 meses | Firmware firmado, flotas, revocacion | Producto comercial |
| 36-48 meses | mTLS, secure element, variantes | Enterprise-ready |
| 48-60 meses | Zero-touch, atestacion, digital twin | Plataforma IoT escalable |

## Decisiones pendientes

| Decision | Responsable | Momento recomendado |
|---|---|---|
| Seleccionar placa base Generacion 1 | Ingeniero Electronico / Arquitecto IoT | Antes de pilotos cliente |
| Definir protocolo productivo: HTTP, MQTT o hibrido | Arquitecto IoT / Arquitecto Cloud | Antes de flota > 50 nodos |
| Definir proveedor OTA o implementacion propia | CTO / Arquitecto Cloud | Antes de Ano 2 |
| Definir secure element obligatorio o por perfil | Ingeniero Electronico / Especialista Seguridad | Antes de hardware comercial |
| Definir certificaciones por mercado | CFO / Legal / Hardware | Antes de ventas masivas |

## Documentos relacionados

- `docs/PLAN_ESP32_PROVISIONING_WIFI.md`
- `docs/ESP32_BRIDGE_MVP.md`
- `docs/SECURITY_IOT_RULES.md`
- `docs/CKS/09_ARQUITECTURA/ARQ-008__cognitaria-core-ddd.md`
- `docs/CKS/17_DECISIONES_ARQUITECTONICAS/ADR-0002__maximo-node-como-edge-iot-gobernado.md`


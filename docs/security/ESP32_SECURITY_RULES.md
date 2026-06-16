# ESP32 Security Rules - Cognitaria / Maximo Core

Fecha de corte: 2026-06-14
Aplica a: Maximo Node, firmware ESP32 y bridge backend

## 1. Proposito

Definir reglas para proteger Maximo Node, sus credenciales, eventos y gestion
remota. El firmware actual compilo en una auditoria anterior, pero no fue
compilado ni probado en esta fase.

## 2. Estado real

- Firmware usa `device.heartbeat` y `user.attention_started`.
- Incluye `eventId`, `deviceId`, firmware, payload y metadata.
- Agrega `X-Device-Id` y Bearer API key.
- Password WiFi no se imprime; debe conservarse.
- Credenciales se inyectan por macros de build privado.
- Transporte configurado es HTTP local.
- Backend valida un `deviceId` esperado y una API key compartida.
- Comparacion de key intenta ser constante en tiempo.
- Auth puede deshabilitarse mediante configuracion.
- No hay credencial individual durable, expiracion ni revocacion.
- No se observo anti-replay durable.
- Bridge mantiene heartbeat/estado en memoria.
- `/simulate` no exige autenticacion.
- Codigo de grabacion/audio y endpoint `/audio` permanecen presentes.

## 3. Reglas obligatorias

1. ESP32 nunca llama proveedores IA.
2. ESP32 solo llama al backend/bridge aprobado.
3. No imprimir password WiFi, API key, token o headers de autorizacion.
4. No enviar password WiFi al backend.
5. No guardar secretos en repositorio ni firmware de distribucion.
6. Cada dispositivo debe tener credencial unica.
7. Credenciales deben poder revocarse y rotarse.
8. Backend valida `deviceId`, estado, tenant y credencial.
9. Error de auth debe ser uniforme.
10. Cloud nunca acepta eventos sin autenticacion.
11. Eventos requieren idempotencia, timestamp y proteccion de replay.
12. Heartbeat debe ser durable en la fuente canónica.
13. Payload se limita a campos permitidos.
14. Rate limit protege heartbeat y eventos.
15. Firmware/OTA solo acepta artefactos firmados en una fase futura.
16. Audio permanece deshabilitado para el MVP.
17. Factory reset elimina credenciales y datos de provisioning de forma segura.
18. Logs seriales de produccion no revelan red, backend o datos personales.

## 4. Modelo de identidad de dispositivo

### MVP controlado

- `deviceId` no secreto y registrado previamente.
- API key aleatoria unica por dispositivo.
- Backend almacena solo hash y metadata.
- Scope minimo: `heartbeat:write`, `events:write`.
- Estado: `ACTIVE`, `REVOKED`, `ROTATING`, `DECOMMISSIONED`.
- `lastUsedAt`, version y fecha de rotacion.
- Sin acceso a APIs de usuario, admin, chat o providers.

### Evolucion

- certificado cliente o credencial respaldada por hardware;
- secure boot y flash encryption;
- OTA firmada y rollback protection;
- attestation si el riesgo/escala lo exige;
- provisioning de fabrica controlado.

No introducir PKI/mTLS complejo antes de estabilizar runtime, pero el contrato
debe permitir cambiar de API key a certificado sin cambiar eventos de dominio.

## 5. Provisioning WiFi

### Reglas

- `WIFI_CONFIG` solo se habilita por accion fisica o ventana temporal.
- Punto de acceso de provisioning usa password aleatoria/no default.
- La sesion expira y se cierra despues de configurar.
- Credenciales no aparecen en serial, pantalla, API ni telemetria.
- Validar longitud/formato sin devolver el secreto.
- Almacenar con protecciones disponibles del ESP32; evaluar NVS encryption.
- No incluir SSID/password en crash dumps.
- Permitir borrar red en `FACTORY_RESET`.
- No usar portal abierto en cloud o campo sin ADR.

### Estado actual

El firmware usa macros de build privadas. Esto sirve para laboratorio, no para
operacion de multiples clientes.

## 6. Heartbeat

Contrato minimo:

```json
{
  "eventId": "uuid-or-monotonic-id",
  "deviceId": "maximo_node_01",
  "eventType": "device.heartbeat",
  "timestamp": "2026-06-14T12:00:00Z",
  "firmwareVersion": "0.4.0-attention",
  "payload": {
    "uptimeSeconds": 120,
    "wifiRssi": -62,
    "state": "ONLINE"
  }
}
```

Controles:

- credencial valida;
- device activo y asociado a tenant;
- `eventId` unico;
- timestamp dentro de ventana;
- tamaño y tipos validados;
- persistencia durable antes de responder aceptado;
- `receivedAt` del servidor;
- estado online/offline derivado, no enviado como autoridad;
- no PII, audio o password.

El `AtomicReference` del bridge es solo estado de laboratorio y no prueba
durabilidad.

## 7. Eventos

Para `user.attention_started` y futuros eventos:

- allowlist de `eventType` por firmware/device type;
- idempotencia por `deviceId + eventId`;
- tamaño maximo y profundidad JSON;
- secuencia opcional para diagnostico, no como unica seguridad;
- timestamp del dispositivo y del servidor;
- payload sin datos sensibles;
- validacion de firmware soportado;
- rate limit y deteccion de anomalia;
- cuarentena para firmware revocado;
- respuesta 202/201 solo tras aceptacion real;
- nunca HTTP 200 con `accepted=false`.

## 8. Proteccion contra amenazas

| Amenaza | Riesgo actual | Control requerido |
|---|---|---|
| Spoofing de `deviceId` | Alto | Credencial por dispositivo y binding |
| Replay | Alto | eventId durable, timestamp y replay cache |
| Spam | Alto | Rate limit, cuotas y alertas |
| Key compartida | Alto | Key unica, hash, revocacion |
| Intercepcion HTTP | Alto en red no confiable | TLS y validacion de certificado |
| Enumeracion | Medio | Error 401 uniforme |
| Firmware alterado | Futuro alto | Secure boot/OTA firmada |
| Audio no consentido | Alto | Deshabilitar MVP |
| Fuga serial | Medio | Redaccion y nivel de logs |
| Dispositivo desconocido | Alto | Rechazar y auditar sin revelar existencia |

## 9. Gestion remota y OTA futura

- Inventario de hardware/firmware.
- Canal estable/canary.
- Artefacto firmado y checksum.
- Compatibilidad y espacio verificados.
- Descarga por TLS.
- Rollback si no confirma health.
- Ventana de mantenimiento.
- Auditoria de actor, version y resultado.
- Revocacion de firmware comprometido.
- Factory reset no reinstala credenciales por defecto.

No implementar OTA antes de identidad de dispositivo, persistencia durable y
pruebas de recuperacion.

## 10. Logs y diagnostico

Permitido:

- estado resumido;
- codigo de error interno;
- version de firmware;
- correlation/event ID;
- RSSI y uptime si son necesarios.

Prohibido:

- passwords, API keys o Authorization;
- cuerpo completo de respuestas;
- prompt/transcripcion/audio;
- IP/backend interno en logs de produccion;
- datos personales.

## 11. Checklist antes de cloud

- [ ] Key unica por dispositivo.
- [ ] Hash, scope, expiracion/rotacion y revocacion.
- [ ] Auth no puede deshabilitarse en cloud.
- [ ] TLS activo.
- [ ] Anti-replay e idempotencia durable.
- [ ] Heartbeat durable en device-service.
- [ ] Eventos durables en event-service.
- [ ] Rate limits.
- [ ] `/simulate` deshabilitado/restringido.
- [ ] Audio deshabilitado.
- [ ] Errores de auth uniformes.
- [ ] Firmware no registra secretos.
- [ ] Provisioning y factory reset probados.
- [ ] OTA permanece deshabilitada o firmada.

## 12. Que no implementar todavia

- Audio/STT.
- Llamadas IA desde firmware.
- Automatizaciones remotas.
- OTA sin firma.
- Provisioning cloud masivo.
- Certificados/PKI sin ADR y operacion de lifecycle.
- Acciones de dispositivo iniciadas por respuestas IA.

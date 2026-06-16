# JARVIS Console - Guia para correr la consola ligera

Esta guia te lleva desde cero hasta la primera conversacion con JARVIS en la consola visual ligera.

Para la nueva experiencia principal tipo ChatGPT usa:

```text
frontend/jarvis-web
```

Guia: `docs/JARVIS_WEB_PLATFORM.md`.

La consola no es una landing page. Es el centro de control operativo del MVP #2 para probar:

- Chat con JARVIS.
- Proveedor IA activo: OpenAI, Ollama o mock fallback.
- Estado del AI Gateway.
- Estado del ESP32 Bridge.
- Tools disponibles.
- Eventos, dispositivos, automatizaciones y Learning Lab.

## 0. Que vas a correr

Para la primera interaccion solo necesitas:

- `ai-gateway` en `http://localhost:8087`.
- Consola visual en `http://localhost:8091`.
- Archivo `.env` en la raiz del proyecto.

Los servicios `event-service`, `device-service` y `automation-service` pueden estar apagados al inicio. El chat debe seguir funcionando y la UI debe mostrar esos servicios como no disponibles o pendientes.

## 1. Requisitos

- Docker Desktop abierto.
- Python instalado y disponible como `python`.
- PowerShell.
- OpenAI API key si quieres IA real.

Verificaciones rapidas:

```powershell
docker --version
python --version
```

## 2. Entrar al proyecto

```powershell
cd "C:\Users\Manuel\Desktop\Proyecto Maximo\MPV"
```

## 3. Configurar `.env`

El proyecto ya tiene un archivo `.env` local. Abrelo:

```powershell
notepad .env
```

### Opcion A: usar OpenAI real

Pega tu clave real:

```env
OPENAI_API_KEY=sk-tu_clave_real
OPENAI_MODEL=gpt-5-mini
OPENAI_BASE_URL=https://api.openai.com/v1
OPENAI_MAX_OUTPUT_TOKENS=900
JARVIS_AI_DEFAULT_PROVIDER=auto
```

No pongas comillas alrededor de la clave.

### Opcion B: correr sin clave todavia

Deja:

```env
OPENAI_API_KEY=
JARVIS_AI_DEFAULT_PROVIDER=auto
```

En este modo JARVIS usara `mock fallback`. Sirve para validar la plataforma, pero no es IA real.

### Configuracion ESP32 local

Para probar el puente ESP32 local:

```env
JARVIS_DEVICE_AUTH_REQUIRED=true
JARVIS_ESP32_DEVICE_ID=esp32_01
ESP32_API_KEY=<ESP32_API_KEY>
```

Esa clave es solo para desarrollo local. Cambiala antes de usar hardware real.

## 4. Levantar AI Gateway

En una terminal PowerShell:

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up --build ai-gateway
```

Deja esa terminal abierta. Ahi veras los logs del gateway.

## 5. Validar que el gateway esta vivo

Abre otra terminal PowerShell y ejecuta:

```powershell
curl http://localhost:8087/actuator/health
```

Respuesta esperada:

```json
{"status":"UP"}
```

Si no responde, revisa:

```powershell
docker logs ai-gateway --tail 80
```

## 6. Verificar proveedor IA

```powershell
Invoke-RestMethod http://localhost:8087/api/v1/ai/providers/status
```

Como leer el resultado:

- `selectedProvider: openai`: estas usando OpenAI real.
- `selectedProvider: ollama`: estas usando Ollama local.
- `selectedProvider: mock`: no hay proveedor real configurado.

Para la primera demo ideal, busca que diga `openai`.

## 7. Abrir la plataforma visual

En otra terminal PowerShell:

```powershell
.\tools\jarvis-console\start-console.ps1
```

Abre el navegador en:

```text
http://localhost:8091
```

En la pantalla deberias ver:

- Chat principal.
- Indicador del proveedor IA.
- Estado del gateway.
- Panel de servicios backend.
- Panel ESP32 Bridge.
- Tools.
- Eventos/dispositivos.
- Learning Lab.

## 8. Primera interaccion con JARVIS

En el chat escribe:

```text
Hola, quien eres?
```

Despues prueba:

```text
Que puedes hacer con Proyecto Maximo?
Consulta el estado del sistema
Muestrame eventos recientes
Que sabes del ESP32?
Si la temperatura supera 30 grados, propon una automatizacion
```

Resultado esperado:

- Si configuraste OpenAI, JARVIS responde con IA real usando contexto del proyecto.
- Si no configuraste OpenAI, JARVIS responde indicando que no hay proveedor IA real y que esta en `mock fallback`.

## 9. Probar por terminal tambien

```powershell
python tools\jarvis-chat\chat.py
```

Comandos utiles dentro del CLI:

```text
/estado
/tools
/temperatura
/memoria
/salir
```

## 10. Probar ESP32 Bridge sin hardware

Esto simula que un ESP32 envia un mensaje a JARVIS:

```powershell
$headers = @{
  "X-Device-Id" = "esp32_01"
  "X-Device-Key" = "<ESP32_API_KEY>"
}

$body = @{
  schemaVersion = "1.0"
  firmwareVersion = "0.1.0"
  deviceId = "esp32_01"
  eventType = "user.message"
  payload = @{ message = "Hola JARVIS desde ESP32" }
  metadata = @{ source = "esp32"; transport = "http" }
} | ConvertTo-Json -Depth 10

Invoke-RestMethod `
  -Uri http://localhost:8087/api/v1/bridge/esp32/message `
  -Method Post `
  -Headers $headers `
  -ContentType "application/json" `
  -Body $body
```

Luego abre o refresca:

```text
http://localhost:8091
```

El panel `ESP32 Bridge` debe mostrar el dispositivo `esp32_01` y el ultimo mensaje recibido.

## 11. Estados normales durante la primera prueba

| Estado | Significado |
| --- | --- |
| `OpenAI` | IA real activa con tu API key. |
| `Mock fallback` | La plataforma funciona, pero falta configurar IA real. |
| `Gateway UP` | AI Gateway esta listo. |
| `Event Service DOWN` | Normal si solo levantaste `ai-gateway`. |
| `Device Service DOWN` | Normal si solo levantaste `ai-gateway`. |
| `Automation Service DOWN` | Normal si solo levantaste `ai-gateway`. |
| `ESP32 waiting` | Aun no llego heartbeat/mensaje del ESP32. |
| `ESP32 online` | El bridge recibio un evento o mensaje autenticado. |

## 12. Errores comunes

### El proveedor sigue en `mock`

Revisa que `.env` tenga:

```env
OPENAI_API_KEY=sk-tu_clave_real
```

Despues reinicia:

```powershell
docker compose -f deployment\docker-compose.yml down
docker compose -f deployment\docker-compose.yml --env-file .env up --build ai-gateway
```

### La consola abre, pero no conecta al gateway

Verifica:

```powershell
curl http://localhost:8087/actuator/health
```

Si falla, el gateway no esta arriba.

### Docker dice que el puerto esta ocupado

Revisa contenedores activos:

```powershell
docker ps
```

Para esta primera prueba solo necesitas libre el puerto `8087` para el gateway y `8091` para la consola.

### Los paneles de eventos o dispositivos fallan

Es normal si no levantaste el stack completo. Para la primera conversacion solo necesitas `ai-gateway`.

## 13. Cerrar la demo

Para apagar el gateway:

```powershell
docker compose -f deployment\docker-compose.yml down
```

Si la consola quedo corriendo en Python, puedes cerrar esa terminal o buscar el proceso que usa el puerto `8091`.

## 14. Ruta recomendada despues de la primera interaccion

1. Confirmar OpenAI real.
2. Levantar servicios de eventos/dispositivos.
3. Probar simulador o ESP32 real.
4. Ver eventos entrando en la consola.
5. Probar tools con datos reales.
6. Persistir memoria y feedback del Learning Lab.

## Documentacion relacionada

- `README.md`
- `QUICK_START.md`
- `docs/AI_PROVIDER_SETUP.md`
- `docs/JARVIS_LOCAL_PLATFORM.md`
- `docs/JARVIS_TEST_PLATFORM.md`
- `docs/ESP32_CONNECTION_VERSIONS.md`
- `docs/SECURITY_BASELINE.md`

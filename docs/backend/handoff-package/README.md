# Proyecto Maximo / JARVIS

Plataforma local de IA aplicada a IoT para conectar software, eventos, dispositivos y una capa cognitiva conversacional.

El objetivo del proyecto no es crear un chatbot aislado. JARVIS debe funcionar como una capa cognitiva del sistema: entiende contexto del proyecto, consulta estado, usa herramientas seguras, interpreta eventos, propone automatizaciones y deja preparada la ruta hacia aprendizaje evolutivo.

## Estado Actual

Fecha de referencia: 29 de mayo de 2026.

### Lo que ya funciona

- MVP #1 validado: eventos, simulador, backend local y base de datos.
- Microservicios Java/Spring Boot para eventos, dispositivos, automatizaciones, usuarios y servicios de IA.
- `backend/ai-gateway` como entrada cognitiva principal de JARVIS.
- Endpoint conversacional funcional: `POST /api/v1/ai/chat`.
- Proveedor local real con Ollama y modelo `llama3.1`.
- OpenAI preparado como proveedor opcional futuro.
- Mock fallback como ultimo recurso controlado.
- Context layer en `/context` con arquitectura, estado, hardware, APIs, memoria, roadmap, politicas y tools.
- Memory layer inicial en memoria por sesion.
- Tool layer desacoplada del hardware.
- CLI de chat en `tools/jarvis-chat/chat.py`.
- Consola visual local en `tools/jarvis-console`.
- Plataforma web React tipo ChatGPT en `frontend/jarvis-web`.
- Documentacion tecnica para IA, Ollama, ESP32, seguridad, learning y plataforma local.

### Lo que esta simulado o parcial

- Algunas tools consultan servicios reales si estan levantados; si no, responden con error controlado o estado simulado.
- La memoria conversacional no esta persistida aun en base de datos o Redis.
- Learning Lab esta en fase inicial: heuristicas, sugerencias y feedback basico.
- ESP32 tiene contrato HTTP y firmware `0.3.0` para heartbeat, boton, audio I2S WAV y respuesta por OLED; TTS completo queda para una fase posterior.
- MCP esta disenado conceptualmente, no productivizado como servidor completo.
- Voz, vision artificial y automatizaciones avanzadas no pertenecen a esta fase.

### Proveedor IA actual

La ruta recomendada ahora es:

```text
Usuario / Web / CLI
  -> AI Gateway :8087
  -> Ollama local en Windows :11434
  -> llama3.1
```

Estado validado:

- `ai-gateway`: `UP`
- `selectedProvider`: `ollama`
- `selectedModel`: `llama3.1`
- `selectedType`: `real`
- `mock`: fallback disponible
- `openai`: configuracion opcional, no debe exponerse al frontend ni al ESP32

## Arquitectura

### Vision general

```text
Usuario
  -> Interfaz Web / CLI
  -> AI Gateway
  -> Context Layer
  -> Memory Layer
  -> Tool Layer
  -> Backend Services
  -> Event Bus / Event Service
  -> Dispositivos / ESP32 / Simulador
```

### Flujo conversacional

```text
1. Usuario envia mensaje.
2. Frontend o CLI llama a POST /api/v1/ai/chat.
3. AI Gateway carga contexto del proyecto.
4. AI Gateway consulta memoria de la sesion.
5. AI Gateway detecta si debe preparar tools seguras.
6. Provider Registry selecciona proveedor:
   - ollama, si JARVIS_AI_DEFAULT_PROVIDER=ollama
   - openai -> ollama -> mock, si JARVIS_AI_DEFAULT_PROVIDER=auto
7. Provider genera respuesta.
8. AI Gateway devuelve respuesta, proveedor, modelo, tools, contexto y sugerencias.
```

### Flujo IoT

```text
ESP32 / Simulador
  -> AI Gateway HTTP Bridge / Event Service
  -> Database
  -> Automation Service
  -> AI Gateway tools
  -> UI / CLI / Learning Lab
```

Regla base del sistema:

```text
JARVIS aprende, sugiere y explica.
El backend valida.
El usuario controla.
El sistema audita.
El dispositivo ejecuta solo lo permitido.
```

## Estructura Principal

```text
backend/
  ai-gateway/          Capa cognitiva principal de JARVIS
  ai-service/          Proxy/abstraccion IA secundaria o futura
  event-service/       Recepcion y persistencia de eventos
  device-service/      Dispositivos, estado y registro
  automation-service/  Reglas y automatizaciones

context/
  project_context.md   Identidad y contexto general del proyecto
  architecture.md      Arquitectura esperada
  hardware_map.md      Hardware y dispositivos conocidos
  api_contracts.md     APIs disponibles
  current_state.md     Estado actual operativo
  memory.md            Memoria de proyecto
  roadmap.md           Ruta de evolucion
  esp32_protocol.md    Contrato ESP32

tools/
  jarvis-chat/         Cliente CLI para conversar con JARVIS
  jarvis-console/      Consola visual estatica local
  simulator/           Simulador de eventos sin hardware

frontend/
  jarvis-web/          Plataforma web tipo ChatGPT para JARVIS

esp32/
  firmware/            Firmware ESP32 0.3.0 para heartbeat, audio I2S y OLED

deployment/
  docker-compose.yml   Compose recomendado para MVP #2
```

## Puertos

| Componente | Puerto | Uso |
|---|---:|---|
| AI Gateway | 8087 | Chat, provider status, tools, contexto |
| Event Service | 8082 | Eventos |
| Device Service | 8081 | Dispositivos |
| Automation Service | 8083 | Automatizaciones |
| AI Service | 8085 | Proxy IA secundario |
| Nginx Gateway | 8080 | Entrada stack MVP #1 |
| phpMyAdmin | 8086 | Admin BD local |
| Ollama | 11434 | LLM local |
| Jarvis Console | 8091 | Consola local estatica |
| Jarvis Web | 5173 | Web React en desarrollo |

## Modo de Red Recomendado Para MVP Local

La arquitectura fisica actual del ESP32 no usa la IP Ethernet de la PC. El ESP32 se conecta a la zona WiFi emitida por Windows:

```text
Internet casa LAN
  -> PC Windows
  -> Hotspot Windows 192.168.137.1
  -> ESP32 192.168.137.xxx
  -> AI Gateway http://192.168.137.1:8087
```

Por eso, en el firmware ESP32 el valor recomendado es:

```cpp
const char* GATEWAY_BASE_URL = "http://192.168.137.1:8087";
```

No uses la IP Ethernet de la PC, por ejemplo `192.168.20.77`, cuando el ESP32 esta conectado al hotspot de Windows. Si aparece `HTTP code: -1`, normalmente significa que el ESP32 no pudo abrir conexion TCP con el backend por IP incorrecta, firewall, Docker sin puerto expuesto o gateway apagado.

Comandos clave en Windows:

```powershell
ipconfig
curl.exe http://localhost:8087/actuator/health
curl.exe http://192.168.137.1:8087/actuator/health
curl.exe http://192.168.137.1:8087/api/v1/bridge/esp32/status
docker ps --filter "name=ai-gateway"
```

Abrir firewall para el gateway:

```powershell
New-NetFirewallRule `
  -DisplayName "JARVIS AI Gateway 8087" `
  -Direction Inbound `
  -Action Allow `
  -Protocol TCP `
  -LocalPort 8087 `
  -Profile Any
```

Documentos:

- [docs/WINDOWS_HOTSPOT_BRIDGE.md](./docs/WINDOWS_HOTSPOT_BRIDGE.md)
- [docs/ESP32_CONNECTION_RUNBOOK.md](./docs/ESP32_CONNECTION_RUNBOOK.md)

## Configuracion `.env`

El archivo `.env` vive en la raiz del proyecto y no debe subirse con secretos reales.

Modo recomendado actual con Ollama:

```env
JARVIS_AI_DEFAULT_PROVIDER=ollama
JARVIS_AI_TIMEOUT_MS=180000
JARVIS_BACKEND_TIMEOUT_MS=3000
AI_MOCK_FALLBACK=true

OLLAMA_ENABLED=true
OLLAMA_BASE_URL=http://host.docker.internal:11434
OLLAMA_MODEL=llama3.1
OLLAMA_MAX_OUTPUT_TOKENS=64
OLLAMA_CONTEXT_CHARS=500

OPENAI_API_KEY=
OPENAI_MODEL=gpt-5-mini
OPENAI_BASE_URL=https://api.openai.com/v1
OPENAI_MAX_OUTPUT_TOKENS=900

JARVIS_ESP32_DEVICE_ID=esp32_01
JARVIS_DEVICE_AUTH_REQUIRED=true
ESP32_STALE_AFTER_MS=90000
ESP32_API_KEY=
```

Notas importantes:

- Desde PowerShell, Ollama se prueba con `localhost:11434`.
- Desde Docker, el gateway debe usar `host.docker.internal:11434`.
- `OPENAI_API_KEY` nunca debe estar en frontend, ESP32 ni repositorio.
- `OLLAMA_MAX_OUTPUT_TOKENS=64` mantiene respuestas utiles en equipos CPU.
- Si tienes GPU o mejor rendimiento, puedes subir tokens y contexto.

## Como Correr Localmente

### 1. Verificar Ollama

```powershell
cd "C:\Users\Manuel\Desktop\Proyecto Maximo\MPV"

curl.exe http://localhost:11434/api/tags
```

Debe aparecer `llama3.1` o `llama3.1:latest`.

Si el comando `ollama` esta en PATH:

```powershell
ollama list
ollama pull llama3.1
ollama run llama3.1
```

### 2. Levantar AI Gateway

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up -d --build ai-gateway
```

Health:

```powershell
curl.exe http://localhost:8087/actuator/health
```

Proveedor:

```powershell
curl.exe http://localhost:8087/api/v1/ai/providers/status
```

Resultado esperado:

```json
{
  "selectedProvider": "ollama",
  "selectedModel": "llama3.1",
  "selectedType": "real"
}
```

### 3. Chatear desde CLI

```powershell
python tools\jarvis-chat\chat.py
```

Comandos utiles dentro del chat:

```text
/provider
/estado
/tools
/memoria
/salir
```

Mensajes recomendados:

```text
Hola, quien eres?
Que puedes hacer con Proyecto Maximo?
Consulta el estado del sistema
Muestrame eventos recientes
Que sabes del ESP32?
Si la temperatura supera 30 grados, propon una automatizacion
```

### 4. Abrir consola visual estatica

```powershell
.\tools\jarvis-console\start-console.ps1
```

Abrir:

```text
http://localhost:8091
```

### 5. Abrir plataforma web React

```powershell
cd frontend\jarvis-web
npm install
npm run dev
```

Abrir:

```text
http://localhost:5173
```

La web no usa claves de IA. Solo llama al backend:

```text
POST http://localhost:8087/api/v1/ai/chat
```

## Endpoints Importantes

### AI Gateway

```text
GET  /actuator/health
GET  /api/v1/ai/providers/status
POST /api/v1/ai/chat
GET  /api/v1/ai/tools/available
POST /api/v1/ai/tools/call
GET  /api/v1/ai/context
POST /api/v1/ai/memory/query
GET  /api/v1/bridge/esp32/status
POST /api/v1/bridge/esp32/simulate
POST /api/v1/bridge/esp32/heartbeat
POST /api/v1/bridge/esp32/message
POST /api/v1/bridge/esp32/audio
GET  /api/v1/learning/patterns
GET  /api/v1/learning/suggestions
POST /api/v1/learning/feedback
```

### Contrato de chat

Request:

```json
{
  "message": "Hola, quien eres?",
  "sessionId": "web_123",
  "userId": 1,
  "role": "OPERATOR",
  "inputType": "text",
  "metadata": {
    "source": "jarvis-web",
    "client": "browser"
  }
}
```

Response:

```json
{
  "response": "...",
  "reasoning": "...",
  "provider": "ollama",
  "model": "llama3.1",
  "attemptedProviders": ["ollama"],
  "actionsTaken": [],
  "automationsCreated": [],
  "contextLoaded": {},
  "memoryUpdated": true,
  "suggestions": []
}
```

## Tools de JARVIS

Las tools no deben depender directamente del hardware. JARVIS pide una accion consultiva o propuesta; el backend decide si puede ejecutarse.

Tools iniciales:

| Tool | Estado | Descripcion |
|---|---|---|
| `get_system_status` | Parcial real | Consulta estado del gateway y servicios conocidos |
| `get_last_events` | Real si `event-service` esta levantado | Consulta eventos recientes |
| `read_temperature` | Real si hay eventos | Lee ultimo evento de temperatura |
| `read_distance` | Real si hay eventos | Lee ultimo evento de distancia |
| `create_automation` | Dry-run/controlado | Propone automatizacion sin ejecutar acciones peligrosas |

Si un servicio no esta disponible, la tool debe responder error controlado y no romper la conversacion.

## ESP32

El ESP32 se entiende como puente fisico:

```text
Cliente / Ambiente
  -> ESP32
  -> Backend
  -> AI Gateway
  -> Respuesta / Estado / Evento
  -> UI o dispositivo
```

Payload esperado:

```json
{
  "schemaVersion": "1.0",
  "firmwareVersion": "0.3.0",
  "deviceId": "esp32_01",
  "eventType": "user.message",
  "payload": {
    "message": "Hola JARVIS"
  },
  "metadata": {
    "source": "esp32",
    "transport": "http"
  }
}
```

Versiones de conectividad:

| Version | Transporte | Estado | Objetivo |
|---|---|---|---|
| V1 | HTTP local | Actual/MVP | Enviar eventos, heartbeat y mensajes simples |
| V2 | MQTT | Futuro | Topics versionados, QoS y simulador compatible |
| V3 | Bidireccional segura | Futuro | Comandos validados, confirmacion y device shadow |

Documentos principales:

- [docs/ESP32_BRIDGE_MVP.md](./docs/ESP32_BRIDGE_MVP.md)
- [docs/ESP32_AUDIO_MVP.md](./docs/ESP32_AUDIO_MVP.md)
- [docs/AI_AUDIO_FLOW.md](./docs/AI_AUDIO_FLOW.md)
- [docs/ESP32_CONNECTION_VERSIONS.md](./docs/ESP32_CONNECTION_VERSIONS.md)
- [docs/LOCAL_RUNBOOK.md](./docs/LOCAL_RUNBOOK.md)
- [docs/SECURITY_IOT_RULES.md](./docs/SECURITY_IOT_RULES.md)

Para demos sin hardware, la web puede marcar un estado ESP32 simulado desde el panel `ESP32 Bridge`. Esa accion no toca hardware, no usa secretos y debe mostrarse como `simulated`.

## Seguridad Base

Principios:

- La IA nunca ejecuta hardware directamente.
- La IA propone.
- El backend valida.
- El usuario o politica segura aprueba.
- El sistema audita.
- El ESP32 ejecuta solo comandos permitidos.

Controles actuales/preparados:

- Variables sensibles en `.env`.
- API key por dispositivo ESP32.
- CORS controlado para frontend local.
- Tools con allowlist.
- Dry-run para automatizaciones propuestas.
- Errores controlados.
- Healthchecks.
- Separacion entre proveedor IA y frontend.

Guias base:

- [docs/SECURITY_BASELINE.md](./docs/SECURITY_BASELINE.md)
- [docs/SECURITY_SCALABILITY_OPENAI.md](./docs/SECURITY_SCALABILITY_OPENAI.md)

## Aprendizaje Evolutivo

JARVIS no debe ejecutar autonomia peligrosa en esta etapa. El aprendizaje se construye por fases:

| Fase | Objetivo |
|---|---|
| Fase 0 | Recolectar eventos y feedback |
| Fase 1 | Estadisticas simples |
| Fase 2 | Sugerencias de automatizacion |
| Fase 3 | Aprendizaje con feedback |
| Fase 4 | Automatizacion semiautonoma con aprobacion humana |
| Fase 5 | Agente personal avanzado |

Endpoints iniciales:

```text
GET  /api/v1/learning/patterns
GET  /api/v1/learning/suggestions
POST /api/v1/learning/feedback
```

Documento principal: [docs/LEARNING_AUTOMATION_ROADMAP.md](./docs/LEARNING_AUTOMATION_ROADMAP.md)

## Como se Desarrolla el Proyecto

### Regla de trabajo

Cada nueva capacidad debe entrar primero como contrato, luego simulacion controlada, despues integracion real.

```text
Contrato -> Simulador -> Backend -> Tool -> UI -> Seguridad -> Documentacion
```

### Para agregar una nueva tool

1. Definir nombre, entrada, salida y riesgo.
2. Agregar contrato en `context/tool_definitions.json`.
3. Implementar en `ToolExecutor`.
4. Validar permisos en RBAC/allowlist.
5. Conectar a servicio real si existe.
6. Devolver estado `success`, `failed`, `simulated` o `pending`.
7. Mostrar resultado en CLI/UI.
8. Documentar comportamiento.

### Para agregar un nuevo evento ESP32

1. Definir `eventType`.
2. Definir `schemaVersion`.
3. Documentar payload en `context/esp32_protocol.md`.
4. Enviar desde firmware o simulador.
5. Validar en `event-service`.
6. Probar lectura desde tool.
7. Mostrarlo en consola o web.

### Para agregar una automatizacion

1. Capturar lenguaje natural.
2. Convertir a regla propuesta.
3. Guardar como dry-run.
4. Exigir confirmacion si puede afectar hardware.
5. Auditar decision.
6. Permitir feedback del usuario.

### Para mejorar IA

1. Mantener proveedores desacoplados.
2. No poner secretos en frontend.
3. Ajustar presupuesto de tokens por proveedor.
4. Medir latencia.
5. Usar Ollama para desarrollo local.
6. Usar OpenAI en modo `auto` cuando exista credito.
7. Mantener mock para demos sin proveedor real.

## Roadmap de Siguientes Pasos

### Paso 1: Conversacion local estable

Estado: en progreso avanzado.

- Ollama local funcionando.
- CLI validado.
- Provider status visible.
- Pendiente: mejorar experiencia web final y medicion de latencia.

### Paso 2: Plataforma web operativa

- Consolidar `frontend/jarvis-web` como interfaz principal.
- Mostrar historial local.
- Mostrar provider/model/latency.
- Mostrar eventos recientes.
- Mostrar dispositivos y ESP32 bridge.
- Mostrar tools usadas por respuesta.
- Mostrar Learning Lab basico.

### Paso 3: Backend completo para tools

- Levantar stack completo con event/device/automation services.
- Conectar `get_last_events` a datos reales.
- Conectar `read_temperature` y `read_distance` a ultimos eventos.
- Persistir automatizaciones propuestas.
- Estandarizar errores y estados.

### Paso 4: ESP32 HTTP MVP

- Cargar firmware con WiFi, deviceId y API key.
- Enviar heartbeat.
- Enviar evento `user.message`.
- Mostrar estado en UI.
- Marcar estado `stale` si el heartbeat supera `ESP32_STALE_AFTER_MS`.
- Documentar prueba de punta a punta.

### Paso 5: Memoria persistente

- Pasar memoria de sesion a base de datos o Redis.
- Separar memoria corta, larga, proyecto y eventos.
- Agregar busqueda por categoria.
- Evitar guardar secretos.

### Paso 6: Learning Lab real

- Persistir feedback.
- Detectar patrones simples.
- Generar sugerencias explicables.
- Aceptar/rechazar sugerencias.
- Auditar efectividad.

### Paso 7: Seguridad y escalabilidad

- Rate limiting.
- Auditoria centralizada.
- Roles y permisos mas finos.
- Confirmacion para acciones fisicas.
- Circuit breaker para proveedores IA.
- Observabilidad de latencia, errores y tokens.

### Paso 8: Voz, vision y MCP

- Voz: audio -> speech to text -> AI Gateway.
- Vision: imagen -> vision model -> AI Gateway.
- MCP: servidor de tools/resources/prompts cuando las tools esten maduras.
- MQTT para conectividad IoT escalable.

## Troubleshooting

### `Gateway offline` en la UI

Verifica:

```powershell
curl.exe http://localhost:8087/actuator/health
```

Si falla:

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up -d --build ai-gateway
```

### `selectedProvider` no es `ollama`

Revisa `.env`:

```env
JARVIS_AI_DEFAULT_PROVIDER=ollama
OLLAMA_ENABLED=true
OLLAMA_BASE_URL=http://host.docker.internal:11434
OLLAMA_MODEL=llama3.1
```

Recrea el gateway:

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up -d ai-gateway
```

### Ollama no responde

Prueba:

```powershell
curl.exe http://localhost:11434/api/tags
```

Si no aparece `llama3.1`:

```powershell
ollama pull llama3.1
```

### Ollama responde muy lento

En CPU, `llama3.1` puede tardar. Mantener:

```env
OLLAMA_MAX_OUTPUT_TOKENS=64
OLLAMA_CONTEXT_CHARS=500
JARVIS_AI_TIMEOUT_MS=180000
```

Si tienes GPU, puedes aumentar tokens y contexto.

### `Timeout on blocking read for 3000000000 NANOSECONDS`

Ese mensaje equivale a un timeout de 3 segundos y normalmente aparece cuando JARVIS intenta usar una tool que consulta servicios backend reales, especialmente:

```text
get_last_events -> event-service -> MySQL
read_temperature -> event-service -> MySQL
read_distance -> event-service -> MySQL
```

No significa que Ollama o el chat esten caidos. Significa que `ai-gateway` esta arriba, pero `event-service` y/o `mysql` no estan disponibles.

Para el modo minimo de conversacion IA + ESP32, esto puede quedar en modo degradado:

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up -d ai-gateway
```

Para consultar eventos reales y base de datos, levanta tambien MySQL y Event Service:

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up -d mysql event-service ai-gateway
docker ps --filter "name=mysql-maximo"
docker ps --filter "name=event-service"
curl.exe http://localhost:8082/actuator/health
```

Para probar una escritura real en la base de datos desde PowerShell:

```powershell
$event = @{
  deviceId = "esp32_01"
  eventType = "device.heartbeat"
  payload = @{
    uptimeMs = 12345
    freeHeap = 220000
    rssi = -45
    state = "READY"
  }
  metadata = @{
    transport = "http"
    source = "powershell_test"
  }
  source = "esp32"
} | ConvertTo-Json -Depth 8 -Compress

Invoke-RestMethod -Method Post `
  -Uri http://localhost:8082/api/v1/events `
  -ContentType "application/json" `
  -Body $event
```

Para leer esos eventos desde el AI Gateway:

```powershell
$body = @{
  name = "get_last_events"
  arguments = @{
    deviceId = "esp32_01"
    limit = 3
  }
  role = "OPERATOR"
  confirmed = $false
} | ConvertTo-Json -Depth 8

Invoke-RestMethod -Method Post `
  -Uri http://localhost:8087/api/v1/ai/tools/call `
  -ContentType "application/json" `
  -Body $body
```

Nota: para payloads JSON usa `Invoke-RestMethod` o JSON comprimido. En PowerShell, `curl.exe -d $event` puede partir el JSON si no esta escapado correctamente y el backend lo rechazara.

Si usas toda la plataforma:

```powershell
docker compose -f deployment\docker-compose.yml --env-file .env up -d --build
```

El gateway ahora devuelve un error controlado como `event-service no respondio en 3000 ms` y la conversacion puede continuar.

### OpenAI falla por cuota

Si ves `insufficient_quota`, la key existe pero no tiene credito/billing disponible. Para desarrollo local usa:

```env
JARVIS_AI_DEFAULT_PROVIDER=ollama
```

Para futuro modo automatico:

```env
JARVIS_AI_DEFAULT_PROVIDER=auto
OPENAI_API_KEY=sk-...
OLLAMA_ENABLED=true
```

El orden en `auto` es:

```text
OpenAI -> Ollama -> Mock
```

## Documentacion Principal

- [docs/AI_REAL_CHAT_QUICKSTART.md](./docs/AI_REAL_CHAT_QUICKSTART.md)
- [docs/AI_PROVIDER_SETUP.md](./docs/AI_PROVIDER_SETUP.md)
- [docs/OLLAMA_LOCAL_SETUP.md](./docs/OLLAMA_LOCAL_SETUP.md)
- [docs/JARVIS_LOCAL_PLATFORM.md](./docs/JARVIS_LOCAL_PLATFORM.md)
- [docs/JARVIS_WEB_PLATFORM.md](./docs/JARVIS_WEB_PLATFORM.md)
- [docs/ESP32_CONNECTION_VERSIONS.md](./docs/ESP32_CONNECTION_VERSIONS.md)
- [docs/LEARNING_AUTOMATION_ROADMAP.md](./docs/LEARNING_AUTOMATION_ROADMAP.md)
- [docs/SECURITY_BASELINE.md](./docs/SECURITY_BASELINE.md)
- [docs/MVP2_ARQUITECTURA_IA_COGNITIVA.md](./docs/MVP2_ARQUITECTURA_IA_COGNITIVA.md)

## Criterio de Exito Actual

El proyecto esta en buen punto cuando puedes ejecutar:

```powershell
curl.exe http://localhost:8087/actuator/health
curl.exe http://localhost:8087/api/v1/ai/providers/status
python tools\jarvis-chat\chat.py
```

Y obtener una respuesta similar:

```text
Proveedor: ollama | Modelo: llama3.1
JARVIS: Soy JARVIS, la capa cognitiva del Proyecto Maximo...
```

Ese es el puente funcional para continuar:

```text
chat local -> tools reales -> eventos -> ESP32 -> aprendizaje -> agente seguro
```

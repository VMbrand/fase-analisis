# Multi-Environment Architecture

## 🎯 Objetivo

Permitir que **Proyecto Máximo** funcione con múltiples fuentes de eventos sin cambiar el código backend.

El sistema es agnóstico a **cómo** llegan los eventos, solo le importa **QUÉ** eventos llegan.

## 📊 Arquitectura General

```
┌──────────────────────────────────────────────────────────────────┐
│                    EVENT SOURCES (Múltiples)                     │
├──────────────────────────────────────────────────────────────────┤
│                                                                  │
│  ┌─────────────┐  ┌──────────────┐  ┌────────────┐             │
│  │   ESP32     │  │  Simulator   │  │   MQTT     │   Otros    │
│  │  Hardware   │  │   (Testing)  │  │  Broker    │   ...      │
│  └──────┬──────┘  └──────┬───────┘  └────────┬───┘             │
│         │                 │                   │                 │
│         │ HTTP POST       │ HTTP POST         │ MQTT Subscribe  │
│         │ /api/events     │ /api/events       │ /devices/*      │
│         │                 │                   │                 │
└─────────┼─────────────────┼───────────────────┼────────────────┘
          │                 │                   │
          └─────────────────┼───────────────────┘
                            ▼
                  ┌──────────────────┐
                  │  Event Service   │  ◄─── Single Source of Truth
                  │  (Event Sourcing)│       All events normalized
                  └────────┬─────────┘
                           │
            ┌──────────────┼──────────────┐
            ▼              ▼              ▼
      ┌──────────────┐ ┌─────────┐ ┌──────────┐
      │ Automation   │ │   AI    │ │Dashboard │
      │   Service    │ │ Service │ │(Frontend)│
      └──────────────┘ └─────────┘ └──────────┘
```

## 🌍 Entornos Soportados

### 1️⃣ Development (Local)

**Principal Objetivo**: Desarrollar sin hardware

```
┌─────────────────────────────────────┐
│      Event Simulator (Python CLI)   │
│  - Clap events                      │
│  - Motion events                    │
│  - Temperature readings             │
│  - Button presses                   │
│  - Custom events                    │
└────────────┬────────────────────────┘
             │ HTTP POST
             ▼
    ┌────────────────────┐
    │  Event Service     │
    │  (Port 8082)       │
    └────────────────────┘
```

**Cómo Iniciar**:
```bash
# Opción A: Simulador interactivo
cd tools/simulator
mvn spring-boot:run

# Opción B: CLI Python
python simulator.py clap esp32_01 5
```

**Ventajas**:
- ✅ No requiere hardware
- ✅ Control total sobre eventos
- ✅ Repetible
- ✅ Determinístico para tests
- ✅ Múltiples eventos simultáneos

### 2️⃣ Testing / Integration

**Principal Objetivo**: Verificar con datos realistas

```
┌──────────────────────────────────┐
│  ESP32 Firmware (Real Device)    │
│  - Genuino clap detection        │
│  - Real sensors                  │
│  - Real wireless signal          │
└─────────────┬────────────────────┘
              │ HTTP POST
              │ Port 8080 (Nginx)
              ▼
        ┌─────────────┐
        │   Event     │
        │   Service   │
        └─────────────┘
```

**Cómo Iniciar**:
```bash
# 1. Cargar firmware en ESP32
cd esp32/firmware
platformio run -t upload

# 2. Configurar WiFi en ESP32
# Edit src/main.cpp: ssid, password, backendUrl

# 3. Sistema se conecta automáticamente y envía eventos
```

**Ventajas**:
- ✅ Comportamiento realista
- ✅ Valida integración hardware
- ✅ Wireless testing

### 3️⃣ Production (Futuro)

**Múltiples canales**:
- ESP32 devices vía WiFi HTTP
- MQTT broker vía suscripción
- Cloud integrations
- Webhooks externos

```
┌────────┬──────────┬─────────┬──────────┐
│ ESP32  │  MQTT    │ Cloud   │ Webhooks │
│ Devices│  Broker  │ APIs    │ External │
└───┬────┴────┬─────┴────┬────┴────┬─────┘
    │         │          │        │
    └─────────┼──────────┼────────┘
              │
              ▼
        Event Service
```

## 🔄 Flujo de Eventos Normalizado

Independientemente de la fuente, todos los eventos siguen el mismo formato:

```json
{
  "eventId": "evt_1715367890000_a1b2c3d4",
  "deviceId": "esp32_01",
  "deviceType": "clap_detector",
  "eventType": "sound.clap_detected",
  "payload": {
    "confidence": 0.95,
    "frequency": 450.5,
    "amplitude": 0.85,
    "patternDetected": "single_clap"
  },
  "metadata": {
    "location": "living_room",
    "batteryLevel": 92,
    "signalStrength": -45,
    "source": "esp32_firmware"  // O "simulator_clap_generator"
  },
  "timestamp": "2026-05-28T12:30:45.123456Z"
}
```

**Campo Clave**: `metadata.source`
- `esp32_firmware` - De un dispositivo ESP32 real
- `simulator_*` - Del Event Simulator
- `mqtt_broker` - De MQTT
- Permite auditoría y debugging

## 🎮 Controlar Qué Fuentes Están Activas

### Via Environment Variables

```bash
# Solo dispositivos reales
SOURCE_TYPE=ESP32_ONLY

# Solo simulator
SOURCE_TYPE=SIMULATOR_ONLY

# Ambos
SOURCE_TYPE=HYBRID
```

### Via Application Configuration

```yaml
# application.yml
maximo:
  event-sources:
    esp32:
      enabled: true
      whitelist:  # Solo estos dispositivos ESP32
        - esp32_01
        - esp32_02
    
    simulator:
      enabled: true
      debug: true  # Log de eventos simulados
    
    mqtt:
      enabled: false  # Agregar en MVP#2
```

## 🔐 Seguridad: API Key Diferenciada

Cada fuente usa su propia API key:

```bash
# ESP32 (en firmware)
Authorization: Bearer esp32_01_key_abc123def456

# Simulator (CLI)
Authorization: Bearer sim_cli_key_abc123def456

# MQTT Bridge (MVP#2)
Authorization: Bearer mqtt_bridge_key_xyz789uvw012
```

**Ventajas**:
- Revocar acceso sin afectar otras fuentes
- Auditoría por source
- Rate limiting por source

## 📝 Metadata: Rastrear Origen del Evento

El Event Service agrega metadata automática:

```java
// EventController.java
@PostMapping
public ResponseEntity<EventDTO> createEvent(@RequestBody EventDTO eventDTO) {
    // 1. Validar origen por API key
    String apiKey = request.getHeader("Authorization");
    String source = resolveSource(apiKey);  // "esp32", "simulator", "mqtt"
    
    // 2. Agregar fuente a metadata
    eventDTO.getMetadata().put("source", source);
    
    // 3. Agregar timestamp del backend
    eventDTO.getMetadata().put("receivedAt", Instant.now());
    
    // 4. Persistir con trazabilidad completa
    return eventService.save(eventDTO);
}
```

**En Dashboard**:
- Filtrar eventos por origen
- Detectar problemas específicos de fuente
- Estadísticas por device type

## 🧪 Estrategia de Testing

### Unit Tests
- Usar Simulator para generar eventos
- Ejecutar en pipeline CI/CD
- Rápido, repetible, determinístico

```bash
# En CI/CD pipeline
python tools/simulator/simulator.py batch clap 100
mvn test
```

### Integration Tests
- Simulador + Backend juntos
- Verificar flujo completo

```bash
# 1. Start stack
docker-compose up -d

# 2. Send test events
python simulator.py batch clap 50

# 3. Verify processing
curl http://localhost:8080/api/v1/automations/executions

# 4. Cleanup
docker-compose down
```

### End-to-End Tests
- Con ESP32 real (cuando disponible)
- O usar simulator como fallback

## 📋 Matriz de Compatibilidad

| Función | ESP32 | Simulator | MQTT | Webhook |
|---------|-------|-----------|------|---------|
| Clap Detection | ✅ | ✅ | ⬜ | ✅ |
| Motion Sensor | ✅ | ✅ | ✅ | ✅ |
| Temperature | ✅ | ✅ | ✅ | ✅ |
| Button Press | ✅ | ✅ | ⬜ | ✅ |
| Battery Level | ✅ | Simulado | ⬜ | Manual |
| Signal Strength | ✅ | Simulado | Nativo | Nativo |

**Leyenda**: ✅ Nativo, ⬜ En desarrollo

## 🚀 Roadmap de Fuentes

### MVP#1 (Current)
- ✅ ESP32 Hardware
- ✅ Event Simulator (Testing)

### MVP#2
- ⬜ MQTT Broker Integration
- ⬜ Dashboard
- ⬜ User Service

### MVP#3
- ⬜ Cloud API Integrations
- ⬜ Real IA Integration
- ⬜ Webhooks

### MVP#4
- ⬜ LoRaWAN Support
- ⬜ BLE Support
- ⬜ Multi-Tenant

## 💡 Flujo de Desarrollo Recomendado

```
1. LOCAL DEVELOPMENT (Simulator)
   └─ python simulator.py clap esp32_01
   └─ Prueba reglas de automatización rápidamente

2. VALIDATE WITH HARDWARE (ESP32)
   └─ Cargar firmware en device
   └─ Verificar comportamiento realista

3. AUTOMATION TESTING (Simulator)
   └─ python simulator.py batch clap 100
   └─ Probar estrés y concurrencia

4. CI/CD INTEGRATION (Simulator)
   └─ Automated testing en pipeline
   └─ Repetible y determinístico

5. PRODUCTION (ESP32 + MQTT)
   └─ Múltiples canales de eventos
   └─ Escalable
```

## 🔧 Configuración por Ambiente

### Development (.env.local)
```bash
BACKEND_URL=http://localhost:8080
API_KEY=sim_cli_key_abc123def456
SOURCE_TYPE=SIMULATOR_ONLY
LOG_LEVEL=DEBUG
```

### Testing (.env.test)
```bash
BACKEND_URL=http://localhost:8080
API_KEY=test_key_123
SOURCE_TYPE=HYBRID  # Simulator + ESP32 si disponible
LOG_LEVEL=DEBUG
```

### Production (.env.prod)
```bash
BACKEND_URL=https://api.production.com
API_KEY=${PRODUCTION_API_KEY}
SOURCE_TYPE=ESP32_MQTT_ONLY
LOG_LEVEL=WARN
MQTT_BROKER=mqtt.production.com
```

## 🎯 Conclusión

**Proyecto Máximo** está diseñado para ser **agnóstico a la fuente de eventos**:

- 🎮 Desarrolla localmente sin hardware
- 🧪 Testea completamente con simulator
- 📱 Integra ESP32 cuando esté listo
- 🔌 Agrega MQTT y otros en el futuro
- 🌐 Escala a múltiples fuentes

El Event Service permanece como **single source of truth**, normalizando todos los eventos independientemente de su origen.

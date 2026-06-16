# Event Simulator - Desarrollo Local sin ESP32

## 🎯 Propósito

El **Event Simulator** permite:
- Desarrollar el sistema completo sin hardware físico
- Testear sin depender del ESP32
- Simular múltiples dispositivos y fuentes de eventos
- Preparar escenarios de prueba automatizados

## 🏗️ Arquitectura Multi-Ambiente

El sistema es agnóstico a la fuente de eventos. Puede recibir eventos de:

```
┌─────────────────────────────────────────────┐
│         Event Sources (Múltiples)           │
├─────────────────────────────────────────────┤
│                                             │
│  1️⃣  ESP32 Hardware (Producción)           │
│      └─ HTTP POST → /api/v1/events        │
│                                             │
│  2️⃣  Event Simulator (Desarrollo Local)    │
│      └─ HTTP POST → /api/v1/events        │
│                                             │
│  3️⃣  MQTT Broker (Próxima fase)            │
│      └─ MQTT → Event Service               │
│                                             │
│  4️⃣  HTTP Webhooks (Integraciones)         │
│      └─ HTTP POST → /api/v1/events        │
│                                             │
└─────────────────────────────────────────────┘
              ⬇️
      Event Service
     (Centralizado)
              ⬇️
┌─────────────────────────────────────────────┐
│  Automation Rules Engine                    │
│  AI Service                                 │
│  Dashboard                                  │
└─────────────────────────────────────────────┘
```

## 🚀 Inicio Rápido

### Opción 1: Simulador Interactivo (Recomendado para MVP)

```bash
# Terminal 1: Iniciar stack backend
cd backend
docker-compose up

# Terminal 2: Ejecutar simulador interactivo
cd tools/simulator
mvn spring-boot:run

# En el simulador (escribe comandos):
simulator> help
simulator> clap esp32_01
simulator> motion sensor_01 3
simulator> batch clap 50
simulator> flood motion 100 500
simulator> exit
```

### Opción 2: CLI Python (Más rápido para CI/CD)

```bash
# Requerimientos
pip install requests

# Enviar eventos desde línea de comandos
python simulator.py clap esp32_01
python simulator.py clap esp32_01 5
python simulator.py motion sensor_01 3
python simulator.py batch clap 50
python simulator.py flood motion 100 500

# Registrar dispositivo
python simulator.py register esp32_01 clap_detector living_room
```

### Opción 3: Script Bash (Linux/Mac)

```bash
chmod +x tools/simulator/simulate.sh

./tools/simulator/simulate.sh clap esp32_01 5
./tools/simulator/simulate.sh batch motion 50
./tools/simulator/simulate.sh interactive
```

## 📝 Ejemplos Prácticos

### Flujo Completo de Testing

```bash
# 1. Registrar dispositivo simulado
python simulator.py register esp32_01 clap_detector living_room

# 2. Registrar segundo dispositivo
python simulator.py register motion_01 motion_sensor bedroom

# 3. Enviar algunos eventos iniciales
python simulator.py clap esp32_01 3

# 4. Verificar en el dashboard
# Abrir: http://localhost:3000/devices

# 5. Crear regla de automatización en dashboard
# "Si clap.detected AND confidence > 0.8 → encender luz"

# 6. Testear la regla con eventos variados
python simulator.py clap esp32_01 10  # Múltiples claps

# 7. Verificar ejecuciones de reglas
# Abrir: http://localhost:3000/automations/executions
```

### Simular Escenario Complejo

```bash
# Simular múltiples sensores trabajando simultáneamente

# Terminal 1: Floods continuo de claps
python simulator.py flood clap 100 1000

# Terminal 2: Eventos de movimiento periódicos
python simulator.py batch motion 30

# Terminal 3: Lecturas de temperatura
python simulator.py batch temp 20

# Terminal 4: Botones siendo presionados
python simulator.py batch button 10

# Resultado: Sistema puede procesando 150+ eventos en paralelo
```

## 🔧 Tipos de Eventos Disponibles

### Clap (Aplauso)
```bash
python simulator.py clap <deviceId> [count]

# Genera:
# - eventType: sound.clap_detected
# - payload: confidence (0.7-1.0), frequency (400-600Hz), amplitude (0.6-1.0)
# - metadata: location, batteryLevel, signalStrength
```

### Motion (Movimiento)
```bash
python simulator.py motion <deviceId> [count]

# Genera:
# - eventType: motion.detected
# - payload: motionDetected (bool), motionIndex (0.5-1.0), durationMs
# - metadata: location, sensitivity
```

### Temperature (Temperatura)
```bash
python simulator.py temp <deviceId> [count]

# Genera:
# - eventType: temperature.changed
# - payload: temperature (15-45°C), humidity (30-80%), unit
# - metadata: location, sensorType
```

### Button (Botón)
```bash
python simulator.py button <deviceId> [count]

# Genera:
# - eventType: button.pressed
# - payload: button (id), pressType (short/long), durationMs
# - metadata: location
```

## 🔌 Integración con Backend

El simulator envía eventos exactamente como lo haría un dispositivo real:

```bash
# Request HTTP que envía el simulator:
POST http://localhost:8080/api/v1/events
Content-Type: application/json
Authorization: Bearer <SIMULATOR_API_KEY>

{
  "eventId": "evt_1715367890000_a1b2c3d4",
  "deviceId": "esp32_01",
  "deviceType": "clap_detector",
  "eventType": "sound.clap_detected",
  "payload": "{\"confidence\": 0.95, \"frequency\": 450.5, ...}",
  "metadata": "{\"location\": \"living_room\", \"batteryLevel\": 92, ...}",
  "timestamp": "2026-05-28T12:30:45.123456Z",
  "source": "simulator_clap_generator"
}
```

El Event Service:
1. ✅ Recibe el evento
2. ✅ Valida el formato
3. ✅ Persiste en MySQL
4. ✅ Publica EventCreatedEvent
5. ✅ Automation Service ejecuta reglas
6. ✅ AI Service puede procesar

## 🏭 Batch vs Flood

### Batch
```bash
python simulator.py batch clap 50
# Envía 50 clap events CON retraso (200ms entre ellos)
# Ideal para: testear procesamiento normal, simular sensor realista
```

### Flood
```bash
python simulator.py flood clap 50 100
# Envía 50 clap events rápidamente (100ms entre ellos)
# Ideal para: testear concurrencia, estrés, colas
```

## 🌍 Configurar Backend URL

```bash
# Por defecto: http://localhost:8080
export BACKEND_URL=http://api.production.com
export API_KEY=prod_key_xyz789

python simulator.py clap esp32_01
```

## 📊 Monitoreo de Eventos

```bash
# Verificar eventos en base de datos
mysql -h localhost -u maximo_user -p maximo_db

SELECT COUNT(*) FROM events;
SELECT eventType, COUNT(*) FROM events GROUP BY eventType;
SELECT * FROM events ORDER BY createdAt DESC LIMIT 10;

# Ver salud de dispositivos
SELECT deviceId, status, lastHeartbeat, lastSeen FROM devices;
```

## 🔄 Ciclo de Desarrollo Recomendado

```
1. Registrar dispositivos simulados
   python simulator.py register esp32_01 clap_detector living_room

2. Crear reglas en dashboard
   IF clap.detected AND confidence > 0.8 THEN turn_on_light

3. Enviar eventos de prueba
   python simulator.py clap esp32_01 5

4. Verificar ejecución de reglas
   curl http://localhost:8080/api/v1/automations/executions

5. Iterar
   - Cambiar condiciones
   - Enviar nuevos eventos
   - Validar comportamiento
```

## 🐛 Troubleshooting

### "Connection refused" al enviar eventos
```bash
# Verificar que backend está corriendo
curl http://localhost:8080/api/v1/devices

# Verificar puertos
netstat -tlnp | grep 8080

# Cambiar URL del backend
export BACKEND_URL=http://localhost:8080
```

### Eventos no aparecen en base de datos
```bash
# Verificar logs del Event Service
docker logs event-service

# Verificar que MySQL está corriendo
docker exec mysql mysql -u maximo_user -p maximo_db -e "SELECT COUNT(*) FROM events;"
```

### Reglas no se ejecutan
```bash
# Verificar Automation Service logs
docker logs automation-service

# Verificar que reglas están habilitadas
curl http://localhost:8080/api/v1/automations/rules
```

## 🚀 Próximas Fases

### MVP#2: MQTT Integration
- Agregar MQTT broker
- Esperar a que dispositivos envíen por MQTT
- Simulator seguirá siendo el método principal de testing

### MVP#3: IA Real
- Integrar OpenAI/Gemini/Ollama
- AI Service procesará eventos reales, no solo mocks

### MVP#4: Múltiples Plataformas
- Soportar más tipos de dispositivos (LoRaWAN, BLE, etc.)
- Mantener simulator como fuente universal de pruebas

## 📚 Documentación Relacionada

- [ARCHITECTURE.md](../docs/ARCHITECTURE.md) - Diseño general del sistema
- [IMPLEMENTATION_GUIDE.md](../docs/IMPLEMENTATION_GUIDE.md) - Guía de implementación
- [QUICK_START.md](../QUICK_START.md) - Inicio rápido del backend

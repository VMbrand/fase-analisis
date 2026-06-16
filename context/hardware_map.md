# Hardware Mapping

**Versión**: 2.0 (MVP#2 Design)  
**Dispositivo**: ESP32 DevKit v1  
**Fecha**: 28 Mayo 2026

---

## 📌 Pinout ESP32 DevKit v1

```
┌─────────────────────────────────────────────────────────┐
│                   ESP32 DevKit v1                       │
│              (30 GPIO Pins usables)                     │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  Power:                                                 │
│    GND - Ground (plusieurs pins)                        │
│    5V - USB Power Input                                 │
│    3V3 - Internal 3.3V Output                           │
│                                                         │
│  Used Pins (MVP#1):                                     │
│    GPIO 0  - Button (INPUT_PULLUP) - RESET              │
│    GPIO 2  - LED RGB (OUTPUT) - Status indicator        │
│    GPIO 5  - Relay Control (OUTPUT) - Device control    │
│    GPIO 13 - Motion Sensor PIR (INPUT) - Motion detect  │
│    GPIO 36 - Clap Detection ADC (ANALOG_IN) - Sound    │
│    I2C (21, 22) - DHT22 Temperature/Humidity            │
│                                                         │
│  Available for Future (MVP#3+):                         │
│    GPIO 12 - HC-SR04 Trigger (Distance sensor)          │
│    GPIO 14 - HC-SR04 Echo (Distance sensor)             │
│    GPIO 15 - SPI CLK (SD card reader)                   │
│    GPIO 32 - ADC for light sensor                       │
│    GPIO 33 - ADC for analog input                       │
│    ... more GPIO available                              │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

---

## 🔌 Sensor & Actuator Mapping

### 1. **Clap Detection**
```
Sensor: Microphone + Audio Processing
GPIO: 36 (ADC1_0) - Analog input
Type: ANALOG INPUT
Sensitivity: ±10dB adjustable
Frequency Range: 400-600 Hz (clap detection)
Output: Confidence (0.0-1.0)

Firmware Behavior:
- Capture 1s audio sample
- FFT analysis
- Peak detection at clap frequencies
- Send event: { type: "sound.clap_detected", confidence: 0.95 }

Tool Interface:
  get_clap_events(device_id, limit) → List<ClapEvent>
  get_clap_statistics(device_id, period) → ClapStats
```

### 2. **Motion Detection (PIR)**
```
Sensor: Passive Infrared Sensor (HC-SR501)
GPIO: 13 (INPUT)
Type: DIGITAL INPUT
Range: 5-8 meters (adjustable)
Response Time: 0.5-2 seconds
Output: HIGH (motion) / LOW (no motion)

Firmware Behavior:
- Poll GPIO 13 every 500ms
- On transition: LOW → HIGH, send motion event
- Calculate motion index (0.0-1.0) based on sequence

Tool Interface:
  detect_motion(device_id) → boolean
  get_motion_events(device_id, limit) → List<MotionEvent>
```

### 3. **Temperature & Humidity (DHT22)**
```
Sensor: DHT22 (DHT22-Asensor)
Protocol: I2C (SDA=21, SCL=22)
Type: Integrated sensor
Temperature Range: -40°C to 80°C (±0.5°C accuracy)
Humidity Range: 0-100% (±2% accuracy)
Read Interval: Minimum 2 seconds between reads

Firmware Behavior:
- Read every 5 seconds
- Send event on significant change (>0.5°C or >1% humidity)
- Include metadata: battery level (simulated)

Tool Interface:
  read_temperature(device_id, unit) → double
  read_humidity(device_id) → double
  get_temperature_trend(device_id, period) → TrendData
```

### 4. **Relay Control (5V)**
```
Actuator: 5V Relay Module (JQC-3F/05-1C90)
GPIO: 5 (OUTPUT)
Type: DIGITAL OUTPUT
Max Current: 10A @ 250V AC
Operating Voltage: 5V (logic level triggered)
Coil Resistance: 125 Ω
Response Time: <10ms

Firmware Behavior:
- GPIO 5 LOW (< 0.8V) → Relay OFF
- GPIO 5 HIGH (> 2.0V) → Relay ON
- Safety: Auto-off after 1 hour (configurable)
- Event on state change

Tool Interface:
  activate_relay(device_id, relay_id, duration_ms) → void
  deactivate_relay(device_id, relay_id) → void
  get_relay_status(device_id, relay_id) → RelayStatus
```

### 5. **LED RGB Status**
```
Actuator: RGB LED Module (Common Cathode)
GPIO: 2 (OUTPUT, PWM capable)
Type: DIGITAL OUTPUT
Operating Voltage: 3.3V
Max Current: 20mA per color

Colors:
- 🟢 GREEN: System healthy
- 🔴 RED: Error / Alert
- 🟡 YELLOW: Processing
- 🔵 BLUE: Learning / Updating
- ⚪ WHITE: Device online

Firmware Behavior:
- State reflection in real-time
- Blink pattern for alerts
- Smooth color transitions

Tool Interface:
  set_led_color(device_id, color) → void
  blink_led(device_id, color, interval_ms) → void
  set_led_brightness(device_id, brightness_0_255) → void
```

### 6. **Button/Reset**
```
Actuator: Push Button
GPIO: 0 (INPUT_PULLUP - capacitor filtered)
Type: DIGITAL INPUT
Pull-up: Internal 100k Ω
Debounce: 50ms software filter

Firmware Behavior:
- SHORT press (< 2s): Toggle device online/offline
- LONG press (> 5s): Factory reset
- Event send on press

Tool Interface:
  wait_for_button_press(device_id) → ButtonEvent
  simulate_button_press(device_id, duration_ms) → void
```

---

## 📦 Hardware Capabilities

### ESP32 Specifications
```
Microcontroller: Tensilica Xtensa LX6
CPU: Dual-core 240 MHz
RAM: 320 KB SRAM
ROM: 64 KB RTC Memory
Storage: 4 MB Flash (QSPI)

Connectivity:
├─ WiFi: 802.11 b/g/n 150 Mbps
├─ Bluetooth: BLE 4.2
├─ USB: Full-speed USB 2.0 (for power & serial)

Analog:
├─ ADC: Dual 12-bit SAR (16 channels)
├─ DAC: Dual 8-bit (2 channels)

Digital:
├─ GPIO: 34 total (30 usable)
├─ SPI: 4 interfaces
├─ I2C: 2 interfaces
├─ UART: 3 interfaces

Power:
├─ Operating: 3V to 3.6V
├─ Current: 80 mA average, 160 mA peak
├─ Sleep: < 10 μA
```

### System Constraints

| Aspecto | Límite | Impacto |
|--------|--------|---------|
| Memoria | 320 KB | Código firmware debe ser <200 KB |
| Storage | 4 MB | Event buffering local < 1 MB |
| WiFi Latency | 100-500 ms | Acciones deben esperar respuesta |
| Power | 160 mA max | USB powered required |
| GPIO Count | 34 total | 24 ya usados para sensores |
| I2C Devices | 127 direcciones | Hasta 127 sensores en bus |

---

## 🔋 Power Management

### Current Consumption (MVP#1)

```
Estado          | Corriente | Duración | Notas
----------------|-----------|----------|------------------------
Boot            | 150-200mA | 1-2s     | Pico al iniciar WiFi
WiFi Connected  | 80-100mA  | N/A      | Idle normal
Reading DHT22   | 5-10mA    | 100ms    | Sensor poll
Relay Active    | 120mA     | Variable | Activación relay
Deep Sleep      | <10μA     | N/A      | No implementado en MVP#1

Promedio MVP#1: ~90 mA
Consumo diario: ~2.16 Wh
Costo mensual: <$0.05 (típico hogar)
```

### Power Supply Requirements
- Input: USB 5V DC (microUSB)
- Recommended: 2A power adapter (handles peak current)
- Backup: Battery (12V lead-acid, PWM controller) - Future MVP#3

---

## 🔌 Future Hardware Expansion (MVP#3+)

### Sensores Adicionales
```
Distance Sensor (HC-SR04):
  GPIO 12, 14 (Trigger/Echo)
  Range: 2-400 cm
  Use case: Occupancy detection

Light Sensor (LDR + ADC):
  GPIO 32
  Range: 0-100k Ω (analog)
  Use case: Automatic lighting

Humidity Sensor (Secondary):
  I2C Address 0x40
  Use case: Backup measurement

Air Quality (MQ-135):
  GPIO 33 (ADC)
  Use case: Air quality monitoring
```

### Actuadores Adicionales
```
Servo Motor (SG90):
  GPIO 3 (PWM)
  Voltage: 5V
  Use case: Window blind control

Fan Control (PWM):
  GPIO 18 (PWM)
  Voltage: 12V (through MOSFET)
  Use case: Ventilation speed

Buzzer (Piezo):
  GPIO 23 (PWM)
  Voltage: 5V
  Use case: Audible alerts
```

---

## 📍 Device Deployment Scenarios

### Scenario 1: Living Room Control
```
Location: Sala principal
Sensors:
  ├─ Clap detection (central)
  ├─ Motion (near door)
  ├─ Temperature (wall mount)
Actuators:
  ├─ LED (status indicator)
  ├─ Relay (ceiling lights)

Use Cases:
  - Clap to turn lights on/off
  - Auto-off if no motion 30min
  - Display room temperature
```

### Scenario 2: Bedroom Environment
```
Location: Habitación
Sensors:
  ├─ Motion (bedside)
  ├─ Temperature (wall)
Actuators:
  ├─ Relay (bedside lamp)
  ├─ Relay (AC fan)

Use Cases:
  - Motion at night → gentle light
  - Maintain comfort temperature
  - Auto-off in morning
```

### Scenario 3: Multi-Device Network (MVP#3)
```
Devices: 5-10 ESP32 units
Network: MQTT broker central
Sync: Time + configuration
Discovery: Automatic via Bonjour/mDNS

Use Cases:
  - Whole-house coordination
  - Cross-room scenes
  - Distributed sensing
```

---

## 🛠️ Development & Testing

### Simulation Mode
```
Feature: Hardware simulator sin ESP32
Implementación: tools/simulator/simulator.py
Genera: Eventos realistas
Usa: Random + patrones históricos
```

### Debug Pins
```
Serial Monitor: 115200 baud
  - GPIO 1 (TX) / GPIO 3 (RX)
  - Shows: WiFi status, sensor readings, errors

UART0: 115200 baud
  - Log output during boot
  - Emergency console
```

### Testing Checklist
- [ ] Sensor readings within spec
- [ ] Relay activation < 10ms
- [ ] WiFi reconnection < 5s
- [ ] Event transmission < 500ms
- [ ] No memory leaks (30 day uptime)
- [ ] Handles network loss gracefully

---

## 📊 Firmware Version

| Versión | Fecha | Cambios | Estado |
|---------|-------|---------|--------|
| 1.0.0 | 2026-05-15 | Initial (clap, motion, temp, relay) | ✅ Current |
| 1.1.0 | TBD | Add distance sensor | ⬜ Planned |
| 1.2.0 | TBD | Add MQTT support | ⬜ Planned |
| 2.0.0 | TBD | Multi-device sync | ⬜ Planned |

**Firmware Repo**: `hardware/esp32-firmware/` (private)  
**Build Tool**: Arduino IDE 2.x + ESP32 SDK 2.0

---

## 🔐 Security Notes

### Firmware Security
- ✅ WiFi credentials in EEPROM (not hardcoded)
- ✅ OTA updates (future, MVP#3)
- ✅ API key validation on requests
- ⚠️ No encryption in transit (MVP#1) - TODO for production

### Physical Security
- ✅ GPIO 0 button can't factory-reset without console
- ✅ Relay has mechanical failsafe
- ⚠️ Power accessible - someone could unplug
- ⚠️ Open case - someone could modify hardware

---

**Documento Tipo**: Hardware Reference  
**Audiencia**: Firmware developers, embedded engineers  
**Actualización**: Manual (cambios en hardware)  
**Próxima Revisión**: MVP#3 (nuevos sensores)

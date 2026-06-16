# GUÍA DE IMPLEMENTACIÓN - Proyecto Máximo MVP#1

## 📋 Tabla de Contenidos

1. [Estado Actual](#estado-actual)
2. [Servicios Completados](#servicios-completados)
3. [Servicios Pendientes](#servicios-pendientes)
4. [Flujo de Integración IA](#flujo-de-integración-ia)
5. [Estructura de Ejecución](#estructura-de-ejecución)
6. [Next Steps Detallados](#next-steps-detallados)

---

## Estado Actual

### ✅ COMPLETADO (MVP#1 Base)

#### Backend
- [x] **Shared Module** - Entidades y DTOs comunes
  - `Event.java` - Entidad de evento con event sourcing
  - `Device.java` - Registro de dispositivos
  - `EventDTO.java` - Contrato JSON para eventos

- [x] **Event Service** - Persistencia de eventos
  - Recibe eventos POST desde ESP32
  - Valida esquema JSON
  - Persiste en BD
  - Publica eventos internos
  - Endpoints: GET/POST /api/v1/events

- [x] **Automation Service** - Evaluación de reglas
  - Motor SpEL para condiciones dinámicas
  - Ejecución de acciones
  - Historial de ejecuciones
  - Endpoints: CRUD /api/v1/automation-rules

- [x] **AI Service** - Proxy LLM (estructura)
  - OpenAI Client (preparado para MVP#3)
  - Gemini Client (preparado para MVP#3)
  - Ollama Client (preparado para MVP#3)
  - Endpoints: POST /api/v1/ai/query

#### Hardware
- [x] **ESP32 Firmware** - Base para MVP#1
  - Detección de clap
  - WiFi connection
  - HTTP POST de eventos
  - Cola circular de eventos
  - NTP sync

#### Infraestructura
- [x] **docker-compose.yml** - Stack completo
- [x] **schema.sql** - BD con event sourcing
- [x] **POM.xml** - Dependencias Maven

---

## Servicios Pendientes

### 🔴 Device Service (CRÍTICO)

**Ubicación:** `backend/device-service/`

**Responsabilidades:**
1. Registro de dispositivos
2. Health checks
3. Status updates
4. Firmware version tracking

**Entidades:**
```java
@Entity
class Device {
    String deviceId;
    Long userId;
    String name;
    String location;
    DeviceStatus status;
    Instant lastSeen;
}
```

**Endpoints:**
```
POST   /api/v1/devices              - Registrar dispositivo
GET    /api/v1/devices              - Listar dispositivos
GET    /api/v1/devices/{deviceId}   - Obtener dispositivo
PUT    /api/v1/devices/{deviceId}   - Actualizar dispositivo
DELETE /api/v1/devices/{deviceId}   - Eliminar dispositivo
PATCH  /api/v1/devices/{deviceId}/status - Actualizar status
GET    /api/v1/devices/{deviceId}/health - Health check
```

**Archivos a crear:**
```
device-service/
├── pom.xml
├── src/main/java/com/maximo/device/
│   ├── DeviceServiceApplication.java
│   ├── controller/
│   │   └── DeviceController.java
│   ├── service/
│   │   └── DeviceService.java
│   ├── repository/
│   │   └── DeviceRepository.java
│   ├── entity/
│   │   └── DeviceEntity.java (same as shared Device)
│   └── dto/
│       └── DeviceDTO.java
├── src/main/resources/
│   └── application.yml
└── src/test/java/
    └── DeviceServiceTest.java
```

---

### 🔴 User Service (CRÍTICO)

**Ubicación:** `backend/user-service/`

**Responsabilidades:**
1. Autenticación de usuarios
2. RBAC (Role-Based Access Control)
3. Gestión de API tokens
4. Gestión de perfiles

**Entidades:**
```java
@Entity
class User {
    Long userId;
    String email;
    String passwordHash;
    UserRole role;  // ADMIN, USER, GUEST
}

@Entity
class ApiToken {
    String token;
    String tokenHash;
    Long userId;
    String[] scopes;
    Instant expiresAt;
}
```

**Endpoints:**
```
POST   /api/v1/users/register       - Registrar usuario
POST   /api/v1/users/login          - Login
POST   /api/v1/users/tokens         - Generar token API
GET    /api/v1/users/profile        - Obtener perfil
PUT    /api/v1/users/profile        - Actualizar perfil
```

---

### 🔴 Frontend Dashboard (IMPORTANTE)

**Ubicación:** `frontend/dashboard/`

**Tech Stack:**
- React 18
- Vite
- TypeScript
- Tailwind CSS
- Recharts (gráficos)
- Axios

**Componentes:**
```
src/
├── pages/
│   ├── Dashboard.tsx      - Homepage con stats
│   ├── Devices.tsx        - Gestión de dispositivos
│   ├── Events.tsx         - Timeline de eventos
│   └── Automation.tsx     - Gestión de reglas
├── components/
│   ├── EventList.tsx      - Tabla de eventos
│   ├── DeviceCard.tsx     - Card de dispositivo
│   ├── EventChart.tsx     - Gráfico de actividad
│   └── RuleForm.tsx       - Form para crear regla
├── hooks/
│   ├── useApi.ts          - Hook para API calls
│   ├── useWebSocket.ts    - Hook para WebSocket
│   └── useEvents.ts       - Hook para eventos
├── services/
│   ├── api.ts             - Axios instance
│   └── websocket.ts       - WebSocket manager
└── types/
    ├── Event.ts
    ├── Device.ts
    └── Rule.ts
```

---

## Flujo de Integración IA

### 🤖 MVP#1 → MVP#3: Evolución IA

```
MVP#1 (ACTUAL)
├── Event -> Automation Rule evaluation
│   └── SpEL conditions
│   └── GPIO actions
└── No IA todavía

MVP#2 (Q3 2026)
├── Event -> Automation Rule evaluation
│   └── SpEL conditions
│   ├── GPIO actions
│   └── ⭐ Llamadas a AI Service (sin respuesta)
└── AI Service preparado pero sin APIs reales

MVP#3 (Q4 2026)
├── Event -> Automation Rule evaluation
│   └── SpEL conditions
│   ├── GPIO actions
│   └── ⭐ Llamadas a AI Service (CON respuesta)
├── AI Service integrado:
│   ├── OpenAI GPT-4
│   ├── Google Gemini
│   └── Ollama local
└── Reglas pueden tener acciones tipo:
    {
      "type": "ai_query",
      "model": "gpt-4",
      "prompt": "Analiza evento: {event.payload}",
      "store_result": true
    }
```

### Ejemplo: Regla con IA

```json
{
  "name": "Analizar patrón de claps",
  "condition": {
    "eventType": "sound.clap_detected",
    "expression": "#payload.confidence > 0.8"
  },
  "action": {
    "type": "ai_query",
    "model": "gpt-4",
    "prompt": "El usuario ha aplaudido {payload.value} veces. ¿Qué acción debo tomar?",
    "temperature": 0.5,
    "store_result": true
  }
}
```

**Flujo de ejecución:**
```
1. Event Service recibe evento
   ↓
2. Automation Service lo escucha
   ↓
3. Evalúa condición SpEL
   ↓
4. Si cumple: ActionExecutor.execute("ai_query", ...)
   ↓
5. Sustituye variables en prompt
   ↓
6. Llama a AI Service
   ↓
7. AI Service enruta al cliente correcto (OpenAI/Gemini/Ollama)
   ↓
8. Obtiene respuesta
   ↓
9. Registra resultado en RuleExecution
```

---

## Estructura de Ejecución

### Arquitectura Completa

```
┌─────────────────────────────────────────────┐
│           ESP32 (Hardware)                  │
│  Detecta evento → JSON → HTTP POST          │
└────────────────────┬────────────────────────┘
                     │ HTTP
┌────────────────────▼────────────────────────┐
│         API Gateway (nginx:8080)            │
│  - Validación de API keys                   │
│  - Rate limiting                            │
│  - Logging                                  │
└────────────────────┬────────────────────────┘
                     │
        ┌────────────┼────────────┐
        │            │            │
        ▼            ▼            ▼
    ┌────────┐  ┌────────┐  ┌────────┐
    │ Event  │  │Device  │  │  User  │
    │Service │  │Service │  │Service │
    │ :8082  │  │ :8081  │  │ :8084  │
    └───┬────┘  └────────┘  └────────┘
        │
        │ EventCreatedEvent
        │ (Spring Events)
        │
        ▼
    ┌────────────────┐
    │ Automation     │
    │ Service :8083  │
    │                │
    │ 1. Escucha evt │
    │ 2. Evalúa rule │
    │ 3. Ejecuta acc │
    └───┬────────────┘
        │
        ├─────────────────────────┐
        │                         │
        ▼                         ▼
    ┌────────┐               ┌─────────┐
    │ Relay  │               │   AI    │
    │ Control│               │Service  │
    │(GPIO)  │               │ :8085   │
    └────────┘               │         │
                             │ OpenAI  │
                             │ Gemini  │
                             │ Ollama  │
                             └─────────┘

        │
        ▼
    ┌─────────────────────────┐
    │   MySQL Database        │
    │ ┌───────────────────┐   │
    │ │ devices           │   │
    │ │ users             │   │
    │ │ events            │   │
    │ │ automation_rules  │   │
    │ │ rule_executions   │   │
    │ │ api_tokens        │   │
    │ └───────────────────┘   │
    └─────────────────────────┘

        │
        ▼
    ┌─────────────────────────┐
    │  Frontend (React)       │
    │ ┌───────────────────┐   │
    │ │ Dashboard :3000   │   │
    │ │ - Event timeline  │   │
    │ │ - Device status   │   │
    │ │ - Rule mgmt       │   │
    │ └───────────────────┘   │
    └─────────────────────────┘
```

---

## Next Steps Detallados

### FASE 1: Completar Backend (1-2 semanas)

#### 1.1 Device Service

```bash
# 1. Crear estructura
mkdir -p backend/device-service/src/main/java/com/maximo/device

# 2. Copiar pom.xml template
# 3. Crear entidades, repos, servicios, controllers
# 4. Endpoints para CRUD

# 5. Implementar health check
GET /api/v1/devices/{deviceId}/health
-> { status: "online/offline", lastSeen, signal, uptime }

# 6. Sincronizar con Event Service
# Cuando evento es recibido:
#   → Event Service actualiza device.lastSeen
#   → Event Service publica DeviceActivityEvent
```

**Prueba:**
```bash
curl -X POST http://localhost:8080/api/v1/devices \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer admin_key" \
  -d '{
    "deviceId": "esp32_01",
    "name": "Clap Detector",
    "location": "living_room"
  }'
```

#### 1.2 User Service

```bash
# 1. Crear estructura similar a Device Service
# 2. Implementar hash de passwords (BCrypt)
# 3. Generar JWT tokens
# 4. API Token management

# EndPoints:
POST /api/v1/auth/register
  -> { email, password } -> { userId, token }

POST /api/v1/auth/login
  -> { email, password } -> { token, expiresIn }

POST /api/v1/users/tokens
  -> { name, scopes } -> { token }

GET /api/v1/users/profile
  -> Requiere auth -> { user }
```

**Integración con Event Service:**
```
Event Service:
- Validar API Key contra api_tokens table
- Resolver userId desde token
- Guardar userId en evento metadata
```

#### 1.3 Sincronización entre servicios

```
EventService publishes:
  - EventCreatedEvent -> AutomationService, DeviceService

DeviceService publishes:
  - DeviceRegisteredEvent -> ???
  - DeviceStatusChangedEvent -> DashboardWebSocket

UserService publishes:
  - UserCreatedEvent -> ???
```

---

### FASE 2: Frontend Dashboard (1 semana)

#### 2.1 Estructura React

```typescript
// src/services/api.ts
export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: {
    'Authorization': `Bearer ${localStorage.getItem('token')}`
  }
});

export const eventService = {
  getEvents: (deviceId?: string) => 
    apiClient.get('/events', { params: { deviceId } }),
  
  getEventsByType: (eventType: string, startTime, endTime) =>
    apiClient.get('/events', { params: { eventType, startTime, endTime } })
};

export const deviceService = {
  getDevices: () => apiClient.get('/devices'),
  getDevice: (id: string) => apiClient.get(`/devices/${id}`),
  getHealth: (id: string) => apiClient.get(`/devices/${id}/health`)
};

export const automationService = {
  getRules: () => apiClient.get('/automation-rules'),
  createRule: (rule) => apiClient.post('/automation-rules', rule),
  updateRule: (id, rule) => apiClient.put(`/automation-rules/${id}`, rule)
};
```

#### 2.2 Componentes principales

```typescript
// src/pages/Dashboard.tsx
export default function Dashboard() {
  const [events, setEvents] = useState([]);
  const [devices, setDevices] = useState([]);
  const [stats, setStats] = useState({});

  // Conectar WebSocket
  useEffect(() => {
    const ws = new WebSocket(import.meta.env.VITE_WS_URL);
    ws.onmessage = (event) => {
      const data = JSON.parse(event.data);
      setEvents(prev => [data, ...prev].slice(0, 100));
    };
    return () => ws.close();
  }, []);

  // Cargar dispositivos
  useEffect(() => {
    deviceService.getDevices().then(res => setDevices(res.data));
  }, []);

  return (
    <div className="dashboard">
      <h1>Dashboard - Proyecto Máximo</h1>
      
      <div className="grid">
        <DeviceStatus devices={devices} />
        <EventTimeline events={events} />
        <ActivityChart />
      </div>
    </div>
  );
}
```

---

### FASE 3: WebSocket en tiempo real (3 días)

#### 3.1 Backend WebSocket Config

```java
// automation-service/config/WebSocketConfig.java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }
}

// EventBroadcaster.java
@Component
public class EventBroadcaster {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    public void broadcastEvent(Event event) {
        messagingTemplate.convertAndSend("/topic/events", event);
    }
}
```

#### 3.2 Frontend WebSocket

```typescript
// src/hooks/useWebSocket.ts
export function useWebSocket(url: string) {
  const [data, setData] = useState(null);
  
  useEffect(() => {
    const ws = new WebSocket(url);
    
    ws.onmessage = (event) => {
      setData(JSON.parse(event.data));
    };
    
    return () => ws.close();
  }, [url]);
  
  return data;
}

// Usar en componentes
const events = useWebSocket('ws://localhost:8080/ws/events');
```

---

### FASE 4: Testing e Integración (1 semana)

#### 4.1 Tests unitarios

```bash
# Backend
mvn test

# Frontend
npm test
```

#### 4.2 Tests integración

```bash
# E2E con Playwright
npm run test:e2e
```

#### 4.3 Verificación local

```bash
# 1. Levantar stack
docker-compose up -d

# 2. Esperar a que BD se inicialice
sleep 30

# 3. Probar endpoints
curl http://localhost:8080/api/v1/events

# 4. Abrir dashboard
open http://localhost:3000

# 5. Simular ESP32 con curl
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/v1/events \
    -H "Content-Type: application/json" \
    -H "Authorization: Bearer esp32_01_key_abc123def456" \
    -d '{
      "eventId": "evt_'$(date +%s)'_'$i'",
      "deviceId": "esp32_01",
      "eventType": "sound.clap_detected",
      "payload": {
        "frequency": 500,
        "amplitude": 0.9,
        "confidence": 0.95
      },
      "timestamp": "'$(date -u +%Y-%m-%dT%H:%M:%SZ)'"
    }'
  sleep 2
done
```

---

## 📝 Checklist de Implementación

### Backend Services
- [ ] Device Service - Completo
- [ ] User Service - Completo
- [ ] Sincronización de eventos entre servicios
- [ ] Manejo de errores transversales
- [ ] Validación de permisos (RBAC)

### Frontend
- [ ] React app scaffolding
- [ ] Páginas principales (4)
- [ ] Componentes reutilizables
- [ ] Integración con APIs
- [ ] WebSocket real-time
- [ ] Estilos con Tailwind
- [ ] Responsive design

### DevOps
- [ ] Dockerfile para cada servicio
- [ ] Docker Compose actualizado
- [ ] Nginx config completo
- [ ] Health checks

### Testing
- [ ] Unit tests (30% cobertura mínimo)
- [ ] Integration tests
- [ ] E2E tests
- [ ] Test de carga

### Documentación
- [ ] API OpenAPI spec actualizado
- [ ] Guía de desarrollo
- [ ] Guía de deployment
- [ ] Troubleshooting guide

---

## 🎯 Próximo objetivo inmediato

**Device Service** - Es el cuello de botella
- Una vez completado: sistema funciona
- Es la base para los demás servicios
- Requiere: CRUD básico + health checks

**Estimación:** 3-4 horas de desarrollo

---

**Última actualización:** 28 de mayo de 2026

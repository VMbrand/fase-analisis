# Memory System Design

**Versión**: 2.0 (MVP#2)  
**Componentes**: 4 capas de memoria  
**Última Actualización**: 28 Mayo 2026

---

## 🧠 Arquitectura de Memoria

```
┌─────────────────────────────────────────────────────────────┐
│                   Short Term Memory (STM)                   │
│                      Redis | 1 hora TTL                     │
│  Conversación actual, decisiones recientes, contexto temp   │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                   Long Term Memory (LTM)                    │
│                  MySQL | Persistente                        │
│  Decisiones históricas, patrones aprendidos, insights       │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                   Project Memory (PM)                       │
│               Archivos bajo /context/ | Estático            │
│  Arquitectura, APIs, hardware, contratos, roadmap           │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                   Event Memory (EM)                         │
│               MySQL events table | Append-only              │
│  Historial de eventos para análisis de patrones             │
└─────────────────────────────────────────────────────────────┘
```

---

## 1️⃣ SHORT TERM MEMORY (STM)

### Storage: Redis
**Rationale**: Velocidad < 5ms, ideal para conversación actual

### Data Structure

```redis
# Conversación de sesión
stm:session:{session_id}:conversation = [
  {
    "role": "user",
    "content": "Mantén la temperatura cómoda",
    "timestamp": "2026-05-28T14:30:00Z",
    "input_type": "TEXT"
  },
  {
    "role": "assistant",
    "content": "Entendido. Monitoreando...",
    "timestamp": "2026-05-28T14:30:05Z",
    "reasoning": "User wants automatic temp control"
  }
]

# TTL: 1 hora (después auto-expire)

# Contexto actual de ejecución
stm:session:{session_id}:execution_context = {
  "current_temperature": 28.5,
  "target_temperature": 24.0,
  "fan_status": "ON",
  "estimated_time_to_target": 300,  // seconds
  "last_action": "activate_relay",
  "action_time": "2026-05-28T14:30:05Z"
}

# Decisiones en progreso
stm:session:{session_id}:pending_decisions = [
  {
    "decision_id": "dec_001",
    "action": "activate_fan",
    "status": "PENDING_CONFIRMATION",
    "risk_level": "LOW"
  }
]

# Sugerencias generadas
stm:session:{session_id}:suggestions = [
  "Temperature dropping faster than expected",
  "Should I turn off the fan in 10 minutes?"
]
```

### Operaciones

```python
# Almacenar mensaje en conversación
redis.lpush(f"stm:session:{session_id}:conversation", json.dumps(message))
redis.expire(f"stm:session:{session_id}:conversation", 3600)

# Recuperar conversación completa
messages = redis.lrange(f"stm:session:{session_id}:conversation", 0, -1)

# Actualizar contexto
redis.hset(f"stm:session:{session_id}:execution_context", mapping=context)
```

### Ciclo de Vida

```
1. Usuario inicia sesión
   → Redis session creada
   → TTL 1 hora
   
2. Conversación activa
   → Mensajes se agregan
   → Contexto se actualiza
   
3. Inactividad > 1 hora
   → Session expira
   → Auto-promovida a LTM (solo decisiones importantes)
   → Redis liberada

4. Si usuario regresa
   → Nueva sesión STM
   → Puede cargar contexto de LTM si es relevante
```

---

## 2️⃣ LONG TERM MEMORY (LTM)

### Storage: MySQL
**Tabla**: `ai_memory_long_term`
**Retención**: Indefinida
**Uso**: Análisis histórico, pattern recognition, learning

### Schema

```sql
CREATE TABLE ai_memory_long_term (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    memory_id VARCHAR(64) UNIQUE NOT NULL,
    session_id VARCHAR(64),
    user_id BIGINT NOT NULL,
    
    -- Classification
    memory_type ENUM('DECISION', 'INSIGHT', 'PATTERN', 'LEARNING', 'FAILURE') NOT NULL,
    category VARCHAR(100),
    priority ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    
    -- Content
    content JSON NOT NULL,  -- Full memory data
    context JSON,           -- Context when memory created
    reasoning TEXT,         -- Why this memory matters
    
    -- Outcome
    outcome VARCHAR(50),    -- SUCCESS, FAILURE, PARTIAL, PENDING
    effectiveness_score FLOAT,  -- 0.0-1.0 (how well did it work?)
    
    -- Timestamps
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    accessed_at TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NULL,  -- For temporary learnings
    
    -- Relationships
    related_memory_ids JSON,  -- List of related memory IDs
    
    -- Index
    KEY idx_user_type (user_id, memory_type),
    KEY idx_category (category),
    KEY idx_created (created_at),
    KEY idx_priority (priority),
    KEY idx_effectiveness (effectiveness_score DESC)
) PARTITION BY RANGE(YEAR(created_at)) (
    PARTITION p2026 VALUES LESS THAN (2027),
    PARTITION p2027 VALUES LESS THAN (2028),
    PARTITION p_future VALUES LESS THAN MAXVALUE
);
```

### Tipos de Memoria

#### DECISION
```json
{
  "memory_id": "mem_20260528_143000_001",
  "memory_type": "DECISION",
  "category": "climate_control",
  "content": {
    "trigger": "temperature.changed",
    "trigger_value": 31.2,
    "decision": "activate_fan",
    "parameters": {"relay_id": "fan", "duration": 300000},
    "reason": "Temperature exceeded user comfort threshold",
    "alternative_options": ["increase_ac", "open_window"]
  },
  "outcome": "SUCCESS",
  "effectiveness_score": 0.95
}
```

#### INSIGHT
```json
{
  "memory_id": "mem_20260528_140000_002",
  "memory_type": "INSIGHT",
  "category": "user_behavior",
  "content": {
    "insight": "User prefers temperature between 22-24°C during morning",
    "confidence": 0.88,
    "observations": 15,
    "time_period": "last 30 days"
  },
  "reasoning": "Pattern found after analyzing 45 temperature adjustments",
  "effectiveness_score": 0.88
}
```

#### PATTERN
```json
{
  "memory_id": "mem_20260528_135000_003",
  "memory_type": "PATTERN",
  "category": "clap_detection",
  "content": {
    "pattern": "User claps 3-5 times to toggle lights",
    "confidence": 0.92,
    "occurrences": 23,
    "average_interval_ms": 400,
    "action": "turn_on_lights"
  }
}
```

### Consultas Típicas

```sql
-- ¿Qué he aprendido sobre las preferencias del usuario?
SELECT content, effectiveness_score
FROM ai_memory_long_term
WHERE user_id = 1
  AND memory_type IN ('INSIGHT', 'PATTERN')
  AND created_at > DATE_SUB(NOW(), INTERVAL 30 DAY)
ORDER BY effectiveness_score DESC
LIMIT 10;

-- ¿Qué decisiones funcionan mejor?
SELECT category, AVG(effectiveness_score) as avg_effectiveness
FROM ai_memory_long_term
WHERE memory_type = 'DECISION'
  AND outcome = 'SUCCESS'
GROUP BY category
ORDER BY avg_effectiveness DESC;

-- ¿Cuáles son mis fracasos pasados (para evitarlos)?
SELECT content, reasoning
FROM ai_memory_long_term
WHERE user_id = 1
  AND outcome IN ('FAILURE', 'PARTIAL')
ORDER BY created_at DESC
LIMIT 5;
```

---

## 3️⃣ PROJECT MEMORY (PM)

### Storage: Archivos bajo `/context/`
**Formato**: Markdown + JSON
**Actualización**: Manual + Auto (CI/CD)

### Archivos Incluidos

```
context/
├─ project_context.md      # Descripción del proyecto
├─ architecture.md           # Topología del sistema
├─ hardware_map.md           # Hardware pinout
├─ api_contracts.md          # APIs disponibles
├─ current_state.md          # Estado dinámico
├─ security_policies.md      # Políticas de seguridad
├─ event_schema.md           # Tipos de eventos
├─ roadmap.md                # MVP roadmap
└─ tool_definitions.json     # Definición formal de tools
```

### Cargar en IA Gateway

```java
// ContextProvider.java
@Component
public class ContextProvider {
    
    private static final String CONTEXT_PATH = "context/";
    
    public ProjectContext loadContext() {
        ProjectContext context = new ProjectContext();
        
        context.setProjectContext(loadMarkdown("project_context.md"));
        context.setArchitecture(loadMarkdown("architecture.md"));
        context.setHardwareMap(loadMarkdown("hardware_map.md"));
        context.setApiContracts(loadMarkdown("api_contracts.md"));
        context.setCurrentState(loadMarkdown("current_state.md"));
        context.setSecurityPolicies(loadMarkdown("security_policies.md"));
        context.setEventSchema(loadMarkdown("event_schema.md"));
        context.setToolDefinitions(loadJson("tool_definitions.json"));
        
        return context;
    }
    
    public void refreshContext() {
        // Re-load project_context cuando cambie arquitectura
        // Llamado en CI/CD deployment
    }
}
```

---

## 4️⃣ EVENT MEMORY (EM)

### Storage: MySQL events table
**Tabla**: `events` (MVP#1)
**Propósito**: Pattern recognition a largo plazo

### Análisis de Patrones

```sql
-- Patrón: Cuándo clap el usuario?
SELECT 
    HOUR(created_at) as hour_of_day,
    DAYOFWEEK(created_at) as day_of_week,
    COUNT(*) as clap_count,
    AVG(JSON_EXTRACT(payload, '$.confidence')) as avg_confidence
FROM events
WHERE device_id = 'esp32_01'
  AND event_type = 'sound.clap_detected'
  AND created_at > DATE_SUB(NOW(), INTERVAL 30 DAY)
GROUP BY HOUR(created_at), DAYOFWEEK(created_at)
ORDER BY clap_count DESC;

-- Insight: "Usuario clap entre 10-14 (mañana) con 89% confianza"
-- Acción IA: No aplicar automatización durante esas horas (testing)

-- Patrón: Correlación temperatura → actividad
SELECT 
    FLOOR(JSON_EXTRACT(temp_event.payload, '$.temperature') / 5) * 5 as temp_range,
    motion_events.event_count
FROM (SELECT * FROM events WHERE event_type = 'temperature.changed') temp_event
JOIN (
    SELECT DATE(created_at) as date, COUNT(*) as event_count
    FROM events
    WHERE event_type = 'motion.detected'
    GROUP BY DATE(created_at)
) motion_events
WHERE DATE(temp_event.created_at) = motion_events.date
ORDER BY temp_range;
```

---

## 🔄 Memory Update Lifecycle

### 1. Durante Conversación (STM)
```
User Input
  ↓
AI Process
  ↓
STM Update (Redis):
  - Add message
  - Update context
  - Track decision
  ↓
Response Generated
```

### 2. Al Terminar Sesión (STM → LTM)
```
Session Expire (1 hour)
  ↓
Evaluate Session:
  - Important decisions? → Save to LTM
  - New patterns? → Extract insights
  - Failures? → Log for learning
  ↓
Archive to MySQL:
  - memory_type: DECISION, INSIGHT, PATTERN
  - effectiveness_score: Calculate
  - related_memory_ids: Link related
  ↓
Redis cleared
```

### 3. Recuperar Contexto (LTM → STM)
```
User Returns
  ↓
New STM Session Created
  ↓
Query LTM for relevant memory:
  - Recent insights (< 7 days)
  - High effectiveness decisions
  - Active patterns
  ↓
Load into new STM context
```

---

## 🎯 Memory Usage Patterns

### Scenario 1: Learning Temperature Preference
```
Day 1: User adjusts temp 3 times to 23°C
  → Store in STM (decision)
  
Day 2-5: User does same pattern
  → Recognize pattern → Create INSIGHT in LTM
  → effectiveness_score: 0.7 (emerging)
  
Day 6-30: Pattern confirmed 15+ times
  → Update INSIGHT: effectiveness_score = 0.95
  → AI now auto-adjust temp to 23°C without prompting
```

### Scenario 2: Avoiding Failed Decisions
```
Attempt 1: AI activates relay for 10 minutes
  → Temperature overshoots (too cold)
  → Outcome: FAILURE
  → Effectiveness: 0.2
  → Store in LTM

Future Attempt: 
  → AI queries LTM for similar decisions
  → Sees FAILURE
  → Adjusts duration to 3 minutes instead
  → Outcome: SUCCESS
```

---

## 🛡️ Memory Governance

### Retention Policy
```
DECISION: Keep indefinitely (all MVPs)
INSIGHT: Keep 90 days (rotate out old patterns)
PATTERN: Keep 180 days (seasonal patterns need history)
LEARNING: Keep 30 days (temporary)
FAILURE: Keep indefinitely (learn from mistakes)
```

### Privacy
```
- Never store sensitive user data (passwords, PII)
- Store only behavioral patterns and decisions
- GDPR: User can request memory purge
- Command: DELETE FROM ai_memory_long_term WHERE user_id = ?
```

### Backup & Recovery
```
- MySQL backups: Daily
- Point-in-time restore: 30 days
- Redis ephemeral: No backup needed
- Archive to S3: Weekly (future)
```

---

**Documento Tipo**: Memory Architecture  
**Audiencia**: Backend architects, AI engineers  
**Implementación**: MVP#2 Phase 1  
**Próximos Pasos**: Schema design, Redis setup

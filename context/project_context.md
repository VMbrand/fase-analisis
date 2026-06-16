# JARVIS - Project Context

**Última actualización**: 28 de Mayo, 2026  
**Versión**: 2.0 (MVP#2 Pre-Implementation)

---

## 📖 Descripción General

**JARVIS** es un sistema de automatización del hogar inteligente basado en eventos, con integración de IA cognitiva como capa central de decisión.

```
JARVIS = Event Sourcing + Device Management + AI Cognitive Layer + Automation Engine
```

### Nombre del Proyecto
**JARVIS** (Just A Really Very Intelligent System)

### Ubicación
`c:\Users\Manuel\Desktop\Proyecto Maximo\MPV\`

### Tech Stack
| Componente | Tecnología | Versión |
|-----------|-----------|---------|
| Runtime | Java | 21 (LTS) |
| Framework | Spring Boot | 3.3.x |
| Database | MySQL | 8.0 |
| Cache | Redis | 7.0+ |
| Hardware | ESP32 | DevKit v1 |
| Speech | Azure Speech API | v1 |
| Vision | Azure Vision / Gemini | 2024 |
| IA Providers | OpenAI, Gemini, Claude, Ollama | Latest |

---

## 🎯 Objetivos por MVP

### MVP#1 (✅ COMPLETADO)
Crear infraestructura básica de eventos y automatización.

**Deliverables**:
- ✅ Event Service (port 8082) - Event sourcing inmutable
- ✅ Device Service (port 8081) - Gestión de dispositivos
- ✅ Automation Service (port 8083) - Motor de reglas estáticas
- ✅ AI Service (port 8085) - Proxy IA básico
- ✅ Event Simulator - Testing sin hardware
- ✅ Docker stack completo
- ✅ MySQL schema particionado
- ✅ Nginx Gateway (port 8080)

**Características**:
- Event sourcing append-only
- Device health tracking
- Static automation rules (SpEL)
- API contracts documentadas
- Soft deletes con audit trail
- Multi-proveedor simulado

**Estado**: 100% funcional, validado, documentado

### MVP#2 (🚀 EN DISEÑO)
Integrar IA cognitiva como capa central.

**Objetivos Clave**:
- [ ] AI Gateway agnóstica (multi-proveedor)
- [ ] Context Layer (project self-awareness)
- [ ] Memory System (STM + LTM)
- [ ] Tool Layer (15+ herramientas)
- [ ] MCP Server (normalización)
- [ ] Natural Language Automation
- [ ] Security & RBAC
- [ ] Multi-modal preparation

**Timeframe**: 6-8 semanas

### MVP#3 (Futuro)
Multi-modal completo: Audio + Visión.

**Características**:
- [ ] Azure Speech to Text
- [ ] Azure Vision API
- [ ] Text to Speech
- [ ] Real-time WebSocket
- [ ] Pattern recognition avanzado
- [ ] Predictive automation

### MVP#4 (Futuro)
Escalado: Múltiples dispositivos, cloud sync, mobile app.

---

## 🏗️ Objetivo Final

Crear un asistente domótico que:

1. **Entiende** la intención del usuario en lenguaje natural
2. **Conoce** el estado actual del sistema en todo momento
3. **Decide** automáticamente sin intervención manual
4. **Anticipa** necesidades basado en patrones históricos
5. **Aprende** de interacciones anteriores
6. **Ejecuta** acciones de forma segura y auditada
7. **Comunica** en lenguaje natural sus acciones

### Diferencia vs MVP#1

```
MVP#1 (Reactivo)
usuario → comando → ejecuta → resultado

MVP#2 (Cognitivo)
usuario → intención → IA analiza → decide → anticipa → ejecuta → explica → aprende
```

---

## 👥 Team & Roles

| Rol | Responsable | Teléfono |
|-----|------------|---------|
| Arquitecto | Manuel | - |
| Backend | Manuel | - |
| Hardware | Manuel (ESP32) | - |
| DevOps | TBD | - |

---

## 📦 Artifacts

### Código Fuente
- `/backend/` - Servicios Java
- `/tools/` - Utilidades (simulator, dev tools)
- `/context/` - Conocimiento del proyecto
- `/docs/` - Documentación

### Documentación
- `README.md` - Quick start
- `STATUS.md` - Estado del proyecto
- `docs/MVP2_ARQUITECTURA_IA_COGNITIVA.md` - Arquitectura MVP#2
- `docs/MULTI_ENVIRONMENT_ARCHITECTURE.md` - Multi-ambiente
- `tools/simulator/README.md` - Event simulator guide

### Deployment
- `deployment/docker-compose.yml` - Stack local
- `deployment/kubernetes/` - K8s manifests (TBD)
- `deployment/terraform/` - IaC (TBD)

---

## 🔗 Integración con Sistemas Externos

### Proveedores de IA (MVP#2)
- **OpenAI** - GPT-4, Vision, Embeddings
- **Google Gemini** - Multi-modal, Vision
- **Anthropic Claude** - Razonamiento profundo
- **Ollama** - Local, privado, sin costo
- **DeepSeek** - Eficiente, open source
- **Meta Llama** - Open source, customizable

### APIs de Microsoft Azure (Futuro)
- **Azure Speech** - STT/TTS
- **Azure Vision** - Image analysis
- **Azure Cognitive Search** - Vector search
- **Azure OpenAI** - LLM privado

### MQTT (MVP#3)
- Eclipse Mosquitto
- MQTT 3.1.1 / 5.0

---

## 📊 Métricas de Éxito

### MVP#2
- [ ] AI Gateway responde en < 2s (p95)
- [ ] Costo API < $10/mes para desarrollo
- [ ] 15+ tools disponibles
- [ ] RBAC 100% funcional
- [ ] 0 acciones peligrosas sin validación
- [ ] Documentación 100% completa
- [ ] Test coverage > 80%

### MVP#3
- [ ] Latencia STT < 3s
- [ ] Latencia Vision < 2s
- [ ] Voice interaction end-to-end

---

## 🚫 Restricciones

### Tecnológicas
- Java 21+ requerido
- Spring Boot 3.3+ requerido
- MySQL 8.0+ requerido
- Docker requerido para deployment

### Funcionales
- NO depender exclusivamente de OpenAI
- NO depender del hardware ESP32 (simulator existe)
- NO usar ChatBot - IA debe ser capa cognitiva
- NO guardar conversaciones sin consentimiento

### Seguridad
- TODOS los tokens de IA en `.env` (nunca en git)
- RBAC obligatorio para acciones peligrosas
- Audit log para TODAS las decisiones
- Rate limiting en APIs

### Escalabilidad
- Sistema debe soportar 100+ dispositivos
- Database debe particionar por año
- Redis debe ser stateless (opcional)
- Services debe ser horizontalmente escalable

---

## 🔐 Información Sensible

### Credenciales (NUNCA en Git)
```bash
# .env.local
OPENAI_API_KEY=sk-...
GEMINI_API_KEY=...
CLAUDE_API_KEY=...
OLLAMA_ENDPOINT=http://localhost:11434
AZURE_SPEECH_KEY=...
AZURE_VISION_KEY=...
```

### Ambiente
- **Development**: localhost, Ollama local, no costos
- **Testing**: Docker, simulado
- **Production**: TBD (MVP#3)

---

## 📚 Referencias Importantes

### Arquitectura
- `context/architecture.md` - Componentes y relaciones
- `docs/MULTI_ENVIRONMENT_ARCHITECTURE.md` - Multi-ambiente
- `docs/MVP2_ARQUITECTURA_IA_COGNITIVA.md` - IA Cognitiva

### APIs
- `context/api_contracts.md` - Contratos HTTP
- Backend endpoints documentados en Swagger (localhost:8080/swagger-ui.html)

### Hardware
- `context/hardware_map.md` - Pines ESP32, capacidades

### Estado
- `context/current_state.md` - Estado actual (auto-actualizado)

---

## ⚙️ Quick Links

| Recurso | Ubicación | Propósito |
|---------|-----------|----------|
| Documentación | `./docs/` | Guías técnicas |
| Código | `./backend/` | Implementación |
| Contexto IA | `./context/` | Knowledge base |
| Deployment | `./deployment/` | Stack |
| Simulator | `./tools/simulator/` | Testing sin hardware |

---

## 🔄 Actualizaciones Recientes

| Fecha | Cambio | Versión |
|-------|--------|---------|
| 2026-05-28 | Arquitectura MVP#2 diseñada | 2.0 |
| 2026-05-27 | MVP#1 completado al 100% | 1.0 |
| 2026-05-15 | Device Service implementado | 0.9 |

---

**Documento Tipo**: Project Overview  
**Audiencia**: Arquitectos, Desarrolladores, AI Models  
**Actualización**: Manual + Auto en cambios arquitectónicos  
**Clasificación**: Público (no sensible)

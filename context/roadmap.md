# Roadmap

**Versión**: 2.0 (MVP#2 Planning)  
**Horizonte**: 3 años  
**Última Actualización**: 28 Mayo 2026

---

## 📅 Timeline de MVPs

```
2026        2027        2028
|-----------|-----------|-----------|
MVP#1 ✅    MVP#2 🚀    MVP#3 ⬜    MVP#4 ⬜
(Jun-Jul)   (Jul-Sep)   (Q1 2027)  (Later)

Event       AI          Voice+     Scale+
Sourcing    Cognitive   Vision     Cloud
```

---

## MVP#1: Event Sourcing Foundation ✅

**Timeline**: May 1 - May 28, 2026 (COMPLETED)  
**Duration**: ~4 semanas  
**Status**: 100% DONE ✅

### Features Completed
- ✅ Event Service (immutable event sourcing)
- ✅ Device Service (device management + health)
- ✅ Automation Service (static SpEL rules)
- ✅ Event Simulator (no hardware needed)
- ✅ Docker stack (fully containerized)
- ✅ MySQL schema (partitioned by year)
- ✅ Documentation (complete)

### Metrics Achieved
- Zero hardware dependency ✅
- 120-180 events/sec sustained
- Sub-100ms API latency (p95)
- 100% availability (dev environment)

### Lessons Learned
1. Spring Events async is good for decoupling
2. Event partitioning crucial for scalability
3. Simulator essential for development velocity
4. Docker simplifies dev/test setup

---

## MVP#2: AI Cognitive Layer 🚀

**Timeline**: June 1 - August 15, 2026 (ESTIMATED)  
**Duration**: ~11-12 semanas  
**Status**: Design DONE, Foundation implementation started

### Phases

#### Phase 1: Foundation (Weeks 1-2)
```
Goals:
- AI Gateway scaffold
- Multi-provider adapter
- Context Layer files

Deliverables:
[x] AI Gateway Spring Boot service (port 8087)
[ ] Support OpenAI + Gemini + Ollama adapters
[x] /context/ folder with 10 markdown/json files
[x] MemoryService basic structure
[x] Tool Registry scaffold with guarded tools

Time: 10-15 hours
```

#### Phase 2: Core AI (Weeks 3-4)
```
Goals:
- AI reasoning fully working
- Tool execution
- Memory persistence

Deliverables:
[ ] AI Orchestrator complete
[ ] 15+ Tools implemented
[ ] STM (Redis) working
[ ] LTM (MySQL) schema + queries
[ ] RBAC + validation layer

Time: 20-25 hours
```

#### Phase 3: NLU & Automation (Weeks 5-6)
```
Goals:
- Natural language to automation rules
- Intent extraction

Deliverables:
[ ] NLU Model integration (Stanford NLP / SpaCy)
[ ] Intent recognition for climate, lighting, etc
[ ] Auto-SpEL generation
[ ] Validation of generated rules

Time: 15-20 hours
```

#### Phase 4: MCP & Integration (Weeks 7-8)
```
Goals:
- MCP Server fully functional
- External AI model integration

Deliverables:
[ ] MCP Server (port 9000)
[ ] Tools endpoint (15+ tools)
[ ] Resources endpoint (context files)
[ ] Prompts endpoint (system instructions)
[ ] Integration testing with Claude

Time: 15-18 hours
```

#### Phase 5: Multi-Modal Prep (Weeks 9-10)
```
Goals:
- Audio/Image handlers scaffolded
- Single cognitive entry point

Deliverables:
[ ] TextInputHandler (working)
[ ] AudioInputHandler (scaffold)
[ ] ImageInputHandler (scaffold)
[ ] EventStreamHandler (working)
[ ] Unified processing pipeline

Time: 8-10 hours
```

#### Phase 6: Polish & Testing (Weeks 11-12)
```
Goals:
- Quality, performance, documentation

Deliverables:
[ ] Unit tests (>80% coverage)
[ ] Integration tests
[ ] Load tests (100 concurrent users)
[ ] Documentation (API, architecture, how-to)
[ ] Demo scenarios

Time: 12-15 hours
```

### MVP#2 Deliverables
1. **AI Gateway (8087)** - Multi-provider LLM routing
2. **Context Layer** - Project self-knowledge
3. **Memory System** - STM + LTM + PM + EM
4. **Tool Layer** - 15+ desacoplados tools
5. **MCP Server** - Normalización de herramientas
6. **NLU Engine** - Natural language to automation
7. **Security** - RBAC, audit logging
8. **APIs** - REST fully documented
9. **Multi-Modal Setup** - Ready for audio/vision
10. **Documentation** - 50+ pages

### Success Criteria
- [ ] AI responds to user intent in < 2s (p95)
- [ ] Can create automation from natural language
- [ ] 95%+ safety validation (no dangerous actions executed)
- [ ] Memory system retains learnings
- [ ] Multi-provider works (OpenAI OR Gemini OR Ollama)
- [ ] Test coverage > 80%
- [ ] Documentation complete

---

## MVP#3: Multi-Modal & Real Devices ⬜

**Timeline**: September - December 2026  
**Duration**: ~12-14 semanas  
**Status**: Not started (design in progress)

### Features
- [ ] **Audio Input**: Azure Speech to Text
- [ ] **Voice Output**: Text to Speech synthesis
- [ ] **Image Input**: Computer vision analysis
- [ ] **Real-time Stream**: WebSocket for events
- [ ] **Pattern Learning**: Advanced ML models
- [ ] **Device Prediction**: Anticipate user needs
- [ ] **Cross-device**: Coordination between 5+ ESP32s
- [ ] **Mobile App**: React Native for iOS/Android

### Deliverables
1. Speech to Text integration (< 3s latency)
2. Text to Speech (natural voices)
3. Vision analysis (describe images)
4. Real-time WebSocket API
5. Advanced pattern recognition
6. Predictive automation
7. Multi-device orchestration
8. Mobile companion app

### Success Criteria
- [ ] Voice commands work end-to-end
- [ ] Image description accurate
- [ ] System anticipates 80% of actions
- [ ] Latency < 500ms for voice
- [ ] Mobile app has 90%+ parity with web

---

## MVP#4: Cloud Scale & Enterprise ⬜

**Timeline**: 2027  
**Status**: Conceptual

### Features
- [ ] **Cloud Deployment**: AWS/Azure multi-region
- [ ] **Enterprise Auth**: SSO, LDAP, OAuth2
- [ ] **Multi-tenant**: Shared backend, isolated data
- [ ] **Webhooks**: External integrations (IFTTT, Zapier)
- [ ] **MQTT**: Scalable message broker
- [ ] **Analytics**: Advanced dashboards
- [ ] **Marketplace**: Community-developed automations
- [ ] **API Gateway**: Rate limiting, versioning

### Estimated Timeline
- Q1 2027: Cloud infrastructure
- Q2 2027: Multi-tenant architecture
- Q3 2027: Marketplace launch
- Q4 2027: Enterprise features

---

## 🎯 Features Backlog (Prioritized)

### High Priority (Next MVP)
- [ ] User Service complete (MVP#2)
- [ ] Natural language automation (MVP#2)
- [ ] Multi-provider AI support (MVP#2)
- [ ] RBAC enforcement (MVP#2)
- [ ] Memory persistence (MVP#2)

### Medium Priority (MVP#3)
- [ ] Voice interaction (STT/TTS)
- [ ] Image analysis
- [ ] Real-time WebSocket
- [ ] Pattern learning
- [ ] Cross-device scenes

### Low Priority (MVP#4+)
- [ ] Cloud deployment
- [ ] Mobile app
- [ ] Marketplace
- [ ] Enterprise auth
- [ ] Advanced analytics

---

## 🚫 Out of Scope (MVP#1-3)

The following are explicitly DEFERRED to later:

- **Hardware Improvement**: New sensors/actuators (MVP#4)
- **Cloud Sync**: Firebase/Azure integration (MVP#4)
- **Mobile Native**: iOS/Android apps (MVP#3)
- **Marketplace**: Community marketplace (MVP#4)
- **Industrial IoT**: Enterprise deployments (MVP#4+)
- **Real-time DB**: Firestore/DynamoDB (MVP#4)
- **Advanced ML**: Custom model training (Future)

---

## 📊 Effort Estimates

| MVP | Weeks | Dev Hours | QA Hours | Total | Team |
|-----|-------|-----------|----------|-------|------|
| #1 | 4 | 120 | 20 | 140 | 1 person ✅ |
| #2 | 12 | 280 | 60 | 340 | 1-2 people |
| #3 | 14 | 350 | 80 | 430 | 2-3 people |
| #4 | 16+ | 500+ | 150+ | 650+ | 3-5 people |

**Estimated Project Duration**: 18-24 months (to MVP#3)

---

## 💰 Cost Estimates (Development)

| Item | MVP#1 | MVP#2 | MVP#3 | MVP#4 |
|------|-------|-------|-------|-------|
| Infrastructure | $50/mo | $100/mo | $500/mo | $2k/mo |
| AI APIs | $0 | $20/mo | $50/mo | $200/mo |
| Developer Time | $5k | $15k | $20k | $25k |
| DevOps/Ops | $0 | $2k | $5k | $10k |
| **Total** | **$5k** | **$17k** | **$25k** | **$35k** |

---

## 🔄 Dependency Graph

```
MVP#1 (Event Sourcing)
    ↓
MVP#2 (AI Cognitive)
    ├─ MVP#3a (Voice Interface)
    ├─ MVP#3b (Vision)
    └─ MVP#3c (Advanced ML)
        ↓
    MVP#4 (Enterprise Scale)
```

**Can start MVP#3a/3b in parallel with MVP#2 end phases**

---

## 📍 Milestones & Dates

### MVP#2 Milestones
- 🟢 **June 1**: Start AI Gateway
- 🟡 **June 15**: Core AI working
- 🟡 **July 1**: MCP Server complete
- 🟡 **July 15**: Natural language automation
- 🟢 **August 1**: All features done
- 🟢 **August 15**: Production ready

### MVP#3 Milestones (Projected)
- **Sept 1**: Audio/Vision scaffolds
- **Oct 1**: All multi-modal working
- **Nov 1**: Pattern learning
- **Dec 1**: Beta release

---

## 🎓 Learning Curve

| Phase | Complexity | New Tech | Time to Master |
|-------|-----------|----------|-----------------|
| MVP#1 | Low | Event sourcing, Spring Data | ✅ Done |
| MVP#2 | Medium | LLMs, MCP, NLU | 2-3 weeks |
| MVP#3 | High | Speech APIs, Vision APIs | 3-4 weeks |
| MVP#4 | High | Kubernetes, Multi-tenancy | 4-6 weeks |

---

## 🔮 Vision Statement (5 Years)

> JARVIS should become an **autonomous home brain** that learns from user behavior, anticipates needs, and executes actions intelligently without explicit commands. By 2030, it should support 100+ devices, multiple homes, and seamlessly integrate with external services (weather, calendar, grocery, etc.).

---

**Documento Tipo**: Product Roadmap  
**Audiencia**: Product managers, architects, stakeholders  
**Review Schedule**: Quarterly  
**Next Review**: August 31, 2026

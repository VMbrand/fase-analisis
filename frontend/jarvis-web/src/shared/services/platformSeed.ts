import type {
  Automation,
  ChatMessage,
  InternalArchiveItem,
  MaximoEvent,
  MaximoNode,
  Metric,
  NavigationItem,
  Pilot,
  ServiceHealth
} from "../types/platform";

export const adminNavigation: NavigationItem[] = [
  { id: "admin-dashboard", mode: "admin", label: "Dashboard", path: "/admin/dashboard", icon: "dashboard", description: "Estado operativo de Cognitaria Platform." },
  { id: "admin-devices", mode: "admin", label: "Dispositivos", path: "/admin/devices", icon: "cpu", description: "Prototipos Maximo Node, firmware, salud y asignaciones." },
  { id: "admin-events", mode: "admin", label: "Eventos", path: "/admin/events", icon: "events", description: "Monitor de eventos en tiempo real y trazabilidad tecnica." },
  { id: "admin-services", mode: "admin", label: "Servicios", path: "/admin/services", icon: "services", description: "Health de servicios, gateway y dependencias." },
  { id: "admin-logs", mode: "admin", label: "Logs tecnicos", path: "/admin/logs", icon: "logs", description: "Bitacora tecnica para ingenieria y soporte." },
  { id: "admin-pilots", mode: "admin", label: "Pilotos", path: "/admin/pilots", icon: "activity", description: "Pilotos activos, responsables y siguientes acciones." },
  { id: "admin-clients", mode: "admin", label: "Clientes", path: "/admin/clients", icon: "building", description: "Cuentas cliente y relacion operacional." },
  { id: "admin-usage", mode: "admin", label: "Metricas de uso", path: "/admin/usage", icon: "activity", description: "Uso, sesiones, eventos y adopcion." },
  { id: "admin-device-config", mode: "admin", label: "Config. dispositivos", path: "/admin/device-config", icon: "settings", description: "Provisionamiento y configuracion futura de nodos." },
  { id: "admin-health", mode: "admin", label: "Health check", path: "/admin/health", icon: "health", description: "Pruebas rapidas de disponibilidad y latencia." },
  { id: "admin-esp32", mode: "admin", label: "Diagnostico ESP32", path: "/admin/esp32", icon: "integrations", description: "RSSI, firmware, heartbeat, bridge HTTP y memoria." },
  { id: "admin-automations", mode: "admin", label: "Automatizaciones", path: "/admin/automations", icon: "automation", description: "Reglas seguras, auditables y sin autonomia peligrosa." },
  { id: "admin-integrations", mode: "admin", label: "Integraciones", path: "/admin/integrations", icon: "integrations", description: "APIs, webhooks y conectores futuros." },
  { id: "admin-ai-lab", mode: "admin", label: "Laboratorio IA", path: "/admin/ai-lab", icon: "lab", description: "Zona experimental interna sin proveedores externos activos." },
  { id: "admin-audit", mode: "admin", label: "Auditoria", path: "/admin/audit", icon: "shield", description: "Trazabilidad de pruebas, cambios, diagnosticos y acciones sobre dispositivos." },
  { id: "admin-internal-archive", mode: "admin", label: "Archivo interno", path: "/admin/internal-archive", icon: "shield", description: "Fondo Emprender y validacion empresarial fuera del cliente.", internal: true }
];

export const clientNavigation: NavigationItem[] = [
  { id: "client-home", mode: "client", label: "Inicio", path: "/client/home", icon: "home", description: "Resumen claro de tu Maximo Node." },
  { id: "client-node", mode: "client", label: "Mi Dispositivo", path: "/client/device", icon: "cpu", description: "Estado, ultima conexion, senal y prueba segura de tu dispositivo." },
  { id: "client-activity", mode: "client", label: "Chat", path: "/client/activity", icon: "chat", description: "Conversa con Maximo, conserva historial y resuelve alertas con contexto del dispositivo." },
  { id: "client-support", mode: "client", label: "Soporte", path: "/client/support", icon: "support", description: "Chat y ayuda con contexto de tu dispositivo." }
];

export const adminMetrics: Metric[] = [
  { label: "Servicios core", value: "7/8", detail: "event-service degradado", tone: "warn" },
  { label: "Maximo Nodes", value: "32", detail: "28 online, 4 requieren revision", tone: "good" },
  { label: "Eventos hoy", value: "1.284", detail: "98% procesados", tone: "neutral" },
  { label: "Pilotos activos", value: "11", detail: "3 con riesgo operacional", tone: "bad" }
];

export const clientMetrics: Metric[] = [
  { label: "Maximo Node", value: "Online", detail: "Heartbeat hace 42 s", tone: "good" },
  { label: "Eventos", value: "18", detail: "Ultimas 24 horas", tone: "neutral" },
  { label: "Alertas", value: "2", detail: "1 requiere soporte", tone: "warn" },
  { label: "Automatizaciones", value: "4", detail: "Todas seguras", tone: "good" }
];

export const maximoNodes: MaximoNode[] = [
  {
    id: "esp32_01",
    name: "Maximo Node A1",
    customer: "Clinica Horizonte",
    firmware: "0.3.0",
    status: "online",
    lastConnection: "2026-06-04 09:42",
    eventCount: 826,
    wifiSignal: "-48 dBm",
    power: "USB",
    health: "good",
    environment: "Piloto salud"
  },
  {
    id: "esp32_02",
    name: "Maximo Node B2",
    customer: "Colegio Andino",
    firmware: "0.2.0",
    status: "stale",
    lastConnection: "2026-06-04 08:17",
    eventCount: 311,
    wifiSignal: "-71 dBm",
    power: "USB",
    health: "warn",
    environment: "Piloto educacion"
  },
  {
    id: "sim_01",
    name: "Simulador interno",
    customer: "Cognitaria Lab",
    firmware: "sim",
    status: "simulated",
    lastConnection: "2026-06-04 09:58",
    eventCount: 94,
    wifiSignal: "virtual",
    power: "N/D",
    health: "neutral",
    environment: "Laboratorio"
  }
];

export const eventStream: MaximoEvent[] = [
  { id: "evt-1001", source: "esp32_01", type: "device.heartbeat", severity: "info", status: "processed", time: "09:42:12" },
  { id: "evt-1002", source: "esp32_01", type: "user.message", severity: "info", status: "processed", time: "09:38:44" },
  { id: "evt-1003", source: "esp32_02", type: "device.stale", severity: "warning", status: "open", time: "08:17:02" },
  { id: "evt-1004", source: "gateway", type: "tool.timeout", severity: "warning", status: "processed", time: "08:05:31" },
  { id: "evt-1005", source: "esp32_01", type: "audio.summary", severity: "info", status: "processed", time: "07:54:10" }
];

export const serviceHealth: ServiceHealth[] = [
  { id: "svc-ai", name: "AI Gateway", port: "8087", status: "online", latency: "82 ms", owner: "Platform" },
  { id: "svc-device", name: "Device Service", port: "8081", status: "online", latency: "41 ms", owner: "IoT" },
  { id: "svc-event", name: "Event Service", port: "8082", status: "degraded", latency: "1.8 s", owner: "Core" },
  { id: "svc-auto", name: "Automation Service", port: "8083", status: "online", latency: "96 ms", owner: "Core" },
  { id: "svc-ollama", name: "Ollama Local", port: "11434", status: "online", latency: "local", owner: "AI Lab" },
  { id: "svc-db", name: "MySQL", port: "3306", status: "online", latency: "18 ms", owner: "Data" }
];

export const pilots: Pilot[] = [
  { id: "pil-001", customer: "Clinica Horizonte", stage: "Semana 3", owner: "Operaciones", health: "good", nextStep: "Validar evidencia de uso" },
  { id: "pil-002", customer: "Colegio Andino", stage: "Kickoff", owner: "Soporte", health: "warn", nextStep: "Actualizar firmware del nodo" },
  { id: "pil-003", customer: "Centro NeuroVida", stage: "Cierre", owner: "Investigacion", health: "good", nextStep: "Documentar aprendizajes" }
];

export const automations: Automation[] = [
  { id: "aut-01", name: "Alerta por nodo stale", scope: "admin", status: "active", trigger: "Sin heartbeat > 90 s" },
  { id: "aut-02", name: "Resumen diario de eventos", scope: "client", status: "active", trigger: "Todos los dias 18:00" },
  { id: "aut-03", name: "Escalar alerta critica", scope: "admin", status: "draft", trigger: "Severidad critica abierta" }
];

export const initialChatMessages: ChatMessage[] = [
  { id: "msg-1", author: "cognitaria", text: "Estoy listo para ayudarte con tu Maximo Node.", time: "09:31" },
  { id: "msg-2", author: "client", text: "Quiero entender por que aparecio una alerta.", time: "09:32" },
  { id: "msg-3", author: "cognitaria", text: "La alerta viene de un heartbeat tardio. El dispositivo volvio a estar online.", time: "09:33" }
];

export const internalArchive: InternalArchiveItem[] = [
  { title: "Cartas de intencion", status: "Interno", location: "src/admin/adminData.ts" },
  { title: "Checklist Fondo Emprender", status: "Documentacion", location: "docs/CHECKLIST_FONDO_EMPRENDER_COGNITARIA.md" },
  { title: "Modelo corporativo Fondo Emprender", status: "Documentacion", location: "docs/MODELO_CORPORATIVO_FONDO_EMPRENDER.md" },
  { title: "Evidencias empresariales", status: "Interno", location: "docs/COGNITARIA_VALIDATION_DOMAIN_DDD.md" }
];

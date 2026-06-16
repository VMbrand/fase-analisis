import {
  BrainCircuit,
  CalendarClock,
  Cpu,
  FileCheck2,
  FileText,
  FolderCheck,
  LayoutDashboard,
  RadioTower,
  Rocket,
  Users
} from "lucide-react";
import type { AdminMetric, AdminModule, RoleOption } from "./types";

export const roles: RoleOption[] = [
  {
    id: "admin",
    label: "Administrador",
    description: "Acceso total, aprobaciones y exportaciones."
  },
  {
    id: "operations",
    label: "Operaciones",
    description: "Gestiona pilotos, dispositivos, eventos y evidencias."
  },
  {
    id: "commercial",
    label: "Comercial",
    description: "Gestiona clientes, entrevistas y cartas de intencion."
  },
  {
    id: "research",
    label: "Investigacion",
    description: "Consulta evidencias, aprendizajes y entrevistas."
  },
  {
    id: "auditor",
    label: "Auditor",
    description: "Lectura, trazabilidad y exportacion controlada."
  }
];

export const overviewMetrics: AdminMetric[] = [
  { label: "Clientes activos", value: "42", delta: "+8 este mes", tone: "good" },
  { label: "Pilotos en curso", value: "11", delta: "3 requieren accion", tone: "warn" },
  { label: "Evidencias validadas", value: "184", delta: "91% completas", tone: "good" },
  { label: "Eventos criticos", value: "6", delta: "-2 vs semana anterior", tone: "bad" }
];

export const adminModules: AdminModule[] = [
  {
    id: "overview",
    label: "Resumen",
    singular: "Resumen",
    description: "Vista ejecutiva de salud operativa, conversion y trazabilidad.",
    icon: LayoutDashboard,
    route: "/admin",
    owner: "Direccion",
    risk: "Medio",
    permissions: [
      { role: "admin", actions: ["view", "export"] },
      { role: "operations", actions: ["view"] },
      { role: "commercial", actions: ["view"] },
      { role: "research", actions: ["view"] },
      { role: "auditor", actions: ["view", "export"] }
    ],
    metrics: overviewMetrics,
    columns: [
      { key: "area", label: "Area" },
      { key: "health", label: "Salud", kind: "status" },
      { key: "owner", label: "Responsable", kind: "owner" },
      { key: "nextStep", label: "Siguiente accion" }
    ],
    records: [
      { id: "ov-1", area: "Relacion clientes", health: "En control", owner: "Comercial", nextStep: "Completar 5 entrevistas pendientes" },
      { id: "ov-2", area: "Pilotos", health: "Atencion", owner: "Operaciones", nextStep: "Resolver disponibilidad de dispositivos" },
      { id: "ov-3", area: "Aprendizajes", health: "En control", owner: "Investigacion", nextStep: "Cerrar retro de cohorte Andes" }
    ],
    formFields: []
  },
  {
    id: "clients",
    label: "Clientes",
    singular: "Cliente",
    description: "Organizaciones, contactos, segmentos, pipeline y estado comercial.",
    icon: Users,
    route: "/admin/clientes",
    owner: "Comercial",
    risk: "Medio",
    permissions: [
      { role: "admin", actions: ["view", "create", "edit", "approve", "export"] },
      { role: "commercial", actions: ["view", "create", "edit", "export"] },
      { role: "operations", actions: ["view"] },
      { role: "research", actions: ["view"] },
      { role: "auditor", actions: ["view", "export"] }
    ],
    metrics: [
      { label: "Activos", value: "42", delta: "+8", tone: "good" },
      { label: "En discovery", value: "16", delta: "5 sin entrevista", tone: "warn" },
      { label: "Con piloto", value: "11", delta: "+2", tone: "good" }
    ],
    columns: [
      { key: "name", label: "Cliente" },
      { key: "segment", label: "Segmento" },
      { key: "owner", label: "Responsable", kind: "owner" },
      { key: "status", label: "Estado", kind: "status" },
      { key: "lastContact", label: "Ultimo contacto", kind: "date" }
    ],
    records: [
      { id: "cli-1", name: "Clinica Horizonte", segment: "Salud", owner: "Laura Mesa", status: "Piloto activo", lastContact: "2026-06-01" },
      { id: "cli-2", name: "Colegio Andino", segment: "Educacion", owner: "Mateo Ruiz", status: "Carta pendiente", lastContact: "2026-05-30" },
      { id: "cli-3", name: "Centro NeuroVida", segment: "Clinico", owner: "Ana Torres", status: "Discovery", lastContact: "2026-05-29" }
    ],
    formFields: [
      { key: "name", label: "Nombre del cliente", type: "text", required: true },
      { key: "segment", label: "Segmento", type: "select", options: ["Salud", "Educacion", "Clinico", "Empresa"], required: true },
      { key: "contact", label: "Contacto principal", type: "text", required: true },
      { key: "email", label: "Email", type: "email" },
      { key: "notes", label: "Notas de relacion", type: "textarea" }
    ]
  },
  {
    id: "interviews",
    label: "Entrevistas",
    singular: "Entrevista",
    description: "Agenda, notas, hallazgos, objeciones y proximas acciones.",
    icon: CalendarClock,
    route: "/admin/entrevistas",
    owner: "Comercial",
    risk: "Bajo",
    permissions: [
      { role: "admin", actions: ["view", "create", "edit", "export"] },
      { role: "commercial", actions: ["view", "create", "edit"] },
      { role: "research", actions: ["view", "export"] },
      { role: "auditor", actions: ["view"] }
    ],
    metrics: [
      { label: "Agendadas", value: "19", delta: "7 esta semana", tone: "good" },
      { label: "Sin transcripcion", value: "4", delta: "Revisar", tone: "warn" },
      { label: "Insights", value: "38", delta: "+12", tone: "good" }
    ],
    columns: [
      { key: "client", label: "Cliente" },
      { key: "type", label: "Tipo" },
      { key: "date", label: "Fecha", kind: "date" },
      { key: "status", label: "Estado", kind: "status" },
      { key: "owner", label: "Responsable", kind: "owner" }
    ],
    records: [
      { id: "int-1", client: "Colegio Andino", type: "Discovery", date: "2026-06-04", status: "Agendada", owner: "Mateo Ruiz" },
      { id: "int-2", client: "Clinica Horizonte", type: "Seguimiento", date: "2026-06-02", status: "Completada", owner: "Laura Mesa" },
      { id: "int-3", client: "NeuroVida", type: "Tecnica", date: "2026-05-31", status: "Notas pendientes", owner: "Ana Torres" }
    ],
    formFields: [
      { key: "client", label: "Cliente", type: "text", required: true },
      { key: "type", label: "Tipo", type: "select", options: ["Discovery", "Tecnica", "Seguimiento", "Cierre"], required: true },
      { key: "date", label: "Fecha", type: "date", required: true },
      { key: "owner", label: "Responsable", type: "text" },
      { key: "notes", label: "Notas", type: "textarea" }
    ]
  },
  {
    id: "intentLetters",
    label: "Cartas de intencion",
    singular: "Carta de intencion",
    description: "Documentos, aprobaciones, vencimientos y versionamiento comercial.",
    icon: FileText,
    route: "/admin/cartas-intencion",
    owner: "Comercial",
    risk: "Alto",
    permissions: [
      { role: "admin", actions: ["view", "create", "edit", "approve", "export"] },
      { role: "commercial", actions: ["view", "create", "edit", "export"] },
      { role: "operations", actions: ["view"] },
      { role: "auditor", actions: ["view", "export"] }
    ],
    metrics: [
      { label: "Firmadas", value: "9", delta: "+3", tone: "good" },
      { label: "En aprobacion", value: "5", delta: "2 vencen pronto", tone: "warn" },
      { label: "Rechazadas", value: "1", delta: "Sin cambio", tone: "neutral" }
    ],
    columns: [
      { key: "client", label: "Cliente" },
      { key: "version", label: "Version" },
      { key: "expiresAt", label: "Vence", kind: "date" },
      { key: "status", label: "Estado", kind: "status" },
      { key: "owner", label: "Responsable", kind: "owner" }
    ],
    records: [
      { id: "loi-1", client: "Colegio Andino", version: "v2", expiresAt: "2026-06-12", status: "Legal", owner: "Mateo Ruiz" },
      { id: "loi-2", client: "Clinica Horizonte", version: "v3", expiresAt: "2026-07-01", status: "Firmada", owner: "Laura Mesa" },
      { id: "loi-3", client: "Empresa Delta", version: "v1", expiresAt: "2026-06-08", status: "Por aprobar", owner: "Ana Torres" }
    ],
    formFields: [
      { key: "client", label: "Cliente", type: "text", required: true },
      { key: "version", label: "Version", type: "text", placeholder: "v1" },
      { key: "expiresAt", label: "Fecha de vencimiento", type: "date" },
      { key: "status", label: "Estado", type: "select", options: ["Borrador", "Legal", "Por aprobar", "Firmada"] },
      { key: "summary", label: "Condiciones clave", type: "textarea" }
    ]
  },
  {
    id: "pilots",
    label: "Pilotos",
    singular: "Piloto",
    description: "Implementaciones controladas, objetivos, hitos y criterios de exito.",
    icon: Rocket,
    route: "/admin/pilotos",
    owner: "Operaciones",
    risk: "Alto",
    permissions: [
      { role: "admin", actions: ["view", "create", "edit", "approve", "export"] },
      { role: "operations", actions: ["view", "create", "edit", "export"] },
      { role: "commercial", actions: ["view"] },
      { role: "research", actions: ["view", "edit"] },
      { role: "auditor", actions: ["view", "export"] }
    ],
    metrics: [
      { label: "Activos", value: "11", delta: "+2", tone: "good" },
      { label: "Bloqueados", value: "3", delta: "Hardware", tone: "bad" },
      { label: "Con exito", value: "7", delta: "64%", tone: "good" }
    ],
    columns: [
      { key: "client", label: "Cliente" },
      { key: "phase", label: "Fase" },
      { key: "score", label: "Score", kind: "score" },
      { key: "status", label: "Estado", kind: "status" },
      { key: "owner", label: "Responsable", kind: "owner" }
    ],
    records: [
      { id: "pil-1", client: "Clinica Horizonte", phase: "Semana 3", score: 82, status: "Activo", owner: "Sofia Leon" },
      { id: "pil-2", client: "Colegio Andino", phase: "Kickoff", score: 57, status: "Riesgo", owner: "Daniel Mora" },
      { id: "pil-3", client: "NeuroVida", phase: "Cierre", score: 91, status: "Exitoso", owner: "Sofia Leon" }
    ],
    formFields: [
      { key: "client", label: "Cliente", type: "text", required: true },
      { key: "objective", label: "Objetivo del piloto", type: "textarea", required: true },
      { key: "startDate", label: "Inicio", type: "date" },
      { key: "owner", label: "Responsable", type: "text" },
      { key: "successMetric", label: "Metrica de exito", type: "text" }
    ]
  },
  {
    id: "devices",
    label: "Dispositivos",
    singular: "Dispositivo",
    description: "Inventario, asignacion, salud, firmware y ultimos heartbeats.",
    icon: Cpu,
    route: "/admin/dispositivos",
    owner: "Operaciones",
    risk: "Alto",
    permissions: [
      { role: "admin", actions: ["view", "create", "edit", "approve", "export"] },
      { role: "operations", actions: ["view", "create", "edit", "export"] },
      { role: "research", actions: ["view"] },
      { role: "auditor", actions: ["view", "export"] }
    ],
    metrics: [
      { label: "Online", value: "28", delta: "93%", tone: "good" },
      { label: "Stale", value: "4", delta: "Revisar", tone: "warn" },
      { label: "Firmware viejo", value: "7", delta: "Actualizar", tone: "warn" }
    ],
    columns: [
      { key: "deviceId", label: "Device ID" },
      { key: "client", label: "Cliente" },
      { key: "firmware", label: "Firmware" },
      { key: "status", label: "Estado", kind: "status" },
      { key: "lastSeen", label: "Ultimo heartbeat", kind: "date" }
    ],
    records: [
      { id: "dev-1", deviceId: "esp32_01", client: "Clinica Horizonte", firmware: "0.3.0", status: "Online", lastSeen: "2026-06-03" },
      { id: "dev-2", deviceId: "esp32_02", client: "Colegio Andino", firmware: "0.2.0", status: "Stale", lastSeen: "2026-06-01" },
      { id: "dev-3", deviceId: "sim_01", client: "Lab Interno", firmware: "sim", status: "Simulado", lastSeen: "2026-06-03" }
    ],
    formFields: [
      { key: "deviceId", label: "Device ID", type: "text", required: true },
      { key: "client", label: "Cliente asignado", type: "text" },
      { key: "firmware", label: "Firmware", type: "text" },
      { key: "location", label: "Ubicacion", type: "text" },
      { key: "notes", label: "Notas tecnicas", type: "textarea" }
    ]
  },
  {
    id: "events",
    label: "Eventos",
    singular: "Evento",
    description: "Telemetria, eventos humanos, alertas, origen y severidad.",
    icon: RadioTower,
    route: "/admin/eventos",
    owner: "Operaciones",
    risk: "Medio",
    permissions: [
      { role: "admin", actions: ["view", "create", "edit", "export"] },
      { role: "operations", actions: ["view", "create", "edit", "export"] },
      { role: "research", actions: ["view", "export"] },
      { role: "auditor", actions: ["view", "export"] }
    ],
    metrics: [
      { label: "Hoy", value: "1.284", delta: "+18%", tone: "neutral" },
      { label: "Criticos", value: "6", delta: "2 abiertos", tone: "bad" },
      { label: "Procesados", value: "98%", delta: "SLA OK", tone: "good" }
    ],
    columns: [
      { key: "eventType", label: "Tipo" },
      { key: "source", label: "Origen" },
      { key: "severity", label: "Severidad", kind: "status" },
      { key: "status", label: "Estado", kind: "status" },
      { key: "createdAt", label: "Fecha", kind: "date" }
    ],
    records: [
      { id: "evt-1", eventType: "device.heartbeat", source: "esp32_01", severity: "Info", status: "Procesado", createdAt: "2026-06-03" },
      { id: "evt-2", eventType: "sensor.temperature", source: "esp32_02", severity: "Alta", status: "Abierto", createdAt: "2026-06-03" },
      { id: "evt-3", eventType: "user.message", source: "web", severity: "Info", status: "Procesado", createdAt: "2026-06-02" }
    ],
    formFields: [
      { key: "eventType", label: "Tipo de evento", type: "text", required: true },
      { key: "source", label: "Origen", type: "text" },
      { key: "severity", label: "Severidad", type: "select", options: ["Info", "Media", "Alta", "Critica"] },
      { key: "payload", label: "Payload resumido", type: "textarea" }
    ]
  },
  {
    id: "evidence",
    label: "Evidencias",
    singular: "Evidencia",
    description: "Archivos, capturas, resultados, validaciones y trazabilidad.",
    icon: FolderCheck,
    route: "/admin/evidencias",
    owner: "Investigacion",
    risk: "Medio",
    permissions: [
      { role: "admin", actions: ["view", "create", "edit", "approve", "export"] },
      { role: "operations", actions: ["view", "create", "edit"] },
      { role: "research", actions: ["view", "create", "edit", "approve", "export"] },
      { role: "auditor", actions: ["view", "export"] }
    ],
    metrics: [
      { label: "Validadas", value: "184", delta: "+21", tone: "good" },
      { label: "Pendientes", value: "17", delta: "9 sin archivo", tone: "warn" },
      { label: "Rechazadas", value: "5", delta: "-2", tone: "bad" }
    ],
    columns: [
      { key: "pilot", label: "Piloto" },
      { key: "type", label: "Tipo" },
      { key: "validator", label: "Validador", kind: "owner" },
      { key: "status", label: "Estado", kind: "status" },
      { key: "createdAt", label: "Fecha", kind: "date" }
    ],
    records: [
      { id: "evi-1", pilot: "Clinica Horizonte", type: "Reporte", validator: "Camila Prieto", status: "Validada", createdAt: "2026-06-01" },
      { id: "evi-2", pilot: "Colegio Andino", type: "Audio", validator: "Pendiente", status: "Pendiente", createdAt: "2026-05-31" },
      { id: "evi-3", pilot: "NeuroVida", type: "Encuesta", validator: "Camila Prieto", status: "Validada", createdAt: "2026-05-29" }
    ],
    formFields: [
      { key: "pilot", label: "Piloto asociado", type: "text", required: true },
      { key: "type", label: "Tipo", type: "select", options: ["Reporte", "Audio", "Encuesta", "Captura", "Log"] },
      { key: "evidenceUrl", label: "URL o referencia", type: "text" },
      { key: "validator", label: "Validador", type: "text" },
      { key: "summary", label: "Resumen", type: "textarea" }
    ]
  },
  {
    id: "learnings",
    label: "Aprendizajes",
    singular: "Aprendizaje",
    description: "Hipotesis, hallazgos, decisiones, impacto y siguiente experimento.",
    icon: BrainCircuit,
    route: "/admin/aprendizajes",
    owner: "Investigacion",
    risk: "Bajo",
    permissions: [
      { role: "admin", actions: ["view", "create", "edit", "approve", "export"] },
      { role: "operations", actions: ["view"] },
      { role: "commercial", actions: ["view"] },
      { role: "research", actions: ["view", "create", "edit", "approve", "export"] },
      { role: "auditor", actions: ["view", "export"] }
    ],
    metrics: [
      { label: "Hallazgos", value: "53", delta: "+14", tone: "good" },
      { label: "Accionables", value: "31", delta: "58%", tone: "good" },
      { label: "Sin decision", value: "8", delta: "Priorizar", tone: "warn" }
    ],
    columns: [
      { key: "title", label: "Aprendizaje" },
      { key: "source", label: "Fuente" },
      { key: "impact", label: "Impacto", kind: "status" },
      { key: "status", label: "Estado", kind: "status" },
      { key: "owner", label: "Responsable", kind: "owner" }
    ],
    records: [
      { id: "lea-1", title: "Usuarios piden resumen posterior", source: "Entrevistas", impact: "Alto", status: "Accionable", owner: "Camila Prieto" },
      { id: "lea-2", title: "Firmware debe exponer bateria", source: "Pilotos", impact: "Medio", status: "En validacion", owner: "Sofia Leon" },
      { id: "lea-3", title: "Carta necesita anexo tecnico", source: "Comercial", impact: "Medio", status: "Implementado", owner: "Mateo Ruiz" }
    ],
    formFields: [
      { key: "title", label: "Titulo", type: "text", required: true },
      { key: "source", label: "Fuente", type: "select", options: ["Entrevistas", "Pilotos", "Eventos", "Evidencias", "Comercial"] },
      { key: "impact", label: "Impacto", type: "select", options: ["Bajo", "Medio", "Alto"] },
      { key: "owner", label: "Responsable", type: "text" },
      { key: "decision", label: "Decision o siguiente experimento", type: "textarea" }
    ]
  }
];

export const approvalQueue = [
  { id: "ap-1", title: "Carta de intencion Colegio Andino", module: "Cartas", due: "2026-06-08", risk: "Alto" },
  { id: "ap-2", title: "Cambio de firmware esp32_02", module: "Dispositivos", due: "2026-06-06", risk: "Medio" },
  { id: "ap-3", title: "Cierre de evidencia NeuroVida", module: "Evidencias", due: "2026-06-05", risk: "Bajo" }
];

export const operatingFlow = [
  { label: "Discovery", icon: CalendarClock, value: "19 entrevistas" },
  { label: "Intencion", icon: FileText, value: "5 en aprobacion" },
  { label: "Piloto", icon: Rocket, value: "11 activos" },
  { label: "Evidencia", icon: FileCheck2, value: "184 validadas" },
  { label: "Aprendizaje", icon: BrainCircuit, value: "31 accionables" }
];

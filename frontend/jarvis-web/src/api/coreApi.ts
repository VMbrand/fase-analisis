import type { AdminModuleId, AdminRecord } from "../admin/types";

const CORE_API_BASE_URL = import.meta.env.VITE_CORE_API_URL || "http://localhost:8090";

const listEndpoints: Partial<Record<AdminModuleId, string>> = {
  clients: "/api/v1/potential-customers",
  interviews: "/api/v1/interviews",
  intentLetters: "/api/v1/letters-of-intent",
  pilots: "/api/v1/pilots",
  devices: "/api/v1/devices",
  events: "/api/v1/events/latest?limit=50",
  evidence: "/api/v1/validation-evidence",
  learnings: "/api/v1/knowledge/lessons"
};

const createEndpoints: Partial<Record<AdminModuleId, string>> = {
  clients: "/api/v1/potential-customers",
  interviews: "/api/v1/interviews",
  intentLetters: "/api/v1/letters-of-intent",
  pilots: "/api/v1/pilots",
  devices: "/api/v1/devices",
  events: "/api/v1/events",
  evidence: "/api/v1/validation-evidence",
  learnings: "/api/v1/knowledge/insights"
};

export async function fetchAdminRecords(moduleId: AdminModuleId): Promise<AdminRecord[] | null> {
  const endpoint = listEndpoints[moduleId];
  if (!endpoint) {
    return null;
  }

  const response = await fetch(`${CORE_API_BASE_URL}${endpoint}`);
  if (!response.ok) {
    throw new Error(`API ${response.status}: ${response.statusText}`);
  }

  const data = (await response.json()) as unknown[];
  return data.map((item, index) => mapRecord(moduleId, item, index));
}

export async function createAdminRecord(moduleId: AdminModuleId, values: Record<string, string>) {
  const endpoint = createEndpoints[moduleId];
  if (!endpoint) {
    throw new Error("Modulo sin endpoint de creacion");
  }

  const response = await fetch(`${CORE_API_BASE_URL}${endpoint}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Accept: "application/json"
    },
    body: JSON.stringify(toApiPayload(moduleId, values))
  });

  if (!response.ok) {
    throw new Error(`API ${response.status}: ${response.statusText}`);
  }

  return response.json();
}

function mapRecord(moduleId: AdminModuleId, item: unknown, index: number): AdminRecord {
  const record = item as Record<string, unknown>;
  if (moduleId === "clients") {
    return {
      id: String(record.id ?? `client-${index}`),
      name: text(record.name),
      segment: text(record.segment, "Sin segmento"),
      owner: text(record.contactName, "Comercial"),
      status: text(record.status, "Discovery"),
      lastContact: date(record.createdAt)
    };
  }

  if (moduleId === "devices") {
    return {
      id: String(record.id ?? record.deviceId ?? `device-${index}`),
      deviceId: text(record.deviceId),
      client: text(record.location, "Sin asignar"),
      firmware: text(record.firmwareVersion, "N/D"),
      status: text(record.status, "Offline"),
      lastSeen: date(record.lastSeenAt ?? record.createdAt)
    };
  }

  if (moduleId === "interviews") {
    return {
      id: String(record.id ?? `interview-${index}`),
      client: idText(record.customerId, "Cliente N/D"),
      type: text(record.segment, "Discovery"),
      date: date(record.interviewDate ?? record.createdAt),
      status: "Completada",
      owner: text(record.interviewer, "Comercial")
    };
  }

  if (moduleId === "intentLetters") {
    return {
      id: String(record.id ?? `letter-${index}`),
      client: idText(record.customerId, "Cliente N/D"),
      version: "v1",
      expiresAt: "N/D",
      status: text(record.status, "Borrador"),
      owner: "Comercial"
    };
  }

  if (moduleId === "pilots") {
    return {
      id: String(record.id ?? `pilot-${index}`),
      client: idText(record.customerId, "Cliente N/D"),
      phase: text(record.name, "Piloto"),
      score: 0,
      status: text(record.status, "Activo"),
      owner: "Operaciones"
    };
  }

  if (moduleId === "events") {
    return {
      id: String(record.id ?? `event-${index}`),
      eventType: text(record.eventType),
      source: text(record.deviceId ?? record.source),
      severity: text(record.category, "Info"),
      status: "Procesado",
      createdAt: date(record.occurredAt ?? record.createdAt)
    };
  }

  if (moduleId === "evidence") {
    return {
      id: String(record.id ?? `evidence-${index}`),
      pilot: idText(record.pilotId ?? record.customerId, "Sin asociar"),
      type: text(record.evidenceType, "Evidencia"),
      validator: "Pendiente",
      status: "Pendiente",
      createdAt: date(record.createdAt)
    };
  }

  if (moduleId === "learnings") {
    return {
      id: String(record.id ?? `learning-${index}`),
      title: text(record.title),
      source: text(record.source ?? record.category, "Aprendizaje"),
      impact: text(record.category, "Medio"),
      status: "En validacion",
      owner: "Investigacion"
    };
  }

  return { id: `record-${index}` };
}

function toApiPayload(moduleId: AdminModuleId, values: Record<string, string>) {
  if (moduleId === "clients") {
    return {
      name: values.name,
      contactName: values.contact,
      email: values.email,
      segment: values.segment,
      city: values.city
    };
  }

  if (moduleId === "interviews") {
    return {
      customerId: numberOrDefault(values.customerId || values.client, 1),
      segment: values.type || "Discovery",
      interviewer: values.owner,
      interviewDate: values.date,
      problemSummary: values.notes || "Entrevista registrada desde dashboard",
      notes: values.notes
    };
  }

  if (moduleId === "intentLetters") {
    return {
      customerId: numberOrDefault(values.customerId || values.client, 1),
      title: values.client ? `Carta de intencion - ${values.client}` : "Carta de intencion",
      scopeSummary: values.summary,
      evidenceUri: values.evidenceUrl,
      status: values.status || "DRAFT"
    };
  }

  if (moduleId === "pilots") {
    return {
      customerId: numberOrDefault(values.customerId || values.client, 1),
      name: values.client || "Piloto comercial",
      vertical: values.vertical || "BUSINESS",
      objective: values.objective,
      successCriteria: values.successMetric,
      startDate: values.startDate,
      status: "PLANNED"
    };
  }

  if (moduleId === "devices") {
    return {
      deviceId: values.deviceId,
      name: values.deviceId || "Maximo Node",
      deviceType: "MAXIMO_NODE",
      location: values.location || values.client,
      firmwareVersion: values.firmware
    };
  }

  if (moduleId === "events") {
    return {
      deviceId: values.source || "dashboard",
      eventType: values.eventType,
      value: null,
      payload: { summary: values.payload },
      source: "DASHBOARD",
      category: values.severity || "SYSTEM"
    };
  }

  if (moduleId === "evidence") {
    return {
      customerId: null,
      pilotId: numberOrNull(values.pilot),
      evidenceType: values.type || "DOCUMENT",
      title: values.summary || "Evidencia de validacion",
      uri: values.evidenceUrl,
      notes: values.summary
    };
  }

  if (moduleId === "learnings") {
    return {
      title: values.title,
      summary: values.decision || "Aprendizaje registrado desde dashboard",
      impact: values.impact || "MEDIUM"
    };
  }

  return values;
}

function text(value: unknown, fallback = "N/D") {
  return typeof value === "string" && value.trim().length > 0 ? value : fallback;
}

function idText(value: unknown, fallback: string) {
  return typeof value === "number" || typeof value === "string" ? `ID ${value}` : fallback;
}

function date(value: unknown) {
  if (typeof value !== "string" || value.length === 0) {
    return "N/D";
  }
  return value.slice(0, 10);
}

function numberOrDefault(value: string | undefined, fallback: number) {
  const parsed = Number(value);
  return Number.isFinite(parsed) && parsed > 0 ? parsed : fallback;
}

function numberOrNull(value: string | undefined) {
  const parsed = Number(value);
  return Number.isFinite(parsed) && parsed > 0 ? parsed : null;
}

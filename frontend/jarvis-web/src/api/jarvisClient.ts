import type {
  AiChatResponse,
  ContextResponse,
  DeviceResponse,
  Esp32Status,
  GatewayHealth,
  LearningResponse,
  MaximoNodeEvent,
  MemoryResponse,
  ProviderStatus,
  ConversationApiResponse,
  SendConversationMessageApiResponse,
  ToolCallResponse,
  ToolsResponse
} from "../types/jarvis";

function defaultGatewayUrl() {
  if (typeof window === "undefined") {
    return "http://localhost:8087";
  }

  const protocol = window.location.protocol || "http:";
  const host = window.location.hostname || "localhost";
  return `${protocol}//${host}:8087`;
}

export const gatewayBaseUrl =
  import.meta.env.VITE_JARVIS_GATEWAY_URL?.replace(/\/$/, "") || defaultGatewayUrl();

const developmentUserId = import.meta.env.VITE_DEV_USER_ID || "1";

class JarvisApiError extends Error {
  status?: number;

  constructor(message: string, status?: number) {
    super(message);
    this.name = "JarvisApiError";
    this.status = status;
  }
}

async function requestJson<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers: Record<string, string> = {};

  if (options.headers instanceof Headers) {
    options.headers.forEach((value, key) => {
      headers[key] = value;
    });
  } else if (Array.isArray(options.headers)) {
    for (const [key, value] of options.headers) {
      headers[key] = value;
    }
  } else if (options.headers) {
    Object.assign(headers, options.headers);
  }

  if (options.body && !headers["Content-Type"] && !headers["content-type"]) {
    headers["Content-Type"] = "application/json";
  }
  if (!headers["X-User-Id"] && !headers["x-user-id"]) {
    headers["X-User-Id"] = developmentUserId;
  }

  const response = await fetch(`${gatewayBaseUrl}${path}`, {
    ...options,
    headers
  });

  if (!response.ok) {
    let detail = "";
    try {
      const body = await response.json();
      detail = body?.message || body?.error || JSON.stringify(body);
    } catch {
      detail = await response.text();
    }

    throw new JarvisApiError(
      detail || `Request failed with status ${response.status}`,
      response.status
    );
  }

  return response.json() as Promise<T>;
}

export async function createConversation(title?: string): Promise<ConversationApiResponse> {
  return requestJson<ConversationApiResponse>("/api/v1/conversations", {
    method: "POST",
    body: JSON.stringify({ title })
  });
}

export async function listConversations(): Promise<ConversationApiResponse[]> {
  return requestJson<ConversationApiResponse[]>("/api/v1/conversations");
}

export async function getConversation(conversationId: string): Promise<ConversationApiResponse> {
  return requestJson<ConversationApiResponse>(`/api/v1/conversations/${conversationId}`);
}

export async function updateConversationTitle(
  conversationId: string,
  title: string
): Promise<ConversationApiResponse> {
  return requestJson<ConversationApiResponse>(`/api/v1/conversations/${conversationId}`, {
    method: "PATCH",
    body: JSON.stringify({ title })
  });
}

export async function archiveConversation(conversationId: string): Promise<void> {
  const response = await fetch(`${gatewayBaseUrl}/api/v1/conversations/${conversationId}`, {
    method: "DELETE",
    headers: {
      "X-User-Id": developmentUserId
    }
  });
  if (!response.ok) {
    throw new JarvisApiError(`Request failed with status ${response.status}`, response.status);
  }
}

export async function sendConversationMessage(input: {
  content: string;
  conversationId: string;
  deviceId?: string;
  idempotencyKey: string;
}): Promise<SendConversationMessageApiResponse> {
  return requestJson<SendConversationMessageApiResponse>(
    `/api/v1/conversations/${input.conversationId}/messages`,
    {
      method: "POST",
      body: JSON.stringify({
        content: input.content,
        deviceId: input.deviceId,
        idempotencyKey: input.idempotencyKey
      })
    }
  );
}

export async function getHealth(): Promise<GatewayHealth> {
  return requestJson<GatewayHealth>("/actuator/health");
}

export async function getProviderStatus(): Promise<ProviderStatus> {
  return requestJson<ProviderStatus>("/api/v1/ai/providers/status");
}

export async function sendChatMessage(input: {
  message: string;
  sessionId: string;
  metadata?: Record<string, unknown>;
}): Promise<{ data: AiChatResponse; latencyMs: number }> {
  const startedAt = performance.now();
  const data = await requestJson<AiChatResponse>("/api/v1/ai/chat", {
    method: "POST",
    body: JSON.stringify({
      message: input.message,
      sessionId: input.sessionId,
      userId: 1,
      role: "OPERATOR",
      inputType: "text",
      metadata: {
        source: "jarvis-web",
        client: "browser",
        ...input.metadata
      }
    })
  });

  return {
    data,
    latencyMs: Math.round(performance.now() - startedAt)
  };
}

export async function getTools(): Promise<ToolsResponse> {
  return requestJson<ToolsResponse>("/api/v1/ai/tools/available");
}

export async function callTool(name: string, argumentsValue: Record<string, unknown> = {}) {
  return requestJson<ToolCallResponse>("/api/v1/ai/tools/call", {
    method: "POST",
    body: JSON.stringify({
      name,
      arguments: argumentsValue,
      role: "OPERATOR",
      confirmed: false
    })
  });
}

export async function getContext(): Promise<ContextResponse> {
  return requestJson<ContextResponse>("/api/v1/ai/context");
}

export async function getMemory(sessionId: string): Promise<MemoryResponse> {
  return requestJson<MemoryResponse>("/api/v1/ai/memory/query", {
    method: "POST",
    body: JSON.stringify({
      memoryType: "STM",
      query: sessionId,
      limit: 10
    })
  });
}

export async function getEsp32Status(): Promise<Esp32Status> {
  return requestJson<Esp32Status>("/api/v1/bridge/esp32/status");
}

export async function simulateEsp32Event(): Promise<Esp32Status> {
  return requestJson<Esp32Status>("/api/v1/bridge/esp32/simulate", {
    method: "POST",
    body: JSON.stringify({
      deviceId: "esp32_01",
      eventType: "simulated.user_presence",
      firmwareVersion: "simulated",
      schemaVersion: "1.0",
      message: "Evento simulado desde la plataforma web",
      rssi: -55,
      freeHeap: 220000,
      audioCapable: true
    })
  });
}

export async function getLearningSuggestions(): Promise<LearningResponse> {
  return requestJson<LearningResponse>("/api/v1/learning/suggestions");
}

export async function getDevices(): Promise<DeviceResponse> {
  return requestJson<DeviceResponse>("/api/v1/ai/devices");
}

function normalizeEventRecord(record: Record<string, unknown>, index: number): MaximoNodeEvent {
  const eventId = typeof record.eventId === "string" ? record.eventId : `event-${index}`;
  const deviceId = typeof record.deviceId === "string" ? record.deviceId : "esp32_01";
  const eventType = typeof record.eventType === "string" ? record.eventType : "unknown";
  const createdAt =
    typeof record.createdAt === "string"
      ? record.createdAt
      : typeof record.processedAt === "string"
        ? record.processedAt
        : "";

  return {
    id: eventId,
    deviceId,
    eventType,
    createdAt,
    status: createdAt ? "Procesado" : "Pendiente"
  };
}

export async function getMaximoNodeEvents(deviceId = "esp32_01", limit = 8): Promise<MaximoNodeEvent[]> {
  const response = await requestJson<ToolCallResponse>("/api/v1/ai/tools/call", {
    method: "POST",
    body: JSON.stringify({
      name: "get_last_events",
      arguments: {
        deviceId,
        limit
      },
      role: "OPERATOR",
      confirmed: false
    })
  });

  const data = response.data || {};
  const events = Array.isArray(data.events) ? data.events : [];

  return events
    .filter((event): event is Record<string, unknown> => event !== null && typeof event === "object")
    .map(normalizeEventRecord);
}

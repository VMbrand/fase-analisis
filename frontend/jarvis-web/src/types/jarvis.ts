export type ProviderName = "openai" | "ollama" | "mock" | "gemini" | "unknown";

export interface ChatMessage {
  id: string;
  role: "user" | "assistant" | "system";
  content: string;
  createdAt: string;
  provider?: string | null;
  model?: string | null;
  latencyMs?: number | null;
  reasoning?: string | null;
  actionsTaken?: ToolExecutionResult[];
  automationsCreated?: AutomationIntent[];
  suggestions?: string[];
  attemptedProviders?: string[];
  contextLoaded?: Record<string, unknown> | null;
  memoryUpdated?: boolean;
  error?: string;
}

export interface ChatSession {
  id: string;
  title: string;
  createdAt: string;
  updatedAt: string;
  messages: ChatMessage[];
}

export interface ConversationApiMessage {
  id: string;
  conversationId: string;
  role: "USER" | "ASSISTANT";
  content: string;
  status: "PERSISTED" | "COMPLETED" | "ERROR";
  provider?: string | null;
  model?: string | null;
  latencyMs?: number | null;
  errorCode?: string | null;
  createdAt: string;
}

export interface ConversationApiResponse {
  id: string;
  title: string;
  status: "ACTIVE" | "ARCHIVED";
  createdAt: string;
  updatedAt: string;
  archivedAt?: string | null;
  messages: ConversationApiMessage[];
}

export interface SendConversationMessageApiResponse {
  userMessage: ConversationApiMessage;
  assistantMessage?: ConversationApiMessage | null;
  traceId: string;
  replayed: boolean;
}

export interface AiChatResponse {
  response?: string;
  provider?: string | null;
  model?: string | null;
  actionsTaken?: ToolExecutionResult[];
  automationsCreated?: AutomationIntent[];
  contextLoaded?: Record<string, unknown>;
  memoryUpdated?: boolean;
  suggestions?: string[];
  attemptedProviders?: string[];
}

export interface ToolExecutionResult {
  tool?: string;
  status?: string;
  message?: string;
  data?: Record<string, unknown>;
  timestamp?: string;
}

export interface AutomationIntent {
  name?: string;
  condition?: unknown;
  action?: unknown;
  dryRun?: boolean;
  status?: string;
  explanation?: string;
}

export interface ProviderStatus {
  selectedProvider?: string;
  selectedType?: string;
  selectedModel?: string;
  defaultProvider?: string;
  providers?: Record<string, ProviderDescriptor>;
  gemini?: ProviderDescriptor;
}

export interface ProviderDescriptor {
  configured?: boolean;
  available?: boolean;
  type?: string;
  status?: string;
  model?: string;
  baseUrl?: string;
  message?: string;
  modelAvailable?: boolean;
}

export interface GatewayHealth {
  status?: string;
}

export interface ToolDefinition {
  name: string;
  description?: string;
  parameters?: Record<string, string>;
  permissions?: string[];
  dangerous?: boolean;
  requiresConfirmation?: boolean;
}

export interface ToolsResponse {
  tools?: ToolDefinition[];
  total?: number;
}

export interface ContextResponse {
  loadedAt?: string;
  documents?: string[];
  summary?: string;
}

export interface MemoryResponse {
  memoryType?: string;
  query?: string;
  results?: Array<Record<string, unknown>>;
  count?: number;
}

export interface Esp32Status {
  bridge?: string;
  apiKeyConfigured?: boolean;
  deviceId?: string;
  connected?: boolean;
  status?: string;
  heartbeatAgeMs?: number;
  lastSeenAgeMs?: number;
  staleAfterMs?: number;
  contract?: {
    safeMode?: boolean;
    transport?: string;
    schemaVersion?: string;
  };
  state?: {
    message?: string;
    deviceId?: string;
    firmwareVersion?: string;
    schemaVersion?: string;
    status?: string;
    transport?: string;
    lastSeen?: string;
    lastHeartbeat?: string;
    lastEventAt?: string | null;
    lastEventType?: string;
    lastMessage?: string;
    lastTranscript?: string;
    lastAiResponse?: string;
    lastError?: string;
    mode?: string;
    traceId?: string;
    sttProvider?: string;
    rssi?: number;
    freeHeap?: number;
    audioCapable?: boolean;
    lastAudioSummary?: Record<string, unknown>;
    metadata?: Record<string, unknown>;
  };
}

export interface LearningResponse {
  mode?: string;
  state?: string;
  generatedAt?: string;
  feedbackCount?: number;
  patterns?: Array<Record<string, unknown>>;
  suggestions?: Array<Record<string, unknown>>;
}

export interface DeviceResponse {
  mode?: string;
  count?: number;
  devices?: Array<Record<string, unknown>>;
  error?: string;
}

export interface ToolCallResponse extends ToolExecutionResult {}

export interface MaximoNodeEvent {
  id: string;
  deviceId: string;
  eventType: string;
  createdAt: string;
  status: "Procesado" | "Pendiente" | "Error";
}

export interface SystemSnapshot {
  gatewayHealth: GatewayHealth | null;
  providerStatus: ProviderStatus | null;
  tools: ToolDefinition[];
  context: ContextResponse | null;
  memory: MemoryResponse | null;
  esp32: Esp32Status | null;
  learning: LearningResponse | null;
  devices: DeviceResponse | null;
  recentEvents: ToolCallResponse | null;
}

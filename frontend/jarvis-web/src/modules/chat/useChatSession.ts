import { useEffect, useMemo, useState } from "react";
import {
  archiveConversation,
  createConversation,
  getConversation,
  listConversations,
  sendChatMessage,
  sendConversationMessage
} from "../../api/jarvisClient";
import { initialChatMessages } from "../../shared/services/platformSeed";
import type { MaximoEvent, MaximoNode } from "../../shared/types/platform";
import type {
  ChatMessage,
  ChatSession,
  ConversationApiMessage,
  ConversationApiResponse
} from "../../types/jarvis";

const STORAGE_KEY = "cognitaria.clientChat.v2";
const MAX_SESSIONS = 30;
const MAX_MESSAGES_PER_SESSION = 80;

interface StoredChatState {
  activeSessionId: string;
  sessions: ChatSession[];
}

interface UseChatSessionOptions {
  events?: MaximoEvent[];
  node: MaximoNode;
}

function nowIso() {
  return new Date().toISOString();
}

function createId(prefix: string) {
  if (typeof crypto !== "undefined" && "randomUUID" in crypto) {
    return `${prefix}-${crypto.randomUUID()}`;
  }
  return `${prefix}-${Date.now()}-${Math.random().toString(16).slice(2)}`;
}

function titleFromMessage(message: string) {
  const words = message.trim().split(/\s+/).slice(0, 7).join(" ");
  return words.length > 60 ? `${words.slice(0, 57)}...` : words || "Nueva conversacion";
}

function mapApiMessage(message: ConversationApiMessage): ChatMessage {
  return {
    id: message.id,
    role: message.role === "USER" ? "user" : "assistant",
    content: message.content,
    createdAt: message.createdAt,
    provider: message.provider,
    model: message.model,
    latencyMs: message.latencyMs,
    error: message.errorCode || undefined
  };
}

function mapApiConversation(conversation: ConversationApiResponse): ChatSession {
  return {
    id: conversation.id,
    title: conversation.title,
    createdAt: conversation.createdAt,
    updatedAt: conversation.updatedAt,
    messages: conversation.messages.map(mapApiMessage)
  };
}

function mapSeedMessages(): ChatMessage[] {
  return initialChatMessages.map((message) => ({
    id: message.id,
    role: message.author === "client" ? "user" : "assistant",
    content: message.text,
    createdAt: `2026-06-04T${message.time}:00-05:00`
  }));
}

function createLocalSession(title = "Nueva conversacion", includeSeed = false): ChatSession {
  const createdAt = nowIso();
  return {
    id: createId("local-session"),
    title,
    createdAt,
    updatedAt: createdAt,
    messages: includeSeed
      ? mapSeedMessages()
      : [{
          id: createId("assistant"),
          role: "assistant",
          content: "Hola. Soy Maximo. Puedo revisar el nodo, explicar alertas y ayudarte con acciones seguras.",
          createdAt
        }]
  };
}

function loadStoredState(): StoredChatState {
  if (typeof window !== "undefined") {
    try {
      const raw = window.localStorage.getItem(STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw) as StoredChatState;
        if (Array.isArray(parsed.sessions) && parsed.sessions.length > 0) {
          return parsed;
        }
      }
    } catch {
      window.localStorage.removeItem(STORAGE_KEY);
    }
  }

  const session = createLocalSession("Diagnostico inicial", true);
  return { activeSessionId: session.id, sessions: [session] };
}

function compactSessions(sessions: ChatSession[]) {
  return sessions
    .map((session) => ({ ...session, messages: session.messages.slice(-MAX_MESSAGES_PER_SESSION) }))
    .sort((left, right) => Date.parse(right.updatedAt) - Date.parse(left.updatedAt))
    .slice(0, MAX_SESSIONS);
}

function buildFallbackReply(message: string, node: MaximoNode, events: MaximoEvent[] = []) {
  const lower = message.toLowerCase();
  if (lower.includes("alerta") || lower.includes("alarma")) {
    const alert = events.find((event) => event.status === "open" || event.severity !== "info");
    if (alert) {
      return `La senal mas relevante es ${alert.type} a las ${alert.time}. ${node.name} figura ${node.status}, con WiFi ${node.wifiSignal}. Revisa energia y conectividad antes de escalar a soporte.`;
    }
  }
  if (lower.includes("estado") || lower.includes("nodo") || lower.includes("dispositivo")) {
    return `${node.name} esta ${node.status}. Version ${node.firmware}, WiFi ${node.wifiSignal} y ultima conexion ${node.lastConnection}.`;
  }
  if (lower.includes("evento") || lower.includes("historial")) {
    const summary = events.slice(0, 3).map((event) => `${event.type} ${event.time}`).join(", ");
    return summary
      ? `Eventos recientes disponibles localmente: ${summary}.`
      : "No tengo eventos recientes cargados para este nodo.";
  }
  return "El servicio del agente no esta disponible. Tu conversacion se conserva en este navegador y puedes reintentar cuando el backend vuelva.";
}

export function useChatSession({ events = [], node }: UseChatSessionOptions) {
  const [storedState] = useState(loadStoredState);
  const [sessions, setSessions] = useState<ChatSession[]>(storedState.sessions);
  const [activeSessionId, setActiveSessionId] = useState(storedState.activeSessionId);
  const [isSending, setIsSending] = useState(false);
  const [isLoading, setIsLoading] = useState(true);
  const [backendAvailable, setBackendAvailable] = useState(false);

  const activeSession = useMemo(
    () => sessions.find((session) => session.id === activeSessionId) || sessions[0],
    [activeSessionId, sessions]
  );

  useEffect(() => {
    let cancelled = false;

    async function loadBackendHistory() {
      try {
        let summaries = await listConversations();
        if (summaries.length === 0) {
          summaries = [await createConversation()];
        }

        const preferredId = summaries.some((item) => item.id === activeSessionId)
          ? activeSessionId
          : summaries[0].id;
        const detail = await getConversation(preferredId);
        if (cancelled) return;

        setSessions(summaries.map((item) => (
          item.id === detail.id ? mapApiConversation(detail) : mapApiConversation(item)
        )));
        setActiveSessionId(detail.id);
        setBackendAvailable(true);
      } catch {
        if (!cancelled) setBackendAvailable(false);
      } finally {
        if (!cancelled) setIsLoading(false);
      }
    }

    void loadBackendHistory();
    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    if (!activeSession) return;
    window.localStorage.setItem(
      STORAGE_KEY,
      JSON.stringify({ activeSessionId: activeSession.id, sessions: compactSessions(sessions) })
    );
  }, [activeSession, sessions]);

  function updateSession(sessionId: string, updater: (session: ChatSession) => ChatSession) {
    setSessions((current) => compactSessions(
      current.map((session) => (session.id === sessionId ? updater(session) : session))
    ));
  }

  async function startNewSession() {
    try {
      const conversation = await createConversation();
      const session = mapApiConversation(conversation);
      setSessions((current) => compactSessions([session, ...current]));
      setActiveSessionId(session.id);
      setBackendAvailable(true);
    } catch {
      const session = createLocalSession();
      setSessions((current) => compactSessions([session, ...current]));
      setActiveSessionId(session.id);
    }
  }

  async function selectSession(sessionId: string) {
    setActiveSessionId(sessionId);
    if (!backendAvailable || sessionId.startsWith("local-session")) return;

    try {
      const detail = mapApiConversation(await getConversation(sessionId));
      updateSession(sessionId, () => detail);
    } catch {
      setBackendAvailable(false);
    }
  }

  async function deleteSession(sessionId: string) {
    if (backendAvailable && !sessionId.startsWith("local-session")) {
      try {
        await archiveConversation(sessionId);
      } catch {
        setBackendAvailable(false);
      }
    }

    setSessions((current) => {
      const remaining = current.filter((session) => session.id !== sessionId);
      if (remaining.length > 0) {
        if (sessionId === activeSessionId) setActiveSessionId(remaining[0].id);
        return remaining;
      }

      const session = createLocalSession();
      setActiveSessionId(session.id);
      return [session];
    });
  }

  async function sendMessage(text: string) {
    const value = text.trim();
    const session = activeSession;
    if (!value || !session || isSending) return;

    const optimisticId = createId("optimistic-user");
    const createdAt = nowIso();
    const optimisticMessage: ChatMessage = {
      id: optimisticId,
      role: "user",
      content: value,
      createdAt
    };

    updateSession(session.id, (current) => ({
      ...current,
      title: current.title === "Nueva conversacion" ? titleFromMessage(value) : current.title,
      updatedAt: createdAt,
      messages: [...current.messages, optimisticMessage]
    }));
    setIsSending(true);

    try {
      if (backendAvailable && !session.id.startsWith("local-session")) {
        const response = await sendConversationMessage({
          content: value,
          conversationId: session.id,
          deviceId: node.id,
          idempotencyKey: createId("web")
        });

        const persistedUser = mapApiMessage(response.userMessage);
        const persistedAssistant = response.assistantMessage
          ? mapApiMessage(response.assistantMessage)
          : null;
        updateSession(session.id, (current) => ({
          ...current,
          updatedAt: persistedAssistant?.createdAt || persistedUser.createdAt,
          messages: current.messages
            .filter((message) => message.id !== optimisticId)
            .concat(persistedAssistant ? [persistedUser, persistedAssistant] : [persistedUser])
        }));
        return;
      }

      const { data, latencyMs } = await sendChatMessage({
        message: value,
        sessionId: session.id,
        metadata: { deviceId: node.id, recentEvents: events.slice(0, 5) }
      });
      const assistant: ChatMessage = {
        id: createId("assistant"),
        role: "assistant",
        content: data.response || "El agente no devolvio contenido.",
        createdAt: nowIso(),
        provider: data.provider,
        model: data.model,
        latencyMs
      };
      updateSession(session.id, (current) => ({
        ...current,
        updatedAt: assistant.createdAt,
        messages: [...current.messages, assistant]
      }));
    } catch (error) {
      setBackendAvailable(false);
      const assistant: ChatMessage = {
        id: createId("assistant"),
        role: "assistant",
        content: buildFallbackReply(value, node, events),
        createdAt: nowIso(),
        provider: "local-fallback",
        error: error instanceof Error ? error.message : "Backend no disponible"
      };
      updateSession(session.id, (current) => ({
        ...current,
        updatedAt: assistant.createdAt,
        messages: [...current.messages, assistant]
      }));
    } finally {
      setIsSending(false);
    }
  }

  return {
    activeSession,
    activeSessionId,
    backendAvailable,
    deleteSession,
    isLoading,
    isSending,
    messages: activeSession?.messages || [],
    selectSession,
    sendMessage,
    sessions,
    startNewSession
  };
}

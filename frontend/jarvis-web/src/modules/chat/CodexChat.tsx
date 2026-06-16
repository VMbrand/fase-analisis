import {
  Activity,
  Bot,
  Cpu,
  MessageSquareText,
  PanelLeftClose,
  Plus,
  Search,
  SendHorizontal,
  Sparkles,
  Trash2,
  UserRound
} from "lucide-react";
import { FormEvent, useEffect, useMemo, useRef, useState } from "react";
import { AppButton } from "../../shared/components/AppButton";
import { StatusBadge } from "../../shared/components/StatusBadge";
import type { MaximoEvent, MaximoNode } from "../../shared/types/platform";
import type { ChatMessage } from "../../types/jarvis";
import { useChatSession } from "./useChatSession";

interface CodexChatProps {
  compact?: boolean;
  events?: MaximoEvent[];
  node: MaximoNode;
}

const quickActions = [
  "Revisar estado del nodo",
  "Explicar ultima alerta",
  "Mostrar eventos recientes",
  "Que debo hacer ahora?"
];

function formatMessageTime(value: string) {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;

  return date.toLocaleTimeString("es-CO", {
    hour: "2-digit",
    minute: "2-digit"
  });
}

function formatSessionDate(value: string) {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "";

  return date.toLocaleDateString("es-CO", {
    day: "2-digit",
    month: "short"
  });
}

function getMessagePreview(messages: ChatMessage[]) {
  const last = [...messages].reverse().find((message) => message.role !== "system");
  return last?.content || "Conversacion nueva";
}

export function CodexChat({ compact, events = [], node }: CodexChatProps) {
  const [input, setInput] = useState("");
  const [search, setSearch] = useState("");
  const [historyOpen, setHistoryOpen] = useState(true);
  const threadEndRef = useRef<HTMLDivElement | null>(null);
  const {
    activeSession,
    activeSessionId,
    backendAvailable,
    deleteSession,
    isLoading,
    isSending,
    messages,
    selectSession,
    sendMessage,
    sessions,
    startNewSession
  } = useChatSession({ events, node });

  const filteredSessions = useMemo(() => {
    const value = search.trim().toLowerCase();
    if (!value) return sessions;

    return sessions.filter((session) => {
      const haystack = `${session.title} ${session.messages.map((message) => message.content).join(" ")}`.toLowerCase();
      return haystack.includes(value);
    });
  }, [search, sessions]);

  useEffect(() => {
    threadEndRef.current?.scrollIntoView({ block: "end" });
  }, [messages.length, isSending]);

  function submitMessage(event?: FormEvent<HTMLFormElement>) {
    event?.preventDefault();
    const value = input.trim();
    if (!value) return;

    void sendMessage(value);
    setInput("");
  }

  function sendQuickAction(action: string) {
    setInput("");
    void sendMessage(action);
  }

  if (compact) {
    return (
      <section className="codex-chat compact">
        <ChatContextBar node={node} />
        <div className="chat-thread">
          {messages.slice(-4).map((message) => (
            <MessageBlock key={message.id} message={message} />
          ))}
          <div ref={threadEndRef} />
        </div>
      </section>
    );
  }

  return (
    <section className={historyOpen ? "codex-chat-shell" : "codex-chat-shell history-collapsed"}>
      <aside className="chat-history-panel" aria-label="Historial de conversaciones">
        <div className="chat-history-panel__top">
          <AppButton icon={<Plus size={16} />} onClick={startNewSession} variant="primary">
            Nuevo chat
          </AppButton>
          <AppButton label="Ocultar historial" icon={<PanelLeftClose size={17} />} onClick={() => setHistoryOpen(false)} variant="icon">
            Ocultar
          </AppButton>
        </div>

        <label className="chat-search">
          <Search size={15} />
          <input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Buscar historial" />
        </label>

        <div className="chat-session-list">
          {filteredSessions.map((session) => (
            <button
              className={session.id === activeSessionId ? "chat-session-item active" : "chat-session-item"}
              key={session.id}
              onClick={() => selectSession(session.id)}
              type="button"
            >
              <MessageSquareText size={16} />
              <span>
                <strong>{session.title}</strong>
                <small>{getMessagePreview(session.messages)}</small>
              </span>
              <em>{formatSessionDate(session.updatedAt)}</em>
            </button>
          ))}
        </div>
      </aside>

      <div className="chat-main-panel">
        <ChatContextBar node={node} />

        <div className="chat-thread chat-thread--full">
          {messages.map((message) => (
            <MessageBlock key={message.id} message={message} />
          ))}

          {isSending && (
            <article className="chat-block chat-block--assistant pending">
              <div className="chat-avatar">
                <Bot size={18} />
              </div>
              <div>
                <div className="chat-block__meta">
                  <span>Maximo</span>
                  <small>pensando</small>
                </div>
                <p>Estoy revisando el contexto del nodo y preparando la respuesta.</p>
              </div>
            </article>
          )}
          <div ref={threadEndRef} />
        </div>

        <div className="quick-actions">
          {quickActions.map((action) => (
            <button disabled={isSending} key={action} onClick={() => sendQuickAction(action)} type="button">
              <Sparkles size={14} />
              {action}
            </button>
          ))}
        </div>

        <form className="codex-composer" onSubmit={submitMessage}>
          <textarea
            aria-label="Mensaje para Maximo"
            disabled={isSending}
            onChange={(event) => setInput(event.target.value)}
            onKeyDown={(event) => {
              if (event.key === "Enter" && !event.shiftKey) {
                event.preventDefault();
                submitMessage();
              }
            }}
            placeholder="Escribele a Maximo sobre alertas, eventos o el estado del dispositivo..."
            rows={1}
            value={input}
          />
          <AppButton disabled={!input.trim() || isSending} icon={<SendHorizontal size={16} />} type="submit" variant="primary">
            Enviar
          </AppButton>
        </form>
      </div>

      <aside className="chat-context-rail" aria-label="Contexto del agente">
        {!historyOpen && (
          <AppButton icon={<MessageSquareText size={16} />} onClick={() => setHistoryOpen(true)} variant="secondary">
            Historial
          </AppButton>
        )}

        <section>
          <span>Historial</span>
          <strong>{isLoading ? "Sincronizando" : backendAvailable ? "Guardado en Cognitaria" : "Modo local"}</strong>
          <small>{backendAvailable ? "Disponible despues de recargar" : "Se sincronizara cuando vuelva el backend"}</small>
        </section>

        <section>
          <span>Sesion activa</span>
          <strong>{activeSession?.title || "Chat"}</strong>
          <small>{messages.length} mensajes guardados</small>
        </section>

        <section>
          <span>Nodo en contexto</span>
          <strong>{node.name}</strong>
          <small>{node.customer} / {node.environment}</small>
        </section>

        <section>
          <span>Eventos recientes</span>
          <div className="chat-event-list">
            {events.slice(0, 4).map((event) => (
              <article key={event.id}>
                <Activity size={14} />
                <div>
                  <strong>{event.type}</strong>
                  <small>{event.time} / {event.status}</small>
                </div>
              </article>
            ))}
          </div>
        </section>

        <AppButton
          disabled={!activeSession}
          icon={<Trash2 size={16} />}
          onClick={() => activeSession && deleteSession(activeSession.id)}
          variant="secondary"
        >
          Borrar chat
        </AppButton>
      </aside>
    </section>
  );
}

function ChatContextBar({ node }: { node: MaximoNode }) {
  return (
    <div className="chat-context-bar">
      <div>
        <Cpu size={18} />
        <strong>{node.name}</strong>
        <StatusBadge value={node.status} />
      </div>
      <span>{node.status === "online" ? "Dispositivo conectado" : "Requiere revision"}</span>
    </div>
  );
}

function MessageBlock({ message }: { message: ChatMessage }) {
  const isUser = message.role === "user";

  return (
    <article className={isUser ? "chat-block chat-block--client" : "chat-block chat-block--assistant"}>
      <div className="chat-avatar">
        {isUser ? <UserRound size={18} /> : <Bot size={18} />}
      </div>
      <div>
        <div className="chat-block__meta">
          <span>{isUser ? "Tu" : "Maximo"}</span>
          <small>{formatMessageTime(message.createdAt)}</small>
        </div>
        <p>{message.content}</p>
        {message.error && <small className="chat-error">Respuesta local: {message.error}</small>}
      </div>
    </article>
  );
}

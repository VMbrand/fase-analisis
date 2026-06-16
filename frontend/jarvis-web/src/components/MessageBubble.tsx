import { Bot, UserRound } from "lucide-react";
import type { ChatMessage } from "../types/jarvis";

interface MessageBubbleProps {
  message: ChatMessage;
}

export function MessageBubble({ message }: MessageBubbleProps) {
  const isUser = message.role === "user";

  return (
    <article className={isUser ? "message message--user" : "message message--assistant"}>
      <div className="message-avatar" aria-hidden="true">
        {isUser ? <UserRound size={18} /> : <Bot size={18} />}
      </div>
      <div className="message-body">
        <div className="message-meta">
          <strong>{isUser ? "Tu" : "JARVIS"}</strong>
          <span>{new Date(message.createdAt).toLocaleTimeString()}</span>
          {!isUser && <span>Proveedor: {message.provider || "no reportado"}</span>}
          {!isUser && <span>Modelo: {message.model || "no reportado"}</span>}
          {!isUser && (
            <span>
              Latencia: {typeof message.latencyMs === "number" ? `${message.latencyMs} ms` : "no reportado"}
            </span>
          )}
        </div>
        <p className="message-text">{message.content}</p>

        {message.error && <div className="inline-error">{message.error}</div>}

        {!isUser && message.reasoning && (
          <details className="message-detail">
            <summary>Razonamiento reportado</summary>
            <p>{message.reasoning}</p>
          </details>
        )}

        {!isUser && Boolean(message.attemptedProviders?.length) && (
          <div className="suggestions">
            {message.attemptedProviders?.map((provider) => (
              <span key={provider}>Intento: {provider}</span>
            ))}
          </div>
        )}

        {!isUser && Boolean(message.suggestions?.length) && (
          <div className="suggestions">
            {message.suggestions?.slice(0, 4).map((suggestion) => (
              <span key={suggestion}>{suggestion}</span>
            ))}
          </div>
        )}
      </div>
    </article>
  );
}

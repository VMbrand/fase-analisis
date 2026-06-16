import { Bot, Loader2 } from "lucide-react";
import type { ChatMessage } from "../types/jarvis";
import { Composer } from "./Composer";
import { MessageBubble } from "./MessageBubble";

interface ChatWindowProps {
  messages: ChatMessage[];
  input: string;
  gatewayOnline: boolean;
  isThinking: boolean;
  onInputChange: (value: string) => void;
  onSend: () => void;
}

export function ChatWindow({
  messages,
  input,
  gatewayOnline,
  isThinking,
  onInputChange,
  onSend
}: ChatWindowProps) {
  return (
    <main className="chat-shell">
      <div className="chat-scroll">
        {messages.length === 0 ? (
          <section className="empty-chat">
            <div className="empty-icon">
              <Bot size={30} />
            </div>
            <h2>Habla con JARVIS</h2>
            <p>
              Pregunta por el estado del sistema, eventos recientes, ESP32 o una
              automatizacion propuesta. La IA siempre pasa por el backend.
            </p>
            <div className="prompt-grid">
              <button onClick={() => onInputChange("Hola, quien eres?")} type="button">
                Hola, quien eres?
              </button>
              <button onClick={() => onInputChange("Consulta el estado del sistema")} type="button">
                Consulta el estado del sistema
              </button>
              <button onClick={() => onInputChange("Que sabes del ESP32?")} type="button">
                Que sabes del ESP32?
              </button>
              <button
                onClick={() =>
                  onInputChange("Si la temperatura supera 30 grados, propon una automatizacion")
                }
                type="button"
              >
                Propon una automatizacion
              </button>
            </div>
          </section>
        ) : (
          messages.map((message) => <MessageBubble key={message.id} message={message} />)
        )}

        {isThinking && (
          <div className="thinking">
            <Loader2 size={17} className="spin" />
            JARVIS esta pensando
          </div>
        )}
      </div>

      {!gatewayOnline && (
        <div className="gateway-warning">
          AI Gateway no esta disponible. Levanta `ai-gateway` en el puerto 8087.
        </div>
      )}

      <Composer
        value={input}
        disabled={!gatewayOnline || isThinking}
        onChange={onInputChange}
        onSend={onSend}
      />
    </main>
  );
}

import {
  Bot,
  BrainCircuit,
  Cpu,
  History,
  LayoutDashboard,
  MessageSquarePlus,
  RadioTower,
  Settings,
  Trash2,
  Zap
} from "lucide-react";
import type { ChatSession, ProviderStatus } from "../types/jarvis";

interface SidebarProps {
  sessions: ChatSession[];
  activeSessionId: string;
  providerStatus: ProviderStatus | null;
  gatewayOnline: boolean;
  onNewChat: () => void;
  onSelectSession: (sessionId: string) => void;
  onClearSession: () => void;
}

const navItems = [
  { label: "Estado", icon: LayoutDashboard },
  { label: "Dispositivos", icon: Cpu },
  { label: "Eventos", icon: RadioTower },
  { label: "Learning Lab", icon: BrainCircuit },
  { label: "Configuracion", icon: Settings }
];

export function Sidebar({
  sessions,
  activeSessionId,
  providerStatus,
  gatewayOnline,
  onNewChat,
  onSelectSession,
  onClearSession
}: SidebarProps) {
  const selectedProvider = providerStatus?.selectedProvider || "no reportado";

  return (
    <aside className="sidebar">
      <div className="sidebar__brand">
        <div className="brand-mark">
          <Bot size={20} />
        </div>
        <div>
          <strong>JARVIS</strong>
          <span>Proyecto Maximo</span>
        </div>
      </div>

      <button className="primary-action" onClick={onNewChat} type="button">
        <MessageSquarePlus size={18} />
        Nuevo chat
      </button>

      <div className="sidebar-status">
        <div>
          <span>Gateway</span>
          <strong className={gatewayOnline ? "ok-text" : "bad-text"}>
            {gatewayOnline ? "online" : "offline"}
          </strong>
        </div>
        <div>
          <span>Proveedor</span>
          <strong>{selectedProvider}</strong>
        </div>
      </div>

      <nav className="nav-list" aria-label="Secciones JARVIS">
        {navItems.map((item) => {
          const Icon = item.icon;
          return (
            <a href={`#${item.label.toLowerCase().replace(" ", "-")}`} key={item.label}>
              <Icon size={17} />
              {item.label}
            </a>
          );
        })}
      </nav>

      <section className="history">
        <div className="section-title">
          <History size={15} />
          Historial local
        </div>
        <div className="history-list">
          {sessions.map((session) => (
            <button
              className={session.id === activeSessionId ? "history-item active" : "history-item"}
              key={session.id}
              onClick={() => onSelectSession(session.id)}
              type="button"
            >
              <span>{session.title}</span>
              <small>{new Date(session.updatedAt).toLocaleTimeString()}</small>
            </button>
          ))}
        </div>
      </section>

      <button className="ghost-action danger" onClick={onClearSession} type="button">
        <Trash2 size={16} />
        Limpiar conversacion
      </button>

      <div className="sidebar-foot">
        <Zap size={15} />
        <span>OpenAI solo via backend. Sin secretos en navegador.</span>
      </div>
    </aside>
  );
}

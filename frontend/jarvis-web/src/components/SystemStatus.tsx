import { Activity, Bot, Clock3, Server } from "lucide-react";
import type { ProviderStatus } from "../types/jarvis";

interface SystemStatusProps {
  gatewayOnline: boolean;
  providerStatus: ProviderStatus | null;
  lastLatencyMs?: number | null;
  error?: string | null;
}

export function SystemStatus({ gatewayOnline, providerStatus, lastLatencyMs, error }: SystemStatusProps) {
  const provider = providerStatus?.selectedProvider || "no reportado";
  const providerType = providerStatus?.selectedType || "no reportado";
  const providerModel = providerStatus?.selectedModel || "no reportado";

  return (
    <section className="panel" id="estado">
      <div className="panel-heading">
        <Server size={17} />
        <h3>Estado del sistema</h3>
      </div>
      <div className="status-grid">
        <div className="metric">
          <Activity size={16} />
          <span>AI Gateway</span>
          <strong className={gatewayOnline ? "ok-text" : "bad-text"}>
            {gatewayOnline ? "online" : "offline"}
          </strong>
        </div>
        <div className="metric">
          <Bot size={16} />
          <span>Proveedor</span>
          <strong>{provider}</strong>
        </div>
        <div className="metric">
          <span>Tipo</span>
          <strong>{providerType}</strong>
        </div>
        <div className="metric">
          <span>Modelo</span>
          <strong>{providerModel}</strong>
        </div>
        <div className="metric">
          <Clock3 size={16} />
          <span>Ultima latencia</span>
          <strong>{typeof lastLatencyMs === "number" ? `${lastLatencyMs} ms` : "no reportado"}</strong>
        </div>
      </div>

      {provider === "mock" && (
        <div className="notice notice--warn">
          Mock fallback activo. Configura `OPENAI_API_KEY` en el backend para IA real.
        </div>
      )}

      {error && <div className="notice notice--bad">{error}</div>}
    </section>
  );
}

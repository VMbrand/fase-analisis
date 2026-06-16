import { BookOpen, Database, RefreshCw } from "lucide-react";
import type {
  ContextResponse,
  DeviceResponse,
  Esp32Status,
  LearningResponse,
  ProviderStatus,
  MemoryResponse,
  ToolDefinition,
  ToolExecutionResult
} from "../types/jarvis";
import { Esp32Panel } from "./Esp32Panel";
import { LearningLab } from "./LearningLab";
import { SystemStatus } from "./SystemStatus";
import { ToolsPanel } from "./ToolsPanel";

interface RightDrawerProps {
  gatewayOnline: boolean;
  providerStatus: ProviderStatus | null;
  lastLatencyMs?: number | null;
  statusError?: string | null;
  tools: ToolDefinition[];
  lastActions: ToolExecutionResult[];
  context: ContextResponse | null;
  memory: MemoryResponse | null;
  devices: DeviceResponse | null;
  recentEvents: ToolExecutionResult | null;
  esp32: Esp32Status | null;
  learning: LearningResponse | null;
  onRefresh: () => void;
  onSimulateEsp32: () => void;
}

export function RightDrawer({
  gatewayOnline,
  providerStatus,
  lastLatencyMs,
  statusError,
  tools,
  lastActions,
  context,
  memory,
  devices,
  recentEvents,
  esp32,
  learning,
  onRefresh,
  onSimulateEsp32
}: RightDrawerProps) {
  return (
    <aside className="right-drawer">
      <div className="drawer-top">
        <strong>Contexto operativo</strong>
        <button className="icon-button" onClick={onRefresh} type="button" aria-label="Actualizar paneles">
          <RefreshCw size={15} />
        </button>
      </div>

      <SystemStatus
        gatewayOnline={gatewayOnline}
        providerStatus={providerStatus}
        lastLatencyMs={lastLatencyMs}
        error={statusError}
      />

      <Esp32Panel esp32={esp32} onRefresh={onRefresh} onSimulate={onSimulateEsp32} />

      <section className="panel" id="contexto">
        <div className="panel-heading">
          <BookOpen size={17} />
          <h3>Contexto cargado</h3>
        </div>
        <div className="compact-list compact-list--plain">
          <div>
            <dt>documentos</dt>
            <dd>{context?.documents?.length ?? "no reportado"}</dd>
          </div>
          <div>
            <dt>memoria STM</dt>
            <dd>{memory?.count ?? "no reportado"}</dd>
          </div>
        </div>
        <div className="document-list">
          {(context?.documents || []).slice(0, 8).map((document) => (
            <span key={document}>{document}</span>
          ))}
        </div>
      </section>

      <section className="panel">
        <div className="panel-heading">
          <Database size={17} />
          <h3>Datos backend</h3>
        </div>
        <div className="compact-list compact-list--plain">
          <div>
            <dt>Dispositivos</dt>
            <dd>{devices?.count ?? 0}</dd>
          </div>
          <div>
            <dt>Modo dispositivos</dt>
            <dd>{devices?.mode || "no reportado"}</dd>
          </div>
          <div>
            <dt>Eventos recientes</dt>
            <dd>{recentEvents?.status || "no consultado"}</dd>
          </div>
        </div>
        {devices?.error && <div className="notice notice--bad">{devices.error}</div>}
        {recentEvents?.message && <div className="notice">{recentEvents.message}</div>}
      </section>

      <ToolsPanel tools={tools} lastActions={lastActions} />
      <LearningLab learning={learning} />
    </aside>
  );
}

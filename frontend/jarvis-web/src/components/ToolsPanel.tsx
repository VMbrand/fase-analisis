import { Hammer, ShieldCheck } from "lucide-react";
import type { ToolDefinition, ToolExecutionResult } from "../types/jarvis";

interface ToolsPanelProps {
  tools: ToolDefinition[];
  lastActions: ToolExecutionResult[];
}

export function ToolsPanel({ tools, lastActions }: ToolsPanelProps) {
  return (
    <section className="panel" id="eventos">
      <div className="panel-heading">
        <Hammer size={17} />
        <h3>Tools y acciones</h3>
      </div>

      <div className="tools-list">
        {tools.length === 0 ? (
          <div className="empty-state">No hay tools reportadas.</div>
        ) : (
          tools.map((tool) => (
            <div className="tool-row" key={tool.name}>
              <div>
                <strong>{tool.name}</strong>
                <span>{tool.description || "Sin descripcion"}</span>
              </div>
              <span className={tool.dangerous ? "status-pill warn" : "status-pill ok"}>
                {tool.requiresConfirmation ? "requiere confirmacion" : "segura"}
              </span>
            </div>
          ))
        )}
      </div>

      <div className="subpanel">
        <div className="section-title">
          <ShieldCheck size={15} />
          Ultimas acciones
        </div>
        {lastActions.length === 0 ? (
          <div className="empty-state">Aun no se han usado tools en este chat.</div>
        ) : (
          lastActions.slice(0, 4).map((action, index) => (
            <div className="action-row" key={`${action.tool}-${index}`}>
              <strong>{action.tool || "tool no reportada"}</strong>
              <span>{action.status || "estado no reportado"}</span>
              <small>{action.message || "sin mensaje"}</small>
            </div>
          ))
        )}
      </div>
    </section>
  );
}

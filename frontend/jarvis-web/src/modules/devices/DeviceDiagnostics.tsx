import { Cpu, ShieldCheck } from "lucide-react";
import { StatusBadge } from "../../shared/components/StatusBadge";
import { SurfaceCard } from "../../shared/components/SurfaceCard";
import type { MaximoNode } from "../../shared/types/platform";

export function DeviceDiagnostics({ node, client = false }: { client?: boolean; node: MaximoNode }) {
  return (
    <SurfaceCard kicker="Health check" title={client ? "Estado del Maximo Node" : "Panel de diagnostico ESP32"}>
      <div className="diagnostics-layout">
        <div className="diagnostics-orb">
          <Cpu size={44} />
          <strong>{node.name}</strong>
          <StatusBadge value={node.status} />
        </div>
        <div className="diagnostics-grid">
          <DiagnosticItem label="Device ID" value={node.id} />
          <DiagnosticItem label="Firmware" value={node.firmware} />
          <DiagnosticItem label="WiFi" value={node.wifiSignal} />
          <DiagnosticItem label="Energia" value={node.power} />
          <DiagnosticItem label="Ultima conexion" value={node.lastConnection} />
          <DiagnosticItem label="Eventos" value={String(node.eventCount)} />
        </div>
      </div>
      <div className="safety-strip">
        <ShieldCheck size={16} />
        <span>Pruebas y reinicios logicos futuros deben validarse en backend antes de tocar hardware.</span>
      </div>
    </SurfaceCard>
  );
}

function DiagnosticItem({ label, value }: { label: string; value: string }) {
  return (
    <div className="diagnostic-item">
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}

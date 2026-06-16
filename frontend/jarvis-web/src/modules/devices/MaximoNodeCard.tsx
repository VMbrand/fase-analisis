import { Activity, CheckCircle2, Cpu, RotateCcw, TestTube2, Wifi } from "lucide-react";
import type { ReactNode } from "react";
import { AppButton } from "../../shared/components/AppButton";
import { StatusBadge } from "../../shared/components/StatusBadge";
import { SurfaceCard } from "../../shared/components/SurfaceCard";
import type { MaximoNode } from "../../shared/types/platform";

interface MaximoNodeCardProps {
  node: MaximoNode;
  variant?: "admin" | "client";
}

export function MaximoNodeCard({ node, variant = "client" }: MaximoNodeCardProps) {
  return (
    <SurfaceCard className="node-card" kicker={variant === "admin" ? node.customer : "Tu dispositivo"} title={node.name}>
      <div className="node-hero">
        <div className="node-core">
          <Cpu size={38} />
          <StatusBadge value={node.status} />
        </div>
        <div className="node-summary">
          <strong>{node.id}</strong>
          <span>{node.environment}</span>
        </div>
      </div>

      <div className="node-spec-grid">
        <NodeSpec icon={<Activity size={15} />} label="Eventos enviados" value={String(node.eventCount)} />
        <NodeSpec icon={<Wifi size={15} />} label="Senal WiFi" value={node.wifiSignal} />
        <NodeSpec icon={<CheckCircle2 size={15} />} label="Firmware" value={node.firmware} />
        <NodeSpec icon={<RotateCcw size={15} />} label="Ultima conexion" value={node.lastConnection} />
      </div>

      <div className="node-actions">
        <AppButton icon={<TestTube2 size={16} />} variant="primary">Probar nodo</AppButton>
        <AppButton icon={<RotateCcw size={16} />} variant="secondary">Reinicio futuro</AppButton>
      </div>
    </SurfaceCard>
  );
}

function NodeSpec({ icon, label, value }: { icon: ReactNode; label: string; value: string }) {
  return (
    <div className="node-spec">
      {icon}
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}

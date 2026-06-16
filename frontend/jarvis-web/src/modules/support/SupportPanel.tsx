import { LifeBuoy, MessageSquareText } from "lucide-react";
import { SurfaceCard } from "../../shared/components/SurfaceCard";
import type { MaximoNode } from "../../shared/types/platform";
import { CodexChat } from "../chat/CodexChat";

export function SupportPanel({ node }: { node: MaximoNode }) {
  return (
    <section className="support-grid support-grid--chat">
      <CodexChat node={node} />
      <SurfaceCard kicker="Soporte" title="Contexto adjunto">
        <div className="support-tile">
          <MessageSquareText size={28} />
          <div>
            <strong>Listo para soporte</strong>
            <span>Incluye estado del dispositivo, firmware, senal y ultimos eventos.</span>
          </div>
        </div>
        <div className="support-facts">
          <SupportFact label="Device ID" value={node.id} />
          <SupportFact label="Firmware" value={node.firmware} />
          <SupportFact label="Estado" value={node.status} />
          <SupportFact label="WiFi" value={node.wifiSignal} />
        </div>
        <div className="support-note">
          <LifeBuoy size={16} />
          <span>No se exponen documentos internos ni informacion de Fondo Emprender.</span>
        </div>
      </SurfaceCard>
    </section>
  );
}

function SupportFact({ label, value }: { label: string; value: string }) {
  return (
    <div>
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}

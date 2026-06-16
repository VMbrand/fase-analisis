import { AlertTriangle } from "lucide-react";
import { StatusBadge } from "../../shared/components/StatusBadge";
import { SurfaceCard } from "../../shared/components/SurfaceCard";

const alerts = [
  { title: "Heartbeat tardio", detail: "El dispositivo volvio a estar online.", severity: "warning" },
  { title: "Firmware disponible", detail: "Cognitaria preparara la actualizacion.", severity: "info" }
];

export function AlertsPanel() {
  return (
    <SurfaceCard kicker="Alertas simples" title="Alertas">
      <div className="alert-list">
        {alerts.map((alert) => (
          <article className="alert-item" key={alert.title}>
            <AlertTriangle size={16} />
            <div>
              <strong>{alert.title}</strong>
              <span>{alert.detail}</span>
            </div>
            <StatusBadge value={alert.severity} />
          </article>
        ))}
      </div>
    </SurfaceCard>
  );
}

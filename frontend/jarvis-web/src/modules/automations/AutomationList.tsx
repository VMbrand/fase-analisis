import { StatusBadge } from "../../shared/components/StatusBadge";
import { SurfaceCard } from "../../shared/components/SurfaceCard";
import type { Automation, PlatformMode } from "../../shared/types/platform";

export function AutomationList({ automations, mode }: { automations: Automation[]; mode: PlatformMode }) {
  const visibleAutomations = automations.filter((automation) => mode === "admin" || automation.scope === "client");

  return (
    <SurfaceCard kicker="Reglas seguras" title={mode === "admin" ? "Automatizaciones auditables" : "Automatizaciones simples"}>
      <div className="automation-list">
        {visibleAutomations.map((automation) => (
          <article className="automation-item" key={automation.id}>
            <div>
              <strong>{automation.name}</strong>
              <span>{automation.trigger}</span>
            </div>
            <StatusBadge value={automation.status} />
          </article>
        ))}
      </div>
    </SurfaceCard>
  );
}

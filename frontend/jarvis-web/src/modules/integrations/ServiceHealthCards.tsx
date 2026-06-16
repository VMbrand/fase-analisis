import { StatusBadge } from "../../shared/components/StatusBadge";
import { SurfaceCard } from "../../shared/components/SurfaceCard";
import type { ServiceHealth } from "../../shared/types/platform";

export function ServiceHealthCards({ compact, services }: { compact?: boolean; services: ServiceHealth[] }) {
  const visibleServices = compact ? services.slice(0, 4) : services;

  return (
    <SurfaceCard actionLabel={compact ? "Abrir" : undefined} kicker="Health check" title="Cards de servicios">
      <div className="service-card-grid">
        {visibleServices.map((service) => (
          <article className="service-health-card" key={service.id}>
            <div>
              <strong>{service.name}</strong>
              <span>:{service.port} / {service.owner}</span>
            </div>
            <div>
              <StatusBadge value={service.status} />
              <small>{service.latency}</small>
            </div>
          </article>
        ))}
      </div>
    </SurfaceCard>
  );
}

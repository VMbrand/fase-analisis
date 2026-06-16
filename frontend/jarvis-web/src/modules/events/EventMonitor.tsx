import { CircleDot, RadioTower } from "lucide-react";
import { StatusBadge } from "../../shared/components/StatusBadge";
import { SurfaceCard } from "../../shared/components/SurfaceCard";
import type { MaximoEvent } from "../../shared/types/platform";

interface EventMonitorProps {
  client?: boolean;
  compact?: boolean;
  events: MaximoEvent[];
}

export function EventMonitor({ client, compact, events }: EventMonitorProps) {
  const visibleEvents = compact ? events.slice(0, 5) : events;

  return (
    <SurfaceCard actionLabel={compact ? "Abrir" : "Descargar"} kicker="Monitor" title={client ? "Eventos recientes" : "Eventos en tiempo real"}>
      <div className={compact ? "event-monitor compact" : "event-monitor"}>
        {visibleEvents.map((event) => (
          <article className="event-item" key={event.id}>
            <div className="event-icon">
              {event.severity === "info" ? <CircleDot size={15} /> : <RadioTower size={15} />}
            </div>
            <div>
              <strong>{event.type}</strong>
              <span>{client ? "Maximo Node" : event.source} / {event.time}</span>
            </div>
            <StatusBadge value={event.severity} />
          </article>
        ))}
      </div>
    </SurfaceCard>
  );
}

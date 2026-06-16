import { ArrowUpRight } from "lucide-react";
import type { ReactNode } from "react";

interface SurfaceCardProps {
  actionLabel?: string;
  children: ReactNode;
  className?: string;
  kicker?: string;
  title: string;
}

export function SurfaceCard({ actionLabel, children, className = "", kicker, title }: SurfaceCardProps) {
  return (
    <section className={`surface-card ${className}`.trim()}>
      <div className="surface-card__header">
        <div>
          {kicker && <span>{kicker}</span>}
          <h3>{title}</h3>
        </div>
        {actionLabel && (
          <button className="text-button" type="button">
            {actionLabel}
            <ArrowUpRight size={15} />
          </button>
        )}
      </div>
      {children}
    </section>
  );
}

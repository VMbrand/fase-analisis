import type { Metric } from "../types/platform";

const toneCopy: Record<Metric["tone"], string> = {
  good: "En control",
  warn: "Atencion",
  bad: "Critico",
  neutral: "Observando"
};

export function MetricCard({ metric }: { metric: Metric }) {
  return (
    <article className={`metric-card metric-card--${metric.tone}`}>
      <span>{metric.label}</span>
      <strong>{metric.value}</strong>
      <div>
        <small>{metric.detail}</small>
        <em>{toneCopy[metric.tone]}</em>
      </div>
    </article>
  );
}

export function MetricGrid({ metrics }: { metrics: Metric[] }) {
  return (
    <section className="metric-grid">
      {metrics.map((metric) => (
        <MetricCard key={metric.label} metric={metric} />
      ))}
    </section>
  );
}

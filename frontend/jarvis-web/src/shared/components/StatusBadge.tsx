import type { Tone } from "../types/platform";

const goodValues = ["online", "active", "processed", "good"];
const warnValues = ["stale", "warning", "degraded", "open", "warn", "draft"];
const badValues = ["offline", "critical", "bad"];

export function getStatusTone(value: string): Tone {
  if (goodValues.includes(value)) return "good";
  if (warnValues.includes(value)) return "warn";
  if (badValues.includes(value)) return "bad";
  return "neutral";
}

export function StatusBadge({ value }: { value: string }) {
  return <span className={`status-badge status-badge--${getStatusTone(value)}`}>{value}</span>;
}

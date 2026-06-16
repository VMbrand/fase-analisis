export type PlatformMode = "admin" | "client";

export type IconName =
  | "activity"
  | "alert"
  | "automation"
  | "building"
  | "chat"
  | "check"
  | "cpu"
  | "dashboard"
  | "events"
  | "health"
  | "history"
  | "home"
  | "integrations"
  | "lab"
  | "logs"
  | "settings"
  | "services"
  | "shield"
  | "support";

export type AdminRouteId =
  | "admin-dashboard"
  | "admin-devices"
  | "admin-events"
  | "admin-services"
  | "admin-logs"
  | "admin-pilots"
  | "admin-clients"
  | "admin-usage"
  | "admin-device-config"
  | "admin-health"
  | "admin-esp32"
  | "admin-automations"
  | "admin-integrations"
  | "admin-ai-lab"
  | "admin-audit"
  | "admin-internal-archive";

export type ClientRouteId =
  | "client-home"
  | "client-node"
  | "client-activity"
  | "client-support";

export type RouteId = AdminRouteId | ClientRouteId;

export interface NavigationItem {
  id: RouteId;
  mode: PlatformMode;
  label: string;
  path: string;
  icon: IconName;
  description: string;
  internal?: boolean;
}

export type Tone = "good" | "warn" | "bad" | "neutral";

export interface Metric {
  label: string;
  value: string;
  detail: string;
  tone: Tone;
}

export interface MaximoNode {
  id: string;
  name: string;
  customer: string;
  firmware: string;
  status: "online" | "offline" | "stale" | "simulated";
  lastConnection: string;
  eventCount: number;
  wifiSignal: string;
  power: string;
  health: Tone;
  environment: string;
}

export interface MaximoEvent {
  id: string;
  source: string;
  type: string;
  severity: "info" | "warning" | "critical";
  status: "processed" | "open" | "muted";
  time: string;
}

export interface ServiceHealth {
  id: string;
  name: string;
  port: string;
  status: "online" | "degraded" | "offline";
  latency: string;
  owner: string;
}

export interface Pilot {
  id: string;
  customer: string;
  stage: string;
  owner: string;
  health: Tone;
  nextStep: string;
}

export interface Automation {
  id: string;
  name: string;
  scope: PlatformMode;
  status: "active" | "paused" | "draft";
  trigger: string;
}

export interface ChatMessage {
  id: string;
  author: "client" | "cognitaria";
  text: string;
  time: string;
}

export interface InternalArchiveItem {
  title: string;
  status: string;
  location: string;
}

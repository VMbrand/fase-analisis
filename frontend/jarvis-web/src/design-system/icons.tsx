import {
  Activity,
  AlertTriangle,
  Bell,
  Bot,
  Building2,
  CheckCircle2,
  Cpu,
  Gauge,
  HeartPulse,
  History,
  Home,
  LifeBuoy,
  ListChecks,
  MessageSquareText,
  PlugZap,
  RadioTower,
  ScrollText,
  Server,
  Settings,
  ShieldCheck,
  SlidersHorizontal,
  TerminalSquare,
  type LucideIcon
} from "lucide-react";
import type { IconName } from "../shared/types/platform";

export const iconRegistry = {
  activity: Activity,
  alert: Bell,
  automation: ListChecks,
  building: Building2,
  chat: MessageSquareText,
  check: CheckCircle2,
  cpu: Cpu,
  dashboard: Gauge,
  events: RadioTower,
  health: HeartPulse,
  history: History,
  home: Home,
  integrations: PlugZap,
  lab: Bot,
  logs: TerminalSquare,
  settings: Settings,
  services: Server,
  shield: ShieldCheck,
  support: LifeBuoy
} satisfies Record<IconName, LucideIcon>;

export { AlertTriangle, Cpu, MessageSquareText, ScrollText, ShieldCheck, SlidersHorizontal };

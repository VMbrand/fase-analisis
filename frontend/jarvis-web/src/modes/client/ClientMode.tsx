import { Bell, LifeBuoy, MessageSquareText, TestTube2 } from "lucide-react";
import { AutomationList } from "../../modules/automations/AutomationList";
import { CodexChat } from "../../modules/chat/CodexChat";
import { DeviceDiagnostics } from "../../modules/devices/DeviceDiagnostics";
import { MaximoNodeCard } from "../../modules/devices/MaximoNodeCard";
import { AlertsPanel } from "../../modules/events/AlertsPanel";
import { EventMonitor } from "../../modules/events/EventMonitor";
import { SupportPanel } from "../../modules/support/SupportPanel";
import { AppButton } from "../../shared/components/AppButton";
import { MetricGrid } from "../../shared/components/MetricCard";
import { SurfaceCard } from "../../shared/components/SurfaceCard";
import { automations, clientMetrics, eventStream, maximoNodes } from "../../shared/services/platformSeed";
import type { NavigationItem } from "../../shared/types/platform";

const clientNode = maximoNodes[0];
const clientEvents = eventStream.filter((event) => event.source === clientNode.id);

export function ClientMode({ route }: { route: NavigationItem }) {
  if (route.id === "client-node") return <ClientNode />;
  if (route.id === "client-activity") return <ClientActivity />;
  if (route.id === "client-support") return <SupportPanel node={clientNode} />;
  return <ClientHome />;
}

function ClientHome() {
  return (
    <div className="client-home">
      <MetricGrid metrics={clientMetrics} />
      <section className="client-focus-grid">
        <MaximoNodeCard node={clientNode} />
        <SurfaceCard kicker="Acciones" title="Botones de accion">
          <div className="quick-action-grid">
            <AppButton icon={<TestTube2 size={16} />} variant="primary">Probar nodo</AppButton>
            <AppButton icon={<Bell size={16} />} variant="secondary">Ver alertas</AppButton>
            <AppButton icon={<MessageSquareText size={16} />} onClick={() => { window.location.hash = "/client/activity"; }} variant="secondary">Abrir chat</AppButton>
            <AppButton icon={<LifeBuoy size={16} />} variant="secondary">Soporte</AppButton>
          </div>
        </SurfaceCard>
      </section>
      <section className="client-chat-grid">
        <CodexChat compact events={clientEvents} node={clientNode} />
        <EventMonitor client compact events={clientEvents} />
      </section>
      <AlertsPanel />
    </div>
  );
}

function ClientNode() {
  return (
    <div className="page-stack">
      <MaximoNodeCard node={clientNode} />
      <DeviceDiagnostics client node={clientNode} />
      <AutomationList automations={automations} mode="client" />
    </div>
  );
}

function ClientActivity() {
  return (
    <div className="client-chat-page">
      <CodexChat events={clientEvents} node={clientNode} />
    </div>
  );
}

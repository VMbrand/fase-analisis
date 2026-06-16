import { CheckCircle2, Download, Filter, Plus, SlidersHorizontal } from "lucide-react";
import { AutomationList } from "../../modules/automations/AutomationList";
import { DeviceDiagnostics } from "../../modules/devices/DeviceDiagnostics";
import { DeviceTable } from "../../modules/devices/DeviceTable";
import { MaximoNodeCard } from "../../modules/devices/MaximoNodeCard";
import { EventMonitor } from "../../modules/events/EventMonitor";
import { ServiceHealthCards } from "../../modules/integrations/ServiceHealthCards";
import { AppButton } from "../../shared/components/AppButton";
import { MetricGrid } from "../../shared/components/MetricCard";
import { StatusBadge } from "../../shared/components/StatusBadge";
import { SurfaceCard } from "../../shared/components/SurfaceCard";
import {
  adminMetrics,
  automations,
  eventStream,
  internalArchive,
  maximoNodes,
  pilots,
  serviceHealth
} from "../../shared/services/platformSeed";
import type { NavigationItem } from "../../shared/types/platform";

export function AdminMode({ route }: { route: NavigationItem }) {
  if (route.id === "admin-devices") return <AdminDevices />;
  if (route.id === "admin-events") return <EventMonitor events={eventStream} />;
  if (route.id === "admin-services" || route.id === "admin-health") return <ServiceHealthCards services={serviceHealth} />;
  if (route.id === "admin-esp32") return <DeviceDiagnostics node={maximoNodes[0]} />;
  if (route.id === "admin-automations") return <AutomationList automations={automations} mode="admin" />;
  if (route.id === "admin-internal-archive") return <InternalArchive />;
  if (route.id === "admin-ai-lab") return <AiLab />;
  if (route.id === "admin-audit") return <AuditPanel />;
  if (route.id === "admin-logs") return <Roadmap title="Logs tecnicos" />;
  if (route.id === "admin-pilots") return <PilotsPanel />;
  if (route.id === "admin-clients") return <Roadmap title="Clientes" />;
  if (route.id === "admin-usage") return <Roadmap title="Metricas de uso" />;
  if (route.id === "admin-device-config") return <Roadmap title="Configuracion de dispositivos" />;
  if (route.id === "admin-integrations") return <Roadmap title="Integraciones futuras" />;
  return <AdminDashboard />;
}

function AdminDashboard() {
  return (
    <div className="page-stack">
      <MetricGrid metrics={adminMetrics} />
      <section className="admin-dashboard-grid">
        <SurfaceCard kicker="Estado" title="Dashboard de estado">
          <div className="principle-list">
            <div><CheckCircle2 size={16} /><span>Maximo Node es el centro operativo del producto.</span></div>
            <div><CheckCircle2 size={16} /><span>Admin ve diagnostico tecnico, servicios y pilotos.</span></div>
            <div><CheckCircle2 size={16} /><span>Cliente no ve documentos de Fondo Emprender.</span></div>
          </div>
        </SurfaceCard>
        <QuickActions />
      </section>
      <section className="admin-dashboard-grid wide">
        <ServiceHealthCards compact services={serviceHealth} />
        <EventMonitor compact events={eventStream} />
      </section>
    </div>
  );
}

function AdminDevices() {
  return (
    <div className="page-stack">
      <section className="node-grid">
        {maximoNodes.map((node) => (
          <MaximoNodeCard key={node.id} node={node} variant="admin" />
        ))}
      </section>
      <DeviceTable nodes={maximoNodes} />
      <DeviceDiagnostics node={maximoNodes[0]} />
    </div>
  );
}

function QuickActions() {
  return (
    <SurfaceCard kicker="Operaciones" title="Acciones rapidas">
      <div className="quick-action-grid">
        <AppButton icon={<Filter size={16} />} variant="secondary">Filtrar eventos</AppButton>
        <AppButton icon={<Download size={16} />} variant="secondary">Exportar estado</AppButton>
        <AppButton icon={<SlidersHorizontal size={16} />} variant="secondary">Configurar nodo</AppButton>
        <AppButton icon={<Plus size={16} />} variant="primary">Registrar piloto</AppButton>
      </div>
    </SurfaceCard>
  );
}

function PilotsPanel() {
  return (
    <SurfaceCard kicker="Operacion" title="Pilotos activos">
      <div className="table-scroll">
        <table className="data-table">
          <thead>
            <tr>
              <th>Cliente</th>
              <th>Fase</th>
              <th>Owner</th>
              <th>Salud</th>
              <th>Siguiente accion</th>
            </tr>
          </thead>
          <tbody>
            {pilots.map((pilot) => (
              <tr key={pilot.id}>
                <td>{pilot.customer}</td>
                <td>{pilot.stage}</td>
                <td>{pilot.owner}</td>
                <td><StatusBadge value={pilot.health} /></td>
                <td>{pilot.nextStep}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </SurfaceCard>
  );
}

function InternalArchive() {
  return (
    <SurfaceCard kicker="Interno oculto" title="Archivo no visible al cliente">
      <div className="archive-list">
        {internalArchive.map((item) => (
          <article key={item.title}>
            <div>
              <strong>{item.title}</strong>
              <span>{item.location}</span>
            </div>
            <StatusBadge value={item.status} />
          </article>
        ))}
      </div>
    </SurfaceCard>
  );
}

function AiLab() {
  return (
    <SurfaceCard kicker="Laboratorio" title="IA futura en modo seguro">
      <div className="lab-panel">
        <strong>Preparado para investigacion interna.</strong>
        <span>No se implementa IA avanzada ni se conectan proveedores externos desde frontend.</span>
      </div>
    </SurfaceCard>
  );
}

function AuditPanel() {
  const auditItems = [
    { action: "Prueba de conectividad", actor: "Operaciones", target: "esp32_01", status: "processed" },
    { action: "Diagnostico RSSI", actor: "Soporte", target: "esp32_02", status: "open" },
    { action: "Cambio de configuracion preparado", actor: "Platform", target: "Maximo Node A1", status: "draft" }
  ];

  return (
    <SurfaceCard kicker="Trazabilidad" title="Auditoria de acciones">
      <div className="table-scroll">
        <table className="data-table">
          <thead>
            <tr>
              <th>Accion</th>
              <th>Actor</th>
              <th>Objetivo</th>
              <th>Estado</th>
            </tr>
          </thead>
          <tbody>
            {auditItems.map((item) => (
              <tr key={`${item.action}-${item.target}`}>
                <td>{item.action}</td>
                <td>{item.actor}</td>
                <td>{item.target}</td>
                <td><StatusBadge value={item.status} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </SurfaceCard>
  );
}

function Roadmap({ title }: { title: string }) {
  return (
    <SurfaceCard kicker="Modulo preparado" title={title}>
      <div className="lab-panel">
        <strong>Ruta visual creada.</strong>
        <span>Listo para conectar a servicios cuando el backend exponga contratos definitivos.</span>
      </div>
    </SurfaceCard>
  );
}

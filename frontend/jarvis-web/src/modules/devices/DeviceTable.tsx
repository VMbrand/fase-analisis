import { StatusBadge } from "../../shared/components/StatusBadge";
import { SurfaceCard } from "../../shared/components/SurfaceCard";
import type { MaximoNode } from "../../shared/types/platform";

export function DeviceTable({ nodes }: { nodes: MaximoNode[] }) {
  return (
    <SurfaceCard actionLabel="Exportar" kicker="Inventario" title="Tabla de dispositivos">
      <div className="table-scroll">
        <table className="data-table">
          <thead>
            <tr>
              <th>Dispositivo</th>
              <th>Cliente</th>
              <th>Estado</th>
              <th>Firmware</th>
              <th>Ultima conexion</th>
              <th>Senal</th>
              <th>Eventos</th>
            </tr>
          </thead>
          <tbody>
            {nodes.map((node) => (
              <tr key={node.id}>
                <td>
                  <strong>{node.name}</strong>
                  <span>{node.id}</span>
                </td>
                <td>{node.customer}</td>
                <td><StatusBadge value={node.status} /></td>
                <td>{node.firmware}</td>
                <td>{node.lastConnection}</td>
                <td>{node.wifiSignal}</td>
                <td>{node.eventCount}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </SurfaceCard>
  );
}

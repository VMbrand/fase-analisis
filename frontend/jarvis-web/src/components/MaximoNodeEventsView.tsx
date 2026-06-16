import { RefreshCw } from "lucide-react";
import { useEffect, useState } from "react";
import { getMaximoNodeEvents } from "../api/jarvisClient";
import type { MaximoNodeEvent } from "../types/jarvis";

function formatEventDate(value: string) {
  if (!value) {
    return "Sin fecha";
  }

  const parsed = new Date(value);
  if (Number.isNaN(parsed.getTime())) {
    return value;
  }

  return new Intl.DateTimeFormat("es-CO", {
    dateStyle: "short",
    timeStyle: "medium"
  }).format(parsed);
}

export function MaximoNodeEventsView() {
  const [events, setEvents] = useState<MaximoNodeEvent[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function loadEvents() {
    setIsLoading(true);
    setError(null);

    try {
      const result = await getMaximoNodeEvents("esp32_01", 8);
      setEvents(result);
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : "No se pudieron cargar eventos.");
      setEvents([]);
    } finally {
      setIsLoading(false);
    }
  }

  useEffect(() => {
    void loadEvents();
  }, []);

  return (
    <section className="node-events-panel" aria-label="Eventos de Maximo Node">
      <div className="panel-toolbar">
        <div>
          <h3>Eventos Maximo Node</h3>
          <span>{isLoading ? "Cargando eventos..." : `${events.length} eventos recientes del piloto.`}</span>
          {error && <span className="api-error">API no disponible: {error}</span>}
        </div>
        <button className="tool-button" onClick={() => void loadEvents()} disabled={isLoading} type="button">
          <RefreshCw size={16} />
          Refrescar
        </button>
      </div>

      <div className="table-wrap">
        <table className="admin-table node-events-table">
          <thead>
            <tr>
              <th>Dispositivo</th>
              <th>Evento</th>
              <th>Fecha</th>
              <th>Estado</th>
            </tr>
          </thead>
          <tbody>
            {events.length > 0 ? (
              events.map((event) => (
                <tr key={event.id}>
                  <td>{event.deviceId}</td>
                  <td>{event.eventType}</td>
                  <td>{formatEventDate(event.createdAt)}</td>
                  <td>
                    <span className="status-badge status-badge--good">{event.status}</span>
                  </td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan={4}>
                  <span className="empty-row">{isLoading ? "Consultando eventos..." : "Sin eventos recientes."}</span>
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}

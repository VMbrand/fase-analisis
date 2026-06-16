import { Cpu, RefreshCw, ShieldAlert } from "lucide-react";
import type { Esp32Status } from "../types/jarvis";

interface Esp32PanelProps {
  esp32: Esp32Status | null;
  onRefresh: () => void;
  onSimulate: () => void;
}

function formatAge(value?: number) {
  if (typeof value !== "number" || value < 0) return "sin datos";
  if (value < 1000) return `${value} ms`;
  return `${Math.round(value / 1000)} s`;
}

function formatValue(value: unknown) {
  if (value === null || value === undefined || value === "") return "sin datos";
  if (typeof value === "boolean") return value ? "si" : "no";
  if (typeof value === "object") return JSON.stringify(value);
  return String(value);
}

export function Esp32Panel({ esp32, onRefresh, onSimulate }: Esp32PanelProps) {
  const state = esp32?.state;
  const connected = Boolean(esp32?.connected);
  const status = esp32?.status || state?.status || "esperando";
  const simulated = status === "simulated" || state?.mode === "simulated";
  const lastAudioSummary = state?.lastAudioSummary || {};
  const hasAudioSummary = Object.keys(lastAudioSummary).length > 0;

  return (
    <section className="panel" id="dispositivos">
      <div className="panel-heading">
        <Cpu size={17} />
        <h3>ESP32 Bridge</h3>
        <button className="icon-button" onClick={onRefresh} type="button" aria-label="Actualizar ESP32">
          <RefreshCw size={15} />
        </button>
      </div>

      <div className="status-line">
        <span className={connected ? "status-pill ok" : "status-pill warn"}>
          {simulated ? "simulado" : status}
        </span>
        <span>{esp32?.bridge || "no reportado"}</span>
      </div>

      <dl className="compact-list">
        <div>
          <dt>deviceId</dt>
          <dd>{state?.deviceId || esp32?.deviceId || "no reportado"}</dd>
        </div>
        <div>
          <dt>firmwareVersion</dt>
          <dd>{state?.firmwareVersion || "no reportado"}</dd>
        </div>
        <div>
          <dt>schemaVersion</dt>
          <dd>{state?.schemaVersion || esp32?.contract?.schemaVersion || "no reportado"}</dd>
        </div>
        <div>
          <dt>transporte</dt>
          <dd>{state?.transport || esp32?.contract?.transport || "HTTP MVP"}</dd>
        </div>
        <div>
          <dt>ultimo heartbeat</dt>
          <dd>{state?.lastHeartbeat || "sin datos"}</dd>
        </div>
        <div>
          <dt>edad heartbeat</dt>
          <dd>{formatAge(esp32?.heartbeatAgeMs)}</dd>
        </div>
        <div>
          <dt>edad lastSeen</dt>
          <dd>{formatAge(esp32?.lastSeenAgeMs)}</dd>
        </div>
        <div>
          <dt>RSSI</dt>
          <dd>{state?.rssi === undefined ? "sin datos" : `${state.rssi} dBm`}</dd>
        </div>
        <div>
          <dt>freeHeap</dt>
          <dd>{state?.freeHeap === undefined ? "sin datos" : `${state.freeHeap} bytes`}</dd>
        </div>
        <div>
          <dt>audio</dt>
          <dd>{state?.audioCapable ? "microfono preparado" : "no reportado"}</dd>
        </div>
        <div>
          <dt>ultimo evento</dt>
          <dd>{state?.lastEventType || "sin datos"}</dd>
        </div>
        <div>
          <dt>ultimo mensaje</dt>
          <dd>{state?.lastMessage || "sin datos"}</dd>
        </div>
        <div>
          <dt>transcripcion</dt>
          <dd>{state?.lastTranscript || "sin datos"}</dd>
        </div>
        <div>
          <dt>ultima respuesta IA</dt>
          <dd>{state?.lastAiResponse || "sin datos"}</dd>
        </div>
        <div>
          <dt>STT</dt>
          <dd>{state?.sttProvider || "no reportado"}</dd>
        </div>
        <div>
          <dt>traceId</dt>
          <dd>{state?.traceId || "sin datos"}</dd>
        </div>
        <div>
          <dt>modo</dt>
          <dd>{state?.mode || "no reportado"}</dd>
        </div>
        <div>
          <dt>ultimo error</dt>
          <dd>{state?.lastError || "sin errores"}</dd>
        </div>
      </dl>

      {hasAudioSummary && (
        <div className="subpanel">
          <h4>Ultimo resumen de audio</h4>
          <dl className="compact-list compact-list--nested">
            <div>
              <dt>duracion</dt>
              <dd>{formatValue(lastAudioSummary.durationMs)} ms</dd>
            </div>
            <div>
              <dt>amplitud promedio</dt>
              <dd>{formatValue(lastAudioSummary.avgAmplitude)}</dd>
            </div>
            <div>
              <dt>pico a pico</dt>
              <dd>{formatValue(lastAudioSummary.peakToPeak)}</dd>
            </div>
            <div>
              <dt>transcripcion</dt>
              <dd>{formatValue(lastAudioSummary.transcriptionAvailable)}</dd>
            </div>
          </dl>
        </div>
      )}

      {simulated && (
        <div className="notice">
          Estado simulado para demo local. No representa hardware conectado.
        </div>
      )}

      {status === "stale" && (
        <div className="notice notice--warn">
          El ultimo heartbeat existe, pero ya supero el limite esperado. Revisa energia,
          WiFi o direccion IP del gateway.
        </div>
      )}

      {!connected && status !== "stale" && (
        <div className="notice">
          No hay ESP32 conectado todavia. Puedes usar `tools/simulator` o el ejemplo
          PowerShell documentado para enviar un mensaje al bridge.
        </div>
      )}

      <button className="secondary-action" onClick={onSimulate} type="button">
        Simular estado ESP32
      </button>
      <div className="small-note">
        Esta simulacion no toca hardware. El frontend no guarda `ESP32_API_KEY`; el ESP32 real
        debe autenticarse contra el backend.
      </div>

      <div className="notice notice--warn">
        <ShieldAlert size={15} />
        MQTT y comandos bidireccionales quedan preparados para fases posteriores.
      </div>
    </section>
  );
}

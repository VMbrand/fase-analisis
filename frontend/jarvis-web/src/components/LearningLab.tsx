import { BrainCircuit } from "lucide-react";
import type { LearningResponse } from "../types/jarvis";

interface LearningLabProps {
  learning: LearningResponse | null;
}

export function LearningLab({ learning }: LearningLabProps) {
  const suggestions = learning?.suggestions || [];
  const state = learning?.state || "sin datos suficientes";

  return (
    <section className="panel" id="learning-lab">
      <div className="panel-heading">
        <BrainCircuit size={17} />
        <h3>Learning Lab</h3>
      </div>

      <div className="status-line">
        <span className="status-pill sim">{learning?.mode || "heuristico"}</span>
        <span>{state}</span>
      </div>

      {suggestions.length === 0 ? (
        <div className="empty-state">
          Aun no hay suficientes datos para sugerencias. JARVIS esta preparado para
          aprender de eventos, comandos y feedback.
        </div>
      ) : (
        suggestions.slice(0, 3).map((suggestion, index) => (
          <div className="suggestion-card" key={index}>
            <strong>{String(suggestion.title || suggestion.name || "Sugerencia")}</strong>
            <span>
              {String(
                suggestion.explanation ||
                  suggestion.reason ||
                  "Sugerencia generada por patrones simples."
              )}
            </span>
            <div className="feedback-actions">
              <button disabled type="button">
                Aceptar
              </button>
              <button disabled type="button">
                Rechazar
              </button>
            </div>
          </div>
        ))
      )}

      <div className="small-note">
        Las sugerencias no ejecutan acciones fisicas. Requieren aprobacion humana y auditoria.
      </div>
    </section>
  );
}

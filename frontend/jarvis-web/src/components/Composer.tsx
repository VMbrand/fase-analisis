import { SendHorizontal } from "lucide-react";
import { KeyboardEvent, useRef } from "react";

interface ComposerProps {
  value: string;
  disabled?: boolean;
  onChange: (value: string) => void;
  onSend: () => void;
}

export function Composer({ value, disabled, onChange, onSend }: ComposerProps) {
  const textareaRef = useRef<HTMLTextAreaElement | null>(null);

  function handleKeyDown(event: KeyboardEvent<HTMLTextAreaElement>) {
    if (event.key === "Enter" && !event.shiftKey) {
      event.preventDefault();
      onSend();
    }
  }

  return (
    <form
      className="composer"
      onSubmit={(event) => {
        event.preventDefault();
        onSend();
      }}
    >
      <textarea
        ref={textareaRef}
        value={value}
        disabled={disabled}
        onChange={(event) => onChange(event.target.value)}
        onKeyDown={handleKeyDown}
        rows={1}
        placeholder={disabled ? "Gateway no disponible" : "Escribe a JARVIS..."}
        aria-label="Mensaje para JARVIS"
      />
      <button disabled={disabled || !value.trim()} type="submit" aria-label="Enviar mensaje">
        <SendHorizontal size={20} />
      </button>
    </form>
  );
}

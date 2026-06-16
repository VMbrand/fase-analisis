import type { ReactNode } from "react";

interface AppButtonProps {
  children: ReactNode;
  disabled?: boolean;
  icon?: ReactNode;
  label?: string;
  onClick?: () => void;
  type?: "button" | "submit";
  variant?: "primary" | "secondary" | "ghost" | "icon";
}

export function AppButton({
  children,
  disabled,
  icon,
  label,
  onClick,
  type = "button",
  variant = "secondary"
}: AppButtonProps) {
  const className = variant === "icon" ? "ui-icon-button" : `ui-button ui-button--${variant}`;

  return (
    <button aria-label={label} className={className} disabled={disabled} onClick={onClick} type={type}>
      {icon}
      {variant !== "icon" && children}
    </button>
  );
}

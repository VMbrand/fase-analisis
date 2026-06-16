import { LockKeyhole, Menu, RefreshCw, Search, ShieldCheck } from "lucide-react";
import type { ReactNode } from "react";
import { useState } from "react";
import { iconRegistry } from "../design-system/icons";
import { AppButton } from "../shared/components/AppButton";
import type { NavigationItem, PlatformMode } from "../shared/types/platform";

interface AppShellProps {
  activeRoute: NavigationItem;
  children: ReactNode;
  internalRoutes: NavigationItem[];
  mode: PlatformMode;
  onNavigate: (route: NavigationItem) => void;
  onSwitchMode: (mode: PlatformMode) => void;
  visibleRoutes: NavigationItem[];
}

export function AppShell({
  activeRoute,
  children,
  internalRoutes,
  mode,
  onNavigate,
  onSwitchMode,
  visibleRoutes
}: AppShellProps) {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  function navigate(route: NavigationItem) {
    onNavigate(route);
    setSidebarOpen(false);
  }

  return (
    <div className="app-shell">
      <div className={sidebarOpen ? "app-backdrop show" : "app-backdrop"} onClick={() => setSidebarOpen(false)} />

      <aside className={sidebarOpen ? "app-sidebar open" : "app-sidebar"}>
        <div className="brand-lockup">
          <div className="brand-mark">CS</div>
          <div>
            <strong>Cognitaria</strong>
            <span>Maximo Core</span>
          </div>
        </div>

        <ModeSelector mode={mode} onChange={onSwitchMode} />

        <nav className="side-nav" aria-label={mode === "admin" ? "Admin Mode" : "Client Mode"}>
          {visibleRoutes.map((route) => (
            <NavItem key={route.id} active={route.id === activeRoute.id} route={route} onClick={() => navigate(route)} />
          ))}
        </nav>

        {mode === "admin" && (
          <details className="internal-nav">
            <summary>
              <LockKeyhole size={14} />
              Interno oculto
            </summary>
            {internalRoutes.map((route) => (
              <NavItem key={route.id} active={route.id === activeRoute.id} route={route} onClick={() => navigate(route)} compact />
            ))}
          </details>
        )}

        <div className="sidebar-security-note">
          <ShieldCheck size={16} />
          <span>Sin secretos en frontend. Acciones fisicas pasan por backend.</span>
        </div>
      </aside>

      <main className="app-main">
        <header className="app-topbar">
          <AppButton label="Abrir navegacion" onClick={() => setSidebarOpen(true)} variant="icon" icon={<Menu size={18} />}>
            Abrir
          </AppButton>

          <div className="route-heading">
            <span>{mode === "admin" ? "Admin Mode" : "Client Mode"} / {activeRoute.path}</span>
            <h1>{activeRoute.label}</h1>
          </div>

          <div className="topbar-actions">
            <AppButton icon={<Search size={16} />} variant="secondary">Buscar</AppButton>
            <AppButton label="Actualizar" variant="icon" icon={<RefreshCw size={17} />}>Actualizar</AppButton>
          </div>
        </header>

        <section className="route-intro">
          <div>
            <span className="mode-pill">{mode === "admin" ? "Operacion interna" : "Experiencia cliente"}</span>
            <h2>{activeRoute.description}</h2>
          </div>
        </section>

        {children}
      </main>
    </div>
  );
}

function ModeSelector({ mode, onChange }: { mode: PlatformMode; onChange: (mode: PlatformMode) => void }) {
  return (
    <div className="mode-selector" aria-label="Selector de modo">
      <button className={mode === "admin" ? "active" : ""} onClick={() => onChange("admin")} type="button">
        Admin
      </button>
      <button className={mode === "client" ? "active" : ""} onClick={() => onChange("client")} type="button">
        Cliente
      </button>
    </div>
  );
}

function NavItem({
  active,
  compact,
  onClick,
  route
}: {
  active: boolean;
  compact?: boolean;
  onClick: () => void;
  route: NavigationItem;
}) {
  const Icon = iconRegistry[route.icon];

  return (
    <button className={active ? "side-nav__item active" : "side-nav__item"} onClick={onClick} type="button">
      <Icon size={compact ? 15 : 17} />
      <span>{route.label}</span>
    </button>
  );
}

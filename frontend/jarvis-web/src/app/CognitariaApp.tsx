import { AppShell } from "../layouts/AppShell";
import { AdminMode } from "../modes/admin/AdminMode";
import { ClientMode } from "../modes/client/ClientMode";
import { usePlatformNavigation } from "../shared/hooks/usePlatformNavigation";

export function CognitariaApp() {
  const { activeRoute, internalRoutes, mode, navigate, switchMode, visibleRoutes } = usePlatformNavigation();

  return (
    <AppShell
      activeRoute={activeRoute}
      internalRoutes={internalRoutes}
      mode={mode}
      onNavigate={navigate}
      onSwitchMode={switchMode}
      visibleRoutes={visibleRoutes}
    >
      {mode === "admin" ? <AdminMode route={activeRoute} /> : <ClientMode route={activeRoute} />}
    </AppShell>
  );
}

import { useEffect, useMemo, useState } from "react";
import { adminNavigation, clientNavigation } from "../services/platformSeed";
import type { NavigationItem, PlatformMode, RouteId } from "../types/platform";

const defaultRouteId: RouteId = "admin-dashboard";

function getRouteFromHash(hash: string, routes: NavigationItem[]) {
  const path = hash.replace(/^#/, "") || "/admin/dashboard";
  return routes.find((route) => route.path === path) || routes.find((route) => route.id === defaultRouteId) || routes[0];
}

export function usePlatformNavigation() {
  const routes = useMemo(() => [...adminNavigation, ...clientNavigation], []);
  const [activeRoute, setActiveRoute] = useState<NavigationItem>(() => getRouteFromHash(window.location.hash, routes));
  const mode = activeRoute.mode;
  const visibleRoutes = mode === "admin" ? adminNavigation.filter((route) => !route.internal) : clientNavigation;
  const internalRoutes = adminNavigation.filter((route) => route.internal);

  useEffect(() => {
    function handleHashChange() {
      setActiveRoute(getRouteFromHash(window.location.hash, routes));
    }

    window.addEventListener("hashchange", handleHashChange);
    return () => window.removeEventListener("hashchange", handleHashChange);
  }, [routes]);

  function navigate(route: NavigationItem) {
    window.location.hash = route.path;
    setActiveRoute(route);
  }

  function switchMode(nextMode: PlatformMode) {
    navigate(nextMode === "admin" ? adminNavigation[0] : clientNavigation[0]);
  }

  return {
    activeRoute,
    internalRoutes,
    mode,
    navigate,
    switchMode,
    visibleRoutes
  };
}

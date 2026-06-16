import {
  Bell,
  CheckCircle2,
  ChevronRight,
  Download,
  Eye,
  Filter,
  LockKeyhole,
  Menu,
  MoreHorizontal,
  Pencil,
  Plus,
  Search,
  ShieldCheck,
  UserCircle,
  X
} from "lucide-react";
import { type FormEvent, useEffect, useMemo, useState } from "react";
import { createAdminRecord, fetchAdminRecords } from "../api/coreApi";
import { MaximoNodeEventsView } from "../components/MaximoNodeEventsView";
import { adminModules, approvalQueue, operatingFlow, overviewMetrics, roles } from "./adminData";
import type { AdminModule, AdminModuleId, AdminRecord, AdminRole, FormField, PermissionAction, TableColumn } from "./types";

const actionLabels: Record<PermissionAction, string> = {
  view: "Ver",
  create: "Crear",
  edit: "Editar",
  approve: "Aprobar",
  export: "Exportar"
};

const moduleStatusCopy: Record<string, string> = {
  "En control": "good",
  Atencion: "warn",
  "Piloto activo": "good",
  "Carta pendiente": "warn",
  Discovery: "neutral",
  Agendada: "neutral",
  Completada: "good",
  "Notas pendientes": "warn",
  Legal: "warn",
  Firmada: "good",
  "Por aprobar": "warn",
  Activo: "good",
  Riesgo: "bad",
  Exitoso: "good",
  Online: "good",
  Stale: "warn",
  Simulado: "neutral",
  Info: "neutral",
  Alta: "bad",
  Procesado: "good",
  Abierto: "bad",
  Validada: "good",
  Pendiente: "warn",
  Alto: "bad",
  Medio: "warn",
  Bajo: "good",
  Accionable: "good",
  "En validacion": "warn",
  Implementado: "good"
};

function getAllowedActions(module: AdminModule, role: AdminRole) {
  return module.permissions.find((permission) => permission.role === role)?.actions || [];
}

function can(module: AdminModule, role: AdminRole, action: PermissionAction) {
  return getAllowedActions(module, role).includes(action);
}

function formatCell(value: string | number, column: TableColumn) {
  if (column.kind === "date") {
    return String(value);
  }
  if (column.kind === "score") {
    return `${value}%`;
  }
  return String(value);
}

function FieldControl({ field }: { field: FormField }) {
  if (field.type === "textarea") {
    return <textarea name={field.key} placeholder={field.placeholder || field.label} rows={4} />;
  }

  if (field.type === "select") {
    return (
      <select name={field.key} defaultValue="">
        <option value="" disabled>
          Seleccionar
        </option>
        {field.options?.map((option) => (
          <option key={option} value={option}>
            {option}
          </option>
        ))}
      </select>
    );
  }

  return <input name={field.key} type={field.type} placeholder={field.placeholder || field.label} />;
}

export function AdminDashboard() {
  const [selectedModuleId, setSelectedModuleId] = useState<AdminModuleId>("overview");
  const [selectedRole, setSelectedRole] = useState<AdminRole>("admin");
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);
  const [apiRecords, setApiRecords] = useState<AdminRecord[] | null>(null);
  const [isLoadingRecords, setIsLoadingRecords] = useState(false);
  const [recordsError, setRecordsError] = useState<string | null>(null);
  const [isSavingRecord, setIsSavingRecord] = useState(false);
  const [saveMessage, setSaveMessage] = useState<string | null>(null);

  const selectedModule = useMemo(
    () => adminModules.find((module) => module.id === selectedModuleId) || adminModules[0],
    [selectedModuleId]
  );

  const availableActions = getAllowedActions(selectedModule, selectedRole);
  const visibleRecords = apiRecords || selectedModule.records;

  useEffect(() => {
    let cancelled = false;
    setApiRecords(null);
    setRecordsError(null);
    setIsLoadingRecords(true);

    fetchAdminRecords(selectedModuleId)
      .then((records) => {
        if (!cancelled) {
          setApiRecords(records);
        }
      })
      .catch((error: unknown) => {
        if (!cancelled) {
          setRecordsError(error instanceof Error ? error.message : "No se pudo conectar con la API");
        }
      })
      .finally(() => {
        if (!cancelled) {
          setIsLoadingRecords(false);
        }
      });

    return () => {
      cancelled = true;
    };
  }, [selectedModuleId]);

  async function reloadSelectedModule(moduleId: AdminModuleId) {
    const records = await fetchAdminRecords(moduleId);
    setApiRecords(records);
  }

  async function handleCreateRecord(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSaveMessage(null);
    setIsSavingRecord(true);

    const formData = new FormData(event.currentTarget);
    const values = Object.fromEntries(
      Array.from(formData.entries()).map(([key, value]) => [key, String(value)])
    );

    try {
      await createAdminRecord(selectedModule.id, values);
      await reloadSelectedModule(selectedModule.id);
      event.currentTarget.reset();
      setSaveMessage("Registro creado desde API.");
    } catch (error) {
      setSaveMessage(error instanceof Error ? `No se pudo guardar: ${error.message}` : "No se pudo guardar.");
    } finally {
      setIsSavingRecord(false);
    }
  }

  return (
    <div className="admin-shell">
      <div className={isSidebarOpen ? "admin-backdrop show" : "admin-backdrop"} onClick={() => setIsSidebarOpen(false)} />

      <aside className={isSidebarOpen ? "admin-sidebar open" : "admin-sidebar"}>
        <div className="admin-brand">
          <div className="admin-brand__mark">C</div>
          <div>
            <strong>Cognitaria</strong>
            <span>Admin Console</span>
          </div>
        </div>

        <nav className="admin-nav" aria-label="Modulos administrativos">
          {adminModules.map((module) => {
            const Icon = module.icon;
            const isActive = module.id === selectedModule.id;
            return (
              <button
                className={isActive ? "admin-nav__item active" : "admin-nav__item"}
                key={module.id}
                onClick={() => {
                  setSelectedModuleId(module.id);
                  setIsSidebarOpen(false);
                }}
                type="button"
              >
                <Icon size={17} />
                <span>{module.label}</span>
                <ChevronRight size={15} />
              </button>
            );
          })}
        </nav>

        <div className="permission-summary">
          <div className="section-kicker">
            <ShieldCheck size={14} />
            Permisos activos
          </div>
          <strong>{roles.find((role) => role.id === selectedRole)?.label}</strong>
          <p>{roles.find((role) => role.id === selectedRole)?.description}</p>
          <div className="permission-chips">
            {availableActions.map((action) => (
              <span key={action}>{actionLabels[action]}</span>
            ))}
          </div>
        </div>
      </aside>

      <main className="admin-main">
        <header className="admin-topbar">
          <button className="icon-button admin-menu" onClick={() => setIsSidebarOpen(true)} type="button" aria-label="Abrir navegacion">
            <Menu size={18} />
          </button>

          <div className="admin-title">
            <span>Administracion</span>
            <h1>{selectedModule.label}</h1>
          </div>

          <div className="admin-tools">
            <label className="role-picker">
              <UserCircle size={16} />
              <select value={selectedRole} onChange={(event) => setSelectedRole(event.target.value as AdminRole)}>
                {roles.map((role) => (
                  <option key={role.id} value={role.id}>
                    {role.label}
                  </option>
                ))}
              </select>
            </label>
            <button className="icon-button" type="button" aria-label="Notificaciones">
              <Bell size={17} />
            </button>
          </div>
        </header>

        <section className="module-header">
          <div>
            <div className="module-route">{selectedModule.route}</div>
            <h2>{selectedModule.description}</h2>
          </div>
          <div className="module-meta">
            <span>Owner: {selectedModule.owner}</span>
            <span className={`risk risk-${selectedModule.risk.toLowerCase()}`}>Riesgo {selectedModule.risk}</span>
          </div>
        </section>

        <section className="metrics-grid" aria-label="Metricas principales">
          {(selectedModule.id === "overview" ? overviewMetrics : selectedModule.metrics).map((metric) => (
            <article className={`metric-card metric-card--${metric.tone}`} key={metric.label}>
              <span>{metric.label}</span>
              <strong>{metric.value}</strong>
              <small>{metric.delta}</small>
            </article>
          ))}
        </section>

        <section className="admin-layout">
          <div className="admin-primary">
            {selectedModule.id === "overview" && (
              <>
                <section className="flow-strip" aria-label="Flujo operativo">
                  {operatingFlow.map((item) => {
                    const Icon = item.icon;
                    return (
                      <div className="flow-step" key={item.label}>
                        <Icon size={18} />
                        <div>
                          <strong>{item.label}</strong>
                          <span>{item.value}</span>
                        </div>
                      </div>
                    );
                  })}
                </section>
                <MaximoNodeEventsView />
              </>
            )}

            <section className="data-panel">
              <div className="panel-toolbar">
                <div>
                  <h3>{selectedModule.id === "overview" ? "Salud por area" : `Gestion de ${selectedModule.label.toLowerCase()}`}</h3>
                  <span>
                    {isLoadingRecords
                      ? "Cargando registros..."
                      : `${visibleRecords.length} registros visibles segun permisos${apiRecords ? " desde API" : " con datos base"}.`}
                  </span>
                  {recordsError && <span className="api-error">API no disponible: usando datos mock.</span>}
                </div>
                <div className="toolbar-actions">
                  <label className="search-box">
                    <Search size={16} />
                    <input type="search" placeholder="Buscar" />
                  </label>
                  <button className="tool-button" type="button">
                    <Filter size={16} />
                    Filtros
                  </button>
                  <button className="tool-button" disabled={!can(selectedModule, selectedRole, "export")} type="button">
                    <Download size={16} />
                    Exportar
                  </button>
                </div>
              </div>

              <div className="table-wrap">
                <table className="admin-table">
                  <thead>
                    <tr>
                      {selectedModule.columns.map((column) => (
                        <th key={column.key}>{column.label}</th>
                      ))}
                      <th aria-label="Acciones" />
                    </tr>
                  </thead>
                  <tbody>
                    {visibleRecords.map((record) => (
                      <tr key={record.id}>
                        {selectedModule.columns.map((column) => {
                          const value = record[column.key];
                          const content = formatCell(value, column);
                          const tone = moduleStatusCopy[content] || "neutral";
                          return (
                            <td key={column.key}>
                              {column.kind === "status" ? (
                                <span className={`status-badge status-badge--${tone}`}>{content}</span>
                              ) : (
                                <span className={column.kind === "owner" ? "owner-cell" : ""}>{content}</span>
                              )}
                            </td>
                          );
                        })}
                        <td>
                          <div className="row-actions">
                            <button className="mini-button" type="button" aria-label="Ver">
                              <Eye size={15} />
                            </button>
                            <button className="mini-button" disabled={!can(selectedModule, selectedRole, "edit")} type="button" aria-label="Editar">
                              <Pencil size={15} />
                            </button>
                            <button className="mini-button" type="button" aria-label="Mas acciones">
                              <MoreHorizontal size={15} />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>
          </div>

          <aside className="admin-sidepanel">
            <section className="form-panel">
              <div className="panel-heading">
                <div>
                  <span>Formulario</span>
                  <h3>{selectedModule.formFields.length > 0 ? `Nuevo ${selectedModule.singular.toLowerCase()}` : "Resumen operativo"}</h3>
                </div>
                {can(selectedModule, selectedRole, "create") ? <Plus size={18} /> : <LockKeyhole size={18} />}
              </div>

              {selectedModule.formFields.length > 0 ? (
                <form className="admin-form" onSubmit={handleCreateRecord}>
                  {selectedModule.formFields.map((field) => (
                    <label key={field.key}>
                      <span>
                        {field.label}
                        {field.required ? " *" : ""}
                      </span>
                      <FieldControl field={field} />
                    </label>
                  ))}
                  <div className="form-actions">
                    <button className="secondary-button" type="button">
                      <X size={16} />
                      Cancelar
                    </button>
                    <button className="primary-button" disabled={!can(selectedModule, selectedRole, "create") || isSavingRecord} type="submit">
                      <CheckCircle2 size={16} />
                      {isSavingRecord ? "Guardando" : "Guardar"}
                    </button>
                  </div>
                  {saveMessage && <span className="form-message">{saveMessage}</span>}
                </form>
              ) : (
                <div className="empty-form">
                  <LayoutDashboardIcon />
                  <p>Selecciona un modulo operativo para crear o editar registros.</p>
                </div>
              )}
            </section>

            <section className="approvals-panel">
              <div className="panel-heading">
                <div>
                  <span>Gobernanza</span>
                  <h3>Cola de aprobacion</h3>
                </div>
                <ShieldCheck size={18} />
              </div>
              <div className="approval-list">
                {approvalQueue.map((item) => (
                  <article className="approval-item" key={item.id}>
                    <div>
                      <strong>{item.title}</strong>
                      <span>{item.module} - vence {item.due}</span>
                    </div>
                    <span className={`risk risk-${item.risk.toLowerCase()}`}>{item.risk}</span>
                  </article>
                ))}
              </div>
            </section>
          </aside>
        </section>
      </main>
    </div>
  );
}

function LayoutDashboardIcon() {
  return (
    <div className="empty-icon">
      <ShieldCheck size={22} />
    </div>
  );
}

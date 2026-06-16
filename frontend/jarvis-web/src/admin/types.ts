import type { LucideIcon } from "lucide-react";

export type AdminModuleId =
  | "overview"
  | "clients"
  | "interviews"
  | "intentLetters"
  | "pilots"
  | "devices"
  | "events"
  | "evidence"
  | "learnings";

export type AdminRole = "admin" | "operations" | "commercial" | "research" | "auditor";
export type PermissionAction = "view" | "create" | "edit" | "approve" | "export";
export type FieldType = "text" | "email" | "date" | "select" | "textarea" | "number";

export interface RoleOption {
  id: AdminRole;
  label: string;
  description: string;
}

export interface PermissionRule {
  role: AdminRole;
  actions: PermissionAction[];
}

export interface AdminMetric {
  label: string;
  value: string;
  delta: string;
  tone: "good" | "warn" | "bad" | "neutral";
}

export interface TableColumn {
  key: string;
  label: string;
  kind?: "status" | "date" | "owner" | "score";
}

export interface FormField {
  key: string;
  label: string;
  type: FieldType;
  placeholder?: string;
  options?: string[];
  required?: boolean;
}

export interface AdminRecord {
  id: string;
  [key: string]: string | number;
}

export interface AdminModule {
  id: AdminModuleId;
  label: string;
  singular: string;
  description: string;
  icon: LucideIcon;
  route: string;
  owner: string;
  risk: "Bajo" | "Medio" | "Alto";
  permissions: PermissionRule[];
  metrics: AdminMetric[];
  columns: TableColumn[];
  records: AdminRecord[];
  formFields: FormField[];
}

import type { Project } from "../types/metadata";

export type Severity = "ERROR" | "WARNING" | "INFO";

export interface ValidationIssue {
  severity: Severity;
  path: string;
  code: string;
  message: string;
}

export interface ValidationResponse {
  valid: boolean;
  issues: ValidationIssue[];
}

export interface ProjectSummary {
  id: string;
  name: string;
}

export interface EnumCatalog {
  [name: string]: string[];
}

export interface ApiError extends Error {
  status: number;
  error?: string;
  issues?: ValidationIssue[];
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(path, init);
  if (!response.ok) {
    const body = await response.json().catch(() => null);
    const err = new Error(
      (body && (body.message as string)) || `Request failed: ${response.status}`,
    ) as ApiError;
    err.status = response.status;
    if (body) {
      err.error = body.error as string;
      err.issues = body.issues as ValidationIssue[];
    }
    throw err;
  }
  return (await response.json()) as T;
}

export async function listProjects(): Promise<ProjectSummary[]> {
  return request<ProjectSummary[]>("/api/projects");
}

export async function getProject(id: string): Promise<Project> {
  return request<Project>(`/api/projects/${encodeURIComponent(id)}`);
}

export async function saveProject(id: string, project: Project): Promise<Project> {
  return request<Project>(`/api/projects/${encodeURIComponent(id)}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(project),
  });
}

export async function deleteProject(id: string): Promise<void> {
  const response = await fetch(`/api/projects/${encodeURIComponent(id)}`, {
    method: "DELETE",
  });
  if (!response.ok) {
    throw new Error(`Delete failed: ${response.status}`);
  }
}

export async function defaultProject(): Promise<Project> {
  return request<Project>("/api/projects/default", { method: "POST" });
}

export async function validateProject(project: Project): Promise<ValidationResponse> {
  return request<ValidationResponse>("/api/projects/validate", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(project),
  });
}

export async function fetchEnums(): Promise<EnumCatalog> {
  return request<EnumCatalog>("/api/meta/enums");
}

export async function generateProject(project: Project): Promise<Blob> {
  const response = await fetch("/api/projects/generate", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(project),
  });
  if (!response.ok) {
    const body = await response.json().catch(() => null);
    const err = new Error(
      (body && (body.message as string)) || `Generation failed: ${response.status}`,
    ) as ApiError;
    err.status = response.status;
    if (body) {
      err.error = body.error as string;
      err.issues = body.issues as ValidationIssue[];
    }
    throw err;
  }
  return response.blob();
}

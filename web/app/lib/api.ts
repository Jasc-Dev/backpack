/**
 * Typed client for the Backpack Spring Boot API (see ../../api).
 *
 * Kept deliberately small and dependency-free: a thin fetch wrapper plus
 * the response shapes the UI needs. As `api/` grows real endpoints in
 * later roadmap phases, extend this file rather than calling `fetch`
 * directly from routes/components.
 */

export interface NoteSummary {
  id: string;
  title: string;
  path: string;
  updatedAt: string;
  tags: string[];
}

export interface NoteDetail extends NoteSummary {
  content: string;
  outboundLinks: string[];
  backlinks: string[];
}

export interface HealthStatus {
  status: string;
}

function apiBaseUrl(): string {
  return process.env.API_BASE_URL ?? "http://localhost:8080";
}

async function apiFetch<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${apiBaseUrl()}${path}`, {
    headers: { "Content-Type": "application/json" },
    ...init,
  });
  if (!res.ok) {
    throw new Error(`API request to ${path} failed: ${res.status} ${res.statusText}`);
  }
  return (await res.json()) as T;
}

export const api = {
  health: () => apiFetch<HealthStatus>("/actuator/health"),
  listNotes: () => apiFetch<NoteSummary[]>("/api/notes"),
  getNote: (id: string) => apiFetch<NoteDetail>(`/api/notes/${id}`),
  search: (query: string) =>
    apiFetch<NoteSummary[]>(`/api/search?q=${encodeURIComponent(query)}`),
};

/**
 * Cliente HTTP único para la API de Spring Boot.
 * Centraliza la URL base, el token de sesión (CU001) y la traducción de errores.
 */

const configuredBaseUrl = process.env.NEXT_PUBLIC_API_BASE_URL?.trim();
export const API_BASE_URL = (configuredBaseUrl || "http://localhost:8080/api").replace(/\/$/, "");

const SESSION_KEY = "capital-humano-session";
export const SESSION_EXPIRED_EVENT = "capital-humano:session-expired";

export type Session = { token: string; usuario: string; tipoUsuario: string };

export function getSession(): Session | null {
  if (typeof window === "undefined") return null;
  try {
    const raw = window.localStorage.getItem(SESSION_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as Partial<Session>;
    if (!parsed?.token) return null;
    return { token: parsed.token, usuario: parsed.usuario ?? "", tipoUsuario: parsed.tipoUsuario ?? "" };
  } catch {
    return null;
  }
}

export function saveSession(session: Session): void {
  if (typeof window === "undefined") return;
  window.localStorage.setItem(SESSION_KEY, JSON.stringify(session));
}

export function clearSession(): void {
  if (typeof window === "undefined") return;
  window.localStorage.removeItem(SESSION_KEY);
}

/** Error de la API con el mensaje o la lista de errores tal como los devuelve el backend. */
export class ApiError extends Error {
  readonly status: number;
  readonly errores: string[];

  constructor(status: number, message: string, errores: string[] = []) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.errores = errores;
  }

  /** Texto listo para mostrar: cada error de validación en su línea, o el mensaje único. */
  get detalle(): string {
    return this.errores.length ? this.errores.join(" ") : this.message;
  }
}

type RequestOptions = {
  method?: "GET" | "POST" | "PUT" | "DELETE";
  body?: unknown;
  headers?: HeadersInit;
  /** false para /auth/** y /cuestionarios/**, que no usan token. */
  auth?: boolean;
};

function extractErrores(payload: unknown): string[] {
  if (typeof payload === "object" && payload !== null && "errores" in payload) {
    const value = (payload as { errores: unknown }).errores;
    if (Array.isArray(value)) return value.map((item) => String(item));
  }
  return [];
}

function extractMessage(payload: unknown, status: number): string {
  if (typeof payload === "object" && payload !== null) {
    for (const key of ["mensaje", "message", "error"]) {
      const value = (payload as Record<string, unknown>)[key];
      if (typeof value === "string" && value.trim()) return value;
    }
  }
  if (typeof payload === "string" && payload.trim()) return payload;
  return `La API respondió con estado ${status}.`;
}

async function toApiError(response: Response): Promise<ApiError> {
  const raw = await response.text();
  let payload: unknown = null;
  if (raw) {
    try {
      payload = JSON.parse(raw);
    } catch {
      payload = raw;
    }
  }
  return new ApiError(response.status, extractMessage(payload, response.status), extractErrores(payload));
}

async function request(path: string, options: RequestOptions = {}): Promise<Response> {
  if (!path.startsWith("/")) throw new Error("La ruta de la API debe comenzar con '/'.");

  const headers = new Headers(options.headers);
  headers.set("Accept", "application/json");

  let body: BodyInit | undefined;
  if (options.body instanceof FormData) {
    body = options.body;
  } else if (options.body !== undefined) {
    headers.set("Content-Type", "application/json");
    body = JSON.stringify(options.body);
  }

  const session = getSession();
  if (options.auth !== false && session?.token) {
    headers.set("Authorization", `Bearer ${session.token}`);
  }

  let response: Response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      method: options.method ?? (body ? "POST" : "GET"),
      headers,
      body,
      cache: "no-store",
    });
  } catch {
    throw new ApiError(0, "No se pudo conectar con el servidor. Verificá que el backend esté iniciado.");
  }

  if (!response.ok) {
    const error = await toApiError(response);
    if (response.status === 401 && options.auth !== false) {
      clearSession();
      if (typeof window !== "undefined") window.dispatchEvent(new Event(SESSION_EXPIRED_EVENT));
    }
    throw error;
  }

  return response;
}

export async function apiJson<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const response = await request(path, options);
  if (response.status === 204) return undefined as T;
  const raw = await response.text();
  return (raw ? JSON.parse(raw) : undefined) as T;
}

/** Para altas, modificaciones y bajas: el backend responde 201/200 sin cuerpo. */
export async function apiSend(path: string, options: RequestOptions = {}): Promise<void> {
  await request(path, options);
}

export async function apiUpload<T>(path: string, file: File, fieldName = "archivo"): Promise<T> {
  const formData = new FormData();
  formData.append(fieldName, file);
  return apiJson<T>(path, { method: "POST", body: formData });
}

export async function apiBlob(
  path: string,
  options: RequestOptions = {},
): Promise<{ blob: Blob; filename: string }> {
  const response = await request(path, options);
  const disposition = response.headers.get("Content-Disposition") ?? "";
  const match = /filename="?([^";]+)"?/i.exec(disposition);
  return {
    blob: await response.blob(),
    filename: match ? decodeURIComponent(match[1]) : "archivo.xls",
  };
}

/** Descarga un blob en el navegador conservando el nombre que define el backend. */
export function downloadBlob(blob: Blob, filename: string): void {
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement("a");
  anchor.href = url;
  anchor.download = filename;
  anchor.click();
  URL.revokeObjectURL(url);
}

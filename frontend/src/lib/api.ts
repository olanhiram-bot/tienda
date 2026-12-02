import type { ApiErrorBody, CampoError } from '../types'

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '/api'
const TOKEN_KEY = 'tienda.token'

export class ApiError extends Error {
  status: number
  code: string
  details: CampoError[]

  constructor(status: number, code: string, message: string, details: CampoError[] = []) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.code = code
    this.details = details
  }

  get esValidacion(): boolean {
    return this.status === 400 && this.details.length > 0
  }
}

type Opciones = {
  method?: string
  body?: unknown
  auth?: boolean
}

async function request<T>(path: string, opciones: Opciones = {}): Promise<T> {
  const { method = 'GET', body, auth = true } = opciones

  const headers: Record<string, string> = {}
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  if (auth) {
    const token = localStorage.getItem(TOKEN_KEY)
    if (token) headers['Authorization'] = `Bearer ${token}`
  }

  let res: Response
  try {
    res = await fetch(`${API_BASE}${path}`, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError(0, 'SIN_CONEXION', 'No se pudo conectar con el servidor')
  }

  if (res.status === 204) {
    return undefined as T
  }

  const texto = await res.text()
  const data = texto ? (JSON.parse(texto) as unknown) : null

  if (!res.ok) {
    const cuerpo = (data ?? {}) as Partial<ApiErrorBody>
    if (res.status === 401 && auth) {
      window.dispatchEvent(new CustomEvent('auth:expirada'))
    }
    throw new ApiError(
      res.status,
      cuerpo.error ?? 'ERROR',
      cuerpo.message ?? `Error ${res.status}`,
      cuerpo.details ?? [],
    )
  }

  return data as T
}

/**
 * Sube un archivo con multipart. No fija Content-Type: el navegador agrega el
 * boundary que corresponde.
 */
export async function subirArchivo<T>(path: string, archivo: File): Promise<T> {
  const datos = new FormData()
  datos.append('archivo', archivo)

  const token = localStorage.getItem(TOKEN_KEY)
  const headers: Record<string, string> = {}
  if (token) headers['Authorization'] = `Bearer ${token}`

  const res = await fetch(`${API_BASE}${path}`, { method: 'POST', headers, body: datos })

  const texto = await res.text()
  const cuerpo = texto ? (JSON.parse(texto) as unknown) : null

  if (!res.ok) {
    const err = (cuerpo ?? {}) as Partial<ApiErrorBody>
    if (res.status === 401) window.dispatchEvent(new CustomEvent('auth:expirada'))
    throw new ApiError(res.status, err.error ?? 'ERROR', err.message ?? `Error ${res.status}`)
  }

  return cuerpo as T
}

export const api = {
  get: <T>(path: string, auth = true) => request<T>(path, { auth }),
  post: <T>(path: string, body?: unknown, auth = true) =>
    request<T>(path, { method: 'POST', body, auth }),
  put: <T>(path: string, body?: unknown) => request<T>(path, { method: 'PUT', body }),
  delete: <T>(path: string) => request<T>(path, { method: 'DELETE' }),
}

export type Rol = 'USER' | 'ADMIN'

export interface Perfil {
  id: number
  email: string
  nombre: string
  rol: Rol
}

export interface AuthResponse {
  token: string
  tipo: string
  expiraEnEpochSegundos: number
  perfil: Perfil
}

export interface Categoria {
  id: number
  nombre: string
  slug: string
}

export interface Producto {
  id: number
  nombre: string
  descripcion?: string
  precio: number
  stock: number
  activo: boolean
  imagenUrl?: string
  categoriaId?: number
  categoriaNombre?: string
  creadoEn: string
  actualizadoEn: string
}

export interface ProductoPayload {
  nombre: string
  descripcion: string | null
  precio: number
  stock: number
  activo: boolean
  categoriaId: number | null
  imagenUrl: string | null
}

export interface Pagina<T> {
  contenido: T[]
  pagina: number
  tamanio: number
  totalElementos: number
  totalPaginas: number
}

export interface CampoError {
  campo: string
  mensaje: string
}

export interface ApiErrorBody {
  status: number
  error: string
  message: string
  path: string
  details?: CampoError[]
}

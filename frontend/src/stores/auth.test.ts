import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { api, ApiError } from '../lib/api'
import { useAuthStore } from './auth'

vi.mock('../lib/api', () => ({
  api: { post: vi.fn(), get: vi.fn() },
  ApiError: class ApiError extends Error {
    status: number
    code: string
    details: unknown[] = []
    constructor(status = 0, code = 'ERROR', message = '') {
      super(message)
      this.status = status
      this.code = code
    }
  },
}))

const respuestaLogin = {
  token: 'token-de-prueba',
  tipo: 'Bearer',
  expiraEnEpochSegundos: 1800000000,
  perfil: { id: 1, email: 'admin@tienda.local', nombre: 'Admin Demo', rol: 'ADMIN' as const },
}

describe('store de autenticacion', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
    vi.clearAllMocks()
  })

  it('arranca sin sesion', () => {
    const auth = useAuthStore()

    expect(auth.autenticado).toBe(false)
    expect(auth.esAdmin).toBe(false)
  })

  it('guarda el token y el perfil al iniciar sesion', async () => {
    vi.mocked(api.post).mockResolvedValue(respuestaLogin)
    const auth = useAuthStore()

    const ok = await auth.login('admin@tienda.local', 'admin1234')

    expect(ok).toBe(true)
    expect(auth.autenticado).toBe(true)
    expect(auth.esAdmin).toBe(true)
    expect(localStorage.getItem('tienda.token')).toBe('token-de-prueba')
    expect(JSON.parse(localStorage.getItem('tienda.perfil')!).email).toBe('admin@tienda.local')
  })

  it('guarda el error y no abre sesion si el login falla', async () => {
    vi.mocked(api.post).mockRejectedValue(
      new (ApiError as unknown as new (s: number, c: string, m: string) => Error)(
        401,
        'NO_AUTENTICADO',
        'Credenciales invalidas',
      ),
    )
    const auth = useAuthStore()

    const ok = await auth.login('admin@tienda.local', 'mal')

    expect(ok).toBe(false)
    expect(auth.autenticado).toBe(false)
    expect(auth.error).toBe('Credenciales invalidas')
  })

  it('reconoce a un usuario comun como no administrador', async () => {
    vi.mocked(api.post).mockResolvedValue({
      ...respuestaLogin,
      perfil: { ...respuestaLogin.perfil, rol: 'USER' as const },
    })
    const auth = useAuthStore()

    await auth.login('juan@test.com', 'secret12345')

    expect(auth.autenticado).toBe(true)
    expect(auth.esAdmin).toBe(false)
  })

  it('limpia la sesion al cerrar', async () => {
    vi.mocked(api.post).mockResolvedValue(respuestaLogin)
    const auth = useAuthStore()
    await auth.login('admin@tienda.local', 'admin1234')

    auth.logout()

    expect(auth.autenticado).toBe(false)
    expect(auth.perfil).toBeNull()
    expect(localStorage.getItem('tienda.token')).toBeNull()
    expect(localStorage.getItem('tienda.perfil')).toBeNull()
  })

  it('mantiene la sesion al recargar la pagina', () => {
    localStorage.setItem('tienda.token', 'guardado')
    localStorage.setItem(
      'tienda.perfil',
      JSON.stringify({ id: 1, email: 'a@b.c', nombre: 'A', rol: 'ADMIN' }),
    )

    const auth = useAuthStore()

    expect(auth.autenticado).toBe(true)
    expect(auth.esAdmin).toBe(true)
  })

  it('descarta un perfil guardado que no es JSON valido', () => {
    localStorage.setItem('tienda.perfil', '{roto')

    const auth = useAuthStore()

    expect(auth.perfil).toBeNull()
  })
})

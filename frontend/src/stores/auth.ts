import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { api, ApiError } from '../lib/api'
import type { AuthResponse, Perfil } from '../types'

const TOKEN_KEY = 'tienda.token'
const PERFIL_KEY = 'tienda.perfil'

function leerPerfil(): Perfil | null {
  const raw = localStorage.getItem(PERFIL_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw) as Perfil
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem(TOKEN_KEY))
  const perfil = ref<Perfil | null>(leerPerfil())
  const error = ref<string | null>(null)
  const cargando = ref(false)

  const autenticado = computed(() => token.value !== null)
  const esAdmin = computed(() => perfil.value?.rol === 'ADMIN')

  function guardarSesion(resp: AuthResponse) {
    token.value = resp.token
    perfil.value = resp.perfil
    localStorage.setItem(TOKEN_KEY, resp.token)
    localStorage.setItem(PERFIL_KEY, JSON.stringify(resp.perfil))
  }

  function limpiar() {
    token.value = null
    perfil.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(PERFIL_KEY)
  }

  async function login(email: string, password: string): Promise<boolean> {
    cargando.value = true
    error.value = null
    try {
      const resp = await api.post<AuthResponse>('/auth/login', { email, password }, false)
      guardarSesion(resp)
      return true
    } catch (e) {
      error.value = e instanceof ApiError ? e.message : 'Error inesperado'
      return false
    } finally {
      cargando.value = false
    }
  }

  async function registro(email: string, password: string, nombre: string): Promise<boolean> {
    cargando.value = true
    error.value = null
    try {
      const resp = await api.post<AuthResponse>('/auth/register', { email, password, nombre }, false)
      guardarSesion(resp)
      return true
    } catch (e) {
      error.value = e instanceof ApiError ? e.message : 'Error inesperado'
      return false
    } finally {
      cargando.value = false
    }
  }

  async function refrescarPerfil() {
    if (!token.value) return
    try {
      perfil.value = await api.get<Perfil>('/auth/me')
      localStorage.setItem(PERFIL_KEY, JSON.stringify(perfil.value))
    } catch {
      limpiar()
    }
  }

  function logout() {
    limpiar()
  }

  return {
    token,
    perfil,
    error,
    cargando,
    autenticado,
    esAdmin,
    login,
    registro,
    refrescarPerfil,
    logout,
  }
})

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const menuAbierto = ref(false)

function salir() {
  auth.logout()
  menuAbierto.value = false
  router.push({ name: 'productos' })
}

const iniciales = () => {
  const nombre = auth.perfil?.nombre ?? '?'
  return nombre
    .split(' ')
    .slice(0, 2)
    .map((p) => p.charAt(0).toUpperCase())
    .join('')
}
</script>

<template>
  <header class="sticky top-0 z-30 border-b border-slate-200 bg-white/90 backdrop-blur">
    <div class="mx-auto flex h-16 max-w-6xl items-center justify-between px-4">
      <RouterLink :to="{ name: 'productos' }" class="flex items-center gap-2.5">
        <span
          class="grid size-9 place-items-center rounded-xl bg-marca-600 text-sm font-bold text-white shadow-sm"
        >
          T
        </span>
        <span class="text-lg font-semibold tracking-tight text-slate-900">Tienda</span>
      </RouterLink>

      <div class="flex items-center gap-2">
        <RouterLink
          v-if="auth.esAdmin"
          :to="{ name: 'categorias' }"
          class="hidden rounded-lg px-3 py-2 text-sm font-medium text-slate-600 transition hover:bg-slate-100 sm:block"
          active-class="bg-slate-100 text-slate-900"
        >
          Categorías
        </RouterLink>

        <template v-if="auth.autenticado">
          <div class="relative">
            <button
              type="button"
              class="flex items-center gap-2 rounded-lg px-2 py-1.5 text-sm font-medium text-slate-600 transition hover:bg-slate-100"
              @click="menuAbierto = !menuAbierto"
            >
              <span
                class="grid size-8 place-items-center rounded-full bg-marca-100 text-xs font-bold text-marca-700"
              >
                {{ iniciales() }}
              </span>
              <span class="hidden sm:inline">{{ auth.perfil?.nombre }}</span>
              <svg class="size-4 text-slate-400" viewBox="0 0 20 20" fill="currentColor">
                <path
                  fill-rule="evenodd"
                  d="M5.23 7.21a.75.75 0 011.06.02L10 11.17l3.71-3.94a.75.75 0 111.08 1.04l-4.25 4.5a.75.75 0 01-1.08 0l-4.25-4.5a.75.75 0 01.02-1.06z"
                  clip-rule="evenodd"
                />
              </svg>
            </button>

            <div
              v-if="menuAbierto"
              class="absolute right-0 mt-1 w-56 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-lg"
              @mouseleave="menuAbierto = false"
            >
              <div class="border-b border-slate-100 px-3 py-2.5">
                <p class="truncate text-sm font-medium text-slate-800">{{ auth.perfil?.email }}</p>
                <p class="text-xs text-slate-400">
                  {{ auth.perfil?.rol === 'ADMIN' ? 'Administrador' : 'Usuario' }}
                </p>
              </div>
              <button
                type="button"
                class="w-full px-3 py-2 text-left text-sm text-red-600 transition hover:bg-red-50"
                @click="salir"
              >
                Cerrar sesión
              </button>
            </div>
          </div>
        </template>

        <template v-else>
          <RouterLink
            :to="{ name: 'login' }"
            class="rounded-lg px-3 py-2 text-sm font-medium text-slate-600 transition hover:bg-slate-100"
          >
            Ingresar
          </RouterLink>
          <RouterLink
            :to="{ name: 'registro' }"
            class="rounded-lg bg-marca-600 px-3.5 py-2 text-sm font-medium text-white shadow-sm transition hover:bg-marca-700"
          >
            Crear cuenta
          </RouterLink>
        </template>
      </div>
    </div>
  </header>
</template>

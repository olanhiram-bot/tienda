<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()

const nombre = ref('')
const email = ref('')
const password = ref('')

async function enviar() {
  const ok = await auth.registro(email.value, password.value, nombre.value)
  if (ok) {
    await router.push({ name: 'productos' })
  }
}
</script>

<template>
  <div class="mx-auto mt-8 max-w-sm">
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <h1 class="text-xl font-semibold tracking-tight text-slate-900">Crear cuenta</h1>
      <p class="mt-1 text-sm text-slate-500">
        Las cuentas nuevas se crean con rol de usuario (lectura del catálogo).
      </p>

      <form class="mt-6 space-y-4" @submit.prevent="enviar">
        <div>
          <label for="nombre" class="mb-1 block text-sm font-medium text-slate-700">Nombre</label>
          <input
            id="nombre"
            v-model="nombre"
            type="text"
            required
            maxlength="120"
            autocomplete="name"
            class="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none transition focus:border-marca-500 focus:ring-2 focus:ring-marca-100"
          />
        </div>

        <div>
          <label for="email" class="mb-1 block text-sm font-medium text-slate-700">Email</label>
          <input
            id="email"
            v-model="email"
            type="email"
            required
            autocomplete="email"
            class="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none transition focus:border-marca-500 focus:ring-2 focus:ring-marca-100"
          />
        </div>

        <div>
          <label for="password" class="mb-1 block text-sm font-medium text-slate-700">
            Contraseña
          </label>
          <input
            id="password"
            v-model="password"
            type="password"
            required
            minlength="8"
            maxlength="72"
            autocomplete="new-password"
            class="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none transition focus:border-marca-500 focus:ring-2 focus:ring-marca-100"
          />
          <p class="mt-1 text-xs text-slate-400">Mínimo 8 caracteres.</p>
        </div>

        <p v-if="auth.error" class="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">
          {{ auth.error }}
        </p>

        <button
          type="submit"
          :disabled="auth.cargando"
          class="w-full rounded-lg bg-marca-600 py-2.5 text-sm font-medium text-white shadow-sm transition hover:bg-marca-700 disabled:opacity-60"
        >
          {{ auth.cargando ? 'Creando…' : 'Crear cuenta' }}
        </button>
      </form>

      <p class="mt-5 text-center text-sm text-slate-500">
        ¿Ya tenés cuenta?
        <RouterLink :to="{ name: 'login' }" class="font-medium text-marca-600 hover:underline">
          Ingresar
        </RouterLink>
      </p>
    </div>
  </div>
</template>

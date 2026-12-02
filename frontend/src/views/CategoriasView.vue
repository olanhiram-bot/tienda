<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api, ApiError } from '../lib/api'
import type { Categoria } from '../types'

const categorias = ref<Categoria[]>([])
const cargando = ref(true)
const error = ref<string | null>(null)
const aviso = ref<string | null>(null)

const nuevoNombre = ref('')
const creando = ref(false)
const errorNuevo = ref<string | null>(null)

const editandoId = ref<number | null>(null)
const nombreEdicion = ref('')
const guardando = ref(false)
const errorEdicion = ref<string | null>(null)

function avisar(texto: string) {
  aviso.value = texto
  setTimeout(() => (aviso.value = null), 2600)
}

async function cargar() {
  cargando.value = true
  error.value = null
  try {
    categorias.value = await api.get<Categoria[]>('/categorias', false)
  } catch (e) {
    error.value = e instanceof ApiError ? e.message : 'No se pudieron cargar las categorías'
    categorias.value = []
  } finally {
    cargando.value = false
  }
}

async function crear() {
  const nombre = nuevoNombre.value.trim()
  if (!nombre || creando.value) return
  creando.value = true
  errorNuevo.value = null
  try {
    const creada = await api.post<Categoria>('/categorias', { nombre })
    categorias.value.push(creada)
    categorias.value.sort((a, b) => a.nombre.localeCompare(b.nombre))
    nuevoNombre.value = ''
    avisar('Categoría creada')
  } catch (e) {
    errorNuevo.value = e instanceof ApiError ? e.message : 'No se pudo crear'
  } finally {
    creando.value = false
  }
}

function empezarEdicion(categoria: Categoria) {
  editandoId.value = categoria.id
  nombreEdicion.value = categoria.nombre
  errorEdicion.value = null
}

function cancelarEdicion() {
  editandoId.value = null
  nombreEdicion.value = ''
  errorEdicion.value = null
}

async function guardarEdicion(categoria: Categoria) {
  const nombre = nombreEdicion.value.trim()
  if (!nombre || guardando.value) return
  guardando.value = true
  errorEdicion.value = null
  try {
    const actualizada = await api.put<Categoria>(`/categorias/${categoria.id}`, { nombre })
    const indice = categorias.value.findIndex((c) => c.id === categoria.id)
    if (indice >= 0) categorias.value[indice] = actualizada
    categorias.value.sort((a, b) => a.nombre.localeCompare(b.nombre))
    cancelarEdicion()
    avisar('Categoría actualizada')
  } catch (e) {
    errorEdicion.value = e instanceof ApiError ? e.message : 'No se pudo actualizar'
  } finally {
    guardando.value = false
  }
}

async function eliminar(categoria: Categoria) {
  if (!confirm(`¿Borrar la categoría "${categoria.nombre}"? Sus productos quedan sin categoría.`)) {
    return
  }
  try {
    await api.delete<void>(`/categorias/${categoria.id}`)
    categorias.value = categorias.value.filter((c) => c.id !== categoria.id)
    if (editandoId.value === categoria.id) cancelarEdicion()
    avisar('Categoría eliminada')
  } catch (e) {
    avisar(e instanceof ApiError ? e.message : 'No se pudo eliminar')
  }
}

onMounted(() => {
  void cargar()
})
</script>

<template>
  <div class="mx-auto max-w-2xl">
    <div class="flex flex-wrap items-end justify-between gap-3">
      <div>
        <h1 class="text-2xl font-semibold tracking-tight text-slate-900">Categorías</h1>
        <p class="mt-1 text-sm text-slate-500">
          {{ categorias.length }} categoría{{ categorias.length === 1 ? '' : 's' }}
        </p>
      </div>
      <RouterLink
        :to="{ name: 'productos' }"
        class="text-sm font-medium text-marca-600 hover:underline"
      >
        Volver al catálogo
      </RouterLink>
    </div>

    <!-- Alta -->
    <form class="mt-6 flex gap-2" @submit.prevent="crear">
      <input
        v-model="nuevoNombre"
        type="text"
        maxlength="120"
        placeholder="Nueva categoría…"
        class="flex-1 rounded-lg border px-3 py-2 text-sm outline-none transition focus:ring-2"
        :class="
          errorNuevo
            ? 'border-red-400 focus:ring-red-100'
            : 'border-slate-300 focus:border-marca-500 focus:ring-marca-100'
        "
      />
      <button
        type="submit"
        :disabled="creando || !nuevoNombre.trim()"
        class="rounded-lg bg-marca-600 px-4 py-2 text-sm font-medium text-white shadow-sm transition hover:bg-marca-700 disabled:opacity-50"
      >
        {{ creando ? 'Creando…' : 'Agregar' }}
      </button>
    </form>
    <p v-if="errorNuevo" class="mt-2 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">
      {{ errorNuevo }}
    </p>

    <Transition name="fade">
      <p
        v-if="aviso"
        class="fixed bottom-6 left-1/2 z-40 -translate-x-1/2 rounded-lg bg-slate-900 px-4 py-2.5 text-sm text-white shadow-lg"
      >
        {{ aviso }}
      </p>
    </Transition>

    <!-- Contenido -->
    <div v-if="cargando" class="mt-6 space-y-2">
      <div
        v-for="i in 4"
        :key="i"
        class="h-14 animate-pulse rounded-xl border border-slate-200 bg-white"
      />
    </div>

    <div v-else-if="error" class="mt-6 rounded-xl border border-red-200 bg-red-50 p-6 text-center">
      <p class="text-sm font-medium text-red-700">{{ error }}</p>
      <button
        type="button"
        class="mt-3 rounded-lg bg-white px-3 py-1.5 text-sm font-medium text-red-700 shadow-sm ring-1 ring-red-200 transition hover:bg-red-100"
        @click="cargar"
      >
        Reintentar
      </button>
    </div>

    <div
      v-else-if="categorias.length === 0"
      class="mt-6 rounded-xl border border-dashed border-slate-300 bg-white p-10 text-center"
    >
      <p class="text-sm font-medium text-slate-700">Todavía no hay categorías</p>
      <p class="mt-1 text-sm text-slate-400">Agregá la primera con el campo de arriba.</p>
    </div>

    <ul v-else class="mt-6 space-y-2">
      <li
        v-for="categoria in categorias"
        :key="categoria.id"
        class="group rounded-xl border border-slate-200 bg-white px-4 py-3"
      >
        <div v-if="editandoId === categoria.id" class="space-y-2">
          <div class="flex gap-2">
            <input
              v-model="nombreEdicion"
              type="text"
              maxlength="120"
              class="flex-1 rounded-lg border border-slate-300 px-3 py-1.5 text-sm outline-none transition focus:border-marca-500 focus:ring-2 focus:ring-marca-100"
              @keyup.enter="guardarEdicion(categoria)"
              @keyup.esc="cancelarEdicion"
            />
            <button
              type="button"
              :disabled="guardando || !nombreEdicion.trim()"
              class="rounded-lg bg-marca-600 px-3 py-1.5 text-sm font-medium text-white transition hover:bg-marca-700 disabled:opacity-50"
              @click="guardarEdicion(categoria)"
            >
              {{ guardando ? '…' : 'Guardar' }}
            </button>
            <button
              type="button"
              class="rounded-lg px-3 py-1.5 text-sm font-medium text-slate-600 transition hover:bg-slate-100"
              @click="cancelarEdicion"
            >
              Cancelar
            </button>
          </div>
          <p v-if="errorEdicion" class="text-xs text-red-600">{{ errorEdicion }}</p>
        </div>

        <div v-else class="flex items-center justify-between gap-3">
          <div class="min-w-0">
            <p class="truncate font-medium text-slate-900">{{ categoria.nombre }}</p>
            <p class="truncate text-xs text-slate-400">/{{ categoria.slug }}</p>
          </div>
          <div class="flex shrink-0 gap-1">
            <button
              type="button"
              class="rounded-md px-2 py-1 text-xs font-medium text-slate-600 transition hover:bg-slate-100"
              @click="empezarEdicion(categoria)"
            >
              Renombrar
            </button>
            <button
              type="button"
              class="rounded-md px-2 py-1 text-xs font-medium text-red-600 transition hover:bg-red-50"
              @click="eliminar(categoria)"
            >
              Borrar
            </button>
          </div>
        </div>
      </li>
    </ul>
  </div>
</template>

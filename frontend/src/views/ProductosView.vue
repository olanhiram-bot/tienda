<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import Paginacion from '../components/Paginacion.vue'
import ProductoCard from '../components/ProductoCard.vue'
import ProductoForm from '../components/ProductoForm.vue'
import { api, ApiError } from '../lib/api'
import { debounce } from '../lib/format'
import { useAuthStore } from '../stores/auth'
import type { Categoria, Pagina, Producto } from '../types'

const auth = useAuthStore()

const productos = ref<Producto[]>([])
const categorias = ref<Categoria[]>([])

const cargando = ref(true)
const error = ref<string | null>(null)

const busqueda = ref('')
const categoriaId = ref<number | null>(null)
const soloActivos = ref(false)
const pagina = ref(0)
const tamanio = ref(12)
const totalPaginas = ref(0)
const totalElementos = ref(0)

const modalAbierto = ref(false)
const productoEnEdicion = ref<Producto | null>(null)
const mensaje = ref<string | null>(null)

function armarQuery(): string {
  const params = new URLSearchParams()
  if (busqueda.value.trim()) params.set('q', busqueda.value.trim())
  if (categoriaId.value !== null) params.set('categoriaId', String(categoriaId.value))
  if (soloActivos.value) params.set('activo', 'true')
  params.set('page', String(pagina.value))
  params.set('size', String(tamanio.value))
  params.set('sort', 'id,desc')
  return params.toString()
}

async function cargar() {
  cargando.value = true
  error.value = null
  try {
    const datos = await api.get<Pagina<Producto>>(`/productos?${armarQuery()}`, false)
    productos.value = datos.contenido
    totalPaginas.value = datos.totalPaginas
    totalElementos.value = datos.totalElementos
  } catch (e) {
    error.value = e instanceof ApiError ? e.message : 'No se pudieron cargar los productos'
    productos.value = []
  } finally {
    cargando.value = false
  }
}

async function cargarCategorias() {
  try {
    categorias.value = await api.get<Categoria[]>('/categorias', false)
  } catch {
    categorias.value = []
  }
}

const buscarConRetraso = debounce(() => {
  pagina.value = 0
  void cargar()
}, 300)

watch(busqueda, () => buscarConRetraso())

watch([categoriaId, soloActivos], () => {
  pagina.value = 0
  void cargar()
})

function cambiarPagina(nueva: number) {
  pagina.value = nueva
  void cargar()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function abrirNuevo() {
  productoEnEdicion.value = null
  modalAbierto.value = true
}

function abrirEdicion(producto: Producto) {
  productoEnEdicion.value = producto
  modalAbierto.value = true
}

function avisar(texto: string) {
  mensaje.value = texto
  setTimeout(() => (mensaje.value = null), 2600)
}

async function alGuardar() {
  modalAbierto.value = false
  avisar(productoEnEdicion.value ? 'Producto actualizado' : 'Producto creado')
  await cargar()
}

async function eliminar(producto: Producto) {
  if (!confirm(`¿Borrar "${producto.nombre}"?`)) return
  try {
    await api.delete<void>(`/productos/${producto.id}`)
    avisar('Producto eliminado')
    if (productos.value.length === 1 && pagina.value > 0) pagina.value -= 1
    await cargar()
  } catch (e) {
    avisar(e instanceof ApiError ? e.message : 'No se pudo eliminar')
  }
}

onMounted(() => {
  void cargarCategorias()
  void cargar()
})
</script>

<template>
  <div>
    <!-- Encabezado -->
    <div class="flex flex-wrap items-end justify-between gap-3">
      <div>
        <h1 class="text-2xl font-semibold tracking-tight text-slate-900">Catálogo</h1>
        <p class="mt-1 text-sm text-slate-500">
          {{ totalElementos }} producto{{ totalElementos === 1 ? '' : 's' }} disponible{{
            totalElementos === 1 ? '' : 's'
          }}
        </p>
      </div>

      <button
        v-if="auth.esAdmin"
        type="button"
        class="rounded-lg bg-marca-600 px-4 py-2 text-sm font-medium text-white shadow-sm transition hover:bg-marca-700"
        @click="abrirNuevo"
      >
        + Nuevo producto
      </button>
    </div>

    <!-- Filtros -->
    <div class="mt-6 flex flex-wrap items-center gap-2">
      <div class="relative min-w-56 flex-1">
        <svg
          class="pointer-events-none absolute left-3 top-1/2 size-4 -translate-y-1/2 text-slate-400"
          viewBox="0 0 20 20"
          fill="currentColor"
        >
          <path
            fill-rule="evenodd"
            d="M9 3.5a5.5 5.5 0 100 11 5.5 5.5 0 000-11zM2 9a7 7 0 1112.45 4.4l3.32 3.33a.75.75 0 11-1.06 1.06l-3.33-3.32A7 7 0 012 9z"
            clip-rule="evenodd"
          />
        </svg>
        <input
          v-model="busqueda"
          type="search"
          placeholder="Buscar por nombre…"
          class="w-full rounded-lg border border-slate-300 bg-white py-2 pl-9 pr-3 text-sm outline-none transition focus:border-marca-500 focus:ring-2 focus:ring-marca-100"
        />
      </div>

      <select
        v-model="categoriaId"
        class="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm outline-none transition focus:border-marca-500 focus:ring-2 focus:ring-marca-100"
      >
        <option :value="null">Todas las categorías</option>
        <option v-for="c in categorias" :key="c.id" :value="c.id">{{ c.nombre }}</option>
      </select>

      <label
        class="flex cursor-pointer select-none items-center gap-2 rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-600"
      >
        <input
          v-model="soloActivos"
          type="checkbox"
          class="size-4 rounded border-slate-300 text-marca-600 focus:ring-marca-500"
        />
        Solo activos
      </label>
    </div>

    <!-- Aviso flotante -->
    <Transition name="fade">
      <p
        v-if="mensaje"
        class="fixed bottom-6 left-1/2 z-40 -translate-x-1/2 rounded-lg bg-slate-900 px-4 py-2.5 text-sm text-white shadow-lg"
      >
        {{ mensaje }}
      </p>
    </Transition>

    <!-- Contenido -->
    <div v-if="cargando" class="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
      <div
        v-for="i in 6"
        :key="i"
        class="h-44 animate-pulse rounded-xl border border-slate-200 bg-white"
      />
    </div>

    <div v-else-if="error" class="mt-8 rounded-xl border border-red-200 bg-red-50 p-6 text-center">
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
      v-else-if="productos.length === 0"
      class="mt-8 rounded-xl border border-dashed border-slate-300 bg-white p-12 text-center"
    >
      <p class="text-sm font-medium text-slate-700">No hay productos</p>
      <p class="mt-1 text-sm text-slate-400">
        Probá con otra búsqueda o quitá los filtros.
      </p>
    </div>

    <div v-else class="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
      <ProductoCard
        v-for="p in productos"
        :key="p.id"
        :producto="p"
        :es-admin="auth.esAdmin"
        @editar="abrirEdicion"
        @eliminar="eliminar"
      />
    </div>

    <Paginacion
      v-if="!cargando && !error"
      :pagina="pagina"
      :total-paginas="totalPaginas"
      :total-elementos="totalElementos"
      @cambiar="cambiarPagina"
    />

    <ProductoForm
      v-if="modalAbierto"
      :producto="productoEnEdicion"
      :categorias="categorias"
      @cerrar="modalAbierto = false"
      @guardado="alGuardar"
    />
  </div>
</template>

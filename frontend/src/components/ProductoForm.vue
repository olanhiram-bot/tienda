<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import { api, ApiError, subirArchivo } from '../lib/api'
import type { CampoError, Categoria, Producto, ProductoPayload } from '../types'

const props = defineProps<{
  producto: Producto | null
  categorias: Categoria[]
}>()

const emit = defineEmits<{
  cerrar: []
  guardado: [producto: Producto]
}>()

const esEdicion = props.producto !== null

const form = reactive({
  nombre: props.producto?.nombre ?? '',
  descripcion: props.producto?.descripcion ?? '',
  precio: props.producto?.precio ?? 0,
  stock: props.producto?.stock ?? 0,
  activo: props.producto?.activo ?? true,
  categoriaId: props.producto?.categoriaId ?? null,
})

const archivo = ref<File | null>(null)
const vistaPrevia = ref<string | null>(props.producto?.imagenUrl ?? null)
const errorArchivo = ref<string | null>(null)

const TIPOS = ['image/jpeg', 'image/png', 'image/webp']
const MAX_BYTES = 2 * 1024 * 1024

function elegirArchivo(evento: Event) {
  const entrada = evento.target as HTMLInputElement
  const elegido = entrada.files?.[0] ?? null
  errorArchivo.value = null

  if (!elegido) {
    archivo.value = null
    vistaPrevia.value = props.producto?.imagenUrl ?? null
    return
  }
  if (!TIPOS.includes(elegido.type)) {
    errorArchivo.value = 'Formato no soportado. Usá JPEG, PNG o WebP.'
    entrada.value = ''
    return
  }
  if (elegido.size > MAX_BYTES) {
    errorArchivo.value = 'La imagen supera los 2 MB.'
    entrada.value = ''
    return
  }

  archivo.value = elegido
  vistaPrevia.value = URL.createObjectURL(elegido)
}

const guardando = ref(false)
const errorGeneral = ref<string | null>(null)
const erroresCampo = ref<Record<string, string>>({})
const errores = ref<CampoError[]>([])

watch(errores, (lista) => {
  const mapa: Record<string, string> = {}
  for (const e of lista) mapa[e.campo] = e.mensaje
  erroresCampo.value = mapa
})

function campoError(nombre: string): string | undefined {
  return erroresCampo.value[nombre]
}

async function guardar() {
  guardando.value = true
  errorGeneral.value = null
  errores.value = []

  const payload: ProductoPayload = {
    nombre: form.nombre.trim(),
    descripcion: form.descripcion.trim() === '' ? null : form.descripcion.trim(),
    precio: Number(form.precio),
    stock: Number(form.stock),
    activo: form.activo,
    categoriaId: form.categoriaId === null ? null : Number(form.categoriaId),
    imagenUrl: props.producto?.imagenUrl ?? null,
  }

  try {
    let guardado = props.producto
      ? await api.put<Producto>(`/productos/${props.producto.id}`, payload)
      : await api.post<Producto>('/productos', payload)

    if (archivo.value) {
      guardado = await subirArchivo<Producto>(`/productos/${guardado.id}/imagen`, archivo.value)
    }

    emit('guardado', guardado)
  } catch (e) {
    if (e instanceof ApiError) {
      errorGeneral.value = e.message
      errores.value = e.details
    } else {
      errorGeneral.value = 'No se pudo guardar'
    }
  } finally {
    guardando.value = false
  }
}
</script>

<template>
  <div
    class="fixed inset-0 z-50 flex items-end justify-center bg-slate-900/40 p-0 backdrop-blur-sm sm:items-center sm:p-4"
    @click.self="emit('cerrar')"
  >
    <div
      class="max-h-[92vh] w-full max-w-lg overflow-y-auto rounded-t-2xl bg-white p-5 shadow-2xl sm:rounded-2xl"
    >
      <div class="mb-4 flex items-start justify-between">
        <h2 class="text-lg font-semibold text-slate-900">
          {{ esEdicion ? 'Editar producto' : 'Nuevo producto' }}
        </h2>
        <button
          type="button"
          class="rounded-lg p-1 text-slate-400 transition hover:bg-slate-100 hover:text-slate-600"
          aria-label="Cerrar"
          @click="emit('cerrar')"
        >
          <svg class="size-5" viewBox="0 0 20 20" fill="currentColor">
            <path
              d="M6.28 5.22a.75.75 0 00-1.06 1.06L8.94 10l-3.72 3.72a.75.75 0 101.06 1.06L10 11.06l3.72 3.72a.75.75 0 101.06-1.06L11.06 10l3.72-3.72a.75.75 0 00-1.06-1.06L10 8.94 6.28 5.22z"
            />
          </svg>
        </button>
      </div>

      <form class="space-y-4" @submit.prevent="guardar">
        <div>
          <label class="mb-1 block text-sm font-medium text-slate-700" for="nombre">Nombre</label>
          <input
            id="nombre"
            v-model="form.nombre"
            type="text"
            required
            maxlength="200"
            class="w-full rounded-lg border px-3 py-2 text-sm outline-none transition focus:ring-2"
            :class="
              campoError('nombre')
                ? 'border-red-400 focus:ring-red-100'
                : 'border-slate-300 focus:border-marca-500 focus:ring-marca-100'
            "
          />
          <p v-if="campoError('nombre')" class="mt-1 text-xs text-red-600">
            {{ campoError('nombre') }}
          </p>
        </div>

        <div>
          <label class="mb-1 block text-sm font-medium text-slate-700" for="descripcion">
            Descripción
          </label>
          <textarea
            id="descripcion"
            v-model="form.descripcion"
            rows="3"
            maxlength="4000"
            class="w-full resize-none rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none transition focus:border-marca-500 focus:ring-2 focus:ring-marca-100"
          />
        </div>

        <div class="grid grid-cols-2 gap-3">
          <div>
            <label class="mb-1 block text-sm font-medium text-slate-700" for="precio">Precio</label>
            <input
              id="precio"
              v-model.number="form.precio"
              type="number"
              min="0"
              step="0.01"
              class="w-full rounded-lg border px-3 py-2 text-sm outline-none transition focus:ring-2"
              :class="
                campoError('precio')
                  ? 'border-red-400 focus:ring-red-100'
                  : 'border-slate-300 focus:border-marca-500 focus:ring-marca-100'
              "
            />
            <p v-if="campoError('precio')" class="mt-1 text-xs text-red-600">
              {{ campoError('precio') }}
            </p>
          </div>

          <div>
            <label class="mb-1 block text-sm font-medium text-slate-700" for="stock">Stock</label>
            <input
              id="stock"
              v-model.number="form.stock"
              type="number"
              min="0"
              step="1"
              class="w-full rounded-lg border px-3 py-2 text-sm outline-none transition focus:ring-2"
              :class="
                campoError('stock')
                  ? 'border-red-400 focus:ring-red-100'
                  : 'border-slate-300 focus:border-marca-500 focus:ring-marca-100'
              "
            />
            <p v-if="campoError('stock')" class="mt-1 text-xs text-red-600">
              {{ campoError('stock') }}
            </p>
          </div>
        </div>

        <div>
          <label class="mb-1 block text-sm font-medium text-slate-700" for="categoria">
            Categoría
          </label>
          <select
            id="categoria"
            v-model="form.categoriaId"
            class="w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm outline-none transition focus:border-marca-500 focus:ring-2 focus:ring-marca-100"
          >
            <option :value="null">Sin categoría</option>
            <option v-for="c in categorias" :key="c.id" :value="c.id">{{ c.nombre }}</option>
          </select>
        </div>

        <div>
          <label class="mb-1 block text-sm font-medium text-slate-700" for="imagen">Imagen</label>
          <div class="flex items-center gap-3">
            <div class="size-16 shrink-0 overflow-hidden rounded-lg border border-slate-200 bg-slate-100">
              <img
                v-if="vistaPrevia"
                :src="vistaPrevia"
                alt="Vista previa"
                class="size-full object-cover"
              />
            </div>
            <input
              id="imagen"
              type="file"
              accept="image/jpeg,image/png,image/webp"
              class="block w-full text-sm text-slate-600 file:mr-3 file:rounded-lg file:border-0 file:bg-slate-100 file:px-3 file:py-1.5 file:text-sm file:font-medium file:text-slate-700 hover:file:bg-slate-200"
              @change="elegirArchivo"
            />
          </div>
          <p v-if="errorArchivo" class="mt-1 text-xs text-red-600">{{ errorArchivo }}</p>
          <p v-else class="mt-1 text-xs text-slate-400">JPEG, PNG o WebP. Máximo 2 MB.</p>
        </div>

        <label class="flex cursor-pointer items-center gap-2 text-sm text-slate-700">
          <input
            v-model="form.activo"
            type="checkbox"
            class="size-4 rounded border-slate-300 text-marca-600 focus:ring-marca-500"
          />
          Visible en el catálogo
        </label>

        <p v-if="errorGeneral" class="rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">
          {{ errorGeneral }}
        </p>

        <div class="flex justify-end gap-2 pt-1">
          <button
            type="button"
            class="rounded-lg px-3.5 py-2 text-sm font-medium text-slate-600 transition hover:bg-slate-100"
            @click="emit('cerrar')"
          >
            Cancelar
          </button>
          <button
            type="submit"
            :disabled="guardando"
            class="rounded-lg bg-marca-600 px-4 py-2 text-sm font-medium text-white shadow-sm transition hover:bg-marca-700 disabled:opacity-60"
          >
            {{ guardando ? 'Guardando…' : 'Guardar' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

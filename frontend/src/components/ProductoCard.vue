<script setup lang="ts">
import { formatearPrecio } from '../lib/format'
import type { Producto } from '../types'

const props = defineProps<{
  producto: Producto
  esAdmin: boolean
}>()

const emit = defineEmits<{
  editar: [producto: Producto]
  eliminar: [producto: Producto]
}>()

const sinStock = () => props.producto.stock === 0
</script>

<template>
  <article
    class="group flex flex-col overflow-hidden rounded-xl border border-slate-200 bg-white transition hover:border-marca-500/40 hover:shadow-md"
  >
    <div class="aspect-[4/3] w-full bg-slate-100">
      <img
        v-if="producto.imagenUrl"
        :src="producto.imagenUrl"
        :alt="producto.nombre"
        loading="lazy"
        class="size-full object-cover"
      />
      <div v-else class="grid size-full place-items-center text-slate-300">
        <svg class="size-10" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
          <path
            d="M4 5a1 1 0 00-1 1v12a1 1 0 001 1h16a1 1 0 001-1V6a1 1 0 00-1-1H4zm1 12V7h14v10H5zm2-8h4v4H7V9z"
          />
        </svg>
      </div>
    </div>

    <div class="flex flex-1 flex-col p-4">
    <div class="flex items-start justify-between gap-2">
      <h3 class="font-semibold leading-snug text-slate-900">{{ producto.nombre }}</h3>
      <span
        v-if="!producto.activo"
        class="shrink-0 rounded-md bg-slate-100 px-2 py-0.5 text-[11px] font-medium text-slate-500"
      >
        Inactivo
      </span>
    </div>

    <p v-if="producto.categoriaNombre" class="mt-1 text-xs font-medium text-marca-600">
      {{ producto.categoriaNombre }}
    </p>

    <p class="mt-2 line-clamp-2 flex-1 text-sm text-slate-500">
      {{ producto.descripcion || 'Sin descripción' }}
    </p>

    <div class="mt-4 flex items-end justify-between gap-2">
      <div>
        <p class="text-lg font-semibold tracking-tight text-slate-900">
          {{ formatearPrecio(producto.precio) }}
        </p>
        <p
          class="text-xs"
          :class="sinStock() ? 'font-medium text-red-600' : 'text-slate-400'"
        >
          {{ sinStock() ? 'Sin stock' : `${producto.stock} en stock` }}
        </p>
      </div>

      <div v-if="esAdmin" class="flex gap-1 opacity-0 transition group-hover:opacity-100">
        <button
          type="button"
          class="rounded-md px-2 py-1 text-xs font-medium text-slate-600 transition hover:bg-slate-100"
          @click="emit('editar', producto)"
        >
          Editar
        </button>
        <button
          type="button"
          class="rounded-md px-2 py-1 text-xs font-medium text-red-600 transition hover:bg-red-50"
          @click="emit('eliminar', producto)"
        >
          Borrar
        </button>
      </div>
    </div>
    </div>
  </article>
</template>

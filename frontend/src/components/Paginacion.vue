<script setup lang="ts">
const props = defineProps<{
  pagina: number
  totalPaginas: number
  totalElementos: number
}>()

const emit = defineEmits<{ cambiar: [pagina: number] }>()

function ir(pagina: number) {
  if (pagina < 0 || pagina >= props.totalPaginas || pagina === props.pagina) return
  emit('cambiar', pagina)
}

/** Ventana de páginas alrededor de la actual, con elipsis. */
function ventana(): (number | '...')[] {
  const total = props.totalPaginas
  const actual = props.pagina
  if (total <= 7) return Array.from({ length: total }, (_, i) => i)

  const paginas = new Set<number>([0, total - 1, actual, actual - 1, actual + 1])
  const ordenadas = [...paginas].filter((p) => p >= 0 && p < total).sort((a, b) => a - b)

  const salida: (number | '...')[] = []
  let anterior = -1
  for (const p of ordenadas) {
    if (anterior !== -1 && p - anterior > 1) salida.push('...')
    salida.push(p)
    anterior = p
  }
  return salida
}
</script>

<template>
  <nav
    v-if="totalPaginas > 1"
    class="mt-8 flex flex-wrap items-center justify-between gap-3"
    aria-label="Paginación"
  >
    <p class="text-sm text-slate-500">
      {{ totalElementos }} resultado{{ totalElementos === 1 ? '' : 's' }}
    </p>

    <div class="flex items-center gap-1">
      <button
        type="button"
        class="rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-sm text-slate-600 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-40"
        :disabled="pagina === 0"
        @click="ir(pagina - 1)"
      >
        ←
      </button>

      <template v-for="(p, i) in ventana()" :key="`${p}-${i}`">
        <span v-if="p === '...'" class="px-1.5 text-sm text-slate-400">…</span>
        <button
          v-else
          type="button"
          class="min-w-9 rounded-lg border px-2.5 py-1.5 text-sm transition"
          :class="
            p === pagina
              ? 'border-marca-600 bg-marca-600 font-medium text-white'
              : 'border-slate-200 bg-white text-slate-600 hover:bg-slate-50'
          "
          :aria-current="p === pagina ? 'page' : undefined"
          @click="ir(p)"
        >
          {{ p + 1 }}
        </button>
      </template>

      <button
        type="button"
        class="rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-sm text-slate-600 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-40"
        :disabled="pagina >= totalPaginas - 1"
        @click="ir(pagina + 1)"
      >
        →
      </button>
    </div>
  </nav>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import AppHeader from './components/AppHeader.vue'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()
const router = useRouter()

function alExpirar() {
  auth.logout()
  router.push({ name: 'login' })
}

onMounted(() => {
  window.addEventListener('auth:expirada', alExpirar)
  if (auth.autenticado) void auth.refrescarPerfil()
})

onUnmounted(() => {
  window.removeEventListener('auth:expirada', alExpirar)
})
</script>

<template>
  <div class="flex min-h-screen flex-col">
    <AppHeader />
    <main class="mx-auto w-full max-w-6xl flex-1 px-4 py-8">
      <RouterView />
    </main>
    <footer class="border-t border-slate-200 bg-white py-4 text-center text-xs text-slate-400">
      Tienda · Spring Boot 4 + Vue 3
    </footer>
  </div>
</template>

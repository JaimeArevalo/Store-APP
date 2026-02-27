<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from './stores/auth.store.js'
import ToastContainer from './components/common/ToastContainer.vue'

const auth   = useAuthStore()
const route  = useRoute()
const router = useRouter()

onMounted(() => auth.initializeAuth())

const breadcrumbs = computed(() => {
  const r = route.name || ''
  const id = route.params.id
  const crumbs = [{ label: 'Inicio', to: '/products' }]
  if (r === 'products')       crumbs.push({ label: 'Productos', to: null })
  if (r === 'product-detail') crumbs.push({ label: 'Productos', to: '/products' }, { label: 'Detalle', to: null })
  if (r === 'purchase')       crumbs.push({ label: 'Productos', to: '/products' }, { label: 'Detalle', to: `/products/${id}` }, { label: 'Comprar', to: null })
  if (r === 'cart')           crumbs.push({ label: 'Carrito', to: null })
  return crumbs.length > 1 ? crumbs : []
})

function doLogout() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <div class="min-h-screen bg-surface-50">
    <!-- Navbar -->
    <header
      v-if="auth.isAuthenticated"
      class="sticky top-0 z-40 h-16 glass border-b border-gray-200/80 shadow-sm"
    >
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-full flex items-center justify-between gap-4">
        <!-- Logo + nav -->
        <div class="flex items-center gap-6">
          <router-link to="/products" class="flex items-center gap-2.5 shrink-0">
            <div class="w-8 h-8 rounded-xl gradient-brand flex items-center justify-center shadow-sm">
              <svg class="w-4 h-4 text-white" viewBox="0 0 24 24" fill="currentColor">
                <path d="M2.25 2.25a.75.75 0 000 1.5h1.386c.17 0 .318.114.362.278l2.558 9.592a3.752 3.752 0 00-2.806 3.63c0 .414.336.75.75.75h15.75a.75.75 0 000-1.5H5.378A2.25 2.25 0 017.5 15h11.218a.75.75 0 00.674-.421 60.358 60.358 0 002.96-7.228.75.75 0 00-.525-.965A60.864 60.864 0 005.68 4.509l-.232-.867A1.875 1.875 0 003.636 2.25H2.25z"/>
              </svg>
            </div>
            <span class="text-base font-bold text-gray-900 hidden sm:block">Store Admin</span>
          </router-link>

          <!-- Simple nav -->
          <nav class="hidden sm:flex items-center gap-3 text-sm">
            <router-link
              to="/products"
              class="px-2 py-1 rounded-lg font-medium"
              :class="route.name === 'products' ? 'text-brand-600 bg-brand-50' : 'text-gray-500 hover:text-gray-900 hover:bg-surface-100'"
            >
              Catálogo
            </router-link>
            <router-link
              to="/cart"
              class="px-2 py-1 rounded-lg font-medium flex items-center gap-1.5"
              :class="route.name === 'cart' ? 'text-brand-600 bg-brand-50' : 'text-gray-500 hover:text-gray-900 hover:bg-surface-100'"
            >
              <svg class="w-4 h-4" viewBox="0 0 24 24" fill="currentColor">
                <path d="M2.25 2.25a.75.75 0 000 1.5h1.386c.17 0 .318.114.362.278l2.558 9.592a3.752 3.752 0 00-2.806 3.63c0 .414.336.75.75.75h15.75a.75.75 0 000-1.5H5.378A2.25 2.25 0 017.5 15h11.218a.75.75 0 00.674-.421 60.358 60.358 0 002.96-7.228.75.75 0 00-.525-.965A60.864 60.864 0 005.68 4.509l-.232-.867A1.875 1.875 0 003.636 2.25H2.25z"/>
              </svg>
              Mis compras
            </router-link>
          </nav>
        </div>

        <!-- Right side -->
        <div class="flex items-center gap-3">
          <!-- Role badge -->
          <span
            v-if="auth.isAdmin"
            class="hidden sm:inline-flex badge bg-brand-100 text-brand-700"
          >Admin</span>

          <!-- User chip -->
          <div class="flex items-center gap-2 px-3 py-1.5 bg-surface-100 rounded-xl border border-gray-200">
            <div class="w-6 h-6 rounded-full gradient-brand flex items-center justify-center shrink-0">
              <span class="text-white text-xs font-bold uppercase">{{ auth.username?.[0] || 'U' }}</span>
            </div>
            <span class="text-sm font-medium text-gray-700 hidden sm:block max-w-[100px] truncate">{{ auth.username }}</span>
          </div>

          <!-- Logout -->
          <button
            class="btn-ghost btn-sm btn-icon text-gray-500"
            title="Cerrar sesión"
            @click="doLogout"
          >
            <svg class="w-4 h-4" viewBox="0 0 20 20" fill="currentColor">
              <path fill-rule="evenodd" d="M3 4.25A2.25 2.25 0 015.25 2h5.5A2.25 2.25 0 0113 4.25v2a.75.75 0 01-1.5 0v-2a.75.75 0 00-.75-.75h-5.5a.75.75 0 00-.75.75v11.5c0 .414.336.75.75.75h5.5a.75.75 0 00.75-.75v-2a.75.75 0 011.5 0v2A2.25 2.25 0 0110.75 18h-5.5A2.25 2.25 0 013 15.75V4.25z" clip-rule="evenodd"/>
              <path fill-rule="evenodd" d="M19 10a.75.75 0 00-.75-.75H8.704l1.048-.943a.75.75 0 10-1.004-1.114l-2.5 2.25a.75.75 0 000 1.114l2.5 2.25a.75.75 0 101.004-1.114l-1.048-.943h9.546A.75.75 0 0019 10z" clip-rule="evenodd"/>
            </svg>
          </button>
        </div>
      </div>
    </header>

    <!-- Breadcrumbs -->
    <div
      v-if="auth.isAuthenticated && breadcrumbs.length"
      class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pt-4"
    >
      <nav class="flex items-center gap-1.5 text-sm" aria-label="Breadcrumb">
        <template v-for="(c, i) in breadcrumbs" :key="i">
          <span v-if="i > 0" class="text-gray-300">
            <svg class="w-3 h-3" viewBox="0 0 12 12" fill="currentColor"><path d="M4.22 2.22a.75.75 0 011.06 0l3.25 3.25a.75.75 0 010 1.06l-3.25 3.25a.75.75 0 11-1.06-1.06L6.94 6 4.22 3.28a.75.75 0 010-1.06z"/></svg>
          </span>
          <router-link
            v-if="c.to"
            :to="c.to"
            class="text-gray-400 hover:text-brand-600 transition-colors font-medium"
          >{{ c.label }}</router-link>
          <span v-else class="text-gray-700 font-semibold">{{ c.label }}</span>
        </template>
      </nav>
    </div>

    <!-- Main content -->
    <main class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
      <router-view v-slot="{ Component }">
        <Transition name="page" mode="out-in">
          <component :is="Component" :key="$route.path" />
        </Transition>
      </router-view>
    </main>

    <!-- Toast notifications -->
    <ToastContainer />
  </div>
</template>

<style>
.page-enter-active { animation: fadeInUp 0.2s ease-out; }
.page-leave-active { animation: fadeOut 0.15s ease-in; }

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(8px); }
  to   { opacity: 1; transform: translateY(0); }
}
@keyframes fadeOut {
  from { opacity: 1; }
  to   { opacity: 0; }
}
</style>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart.store.js'

const router = useRouter()
const cart = useCartStore()

const hasItems = computed(() => cart.items.length > 0)

function goToProducts() {
  router.push('/products')
}
</script>

<template>
  <div class="animate-fade-in max-w-3xl">
    <div class="page-header mb-6">
      <div>
        <h1 class="page-title">Mis compras</h1>
        <p class="page-subtitle">
          {{ hasItems ? `${cart.totalItems} unidades compradas en esta sesión` : 'Aún no has realizado compras en esta sesión' }}
        </p>
      </div>
      <button class="btn-secondary" @click="goToProducts">
        Ver productos
      </button>
    </div>

    <div v-if="!hasItems" class="card p-8 flex flex-col items-center text-center gap-4">
      <div class="w-12 h-12 rounded-2xl bg-surface-100 flex items-center justify-center">
        <svg class="w-6 h-6 text-gray-400" viewBox="0 0 24 24" fill="currentColor">
          <path d="M3 3.75A.75.75 0 013.75 3h2.878a1.75 1.75 0 011.658 1.151L9.6 9.25h8.65a1.75 1.75 0 011.67 2.237l-1.2 4.2A2.75 2.75 0 0116.09 18H9.43a2.75 2.75 0 01-2.63-1.963L4.24 5.75H3.75A.75.75 0 013 5V3.75zM9 20.25a1.25 1.25 0 112.5 0A1.25 1.25 0 019 20.25zm7.75-1.25a1.25 1.25 0 100 2.5 1.25 1.25 0 000-2.5z"/>
        </svg>
      </div>
      <h2 class="text-lg font-semibold text-gray-900">Sin compras registradas</h2>
      <p class="text-gray-500 max-w-md">
        Cuando completes una compra, la verás aquí con un resumen tipo factura para esta sesión.
      </p>
      <button class="btn-primary mt-2" @click="goToProducts">
        Ir al catálogo
      </button>
    </div>

    <div v-else class="space-y-6">
      <div class="card p-6">
        <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 mb-4">
          <div>
            <h2 class="text-base font-semibold text-gray-900">Resumen</h2>
            <p class="text-sm text-gray-500">
              {{ cart.items.length }} {{ cart.items.length === 1 ? 'compra' : 'compras' }} en esta sesión
            </p>
          </div>
          <div class="text-right">
            <div class="text-xs text-gray-500 uppercase tracking-wide">Total acumulado</div>
            <div class="text-xl font-bold text-brand-600">
              {{ cart.totalAmount.toLocaleString('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 }) }}
            </div>
          </div>
        </div>

        <div class="overflow-hidden rounded-2xl border border-gray-200">
          <table class="min-w-full divide-y divide-gray-200 text-sm">
            <thead class="bg-surface-50">
              <tr>
                <th class="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wide">Producto</th>
                <th class="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase tracking-wide">Cantidad</th>
                <th class="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase tracking-wide">Precio unitario</th>
                <th class="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase tracking-wide">Total</th>
                <th class="px-4 py-3 text-right text-xs font-semibold text-gray-500 uppercase tracking-wide">Fecha</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100 bg-white">
              <tr v-for="item in cart.items" :key="item.id" class="hover:bg-surface-50/60">
                <td class="px-4 py-3">
                  <div class="flex flex-col">
                    <span class="font-medium text-gray-900 truncate max-w-[220px]">{{ item.name }}</span>
                    <span class="text-xs text-gray-400">#{{ item.id.slice(0, 8) }}</span>
                  </div>
                </td>
                <td class="px-4 py-3 text-right">
                  <span class="font-medium text-gray-800">{{ item.quantity }}</span>
                </td>
                <td class="px-4 py-3 text-right text-gray-700">
                  {{ item.unitPrice.toLocaleString('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 }) }}
                </td>
                <td class="px-4 py-3 text-right font-semibold text-gray-900">
                  {{ item.total.toLocaleString('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 }) }}
                </td>
                <td class="px-4 py-3 text-right text-xs text-gray-500 whitespace-nowrap">
                  {{ new Date(item.createdAt).toLocaleString('es-CO') }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>


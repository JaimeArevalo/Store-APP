<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useProductsStore } from '../stores/products.store.js'
import { useInventoryStore } from '../stores/inventory.store.js'
import { useAuthStore } from '../stores/auth.store.js'
import { useUiStore } from '../stores/ui.store.js'
import ProductDetail from '../components/products/ProductDetail.vue'
import ProductForm from '../components/products/ProductForm.vue'
import InventoryBadge from '../components/inventory/InventoryBadge.vue'
import SkeletonDetail from '../components/common/SkeletonDetail.vue'
import ErrorMessage from '../components/common/ErrorMessage.vue'

const route = useRoute()
const router = useRouter()
const productsStore = useProductsStore()
const inventoryStore = useInventoryStore()
const auth = useAuthStore()
const ui = useUiStore()

const productId = computed(() => route.params.id)
const product   = ref(null)
const inventory = ref({ available: 0, reserved: 0 })
const pageError = ref(null)
const invLoading = ref(false)
const showEditModal = ref(false)
const editLoading   = ref(false)
const editApiError  = ref('')

const isAdmin = computed(() => auth.isAdmin)

const price = computed(() => {
  const p = product.value?.attributes?.price ?? product.value?.price ?? 0
  return Number(p)
})

onMounted(async () => {
  try {
    product.value = await productsStore.fetchProduct(productId.value)
  } catch (e) {
    pageError.value = e.message || 'Error al cargar el producto'
    return
  }
  invLoading.value = true
  try {
    const inv = await inventoryStore.fetchInventory(productId.value)
    inventory.value = inv
  } catch { /* inventory errors shown in badge */ }
  finally { invLoading.value = false }
})

async function handleEdit(values) {
  editLoading.value = true
  editApiError.value = ''
  try {
    const updated = await productsStore.updateProduct(productId.value, values)
    product.value = updated ?? product.value
    showEditModal.value = false
    ui.success('Producto actualizado', 'Actualizado')
  } catch (e) {
    editApiError.value = e.message || 'Error al actualizar'
  } finally {
    editLoading.value = false
  }
}
</script>

<template>
  <div class="animate-fade-in max-w-3xl">
    <!-- Back -->
    <button class="btn-ghost btn-sm mb-6 -ml-2" @click="router.push('/products')">
      <svg class="w-4 h-4" viewBox="0 0 16 16" fill="currentColor">
        <path d="M9.78 4.22a.75.75 0 010 1.06L7.06 8l2.72 2.72a.75.75 0 11-1.06 1.06L5.47 8.53a.75.75 0 010-1.06l3.25-3.25a.75.75 0 011.06 0z"/>
      </svg>
      Volver a productos
    </button>

    <!-- Loading -->
    <SkeletonDetail v-if="productsStore.loading && !product" />

    <!-- Error -->
    <ErrorMessage v-else-if="pageError" :message="pageError" retryable @retry="$router.go(0)" />

    <!-- Content -->
    <div v-else-if="product" class="space-y-5">
      <ProductDetail :product="product" />

      <!-- Inventory & actions -->
      <div class="card p-5">
        <div class="flex items-center justify-between gap-4 flex-wrap">
          <div>
            <p class="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Inventario</p>
            <InventoryBadge
              :available="inventory.available"
              :reserved="inventory.reserved"
              :loading="invLoading"
            />
          </div>
          <div class="flex gap-3">
            <button
              v-if="isAdmin"
              class="btn-secondary"
              @click="showEditModal = true"
            >
              <svg class="w-4 h-4" viewBox="0 0 16 16" fill="currentColor">
                <path d="M13.488 2.513a1.75 1.75 0 00-2.475 0L2.317 11.21a1.75 1.75 0 00-.449.768l-.697 2.681a.75.75 0 00.926.926l2.681-.697a1.75 1.75 0 00.768-.449L14.24 5.74a1.75 1.75 0 000-2.474z"/>
              </svg>
              Editar
            </button>
            <button
              :disabled="inventory.available === 0"
              class="btn-primary"
              @click="router.push(`/products/${productId}/purchase`)"
            >
              <svg class="w-4 h-4" viewBox="0 0 20 20" fill="currentColor">
                <path d="M1 1.75A.75.75 0 011.75 1h1.628a1.75 1.75 0 011.734 1.51L5.18 3a65.25 65.25 0 0113.36 1.412.75.75 0 01.58.875 48.645 48.645 0 01-1.618 6.2.75.75 0 01-.712.513H6a2.503 2.503 0 00-2.292 1.5H17.25a.75.75 0 010 1.5H2.76a.75.75 0 01-.748-.807 4.002 4.002 0 012.716-3.486L3.626 4.53l-.04-.25A.25.25 0 003.337 4H1.75A.75.75 0 011 3.25V1.75z"/>
              </svg>
              {{ inventory.available === 0 ? 'Sin stock' : 'Comprar' }}
            </button>
          </div>
        </div>

        <!-- Stock info bar -->
        <div v-if="!invLoading && inventory.available > 0" class="mt-4 pt-4 border-t border-gray-100">
          <div class="flex justify-between text-xs text-gray-500 mb-1.5">
            <span>Disponibilidad</span>
            <span class="font-medium text-gray-700">{{ inventory.available }} unidades</span>
          </div>
          <div class="h-2 bg-surface-200 rounded-full overflow-hidden">
            <div
              class="h-full bg-gradient-to-r from-brand-500 to-brand-400 rounded-full transition-all duration-500"
              :style="{ width: Math.min(100, (inventory.available / Math.max(inventory.available + inventory.reserved, 50)) * 100) + '%' }"
            ></div>
          </div>
        </div>
      </div>
    </div>

    <!-- Edit modal -->
    <ProductForm
      v-if="showEditModal && product"
      :product="product"
      :loading="editLoading"
      :api-error="editApiError"
      @submit="handleEdit"
      @close="showEditModal = false; editApiError = ''"
    />
  </div>
</template>

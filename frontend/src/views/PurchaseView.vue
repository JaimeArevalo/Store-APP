<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useProductsStore } from '../stores/products.store.js'
import { useInventoryStore } from '../stores/inventory.store.js'
import { useCartStore } from '../stores/cart.store.js'
import { useUiStore } from '../stores/ui.store.js'
import ProductDetail from '../components/products/ProductDetail.vue'
import PurchaseForm from '../components/inventory/PurchaseForm.vue'
import SkeletonDetail from '../components/common/SkeletonDetail.vue'

const route = useRoute()
const router = useRouter()
const productsStore = useProductsStore()
const inventoryStore = useInventoryStore()
const cartStore = useCartStore()
const ui = useUiStore()

const productId = ref(route.params.id)
const product   = ref(null)
const available = ref(0)
const purchaseDone = ref(false)
const purchasedQty = ref(0)

onMounted(async () => {
  try {
    product.value = await productsStore.fetchProduct(productId.value)
    const inv = await inventoryStore.fetchInventory(productId.value)
    available.value = inv?.available ?? 0
  } catch (e) {
    console.error(e)
  }
})

const errorMessage = computed(() => {
  const result = inventoryStore.purchaseResult
  if (!result || result.success) return ''
  const err = result.error || inventoryStore.error || ''
  if (err.includes('Stock insuficiente') || err.includes('Disponible:')) return err
  if (err.includes('no disponible') || err.includes('503')) return 'El servicio de inventario no está disponible ahora. Intenta de nuevo.'
  if (err.includes('Tiempo de espera') || err.includes('timeout')) return 'Tiempo de espera agotado. Por favor reintenta.'
  return err
})

const showRetry = computed(() => {
  const err = errorMessage.value
  return err?.includes('no está disponible') || err?.includes('agotado')
})

const productPrice = computed(() => {
  const p = product.value?.attributes?.price ?? product.value?.price ?? 0
  return Number(p)
})

async function handlePurchase(quantity) {
  try {
    await inventoryStore.executePurchase(productId.value, quantity)
    if (inventoryStore.purchaseResult?.success) {
      purchaseDone.value = true
      purchasedQty.value = quantity
      available.value = Math.max(0, available.value - quantity)

      const purchaseData = inventoryStore.purchaseResult?.data?.data || inventoryStore.purchaseResult?.data
      const purchaseId = purchaseData?.id
      const name = product.value?.attributes?.name ?? product.value?.name

      cartStore.addPurchase({
        purchaseId,
        productId: productId.value,
        name,
        unitPrice: productPrice.value,
        quantity,
      })

      ui.success('Compra agregada a tu historial', 'Compra registrada')
    }
  } catch {
    // handled in store
  }
}

function goToProducts() {
  router.push('/products')
}
function buyAgain() {
  purchaseDone.value = false
  inventoryStore.retryLastPurchase()
}
</script>

<template>
  <div class="animate-fade-in max-w-2xl">
    <!-- Back -->
    <button class="btn-ghost btn-sm mb-6 -ml-2" @click="router.push(`/products/${productId}`)">
      <svg class="w-4 h-4" viewBox="0 0 16 16" fill="currentColor">
        <path d="M9.78 4.22a.75.75 0 010 1.06L7.06 8l2.72 2.72a.75.75 0 11-1.06 1.06L5.47 8.53a.75.75 0 010-1.06l3.25-3.25a.75.75 0 011.06 0z"/>
      </svg>
      Volver al producto
    </button>

    <!-- Loading -->
    <SkeletonDetail v-if="productsStore.loading && !product" />

    <!-- SUCCESS state -->
    <div v-else-if="purchaseDone" class="space-y-5 animate-fade-in-up">
      <div class="card p-10 flex flex-col items-center text-center">
        <!-- Animated checkmark -->
        <div class="w-24 h-24 rounded-full bg-success-100 flex items-center justify-center mb-6 animate-success-pop">
          <svg class="w-12 h-12 text-success-600" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
            <path stroke-linecap="round" stroke-linejoin="round" d="M4.5 12.75l6 6 9-13.5"/>
          </svg>
        </div>

        <h2 class="text-2xl font-bold text-gray-900 mb-2">¡Compra exitosa!</h2>
        <p class="text-gray-500 max-w-xs">
          Compraste
          <span class="font-semibold text-gray-700">{{ purchasedQty }} {{ purchasedQty === 1 ? 'unidad' : 'unidades' }}</span>
          de
          <span class="font-semibold text-gray-700">{{ product?.attributes?.name ?? product?.name }}</span>
        </p>

        <!-- Order summary -->
        <div class="mt-6 w-full max-w-xs bg-surface-50 rounded-2xl p-4 text-sm">
          <div class="flex justify-between items-center text-gray-600">
            <span>Cantidad</span>
            <span class="font-semibold text-gray-800">{{ purchasedQty }} und.</span>
          </div>
          <div v-if="productPrice > 0" class="flex justify-between items-center mt-2 text-gray-600">
            <span>Total</span>
            <span class="font-bold text-brand-600 text-base">
              {{ (productPrice * purchasedQty).toLocaleString('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 }) }}
            </span>
          </div>
          <div class="flex justify-between items-center mt-2 text-gray-600">
            <span>Stock restante</span>
            <span class="font-semibold text-gray-800">{{ available }} und.</span>
          </div>
        </div>

        <div class="flex gap-3 mt-8 w-full max-w-xs">
          <button class="btn-secondary flex-1" @click="buyAgain">
            Comprar más
          </button>
          <button class="btn-primary flex-1" @click="goToProducts">
            Ver productos
          </button>
        </div>
      </div>
    </div>

    <!-- CHECKOUT state -->
    <div v-else-if="product" class="space-y-5">
      <div class="flex items-center gap-3 mb-2">
        <h1 class="page-title">Checkout</h1>
        <span class="badge bg-brand-100 text-brand-700">Paso 1 de 1</span>
      </div>

      <ProductDetail :product="product" />

      <PurchaseForm
        :max-quantity="available"
        :loading="inventoryStore.purchaseLoading"
        :error-message="errorMessage"
        :price="productPrice"
        :product-name="product?.attributes?.name ?? product?.name"
        @submit="handlePurchase"
      />

      <!-- Retry button -->
      <button
        v-if="showRetry"
        class="btn-secondary w-full"
        @click="inventoryStore.retryLastPurchase()"
      >
        <svg class="w-4 h-4" viewBox="0 0 16 16" fill="currentColor">
          <path d="M8 3a5 5 0 10.515 9.966.75.75 0 10-.13-1.494 3.5 3.5 0 110-6.927.75.75 0 10.26-1.476A5 5 0 008 3z"/>
          <path d="M9.22.97a.75.75 0 011.06 0l2 2a.75.75 0 010 1.06l-2 2A.75.75 0 119.22 4.97L10.19 4H9a6.5 6.5 0 00-6.056 8.952.75.75 0 01-1.393.554A8 8 0 019 2.5h1.19l-.97-.97A.75.75 0 019.22.97z"/>
        </svg>
        Reintentar conexión
      </button>
    </div>
  </div>
</template>

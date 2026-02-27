<script setup>
import { ref, watch, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useProductsStore } from '../stores/products.store.js'
import { useAuthStore } from '../stores/auth.store.js'
import { useUiStore } from '../stores/ui.store.js'
import ProductCard from '../components/products/ProductCard.vue'
import ProductFilters from '../components/products/ProductFilters.vue'
import ProductForm from '../components/products/ProductForm.vue'
import ConfirmModal from '../components/common/ConfirmModal.vue'
import Pagination from '../components/common/Pagination.vue'
import SkeletonCard from '../components/common/SkeletonCard.vue'
import EmptyState from '../components/common/EmptyState.vue'
import ErrorMessage from '../components/common/ErrorMessage.vue'

const router = useRouter()
const store = useProductsStore()
const auth = useAuthStore()
const ui = useUiStore()

const search = ref('')
let debounceTimer = null

const showCreateModal = ref(false)
const showDeleteModal = ref(false)
const editTarget      = ref(null)
const deleteTarget    = ref(null)
const formLoading     = ref(false)
const formApiError    = ref('')
const deleteLoading   = ref(false)

const isAdmin = computed(() => auth.isAdmin)

function debouncedFetch() {
  clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => fetchProducts(0), 300)
}

onMounted(() => fetchProducts())

watch([search], debouncedFetch)
watch(() => [store.filters.status, store.filters.sort], () => fetchProducts(0), { deep: true })

async function fetchProducts(page = 0) {
  await store.fetchProducts({ page, size: 12, status: store.filters.status, search: search.value, sort: store.filters.sort })
}

function goToProduct(product) {
  const id = product?.id ?? product?.attributes?.id
  if (id) router.push(`/products/${id}`)
}

function openEdit(product, e) {
  e.stopPropagation()
  editTarget.value = product
}
function openDelete(product, e) {
  e.stopPropagation()
  deleteTarget.value = product
  showDeleteModal.value = true
}

async function handleCreate(values) {
  formLoading.value = true
  formApiError.value = ''
  try {
    const { initialStock, ...productData } = values
    await store.createProduct(productData, initialStock ?? 0)
    showCreateModal.value = false
    ui.success('Producto creado exitosamente', 'Creado')
    fetchProducts(0)
  } catch (e) {
    formApiError.value = e.message || 'Error al crear producto'
  } finally {
    formLoading.value = false
  }
}

async function handleEdit(values) {
  const id = editTarget.value?.id ?? editTarget.value?.attributes?.id
  if (!id) return
  formLoading.value = true
  formApiError.value = ''
  try {
    const { initialStock, ...productData } = values
    await store.updateProduct(id, productData)
    editTarget.value = null
    ui.success('Producto actualizado', 'Actualizado')
    fetchProducts(store.pagination.page)
  } catch (e) {
    formApiError.value = e.message || 'Error al actualizar producto'
  } finally {
    formLoading.value = false
  }
}

async function handleDelete() {
  const id = deleteTarget.value?.id ?? deleteTarget.value?.attributes?.id
  if (!id) return
  deleteLoading.value = true
  try {
    await store.deleteProduct(id)
    showDeleteModal.value = false
    deleteTarget.value = null
    ui.success('Producto eliminado', 'Eliminado')
    fetchProducts(0)
  } catch (e) {
    ui.error(e.message || 'Error al eliminar producto')
    showDeleteModal.value = false
  } finally {
    deleteLoading.value = false
  }
}

const deleteName = computed(() => {
  const t = deleteTarget.value
  return t?.attributes?.name ?? t?.name ?? 'este producto'
})

const skeletons = Array.from({ length: 12 })
</script>

<template>
  <div class="animate-fade-in">
    <!-- Header -->
    <div class="page-header">
      <div>
        <h1 class="page-title">Productos</h1>
        <p class="page-subtitle">
          {{ store.pagination.totalElements > 0 ? `${store.pagination.totalElements} productos` : 'Gestiona tu catálogo' }}
        </p>
      </div>
      <button
        v-if="isAdmin"
        class="btn-primary"
        @click="showCreateModal = true"
      >
        <svg class="w-4 h-4" viewBox="0 0 16 16" fill="currentColor">
          <path d="M8.75 3.75a.75.75 0 00-1.5 0v3.5h-3.5a.75.75 0 000 1.5h3.5v3.5a.75.75 0 001.5 0v-3.5h3.5a.75.75 0 000-1.5h-3.5v-3.5z"/>
        </svg>
        Nuevo producto
      </button>
    </div>

    <!-- Filters -->
    <ProductFilters
      v-model:search="search"
      v-model:status="store.filters.status"
      v-model:sort="store.filters.sort"
    />

    <!-- Error -->
    <ErrorMessage
      v-if="store.error && !store.loading"
      :message="store.error"
      retryable
      class="mb-6"
      @retry="fetchProducts(store.pagination.page)"
    />

    <!-- Grid - loading -->
    <div v-if="store.loading" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
      <SkeletonCard v-for="i in skeletons" :key="i" />
    </div>

    <!-- Empty -->
    <EmptyState
      v-else-if="!store.error && !store.products.length"
      :title="search ? 'Sin resultados' : 'Sin productos'"
      :message="search ? `No encontramos productos para '${search}'` : 'Crea el primer producto de tu catálogo'"
      :icon="search ? 'search' : 'box'"
      :action-label="isAdmin && !search ? 'Crear producto' : ''"
      @action="showCreateModal = true"
    />

    <!-- Grid - products -->
    <div v-else-if="!store.loading" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
      <div v-for="p in store.products" :key="p.id" class="relative group/item">
        <ProductCard :product="p" @click="goToProduct" />
        <!-- Admin actions overlay -->
        <div
          v-if="isAdmin"
          class="absolute top-2 right-2 flex gap-1.5 opacity-0 group-hover/item:opacity-100 transition-opacity z-10"
        >
          <button
            class="btn-secondary btn-sm btn-icon shadow-card bg-white/90 backdrop-blur-sm"
            title="Editar"
            @click="openEdit(p, $event)"
          >
            <svg class="w-3.5 h-3.5" viewBox="0 0 16 16" fill="currentColor">
              <path d="M13.488 2.513a1.75 1.75 0 00-2.475 0L2.317 11.21a1.75 1.75 0 00-.449.768l-.697 2.681a.75.75 0 00.926.926l2.681-.697a1.75 1.75 0 00.768-.449L14.24 5.74a1.75 1.75 0 000-2.474zM12.073 3.573l.354.354-9.005 9.005-.354-.353.001-.004 9.004-9.002z"/>
            </svg>
          </button>
          <button
            class="btn-sm btn-icon shadow-card bg-white/90 backdrop-blur-sm text-danger-500 hover:bg-danger-50 border border-gray-200 rounded-lg transition-colors"
            title="Eliminar"
            @click="openDelete(p, $event)"
          >
            <svg class="w-3.5 h-3.5" viewBox="0 0 16 16" fill="currentColor">
              <path d="M6.5 1.75a.25.25 0 01.25-.25h2.5a.25.25 0 01.25.25V3h-3V1.75zm4.5 0V3h2.25a.75.75 0 010 1.5H2.75a.75.75 0 010-1.5H5V1.75C5 .784 5.784 0 6.75 0h2.5C10.216 0 11 .784 11 1.75zM4.496 6.675l.66 6.6a.25.25 0 00.249.225h5.19a.25.25 0 00.249-.225l.66-6.6a.75.75 0 011.492.149l-.66 6.6A1.748 1.748 0 0111.095 15h-5.19a1.75 1.75 0 01-1.741-1.575l-.66-6.6a.75.75 0 111.492-.15z"/>
            </svg>
          </button>
        </div>
      </div>
    </div>

    <!-- Pagination -->
    <Pagination
      v-if="!store.loading && store.pagination.totalPages > 1"
      :page="store.pagination.page"
      :total-pages="store.pagination.totalPages"
      :total-elements="store.pagination.totalElements"
      :page-size="12"
      @change="fetchProducts"
    />

    <!-- Modals -->
    <ProductForm
      v-if="showCreateModal"
      :loading="formLoading"
      :api-error="formApiError"
      @submit="handleCreate"
      @close="showCreateModal = false; formApiError = ''"
    />
    <ProductForm
      v-if="editTarget"
      :product="editTarget"
      :loading="formLoading"
      :api-error="formApiError"
      @submit="handleEdit"
      @close="editTarget = null; formApiError = ''"
    />
    <ConfirmModal
      v-if="showDeleteModal"
      title="Eliminar producto"
      :message="`¿Eliminar '${deleteName}'? Esta acción no se puede deshacer.`"
      confirm-label="Eliminar"
      :loading="deleteLoading"
      :danger="true"
      @confirm="handleDelete"
      @cancel="showDeleteModal = false"
    />
  </div>
</template>

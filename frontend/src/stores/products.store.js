import { defineStore } from 'pinia'
import { ref } from 'vue'
import { productsService } from '../services/products.service.js'
import { inventoryService } from '../services/inventory.service.js'

const CACHE_TTL_MS = 5 * 60 * 1000

export const useProductsStore = defineStore('products', () => {
  const products   = ref([])
  const pagination = ref({ page: 0, size: 12, totalElements: 0, totalPages: 0 })
  const filters    = ref({ status: null, search: '', sort: '' })
  const loading    = ref(false)
  const error      = ref(null)
  const cache      = ref({})

  function cacheKey(params) { return JSON.stringify(params) }

  function isCacheValid(key) {
    const entry = cache.value[key]
    return entry ? Date.now() - entry.timestamp < CACHE_TTL_MS : false
  }

  function invalidateListCache() {
    cache.value = Object.fromEntries(
      Object.entries(cache.value).filter(([k]) => k.startsWith('product-'))
    )
  }

  async function fetchProducts(params = {}) {
    const key = cacheKey(params)
    if (isCacheValid(key)) {
      const e = cache.value[key]
      products.value   = e.data
      pagination.value = e.pagination
      return
    }
    loading.value = true
    error.value   = null
    try {
      const { data } = await productsService.list(params)
      products.value   = data.data || []
      pagination.value = data.meta || pagination.value
      cache.value[key] = { data: products.value, pagination: pagination.value, timestamp: Date.now() }
    } catch (e) {
      error.value = e.message || 'Error al cargar productos'
      throw e
    } finally {
      loading.value = false
    }
  }

  async function fetchProduct(id) {
    const key = `product-${id}`
    if (isCacheValid(key)) return cache.value[key].data
    loading.value = true
    error.value   = null
    try {
      const { data } = await productsService.getById(id)
      const product = data.data
      cache.value[key] = { data: product, timestamp: Date.now() }
      return product
    } catch (e) {
      error.value = e.message || 'Error al cargar producto'
      throw e
    } finally {
      loading.value = false
    }
  }

  async function createProduct(productData, initialStock = 0) {
    const { data } = await productsService.create(productData)
    const product = data.data
    invalidateListCache()

    const stock = Number(initialStock || 0)
    if (product?.id && stock > 0) {
      try {
        await inventoryService.updateStock(product.id, stock)
      } catch (e) {
        // En esta prueba, el fallo al actualizar stock no bloquea la creación del producto
        // El usuario puede ajustar el stock manualmente desde Inventory Service si es necesario
        console.error('No se pudo establecer stock inicial', e)
      }
    }
    return product
  }

  async function updateProduct(id, productData) {
    const { data } = await productsService.update(id, productData)
    // Invalidate caches
    delete cache.value[`product-${id}`]
    invalidateListCache()
    return data.data
  }

  async function deleteProduct(id) {
    await productsService.delete(id)
    delete cache.value[`product-${id}`]
    invalidateListCache()
  }

  function clearCache() { cache.value = {} }

  return {
    products, pagination, filters, loading, error,
    fetchProducts, fetchProduct, createProduct, updateProduct, deleteProduct, clearCache,
  }
})

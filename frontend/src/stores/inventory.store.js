import { defineStore } from 'pinia'
import { ref } from 'vue'
import { inventoryService } from '../services/inventory.service.js'

export const useInventoryStore = defineStore('inventory', () => {
  const inventoryByProductId = ref({})
  const loading = ref(false)
  const error = ref(null)
  const purchaseLoading = ref(false)
  const purchaseResult = ref(null)

  async function fetchInventory(productId) {
    loading.value = true
    error.value = null
    try {
      const { data } = await inventoryService.getInventory(productId)
      const attrs = data?.data?.attributes || data?.data
      const available = attrs?.available ?? 0
      const reserved = attrs?.reserved ?? 0
      inventoryByProductId.value[productId] = { available, reserved }
      return { available, reserved }
    } catch (e) {
      error.value = e.message || 'Error al cargar inventario'
      inventoryByProductId.value[productId] = { available: 0, reserved: 0 }
      return { available: 0, reserved: 0 }
    } finally {
      loading.value = false
    }
  }

  async function executePurchase(productId, quantity) {
    purchaseLoading.value = true
    purchaseResult.value = null
    error.value = null
    const idempotencyKey = crypto.randomUUID()
    try {
      const { data } = await inventoryService.executePurchase(productId, quantity, idempotencyKey)
      purchaseResult.value = { success: true, data }
      const attrs = data?.data?.attributes || data?.data
      const prev = inventoryByProductId.value[productId] || { available: 0 }
      inventoryByProductId.value[productId] = { ...prev, available: prev.available - quantity }
      return data
    } catch (e) {
      purchaseResult.value = { success: false, error: e.message }
      error.value = e.message || 'Error al realizar compra'
      throw e
    } finally {
      purchaseLoading.value = false
    }
  }

  function retryLastPurchase() {
    purchaseResult.value = null
    error.value = null
  }

  return {
    inventoryByProductId,
    loading,
    error,
    purchaseLoading,
    purchaseResult,
    fetchInventory,
    executePurchase,
    retryLastPurchase,
  }
})

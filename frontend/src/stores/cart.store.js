import { defineStore } from 'pinia'
import { ref, computed, watch } from 'vue'

const STORAGE_KEY = 'store-cart-purchases'

export const useCartStore = defineStore('cart', () => {
  const items = ref([])

  function loadFromStorage() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY)
      if (!raw) return
      const parsed = JSON.parse(raw)
      if (Array.isArray(parsed)) {
        items.value = parsed
      }
    } catch {
      // ignore
    }
  }

  function persist() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(items.value))
    } catch {
      // ignore
    }
  }

  function addPurchase({ purchaseId, productId, name, unitPrice, quantity }) {
    const total = Number(unitPrice || 0) * Number(quantity || 0)
    items.value.unshift({
      id: purchaseId || crypto.randomUUID(),
      productId,
      name,
      unitPrice: Number(unitPrice || 0),
      quantity: Number(quantity || 0),
      total,
      createdAt: new Date().toISOString(),
    })
  }

  function clear() {
    items.value = []
  }

  const totalAmount = computed(() => items.value.reduce((acc, i) => acc + (i.total || 0), 0))
  const totalItems = computed(() => items.value.reduce((acc, i) => acc + (i.quantity || 0), 0))

  // Inicializar desde localStorage
  loadFromStorage()

  watch(
    items,
    () => {
      persist()
    },
    { deep: true }
  )

  return {
    items,
    totalAmount,
    totalItems,
    addPurchase,
    clear,
  }
})


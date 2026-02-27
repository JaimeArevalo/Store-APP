import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useInventoryStore } from './inventory.store'

vi.mock('../services/inventory.service.js', () => ({
  inventoryService: {
    getInventory: vi.fn(),
    executePurchase: vi.fn(),
  },
}))

import { inventoryService } from '../services/inventory.service.js'

describe('inventory.store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('executePurchase generates unique Idempotency-Key', async () => {
    const store = useInventoryStore()
    const productId = '123'
    const quantity = 2
    inventoryService.executePurchase.mockResolvedValue({
      data: { data: { attributes: { productId, quantity, status: 'SUCCESS' } } },
    })

    await store.executePurchase(productId, quantity)

    const call = inventoryService.executePurchase.mock.calls[0]
    const idempotencyKey = call[2]
    expect(idempotencyKey).toBeDefined()
    expect(typeof idempotencyKey).toBe('string')
    expect(idempotencyKey.length).toBeGreaterThan(10)
  })

  it('handles error 409', async () => {
    const store = useInventoryStore()
    const err = new Error('Stock insuficiente')
    err.response = { status: 409 }
    inventoryService.executePurchase.mockRejectedValue(err)

    await expect(store.executePurchase('123', 5)).rejects.toThrow()
  })

  it('handles error 503', async () => {
    const store = useInventoryStore()
    const err = new Error('Service Unavailable')
    err.response = { status: 503 }
    inventoryService.executePurchase.mockRejectedValue(err)

    await expect(store.executePurchase('123', 1)).rejects.toThrow()
  })
})

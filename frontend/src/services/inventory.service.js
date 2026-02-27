import { inventoryApi } from './api.service.js'

export const inventoryService = {
  getInventory(productId) {
    return inventoryApi.get(`/api/v1/inventory/${productId}`)
  },
  updateStock(productId, available) {
    return inventoryApi.put(`/api/v1/inventory/${productId}`, { available })
  },
  executePurchase(productId, quantity, idempotencyKey) {
    return inventoryApi.post(
      '/api/v1/purchases',
      {
        data: {
          type: 'purchases',
          attributes: { productId, quantity },
        },
      },
      { headers: { 'Idempotency-Key': idempotencyKey } }
    )
  },
  getPurchase(id) {
    return inventoryApi.get(`/api/v1/purchases/${id}`)
  },
}

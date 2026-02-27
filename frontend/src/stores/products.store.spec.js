import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useProductsStore } from './products.store'

vi.mock('../services/products.service.js', () => ({
  productsService: {
    list: vi.fn(),
    getById: vi.fn(),
  },
}))

import { productsService } from '../services/products.service.js'

describe('products.store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('fetchProducts uses cache when valid', async () => {
    const store = useProductsStore()
    const mockData = { data: [{ id: '1' }], meta: { page: 0 } }
    productsService.list.mockResolvedValue({ data: mockData })

    await store.fetchProducts({ page: 0 })
    expect(productsService.list).toHaveBeenCalledTimes(1)

    await store.fetchProducts({ page: 0 })
    expect(productsService.list).toHaveBeenCalledTimes(1)
  })

  it('fetchProducts calls API when cache expired', async () => {
    const store = useProductsStore()
    const mockData = { data: [], meta: {} }
    productsService.list.mockResolvedValue({ data: mockData })

    await store.fetchProducts({ page: 0 })
    store.clearCache()
    await store.fetchProducts({ page: 0 })

    expect(productsService.list).toHaveBeenCalledTimes(2)
  })

  it('clearCache works', async () => {
    const store = useProductsStore()
    productsService.list.mockResolvedValue({ data: { data: [], meta: {} } })
    await store.fetchProducts({ page: 0 })
    store.clearCache()
    expect(Object.keys(store.cache)).toHaveLength(0)
  })

  it('handles error in fetchProducts', async () => {
    const store = useProductsStore()
    productsService.list.mockRejectedValue(new Error('Network error'))

    await expect(store.fetchProducts({ page: 0 })).rejects.toThrow()
    expect(store.error).toBeTruthy()
  })
})

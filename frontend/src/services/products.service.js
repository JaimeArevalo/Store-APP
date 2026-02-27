import { productsApi } from './api.service.js'

export const productsService = {
  login(username, password) {
    return productsApi.post('/api/v1/auth/login', { username, password })
  },
  list(params = {}) {
    return productsApi.get('/api/v1/products', { params })
  },
  getById(id) {
    return productsApi.get(`/api/v1/products/${id}`)
  },
  create(data) {
    return productsApi.post('/api/v1/products', data)
  },
  update(id, data) {
    return productsApi.put(`/api/v1/products/${id}`, data)
  },
  delete(id) {
    return productsApi.delete(`/api/v1/products/${id}`)
  },
}

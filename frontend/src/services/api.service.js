import axios from 'axios'
import { useAuthStore } from '../stores/auth.store.js'

const productsBaseURL = import.meta.env.VITE_API_PRODUCTS_URL || 'http://localhost:8081'
const inventoryBaseURL = import.meta.env.VITE_API_INVENTORY_URL || 'http://localhost:8082'

const createInstance = (baseURL) => {
  const instance = axios.create({
    baseURL,
    timeout: 10000,
    headers: { 'Content-Type': 'application/json' },
  })

  instance.interceptors.request.use((config) => {
    const authStore = useAuthStore()
    if (authStore.token) {
      config.headers.Authorization = `Bearer ${authStore.token}`
    }
    config.headers['X-Correlation-ID'] = crypto.randomUUID()
    return config
  })

  instance.interceptors.response.use(
    (response) => response,
    (error) => {
      if (error.response?.status === 401) {
        const authStore = useAuthStore()
        authStore.logout()
        window.location.href = '/login'
      }
      if (error.response?.status === 404) {
        error.message = 'Recurso no encontrado'
      }
      if (error.response?.status === 409) {
        const detail = error.response?.data?.errors?.[0]?.detail
        error.message = detail || 'Conflicto'
      }
      if (error.response?.status === 422) {
        const detail = error.response?.data?.errors?.[0]?.detail
        error.message = detail || 'Error de validación'
      }
      if (error.response?.status === 503) {
        error.message = 'Servicio no disponible, intenta más tarde'
      }
      if (error.code === 'ECONNABORTED' || error.message?.includes('timeout')) {
        error.message = 'Tiempo de espera agotado'
      }
      return Promise.reject(error)
    }
  )

  return instance
}

export const productsApi = createInstance(productsBaseURL)
export const inventoryApi = createInstance(inventoryBaseURL)

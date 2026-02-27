import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { productsService } from '../services/products.service.js'

function parseJwt(token) {
  try {
    const payload = token.split('.')[1]
    return JSON.parse(atob(payload.replace(/-/g, '+').replace(/_/g, '/')))
  } catch { return {} }
}

export const useAuthStore = defineStore('auth', () => {
  const token   = ref(localStorage.getItem('token') || null)
  const user    = ref(null)
  const payload = ref(token.value ? parseJwt(token.value) : {})

  const isAuthenticated = computed(() => !!token.value)
  const username        = computed(() => user.value?.username ?? payload.value?.sub ?? 'Usuario')
  const roles           = computed(() => {
    const r = payload.value?.roles ?? payload.value?.role ?? payload.value?.authorities ?? []
    return Array.isArray(r) ? r : [r]
  })
  const isAdmin = computed(() => roles.value.some(r =>
    String(r).toUpperCase().includes('ADMIN') || String(r?.authority ?? '').toUpperCase().includes('ADMIN')
  ))

  async function login(usernameVal, password) {
    const { data } = await productsService.login(usernameVal, password)
    token.value   = data.token
    payload.value = parseJwt(data.token)
    user.value    = { username: usernameVal }
    localStorage.setItem('token', data.token)
    return data
  }

  function logout() {
    token.value   = null
    user.value    = null
    payload.value = {}
    localStorage.removeItem('token')
  }

  function initializeAuth() {
    const stored = localStorage.getItem('token')
    if (stored) {
      token.value   = stored
      payload.value = parseJwt(stored)
    }
  }

  return { token, user, isAuthenticated, username, roles, isAdmin, login, logout, initializeAuth }
})

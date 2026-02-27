import { defineStore } from 'pinia'
import { ref } from 'vue'

let _idCounter = 0

export const useUiStore = defineStore('ui', () => {
  const toasts = ref([])

  function addToast({ type = 'info', title, message, duration = 4000 }) {
    const id = ++_idCounter
    toasts.value.push({ id, type, title, message, removing: false })
    if (duration > 0) {
      setTimeout(() => removeToast(id), duration)
    }
    return id
  }

  function removeToast(id) {
    const idx = toasts.value.findIndex(t => t.id === id)
    if (idx !== -1) {
      toasts.value[idx].removing = true
      setTimeout(() => {
        toasts.value = toasts.value.filter(t => t.id !== id)
      }, 300)
    }
  }

  const success = (message, title = 'Exitoso')  => addToast({ type: 'success', title, message })
  const error   = (message, title = 'Error')    => addToast({ type: 'error',   title, message })
  const warning = (message, title = 'Atención') => addToast({ type: 'warning', title, message })
  const info    = (message, title = 'Info')     => addToast({ type: 'info',    title, message })

  return { toasts, addToast, removeToast, success, error, warning, info }
})

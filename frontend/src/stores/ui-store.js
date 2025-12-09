import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUiStore = defineStore('ui', () => {
  const toasts = ref([])

  const addToast = (message, type = 'info', timeout = 5000) => {
    const id = Date.now()
    toasts.value.push({ id, message, type })
    setTimeout(() => {
      removeToast(id)
    }, timeout)
  }

  const removeToast = (toastId) => {
    const index = toasts.value.findIndex((t) => t.id === toastId)
    toasts.value.splice(index, 1)
  }

  const clearToasts = () => {
    toasts.value = []
  }

  return { toasts, addToast, removeToast, clearToasts }
})

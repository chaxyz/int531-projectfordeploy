import { useStatusApi } from '@/composables/status-api'
import { useUiStore } from '@/stores/ui-store'
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from './auth-store'
import { useTaskStore } from './task-store'

export const useStatusStore = defineStore('status', () => {
  const route = useRoute()
  const router = useRouter()
  const statusApi = useStatusApi()
  const uiStore = useUiStore()
  const authStore = useAuthStore()
  const taskStore = useTaskStore()

  const statuses = ref([])
  const status = ref(null)
  const noStatus = ref(null)
  const loading = ref(false)
  const loaded = ref(false)

  const getStatuses = async () => {
    if (loaded.value) return
    if (loading.value) return
    loading.value = true
    const data = await statusApi.getStatuses(route.params.boardId)

    if (!data || data.error) return handleError(data)

    statuses.value = data

    noStatus.value = statuses.value.find((status) => status.name === 'No Status')

    loading.value = false
    loaded.value = true
  }

  const getStatus = async (statusId) => {
    const data = await statusApi.getStatus(route.params.boardId, statusId)

    if (!data || data.error) {
      return handleError({
        ...data,
        id: statusId
      })
    }

    status.value = data
  }

  const createStatus = async (newStatus) => {
    const data = await statusApi.createStatus(route.params.boardId, newStatus)

    if (!data || data.error) return handleError(data)

    statuses.value.push(data)
    uiStore.addToast('The status has been successfully added', 'success')
    return router.push({ name: 'status-list', params: { boardId: route.params.boardId } })
  }

  const updateStatus = async (statusId, updatedStatus) => {
    const data = await statusApi.updateStatus(route.params.boardId, statusId, updatedStatus)

    if (!data || data.error) return handleError(data)

    const index = statuses.value.findIndex((t) => t.id === statusId)
    if (index === -1) return resetStatus()

    taskStore.updateTaskStatus(statusId, data)

    statuses.value[index] = data

    uiStore.addToast('The status has been successfully updated', 'success')
    return router.push({ name: 'status-list', params: { boardId: route.params.boardId } })
  }

  const deleteStatus = async (transferStatusId) => {
    const statusId = status.value.id
    const data = await statusApi.deleteStatus(route.params.boardId, statusId, transferStatusId)

    if (!data || data.error) return handleError(data)

    removeFromStatuses(statusId)

    uiStore.addToast('The status has been successfully deleted', 'success')

    const transferedStatus = statuses.value.find((t) => t.id === transferStatusId)
    if (transferedStatus) {
      taskStore.transferStatus(statusId, transferedStatus)
    }
    resetStatus()
    return router.push({ name: 'status-list', params: { boardId: route.params.boardId } })
  }

  const removeFromStatuses = (statusId) => {
    const index = statuses.value.findIndex((t) => t.id === statusId)
    if (index === -1) return
    statuses.value.splice(index, 1)
  }

  const resetStatus = () => {
    status.value = null
  }

  const clearStatuses = () => {
    statuses.value = []
    resetStatus()
    loaded.value = false
  }

  const handleError = (data) => {
    resetStatus()

    if (!data.status || data.status === 401) {
      uiStore.addToast('You are not authorized to perform this action', 'error')
      return authStore.logout()
    }

    if (data.status === 403) {
      uiStore.addToast('Access denied, you do not have permission to view this page.', 'error')
      window.alert('Access denied, you do not have permission to view this page.')
      return router.push({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
    }

    if (data.status === 404) {
      uiStore.addToast('The status does not exist', 'error')
      if (data.id) removeFromStatuses(data.id)
      return router.push({ name: 'status-list', params: { boardId: route.params.boardId } })
    }

    uiStore.addToast(data.message || 'An error has occurred', 'error')
    return router.push({ name: 'status-list', params: { boardId: route.params.boardId } })
  }

  return {
    statuses,
    status,
    loading,
    loaded,
    getStatuses,
    getStatus,
    createStatus,
    updateStatus,
    deleteStatus,
    resetStatus,
    noStatus,
    clearStatuses
  }
})

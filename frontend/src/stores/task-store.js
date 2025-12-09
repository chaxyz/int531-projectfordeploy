import { useTaskApi } from '@/composables/task-api'
import { useAuthStore } from '@/stores/auth-store'
import { useUiStore } from '@/stores/ui-store'
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

export const useTaskStore = defineStore('task', () => {
  const route = useRoute()
  const router = useRouter()
  const taskApi = useTaskApi()
  const uiStore = useUiStore()
  const authStore = useAuthStore()

  const tasks = ref([])
  const task = ref(null)
  const taskDeleting = ref(null)
  const sort = ref(null)
  const filterStatuses = ref([])
  const loading = ref(false)
  const loaded = ref(false)

  const getTasks = async () => {
    if (loaded.value) return
    if (loading.value) return
    loading.value = true

    const data = await taskApi.getTasks(route.params.boardId, sort.value, filterStatuses.value)

    if (!data || data.error) return handleError(data)

    tasks.value = data

    loading.value = false
    loaded.value = true
  }

  const getTask = async (taskId) => {
    const data = await taskApi.getTask(route.params.boardId, taskId)

    if (!data || data.error) {
      return handleError({
        ...data,
        id: taskId
      })
    }

    task.value = data
  }

  const createTask = async (newTask) => {
    const data = await taskApi.createTask(route.params.boardId, newTask)

    if (!data || data.error) return handleError(data)

    if (filterStatuses.value.length) {
      if (!filterStatuses.value.includes(data.status.name)) return resetTask()
    }

    tasks.value.push(data)
    uiStore.addToast('The task has been successfully added', 'success')

    return router.push({ name: 'board-detail', params: { boardId: route.params.boardId } })
  }

  const updateTask = async (taskId, updatedTask) => {
    const data = await taskApi.updateTask(route.params.boardId, taskId, updatedTask)

    if (!data || data.error) return handleError(data)

    const index = tasks.value.findIndex((t) => t.id === taskId)
    if (index === -1) return resetTask()

    tasks.value[index] = data
    uiStore.addToast('The task has been successfully updated', 'success')

    return router.push({ name: 'board-detail', params: { boardId: route.params.boardId } })
  }

  const deleteTask = async (taskId) => {
    const data = await taskApi.deleteTask(route.params.boardId, taskId)

    if (!data || data.error) {
      return handleError({
        ...data,
        id: taskId
      })
    }

    removeFromTasks(taskId)

    uiStore.addToast('The task has been successfully deleted', 'success')
    return router.push({ name: 'board-detail', params: { boardId: route.params.boardId } })
  }

  const handleError = (data) => {
    resetTask()

    if (data.status === 401) {
      uiStore.addToast('You are not authorized to perform this action', 'error')
      return authStore.logout()
    }

    if (data.status === 403) {
      uiStore.addToast('Access denied, you do not have permission to view this page.', 'error')
      window.alert('Access denied, you do not have permission to view this page.')
      return router.push({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
    }

    if (data.status === 404) {
      uiStore.addToast('The task does not exist', 'error')
      if (data.id) removeFromTasks(data.id)
      return router.push({ name: 'board-detail', params: { boardId: route.params.boardId } })
    }

    uiStore.addToast(data.message || 'An error has occurred', 'error')
    return router.push({ name: 'board-detail', params: { boardId: route.params.boardId } })
  }

  const resetTask = () => {
    task.value = null
  }

  const clearTasks = () => {
    tasks.value = []
    resetTask()
    loaded.value = false
  }

  const removeFromTasks = (taskId) => {
    const index = tasks.value.findIndex((t) => t.id === taskId)
    if (index === -1) return
    tasks.value.splice(index, 1)
  }

  const sortCycle = () => {
    if (sort.value === 'asc') {
      sort.value = 'desc'
    } else if (sort.value === 'desc') {
      sort.value = null
    } else {
      sort.value = 'asc'
    }

    loaded.value = false
    getTasks()
  }

  const updateTaskStatus = (statusId, updatedStatus) => {
    tasks.value = tasks.value.map((t) => {
      if (t.status.id === statusId) {
        t.status = updatedStatus
      }
      return t
    })
  }

  const transferStatus = async (statusId, transferStatus) => {
    tasks.value = tasks.value.map((t) => {
      if (t.status.id === statusId) {
        t.status = transferStatus
      }
      return t
    })
  }

  const addFilterStatus = (statusName) => {
    filterStatuses.value.push(statusName)
    loaded.value = false
    getTasks()
  }

  const removeFilterStatus = (statusName) => {
    const index = filterStatuses.value.indexOf(statusName)
    if (index === -1) return
    filterStatuses.value.splice(index, 1)
    loaded.value = false
    getTasks()
  }

  const toggleFilterStatus = (statusName) => {
    if (filterStatuses.value.includes(statusName)) {
      removeFilterStatus(statusName)
    } else {
      addFilterStatus(statusName)
    }
  }

  const clearFilterStatuses = () => {
    filterStatuses.value = []
    loaded.value = false
    getTasks()
  }

  const setTaskDeleting = (task) => {
    taskDeleting.value = task
  }

  const resetTaskDeleting = () => {
    taskDeleting.value = null
  }

  const previewAttachment = async (attachmentId) => {
    try {
      const blob = await taskApi.previewAttachment(attachmentId)
      return URL.createObjectURL(blob)
    } catch (error) {
      console.error('Error previewing attachment:', error)
    }
  }

  const downloadAttachment = async (blobUrl, filename) => {
    try {
      const triggerDownload = (url, fileName) => {
        const link = document.createElement('a')
        link.href = url
        link.download = fileName
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        URL.revokeObjectURL(url)
      }

      triggerDownload(blobUrl, filename)
    } catch (error) {
      console.error('Error downloading attachment:', error)
    }
  }

  return {
    tasks,
    task,
    sort,
    resetTask,
    filterStatuses,
    loading,
    loaded,
    getTasks,
    getTask,
    createTask,
    updateTask,
    deleteTask,
    sortCycle,
    addFilterStatus,
    removeFilterStatus,
    toggleFilterStatus,
    clearFilterStatuses,
    taskDeleting,
    setTaskDeleting,
    resetTaskDeleting,
    transferStatus,
    clearTasks,
    updateTaskStatus,
    previewAttachment,
    downloadAttachment
  }
})

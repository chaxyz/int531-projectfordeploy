import {
  createItem,
  deleteItem,
  fetchApiResponse,
  getAuthType,
  getItemById,
  getItems,
  getToken
} from '@/utils/fetch-util'
import { useAuthStore } from '@/stores/auth-store'

const baseUrl = `${import.meta.env.VITE_API_ENDPOINT}/v3/boards`
export const useTaskApi = () => {
  const userStore = useAuthStore()

  const getTasks = async (boardId, sort, filterStatuses) => {
    return getItems(
      `${baseUrl}/${boardId}/tasks${sort ? `?sortBy=status.name&sortDirection=${sort}` : ''}${filterStatuses?.length ? `${sort ? '&' : '?'}filterStatuses=${filterStatuses.join(',')}` : ''}`
    )
  }

  const getTask = async (boardId, taskId) => {
    return getItemById(`${baseUrl}/${boardId}/tasks`, taskId)
  }

  const createTask = async (boardId, task) => {
    return createItem(`${baseUrl}/${boardId}/tasks`, {
      ...task,
      title: task.title.trim(),
      description: task.description?.trim(),
      assignees: task.assignees?.trim()
    })
  }

  const updateTask = async (boardId, taskId, task) => {
    const endpoint = `${baseUrl}/${boardId}/tasks/${taskId}`
    try {
      const token = getToken()

      const formData = new FormData()
      const dataBlob = new Blob(
        [
          JSON.stringify({
            ...task,
            title: task.title.trim(),
            description: task.description?.trim(),
            assignees: task.assignees?.trim()
          })
        ],
        { type: 'application/json' }
      )
      formData.append('data', dataBlob)

      const deleteFileIdsBlob = new Blob([JSON.stringify(task.deletedIds)], {
        type: 'application/json'
      })
      formData.append('delete_attachment_ids', deleteFileIdsBlob)

      if (task.attachments && task.attachments.length) {
        task.attachments.forEach((a) => {
          if (a.error || !a.file) return
          formData.append('files', a.file)
        })
      }

      const response = await fetch(endpoint, {
        method: 'PUT',
        body: formData,
        headers: {
          Authorization: token ? `Bearer ${token}` : undefined,
          'Auth-Type': getAuthType()
        }
      })

      if (response.status === 401) {
        const refreshed = await userStore.doRefreshToken()
        if (refreshed) return updateTask(boardId, taskId, task)
      }

      if (!response.ok) {
        throw new Error(response.status)
      }

      const data = await response.json()

      return data
    } catch (error) {
      return { status: parseInt(error.message), error: true }
    }
  }

  const deleteTask = async (boardId, taskId) => {
    return deleteItem(`${baseUrl}/${boardId}/tasks`, taskId)
  }

  const previewAttachment = async (attachmentId) => {
    const response = await fetchApiResponse(
      `${import.meta.env.VITE_API_ENDPOINT}/v3/attachments/${attachmentId}/preview`,
      {}
    )

    return response.blob()
  }

  return {
    getTasks,
    getTask,
    createTask,
    updateTask,
    deleteTask,
    previewAttachment
  }
}

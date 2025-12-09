import { createItem, deleteItem, getItemById, getItems, updateItemPut } from '@/utils/fetch-util'

const baseUrl = `${import.meta.env.VITE_API_ENDPOINT}/v3/boards`

export const useStatusApi = () => {
  const getStatuses = async (boardId) => {
    return getItems(`${baseUrl}/${boardId}/statuses`)
  }

  const getStatus = async (boardId, statusId) => {
    return getItemById(`${baseUrl}/${boardId}/statuses`, statusId)
  }

  const createStatus = async (boardId, status) => {
    return createItem(`${baseUrl}/${boardId}/statuses`, {
      ...status,
      name: status.name.trim(),
      description: status.description?.trim(),
      color: status.color?.trim()
    })
  }

  const updateStatus = async (boardId, statusId, status) => {
    return updateItemPut(`${baseUrl}/${boardId}/statuses`, statusId, {
      ...status,
      name: status.name.trim(),
      description: status.description?.trim(),
      color: status.color?.trim()
    })
  }

  const deleteStatus = async (boardId, statusId, transferStatusId) => {
    if (!statusId) return
    if (transferStatusId === undefined)
      return deleteItem(`${baseUrl}/${boardId}/statuses`, statusId)
    return deleteItem(`${baseUrl}/${boardId}/statuses`, statusId + `/${transferStatusId}`)
  }

  return {
    getStatuses,
    getStatus,
    createStatus,
    updateStatus,
    deleteStatus
  }
}

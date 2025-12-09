import { createItem, deleteItem, getItemById, getItems, updateItemPatch } from '@/utils/fetch-util'

const url = `${import.meta.env.VITE_API_ENDPOINT}/v3/boards`

export const useBoardApi = () => {
  const getBoards = async () => {
    return getItems(url)
  }

  const getBoard = async (boardId) => {
    return getItemById(url, boardId)
  }

  const createBoard = async (board) => {
    return createItem(url, {
      ...board,
      name: board.name.trim()
    })
  }

  const deleteBoard = async (boardId) => {
    return deleteItem(url, boardId)
  }

  const updateBoard = async (boardId, board) => {
    return updateItemPatch(url, boardId, {
      ...board,
      name: board.name.trim()
    })
  }

  /* Collaborators */
  const addCollaborator = async (boardId, collab) => {
    return createItem(`${url}/${boardId}/collabs`, {
      ...collab,
      email: collab.email.trim()
    })
  }

  const removeCollaborator = async (boardId, collabId) => {
    return deleteItem(`${url}/${boardId}/collabs`, collabId)
  }

  const updateCollaborator = async (boardId, collabId, collab) => {
    return updateItemPatch(`${url}/${boardId}/collabs`, collabId, {
      ...collab,
      email: collab.email.trim()
    })
  }

  const getStatusCollaborator = async (boardId) => {
    return getItems(`${url}/${boardId}/collabs/status`)
  }

  const acceptOrRejectCollaborator = async (boardId, status) => {
    return updateItemPatch(`${url}`, `${boardId}/collabs/status`, {
      status
    })
  }

  return {
    getBoards,
    getBoard,
    createBoard,
    updateBoard,
    addCollaborator,
    removeCollaborator,
    updateCollaborator,
    getStatusCollaborator,
    acceptOrRejectCollaborator,
    deleteBoard
  }
}

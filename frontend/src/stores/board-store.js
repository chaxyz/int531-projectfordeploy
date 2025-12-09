import { useBoardApi } from '@/composables/board-api'
import { useUiStore } from '@/stores/ui-store'
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from './auth-store'
import { useStatusStore } from './status-store'
import { useTaskStore } from './task-store'

export const useBoardStore = defineStore('board', () => {
  const router = useRouter()
  const boardApi = useBoardApi()
  const uiStore = useUiStore()
  const authStore = useAuthStore()

  const taskStore = useTaskStore()
  const statusStore = useStatusStore()

  const boards = ref([])
  const collabBoards = ref([])
  const board = ref(null)
  const deletingBoard = ref(null)
  const boardCreating = ref(false)
  const boardAddingCollab = ref(false)
  const boardLeaving = ref(null)
  const collabDeleting = ref(null)
  const collabEditing = ref(null)
  const loading = ref(false)
  const currentPendingCollab = ref(null)

  const pendingCollab = computed(() => {
    return board.value?.collabs.filter((c) => c.status === 'PENDING')
  })

  const acceptedCollab = computed(() => {
    return board.value?.collabs.filter((c) => c.status === 'ACCEPTED')
  })

  const getBoards = async () => {
    // if (!authStore.isLogged) {
    //   authStore.logout()
    //   return
    // }

    if (loading.value) return
    loading.value = true

    const data = await boardApi.getBoards()

    if (!data || data.error) return handleError(data)

    boards.value = data.personalBoards
    collabBoards.value = data.collabBoards

    loading.value = false

    taskStore.clearTasks()
    statusStore.clearStatuses()
  }

  const getBoard = async (boardId) => {
    if (board.value && board.value.id === boardId) return board.value
    const data = await boardApi.getBoard(boardId)

    if (!data || data.error) {
      return handleError({
        ...data,
        id: boardId
      })
    }

    board.value = data
    return data
  }

  const createBoard = async (board) => {
    const data = await boardApi.createBoard(board)

    if (!data || data.error) return handleError(data)

    boardCreating.value = false
    boards.value.push(data)
    uiStore.addToast('The board has been successfully added', 'success')

    return router.push({ name: 'board-detail', params: { boardId: data.id } })
  }

  const deleteBoard = async (boardId) => {
    resetDeletingBoard()

    const data = await boardApi.deleteBoard(boardId)

    if (!data || data.error) return handleError(data)

    removeFromBoards(boardId)

    uiStore.addToast('The board has been successfully deleted', 'success')

    return router.push({ name: 'board-list' })
  }

  const addCollaborator = async (collab) => {
    if (!board.value) return
    const data = await boardApi.addCollaborator(board.value.id, collab)

    if (!data || data.error) return handleErrorCollab(data)

    resetAddingCollaborator()
    board.value.collabs.push(data)
    uiStore.addToast('The collaborator has been successfully added', 'success')
  }

  const deleteCollaborator = async (boardId, collabId, isLeaving = false) => {
    const data = await boardApi.removeCollaborator(boardId, collabId)

    if (!data || data.error) {
      return handleErrorCollab({
        ...data,
        id: collabId
      })
    }

    if (isLeaving) {
      resetLeavingBoard()
      const index = collabBoards.value.findIndex((b) => b.id === boardId)
      if (index === -1) return
      collabBoards.value.splice(index, 1)
      uiStore.addToast('You have left the board', 'success')
      return router.push({ name: 'board-list' })
    }

    resetLeavingBoard()
    resetDeletingCollaborator()
    removeCollabFromCurrentBoard(collabId)
    uiStore.addToast('The collaborator has been successfully removed', 'success')
  }

  const updateCollaborator = async (boardId, collabId, collab) => {
    const data = await boardApi.updateCollaborator(boardId, collabId, collab)

    if (!data || data.error) {
      return handleErrorCollab({
        ...data,
        id: collabId
      })
    }

    resetEditingCollaborator()
    const index = board.value.collabs.findIndex((c) => c.oid === collabId)
    if (index === -1) return
    board.value.collabs[index] = data
    uiStore.addToast('The collaborator has been successfully updated', 'success')
  }

  const toggleBoardVisibility = async (boardId) => {
    const currentVisibility = board.value.visibility
    const visibility = currentVisibility === 'PUBLIC' ? 'PRIVATE' : 'PUBLIC'
    board.value.visibility = visibility

    const data = await boardApi.updateBoard(boardId, board.value)

    if (!data || data.error) {
      board.value.visibility = currentVisibility

      if (data.status === 403) {
        uiStore.addToast('You do not have permission to perform this action', 'error')
        return window.alert('you do not have permission')
      }

      if (data.status === 500) {
        uiStore.addToast('There is a problem. Please try again later.', 'error')
        return window.alert('There is a problem. Please try again later.')
      }

      return handleError(data)
    }

    uiStore.addToast('The board visibility has been successfully updated', 'success')
  }

  const removeFromBoards = (boardId) => {
    const index = boards.value.findIndex((t) => t.id === boardId)
    if (index === -1) return
    boards.value.splice(index, 1)
  }

  const removeCollabFromCurrentBoard = (collabId) => {
    if (!board.value) return
    const index = board.value.collabs.findIndex((c) => c.oid === collabId)
    if (index === -1) return
    board.value.collabs.splice(index, 1)
  }

  const resetBoard = () => {
    board.value = null
  }

  const creatingBoard = () => {
    boardCreating.value = true
  }

  const resetBoardCreating = () => {
    boardCreating.value = false
  }

  const leavingBoard = (board) => {
    boardLeaving.value = board
  }

  const resetLeavingBoard = () => {
    boardLeaving.value = null
  }

  const addingCollaborator = () => {
    boardAddingCollab.value = true
  }

  const resetAddingCollaborator = () => {
    boardAddingCollab.value = false
  }

  const deletingCollaborator = (collab) => {
    collabDeleting.value = collab
  }

  const resetDeletingCollaborator = () => {
    collabDeleting.value = null
  }

  const editingCollaborator = (collab) => {
    collabEditing.value = collab
  }

  const resetEditingCollaborator = () => {
    collabEditing.value = null
  }

  const resetDeletingBoard = () => {
    deletingBoard.value = null
  }

  const setDeletingBoard = (board) => {
    deletingBoard.value = board
  }

  const handleError = async (data) => {
    loading.value = false

    resetBoard()
    resetBoardCreating()

    if (data.status === 401) {
      uiStore.addToast('Your session has expired. Please log in again.', 'error')
      return router.push({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
    }

    if (data.status === 403) {
      uiStore.addToast('Access denied, you do not have permission to view this page.', 'error')
      return window.alert('Access denied, you do not have permission to view this page.')
      // return router.push({ name: 'login' })
    }

    if (data.status === 404) {
      uiStore.addToast('The board is not found', 'error')
      if (data.id) removeFromBoards(data.id)
      return router.push({ name: 'board-list' })
    }

    uiStore.addToast(data.message || 'An error has occurred', 'error')
    return router.push({ name: 'board-list' })
  }

  const handleErrorCollab = async (data) => {
    resetDeletingCollaborator()

    if (data.status === 401) {
      resetAddingCollaborator()
      uiStore.addToast('Your session has expired. Please log in again.', 'error')
      return router.push({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
    }

    if (data.status === 403) {
      resetAddingCollaborator()
      uiStore.addToast('You do not have permission to add board collaborator.', 'error')
      return window.alert('You do not have permission to add board collaborator.')
      // return router.push({ name: 'login' })
    }

    if (data.status === 404) {
      uiStore.addToast('The user does not exists.', 'error')
      if (data.id) removeCollabFromCurrentBoard(data.id)
      window.alert('The user does not exists.')
      return router.push({ name: 'board-collab', params: { boardId: data.boardId } })
    }

    if (data.status === 409) {
      uiStore.addToast('The user is already the collaborator of this board.', 'error')
      window.alert('The user is already the collaborator of this board.')
      return router.push({ name: 'board-collab', params: { boardId: data.boardId } })
    }

    resetAddingCollaborator()
    uiStore.addToast(data.message || 'An error has occurred', 'error')
    return router.push({ name: 'board-collab', params: { boardId: data.boardId } })
  }

  const getStatusCollaborator = async (boardId) => {
    currentPendingCollab.value = null

    const data = await boardApi.getStatusCollaborator(boardId)

    if (!data || data.error) {
      if (data.status === 401) {
        uiStore.addToast('Please log in to view this page.', 'error')
        return router.push({
          name: 'login',
          query: { redirect: router.currentRoute.value.fullPath }
        })
      }

      window.alert("Sorry, we couldn't find your active invitation to this board.")
      uiStore.addToast(
        data.message || "Sorry, we couldn't find your active invitation to this board.",
        'error'
      )
      return router.push({ name: 'board-list' })
    }

    currentPendingCollab.value = data

    return data
  }

  const acceptOrRejectCollaborator = async (boardId, status) => {
    const data = await boardApi.acceptOrRejectCollaborator(boardId, status)

    if (!data || data.error) {
      if (data.status === 401) {
        uiStore.addToast('Please log in to view this page.', 'error')
        return router.push({
          name: 'login',
          query: { redirect: router.currentRoute.value.fullPath }
        })
      }
      return
    }

    currentPendingCollab.value = null

    if (status === 'ACCEPTED') {
      router.push({ name: 'board-detail', params: { boardId } })
      uiStore.addToast('You have accepted the invitation', 'success')
    } else {
      router.push({ name: 'board-list' })
      uiStore.addToast('You have rejected the invitation', 'success')
    }
  }

  const isCurrentBoardOwner = computed(() => {
    const user = authStore.user
    const currentBoard = board.value
    return !!(user && currentBoard?.owner && currentBoard.owner.id === user.oid)
  })

  const isCurrentBoardEditor = computed(() => {
    const user = authStore.user
    const currentBoard = board.value
    if (!user || !currentBoard) return false

    const isEditor = currentBoard.collabs.some(
      (c) => c.oid === user.oid && c.accessRight === 'WRITE' && c.status === 'ACCEPTED'
    )
    return isCurrentBoardOwner.value || !!isEditor
  })

  const isCurrentBoardViewer = computed(() => {
    const user = authStore.user
    const currentBoard = board.value
    if (!currentBoard) return false

    const hasReadAccess = currentBoard.collabs.some(
      (c) => user && c.oid === user.oid && c.accessRight === 'READ' && c.status === 'ACCEPTED'
    )

    return (
      currentBoard.visibility === 'PUBLIC' ||
      isCurrentBoardEditor.value ||
      isCurrentBoardOwner.value ||
      !!hasReadAccess
    )
  })

  return {
    boards,
    collabBoards,
    pendingCollab,
    acceptedCollab,
    board,
    getBoards,
    getBoard,
    boardCreating,
    boardAddingCollab,
    resetBoard,
    resetBoardCreating,
    creatingBoard,
    createBoard,
    addingCollaborator,
    resetAddingCollaborator,
    toggleBoardVisibility,
    isCurrentBoardEditor,
    isCurrentBoardViewer,
    isCurrentBoardOwner,
    addCollaborator,
    deletingCollaborator,
    resetDeletingCollaborator,
    collabDeleting,
    deleteCollaborator,
    editingCollaborator,
    resetEditingCollaborator,
    collabEditing,
    updateCollaborator,
    leavingBoard,
    resetLeavingBoard,
    boardLeaving,
    getStatusCollaborator,
    currentPendingCollab,
    acceptOrRejectCollaborator,
    deleteBoard,
    deletingBoard,
    resetDeletingBoard,
    setDeletingBoard
  }
})

<script setup>
import BoardList from '@/components/boards/BoardList.vue'
import ConfirmModal from '@/components/ui/ConfirmModal.vue'
import { useAuthStore } from '@/stores/auth-store'
import { useBoardStore } from '@/stores/board-store'
import { onMounted, ref } from 'vue'
import BoardCollabList from '@/components/boards/BoardCollabList.vue'

const boardStore = useBoardStore()
const authStore = useAuthStore()

const boardData = ref({ name: '' })

const handleCreate = async () => {
  if (!boardData.value) return
  await boardStore.createBoard(boardData.value)
}

const handleLeave = async () => {
  if (!boardStore.boardLeaving) return
  await boardStore.deleteCollaborator(boardStore.boardLeaving.id, authStore.user?.oid, true)
}

const handleDelete = async () => {
  if (!boardStore.deletingBoard) return
  await boardStore.deleteBoard(boardStore.deletingBoard.id)
}

onMounted(async () => {
  await boardStore.getBoards()

  // if (boardStore.boards.length === 1 && boardStore.collabBoards.length === 0) {
  //   const board = boardStore.boards[0]
  //   if (board.owner.id === authStore.user?.oid) {
  //     return router.push(`/board/${board.id}`)
  //   }
  // }

  if (authStore.isLogged) {
    boardData.value = {
      name: `${authStore.user.name} personal board`
    }
  }
})
</script>

<template>
  <main>
    <BoardList />
    <h1 class="my-4" />
    <BoardCollabList />
    <ConfirmModal
      :show="!!boardStore.boardCreating"
      :confim-button-disabled="!boardData || !boardData.name"
      @confirm="handleCreate"
      @cancel="boardStore.resetBoardCreating"
      :confim-button-label="'Create'"
    >
      <template #title>
        <h2>Create Board</h2>
      </template>
      <div>
        <input
          v-model="boardData.name"
          type="text"
          class="itbkk-board-name input input-bordered w-full"
          placeholder="Board Name"
          maxlength="120"
        />
      </div>
    </ConfirmModal>
    <ConfirmModal
      :show="!!boardStore.boardLeaving"
      @confirm="handleLeave"
      @cancel="boardStore.resetLeavingBoard"
      :confim-button-label="'Leave'"
    >
      <template #title>
        <h2>Leave Board</h2>
      </template>
      <div>
        <h1 class="text-lg font-bold text-gray-900 mb-4">
          Do you want to leave this
          <span class="text-red-500">"{{ boardStore.boardLeaving?.name }}""</span> board?
        </h1>
      </div>
    </ConfirmModal>
    <ConfirmModal
      :show="!!boardStore.deletingBoard"
      @confirm="handleDelete"
      @cancel="boardStore.resetDeletingBoard"
      :confim-button-label="'Delete'"
    >
      <template #title>
        <h2>Delete Board</h2>
      </template>
      <div>
        <h1 class="text-lg font-bold text-gray-900 mb-4">
          Do you want to delete this
          <span class="text-red-500">"{{ boardStore.deletingBoard?.name }}""</span> board?
        </h1>

        <p class="text-sm text-gray-500">All tasks, statuses, and collaborators will be deleted.</p>
      </div>
    </ConfirmModal>
  </main>
</template>

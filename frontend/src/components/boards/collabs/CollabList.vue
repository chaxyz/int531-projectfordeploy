<script setup>
import { useBoardStore } from '@/stores/board-store'
import CollabItem from './CollabItem.vue'
import CollabAddButton from './CollabAddButton.vue'
import ConfirmModal from '@/components/ui/ConfirmModal.vue'

const boardStore = useBoardStore()

const handleDeleteCollab = () => {
  boardStore.deleteCollaborator(boardStore.board.id, boardStore.collabDeleting?.oid)
}

const handleEditCollab = () => {
  boardStore.updateCollaborator(
    boardStore.board.id,
    boardStore.collabEditing?.oid,
    boardStore.collabEditing
  )
}

const handleResetChangeCollab = () => {
  boardStore.resetEditingCollaborator()
}
</script>

<template>
  <div class="flex flex-col bg-white rounded-3xl p-10">
    <div class="flex flex-col md:flex-row md:gap-4 w-full justify-between items-center">
      <h1 class="itbkk-collab-board text-sm md:text-2xl font-bold text-gray-900 mb-4">
        Collab List
        <span class="text-sm text-gray-500">({{ boardStore.acceptedCollab.length }})</span>
      </h1>
      <CollabAddButton />
    </div>
    <div
      class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5 mt-4"
      v-if="boardStore.acceptedCollab"
    >
      <CollabItem v-for="collab in boardStore.acceptedCollab" :key="collab.oid" :data="collab" />
    </div>
    <h2
      v-if="boardStore.acceptedCollab.length <= 0"
      class="text-center text-gray-500 font-bold text-sm md:text-lg"
    >
      No Collaborator Found
    </h2>

    <div class="flex flex-col md:flex-row md:gap-4 w-full justify-between items-center mt-4">
      <h1 class="itbkk-collab-board font-bold text-gray-900 mb-4 text-sm md:text-2xl">
        Pending Invite
        <span class="text-sm text-gray-500">({{ boardStore.pendingCollab.length }})</span>
      </h1>
    </div>
    <div
      class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5 mt-4"
      v-if="boardStore.pendingCollab"
    >
      <CollabItem v-for="collab in boardStore.pendingCollab" :key="collab.oid" :data="collab" />
    </div>
    <h2
      v-if="boardStore.pendingCollab.length <= 0"
      class="text-center text-gray-500 font-bold text-sm md:text-lg"
    >
      No Pending Invite Found
    </h2>
  </div>
  <ConfirmModal
    :show="!!boardStore.collabDeleting"
    @confirm="handleDeleteCollab"
    @cancel="boardStore.resetDeletingCollaborator"
    :confim-button-label="'Remove'"
  >
    <template #title>
      <h2>Remove Collaborator</h2>
    </template>
    <div>
      <h1 class="text-lg font-bold text-gray-900 mb-4">
        Do you want to remove
        <span class="text-red-500">"{{ boardStore.collabDeleting?.name }}""</span> from the board?
      </h1>
    </div>
  </ConfirmModal>

  <ConfirmModal
    :show="!!boardStore.collabEditing"
    @confirm="handleEditCollab"
    @cancel="handleResetChangeCollab"
    :confim-button-label="'Change'"
  >
    <template #title>
      <h2>Change Access Rights</h2>
    </template>
    <div>
      <h1 class="text-lg font-bold text-gray-900 mb-4">
        Do you want to change the access rights of
        <span class="text-red-500">"{{ boardStore.collabEditing?.name }}""</span> to "{{
          boardStore.collabEditing?.accessRight
        }}"?
      </h1>
    </div>
  </ConfirmModal>
</template>

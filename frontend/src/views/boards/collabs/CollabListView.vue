<script setup>
import { ref } from 'vue'
import { watch } from 'vue'
import { computed } from 'vue'
import { useBoardStore } from '@/stores/board-store'
import CollabList from '@/components/boards/collabs/CollabList.vue'
import ConfirmModal from '@/components/ui/ConfirmModal.vue'
import CollabAccessButton from '@/components/boards/collabs/CollabAccessButton.vue'

const boardStore = useBoardStore()
const collabData = ref({
  email: '',
  accessRight: 'READ'
})

const handleAddCollab = async () => {
  if (!collabData.value) return
  boardStore.addCollaborator(collabData.value)
}

const handleAccessChange = (accessRight) => {
  collabData.value = {
    ...collabData.value,
    accessRight
  }
}

const isEmailValid = computed(() => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  const isOwnerEmail = () => {
    return collabData.value.email === boardStore.board.owner.email
  }
  return !!collabData.value.email && emailRegex.test(collabData.value.email) && !isOwnerEmail()
})

const handleResetAddCollab = () => {
  collabData.value = {
    email: '',
    accessRight: 'READ'
  }
  boardStore.resetAddingCollaborator()
}

watch(
  () => boardStore.boardAddingCollab,
  (value) => {
    if (!value) {
      handleResetAddCollab()
    }
  }
)
</script>

<template>
  <main>
    <CollabList />
    <ConfirmModal
      :show="!!boardStore.boardAddingCollab"
      :confim-button-disabled="!collabData || !collabData.email || !isEmailValid"
      @confirm="handleAddCollab"
      @cancel="handleResetAddCollab"
      :confim-button-label="'Add'"
    >
      <template #title>
        <h2>Add Collaborator</h2>
      </template>
      <div>
        <input
          v-model="collabData.email"
          type="text"
          class="itbkk-collaborator-email input input-bordered w-full mb-2"
          placeholder="Collab Email"
          maxlength="50"
        />
        <CollabAccessButton
          :access-right="collabData.accessRight"
          @update-access-right="handleAccessChange"
        />
      </div>
    </ConfirmModal>
  </main>
</template>

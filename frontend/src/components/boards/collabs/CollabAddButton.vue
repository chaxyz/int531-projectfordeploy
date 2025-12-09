<script setup>
import { useBoardStore } from '@/stores/board-store'
import VTooltip from '@/components/ui/VTooltip.vue'

const boardStore = useBoardStore()

const handleAddingCollab = () => {
  boardStore.addingCollaborator()
}
</script>

<template>
  <button
    v-if="boardStore.isCurrentBoardOwner"
    class="itbkk-collaborator-add btn btn-sm md:btn-md rounded-3xl"
    @click="handleAddingCollab"
  >
    Add Collaborator
  </button>
  <VTooltip
    v-else
    :message="!boardStore.isCurrentBoardOwner ? 'You need to login to create a board' : ''"
  >
    <button
      class="itbkk-collaborator-add btn btn-sm md:btn-md rounded-3xl"
      :class="{ disabled: !boardStore.isCurrentBoardOwner }"
      :disabled="!boardStore.isCurrentBoardOwner"
    >
      Add Collaborator
    </button>
  </VTooltip>
</template>

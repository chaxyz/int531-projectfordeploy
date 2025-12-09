<script setup>
import { useBoardStore } from '@/stores/board-store'
import { CANT_EDIT_BOARD } from '@/utils/constant'
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import ConfirmModal from '../ui/ConfirmModal.vue'
import VTooltip from '../ui/VTooltip.vue'

const route = useRoute()
const boardStore = useBoardStore()

const modal = ref(false)

const handleVisibilityChange = async () => {
  const boardId = route.params.boardId
  if (!boardId) return
  await boardStore.toggleBoardVisibility(boardId)
  modal.value = false
}
</script>

<template>
  <VTooltip :message="!boardStore.isCurrentBoardOwner ? CANT_EDIT_BOARD : ''">
    <button
      class="btn itbkk-board-visibility btn-sm md:btn-md disabled:opacity-50 bg-transparent hover:bg-[#7728F5]"
      :class="{ disabled: !boardStore.isCurrentBoardOwner }"
      :disabled="!boardStore.isCurrentBoardOwner"
      @click="modal = true"
    >
      <p :class="boardStore.board.visibility === 'PUBLIC' ? 'text-green-500' : 'text-red-500'">
        {{ boardStore.board.visibility === 'PUBLIC' ? 'Public' : 'Private' }}
      </p>
    </button>
  </VTooltip>
  <ConfirmModal
    :show="modal"
    @confirm="handleVisibilityChange"
    @cancel="modal = false"
    :confim-button-label="boardStore.board.visibility === 'PUBLIC' ? 'Make Private' : 'Make Public'"
    :confim-button-disabled="!boardStore.isCurrentBoardEditor"
    :confim-button-disabled-tooltip="CANT_EDIT_BOARD"
  >
    <template #title>
      <h2>Change Board Visibility</h2>
    </template>
    <div>
      <div class="text-lg">
        <span class="itbkk-message"
          >Do you want to change board visibility to
          {{ boardStore.board.visibility === 'PUBLIC' ? 'Private' : 'Public' }}?</span
        >
      </div>
    </div>
  </ConfirmModal>
</template>

<script setup>
import VTooltip from '@/components/ui/VTooltip.vue'
import { useBoardStore } from '@/stores/board-store'
import { useRoute, useRouter } from 'vue-router'

const boardStore = useBoardStore()

const router = useRouter()
const route = useRoute()

const goManageCollab = () => {
  router.push(`/board/${route.params.boardId}/collab`)
}
</script>

<template>
  <button
    v-if="boardStore.isCurrentBoardViewer"
    class="itbkk-manage-collaborator btn btn-sm md:btn-md rounded-3xl bg-transparent text-white hover:bg-[#241B89]"
    @click="goManageCollab"
  >
    Manage Collabrators
  </button>
  <VTooltip
    v-else
    :message="!boardStore.isCurrentBoardViewer ? 'You are not allowed to manage collaborators' : ''"
  >
    <button
      class="itbkk-manage-collaborator btn btn-sm md:btn-md rounded-3xl"
      :class="{ disabled: !boardStore.isCurrentBoardViewer }"
      :disabled="!boardStore.isCurrentBoardViewer"
    >
      Manage Collabrators
    </button>
  </VTooltip>
</template>

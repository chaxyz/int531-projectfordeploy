<script setup>
import { useBoardStore } from '@/stores/board-store'
import { PlusIcon } from '@heroicons/vue/24/outline'
import VTooltip from '../ui/VTooltip.vue'

const boardStore = useBoardStore()
</script>

<template>
  <router-link
    v-if="boardStore.isCurrentBoardEditor"
    :to="{ name: 'task-add' }"
    class="card bg-white text-primary-content hover:bg-gray-400 rounded-xl justify-center items-center itbkk-button-add card-body"
  >
    <PlusIcon class="h-12 w-12" />
  </router-link>
  <VTooltip message="You don't have permission to add a task" v-else>
    <div
      class="card bg-white text-primary-content hover:bg-gray-400 rounded-xl justify-center items-center itbkk-button-add card-body w-full h-full"
      :class="{ disabled: !boardStore.isCurrentBoardEditor }"
      :disabled="!boardStore.isCurrentBoardEditor"
    >
      <PlusIcon class="h-12 w-12" />
    </div>
  </VTooltip>
</template>

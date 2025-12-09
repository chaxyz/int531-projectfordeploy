<script setup>
import { useAuthStore } from '@/stores/auth-store'
import { useBoardStore } from '@/stores/board-store'
import VTooltip from '../ui/VTooltip.vue'

const authStore = useAuthStore()
const boardStore = useBoardStore()

const handleCreatingBoard = () => {
  boardStore.creatingBoard()
}
</script>

<template>
  <button
    v-if="authStore.isLogged"
    class="itbkk-button-create btn btn-sm md:btn-md rounded-3xl text-white border-none bg-[#ae58ff] shadow-lg shadow-[#7404DF] hover:shadow-[#7404DF] hover:bg-[#7404DF] hover:text-white"
    @click="handleCreatingBoard"
  >
    Create Personal Board
  </button>
  <VTooltip v-else :message="!authStore.isLogged ? 'You need to login to create a board' : ''">
    <button
      class="itbkk-button-create btn btn-sm md:btn-md rounded-3xl"
      :class="{ disabled: !authStore.isLogged }"
      :disabled="!authStore.isLogged"
    >
      Create Personal Board
    </button>
  </VTooltip>
</template>

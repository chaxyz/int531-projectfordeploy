<script setup>
import { defineProps } from 'vue'
import { useAuthStore } from '@/stores/auth-store'
import { useBoardStore } from '@/stores/board-store'

const props = defineProps({
  data: {
    type: Object,
    required: true
  }
})

const authStore = useAuthStore()
const boardStore = useBoardStore()

const handleLeavingBoard = () => {
  boardStore.leavingBoard(props.data)
}
</script>

<template>
  <button
    v-if="authStore.isLogged"
    class="itbkk-leave-board btn btn-sm md:btn-md rounded-3xl bg-red-500 text-white hover:bg-red-700 border-none"
    @click="handleLeavingBoard"
  >
    Leave
  </button>
</template>

<script setup>
import { useBoardStore } from '@/stores/board-store'
import BoardCreateButton from './BoardCreateButton.vue'
import BoardItem from './BoardItem.vue'

const boardStore = useBoardStore()
</script>

<template>
  <div class="flex flex-col rounded-3xl p-4 md:p-10">
    <div class="flex flex-col md:flex-row md:gap-4 w-full justify-between items-center">
      <h1 class="itbkk-personal-board text-sm md:text-2xl font-bold text-white mb-4 line-clamp-1">
        Personal Boards
      </h1>
      <BoardCreateButton />
    </div>
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5 mt-4">
      <BoardItem v-for="board in boardStore.boards" :key="board.id" :data="board" />
    </div>
  </div>
</template>

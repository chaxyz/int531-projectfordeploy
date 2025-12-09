<script setup>
import { useAuthStore } from '@/stores/auth-store'
import { useBoardStore } from '@/stores/board-store'
import {
  ArrowRightStartOnRectangleIcon,
  ClipboardDocumentListIcon,
  SparklesIcon,
  UserCircleIcon
} from '@heroicons/vue/24/outline'
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const authStore = useAuthStore()
const boardStore = useBoardStore()

const isBoardListPage = computed(() => route.name === 'board-list')
</script>

<template>
  <div
    class="navbar flex justify-between items-center py-4 px-10 shadow-lg sticky top-0 !z-[99999] flex-col lg:flex-row space-y-2 lg:space-y-0 bg-white"
  >
    <div class="flex items-center space-x-1 sm:space-x-2 md:space-x-4">
      <router-link to="/">
        <button class="text-black font-bold text-xl">SSI-2</button>
      </router-link>
    </div>

    <div class="flex space-x-2 md:space-x-4 space-y-2 md:space-y-0 flex-col md:flex-row">
      <div
        v-if="!isBoardListPage && route.params.boardId && boardStore.isCurrentBoardViewer"
        class="flex space-x-2 md:space-x-4"
      >
        <router-link
          :to="{ name: 'board-detail', params: { boardId: route.params.boardId } }"
          class="btn btn-sm md:btn-md btn-neutral btn-outline rounded-3xl"
        >
          <ClipboardDocumentListIcon class="h-4 w-4" />
          Task
        </router-link>
        <router-link
          :to="{ name: 'status-list', params: { boardId: route.params.boardId } }"
          class="itbkk-manage-status btn btn-sm md:btn-md btn-neutral btn-outline rounded-3xl"
        >
          <SparklesIcon class="h-4 w-4" />
          Status
        </router-link>
      </div>

      <div class="flex space-x-2 md:space-x-4 flex-wrap justify-center items-center">
        <router-link
          v-if="!authStore.isLogged"
          to="/login"
          class="btn btn-sm md:btn-md bg-[#D17777] rounded-xl text-white"
        >
          <UserCircleIcon class="h-4 w-4" />
          Login
        </router-link>
        <button
          v-if="authStore.isLogged && authStore.user"
          class="btn btn-sm md:btn-md rounded-3xl text-white border-none bg-[#ae58ff] shadow-lg shadow-[#7404DF] hover:shadow-[#7404DF] hover:bg-[#7404DF] hover:text-white"
        >
          <UserCircleIcon class="h-4 w-4" />
          <span class="itbkk-fullname">
            {{ authStore.user.name || 'Guest' }}
          </span>
        </button>
        <button
          v-if="authStore.isLogged"
          @click="authStore.logout"
          class="btn btn-sm md:btn-md rounded-3xl text-white border-none bg-[#ff5858] shadow-lg shadow-[#df0404] hover:shadow-[#df0404] hover:bg-[#df0404] hover:text-white"
        >
          <ArrowRightStartOnRectangleIcon class="h-4 w-4" />
          Logout
        </button>
      </div>
    </div>
  </div>
</template>

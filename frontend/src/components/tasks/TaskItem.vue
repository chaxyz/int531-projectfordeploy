<script setup>
import { useBoardStore } from '@/stores/board-store'
import { useTaskStore } from '@/stores/task-store'
import { PencilSquareIcon, TrashIcon } from '@heroicons/vue/24/outline'
import { useRoute, useRouter } from 'vue-router'
import VTooltip from '../ui/VTooltip.vue'

const route = useRoute()
const router = useRouter()
const props = defineProps({
  data: Object
})

const boardStore = useBoardStore()
const taskStore = useTaskStore()

const handleEdit = () => {
  router.push({
    name: 'task-edit',
    params: { taskId: props.data.id, boardId: route.params.boardId }
  })
}

const handlePreview = () => {
  router.push({
    name: 'task-detail',
    params: { taskId: props.data.id, boardId: route.params.boardId }
  })
}

const handleDelete = () => {
  taskStore.setTaskDeleting({
    id: props.data.id,
    title: props.data.title
  })
}
</script>

<template>
  <div
    v-if="props.data"
    class="itbkk-item flex flex-col justify-center gap-2 py-4 px-4 md:px-8 rounded-xl border border-gray-200 bg-white hover:shadow-[0px_10px_30px_10px_rgba(117,0,143,0.85)] hover:scale-105 transition-transform"
  >
    <div class="flex justify-between w-full">
      <!-- Status Badge -->
      <div
        class="itbkk-status flex justify-center items-center rounded-full px-3 py-2 text-white font-bold text-xs"
        :style="{ backgroundColor: props.data.status.color }"
      >
        {{ props.data.status.name }}
      </div>
    </div>

    <!-- Title -->
    <p
      @click="handlePreview"
      class="itbkk-title break-words cursor-pointer font-bold text-lg text-gray-900 flex line-clamp-1"
    >
      {{ props.data.title || 'UNTITLED NAME' }}
    </p>

    <!-- Assignee Section -->
    <div class="flex justify-center">
      <p
        class="itbkk-assignees bg-gray-100 rounded-md px-4 py-2 text-sm text-gray-500 w-full"
        :class="{
          italic: !props.data.assignees,
          'text-gray-500': !props.data.assignees
        }"
      >
        {{ props.data.assignees || 'Unassigned' }}
      </p>
    </div>

    <!-- Attachments Section -->
    <div class="flex justify-center">
      <p
        class="itbkk-attachments bg-gray-100 rounded-md px-4 py-2 text-sm text-gray-500 w-full text-center"
        :class="{
          italic: !props.data.attachments,
          'text-gray-500': !props.data.attachments
        }"
      >
        {{
          props.data.attachments ? `${props.data.attachments.length} Attachments` : 'No Attachments'
        }}
      </p>
    </div>

    <!-- Action Buttons -->
    <div class="itbkk-button-action flex justify-between space-x-1 mt-4 w-full">
      <div class="flex flex-col gap-2 w-full">
        <div
          v-if="boardStore.isCurrentBoardEditor"
          @click="handleEdit"
          class="flex items-center justify-center gap-1 py-2 cursor-pointer border border-gray-700 rounded-full hover:bg-gray-100 w-full"
        >
          <PencilSquareIcon class="text-gray-700 h-5 w-5" />
          <span class="text-gray-500 font-medium">Edit</span>
        </div>
        <VTooltip v-else message="You don't have permission">
          <div
            class="flex items-center justify-center gap-1 py-2 border border-gray-700 rounded-full text-gray-700 cursor-not-allowed w-full"
          >
            <PencilSquareIcon class="text-gray-700 h-5 w-5" />
            <span class="font-medium">Edit</span>
          </div>
        </VTooltip>
      </div>
      <div class="flex flex-col gap-2">
        <div
          v-if="boardStore.isCurrentBoardEditor"
          @click="handleDelete"
          class="flex items-center justify-center gap-1 py-2 px-4 cursor-pointer border border-gray-700 rounded-full hover:bg-gray-100 w-full"
        >
          <TrashIcon class="text-gray-700 h-5 w-5" />
          <span class="text-gray-500 font-medium">Delete</span>
        </div>
        <VTooltip v-else message="You don't have permission">
          <div
            class="flex items-center justify-center gap-1 py-2 px-4 border border-gray-700 rounded-full text-gray-700 cursor-not-allowed"
          >
            <TrashIcon class="text-gray-700 h-5 w-5" />
            <span class="font-medium">Delete</span>
          </div>
        </VTooltip>
      </div>
    </div>
  </div>
</template>

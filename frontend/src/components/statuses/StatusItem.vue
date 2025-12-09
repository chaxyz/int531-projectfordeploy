<script setup>
import { useBoardStore } from '@/stores/board-store'
import { useStatusStore } from '@/stores/status-store'
import { PencilSquareIcon, TrashIcon } from '@heroicons/vue/24/outline'
import { useRouter } from 'vue-router'
import VTooltip from '../ui/VTooltip.vue'

const router = useRouter()
const props = defineProps({
  data: Object
})

const statusStore = useStatusStore()
const boardStore = useBoardStore()

const handleEdit = () => {
  router.push({ name: 'status-edit', params: { statusId: props.data.id } })
}

const handleDelete = () => {
  statusStore.getStatus(props.data.id)
}
</script>

<template>
  <div
    v-if="props.data"
    class="itbkk-item flex flex-col justify-center gap-2 py-4 px-4 md:px-8 rounded-xl border border-gray-200 bg-white hover:shadow-[0px_10px_30px_10px_rgba(117,0,143,0.85)] hover:scale-105 transition-transform"
  >
    <!-- Title Section -->
    <div class="flex justify-between w-full mb-2">
      <div
        class="itbkk-status-name flex justify-center items-center rounded-full px-2 py-1 font-semibold text-xl sm:text-md uppercase"
        :style="{ color: props.data.color }"
      >
        {{ props.data.name }}
      </div>
    </div>

    <!-- Description Section -->
    <div class="flex justify-center">
      <p
        class="itbkk-status-description bg-gray-100 rounded-md px-4 py-2 text-sm text-gray-500 w-full"
        :class="{
          italic: !props.data.description,
          'text-gray-500': !props.data.description
        }"
      >
        {{ props.data.description || 'No description is provided' }}
      </p>
    </div>

    <!-- Action Buttons at the Bottom -->
    <div class="itbkk-button-action flex justify-between space-x-1 mt-4 w-full">
      <div class="flex flex-col gap-2 w-full">
        <VTooltip
          message="You don't have permission"
          v-if="!props.data.modifiable || !boardStore.isCurrentBoardEditor"
        >
          <button
            class="flex items-center justify-center gap-1 py-2 border border-gray-700 rounded-full text-gray-700 cursor-not-allowed w-full"
            disabled
          >
            <PencilSquareIcon class="w-4 h-4" />
            <span class="font-medium">Edit</span>
          </button>
        </VTooltip>
        <button
          v-else
          class="flex items-center justify-center gap-1 py-2 cursor-pointer border border-gray-700 rounded-full hover:bg-gray-100 w-full"
          @click="handleEdit"
        >
          <PencilSquareIcon class="w-4 h-4" />
          <span class="font-medium">Edit</span>
        </button>
      </div>

      <div class="flex flex-col gap-2">
        <VTooltip
          message="You don't have permission"
          v-if="!props.data.modifiable || !boardStore.isCurrentBoardEditor"
        >
          <button
            class="flex items-center justify-center gap-1 py-2 px-4 border border-gray-700 rounded-full text-gray-700 cursor-not-allowed"
            disabled
          >
            <TrashIcon class="w-4 h-4" />
            <span class="font-medium">Delete</span>
          </button>
        </VTooltip>
        <button
          v-else
          class="flex items-center justify-center gap-1 py-2 px-4 cursor-pointer border border-gray-700 rounded-full hover:bg-gray-100 w-full"
          @click="handleDelete"
        >
          <TrashIcon class="w-4 h-4" />
          <span class="font-medium">Delete</span>
        </button>
      </div>
    </div>
  </div>
</template>

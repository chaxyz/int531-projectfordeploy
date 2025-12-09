<script setup>
import { useBoardStore } from '@/stores/board-store'
import { XMarkIcon } from '@heroicons/vue/24/outline'
import { useRouter } from 'vue-router'

const props = defineProps({
  data: Object
})

const router = useRouter()
const boardStore = useBoardStore()

// const boardStore = useBoardStore()

// const handleEdit = () => {
//     router.push({ name: 'task-edit', params: { taskId: data.id } })
// }

const handlePreview = () => {
  router.push({ name: 'board-detail', params: { boardId: props.data.id } })
}

const handleDelete = () => {
  boardStore.setDeletingBoard(props.data)
}
</script>

<template>
  <div
    v-if="data"
    class="itbkk-item itbkk-personal-item card bg-white text-primary-content hover:shadow-[0px_10px_20px_rgba(117,0,143,0.85)] hover:scale-105 transition-transform"
  >
    <div class="card-body">
      <div class="flex gap-2 items-center">
        <div class="flex-1">
          <h2
            class="itbkk-title itbkk-board-name card-title break-words cursor-pointer font-bold text-xl line-clamp-1"
            @click="handlePreview"
          >
            {{ data.name }}
          </h2>
        </div>

        <!-- <kbd class="kbd bg-warning cursor-pointer hover:bg-yellow-500">
          <PencilIcon />
        </kbd> -->
        <kbd class="kbd bg-error cursor-pointer hover:bg-red-500" @click="handleDelete">
          <XMarkIcon />
        </kbd>
      </div>

      <div class="itbkk-status text-black border-opacity-0 font-bold">
        <p class="itbkk-board-visibility">
          <span
            :class="data.visibility === 'PUBLIC' ? 'text-green-700' : 'text-red-700'"
            class="border border-opacity-0 rounded-md px-2 py-1 text-xs font-bold"
            >{{ data.visibility === 'PUBLIC' ? 'Public' : 'Private' }}
          </span>
        </p>
        <div class="flex justify-end" @click="handlePreview">
          <button class="px-6 py-1 rounded-xl bg-[#7728F5]/70 text-white hover:bg-[#7728F5]">
            View
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

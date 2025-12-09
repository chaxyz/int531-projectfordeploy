<script setup>
import VTooltip from '@/components/ui/VTooltip.vue'
import { useBoardStore } from '@/stores/board-store'
import { TrashIcon } from '@heroicons/vue/24/outline'
import CollabAccessButton from './CollabAccessButton.vue'

const props = defineProps({
  data: Object
})

const boardStore = useBoardStore()

const handleDelete = () => {
  boardStore.deletingCollaborator(props.data)
}

const updateAccessRight = (accessRight) => {
  boardStore.editingCollaborator({
    ...props.data,
    accessRight
  })
}
</script>

<template>
  <div v-if="data" class="itbkk-item card bg-[#c0baaf] text-primary-content">
    <div class="card-body">
      <div class="flex gap-2 items-center">
        <div class="flex-1">
          <h1
            class="itbkk-name text-center card-title break-words cursor-pointer font-bold text-xl"
          >
            {{ data.name }}
          </h1>
        </div>
        <kbd
          v-if="boardStore.isCurrentBoardOwner"
          class="itbkk-collab-remove kbd bg-error cursor-pointer hover:bg-red-500"
          @click="handleDelete"
        >
          <TrashIcon class="text-gray-50 size-4 cursor-pointer" />
        </kbd>
        <VTooltip
          v-else
          :message="!boardStore.isCurrentBoardOwner ? 'Only the owner can delete collabrators' : ''"
        >
          <kbd class="itbkk-collab-remove kbd bg-error cursor-pointer hover:bg-red-500 disabled">
            <TrashIcon class="text-gray-50 size-4 cursor-pointer" />
          </kbd>
        </VTooltip>
      </div>

      <h2
        class="itbkk-email text-center card-title break-words cursor-pointer text-xs md:text-sm line-clamp-1"
      >
        {{ data.email }}
      </h2>

      <CollabAccessButton :accessRight="data.accessRight" @updateAccessRight="updateAccessRight" />
    </div>
  </div>
</template>

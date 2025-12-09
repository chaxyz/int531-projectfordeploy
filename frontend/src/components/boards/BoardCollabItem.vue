<script setup>
import { useRouter } from 'vue-router'
import CollabLeaveBoardButton from '@/components/boards/collabs/CollabLeaveBoardButton.vue'
import { UserCircleIcon } from '@heroicons/vue/24/outline'

const props = defineProps({
  data: Object
})

const router = useRouter()

// const boardStore = useBoardStore()

// const handleEdit = () => {
//     router.push({ name: 'task-edit', params: { taskId: data.id } })
// }

const handlePreview = () => {
  if (props.data.status === 'PENDING') {
    return
  }

  router.push({ name: 'board-detail', params: { boardId: props.data.id } })
}

// const handleDelete = () => {
//     taskStore.setTaskDeleting({
//       id: data.id,
//       title: data.title
//     })
// }
</script>

<template>
  <div v-if="data" class="relative group">
    <!-- Card -->
    <div
      class="itbkk-item itbkk-collab-item card bg-white text-primary-content mt-2 ml-6 group-hover:shadow-[0px_10px_30px_10px_rgba(117,0,143,0.85)] group-hover:scale-105 transition-transform"
    >
      <!-- Badge Wrapper -->
      <div
        class="absolute z-50 -top-5 -left-5 text-white rounded-full px-4 py-4 text-xs font-bold uppercase border-2 border-white"
        :class="{
          'bg-red-500': data.accessRight === 'READ',
          'bg-green-500': data.accessRight === 'WRITE'
        }"
      >
        {{ data.accessRight }}
      </div>

      <div class="card-body">
        <div class="flex gap-2 items-center">
          <h2
            class="itbkk-title itbkk-board-name card-title break-words cursor-pointer font-bold text-xl line-clamp-1"
            @click="handlePreview"
          >
            {{ data.name }}
          </h2>
          <span
            v-if="data.status === 'PENDING'"
            class="flex text-sm text-[#7728F5] justify-end font-light"
          >
            (Pending Invite)
          </span>
        </div>

        <div class="flex justify-between items-center gap-1">
          <p
            class="itbkk-assignees flex gap-2 items-center border border-gray-200 p-1 rounded-full mt-2 w-full max-w-lg"
            :class="{
              italic: !data.owner.name,
              'text-gray-500': !data.owner.name
            }"
          >
            <UserCircleIcon class="w-5 h-5" />
            <span class="itbkk-owner-name line-clamp-1">{{ data.owner.name || 'Undefined' }} </span>
          </p>
          <p
            class="itbkk-board-visibility border border-gray-200 p-1 rounded-full mt-2 w-24 text-center"
          >
            <span :class="data.visibility === 'PUBLIC' ? 'text-green-700' : 'text-red-700'"
              >{{ data.visibility === 'PUBLIC' ? 'Public' : 'Private' }}
            </span>
          </p>
        </div>

        <CollabLeaveBoardButton :data="data" v-if="data.status === 'ACCEPTED'" />
        <router-link
          v-else
          :to="{ name: 'board-collab-invitations', params: { boardId: data.id } }"
          class="itbkk-collab-accept-decline btn btn-sm md:btn-md rounded-3xl bg-blue-500 text-white hover:bg-blue-700 border-none"
        >
          Accept/Decline
        </router-link>
      </div>
    </div>
  </div>
</template>

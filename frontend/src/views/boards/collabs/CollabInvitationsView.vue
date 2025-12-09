<script setup>
import ConfirmModal from '@/components/ui/ConfirmModal.vue'
import { useBoardStore } from '@/stores/board-store'
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'

const boardStore = useBoardStore()
const route = useRoute()

const loading = ref(true)

const modalType = ref(null) // null | ACCEPTED | REJECTED

const handleAccept = async () => {
  await boardStore.acceptOrRejectCollaborator(route.params.boardId, 'ACCEPTED')

  modalType.value = null
}

const handleReject = async () => {
  await boardStore.acceptOrRejectCollaborator(route.params.boardId, 'REJECTED')

  modalType.value = null
}

onMounted(async () => {
  await boardStore.getStatusCollaborator(route.params.boardId)
  loading.value = false
})
</script>

<template>
  <main>
    <div
      class="flex flex-col items-center justify-center space-y-4 text-white rounded-3xl p-10 bg-purple-500/50"
    >
      <div
        v-if="boardStore.currentPendingCollab && !loading"
        class="flex flex-col items-center justify-center space-y-4"
      >
        <h1 class="text-2xl font-bold">Collaboration invitation</h1>

        <div class="flex flex-col items-center justify-center space-y-4">
          <p class="text-center">
            You have been invited to collaborate on the board
            <span class="font-bold">{{ boardStore.currentPendingCollab.boardName }}</span>
          </p>

          <p class="text-center">
            by
            <span class="font-bold">{{ boardStore.currentPendingCollab.ownerName }}</span>
          </p>

          <p class="text-center">
            with the
            <span class="font-bold">{{ boardStore.currentPendingCollab.accessRight }}</span> access
            right
          </p>

          <div class="flex items -center justify-center space-x-4">
            <button
              @click="modalType = 'ACCEPTED'"
              class="btn text-white bg-green-500 hover:bg-green-600 border-none"
            >
              Accept
            </button>
            <button
              @click="modalType = 'REJECTED'"
              class="btn text-white bg-red-500 hover:bg-red-600 border-none"
            >
              Reject
            </button>
          </div>
        </div>
      </div>
    </div>

    <ConfirmModal
      :show="modalType === 'ACCEPTED'"
      :confim-button-disabled="false"
      @confirm="handleAccept"
      @cancel="modalType = null"
      :confim-button-label="'Accept'"
    >
      <template #title>
        <h2>Accept Collaboration</h2>
      </template>
      <div>
        <p class="text-lg font-bold text-gray-900 mb-4">
          Do you want to accept the collaboration invitation?
        </p>
        <p class="text-lg font-bold text-gray-900 mb-4">
          from
          <span class="text-red-500">"{{ boardStore.currentPendingCollab?.ownerName }}"</span> to
          the board
          <span class="text-red-500">"{{ boardStore.currentPendingCollab?.boardName }}"</span> with
          the access right
          <span class="text-red-500">"{{ boardStore.currentPendingCollab?.accessRight }}"</span>?
        </p>
      </div>
    </ConfirmModal>

    <ConfirmModal
      :show="modalType === 'REJECTED'"
      :confim-button-disabled="false"
      @confirm="handleReject"
      @cancel="modalType = null"
      :confim-button-label="'Reject'"
    >
      <template #title>
        <h2>Reject Collaboration</h2>
      </template>
      <div>
        <p class="text-lg font-bold text-gray-900 mb-4">
          Do you want to reject the collaboration invitation?
        </p>
        <p class="text-lg font-bold text-gray-900 mb-4">
          from
          <span class="text-red-500">"{{ boardStore.currentPendingCollab?.ownerName }}"</span> to
          the board
          <span class="text-red-500">"{{ boardStore.currentPendingCollab?.boardName }}"</span> with
          the access right
          <span class="text-red-500">"{{ boardStore.currentPendingCollab?.accessRight }}"</span>?
        </p>
      </div>
    </ConfirmModal>
  </main>
</template>

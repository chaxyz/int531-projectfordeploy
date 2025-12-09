<script setup>
import StatusList from '@/components/statuses/StatusList.vue'
import StatusSelector from '@/components/statuses/StatusSelector.vue'
import ConfirmModal from '@/components/ui/ConfirmModal.vue'
import { useBoardStore } from '@/stores/board-store'
import { useStatusStore } from '@/stores/status-store'
import { CANT_EDIT_BOARD } from '@/utils/constant'
import { onMounted, ref, watch } from 'vue'

const statusStore = useStatusStore()
const boardStore = useBoardStore()

const tranferStatusId = ref(0)

const handleDelete = () => {
  if (!statusStore.status) return
  statusStore.deleteStatus(
    tranferStatusId.value === 0 && statusStore.status.taskCount <= 0
      ? undefined
      : tranferStatusId.value
  )
}

// Watch for changes in statuses and update the default status
watch(
  () => statusStore.status,
  (newStatuses) => {
    if (newStatuses) {
      tranferStatusId.value = statusStore.statuses.find((status) => status.name === 'No Status')?.id
    }
  }
)

onMounted(() => {
  statusStore.getStatuses()
})
</script>

<template>
  <main>
    <StatusList />
    <ConfirmModal
      :show="!!statusStore.status"
      @confirm="handleDelete"
      @cancel="statusStore.resetStatus"
      :confim-button-label="statusStore.status?.taskCount <= 0 ? 'Delete' : 'Transfer'"
      :confimButtonDisabled="
        (tranferStatusId === 0 && statusStore.status?.taskCount > 0) ||
        !boardStore.isCurrentBoardEditor
      "
      :confimButtonDisabledTooltip="
        !boardStore.isCurrentBoardEditor
          ? CANT_EDIT_BOARD
          : 'Please select a status to transfer the tasks to.'
      "
    >
      <template #title>
        <h2>Delete Status</h2>
      </template>
      <div>
        <div class="text-lg mb-2">
          <p v-if="(statusStore.status?.taskCount || 0) <= 0" class="itbkk-message">
            Do you want to delete the {{ statusStore.status?.name }} status?
          </p>
          <p v-else class="itbkk-message">
            There is some task associated with the {{ statusStore.status?.name }} status.
          </p>
          <p v-if="(statusStore.status?.taskCount || 0) > 0" class="itbkk-message">
            Please select a status to transfer the {{ statusStore.status?.taskCount }} tasks to:
          </p>
        </div>

        <StatusSelector
          v-if="(statusStore.status?.taskCount || 0) > 0"
          v-model="tranferStatusId"
          :ignoreStatuses="statusStore.status?.id ? [statusStore.status.id] : []"
          class="mt-2"
        />
      </div>
    </ConfirmModal>
  </main>
</template>

<script setup>
import StatusForm from '@/components/statuses/StatusForm.vue'
import { useStatusStore } from '@/stores/status-store'
import { useUiStore } from '@/stores/ui-store'
import { onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const statusStore = useStatusStore()
const uiStore = useUiStore()

const router = useRouter()
const {
  params: { statusId, boardId }
} = useRoute()

const handleConfirm = (data) => {
  statusStore.updateStatus(+statusId, data)
  router.back()
}

const handleCancel = () => {
  router.back()
}

onMounted(() => {
  if (statusId) {
    statusStore.getStatus(+statusId).then(() => {
      if (statusStore.status && !statusStore.status.modifiable) {
        uiStore.addToast('This status cannot be edited.', 'error')
        return router.push({ name: 'status-list', params: { boardId } })
      }
    })
  }
})

onUnmounted(() => {
  statusStore.resetStatus()
})
</script>

<template>
  <StatusForm
    v-if="statusStore.status"
    kind="edit"
    :data="statusStore.status"
    @confirm="handleConfirm"
    @cancel="handleCancel"
  />
</template>

<script setup>
import StatusForm from '@/components/statuses/StatusForm.vue'
import { useStatusStore } from '@/stores/status-store'
import { onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const statusStore = useStatusStore()

const {
  params: { statusId, boardId }
} = useRoute()

const router = useRouter()

const handleConfirm = () => {
  router.push({ name: 'status-edit', params: { statusId, boardId } })
}

const handleCancel = () => {
  router.back()
}

onMounted(() => {
  if (statusId) {
    statusStore.getStatus(+statusId)
  }
})

onUnmounted(() => {
  statusStore.resetStatus()
})
</script>

<template>
  <StatusForm
    v-if="statusStore.status"
    kind="preview"
    :data="statusStore.status"
    @confirm="handleConfirm"
    @cancel="handleCancel"
  />
</template>

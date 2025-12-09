<script setup>
import StatusForm from '@/components/statuses/StatusForm.vue'
import { useStatusStore } from '@/stores/status-store'
import { useRouter } from 'vue-router'

const router = useRouter()
const statusStore = useStatusStore()

const handleConfirm = (data) => {
  statusStore.createStatus(data)
  router.back()
}

const handleCancel = () => {
  router.back()
}
</script>

<template>
  <StatusForm kind="create" @confirm="handleConfirm" @cancel="handleCancel" />
</template>

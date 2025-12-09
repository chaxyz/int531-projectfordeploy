<script setup lang="ts">
import TaskForm from '@/components/tasks/TaskForm.vue'
import { useTaskStore } from '@/stores/task-store'
import { useRouter } from 'vue-router'

const router = useRouter()
const taskStore = useTaskStore()

const handleConfirm = (data) => {
  taskStore.createTask(data)

  router.back()
}

const handleCancel = () => {
  router.back()
}
</script>

<template>
  <TaskForm kind="create" @confirm="handleConfirm" @cancel="handleCancel" />
</template>

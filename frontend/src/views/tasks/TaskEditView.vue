<script setup>
import TaskForm from '@/components/tasks/TaskForm.vue'
import { useTaskStore } from '@/stores/task-store'
import { onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const taskStore = useTaskStore()

const router = useRouter()
const {
  params: { taskId }
} = useRoute()

const handleConfirm = (data) => {
  taskStore.updateTask(+taskId, data)

  router.back()
}

const handleCancel = () => {
  router.back()
}

onMounted(() => {
  if (taskId) {
    taskStore.getTask(+taskId)
  }
})

onUnmounted(() => {
  taskStore.resetTask()
})
</script>

<template>
  <TaskForm
    v-if="taskStore.task"
    kind="edit"
    :data="taskStore.task"
    @confirm="handleConfirm"
    @cancel="handleCancel"
  />
</template>

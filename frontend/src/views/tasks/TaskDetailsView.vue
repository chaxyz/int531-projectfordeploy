<script setup>
import TaskForm from '@/components/tasks/TaskForm.vue'
import { useTaskStore } from '@/stores/task-store'
import { onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const taskStore = useTaskStore()

const {
  params: { taskId, boardId }
} = useRoute()

const router = useRouter()

const handleConfirm = () => {
  router.push({ name: 'task-edit', params: { taskId, boardId } })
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
    kind="preview"
    :data="taskStore.task"
    @confirm="handleConfirm"
    @cancel="handleCancel"
  />
</template>

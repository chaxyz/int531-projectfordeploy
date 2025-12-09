<script setup>
import TaskList from '@/components/tasks/TaskList.vue'
import ConfirmModal from '@/components/ui/ConfirmModal.vue'
import { useBoardStore } from '@/stores/board-store'
import { useStatusStore } from '@/stores/status-store'
import { useTaskStore } from '@/stores/task-store'
import { CANT_EDIT_BOARD } from '@/utils/constant'
import { onMounted } from 'vue'

const boardStore = useBoardStore()
const taskStore = useTaskStore()
const statusStore = useStatusStore()

const handleDelete = () => {
  if (!taskStore.taskDeleting) return
  taskStore.deleteTask(taskStore.taskDeleting.id)
  taskStore.resetTaskDeleting()
}

onMounted(() => {
  taskStore.getTasks()
  statusStore.getStatuses()
})
</script>

<template>
  <main>
    <h1 class="itbkk-board-name text-center text-md md:text-3xl font-bold my-2 text-white">
      {{ boardStore.board?.name || 'Tasks' }}
    </h1>
    <TaskList />
    <ConfirmModal
      :show="!!taskStore.taskDeleting"
      @confirm="handleDelete"
      @cancel="taskStore.resetTaskDeleting"
      :confim-button-disabled="!boardStore.isCurrentBoardEditor"
      :confim-button-disabled-tooltip="CANT_EDIT_BOARD"
      :confim-button-label="'Delete'"
    >
      <template #title>
        <h2>Delete Task</h2>
      </template>
      <div>
        <div class="text-lg">
          <span class="itbkk-message">Do you want to delete the task number? </span>
          <span>#{{ taskStore.taskDeleting?.id || 'N/A' }}</span>
        </div>
        <p class="itbkk-message mt-2 font-bold">{{ taskStore.taskDeleting?.title || '' }}</p>
      </div>
    </ConfirmModal>
  </main>
</template>

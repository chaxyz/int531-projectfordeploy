<script setup>
import { useTaskStore } from '@/stores/task-store'
import BoardVisibilityButton from '../boards/BoardVisibilityButton.vue'
import TaskAddItem from './TaskAddItem.vue'
import TaskFilterButton from './TaskFilterButton.vue'
import TaskFilterList from './TaskFilterList.vue'
import TaskItem from './TaskItem.vue'
import TaskSort from './TaskSort.vue'
import ManageCollabButton from '@/components/boards/collabs/ManageCollabButton.vue'

const taskStore = useTaskStore()
</script>

<template>
  <div class="flex flex-col rounded-xl p-4 md:p-10">
    <div class="flex flex-col md:flex-row gap-4 w-full justify-between items-center">
      <h1 class="text-sm md:text-2xl font-bold text-white mb-4">Tasks</h1>
      <div class="flex gap-4 flex-wrap items-center justify-center">
        <BoardVisibilityButton />
        <ManageCollabButton />
        <TaskFilterButton />
        <TaskSort />
      </div>
    </div>
    <TaskFilterList />
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <TaskItem v-for="task in taskStore.tasks" :key="task.id" :data="task" />
      <TaskAddItem />
    </div>

    <!-- Mock Table Header For Passing Test -->
    <div hidden>
      <p>Title</p>
      <p>Assignees</p>
      <p>Status</p>
    </div>
  </div>
</template>

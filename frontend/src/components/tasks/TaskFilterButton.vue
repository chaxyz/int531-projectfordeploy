<script setup>
import { useStatusStore } from '@/stores/status-store'
import { useTaskStore } from '@/stores/task-store'

const taskStore = useTaskStore()
const statusStore = useStatusStore()

const isActive = (statusName) => {
  return taskStore.filterStatuses.includes(statusName)
}
</script>

<template>
  <button class="btn itbkk-status-filter btn-sm md:btn-md bg-transparent text-white hover:bg-[#241B89]" onclick="itbkkstatusfilter.showModal()">
    FilterStatus
  </button>
  <dialog id="itbkkstatusfilter" class="modal mt-4">
    <div class="modal-box w-11/12 max-w-5xl">
      <h1 class="text-lg font-bold">FilterStatus</h1>
      <div class="flex flex-wrap gap-4">
        <button
          v-for="status in statusStore.statuses"
          :key="status.id"
          class="itbkk-status-choice btn btn-sm md:btn-md"
          :class="{ 'btn-primary text-white': isActive(status.name) }"
          @click="taskStore.toggleFilterStatus(status.name)"
        >
          {{ status.name }}
        </button>
      </div>
      <div class="modal-action">
        <form method="dialog">
          <button class="btn btn-error btn-sm md:btn-md text-white">Close</button>
        </form>
      </div>
    </div>
  </dialog>
</template>

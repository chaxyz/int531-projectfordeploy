<script setup>
import { useTaskStore } from '@/stores/task-store'
import { ArrowPathIcon, XMarkIcon } from '@heroicons/vue/24/outline'

const taskStore = useTaskStore()
</script>

<template>
  <div class="flex gap-2 my-2 flex-wrap">
    <button
      v-if="taskStore.filterStatuses.length"
      class="itbkk-filter-clear font-medium text-red-600 rounded-md px-2 py-1 flex gap-1 items-center group hover:bg-gray-100"
      @click="taskStore.clearFilterStatuses()"
    >
      <ArrowPathIcon
        class="h-4 w-4 text-red-500 cursor-pointer group-hover:animated group-hover:animate-spin"
      />
      <span> Clear Filter </span>
    </button>
    <button
      v-for="(statusName, index) in taskStore.filterStatuses"
      :key="statusName + index"
      class="itbkk-filter-item bg-blue-100 font-medium text-blue-600 rounded-md px-2 py-1 flex gap-1 items-center"
    >
      <span>
        {{ statusName }}
      </span>
      <XMarkIcon
        class="h-4 w-4 text-blue-500 cursor-pointer"
        @click="taskStore.removeFilterStatus(statusName)"
      />
    </button>
  </div>
</template>

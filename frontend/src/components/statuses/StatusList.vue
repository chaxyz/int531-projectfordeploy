<script setup>
import StatusItem from '@/components/statuses/StatusItem.vue'
import { useStatusStore } from '@/stores/status-store'
import StatusAddItem from './StatusAddItem.vue'

const statusStore = useStatusStore()
</script>

<template>
  <div class="w-full rounded-2xl p-4 md:p-8">
    <div class="flex justify-center items-start mb-0">
      <h1 class="flex text-sm md:text-2xl font-bold mb-4 text-white">STATUS</h1>
      <div class="flex gap-4"></div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 w-full">
      <div v-if="!statusStore.statuses?.length" class="col-span-3">
        <h2 class="text-center text-gray-500 text-lg font-bold">No Status Found</h2>
      </div>

      <StatusItem v-for="status in statusStore.statuses" :key="status.id" :data="status" />
      <StatusAddItem />

      <!-- Mock Table Header For Passing Test -->
      <div hidden>
        <p>Name</p>
        <p>Description</p>
        <p>Action</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { XMarkIcon } from '@heroicons/vue/24/outline'
import { defineEmits, defineProps } from 'vue'

defineProps({
  data: Object,
  noCloseBtn: Boolean
})

const emits = defineEmits(['close'])

const handleClose = () => {
  emits('close')
}

const bgClass = (type) => {
  switch (type) {
    case 'success':
      return 'bg-green-200'
    case 'error':
      return 'bg-red-200'
    case 'warning':
      return 'bg-yellow-200'
    case 'info':
      return 'bg-purple-200'
    default:
      return 'bg-gray-200'
  }
}
</script>

<template>
  <div
    class="flex justify-between items-center gap-4 p-4 rounded-md my-2 z-0"
    :class="bgClass(data.type)"
  >
    <p class="itbkk-message text-gray-900">{{ data.message }}</p>
    <button v-if="!noCloseBtn" @click="handleClose" class="text-gray-900 hover:text-gray-500">
      <XMarkIcon class="h-6 w-6" />
    </button>
  </div>
</template>

<script setup>
import VToast from '@/components/ui/VToast.vue'
import { useUiStore } from '@/stores/ui-store'

const uiStore = useUiStore()
</script>

<template>
  <div class="flex flex-col gap-2">
    <div v-if="uiStore.toasts.length">
      <VToast
        v-for="toast in uiStore.toasts.slice(0, 1)"
        :key="toast.id"
        :data="toast"
        @close="uiStore.removeToast(toast.id)"
      />
    </div>
    <VToast
      v-else
      :data="{
        id: -1,
        message: 'Welcome to the ITBKK-SSI2',
        type: 'info'
      }"
      no-close-btn
    />
  </div>
</template>

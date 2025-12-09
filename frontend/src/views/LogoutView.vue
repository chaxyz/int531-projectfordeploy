<script setup>
import { useAuthStore } from '@/stores/auth-store'
import { onMounted } from 'vue'

const authStore = useAuthStore()

onMounted(() => {
  authStore.logout()
})
</script>

<template>
  <div class="flex flex-col items-center justify-center w-full h-full p-4 text-white text-lg">
    กำลังออกจากระบบ...
  </div>
</template>

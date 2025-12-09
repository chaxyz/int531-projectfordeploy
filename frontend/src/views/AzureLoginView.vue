<script setup>
import { useAuthStore } from '@/stores/auth-store'
import { useStatusStore } from '@/stores/status-store'
import { useTaskStore } from '@/stores/task-store'
import { onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const taskStore = useTaskStore()
const statusStore = useStatusStore()
const authStore = useAuthStore()

const azureLogin = async () => {
  const code = route.query.code
  if (code) {
    await authStore.azureLogin(code)
  }

  if (authStore.isLogged) {
    router.push('/')
  }

  router.push('/login')
}

onMounted(async () => {
  statusStore.clearStatuses()
  taskStore.clearTasks()

  await azureLogin()
})
</script>

<template>
  <div class="flex flex-col items-center justify-center w-full h-full p-4 text-white text-lg">
    กำลังเข้าสู่ระบบ...
  </div>
</template>

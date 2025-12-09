<script setup>
import AuthForm from '@/components/auth/AuthForm.vue'
import { useAuthStore } from '@/stores/auth-store'
import { useStatusStore } from '@/stores/status-store'
import { useTaskStore } from '@/stores/task-store'
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const taskStore = useTaskStore()
const statusStore = useStatusStore()
const authStore = useAuthStore()

const loginUser = async (formData) => {
  await authStore.login(formData.username, formData.password)
}

onMounted(() => {
  statusStore.clearStatuses()
  taskStore.clearTasks()

  if (authStore.isLogged) {
    router.push({ name: 'home' })
  }
})
</script>

<template>
  <AuthForm @submit="loginUser" />
</template>

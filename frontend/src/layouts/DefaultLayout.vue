<script setup>
import ToastList from '@/components/ui/ToastList.vue'
import VNavbar from '@/components/ui/VNavbar.vue'
import { useAuthStore } from '@/stores/auth-store'
import { onMounted } from 'vue'
import { RouterView } from 'vue-router'

const authStore = useAuthStore()

onMounted(() => {
  authStore.initProfile()
})
</script>

<template>
  <VNavbar />
  <main class="container mx-auto p-2 md:p-4">
    <ToastList />
    <div class="my-2" />
    <RouterView />
  </main>
</template>

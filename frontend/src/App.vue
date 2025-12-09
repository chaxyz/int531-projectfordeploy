<script setup>
import { onMounted } from 'vue'
import { RouterView } from 'vue-router'
import { msalInstance } from '@/utils/msal-config'

onMounted(async () => {
  /* Initialize MSAL instance */
  try {
    await msalInstance.initialize()
  } catch (error) {
    console.log('Initialization error', error)
  }
})
</script>

<template>
  <div class="w-max-screen bg-gradient-to-br from-black from-30% to-[#11063E] min-h-screen">
    <RouterView />
  </div>
</template>

<style scoped></style>

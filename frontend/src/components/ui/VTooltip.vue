<script setup>
import { defineProps } from 'vue'

defineProps({
  message: {
    type: String,
    required: true
  }
})
</script>

<template>
  <div v-if="message" class="lg:tooltip" :data-tip="message">
    <slot />
  </div>
  <slot v-else />
</template>

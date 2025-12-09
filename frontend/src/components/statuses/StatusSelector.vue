<script setup lang="js">
import { useStatusStore } from '@/stores/status-store'
import { computed, onMounted } from 'vue'

const props = defineProps({
  ignoreStatuses: Array,
  disabled: Boolean,
  selectedStatus: Number
})

const emits = defineEmits(['input'])
const modelValue = defineModel()

const statusStore = useStatusStore()

const statuses = computed(() => {
  return statusStore.statuses.filter((status) => {
    return !props.ignoreStatuses?.includes(status.id)
  })
})

const handleChange = (event) => {
  emits('input', event.target.value)
}

onMounted(() => {
  statusStore.getStatuses()
})
</script>

<template>
  <label class="form-control w-full">
    <div class="block mb-3 text-lg font-medium">Status</div>
    <select
      v-model="modelValue"
      class="itbkk-status w-full rounded-lg p-4 shadow-xl shadow-[#7728F5]/40 border border-[#7728F5]"
      :readonly="props.disabled"
      :disabled="props.disabled"
      @input="handleChange"
      required
    >
      <option
        v-for="status in statuses"
        :key="status.id"
        :value="status.id"
        :selected="status.id === props.selectedStatus"
      >
        {{ status.name }}
      </option>
    </select>
  </label>
</template>

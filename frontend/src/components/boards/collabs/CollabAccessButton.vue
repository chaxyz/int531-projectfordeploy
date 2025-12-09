<script setup>
import { useBoardStore } from '@/stores/board-store'
import { defineEmits, defineProps } from 'vue'
import VTooltip from '@/components/ui/VTooltip.vue'

const boardStore = useBoardStore()

const props = defineProps({
  accessRight: {
    type: String,
    required: true
  }
})
const emit = defineEmits(['updateAccessRight'])

const handleAccessChange = (e) => {
  emit('updateAccessRight', e.target.value)
  e.target.value = props.accessRight
}
</script>

<template>
  <select
    v-if="boardStore.isCurrentBoardOwner"
    class="itbkk-access-right select select-bordered w-full btn btn-sm md:btn-md rounded-3xl"
    :value="accessRight"
    @change="handleAccessChange"
  >
    <option value="READ">READ</option>
    <option value="WRITE">WRITE</option>
  </select>
  <VTooltip
    v-else
    :message="
      !boardStore.isCurrentBoardOwner ? 'You need to be the owner to change access right' : ''
    "
  >
    <select
      class="itbkk-access-right select select-bordered w-full btn btn-sm md:btn-md rounded-3xl"
      :value="accessRight"
      disabled
    >
      <option value="READ">READ</option>
      <option value="WRITE">WRITE</option>
    </select>
  </VTooltip>
</template>

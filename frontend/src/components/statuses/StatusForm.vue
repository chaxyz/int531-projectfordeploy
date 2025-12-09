<script setup>
import { useBoardStore } from '@/stores/board-store'
import { clientTimezone, formatDateTime } from '@/utils/formatter'
import { computed, defineEmits, defineProps, ref } from 'vue'
import VTooltip from '../ui/VTooltip.vue'
import { CANT_EDIT_BOARD } from '@/utils/constant'

const LENGTH = {
  NAME: 50,
  DESCRIPTION: 200
}

const props = defineProps({
  data: Object,
  kind: {
    type: String,
    required: true
  }
})
const emits = defineEmits(['confirm', 'cancel'])

const defaultData = {
  name: '',
  description: '',
  color: '#000000'
}

const messagePreviewTransform = (input) => {
  return {
    ...input,
    name: input.name || 'No Name Provided',
    description: input.description || 'No Description Provided',
    color: input.color || '#000000'
  }
}

const fromData = ref(props.kind === 'create' ? defaultData : messagePreviewTransform(props.data))

const handleSubmit = () => {
  emits('confirm', fromData.value)
}

const isFormChanged = ref(false)
const handleChange = () => {
  isFormChanged.value = true
}

const isFormValid = computed(() => !!fromData.value.name?.trim() && isFormChanged.value)

const boardStore = useBoardStore()
</script>

<template>
  <form
    @submit.prevent="handleSubmit"
    class="itbkk-modal-status bg-white p-4 rounded-lg shadow-md transition-all duration-300"
  >
    <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
      <div class="col-span-3">
        <label class="form-control">
          <div class="block text-lg font-medium">Name</div>
          <div class="text-right text-xs text-gray-500 mb-2">
            {{ fromData.name?.length || 0 }} / {{ LENGTH.NAME }}
          </div>
          <textarea
            v-model="fromData.name"
            class="itbkk-status-name w-full rounded-lg p-4 shadow-xl shadow-[#7728F5]/40 border border-[#7728F5]"
            :class="{
              italic: !props.data?.name?.length,
              'text-gray-500': !props.data?.name?.length
            }"
            :maxlength="LENGTH.NAME"
            :readonly="props.kind === 'preview'"
            required
            @input="handleChange"
          ></textarea>
        </label>
      </div>
      <div class="col-span-3 mt-4">
        <label class="form-control">
          <div class="block text-lg font-medium">Description</div>
          <div class="text-right text-xs text-gray-500 mb-2">
            {{ fromData.description?.length || 0 }} / {{ LENGTH.DESCRIPTION }}
          </div>
          <textarea
            v-model="fromData.description"
            class="itbkk-status-description h-56 md:h-96 w-full rounded-lg p-4 shadow-xl shadow-[#7728F5]/40 border border-[#7728F5]"
            :class="{
              italic: !props.data?.description?.length,
              'text-gray-500': !props.data?.description?.length
            }"
            :maxlength="LENGTH.DESCRIPTION"
            :readonly="props.kind === 'preview'"
            @input="handleChange"
          ></textarea>
        </label>
      </div>
    </div>

    <!-- Color Picker and Date Section at the Bottom -->
    <div class="flex flex-col md:flex-row md:justify-between items-center mt-4 gap-4">
      <div class="flex flex-row gap-4 items-center">
        <!-- Color Picker -->
        <label class="form-control w-full md:w-auto">
          <div class="block mb-2 text-sm font-medium">Color</div>
          <div class="relative">
            <input
              type="color"
              v-model="fromData.color"
              class="itbkk-color w-full rounded-lg p-10 shadow-xl shadow-[#7728F5]/40 border border-[#7728F5] cursor-pointer"
              :style="{ backgroundColor: fromData.color }"
              @input="handleChange"
            />
            <div
              class="absolute top-0 right-0 bottom-0 left-0 rounded-lg border-2 border-[#7728F5] pointer-events-none"
            >
              <div
                :style="{ backgroundColor: fromData.color }"
                class="w-full h-full rounded-lg opacity-25"
              ></div>
            </div>
          </div>
        </label>

        <!-- Date Info -->
        <div v-if="props.kind !== 'create' && props.data" class="flex flex-col gap-2 my-4">
          <p class="itbkk-timezone">Timezone: {{ clientTimezone }}</p>
          <p class="itbkk-created-on">Created On: {{ formatDateTime(props.data.createdOn) }}</p>
          <p class="itbkk-updated-on">Updated On: {{ formatDateTime(props.data.updatedOn) }}</p>
        </div>
      </div>
    </div>

    <!-- Action Buttons at the Bottom -->
    <div class="flex justify-end mt-4 gap-4">
      <button
        type="button"
        @click="emits('cancel')"
        class="itbkk-button-cancel bg-gray-500 hover:bg-gray-700 text-white py-2 px-1 md:px-4 rounded-lg w-[20%] text-xs font-bold md:text-md"
      >
        Cancel
      </button>
      <VTooltip :message="!boardStore.isCurrentBoardEditor ? CANT_EDIT_BOARD : ''">
        <button
          type="submit"
          class="itbkk-button-confirm bg-purple-500 hover:bg-purple-700 text-white font-bold py-2 px-1 md:px-4 rounded-lg disabled:opacity-50 disabled:cursor-not-allowed w-[80%] text-xs md:text-md"
          :class="{ disabled: !isFormValid }"
          :disabled="!isFormValid || !boardStore.isCurrentBoardEditor"
        >
          Save
        </button>
      </VTooltip>
    </div>
  </form>
</template>

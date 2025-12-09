<script setup>
import { Dialog, DialogPanel, DialogTitle, TransitionChild, TransitionRoot } from '@headlessui/vue'
import { XMarkIcon } from '@heroicons/vue/24/outline'
import VTooltip from './VTooltip.vue'

// Define the props with default values
defineProps({
  show: Boolean,
  confimButtonDisabled: {
    type: Boolean,
    default: false
  },
  confimButtonDisabledTooltip: {
    type: String,
    default: 'You cant use this feature'
  },
  confimButtonLabel: {
    type: String,
    default: 'Confirm'
  },
  cancelButtonLabel: {
    type: String,
    default: 'Cancel'
  },
  hideConfirmButton: {
    type: Boolean,
    default: false
  }
})

// Define the event emitters
const emits = defineEmits(['confirm', 'cancel'])

// Methods to handle confirm and cancel actions
const handleConfirm = () => {
  emits('confirm')
}

const handleCancel = () => {
  emits('cancel')
}
</script>

<template>
  <TransitionRoot
    v-if="show"
    appear
    :show="show"
    as="template"
    class="itbkk-modal-new itbkk-modal-alert"
  >
    <Dialog as="div" @close="handleCancel" class="relative z-50">
      <TransitionChild
        as="template"
        enter="duration-300 ease-out"
        enter-from="opacity-0"
        enter-to="opacity-100"
        leave="duration-200 ease-in"
        leave-from="opacity-100"
        leave-to="opacity-0"
      >
        <div class="fixed inset-0 bg-black/25" />
      </TransitionChild>

      <div class="fixed inset-0 overflow-y-auto w-full">
        <div class="flex min-h-full items-center justify-center p-4 text-center">
          <TransitionChild
            as="template"
            enter="duration-300 ease-out"
            enter-from="opacity-0 scale-95"
            enter-to="opacity-100 scale-100"
            leave="duration-200 ease-in"
            leave-from="opacity-100 scale-100"
            leave-to="opacity-0 scale-95"
          >
            <DialogPanel
              class="w-full max-w-7xl transform overflow-hidden rounded-2xl bg-white p-6 text-left align-middle shadow-xl transition-all"
            >
              <DialogTitle
                as="h2"
                class="text-lg font-medium leading-6 text-gray-900 truncate flex justify-between"
              >
                <slot name="title">
                  <span>Are you sure?</span>
                </slot>
                <XMarkIcon class="w-6 h-6 float-right cursor-pointer" @click="handleCancel" />
              </DialogTitle>

              <div class="mt-4">
                <slot />
              </div>

              <div class="flex justify-end mt-4 gap-4">
                <VTooltip v-if="confimButtonDisabled" :message="confimButtonDisabledTooltip">
                  <button
                    v-if="!hideConfirmButton"
                    type="button"
                    class="itbkk-button-confirm itbkk-button-ok bg-green-500 hover:bg-green-700 text-white font-bold py-2 px-4 rounded-full disabled:opacity-50 disabled:cursor-not-allowed"
                    :disabled="true"
                    :class="{ disabled: confimButtonDisabled }"
                  >
                    {{ confimButtonLabel }}
                  </button>
                </VTooltip>
                <button
                  v-if="!hideConfirmButton && !confimButtonDisabled"
                  @click="handleConfirm"
                  type="button"
                  class="itbkk-button-confirm itbkk-button-ok bg-green-500 hover:bg-green-700 text-white font-bold py-2 px-4 rounded-full disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {{ confimButtonLabel }}
                </button>
                <button
                  @click="handleCancel"
                  type="button"
                  class="itbkk-button-cancel bg-gray-500 hover:bg-gray-700 text-white font-bold py-2 px-4 rounded-full"
                >
                  {{ cancelButtonLabel }}
                </button>
              </div>
            </DialogPanel>
          </TransitionChild>
        </div>
      </div>
    </Dialog>
  </TransitionRoot>
</template>

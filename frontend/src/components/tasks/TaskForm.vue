<script setup lang="js">
import StatusSelector from '@/components/statuses/StatusSelector.vue'
import { useBoardStore } from '@/stores/board-store'
import { useStatusStore } from '@/stores/status-store'
import { clientTimezone, formatDateTime, formatFileSize } from '@/utils/formatter'
import { computed, onMounted, ref, watch } from 'vue'
import VTooltip from '../ui/VTooltip.vue'
import { CANT_EDIT_BOARD, FILE_LIMIT, FILE_SIZE_LIMIT } from '@/utils/constant'
import { useUiStore } from '@/stores/ui-store'
import { useTaskStore } from '@/stores/task-store'
import { ArrowDownOnSquareIcon, TrashIcon } from '@heroicons/vue/24/outline'
import ConfirmModal from '../ui/ConfirmModal.vue'

const LENGTH = {
  TITLE: 100,
  DESCRIPTION: 500,
  ASSIGNEES: 30
}

const props = defineProps({
  data: Object,
  kind: {
    type: String,
    required: true
  }
})

const emits = defineEmits(['confirm', 'cancel'])

const uiStore = useUiStore()
const taskStore = useTaskStore()
const statusStore = useStatusStore()

const errors = computed(() => {
  const errors = new Set([])
  fromData.value.attachments.forEach((attachment) => {
    errors.add(attachment.error)
  })

  return errors
})

const defaultData = {
  title: '',
  description: '',
  assignees: '',
  status: null,
  deletedIds: [],
  attachments: []
}

const messagePreviewTransform = (input) => {
  return {
    ...input,
    title: input.title || 'No Title Provided',
    description: input.description || 'No Description Provided',
    assignees: input.assignees || 'Unassigned',
    status: input.status?.id || statusStore.statuses[0]?.id || null, // Use default status if missing
    deletedIds: [],
    attachments: input.attachments || []
  }
}

const fromData = ref(
  props.kind === 'create'
    ? {
        ...defaultData,
        status: statusStore.statuses.find((status) => status.name === 'No Status')?.id
      }
    : messagePreviewTransform(props.data)
)

watch(
  () => statusStore.statuses,
  (newStatuses) => {
    if (props.kind === 'create' && newStatuses.length > 0) {
      fromData.value.status = newStatuses.find((status) => status.name === 'No Status')?.id
    }
  }
)

const handleSubmit = () => {
  emits('confirm', fromData.value)
}

const isFormChanged = ref(false)
const handleChange = () => {
  isFormChanged.value = true
}

const isFormValid = computed(() => !!fromData.value.title?.trim() && isFormChanged.value)

onMounted(async () => {
  statusStore.getStatuses()

  if (props.kind === 'create') return

  fromData.value.attachments = await Promise.all(
    fromData.value.attachments.map(async (attachment) => ({
      ...attachment,
      blob: await taskStore.previewAttachment(attachment.id)
    }))
  )
})

const boardStore = useBoardStore()

const isFileNameInCurrentAttachments = (filename) => {
  return fromData.value.attachments.some((attachment) => attachment.filename === filename)
}

const fileInputRef = ref(null)
const noErrorAttachments = computed(() =>
  fromData.value.attachments.filter((attachment) => !attachment.error)
)
const handleFileUpload = (event) => {
  if (props.kind !== 'edit') return

  const files = Array.from(event.target.files)
  if (files.length === 0) return

  const currentAttachments = fromData.value.attachments.filter((attachment) => !attachment.error)
  const newAttachments = []
  let currentSize = currentAttachments.length

  files.forEach((file) => {
    let errorMessage = null

    if (isFileNameInCurrentAttachments(file.name)) {
      errorMessage = `File ${file.name} cannot be added or updated to the attachments. Please delete the attachment and add again to update the file.`
    }

    if (currentSize >= FILE_LIMIT) {
      errorMessage = `Each task can have at most ${FILE_LIMIT} files.`
    }

    if (file.size > FILE_SIZE_LIMIT) {
      errorMessage = `${file.name} cannot be larger than ${formatFileSize(FILE_SIZE_LIMIT)}.`
    }

    const attachment = {
      id: `tmp-${Math.random().toString(36).substring(7)}`,
      filename: file.name,
      size: file.size,
      file,
      error: errorMessage,
      blob: URL.createObjectURL(file)
    }

    if (!attachment.error) {
      isFormChanged.value = true
      currentSize++
    }

    newAttachments.push(attachment)
  })

  fromData.value.attachments = [...currentAttachments, ...newAttachments]

  if (fileInputRef.value) {
    fileInputRef.value.value = ''
  }
}

const fileModal = ref({
  id: null,
  type: 'delete',
  show: false,
  blob: null,
  filename: ''
})

const handleDeleteAttachment = (id) => {
  if (props.kind !== 'edit') return

  if (id && !`${id}`.startsWith('tmp-')) {
    fromData.value.deletedIds.push(id)
  }

  fromData.value.attachments = fromData.value.attachments.filter(
    (attachment) => attachment.id !== id
  )

  isFormChanged.value = true
  fileModal.value.show = false
}

const imageTypes = ['png', 'jpg', 'jpeg', 'gif', 'bmp', 'webp', 'svg', 'ico', 'tif', 'tiff']
const supportedTypes = [...imageTypes, 'pdf', 'txt']
const openPreviewModal = async (id, filename) => {
  try {
    let blob = fromData.value.attachments.find((attachment) => attachment.id === id)?.blob
    const fileExtension = filename.split('.').pop().toLowerCase()

    if (supportedTypes.includes(fileExtension)) {
      fileModal.value = {
        id,
        type: 'preview',
        show: true,
        blob,
        filename
      }
    } else {
      await taskStore.downloadAttachment(blob, filename)
    }
  } catch (error) {
    uiStore.addToast(`Failed to preview ${filename}`, 'error')
  }
}

const openDeleteModal = (id, filename) => {
  fileModal.value = {
    id,
    type: 'delete',
    show: true,
    blob: null,
    filename
  }
}

const getThumbnailImage = (blob, filename) => {
  const fileExtension = filename.split('.').pop().toLowerCase()

  if (imageTypes.includes(fileExtension)) {
    return blob
  }

  return null
}
</script>

<template>
  <form
    @submit.prevent="handleSubmit"
    class="itbkk-modal-task bg-white p-10 rounded-lg shadow-md transition-all duration-300 shadow-[#7728F5]"
  >
    <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
      <div class="col-span-3 md:col-span-2">
        <label class="form-control">
          <div class="flex justify-between mb-3 text-lg font-medium">
            Title
            <div class="text-right text-xs text-gray-500 mt-3">
              {{ fromData.title?.length || 0 }} / {{ LENGTH.TITLE }}
            </div>
          </div>
          <input
            v-model="fromData.title"
            class="itbkk-title border border-[#7728F5] w-full rounded-lg px-4 py-4 shadow-xl shadow-[#7728F5]/40 items-center"
            :class="{
              italic: props.kind !== 'create' && !props.data?.title?.length,
              'text-gray-500': props.kind !== 'create' && !props.data?.title?.length
            }"
            :maxlength="LENGTH.TITLE"
            :readonly="props.kind === 'preview'"
            @input="handleChange"
            required
          />
        </label>
      </div>
      <StatusSelector
        class="col-span-3 md:col-span-1"
        v-model="fromData.status"
        :disabled="props.kind === 'preview'"
        :selectedStatus="fromData.status"
        @input="handleChange"
      />
      <div class="col-span-3 md:col-span-3">
        <label class="form-control">
          <div class="block mb-2 text-lg font-medium">
            Description
            <div class="text-right text-xs text-gray-500 mt-3">
              {{ fromData.description?.length || 0 }} / {{ LENGTH.DESCRIPTION }}
            </div>
          </div>

          <textarea
            v-model="fromData.description"
            class="itbkk-description h-56 md:h-96 border border-[#7728F5] w-full rounded-lg p-4 shadow-xl shadow-[#7728F5]/40"
            :class="{
              italic: props.kind !== 'create' && !props.data?.description?.length,
              'text-gray-500': props.kind !== 'create' && !props.data?.description?.length
            }"
            :maxlength="LENGTH.DESCRIPTION"
            :readonly="props.kind === 'preview'"
            @input="handleChange"
          ></textarea>
        </label>
      </div>
      <div class="col-span-3 md:col-span-3 mb-4">
        <label class="form-control">
          <div class="block mb-2 text-lg font-medium">
            Assignees
            <div class="text-right text-xs text-gray-500">
              {{ fromData.assignees?.length || 0 }} / {{ LENGTH.ASSIGNEES }}
            </div>
          </div>
          <textarea
            v-model="fromData.assignees"
            class="itbkk-assignees border border-[#7728F5] w-full rounded-lg p-4 h-20 md:h-32 shadow-xl shadow-[#7728F5]/40"
            :class="{
              italic: props.kind !== 'create' && !props.data?.assignees?.length,
              'text-gray-500': props.kind !== 'create' && !props.data?.assignees?.length
            }"
            :maxlength="LENGTH.ASSIGNEES"
            :readonly="props.kind === 'preview'"
            @input="handleChange"
          ></textarea>
          <!-- <div class="label">
            <div class="text-right text-xs text-gray-500">
              {{ fromData.assignees?.length || 0 }} / {{ LENGTH.ASSIGNEES }}
            </div>
          </div> -->
        </label>

        <div v-if="props.kind !== 'create' && props.data" class="flex flex-col gap-2 my-4">
          <p class="itbkk-timezone">Timezone: {{ clientTimezone }}</p>
          <p class="itbkk-created-on">Created On: {{ formatDateTime(props.data.createdOn) }}</p>
          <p class="itbkk-updated-on">Updated On: {{ formatDateTime(props.data.updatedOn) }}</p>
        </div>

        <div v-if="props.kind !== 'create'" class="flex flex-col gap-2">
          <div class="block mb-2 text-lg font-medium">Attachments</div>
          <div
            class="flex items-center justify-center w-full"
            v-if="props.kind === 'edit' && noErrorAttachments.length < FILE_LIMIT"
          >
            <label
              for="upload-file"
              class="flex items-center justify-center w-full h-32 bg-gray-100 dark:bg-gray-800 rounded-md cursor-pointer"
            >
              <div class="flex flex-col items-center justify-center pt-5 pb-6">
                <p class="mb-2 text-sm text-gray-500 dark:text-gray-400">
                  <span class="font-semibold">Click to upload</span>
                </p>
                <p class="text-xs text-gray-500 dark:text-gray-400">
                  File size limit: {{ formatFileSize(FILE_SIZE_LIMIT) }}
                </p>
              </div>
              <input
                ref="fileInputRef"
                id="upload-file"
                type="file"
                class="hidden"
                multiple
                @change.prevent="handleFileUpload"
                :disabled="props.kind !== 'edit' || noErrorAttachments.length >= FILE_LIMIT"
              />
            </label>
          </div>
          <div class="flex flex-col gap-2">
            <div
              v-for="attachment in fromData.attachments"
              :key="attachment.id"
              class="flex items-center justify-between bg-gray-100 rounded-md px-4 py-2 text-sm text-gray-500 w-full"
            >
              <!-- Thumbnail -->
              <img
                v-if="attachment.blob && getThumbnailImage(attachment.blob, attachment.filename)"
                :src="getThumbnailImage(attachment.blob, attachment.filename)"
                class="w-10 h-10 object-cover rounded-md"
              />
              <img
                v-else
                src="@/assets/images/files/default.png"
                class="w-10 h-10 object-cover rounded-md"
              />
              <p
                class="truncate hover:underline cursor-pointer"
                @click="openPreviewModal(attachment.id, attachment.filename)"
              >
                <span
                  :class="{ 'line-through': attachment.error, 'text-red-500': attachment.error }"
                  >{{ attachment.filename }}</span
                >
                <span class="text-xs text-gray-400">({{ formatFileSize(attachment.size) }})</span>
              </p>
              <div class="flex gap-2">
                <!-- <button
                  @click="openPreviewModal(attachment.id, attachment.filename)"
                  class="text-gray-500 hover:text-gray-700"
                  type="button"
                >
                  <ViewfinderCircleIcon class="h-5 w-5" />
                </button> -->
                <button
                  @click="taskStore.downloadAttachment(attachment.id, attachment.filename)"
                  class="text-blue-500 hover:text-blue-700"
                  type="button"
                >
                  <ArrowDownOnSquareIcon class="h-5 w-5" />
                </button>
                <button
                  v-if="props.kind === 'edit'"
                  type="button"
                  @click="openDeleteModal(attachment.id, attachment.filename)"
                  class="text-red-500 hover:text-red-700"
                >
                  <TrashIcon class="h-5 w-5" />
                </button>
              </div>
            </div>
          </div>
          <p class="text-red-500" v-for="error in errors" :key="error">
            {{ error }}
          </p>
        </div>
      </div>
    </div>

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
          :class="{
            disabled: !isFormValid || !boardStore.isCurrentBoardEditor
          }"
          :disabled="!isFormValid || !boardStore.isCurrentBoardEditor"
        >
          Save
        </button>
      </VTooltip>
    </div>
  </form>

  <ConfirmModal
    :show="fileModal.show"
    @confirm="fileModal.type === 'delete' ? handleDeleteAttachment(fileModal.id) : null"
    @cancel="fileModal.show = false"
    :hideConfirmButton="fileModal.type === 'preview'"
    :confim-button-label="fileModal.type === 'delete' ? 'Delete' : null"
  >
    <template #title>
      <h2 v-if="fileModal.type === 'delete'">Delete Attachment</h2>
      <h2 v-else-if="fileModal.type === 'preview'">Preview Attachment</h2>
    </template>
    <div v-if="fileModal.type === 'delete'">
      <p>Do you want to delete the attachment?</p>
      <p>{{ fileModal.filename }}</p>
    </div>

    <div v-else-if="fileModal.type === 'preview'">
      <div v-if="fileModal.blob" class="w-full h-96">
        <img
          v-if="
            ['png', 'jpg', 'jpeg', 'gif', 'bmp', 'webp', 'svg', 'ico', 'tif', 'tiff'].includes(
              fileModal.filename.split('.').pop().toLowerCase()
            )
          "
          :src="fileModal.blob"
          class="w-full h-full object-contain"
        />
        <iframe v-else :src="fileModal.blob" class="w-full h-full"></iframe>
      </div>
      <h1 v-else>Cant preview this file</h1>
    </div>
  </ConfirmModal>
</template>

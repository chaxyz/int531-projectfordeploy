<script setup>
import { useAuthStore } from '@/stores/auth-store'
import { computed, defineEmits, ref } from 'vue'
import IconMs from '@/components/icons/IconMs.vue'

const authStore = useAuthStore()

const emits = defineEmits(['submit'])

const formData = ref({
  username: '',
  password: ''
})

const submitForm = () => {
  emits('submit', formData.value)
}

const btnDisabled = computed(() => {
  return !formData.value.username || !formData.value.password
})
</script>

<template>
  <div class="flex flex-col items-center justify-center w-full h-full p-4">
    <div
      v-if="authStore.isLogged && authStore.user"
      class="flex flex-col items-center space-y-2 w-full"
    >
      <div
        class="flex flex-col items-center space-y-2 bg-white p-4 rounded-3xl shadow-lg w-full md:max-w-lg"
      >
        <h1 class="font-extrabold text-2xl md:text-4xl">WELCOME</h1>
        <p class="text-lg">
          You are logged in as <span class="font-bold">{{ authStore.user.name }}</span>
        </p>
      </div>

      <button @click="authStore.logout" class="btn btn-error mt-4">Logout</button>
    </div>

    <div
      v-if="!authStore.isLogged"
      class="w-full md:max-w-4xl md:p-6 bg-white rounded-3xl shadow-2xl flex"
    >
      <form @submit.prevent="submitForm" class="w-full md:w-1/2 p-4 md:p-8 space-y-6">
        <h1 class="text-3xl font-extrabold text-center">Welcome to SSI-2</h1>
        <h1 class="text-center">Please enter your details</h1>

        <button
          class="flex items-center justify-center w-full py-3 rounded-3xl text-black border-2 border-black shadow-lg shadow-[#7728F5]/50"
          type="button"
          @click="authStore.loginAzure"
        >
          <IconMs class="w-6 h-6 mr-2" />
          Login with Microsoft Teams
        </button>
        <div class="flex items-center my-4">
          <hr class="w-full border-gray-300" />
          <span class="px-3 text-gray-500">OR</span>
          <hr class="w-full border-gray-300" />
        </div>

        <div class="w-full flex flex-col">
          <label for="username" class="font-bold md:text-lg">Username</label>
          <input
            id="username"
            v-model="formData.username"
            type="text"
            required
            autocomplete="username"
            maxlength="50"
            class="itbkk-username input input-bordered border-black bg-blac w-full rounded-3xl shadow-lg shadow-[#7728F5]/50"
          />
        </div>
        <div class="w-full flex flex-col">
          <label for="password" class="font-bold md:text-lg">Password</label>
          <input
            id="password"
            v-model="formData.password"
            type="password"
            required
            autocomplete="current-password"
            maxlength="14"
            class="itbkk-password input input-bordered border-black w-full rounded-3xl shadow-lg shadow-[#7728F5]/50"
          />
        </div>
        <button
          :disabled="btnDisabled"
          class="itbkk-button-signin btn bg-[#7728F5] w-full rounded-3xl text-white disabled:cursor-not-allowed shadow-lg shadow-[#7728F5]/50 hover:shadow-[#7728F5]/40 hover:bg-[#7728F5]/90"
          :class="{ disabled: btnDisabled }"
          type="submit"
        >
          Login
        </button>
      </form>

      <div class="w-1/2 hidden md:flex items-center justify-center">
        <img
          src="@/assets/images/auth-image.jpg"
          alt="Login"
          class="rounded-3xl h-full shadow-lg"
        />
      </div>
    </div>
  </div>
</template>

<template>
  <div
    class="flex flex-col items-center justify-center h-full bg-red-300/50 rounded-lg border border-gray-200 p-4 my-4 w-auto"
  >
    <div class="text-center">
      <h1 class="text-4xl font-bold">403</h1>
      <p class="itbkk-message text-lg">
        Access denied, you do not have permission to view this page.
      </p>
    </div>

    <router-link to="/" class="itbkk-button bg-red-500 text-white mt-4 rounded-xl p-2">
      Back to Home
    </router-link>
  </div>
</template>

<script setup>
import { useUiStore } from '../../stores/ui.store.js'
import Toast from './Toast.vue'
const ui = useUiStore()
</script>

<template>
  <Teleport to="body">
    <div
      aria-live="assertive"
      class="fixed top-4 right-4 z-[9999] flex flex-col gap-3 pointer-events-none w-[360px] max-w-[calc(100vw-2rem)]"
    >
      <TransitionGroup
        name="toast"
        tag="div"
        class="flex flex-col gap-3"
      >
        <Toast
          v-for="toast in ui.toasts"
          :key="toast.id"
          :toast="toast"
          class="pointer-events-auto"
          @close="ui.removeToast(toast.id)"
        />
      </TransitionGroup>
    </div>
  </Teleport>
</template>

<style scoped>
.toast-enter-active { animation: slideInRight 0.3s ease-out; }
.toast-leave-active { animation: slideOutRight 0.25s ease-in forwards; }
.toast-move         { transition: transform 0.3s ease; }

@keyframes slideInRight {
  from { opacity: 0; transform: translateX(100%); }
  to   { opacity: 1; transform: translateX(0); }
}
@keyframes slideOutRight {
  from { opacity: 1; transform: translateX(0); }
  to   { opacity: 0; transform: translateX(100%); }
}
</style>

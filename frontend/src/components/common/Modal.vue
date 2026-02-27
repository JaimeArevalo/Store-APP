<script setup>
import { onMounted, onUnmounted } from 'vue'

const props = defineProps({
  title:  { type: String, default: '' },
  size:   { type: String, default: 'md' },
  closeable: { type: Boolean, default: true },
})
const emit = defineEmits(['close'])

const sizes = { sm: 'max-w-sm', md: 'max-w-lg', lg: 'max-w-2xl', xl: 'max-w-3xl' }

function onKey(e) {
  if (e.key === 'Escape' && props.closeable) emit('close')
}
onMounted(() => {
  document.addEventListener('keydown', onKey)
  document.body.style.overflow = 'hidden'
})
onUnmounted(() => {
  document.removeEventListener('keydown', onKey)
  document.body.style.overflow = ''
})
</script>

<template>
  <Teleport to="body">
    <div
      class="fixed inset-0 z-50 flex items-center justify-center p-4 animate-fade-in"
      @click.self="closeable && emit('close')"
    >
      <!-- Backdrop -->
      <div class="absolute inset-0 bg-gray-900/50 backdrop-blur-sm" />
      <!-- Panel -->
      <div
        :class="['relative w-full rounded-2xl shadow-modal bg-white animate-scale-in overflow-hidden', sizes[size]]"
        role="dialog"
        aria-modal="true"
        :aria-label="title"
      >
        <!-- Header -->
        <div v-if="title || closeable" class="flex items-center justify-between px-6 py-4 border-b border-gray-100">
          <h2 class="text-lg font-semibold text-gray-900">{{ title }}</h2>
          <button
            v-if="closeable"
            class="p-1.5 rounded-lg text-gray-400 hover:text-gray-600 hover:bg-gray-100 transition-colors"
            @click="emit('close')"
            aria-label="Cerrar"
          >
            <svg class="w-5 h-5" viewBox="0 0 20 20" fill="currentColor">
              <path d="M6.28 5.22a.75.75 0 00-1.06 1.06L8.94 10l-3.72 3.72a.75.75 0 101.06 1.06L10 11.06l3.72 3.72a.75.75 0 101.06-1.06L11.06 10l3.72-3.72a.75.75 0 00-1.06-1.06L10 8.94 6.28 5.22z"/>
            </svg>
          </button>
        </div>
        <!-- Body -->
        <div class="px-6 py-5">
          <slot />
        </div>
        <!-- Footer -->
        <div v-if="$slots.footer" class="px-6 py-4 border-t border-gray-100 bg-surface-50">
          <slot name="footer" />
        </div>
      </div>
    </div>
  </Teleport>
</template>

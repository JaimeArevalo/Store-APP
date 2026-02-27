<script setup>
defineProps({
  size:    { type: String, default: 'md' },
  label:   { type: String, default: 'Cargando...' },
  overlay: { type: Boolean, default: false },
})
const sizes = { sm: 'w-5 h-5', md: 'w-8 h-8', lg: 'w-12 h-12' }
</script>

<template>
  <div :class="overlay ? 'absolute inset-0 flex items-center justify-center bg-white/80 z-10 rounded-xl' : 'flex flex-col items-center justify-center py-16 gap-3'">
    <svg
      :class="['animate-spin text-brand-600', sizes[size]]"
      viewBox="0 0 24 24" fill="none"
    >
      <circle class="opacity-20" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3"/>
      <path class="opacity-80" fill="currentColor" d="M4 12a8 8 0 018-8v3a5 5 0 00-5 5H4z"/>
    </svg>
    <p v-if="!overlay && label" class="text-sm text-gray-500">{{ label }}</p>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  page:       { type: Number, required: true },
  totalPages: { type: Number, required: true },
  totalElements: { type: Number, default: 0 },
  pageSize:   { type: Number, default: 10 },
})
const emit = defineEmits(['change'])

const pages = computed(() => {
  const tp = props.totalPages
  const p  = props.page
  if (tp <= 7) return Array.from({ length: tp }, (_, i) => i)
  const arr = [0]
  if (p > 2) arr.push('...')
  for (let i = Math.max(1, p - 1); i <= Math.min(tp - 2, p + 1); i++) arr.push(i)
  if (p < tp - 3) arr.push('...')
  arr.push(tp - 1)
  return arr
})

const from = computed(() => props.page * props.pageSize + 1)
const to   = computed(() => Math.min((props.page + 1) * props.pageSize, props.totalElements))
</script>

<template>
  <div class="flex items-center justify-between pt-5 mt-5 border-t border-gray-100">
    <p class="text-sm text-gray-500 hidden sm:block">
      Mostrando <span class="font-medium text-gray-700">{{ from }}–{{ to }}</span> de
      <span class="font-medium text-gray-700">{{ totalElements }}</span> resultados
    </p>
    <div class="flex items-center gap-1 mx-auto sm:mx-0">
      <!-- Prev -->
      <button
        :disabled="page === 0"
        class="btn-secondary btn-sm btn-icon disabled:opacity-40"
        @click="emit('change', page - 1)"
        aria-label="Anterior"
      >
        <svg class="w-4 h-4" viewBox="0 0 16 16" fill="currentColor">
          <path d="M9.78 4.22a.75.75 0 010 1.06L7.06 8l2.72 2.72a.75.75 0 11-1.06 1.06L5.47 8.53a.75.75 0 010-1.06l3.25-3.25a.75.75 0 011.06 0z"/>
        </svg>
      </button>
      <!-- Pages -->
      <template v-for="(p, i) in pages" :key="i">
        <span v-if="p === '...'" class="px-1.5 py-1 text-gray-400 text-sm select-none">…</span>
        <button
          v-else
          :class="[
            'w-9 h-9 rounded-lg text-sm font-medium transition-colors',
            p === page
              ? 'bg-brand-600 text-white shadow-sm'
              : 'text-gray-600 hover:bg-surface-100'
          ]"
          @click="emit('change', p)"
        >{{ p + 1 }}</button>
      </template>
      <!-- Next -->
      <button
        :disabled="page >= totalPages - 1"
        class="btn-secondary btn-sm btn-icon disabled:opacity-40"
        @click="emit('change', page + 1)"
        aria-label="Siguiente"
      >
        <svg class="w-4 h-4" viewBox="0 0 16 16" fill="currentColor">
          <path d="M6.22 4.22a.75.75 0 011.06 0l3.25 3.25a.75.75 0 010 1.06L7.28 11.78a.75.75 0 01-1.06-1.06L9.94 8 6.22 4.28a.75.75 0 010-1.06z"/>
        </svg>
      </button>
    </div>
  </div>
</template>

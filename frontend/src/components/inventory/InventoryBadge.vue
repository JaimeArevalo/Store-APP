<script setup>
import { computed } from 'vue'
const props = defineProps({
  available: { type: Number, default: 0 },
  reserved:  { type: Number, default: 0 },
  loading:   { type: Boolean, default: false },
})

const level = computed(() => {
  if (props.available === 0) return 'out'
  if (props.available <= 5) return 'low'
  return 'ok'
})

const config = computed(() => ({
  out: { badge: 'badge-stock-out', label: 'Sin stock',    icon: '❌' },
  low: { badge: 'badge-stock-low', label: `Solo ${props.available} left`, icon: '⚠️' },
  ok:  { badge: 'badge-stock-ok',  label: `${props.available} disponibles`, icon: '✓' },
}[level.value]))
</script>

<template>
  <div v-if="loading" class="skeleton h-7 w-28 rounded-full"></div>
  <div v-else class="flex items-center gap-2">
    <span :class="config.badge">{{ config.label }}</span>
    <span v-if="reserved > 0" class="text-xs text-gray-400">({{ reserved }} reservados)</span>
  </div>
</template>

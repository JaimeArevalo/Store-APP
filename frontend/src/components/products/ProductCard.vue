<script setup>
import { computed } from 'vue'

const props = defineProps({
  product: { type: Object, required: true },
})
defineEmits(['click'])

const attrs    = computed(() => props.product?.attributes || props.product)
const name     = computed(() => attrs.value?.name || '')
const sku      = computed(() => attrs.value?.sku  || props.product?.sku || '')
const status   = computed(() => attrs.value?.status || props.product?.status || 'ACTIVE')
const isActive = computed(() => status.value === 'ACTIVE')
const price    = computed(() => {
  const p = attrs.value?.price ?? props.product?.price ?? 0
  return Number(p).toLocaleString('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 })
})

const hue = computed(() => {
  let h = 0
  for (let i = 0; i < sku.value.length; i++) h = sku.value.charCodeAt(i) + ((h << 5) - h)
  return Math.abs(h % 360)
})
const gradientStyle = computed(() => ({
  background: `linear-gradient(135deg, hsl(${hue.value},60%,85%) 0%, hsl(${(hue.value + 40) % 360},55%,78%) 100%)`
}))
</script>

<template>
  <div
    class="card-hover group flex flex-col overflow-hidden animate-fade-in-up"
    @click="$emit('click', product)"
    tabindex="0"
    @keydown.enter="$emit('click', product)"
    role="button"
    :aria-label="`Ver ${name}`"
  >
    <!-- Image area -->
    <div class="relative h-40 flex items-center justify-center overflow-hidden" :style="gradientStyle">
      <span class="text-4xl font-black text-white/30 select-none tracking-tight uppercase">
        {{ sku.slice(0, 3) }}
      </span>
      <div class="absolute top-3 left-3">
        <span :class="isActive ? 'badge-active' : 'badge-inactive'">
          {{ isActive ? 'Activo' : 'Inactivo' }}
        </span>
      </div>
    </div>

    <!-- Body -->
    <div class="p-4 flex flex-col gap-1 flex-1">
      <p class="text-2xs font-semibold text-gray-400 uppercase tracking-wider">{{ sku }}</p>
      <h3 class="font-semibold text-gray-900 text-sm leading-snug line-clamp-2 group-hover:text-brand-700 transition-colors">{{ name }}</h3>
      <div class="mt-auto pt-3 flex items-center justify-between">
        <span class="text-brand-600 font-bold text-base">{{ price }}</span>
        <span class="text-gray-300 group-hover:text-brand-300 transition-colors">
          <svg class="w-5 h-5" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M3 10a.75.75 0 01.75-.75h10.638L10.23 5.29a.75.75 0 111.04-1.08l5.5 5.25a.75.75 0 010 1.08l-5.5 5.25a.75.75 0 11-1.04-1.08l4.158-3.96H3.75A.75.75 0 013 10z" clip-rule="evenodd"/>
          </svg>
        </span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.text-2xs {
  font-size: 0.625rem;
  line-height: 0.875rem;
}
</style>

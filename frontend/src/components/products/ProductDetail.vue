<script setup>
import { computed } from 'vue'

const props = defineProps({
  product: { type: Object, required: true },
})

const attrs    = computed(() => props.product?.attributes || props.product)
const name     = computed(() => attrs.value?.name || '')
const sku      = computed(() => attrs.value?.sku  || '')
const price    = computed(() => {
  const p = attrs.value?.price ?? 0
  return Number(p).toLocaleString('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 })
})
const status   = computed(() => attrs.value?.status || 'ACTIVE')
const isActive = computed(() => status.value === 'ACTIVE')
const createdAt = computed(() => {
  const d = attrs.value?.createdAt
  if (!d) return null
  return new Date(d).toLocaleDateString('es-CO', { year: 'numeric', month: 'long', day: 'numeric' })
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
  <div class="card overflow-hidden animate-fade-in-up">
    <!-- Banner -->
    <div class="h-36 flex items-center justify-center" :style="gradientStyle">
      <span class="text-6xl font-black text-white/25 tracking-tight uppercase select-none">
        {{ sku.slice(0, 4) }}
      </span>
    </div>
    <!-- Content -->
    <div class="p-6 space-y-5">
      <div class="flex items-start justify-between gap-4">
        <div>
          <span :class="isActive ? 'badge-active' : 'badge-inactive'" class="mb-2">
            {{ isActive ? 'Activo' : 'Inactivo' }}
          </span>
          <h1 class="text-2xl font-bold text-gray-900 mt-1">{{ name }}</h1>
        </div>
        <p class="text-3xl font-extrabold text-brand-600 whitespace-nowrap">{{ price }}</p>
      </div>

      <div class="divider" />

      <dl class="grid grid-cols-2 gap-4 text-sm">
        <div>
          <dt class="text-gray-500 font-medium mb-0.5">SKU</dt>
          <dd class="font-mono text-gray-800 font-semibold">{{ sku }}</dd>
        </div>
        <div v-if="createdAt">
          <dt class="text-gray-500 font-medium mb-0.5">Creado</dt>
          <dd class="text-gray-800">{{ createdAt }}</dd>
        </div>
      </dl>
    </div>
  </div>
</template>

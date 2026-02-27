<script setup>
import { ref, computed, watch } from 'vue'
import ErrorMessage from '../common/ErrorMessage.vue'

const props = defineProps({
  maxQuantity:  { type: Number, required: true },
  loading:      { type: Boolean, default: false },
  errorMessage: { type: String, default: '' },
  productName:  { type: String, default: '' },
  price:        { type: Number, default: 0 },
})
const emit = defineEmits(['submit'])

const quantity = ref(1)

watch(() => props.maxQuantity, (v) => {
  if (quantity.value > v) quantity.value = Math.max(1, v)
})

const total = computed(() => {
  const p = Number(props.price) * quantity.value
  return p.toLocaleString('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 })
})

const canDecrease = computed(() => quantity.value > 1)
const canIncrease = computed(() => quantity.value < props.maxQuantity)
const isValid     = computed(() => quantity.value >= 1 && quantity.value <= props.maxQuantity)

const qError = ref('')

function decrease() { if (canDecrease.value) quantity.value-- }
function increase() { if (canIncrease.value) quantity.value++ }

function handleSubmit() {
  qError.value = ''
  if (quantity.value < 1) { qError.value = 'La cantidad debe ser al menos 1'; return }
  if (quantity.value > props.maxQuantity) { qError.value = `Máximo disponible: ${props.maxQuantity}`; return }
  emit('submit', quantity.value)
}
</script>

<template>
  <div class="card p-6 space-y-5 animate-fade-in-up">
    <h2 class="text-lg font-semibold text-gray-900">Realizar compra</h2>

    <!-- Quantity selector -->
    <div>
      <label class="label">Cantidad</label>
      <div class="flex items-center gap-4">
        <!-- Controls -->
        <div class="flex items-center rounded-xl border-2 border-gray-200 overflow-hidden">
          <button
            type="button"
            class="w-11 h-11 flex items-center justify-center text-gray-500 hover:bg-surface-100 disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
            :disabled="!canDecrease || loading"
            @click="decrease"
            aria-label="Menos"
          >
            <svg class="w-4 h-4" viewBox="0 0 16 16" fill="currentColor">
              <path d="M3.75 7.25a.75.75 0 000 1.5h8.5a.75.75 0 000-1.5h-8.5z"/>
            </svg>
          </button>
          <input
            v-model.number="quantity"
            type="number"
            :min="1"
            :max="maxQuantity"
            class="w-16 text-center text-lg font-bold text-gray-900 border-x border-gray-200 bg-white focus:outline-none py-2"
            :disabled="loading"
          />
          <button
            type="button"
            class="w-11 h-11 flex items-center justify-center text-gray-500 hover:bg-surface-100 disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
            :disabled="!canIncrease || loading"
            @click="increase"
            aria-label="Más"
          >
            <svg class="w-4 h-4" viewBox="0 0 16 16" fill="currentColor">
              <path d="M8.75 3.75a.75.75 0 00-1.5 0v3.5h-3.5a.75.75 0 000 1.5h3.5v3.5a.75.75 0 001.5 0v-3.5h3.5a.75.75 0 000-1.5h-3.5v-3.5z"/>
            </svg>
          </button>
        </div>
        <p class="text-sm text-gray-500">
          de <span class="font-semibold text-gray-700">{{ maxQuantity }}</span> disponibles
        </p>
      </div>
      <p v-if="qError" class="field-error mt-1.5">{{ qError }}</p>
    </div>

    <!-- Total -->
    <div v-if="price > 0" class="flex items-center justify-between px-4 py-3 bg-surface-50 rounded-xl border border-gray-100">
      <span class="text-sm text-gray-600">Total estimado</span>
      <span class="text-xl font-bold text-brand-600">{{ total }}</span>
    </div>

    <!-- Error -->
    <ErrorMessage v-if="errorMessage" :message="errorMessage" />

    <!-- Submit -->
    <button
      type="button"
      class="btn-primary btn-lg w-full"
      :disabled="loading || !isValid"
      @click="handleSubmit"
    >
      <svg v-if="loading" class="animate-spin w-5 h-5" viewBox="0 0 24 24" fill="none">
        <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
        <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v4a4 4 0 00-4 4H4z"/>
      </svg>
      <svg v-else class="w-5 h-5" viewBox="0 0 20 20" fill="currentColor">
        <path d="M1 1.75A.75.75 0 011.75 1h1.628a1.75 1.75 0 011.734 1.51L5.18 3a65.25 65.25 0 0113.36 1.412.75.75 0 01.58.875 48.645 48.645 0 01-1.618 6.2.75.75 0 01-.712.513H6a2.503 2.503 0 00-2.292 1.5H17.25a.75.75 0 010 1.5H2.76a.75.75 0 01-.748-.807 4.002 4.002 0 012.716-3.486L3.626 4.53l-.04-.25A.25.25 0 003.337 4H1.75A.75.75 0 011 3.25V1.75z"/>
      </svg>
      {{ loading ? 'Procesando...' : `Comprar ${quantity > 1 ? quantity + ' unidades' : '1 unidad'}` }}
    </button>
  </div>
</template>

<script setup>
import Modal from './Modal.vue'
defineProps({
  title:    { type: String, default: '¿Estás seguro?' },
  message:  { type: String, default: 'Esta acción no se puede deshacer.' },
  confirmLabel: { type: String, default: 'Confirmar' },
  cancelLabel:  { type: String, default: 'Cancelar' },
  danger:   { type: Boolean, default: false },
  loading:  { type: Boolean, default: false },
})
defineEmits(['confirm', 'cancel'])
</script>

<template>
  <Modal :title="title" size="sm" @close="$emit('cancel')">
    <p class="text-sm text-gray-600">{{ message }}</p>
    <template #footer>
      <div class="flex gap-3 justify-end">
        <button class="btn-secondary" @click="$emit('cancel')">{{ cancelLabel }}</button>
        <button
          :class="danger ? 'btn-danger' : 'btn-primary'"
          :disabled="loading"
          @click="$emit('confirm')"
        >
          <svg v-if="loading" class="animate-spin w-4 h-4" viewBox="0 0 24 24" fill="none">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v4a4 4 0 00-4 4H4z"/>
          </svg>
          {{ confirmLabel }}
        </button>
      </div>
    </template>
  </Modal>
</template>

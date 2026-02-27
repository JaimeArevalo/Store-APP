<script setup>
import { ref, watch } from 'vue'
import { useForm } from 'vee-validate'
import * as yup from 'yup'
import Modal from '../common/Modal.vue'
import ErrorMessage from '../common/ErrorMessage.vue'

const props = defineProps({
  product:  { type: Object, default: null },
  loading:  { type: Boolean, default: false },
  apiError: { type: String, default: '' },
})
const emit = defineEmits(['submit', 'close'])

const isEdit = !!props.product?.id

const schema = yup.object({
  sku:    yup.string().required('El SKU es requerido').max(50, 'Máx 50 caracteres').matches(/^[A-Z0-9\-_]+$/i, 'Solo letras, números, guiones y guiones bajos'),
  name:   yup.string().required('El nombre es requerido').min(2, 'Mínimo 2 caracteres').max(200, 'Máx 200 caracteres'),
  price:  yup.number().typeError('Debe ser un número').min(0, 'Debe ser >= 0').required('El precio es requerido'),
  status: yup.string().oneOf(['ACTIVE', 'INACTIVE']).required(),
  initialStock: yup
    .number()
    .transform((val, orig) => (orig === '' || orig === null || Number.isNaN(val) ? 0 : val))
    .typeError('Debe ser un número')
    .integer('Debe ser un número entero')
    .min(0, 'Debe ser >= 0')
    .default(0),
})

const { defineField, handleSubmit, errors, setValues } = useForm({
  validationSchema: schema,
  initialValues: {
    sku:    props.product?.attributes?.sku    ?? props.product?.sku    ?? '',
    name:   props.product?.attributes?.name   ?? props.product?.name   ?? '',
    price:  props.product?.attributes?.price  ?? props.product?.price  ?? 0,
    status: props.product?.attributes?.status ?? props.product?.status ?? 'ACTIVE',
    initialStock: 0,
  },
})

const [sku,    skuAttrs]    = defineField('sku')
const [name,   nameAttrs]   = defineField('name')
const [price,  priceAttrs]  = defineField('price')
const [status, statusAttrs] = defineField('status')
const [initialStock, initialStockAttrs] = defineField('initialStock')

const onSubmit = handleSubmit((values) => {
  emit('submit', values)
})
</script>

<template>
  <Modal
    :title="isEdit ? 'Editar producto' : 'Nuevo producto'"
    size="md"
    @close="emit('close')"
  >
    <form @submit.prevent="onSubmit" class="space-y-4" novalidate>
      <!-- SKU -->
      <div>
        <label class="label">SKU <span class="text-danger-500">*</span></label>
        <input
          v-model="sku" v-bind="skuAttrs"
          type="text"
          placeholder="ej. PROD-001"
          :class="['input uppercase', errors.sku ? 'input-error' : '']"
          :disabled="isEdit"
        />
        <p v-if="errors.sku" class="field-error">
          <svg class="w-3 h-3" viewBox="0 0 12 12" fill="currentColor"><circle cx="6" cy="6" r="6"/><path d="M5.25 3.75h1.5v3h-1.5zm0 4.5h1.5v1.5h-1.5z" fill="white"/></svg>
          {{ errors.sku }}
        </p>
      </div>
      <!-- Name -->
      <div>
        <label class="label">Nombre <span class="text-danger-500">*</span></label>
        <input
          v-model="name" v-bind="nameAttrs"
          type="text"
          placeholder="Nombre del producto"
          :class="['input', errors.name ? 'input-error' : '']"
        />
        <p v-if="errors.name" class="field-error">{{ errors.name }}</p>
      </div>
      <!-- Price -->
      <div>
        <label class="label">Precio <span class="text-danger-500">*</span></label>
        <div class="relative">
          <span class="absolute left-3.5 top-1/2 -translate-y-1/2 text-gray-400 text-sm font-medium">$</span>
          <input
            v-model="price" v-bind="priceAttrs"
            type="number" min="0" step="0.01"
            placeholder="0.00"
            :disabled="isEdit"
            :class="['input pl-7', isEdit ? 'bg-gray-50 cursor-not-allowed' : '', errors.price ? 'input-error' : '']"
          />
        </div>
        <p v-if="errors.price" class="field-error">{{ errors.price }}</p>
        <p v-else-if="isEdit" class="mt-1 text-xs text-gray-400">
          Para esta prueba el precio es fijo y no se puede editar.
        </p>
      </div>
      <!-- Initial stock (create only) -->
      <div v-if="!isEdit">
        <label class="label">Stock inicial (opcional)</label>
        <div class="relative">
          <input
            v-model="initialStock" v-bind="initialStockAttrs"
            type="number" min="0" step="1"
            placeholder="Cantidad disponible al crear"
            :class="['input', errors.initialStock ? 'input-error' : '']"
          />
        </div>
        <p v-if="errors.initialStock" class="field-error">{{ errors.initialStock }}</p>
        <p v-else class="mt-1 text-xs text-gray-400">
          Si lo dejas vacío, el producto se creará con 0 unidades en inventario.
        </p>
      </div>
      <!-- Status -->
      <div>
        <label class="label">Estado</label>
        <div class="flex gap-3">
          <label
            v-for="opt in [{v:'ACTIVE',l:'Activo'},{v:'INACTIVE',l:'Inactivo'}]"
            :key="opt.v"
            :class="[
              'flex-1 flex items-center gap-2.5 px-4 py-3 rounded-xl border-2 cursor-pointer transition-all',
              status === opt.v
                ? opt.v === 'ACTIVE'
                  ? 'border-success-500 bg-success-50'
                  : 'border-gray-400 bg-gray-50'
                : 'border-gray-200 hover:border-gray-300'
            ]"
          >
            <input
              v-model="status" v-bind="statusAttrs"
              type="radio" :value="opt.v" class="sr-only"
            />
            <span :class="[
              'w-4 h-4 rounded-full border-2 flex items-center justify-center shrink-0',
              status === opt.v ? (opt.v === 'ACTIVE' ? 'border-success-500' : 'border-gray-500') : 'border-gray-300'
            ]">
              <span v-if="status === opt.v" :class="['w-2 h-2 rounded-full', opt.v === 'ACTIVE' ? 'bg-success-500' : 'bg-gray-500']"></span>
            </span>
            <span class="text-sm font-medium text-gray-700">{{ opt.l }}</span>
          </label>
        </div>
      </div>

      <ErrorMessage v-if="apiError" :message="apiError" compact />
    </form>

    <template #footer>
      <div class="flex gap-3 justify-end">
        <button class="btn-secondary" type="button" @click="emit('close')">Cancelar</button>
        <button
          class="btn-primary"
          type="button"
          :disabled="loading"
          @click="onSubmit"
        >
          <svg v-if="loading" class="animate-spin w-4 h-4" viewBox="0 0 24 24" fill="none">
            <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
            <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v4a4 4 0 00-4 4H4z"/>
          </svg>
          {{ isEdit ? 'Guardar cambios' : 'Crear producto' }}
        </button>
      </div>
    </template>
  </Modal>
</template>

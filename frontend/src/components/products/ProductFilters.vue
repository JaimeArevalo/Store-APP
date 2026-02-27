<script setup>
defineProps({
  search: { type: String, default: '' },
  status: { type: String, default: '' },
  sort:   { type: String, default: '' },
})
defineEmits(['update:search', 'update:status', 'update:sort'])

const statusOptions = [
  { value: '',         label: 'Todos' },
  { value: 'ACTIVE',   label: 'Activos' },
  { value: 'INACTIVE', label: 'Inactivos' },
]
const sortOptions = [
  { value: '',               label: 'Ordenar por...' },
  { value: 'price_asc',      label: 'Precio: menor a mayor' },
  { value: 'price_desc',     label: 'Precio: mayor a menor' },
  { value: 'created_at_desc',label: 'Más recientes' },
  { value: 'created_at_asc', label: 'Más antiguos' },
]
</script>

<template>
  <div class="flex flex-wrap gap-3 mb-6 animate-fade-in-down">
    <!-- Search -->
    <div class="relative flex-1 min-w-[200px]">
      <svg class="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400 pointer-events-none" viewBox="0 0 20 20" fill="currentColor">
        <path fill-rule="evenodd" d="M9 3.5a5.5 5.5 0 100 11 5.5 5.5 0 000-11zM2 9a7 7 0 1112.452 4.391l3.328 3.329a.75.75 0 11-1.06 1.06l-3.329-3.328A7 7 0 012 9z" clip-rule="evenodd"/>
      </svg>
      <input
        :value="search"
        @input="$emit('update:search', $event.target.value)"
        type="search"
        placeholder="Buscar por SKU o nombre..."
        class="input pl-9"
      />
    </div>

    <!-- Status -->
    <div class="relative">
      <select
        :value="status"
        @change="$emit('update:status', $event.target.value || null)"
        class="input pr-9 appearance-none cursor-pointer min-w-[130px]"
      >
        <option v-for="o in statusOptions" :key="o.value" :value="o.value">{{ o.label }}</option>
      </select>
      <svg class="absolute right-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400 pointer-events-none" viewBox="0 0 16 16" fill="currentColor">
        <path d="M4.22 6.22a.75.75 0 011.06 0L8 8.94l2.72-2.72a.75.75 0 111.06 1.06l-3.25 3.25a.75.75 0 01-1.06 0L4.22 7.28a.75.75 0 010-1.06z"/>
      </svg>
    </div>

    <!-- Sort -->
    <div class="relative">
      <select
        :value="sort"
        @change="$emit('update:sort', $event.target.value)"
        class="input pr-9 appearance-none cursor-pointer min-w-[190px]"
      >
        <option v-for="o in sortOptions" :key="o.value" :value="o.value">{{ o.label }}</option>
      </select>
      <svg class="absolute right-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400 pointer-events-none" viewBox="0 0 16 16" fill="currentColor">
        <path d="M4.22 6.22a.75.75 0 011.06 0L8 8.94l2.72-2.72a.75.75 0 111.06 1.06l-3.25 3.25a.75.75 0 01-1.06 0L4.22 7.28a.75.75 0 010-1.06z"/>
      </svg>
    </div>
  </div>
</template>

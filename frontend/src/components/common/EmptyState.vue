<script setup>
defineProps({
  title:    { type: String, default: 'Sin resultados' },
  message:  { type: String, default: 'No hay datos para mostrar.' },
  icon:     { type: String, default: 'box' },
  actionLabel: { type: String, default: '' },
})
defineEmits(['action'])

const icons = {
  box: `<path stroke-linecap="round" stroke-linejoin="round" d="M20.25 7.5l-.625 10.632a2.25 2.25 0 01-2.247 2.118H6.622a2.25 2.25 0 01-2.247-2.118L3.75 7.5M10 11.25h4M3.375 7.5h17.25c.621 0 1.125-.504 1.125-1.125v-1.5c0-.621-.504-1.125-1.125-1.125H3.375c-.621 0-1.125.504-1.125 1.125v1.5c0 .621.504 1.125 1.125 1.125z" />`,
  search: `<path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 15.803 7.5 7.5 0 0015.803 15.803z" />`,
  cart: `<path stroke-linecap="round" stroke-linejoin="round" d="M2.25 3h1.386c.51 0 .955.343 1.087.835l.383 1.437M7.5 14.25a3 3 0 00-3 3h15.75m-12.75-3h11.218c1.121-2.3 2.1-4.684 2.924-7.138a60.114 60.114 0 00-16.536-1.84M7.5 14.25L5.106 5.272M6 20.25a.75.75 0 11-1.5 0 .75.75 0 011.5 0zm12.75 0a.75.75 0 11-1.5 0 .75.75 0 011.5 0z" />`,
}
</script>

<template>
  <div class="flex flex-col items-center justify-center py-20 text-center animate-fade-in">
    <div class="w-20 h-20 rounded-2xl gradient-brand-soft flex items-center justify-center mb-5">
      <svg class="w-10 h-10 text-brand-500" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor">
        <g v-html="icons[icon] || icons.box"></g>
      </svg>
    </div>
    <h3 class="text-lg font-semibold text-gray-800 mb-1">{{ title }}</h3>
    <p class="text-sm text-gray-500 max-w-xs text-balance">{{ message }}</p>
    <button
      v-if="actionLabel"
      class="btn-primary mt-6"
      @click="$emit('action')"
    >{{ actionLabel }}</button>
  </div>
</template>

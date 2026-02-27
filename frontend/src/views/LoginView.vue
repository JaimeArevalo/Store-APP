<script setup>
import { ref } from 'vue'
import { useForm } from 'vee-validate'
import * as yup from 'yup'
import { useAuthStore } from '../stores/auth.store.js'
import { useRouter } from 'vue-router'

const authStore = useAuthStore()
const router = useRouter()
const loginError = ref(null)
const showPassword = ref(false)
const isLoading = ref(false)

const schema = yup.object({
  username: yup.string().required('Usuario requerido').min(3, 'Mínimo 3 caracteres'),
  password: yup.string().required('Contraseña requerida').min(3, 'Mínimo 3 caracteres'),
})

const { defineField, handleSubmit, errors } = useForm({ validationSchema: schema })
const [username, usernameAttrs] = defineField('username')
const [password, passwordAttrs] = defineField('password')

const onSubmit = handleSubmit(async (values) => {
  loginError.value = null
  isLoading.value = true
  try {
    await authStore.login(values.username, values.password)
    router.push('/products')
  } catch (e) {
    loginError.value = e.response?.data?.errors?.[0]?.detail || 'Credenciales incorrectas'
  } finally {
    isLoading.value = false
  }
})
</script>

<template>
  <div class="min-h-screen flex">
    <!-- Left panel - branding -->
    <div class="hidden lg:flex lg:w-1/2 gradient-brand flex-col items-center justify-center p-12 text-white relative overflow-hidden">
      <!-- Decorative circles -->
      <div class="absolute -top-24 -left-24 w-96 h-96 rounded-full bg-white/5"></div>
      <div class="absolute -bottom-32 -right-32 w-[500px] h-[500px] rounded-full bg-white/5"></div>
      <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[600px] h-[600px] rounded-full bg-white/3"></div>

      <div class="relative text-center z-10">
        <!-- Logo -->
        <div class="inline-flex items-center justify-center w-20 h-20 rounded-3xl bg-white/15 backdrop-blur mb-8 shadow-lg">
          <svg class="w-10 h-10 text-white" viewBox="0 0 24 24" fill="currentColor">
            <path d="M2.25 2.25a.75.75 0 000 1.5h1.386c.17 0 .318.114.362.278l2.558 9.592a3.752 3.752 0 00-2.806 3.63c0 .414.336.75.75.75h15.75a.75.75 0 000-1.5H5.378A2.25 2.25 0 017.5 15h11.218a.75.75 0 00.674-.421 60.358 60.358 0 002.96-7.228.75.75 0 00-.525-.965A60.864 60.864 0 005.68 4.509l-.232-.867A1.875 1.875 0 003.636 2.25H2.25zM3.75 20.25a1.5 1.5 0 113 0 1.5 1.5 0 01-3 0zM16.5 20.25a1.5 1.5 0 113 0 1.5 1.5 0 01-3 0z"/>
          </svg>
        </div>
        <h1 class="text-4xl font-extrabold mb-3 tracking-tight">Store Admin</h1>
        <p class="text-white/70 text-lg leading-relaxed max-w-sm">
          Gestiona tu inventario, productos y compras desde un solo lugar.
        </p>

        <!-- Features list -->
        <ul class="mt-10 space-y-3 text-left max-w-xs mx-auto">
          <li v-for="f in ['Gestión de productos', 'Control de inventario', 'Compras seguras', 'Resiliencia integrada']"
              :key="f" class="flex items-center gap-3 text-white/80 text-sm">
            <span class="w-5 h-5 rounded-full bg-white/20 flex items-center justify-center shrink-0">
              <svg class="w-3 h-3 text-white" viewBox="0 0 12 12" fill="currentColor">
                <path d="M9.854 3.146a.5.5 0 010 .708L5.207 8.5 2.646 5.939a.5.5 0 01.708-.708l1.853 1.854 4.14-4.94a.5.5 0 01.707.001z"/>
              </svg>
            </span>
            {{ f }}
          </li>
        </ul>
      </div>
    </div>

    <!-- Right panel - form -->
    <div class="flex-1 flex items-center justify-center p-6 sm:p-12 bg-surface-50">
      <div class="w-full max-w-md animate-fade-in-up">
        <!-- Mobile logo -->
        <div class="lg:hidden flex items-center gap-3 mb-8">
          <div class="w-10 h-10 rounded-2xl gradient-brand flex items-center justify-center">
            <svg class="w-5 h-5 text-white" viewBox="0 0 24 24" fill="currentColor">
              <path d="M2.25 2.25a.75.75 0 000 1.5h1.386c.17 0 .318.114.362.278l2.558 9.592a3.752 3.752 0 00-2.806 3.63c0 .414.336.75.75.75h15.75a.75.75 0 000-1.5H5.378A2.25 2.25 0 017.5 15h11.218a.75.75 0 00.674-.421 60.358 60.358 0 002.96-7.228.75.75 0 00-.525-.965A60.864 60.864 0 005.68 4.509l-.232-.867A1.875 1.875 0 003.636 2.25H2.25zM3.75 20.25a1.5 1.5 0 113 0 1.5 1.5 0 01-3 0zM16.5 20.25a1.5 1.5 0 113 0 1.5 1.5 0 01-3 0z"/>
            </svg>
          </div>
          <span class="text-xl font-bold text-gray-900">Store Admin</span>
        </div>

        <div class="mb-8">
          <h2 class="text-3xl font-bold text-gray-900">Bienvenido</h2>
          <p class="text-gray-500 mt-1">Ingresa tus credenciales para continuar</p>
        </div>

        <div class="card p-8 shadow-card-hover">
          <form @submit.prevent="onSubmit" class="space-y-5" novalidate>
            <!-- Username -->
            <div>
              <label class="label">Usuario</label>
              <div class="relative">
                <svg class="absolute left-3.5 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" viewBox="0 0 20 20" fill="currentColor">
                  <path d="M10 8a3 3 0 100-6 3 3 0 000 6zM3.465 14.493a1.23 1.23 0 00.41 1.412A9.957 9.957 0 0010 18c2.31 0 4.438-.784 6.131-2.1.43-.333.604-.903.408-1.41a7.002 7.002 0 00-13.074.003z"/>
                </svg>
                <input
                  v-model="username"
                  v-bind="usernameAttrs"
                  type="text"
                  placeholder="admin"
                  autocomplete="username"
                  :class="['input pl-10', errors.username ? 'input-error' : '']"
                />
              </div>
              <p v-if="errors.username" class="field-error">{{ errors.username }}</p>
            </div>

            <!-- Password -->
            <div>
              <label class="label">Contraseña</label>
              <div class="relative">
                <svg class="absolute left-3.5 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" viewBox="0 0 20 20" fill="currentColor">
                  <path fill-rule="evenodd" d="M10 1a4.5 4.5 0 00-4.5 4.5V9H5a2 2 0 00-2 2v6a2 2 0 002 2h10a2 2 0 002-2v-6a2 2 0 00-2-2h-.5V5.5A4.5 4.5 0 0010 1zm3 8V5.5a3 3 0 10-6 0V9h6z" clip-rule="evenodd"/>
                </svg>
                <input
                  v-model="password"
                  v-bind="passwordAttrs"
                  :type="showPassword ? 'text' : 'password'"
                  placeholder="••••••••"
                  autocomplete="current-password"
                  :class="['input pl-10 pr-10', errors.password ? 'input-error' : '']"
                />
                <button
                  type="button"
                  class="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600 transition-colors"
                  @click="showPassword = !showPassword"
                  tabindex="-1"
                >
                  <svg v-if="!showPassword" class="w-4 h-4" viewBox="0 0 20 20" fill="currentColor">
                    <path d="M10 12.5a2.5 2.5 0 100-5 2.5 2.5 0 000 5z"/>
                    <path fill-rule="evenodd" d="M.664 10.59a1.651 1.651 0 010-1.186A10.004 10.004 0 0110 3c4.257 0 7.893 2.66 9.336 6.41.147.381.146.804 0 1.186A10.004 10.004 0 0110 17c-4.257 0-7.893-2.66-9.336-6.41zM14 10a4 4 0 11-8 0 4 4 0 018 0z" clip-rule="evenodd"/>
                  </svg>
                  <svg v-else class="w-4 h-4" viewBox="0 0 20 20" fill="currentColor">
                    <path fill-rule="evenodd" d="M3.28 2.22a.75.75 0 00-1.06 1.06l14.5 14.5a.75.75 0 101.06-1.06l-1.745-1.745a10.029 10.029 0 003.3-4.38 1.651 1.651 0 000-1.185A10.004 10.004 0 009.999 3a9.956 9.956 0 00-4.744 1.194L3.28 2.22zM7.752 6.69l1.092 1.092a2.5 2.5 0 013.374 3.373l1.091 1.092a4 4 0 00-5.557-5.557z" clip-rule="evenodd"/>
                    <path d="M10.748 13.93l2.523 2.523a9.987 9.987 0 01-3.27.547c-4.258 0-7.894-2.66-9.337-6.41a1.651 1.651 0 010-1.186A10.007 10.007 0 012.839 6.02L6.07 9.252a4 4 0 004.678 4.678z"/>
                  </svg>
                </button>
              </div>
              <p v-if="errors.password" class="field-error">{{ errors.password }}</p>
            </div>

            <!-- API error -->
            <div v-if="loginError" class="rounded-xl border border-danger-200 bg-danger-50 p-3 flex items-center gap-2.5 animate-fade-in">
              <svg class="w-4 h-4 text-danger-500 shrink-0" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-8-5a.75.75 0 01.75.75v4.5a.75.75 0 01-1.5 0v-4.5A.75.75 0 0110 5zm0 10a1 1 0 100-2 1 1 0 000 2z" clip-rule="evenodd"/>
              </svg>
              <p class="text-sm text-danger-700 font-medium">{{ loginError }}</p>
            </div>

            <button
              type="submit"
              class="btn-primary btn-lg w-full"
              :disabled="isLoading"
            >
              <svg v-if="isLoading" class="animate-spin w-5 h-5" viewBox="0 0 24 24" fill="none">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v4a4 4 0 00-4 4H4z"/>
              </svg>
              {{ isLoading ? 'Ingresando...' : 'Ingresar' }}
            </button>
          </form>

          <!-- Demo credentials hint -->
          <p class="text-center text-xs text-gray-400 mt-5">
            Demo: <kbd class="bg-gray-100 px-1.5 py-0.5 rounded text-gray-600 font-mono">admin</kbd> /
            <kbd class="bg-gray-100 px-1.5 py-0.5 rounded text-gray-600 font-mono">admin123</kbd>
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

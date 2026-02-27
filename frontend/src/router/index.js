import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth.store.js'
import LoginView         from '../views/LoginView.vue'
import ProductsListView  from '../views/ProductsListView.vue'
import ProductDetailView from '../views/ProductDetailView.vue'
import PurchaseView      from '../views/PurchaseView.vue'
import CartView          from '../views/CartView.vue'

const routes = [
  { path: '/',  redirect: '/products' },
  { path: '/login',                    name: 'login',          component: LoginView,        meta: { public: true } },
  { path: '/products',                 name: 'products',       component: ProductsListView, meta: { requiresAuth: true } },
  { path: '/products/:id',             name: 'product-detail', component: ProductDetailView, meta: { requiresAuth: true } },
  { path: '/products/:id/purchase',    name: 'purchase',       component: PurchaseView,     meta: { requiresAuth: true } },
  { path: '/cart',                     name: 'cart',           component: CartView,         meta: { requiresAuth: true } },
  { path: '/:pathMatch(.*)*',          redirect: '/products' },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    return { top: 0, behavior: 'smooth' }
  },
})

router.beforeEach((to, from, next) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else if (to.path === '/login' && auth.isAuthenticated) {
    next('/products')
  } else {
    next()
  }
})

export default router

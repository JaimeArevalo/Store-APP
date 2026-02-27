# Frontend — Store App

SPA (Single Page Application) construida con Vue 3 + Vite. Interfaz de usuario para gestión de productos e inventario.

## Stack

| Tecnología | Versión | Uso |
|---|---|---|
| Vue 3 | 3.5 | Framework reactivo (Composition API) |
| Vite | 5.x | Build tool y dev server |
| Pinia | 2.x | State management (stores) |
| Vue Router | 4.x | Navegación SPA |
| Tailwind CSS | 3.4 | Estilos utilitarios |
| Vee-Validate + Yup | 4.x | Validación de formularios |
| Axios | 1.x | Cliente HTTP con interceptors |

## Requisitos

- Node.js 18+
- Los servicios backend corriendo (o configurar `VITE_API_*` apuntando a un entorno remoto)

## Instalación y desarrollo

```bash
npm install
npm run dev          # Dev server en http://localhost:5173
npm run build        # Build de producción → dist/
npm run preview      # Preview del build de producción
```

## Variables de entorno

Crea un archivo `.env.local` (no se sube al repositorio):

```env
VITE_API_PRODUCTS_URL=http://localhost:8081
VITE_API_INVENTORY_URL=http://localhost:8082
```

Ver `.env.example` para referencia.

## Pruebas

```bash
npm run test:unit    # Tests unitarios con Vitest
npm run test:e2e     # Tests E2E con Playwright (requiere servicios corriendo)
```

## Estructura

```
src/
├── components/
│   ├── common/          # Toast, Modal, ConfirmModal, Skeleton, Pagination...
│   ├── products/        # ProductCard, ProductForm, ProductFilters
│   └── inventory/       # InventoryBadge, PurchaseForm
├── views/
│   ├── LoginView.vue
│   ├── ProductsListView.vue
│   ├── ProductDetailView.vue
│   ├── PurchaseView.vue
│   └── CartView.vue     # Historial de compras
├── stores/
│   ├── auth.store.js    # JWT, login, logout, isAdmin
│   ├── products.store.js # CRUD + cache con TTL 5min
│   ├── inventory.store.js # Stock, ejecución de compras
│   ├── cart.store.js    # Historial de compras (localStorage)
│   └── ui.store.js      # Toast notifications
├── services/
│   ├── api.service.js   # Axios instances con interceptors JWT
│   ├── products.service.js
│   └── inventory.service.js
├── router/
│   └── index.js         # Rutas + auth guard
└── style.css            # Design system (Tailwind + custom classes)
```

## Rutas

| Ruta | Vista | Auth |
|---|---|---|
| `/login` | LoginView | Pública |
| `/products` | ProductsListView | Requiere login |
| `/products/:id` | ProductDetailView | Requiere login |
| `/products/:id/purchase` | PurchaseView | Requiere login |
| `/cart` | CartView | Requiere login |

## Funcionalidades por rol

| Funcionalidad | USER | ADMIN |
|---|---|---|
| Ver catálogo de productos | ✅ | ✅ |
| Ver detalle de producto | ✅ | ✅ |
| Ejecutar compras | ✅ | ✅ |
| Ver historial de compras | ✅ | ✅ |
| Crear productos | ❌ | ✅ |
| Editar productos | ❌ | ✅ |
| Eliminar productos | ❌ | ✅ |
| Ajustar stock | ❌ | ✅ |

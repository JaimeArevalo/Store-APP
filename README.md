# Store App — Gestión de Tienda

Aplicación full-stack de gestión de tienda implementada con arquitectura de microservicios.
Construida con Java Spring Boot 3.2.5 (backend) y Vue 3 (frontend).

## Quick Start

```bash
git clone <repo>
cd store-app
docker compose up -d
```

| Servicio | URL |
|---|---|
| Frontend | http://localhost:3000 |
| Products API | http://localhost:8081/swagger-ui.html |
| Inventory API | http://localhost:8082/swagger-ui.html |
| Health (products) | http://localhost:8081/actuator/health |
| Health (inventory) | http://localhost:8082/actuator/health |

**Credenciales de prueba:**
- `admin` / `admin123` → rol ADMIN (CRUD completo)
- `user` / `user123` → rol USER (solo lectura + compras)

## Estructura del proyecto

```
store-app/
├── docker-compose.yml
├── products-service/     # Microservicio productos — puerto 8081
├── inventory-service/    # Microservicio inventario — puerto 8082
├── frontend/             # SPA Vue 3 — puerto 3000
├── docs/                 # Documentación técnica
└── postman/              # Colección Postman completa
```

## Arquitectura

```
Usuario → Frontend (Vue 3 SPA)
              ├── REST + JWT → Products Service (8081)
              └── REST + JWT → Inventory Service (8082)
                                    └── REST + API Key → Products Service (validación)
Products Service ──┐
Inventory Service ─┴── PostgreSQL 15 (schemas: products, inventory)
```

- **Products Service**: CRUD de productos con autenticación JWT, paginación, filtros y búsqueda.
- **Inventory Service**: Gestión de stock y compras con locking optimista, idempotencia y Resilience4j.
- **PostgreSQL**: Instancia única con schemas separados (`products` e `inventory`).
- **Frontend**: Vue 3 SPA con Pinia, Vue Router, Tailwind CSS. Historial de compras en localStorage.

## Variables de entorno

| Variable | Descripción | Default |
|---|---|---|
| `JWT_SECRET` | Secreto compartido para firma JWT (ambos servicios) | `my-super-secret-key-for-dev-only-change-in-prod` |
| `INTERNAL_API_KEY` | API Key para comunicación inter-servicio | `internal-secret-key-change-in-prod` |
| `PRODUCTS_SERVICE_URL` | URL del products-service (usado por inventory) | `http://localhost:8081` |
| `INVENTORY_SERVICE_URL` | URL del inventory-service (usado por products) | `http://localhost:8082` |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos en CORS (separados por coma) | `http://localhost:3000` |
| `VITE_API_PRODUCTS_URL` | URL del products-service (frontend) | `http://localhost:8081` |
| `VITE_API_INVENTORY_URL` | URL del inventory-service (frontend) | `http://localhost:8082` |

> **Importante**: `JWT_SECRET` debe ser idéntico en ambos servicios. Products emite el token, Inventory lo valida.

## Ejecutar pruebas

### Products Service

```bash
cd products-service
mvn test
mvn test jacoco:report   # Reporte de cobertura: target/site/jacoco/index.html
```

### Inventory Service

```bash
cd inventory-service
mvn test
```

> Los tests de integración usan Testcontainers (requiere Docker corriendo).

### Frontend

```bash
cd frontend
npm install
npm run test:unit        # Tests unitarios con Vitest
npm run test:e2e         # Tests E2E con Playwright (requiere servicios corriendo)
```

## Colección Postman

Importa `postman/store-api.collection.json`. La colección incluye:
- Variables automáticas (`{{token}}`, `{{productId}}`, `{{purchaseId}}`)
- Tests de aserción en cada request
- Carpetas: Auth, Products, Inventory, Purchases, Health & Monitoring, Security

**Flujo básico**: Login Admin → Create Product → Update Stock → Execute Purchase → Get Inventory

## Ejemplos cURL

```bash
# Login
TOKEN=$(curl -s -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | jq -r .token)

# Listar productos
curl http://localhost:8081/api/v1/products?page=0&size=10 \
  -H "Authorization: Bearer $TOKEN"

# Crear producto
curl -X POST http://localhost:8081/api/v1/products \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"sku":"SKU-001","name":"Producto A","price":99990,"status":"ACTIVE"}'

# Asignar stock
curl -X PUT http://localhost:8082/api/v1/inventory/<productId> \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"available":100}'

# Ejecutar compra (con idempotencia)
curl -X POST http://localhost:8082/api/v1/purchases \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: $(uuidgen)" \
  -d '{"data":{"type":"purchases","attributes":{"productId":"<uuid>","quantity":3}}}'

# Health check
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```

## Documentación técnica

- [Diagrama de arquitectura](docs/architecture-diagram.md)
- [Decisiones técnicas](docs/technical-decisions.md)

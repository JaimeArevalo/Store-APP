# Arquitectura — Store App

## C4 Level 1 — System Context

```mermaid
graph TB
  User[Usuario / Navegador]
  User -->|HTTPS + JWT| Frontend[Vue 3 SPA :3000]
  Frontend -->|REST + JWT| PS[Products Service :8081]
  Frontend -->|REST + JWT| IS[Inventory Service :8082]
  IS -->|REST + X-API-Key| PS
  PS -->|SQL - schema products| DB[(PostgreSQL 15)]
  IS -->|SQL - schema inventory| DB
```

## C4 Level 2 — Containers

```mermaid
graph TB
  subgraph Frontend["Frontend — Vue 3 SPA (puerto 3000)"]
    Router[Vue Router]
    AuthStore[auth.store — JWT + roles]
    ProductsStore[products.store — CRUD + cache 5min]
    InventoryStore[inventory.store — stock + compras]
    CartStore[cart.store — historial localStorage]
    UIStore[ui.store — toasts]
    AxiosProducts[Axios → products-service]
    AxiosInventory[Axios → inventory-service]
  end

  subgraph ProductsService["Products Service — Spring Boot (puerto 8081)"]
    AuthCtrl[AuthController — /api/v1/auth]
    ProdCtrl[ProductController — /api/v1/products]
    ProdSvc[ProductService]
    ProdRepo[ProductRepository]
    JwtFilter[JwtAuthFilter]
    RateLimit[RateLimitFilter]
  end

  subgraph InventoryService["Inventory Service — Spring Boot (puerto 8082)"]
    InvCtrl[InventoryController — /api/v1/inventory + purchases]
    InvSvc[InventoryService — optimistic lock + retry]
    InvRepo[InventoryRepository]
    PurchaseRepo[PurchaseRepository — idempotencia]
    ProductsClient[ProductsClient — Resilience4j CB+Retry+TL]
    JwtFilterInv[JwtAuthFilter]
  end

  subgraph DB["PostgreSQL 15"]
    SchemaProducts[schema: products]
    SchemaInventory[schema: inventory]
  end

  Frontend -->|JWT| ProductsService
  Frontend -->|JWT| InventoryService
  ProductsClient -->|X-API-Key| ProdCtrl
  ProdRepo --> SchemaProducts
  InvRepo --> SchemaInventory
  PurchaseRepo --> SchemaInventory
```

## Flujo de autenticación

```mermaid
sequenceDiagram
  participant C as Cliente (Frontend)
  participant PS as Products Service
  participant IS as Inventory Service

  C->>PS: POST /api/v1/auth/login {username, password}
  PS-->>C: { token, expiresIn }

  C->>PS: GET /api/v1/products (Authorization: Bearer token)
  PS->>PS: JwtAuthFilter valida firma con JWT_SECRET
  PS-->>C: 200 { data: [...] }

  C->>IS: POST /api/v1/purchases (Authorization: Bearer token)
  IS->>IS: JwtAuthFilter valida firma con JWT_SECRET
  IS->>PS: GET /internal/products/{id} (X-API-Key: INTERNAL_API_KEY)
  PS-->>IS: 200 { producto existe }
  IS-->>C: 201 { compra creada }
```

## Flujo de compra con idempotencia y locking optimista

```mermaid
sequenceDiagram
  participant C as Cliente
  participant IS as Inventory Service
  participant DB as PostgreSQL

  C->>IS: POST /api/v1/purchases (Idempotency-Key: uuid-123)
  IS->>DB: SELECT * FROM purchases WHERE idempotency_key = 'uuid-123'
  DB-->>IS: null (no existe)

  IS->>DB: SELECT * FROM inventory WHERE product_id = ? FOR UPDATE (optimistic)
  DB-->>IS: { available: 100, version: 5 }

  IS->>IS: Verifica available >= quantity
  IS->>DB: UPDATE inventory SET available=97, version=6 WHERE id=? AND version=5
  DB-->>IS: 1 row updated (OK)

  IS->>DB: INSERT INTO purchases (idempotency_key, response_snapshot, ...)
  DB-->>IS: OK

  IS-->>C: 201 { status: SUCCESS }

  Note over C,IS: Segunda llamada con mismo Idempotency-Key
  C->>IS: POST /api/v1/purchases (Idempotency-Key: uuid-123)
  IS->>DB: SELECT * FROM purchases WHERE idempotency_key = 'uuid-123'
  DB-->>IS: { response_snapshot: "..." }
  IS-->>C: 200 { status: SUCCESS } (resultado cacheado, stock NO modificado)
```

## Resilience4j — Circuit Breaker

```mermaid
stateDiagram-v2
  [*] --> CLOSED
  CLOSED --> OPEN: >50% fallos en últimas 10 llamadas
  OPEN --> HALF_OPEN: Espera 10 segundos
  HALF_OPEN --> CLOSED: 3 llamadas de prueba exitosas
  HALF_OPEN --> OPEN: Alguna llamada de prueba falla
  OPEN --> [*]: Retorna 503 inmediatamente sin llamar al servicio
```

## Modelo de datos

```mermaid
erDiagram
  PRODUCTS_SCHEMA {
    uuid id PK
    varchar sku UK
    varchar name
    decimal price
    varchar status
    timestamp created_at
  }

  INVENTORY_SCHEMA {
    uuid id PK
    uuid product_id UK
    int available
    int reserved
    int version
  }

  PURCHASES_SCHEMA {
    uuid id PK
    varchar idempotency_key UK
    uuid product_id
    int quantity
    varchar status
    timestamp created_at
    text response_snapshot
  }

  PRODUCTS_SCHEMA ||--|| INVENTORY_SCHEMA : "product_id"
  PRODUCTS_SCHEMA ||--o{ PURCHASES_SCHEMA : "product_id"
```

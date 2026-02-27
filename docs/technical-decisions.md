# Decisiones Técnicas

## 1. Base de datos: PostgreSQL con schemas separados

- **ACID compliance** crítico para operaciones de inventario (stock nunca puede quedar en estado inconsistente)
- Soporte nativo de tipos UUID como PK
- Locking optimista con `@Version` integrado en JPA
- Flyway para migraciones versionadas y reproducibles
- **Schema separation**: schemas `products` e `inventory` en la misma instancia PostgreSQL.
  Simplifica el entorno de desarrollo (un solo contenedor) manteniendo el aislamiento lógico de datos.
  En producción se usarían instancias separadas por microservicio.

## 2. Autenticación: JWT stateless

- Solo `products-service` emite tokens (endpoint `/api/v1/auth/login`)
- Ambos servicios validan el token localmente usando el mismo `JWT_SECRET` compartido
- No hay llamadas de red para validar autenticación → baja latencia, sin SPOF
- Claims del token: `sub` (username) + `roles` (lista de roles)
- Expiración configurable (default 3600s). Sin refresh token (suficiente para prueba técnica)

## 3. Comunicación inter-servicio: API Key

- El `inventory-service` llama al `products-service` para validar que el producto exista antes de procesar una compra
- Usa header `X-API-Key` con un secreto compartido (`INTERNAL_API_KEY`)
- Se valida con un filtro dedicado (`ApiKeyFilter`) en una cadena de seguridad separada (`/internal/**`)
- Distinto del JWT de usuario: el JWT identifica al usuario final, el API Key identifica al servicio caller

## 4. Concurrencia: Locking Optimista

- La entidad `Inventory` tiene campo `@Version` (JPA optimistic locking)
- Al actualizar stock, JPA genera: `UPDATE inventory SET available=?, version=? WHERE id=? AND version=?`
- Si dos transacciones concurrentes leen el mismo `version=5`, solo la primera en escribir lo incrementa a `version=6`
- La segunda recibe `OptimisticLockException` y el servicio reintenta hasta 3 veces con `@Transactional(propagation=REQUIRES_NEW)`
- **Por qué optimista y no pesimista**: menor contención en escenarios normales (pocas colisiones simultáneas), mejor throughput, sin riesgo de deadlocks

## 5. Idempotencia en compras

- Cada `POST /purchases` requiere el header `Idempotency-Key` (UUID generado por el cliente)
- El resultado de la primera ejecución se serializa en JSON y se guarda en la columna `response_snapshot` de la tabla `purchases`
- Requests subsecuentes con el mismo key retornan el snapshot guardado sin reprocesar ni descontar stock
- **Por qué**: los clientes pueden reenviar requests ante timeouts o errores de red. Sin idempotencia, se produciría un doble cobro o doble descuento de stock
- El `idempotency_key` tiene constraint `UNIQUE` en la DB para garantizar consistencia incluso ante requests paralelos con el mismo key

## 6. Resiliencia: Resilience4j

El `inventory-service` depende del `products-service` para validar productos. Se protege con tres patrones:

- **Circuit Breaker**: si más del 50% de las últimas 10 llamadas fallan, el circuito pasa a OPEN y rechaza nuevas llamadas retornando 503 inmediatamente. Después de 10s pasa a HALF_OPEN y prueba 3 llamadas.
- **Retry**: en fallos transitorios (IOException, 5xx), reintenta hasta 3 veces con backoff exponencial (1s, 2s, 4s)
- **TimeLimiter**: si la llamada tarda más de 5s, se cancela y lanza TimeoutException

Esto evita que un fallo del `products-service` bloquee indefinidamente los threads del `inventory-service` (cascading failure).

## 7. Formato de respuesta: JSON:API

- Todas las respuestas siguen el estándar [JSON:API](https://jsonapi.org/)
- Estructura exitosa: `{ "data": { "type", "id", "attributes" } }`
- Lista paginada: `{ "data": [...], "meta": { page, size, total }, "links": { self, next, prev } }`
- Errores: `{ "errors": [{ "status", "code", "title", "detail" }] }`
- **Por qué**: estandariza el contrato entre backend y frontend. El frontend siempre sabe dónde están los datos (`data.attributes`) y los errores (`errors[0].detail`). Facilita clientes genéricos.

## 8. Cache en frontend: Pinia + TTL

- Los stores de Pinia implementan una cache en memoria con TTL de 5 minutos
- `products.store.js` guarda cada producto en un mapa `cache[key] = { data, timestamp }`
- Al navegar de vuelta al catálogo, no se re-fetcha si el cache es fresco
- Al crear/editar/eliminar un producto, se invalida la entrada correspondiente
- **Por qué no un cache distribuido**: la aplicación es una SPA single-user. Un cache en memoria es suficiente y evita complejidad innecesaria.

## 9. Historial de compras: localStorage

- El store `cart.store.js` persiste el historial de compras del usuario en `localStorage`
- Al ejecutar una compra exitosa, se agrega la entrada con: purchaseId, productId, nombre, precio unitario, cantidad, total y fecha
- `CartView.vue` renderiza este historial como un resumen tipo factura
- **Por qué localStorage y no el backend**: el historial es local al usuario en ese navegador. No requiere una nueva API ni base de datos. Sobrevive recargas de página. Para producción se movería a un endpoint de historial en el backend.

## 10. CORS configurable por entorno

- La configuración CORS se lee desde la variable de entorno `CORS_ALLOWED_ORIGINS` (default: `http://localhost:3000`)
- Soporta múltiples orígenes separados por coma: `https://app.vercel.app,http://localhost:3000`
- **Por qué**: permite deployar el frontend en Vercel (o cualquier CDN) apuntando a backends en Railway/Render sin modificar el código fuente

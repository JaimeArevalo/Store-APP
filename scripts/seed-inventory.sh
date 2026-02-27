#!/bin/bash
# Añade stock a todos los productos
TOKEN=$(curl -s -X POST http://localhost:8081/api/v1/auth/login -H "Content-Type: application/json" -d '{"username":"admin","password":"admin123"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
if [ -z "$TOKEN" ]; then echo "Login failed"; exit 1; fi

# Obtener productos (hasta 100)
PRODUCTS=$(curl -s "http://localhost:8081/api/v1/products?size=100" -H "Authorization: Bearer $TOKEN")
IDS=$(echo "$PRODUCTS" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)

count=0
for id in $IDS; do
  curl -s -X PUT "http://localhost:8082/api/v1/inventory/$id" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"available":50}' > /dev/null
  echo "Stock añadido: $id"
  count=$((count+1))
done
echo "Listo: $count productos con stock"

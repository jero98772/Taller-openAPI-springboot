# API Testing Guide with curl

Esta guía te muestra cómo probar todos los endpoints de la API REST usando curl.

## Configuración Base

La API corre en: `http://localhost:8080/api`

## 1. Obtener Todos los Productos

### Sin paginación (lista completa)
```bash
curl -X GET "http://localhost:8080/api/v1/products" \
  -H "Accept: application/json" \
  | jq .
```

### Con paginación
```bash
# Primera página, 5 elementos, ordenados por precio descendente
curl -X GET "http://localhost:8080/api/v1/products?page=0&size=5&sort=price,desc" \
  -H "Accept: application/json" \
  | jq .

# Segunda página, 3 elementos, ordenados por nombre ascendente
curl -X GET "http://localhost:8080/api/v1/products?page=1&size=3&sort=name,asc" \
  -H "Accept: application/json" \
  | jq .
```

## 2. Obtener Producto por ID

```bash
# Obtener producto con ID 1
curl -X GET "http://localhost:8080/api/v1/products/1" \
  -H "Accept: application/json" \
  | jq .

# Obtener producto inexistente (debería devolver 404)
curl -X GET "http://localhost:8080/api/v1/products/999" \
  -H "Accept: application/json" \
  -w "HTTP Status: %{http_code}\n" \
  | jq .
```

## 3. Crear Nuevo Producto

### Crear producto válido
```bash
curl -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "name": "Laptop Gaming",
    "description": "Laptop para gaming de alta gama con RTX 4080",
    "price": 2499.99,
    "stock": 15
  }' \
  | jq .
```

### Intentar crear producto con datos inválidos (para probar validaciones)
```bash
# Producto con precio negativo
curl -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -w "HTTP Status: %{http_code}\n" \
  -d '{
    "name": "",
    "description": "Producto con datos inválidos",
    "price": -100,
    "stock": -5
  }' \
  | jq .
```

### Crear producto duplicado (mismo nombre)
```bash
curl -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -w "HTTP Status: %{http_code}\n" \
  -d '{
    "name": "iPhone 15 Pro",
    "description": "Producto duplicado",
    "price": 999.99,
    "stock": 10
  }' \
  | jq .
```

## 4. Actualizar Producto

### Actualización válida
```bash
curl -X PUT "http://localhost:8080/api/v1/products/1" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "name": "iPhone 15 Pro Max",
    "description": "Versión actualizada con más almacenamiento",
    "price": 1399.99,
    "stock": 20
  }' \
  | jq .
```

### Actualizar producto inexistente
```bash
curl -X PUT "http://localhost:8080/api/v1/products/999" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -w "HTTP Status: %{http_code}\n" \
  -d '{
    "name": "Producto Inexistente",
    "description": "Este producto no existe",
    "price": 100.00,
    "stock": 5
  }' \
  | jq .
```

## 5. Eliminar Producto

### Eliminar producto existente
```bash
curl -X DELETE "http://localhost:8080/api/v1/products/10" \
  -H "Accept: application/json" \
  -w "HTTP Status: %{http_code}\n"
```

### Eliminar producto inexistente
```bash
curl -X DELETE "http://localhost:8080/api/v1/products/999" \
  -H "Accept: application/json" \
  -w "HTTP Status: %{http_code}\n" \
  | jq .
```

## 6. Búsquedas

### Buscar productos por nombre
```bash
# Buscar productos que contengan "phone"
curl -X GET "http://localhost:8080/api/v1/products/search?name=phone" \
  -H "Accept: application/json" \
  | jq .

# Buscar productos que contengan "laptop"
curl -X GET "http://localhost:8080/api/v1/products/search?name=laptop" \
  -H "Accept: application/json" \
  | jq .
```

### Buscar por rango de precios
```bash
# Productos entre $100 y $500
curl -X GET "http://localhost:8080/api/v1/products/price-range?min=100.00&max=500.00" \
  -H "Accept: application/json" \
  | jq .

# Productos entre $1000 y $2000
curl -X GET "http://localhost:8080/api/v1/products/price-range?min=1000.00&max=2000.00" \
  -H "Accept: application/json" \
  | jq .

# Rango inválido (min > max) - debería devolver error 400
curl -X GET "http://localhost:8080/api/v1/products/price-range?min=1000.00&max=500.00" \
  -H "Accept: application/json" \
  -w "HTTP Status: %{http_code}\n" \
  | jq .
```

### Obtener productos con stock bajo
```bash
curl -X GET "http://localhost:8080/api/v1/products/low-stock" \
  -H "Accept: application/json" \
  | jq .
```

## 7. Búsquedas Paginadas

### Buscar productos por nombre con paginación
```bash
curl -X GET "http://localhost:8080/api/v1/products/paginated/search?name=a&page=0&size=3&sort=price,desc" \
  -H "Accept: application/json" \
  | jq .
```

### Buscar por rango de precios con paginación
```bash
curl -X GET "http://localhost:8080/api/v1/products/paginated/price-range?min=100.00&max=2000.00&page=0&size=5&sort=name,asc" \
  -H "Accept: application/json" \
  | jq .
```

## 8. Verificar Existencia de Producto

```bash
# Verificar si existe un producto con nombre específico (HEAD request)
curl -I "http://localhost:8080/api/v1/products/exists?name=iPhone%2015%20Pro"

# Si existe, devuelve 200, si no existe devuelve 404
curl -I "http://localhost:8080/api/v1/products/exists?name=ProductoInexistente"
```

## 9. Acceder a Documentación

### Swagger UI
```bash
# Abrir en navegador o hacer curl para obtener HTML
curl "http://localhost:8080/api/swagger-ui.html"
```

### OpenAPI JSON
```bash
curl -X GET "http://localhost:8080/api/v3/api-docs" \
  -H "Accept: application/json" \
  | jq .
```

## 10. Scripts de Prueba Automatizados

### Script para crear varios productos de prueba
```bash
#!/bin/bash

echo "Creando productos de prueba..."

# Producto 1
curl -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "Auriculares Bluetooth", "description": "Auriculares inalámbricos premium", "price": 199.99, "stock": 25}' \
  -s | jq .

# Producto 2
curl -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "Mouse Gaming", "description": "Mouse para gaming con sensor óptico", "price": 79.99, "stock": 50}' \
  -s | jq .

# Producto 3
curl -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "Teclado Mecánico", "description": "Teclado mecánico con switches Cherry MX", "price": 149.99, "stock": 30}' \
  -s | jq .

echo "Productos creados exitosamente!"
```

### Script para probar todos los endpoints básicos
```bash
#!/bin/bash

BASE_URL="http://localhost:8080/api/v1/products"

echo "=== PROBANDO API REST ==="
echo

echo "1. Obteniendo todos los productos:"
curl -s "$BASE_URL" | jq '.[:2]' # Solo mostrar primeros 2
echo

echo "2. Obteniendo producto por ID (1):"
curl -s "$BASE_URL/1" | jq .
echo

echo "3. Buscando productos con 'phone':"
curl -s "$BASE_URL/search?name=phone" | jq .
echo

echo "4. Productos con stock bajo:"
curl -s "$BASE_URL/low-stock" | jq .
echo

echo "5. Productos paginados (página 0, tamaño 3):"
curl -s "$BASE_URL?page=0&size=3&sort=name,asc" | jq .
echo

echo "=== PRUEBAS COMPLETADAS ==="
```

## 11. Casos de Error para Validar Manejo de Excepciones

### JSON malformado
```bash
curl -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -w "HTTP Status: %{http_code}\n" \
  -d '{"name": "Producto", "price": 100.00, "stock":' \
  | jq .
```

### Tipo de dato incorrecto
```bash
curl -X GET "http://localhost:8080/api/v1/products/abc" \
  -H "Accept: application/json" \
  -w "HTTP Status: %{http_code}\n" \
  | jq .
```

### Parámetro faltante
```bash
curl -X GET "http://localhost:8080/api/v1/products/price-range?min=100.00" \
  -H "Accept: application/json" \
  -w "HTTP Status: %{http_code}\n" \
  | jq .
```

## Notas Importantes

1. **jq**: Usado para formatear JSON. Si no lo tienes: `sudo apt install jq`
2. **-w**: Muestra el código de estado HTTP
3. **-s**: Modo silencioso (no muestra progreso)
4. **-I**: Solo headers (para HEAD requests)
5. **-H**: Especifica headers HTTP

## Códigos de Estado Esperados

- **200 OK**: Operaciones exitosas (GET, PUT)
- **201 Created**: Recurso creado exitosamente (POST)
- **204 No Content**: Eliminación exitosa (DELETE)
- **400 Bad Request**: Datos inválidos o violaciones de validación
- **404 Not Found**: Recurso no encontrado
- **409 Conflict**: Conflicto (ej: producto duplicado)
- **500 Internal Server Error**: Error interno del servidor
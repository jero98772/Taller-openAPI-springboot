# 🧪 Curl Commands - Quick Reference

## Basic Commands (Most Used)

### 1. List All Products
```bash
curl -X GET "http://localhost:8080/api/v1/products"
```

### 2. Get Product by ID
```bash
curl -X GET "http://localhost:8080/api/v1/products/1"
```

### 3. Create New Product
```bash
curl -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "New Product",
    "description": "A new product for testing",
    "price": 99.99,
    "stock": 20
  }'
```

### 4. Update Product
```bash
curl -X PUT "http://localhost:8080/api/v1/products/1" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Product",
    "description": "Updated description",
    "price": 149.99,
    "stock": 15
  }'
```

### 5. Delete Product
```bash
curl -X DELETE "http://localhost:8080/api/v1/products/1"
```

## Search Commands

### 6. Search by Name
```bash
curl -X GET "http://localhost:8080/api/v1/products/search?name=phone"
```

### 7. Search by Price Range
```bash
curl -X GET "http://localhost:8080/api/v1/products/price-range?min=100&max=500"
```

### 8. Low Stock Products
```bash
curl -X GET "http://localhost:8080/api/v1/products/low-stock"
```

## Pagination Commands

### 9. Paginated List (3 items, page 0)
```bash
curl -X GET "http://localhost:8080/api/v1/products?page=0&size=3&sort=name,asc"
```

### 10. Paginated Search by Name
```bash
curl -X GET "http://localhost:8080/api/v1/products/paginated/search?name=a&page=0&size=5"
```

## Error Testing Commands

### 11. Test Validation Errors
```bash
curl -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "", "price": -100, "stock": -5}'
```

### 12. Test 404 Error
```bash
curl -X GET "http://localhost:8080/api/v1/products/999"
```

### 13. Test Duplicate Product
```bash
curl -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "iPhone 15 Pro", "price": 999.99, "stock": 10}'
```

## Utility Commands

### 14. Check Product Exists
```bash
curl -I "http://localhost:8080/api/v1/products/exists?name=iPhone%2015%20Pro"
```

### 15. Access OpenAPI Documentation
```bash
curl -X GET "http://localhost:8080/api/v3/api-docs"
```

## One-Liner Tests

### Complete CRUD Test
```bash
# Create
ID=$(curl -s -X POST "http://localhost:8080/api/v1/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "Test Product", "price": 50.00, "stock": 10}' | \
  grep -o '"id":[0-9]*' | cut -d':' -f2)

# Read
curl -s "http://localhost:8080/api/v1/products/$ID"

# Update
curl -s -X PUT "http://localhost:8080/api/v1/products/$ID" \
  -H "Content-Type: application/json" \
  -d '{"name": "Updated Test", "price": 75.00, "stock": 15}'

# Delete
curl -X DELETE "http://localhost:8080/api/v1/products/$ID"
```

### Batch Product Creation
```bash
for i in {1..3}; do
  curl -s -X POST "http://localhost:8080/api/v1/products" \
    -H "Content-Type: application/json" \
    -d "{\"name\": \"Batch Product $i\", \"price\": $(($i * 10)).99, \"stock\": $((20 + $i))}"
  echo
done
```

## Tips for Better Testing

### Use jq for JSON formatting:
```bash
curl -s "http://localhost:8080/api/v1/products/1" | jq .
```

### Show HTTP status:
```bash
curl -w "HTTP Status: %{http_code}\n" "http://localhost:8080/api/v1/products/999"
```

### Silent mode for scripts:
```bash
curl -s "http://localhost:8080/api/v1/products" > products.json
```

### Include headers in output:
```bash
curl -i "http://localhost:8080/api/v1/products/1"
```

## Quick Health Check

```bash
# Check if API is running
curl -f "http://localhost:8080/api/v1/products" > /dev/null 2>&1 && echo "✅ API is UP" || echo "❌ API is DOWN"
```

## Automated Testing Script

Save this as `test-all-endpoints.sh`:

```bash
#!/bin/bash
BASE="http://localhost:8080/api/v1/products"
echo "Testing all endpoints..."

echo "✅ GET all products:"
curl -s "$BASE" | jq '. | length' | xargs echo "Found products:"

echo "✅ GET by ID:"
curl -s "$BASE/1" | jq -r '.name' | xargs echo "Product name:"

echo "✅ POST new product:"
NEW_ID=$(curl -s -X POST "$BASE" -H "Content-Type: application/json" \
  -d '{"name":"Test API","price":99.99,"stock":5}' | jq -r '.id')
echo "Created product ID: $NEW_ID"

echo "✅ PUT update:"
curl -s -X PUT "$BASE/$NEW_ID" -H "Content-Type: application/json" \
  -d '{"name":"Updated Test","price":149.99,"stock":10}' | jq -r '.name'

echo "✅ DELETE:"
curl -s -X DELETE "$BASE/$NEW_ID" -w "Status: %{http_code}\n"

echo "✅ Search:"
curl -s "$BASE/search?name=phone" | jq '. | length' | xargs echo "Search results:"

echo "All tests completed! ✨"
```

Run with: `chmod +x test-all-endpoints.sh && ./test-all-endpoints.sh`
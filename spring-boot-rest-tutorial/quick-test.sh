#!/bin/bash

# Quick API Test Script
BASE_URL="http://localhost:8080/api/v1/products"

echo "🚀 Spring Boot REST API - Quick Test"
echo "=================================="
echo

# Check if jq is installed
if ! command -v jq &> /dev/null; then
    echo "⚠️  jq is not installed. Install it for better JSON formatting: sudo apt install jq"
    JQ_CMD="cat"
else
    JQ_CMD="jq ."
fi

# Test 1: Get all products
echo "1️⃣  Getting all products (first 2):"
curl -s "$BASE_URL" | $JQ_CMD | head -20
echo -e "\n"

# Test 2: Get product by ID
echo "2️⃣  Getting product by ID (1):"
curl -s "$BASE_URL/1" | $JQ_CMD
echo -e "\n"

# Test 3: Search products
echo "3️⃣  Searching products containing 'phone':"
curl -s "$BASE_URL/search?name=phone" | $JQ_CMD
echo -e "\n"

# Test 4: Pagination
echo "4️⃣  Testing pagination (3 items, sorted by price desc):"
curl -s "$BASE_URL?page=0&size=3&sort=price,desc" | $JQ_CMD
echo -e "\n"

# Test 5: Low stock products
echo "5️⃣  Getting low stock products:"
curl -s "$BASE_URL/low-stock" | $JQ_CMD
echo -e "\n"

# Test 6: Create new product
echo "6️⃣  Creating a new product:"
NEW_PRODUCT=$(curl -s -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{"name": "Quick Test Product", "description": "Product created by quick test script", "price": 99.99, "stock": 5}')

echo "$NEW_PRODUCT" | $JQ_CMD

# Extract ID from created product (if jq is available)
if command -v jq &> /dev/null; then
    PRODUCT_ID=$(echo "$NEW_PRODUCT" | jq -r '.id')
    echo -e "\n7️⃣  Updating created product (ID: $PRODUCT_ID):"
    curl -s -X PUT "$BASE_URL/$PRODUCT_ID" \
      -H "Content-Type: application/json" \
      -d '{"name": "Quick Test Product - Updated", "description": "Updated by quick test script", "price": 149.99, "stock": 10}' | $JQ_CMD
    
    echo -e "\n8️⃣  Deleting created product:"
    curl -s -X DELETE "$BASE_URL/$PRODUCT_ID" -w "HTTP Status: %{http_code}\n"
fi

echo -e "\n"
echo "✅ Quick test completed!"
echo "📖 For more detailed testing, see: API_TESTING_GUIDE.md"
echo "📊 Swagger UI available at: http://localhost:8080/api/swagger-ui.html"
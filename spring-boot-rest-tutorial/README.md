# Tutorial: Servicios REST con Spring Boot

## Descripción

Este tutorial te enseña a crear APIs REST profesionales con Spring Boot, siguiendo las mejores prácticas de la industria. A diferencia de tutoriales básicos, aquí implementamos:

- ✅ Arquitectura por capas (Controller → Service → Repository)
- ✅ DTOs para separación de responsabilidades
- ✅ Validaciones robustas con Bean Validation
- ✅ Manejo de errores centralizado
- ✅ Paginación y filtrado avanzado
- ✅ Documentación automática con OpenAPI/Swagger
- ✅ Testing completo (unitarios e integración)
- ✅ Mejores prácticas de Spring Boot

## Tecnologías Utilizadas

- **Java 17+**
- **Spring Boot 3.2.0**
- **Spring Web** (para APIs REST)
- **Spring Data JPA** (para persistencia)
- **Spring Validation** (para validaciones)
- **H2 Database** (base de datos en memoria para desarrollo)
- **SpringDoc OpenAPI** (documentación automática)
- **JUnit 5** y **TestContainers** (para testing)
- **Maven** (gestión de dependencias)

## Estructura del Proyecto

```
src/main/java/com/example/tutorial/
├── TutorialApplication.java          # Clase principal
├── controller/
│   └── ProductController.java        # Controlador REST
├── service/
│   ├── ProductService.java          # Interfaz del servicio
│   └── ProductServiceImpl.java      # Implementación del servicio
├── repository/
│   └── ProductRepository.java       # Repositorio JPA
├── entity/
│   └── Product.java                 # Entidad JPA
├── dto/
│   ├── ProductRequest.java          # DTO para peticiones
│   ├── ProductResponse.java         # DTO para respuestas
│   ├── ProductMapper.java           # Mapper entre entidad y DTOs
│   ├── PagedResponse.java           # DTO para respuestas paginadas
│   ├── PageMetadata.java            # Metadatos de paginación
│   ├── PagedResponseUtil.java       # Utilidades para paginación
│   └── ErrorResponse.java           # DTO para errores
├── exception/
│   ├── BaseException.java           # Excepción base
│   ├── ProductNotFoundException.java
│   ├── DuplicateProductException.java
│   ├── InvalidOperationException.java
│   └── GlobalExceptionHandler.java  # Manejador global de errores
└── config/
    └── DataInitializer.java         # Inicializador de datos de prueba
```

## Cómo Ejecutar

### Prerrequisitos

- Java 17 o superior
- Maven 3.8 o superior

### Pasos

1. **Clonar y navegar al proyecto:**
   ```bash
   cd spring-boot-rest-tutorial
   ```

2. **Compilar el proyecto:**
   ```bash
   mvn clean compile
   ```

3. **Ejecutar la aplicación:**
   ```bash
   mvn spring-boot:run
   ```

4. **Acceder a la API:**
   - API Base: http://localhost:8080/api
   - Swagger UI: http://localhost:8080/api/swagger-ui.html
   - H2 Console: http://localhost:8080/api/h2-console

## API Endpoints

### Productos

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/v1/products` | Obtener todos los productos (con paginación opcional) |
| GET | `/v1/products/{id}` | Obtener producto por ID |
| POST | `/v1/products` | Crear nuevo producto |
| PUT | `/v1/products/{id}` | Actualizar producto existente |
| DELETE | `/v1/products/{id}` | Eliminar producto |
| GET | `/v1/products/search?name=...` | Buscar productos por nombre |
| GET | `/v1/products/price-range?min=...&max=...` | Buscar por rango de precios |
| GET | `/v1/products/low-stock` | Obtener productos con stock bajo |
| HEAD | `/v1/products/exists?name=...` | Verificar existencia por nombre |

### Endpoints Paginados

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/v1/products?page=0&size=20&sort=name,asc` | Productos con paginación |
| GET | `/v1/products/paginated/search` | Búsqueda paginada por nombre |
| GET | `/v1/products/paginated/price-range` | Búsqueda paginada por precio |

### Parámetros de Paginación

- `page`: Número de página (base 0)
- `size`: Tamaño de página (máximo 100)
- `sort`: Ordenamiento, formato: `campo,dirección` (ej: `name,desc`)

## Ejemplos de Uso

### Crear un Producto

```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop Gaming",
    "description": "Laptop para gaming de alta gama",
    "price": 1299.99,
    "stock": 15
  }'
```

### Obtener Productos Paginados

```bash
curl "http://localhost:8080/api/v1/products?page=0&size=5&sort=price,desc"
```

### Buscar por Nombre

```bash
curl "http://localhost:8080/api/v1/products/search?name=laptop"
```

### Actualizar un Producto

```bash
curl -X PUT http://localhost:8080/api/v1/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop Gaming Pro",
    "description": "Laptop gaming actualizada",
    "price": 1399.99,
    "stock": 10
  }'
```

## Estructura de Respuestas

### Respuesta Exitosa (Producto)

```json
{
  "id": 1,
  "name": "iPhone 15 Pro",
  "description": "El último smartphone de Apple",
  "price": 1199.99,
  "stock": 25,
  "status": "IN_STOCK",
  "created_at": "2025-01-01 10:30:00",
  "updated_at": null
}
```

### Respuesta Paginada

```json
{
  "data": [
    {
      "id": 1,
      "name": "iPhone 15 Pro",
      "price": 1199.99,
      "stock": 25,
      "status": "IN_STOCK"
    }
  ],
  "pagination": {
    "page": 0,
    "size": 20,
    "total_elements": 50,
    "total_pages": 3,
    "first": true,
    "last": false,
    "has_previous": false,
    "has_next": true
  }
}
```

### Respuesta de Error

```json
{
  "timestamp": "2025-01-01 10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Los datos proporcionados no son válidos",
  "path": "/api/v1/products",
  "validation_errors": [
    {
      "field": "name",
      "rejected_value": "",
      "message": "El nombre es obligatorio"
    },
    {
      "field": "price",
      "rejected_value": -10,
      "message": "El precio debe ser mayor a 0"
    }
  ]
}
```

## Estados de Stock

La API calcula automáticamente el estado del stock:

- `IN_STOCK`: Stock >= 10
- `LOW_STOCK`: 1 <= Stock < 10  
- `OUT_OF_STOCK`: Stock = 0

## Validaciones

### ProductRequest (Crear/Actualizar)

- `name`: Obligatorio, 2-100 caracteres
- `description`: Opcional, máximo 500 caracteres
- `price`: Obligatorio, mayor a 0, máximo 999,999.99
- `stock`: Obligatorio, mayor o igual a 0, máximo 999,999

## Manejo de Errores

La API proporciona respuestas de error consistentes:

- **400 Bad Request**: Datos inválidos o violaciones de validación
- **404 Not Found**: Recurso no encontrado
- **409 Conflict**: Conflicto (ej: producto duplicado)
- **500 Internal Server Error**: Error interno del servidor

## Testing

### Ejecutar Tests

```bash
# Tests unitarios
mvn test

# Tests de integración
mvn test -Dtest="*IntegrationTest"

# Todos los tests con reporte de cobertura
mvn clean test jacoco:report
```

## Configuración

### application.yml

La configuración principal está en `src/main/resources/application.yml`:

- Puerto del servidor: 8080
- Context path: `/api`
- Base de datos H2 en memoria
- Logging configurado para desarrollo
- Swagger UI habilitado

### Perfiles

- `default`: Configuración para desarrollo (H2, logs DEBUG)
- `test`: Configuración para testing (base de datos en memoria)

## Mejores Prácticas Implementadas

1. **Arquitectura por Capas**: Separación clara de responsabilidades
2. **DTOs**: Separación entre modelo de dominio y API
3. **Validación**: Bean Validation en todos los puntos de entrada
4. **Manejo de Errores**: GlobalExceptionHandler centralizado
5. **Paginación**: Soporte completo para grandes datasets
6. **Logging**: Logging estructurado y configurable
7. **Documentación**: OpenAPI/Swagger automático
8. **Testing**: Cobertura completa con tests unitarios e integración

## Próximos Pasos

1. Implementar autenticación y autorización (Spring Security)
2. Agregar cache con Redis
3. Implementar métricas con Micrometer
4. Containerización con Docker
5. CI/CD pipeline
6. Monitoreo y observabilidad

## Recursos Adicionales

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Data JPA Reference](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Bean Validation Specification](https://beanvalidation.org/2.0/spec/)
- [OpenAPI 3 Specification](https://spec.openapis.org/oas/v3.0.3)

## Licencia

Este proyecto es material educativo y está disponible bajo licencia MIT.
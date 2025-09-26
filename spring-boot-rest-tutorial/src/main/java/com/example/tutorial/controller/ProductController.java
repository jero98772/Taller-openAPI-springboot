package com.example.tutorial.controller;

import com.example.tutorial.dto.*;
import com.example.tutorial.entity.Product;
import com.example.tutorial.exception.ProductNotFoundException;
import com.example.tutorial.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Controlador REST para operaciones con productos
 * 
 * Este controlador maneja todas las peticiones HTTP relacionadas con productos.
 * 
 * Anotaciones importantes:
 * - @RestController: Combina @Controller + @ResponseBody
 * - @RequestMapping: Define la ruta base para todos los endpoints
 * - @CrossOrigin: Permite CORS para peticiones desde el frontend
 */
@RestController
@RequestMapping("/v1/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;
    private final ProductMapper productMapper;
    private final PagedResponseUtil pagedResponseUtil;

    @Autowired
    public ProductController(ProductService productService, 
                           ProductMapper productMapper, 
                           PagedResponseUtil pagedResponseUtil) {
        this.productService = productService;
        this.productMapper = productMapper;
        this.pagedResponseUtil = pagedResponseUtil;
    }

    /**
     * GET /api/v1/products
     * Obtiene todos los productos con paginación opcional
     * 
     * Parámetros:
     * - page: número de página (por defecto 0)
     * - size: tamaño de página (por defecto 20, máximo 100)
     * - sort: campo y dirección de ordenamiento (ej: "name,asc" o "price,desc")
     * 
     * Si no se especifican parámetros de paginación, devuelve todos los productos
     */
    @GetMapping
    public ResponseEntity<?> getAllProducts(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "sort", required = false) String sort) {
        
        // Si no hay parámetros de paginación, usar el método original
        if (page == null && size == null) {
            logger.info("Petición para obtener todos los productos (sin paginación)");
            
            List<Product> products = productService.getAllProducts();
            
            if (products.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            
            List<ProductResponse> response = productMapper.toResponseList(products);
            return ResponseEntity.ok(response);
        }
        
        // Usar paginación
        logger.info("Petición para obtener productos paginados: página={}, tamaño={}, orden={}", page, size, sort);
        
        // Validar y establecer valores por defecto
        int pageNumber = (page != null) ? Math.max(0, page) : 0;
        int pageSize = (size != null) ? Math.min(Math.max(1, size), 100) : 20;
        
        // Configurar ordenamiento
        Pageable pageable = createPageable(pageNumber, pageSize, sort);
        
        // Obtener datos paginados
        Page<Product> productPage = productService.getAllProductsPaginated(pageable);
        
        // Convertir a DTO
        PagedResponse<ProductResponse> response = pagedResponseUtil.toPagedResponse(
            productPage, productMapper::toResponse);
        
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/products/{id}
     * Obtiene un producto por su ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        logger.info("Petición para obtener producto con ID: {}", id);
        
        Optional<Product> product = productService.getProductById(id);
        
        return product
                .map(p -> ResponseEntity.ok(productMapper.toResponse(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/v1/products
     * Crea un nuevo producto
     */
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        logger.info("Petición para crear nuevo producto: {}", request.getName());
        
        Product product = productMapper.toEntity(request);
        Product createdProduct = productService.createProduct(product);
        ProductResponse response = productMapper.toResponse(createdProduct);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * PUT /api/v1/products/{id}
     * Actualiza un producto existente
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        logger.info("Petición para actualizar producto con ID: {}", id);
        
        // Obtener el producto existente
        Optional<Product> existingProduct = productService.getProductById(id);
        if (existingProduct.isEmpty()) {
            throw new ProductNotFoundException(id);
        }
        
        // Actualizar el producto con los datos del request
        Product product = existingProduct.get();
        productMapper.updateEntity(product, request);
        Product updatedProduct = productService.updateProduct(id, product);
        ProductResponse response = productMapper.toResponse(updatedProduct);
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/v1/products/{id}
     * Elimina un producto
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        logger.info("Petición para eliminar producto con ID: {}", id);
        
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/v1/products/search?name=...
     * Busca productos por nombre
     */
    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> searchProducts(@RequestParam String name) {
        logger.info("Petición para buscar productos por nombre: {}", name);
        
        List<Product> products = productService.searchProductsByName(name);
        
        if (products.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        
        List<ProductResponse> response = productMapper.toResponseList(products);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/products/price-range?min=...&max=...
     * Busca productos por rango de precios
     */
    @GetMapping("/price-range")
    public ResponseEntity<List<ProductResponse>> searchProductsByPriceRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {
        
        logger.info("Petición para buscar productos en rango de precios: {} - {}", min, max);
        
        List<Product> products = productService.searchProductsByPriceRange(min, max);
        
        if (products.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        
        List<ProductResponse> response = productMapper.toResponseList(products);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/products/low-stock
     * Obtiene productos con stock bajo
     */
    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductResponse>> getLowStockProducts() {
        logger.info("Petición para obtener productos con stock bajo");
        
        List<Product> products = productService.getLowStockProducts();
        
        if (products.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        
        List<ProductResponse> response = productMapper.toResponseList(products);
        return ResponseEntity.ok(response);
    }

    /**
     * HEAD /api/v1/products/exists?name=...
     * Verifica si existe un producto con el nombre especificado
     */
    @RequestMapping(value = "/exists", method = RequestMethod.HEAD)
    public ResponseEntity<Void> checkProductExists(@RequestParam String name) {
        logger.info("Verificando existencia de producto: {}", name);
        
        boolean exists = productService.existsByName(name);
        
        return exists ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    /**
     * GET /api/v1/products/paginated/search?name=...&page=...&size=...&sort=...
     * Busca productos por nombre con paginación
     */
    @GetMapping("/paginated/search")
    public ResponseEntity<PagedResponse<ProductResponse>> searchProductsPaginated(
            @RequestParam String name,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size,
            @RequestParam(value = "sort", required = false) String sort) {
        
        logger.info("Petición para buscar productos paginados por nombre: {}, página={}, tamaño={}", name, page, size);
        
        // Validar parámetros
        int pageNumber = Math.max(0, page);
        int pageSize = Math.min(Math.max(1, size), 100);
        
        // Configurar paginación
        Pageable pageable = createPageable(pageNumber, pageSize, sort);
        
        // Buscar productos
        Page<Product> productPage = productService.searchProductsByNamePaginated(name, pageable);
        
        // Convertir a DTO
        PagedResponse<ProductResponse> response = pagedResponseUtil.toPagedResponse(
            productPage, productMapper::toResponse);
        
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/products/paginated/price-range?min=...&max=...&page=...&size=...&sort=...
     * Busca productos por rango de precios con paginación
     */
    @GetMapping("/paginated/price-range")
    public ResponseEntity<PagedResponse<ProductResponse>> searchProductsByPriceRangePaginated(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size,
            @RequestParam(value = "sort", required = false) String sort) {
        
        logger.info("Petición para buscar productos paginados en rango de precios: {}-{}, página={}, tamaño={}", 
                   min, max, page, size);
        
        // Validar parámetros
        int pageNumber = Math.max(0, page);
        int pageSize = Math.min(Math.max(1, size), 100);
        
        // Configurar paginación
        Pageable pageable = createPageable(pageNumber, pageSize, sort);
        
        // Buscar productos
        Page<Product> productPage = productService.searchProductsByPriceRangePaginated(min, max, pageable);
        
        // Convertir a DTO
        PagedResponse<ProductResponse> response = pagedResponseUtil.toPagedResponse(
            productPage, productMapper::toResponse);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Método helper para crear objetos Pageable con ordenamiento
     */
    private Pageable createPageable(int page, int size, String sort) {
        if (sort != null && !sort.isEmpty()) {
            // Parsear el string de ordenamiento (ej: "name,asc" o "price,desc")
            String[] sortParams = sort.split(",");
            String property = sortParams[0];
            Sort.Direction direction = (sortParams.length > 1 && "desc".equalsIgnoreCase(sortParams[1])) 
                ? Sort.Direction.DESC 
                : Sort.Direction.ASC;
            
            return PageRequest.of(page, size, Sort.by(direction, property));
        } else {
            // Ordenamiento por defecto por ID ascendente
            return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        }
    }
}

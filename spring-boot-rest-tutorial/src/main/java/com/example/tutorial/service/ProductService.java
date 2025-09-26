package com.example.tutorial.service;

import com.example.tutorial.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz del servicio de productos
 * 
 * Define las operaciones de negocio disponibles para los productos.
 * La separación entre interfaz e implementación permite:
 * - Mejor testabilidad (podemos crear mocks fácilmente)
 * - Flexibilidad para cambiar implementaciones
 * - Cumplir con el principio de inversión de dependencias
 */
public interface ProductService {

    /**
     * Obtiene todos los productos
     */
    List<Product> getAllProducts();

    /**
     * Obtiene un producto por su ID
     */
    Optional<Product> getProductById(Long id);

    /**
     * Crea un nuevo producto
     */
    Product createProduct(Product product);

    /**
     * Actualiza un producto existente
     */
    Product updateProduct(Long id, Product product);

    /**
     * Elimina un producto por su ID
     */
    void deleteProduct(Long id);

    /**
     * Busca productos por nombre (búsqueda parcial, insensible a mayúsculas)
     */
    List<Product> searchProductsByName(String name);

    /**
     * Busca productos por rango de precios
     */
    List<Product> searchProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Obtiene productos con stock bajo (menos de 10 unidades)
     */
    List<Product> getLowStockProducts();

    /**
     * Verifica si un producto existe por nombre
     */
    boolean existsByName(String name);

    /**
     * Obtiene productos con paginación
     */
    Page<Product> getAllProductsPaginated(Pageable pageable);

    /**
     * Busca productos por nombre con paginación
     */
    Page<Product> searchProductsByNamePaginated(String name, Pageable pageable);

    /**
     * Busca productos por rango de precios con paginación
     */
    Page<Product> searchProductsByPriceRangePaginated(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
}

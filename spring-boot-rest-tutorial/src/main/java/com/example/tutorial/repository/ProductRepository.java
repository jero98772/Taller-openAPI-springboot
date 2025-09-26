package com.example.tutorial.repository;

import com.example.tutorial.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository para la entidad Product
 * 
 * Extiende JpaRepository que proporciona métodos básicos CRUD:
 * - save()
 * - findById()
 * - findAll()
 * - deleteById()
 * - count()
 * - existsById()
 * 
 * También podemos definir métodos personalizados usando:
 * - Query methods (findByNombreDelCampo)
 * - @Query con JPQL o SQL nativo
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Query method: Spring genera automáticamente la implementación
    List<Product> findByNameContainingIgnoreCase(String name);
    
    // Versión paginada de búsqueda por nombre
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Query method: Buscar productos por rango de precios
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    // Versión paginada de búsqueda por rango de precios
    Page<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    // Query method: Buscar productos con stock mayor a un valor
    List<Product> findByStockGreaterThan(Integer stock);

    // Query method: Verificar si existe un producto con un nombre específico
    boolean existsByNameIgnoreCase(String name);

    // @Query con JPQL: Consulta personalizada
    @Query("SELECT p FROM Product p WHERE p.price > :price AND p.stock > 0")
    List<Product> findAvailableProductsAbovePrice(@Param("price") BigDecimal price);

    // @Query con SQL nativo: Para consultas más complejas
    @Query(value = "SELECT * FROM products WHERE stock < 10", nativeQuery = true)
    List<Product> findLowStockProducts();

    // Query method combinado: Buscar por nombre y stock disponible
    Optional<Product> findByNameIgnoreCaseAndStockGreaterThan(String name, Integer stock);
}
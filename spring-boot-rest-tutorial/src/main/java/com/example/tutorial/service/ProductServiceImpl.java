package com.example.tutorial.service;

import com.example.tutorial.entity.Product;
import com.example.tutorial.exception.DuplicateProductException;
import com.example.tutorial.exception.InvalidOperationException;
import com.example.tutorial.exception.ProductNotFoundException;
import com.example.tutorial.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio de productos
 * 
 * Esta clase contiene la lógica de negocio para las operaciones con productos.
 * 
 * Anotaciones importantes:
 * - @Service: Marca la clase como un componente de servicio de Spring
 * - @Transactional: Maneja las transacciones automáticamente
 */
@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository productRepository;

    /**
     * Constructor con inyección de dependencias
     * Spring inyectará automáticamente el ProductRepository
     */
    @Autowired
    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        logger.debug("Obteniendo todos los productos");
        return productRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> getProductById(Long id) {
        logger.debug("Buscando producto con ID: {}", id);
        return productRepository.findById(id);
    }

    @Override
    public Product createProduct(Product product) {
        logger.debug("Creando nuevo producto: {}", product.getName());
        
        // Validaciones de negocio
        if (productRepository.existsByNameIgnoreCase(product.getName())) {
            throw new DuplicateProductException(product.getName());
        }

        if (product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOperationException("El precio debe ser mayor a cero");
        }

        if (product.getStock() < 0) {
            throw new InvalidOperationException("El stock no puede ser negativo");
        }

        Product savedProduct = productRepository.save(product);
        logger.info("Producto creado exitosamente con ID: {}", savedProduct.getId());
        
        return savedProduct;
    }

    @Override
    public Product updateProduct(Long id, Product product) {
        logger.debug("Actualizando producto con ID: {}", id);
        
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        // Validar que no existe otro producto con el mismo nombre (excepto el actual)
        if (!existingProduct.getName().equalsIgnoreCase(product.getName()) &&
            productRepository.existsByNameIgnoreCase(product.getName())) {
            throw new DuplicateProductException(product.getName());
        }

        // Validaciones de negocio
        if (product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOperationException("El precio debe ser mayor a cero");
        }

        if (product.getStock() < 0) {
            throw new InvalidOperationException("El stock no puede ser negativo");
        }

        // Actualizar campos
        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setStock(product.getStock());

        Product updatedProduct = productRepository.save(existingProduct);
        logger.info("Producto actualizado exitosamente: {}", updatedProduct.getId());
        
        return updatedProduct;
    }

    @Override
    public void deleteProduct(Long id) {
        logger.debug("Eliminando producto con ID: {}", id);
        
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }

        productRepository.deleteById(id);
        logger.info("Producto eliminado exitosamente: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchProductsByName(String name) {
        logger.debug("Buscando productos por nombre: {}", name);
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        logger.debug("Buscando productos en rango de precios: {} - {}", minPrice, maxPrice);
        
        if (minPrice.compareTo(maxPrice) > 0) {
            throw new InvalidOperationException("El precio mínimo no puede ser mayor al precio máximo");
        }
        
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts() {
        logger.debug("Obteniendo productos con stock bajo");
        return productRepository.findLowStockProducts();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        logger.debug("Verificando existencia de producto por nombre: {}", name);
        return productRepository.existsByNameIgnoreCase(name);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> getAllProductsPaginated(Pageable pageable) {
        logger.debug("Obteniendo productos paginados: página {}, tamaño {}", 
                    pageable.getPageNumber(), pageable.getPageSize());
        return productRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchProductsByNamePaginated(String name, Pageable pageable) {
        logger.debug("Buscando productos por nombre paginado: {}, página {}, tamaño {}", 
                    name, pageable.getPageNumber(), pageable.getPageSize());
        return productRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchProductsByPriceRangePaginated(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        logger.debug("Buscando productos en rango de precios paginado: {} - {}, página {}, tamaño {}", 
                    minPrice, maxPrice, pageable.getPageNumber(), pageable.getPageSize());
        
        if (minPrice.compareTo(maxPrice) > 0) {
            throw new InvalidOperationException("El precio mínimo no puede ser mayor al precio máximo");
        }
        
        return productRepository.findByPriceBetween(minPrice, maxPrice, pageable);
    }
}

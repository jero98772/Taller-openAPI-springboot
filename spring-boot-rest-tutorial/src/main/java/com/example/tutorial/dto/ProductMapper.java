package com.example.tutorial.dto;

import com.example.tutorial.entity.Product;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para convertir entre entidades Product y DTOs
 * 
 * Esta clase centraliza la lógica de conversión y puede:
 * - Convertir entidades a DTOs de respuesta
 * - Convertir DTOs de petición a entidades
 * - Manejar listas de objetos
 * - Aplicar transformaciones específicas
 */
@Component
public class ProductMapper {

    /**
     * Convierte una entidad Product a ProductResponse DTO
     */
    public ProductResponse toResponse(Product product) {
        if (product == null) {
            return null;
        }

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    /**
     * Convierte un ProductRequest DTO a entidad Product
     */
    public Product toEntity(ProductRequest request) {
        if (request == null) {
            return null;
        }

        return new Product(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getStock()
        );
    }

    /**
     * Actualiza una entidad Product existente con datos de ProductRequest
     */
    public void updateEntity(Product product, ProductRequest request) {
        if (product == null || request == null) {
            return;
        }

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        // updatedAt se actualizará automáticamente con @PreUpdate
    }

    /**
     * Convierte una lista de entidades Product a lista de ProductResponse DTOs
     */
    public List<ProductResponse> toResponseList(List<Product> products) {
        if (products == null) {
            return null;
        }

        return products.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convierte una lista de ProductRequest DTOs a lista de entidades Product
     */
    public List<Product> toEntityList(List<ProductRequest> requests) {
        if (requests == null) {
            return null;
        }

        return requests.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}
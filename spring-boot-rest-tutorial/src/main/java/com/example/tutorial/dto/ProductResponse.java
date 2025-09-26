package com.example.tutorial.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para respuestas de productos
 * 
 * Los DTOs (Data Transfer Objects) nos permiten:
 * - Controlar qué datos se envían al cliente
 * - Formatear datos de salida
 * - Versionado de APIs sin afectar entidades
 * - Separar responsabilidades entre capas
 */
public class ProductResponse {

    private Long id;
    
    private String name;
    
    private String description;
    
    @JsonProperty("price")
    @JsonFormat(shape = JsonFormat.Shape.NUMBER_FLOAT)
    private BigDecimal price;
    
    @JsonProperty("stock")
    private Integer stock;
    
    @JsonProperty("created_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonProperty("updated_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    // Campo calculado que no existe en la entidad
    @JsonProperty("status")
    private String status;

    // Constructor vacío
    public ProductResponse() {
    }

    // Constructor completo
    public ProductResponse(Long id, String name, String description, BigDecimal price, 
                          Integer stock, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.status = calculateStatus(stock);
    }

    // Método para calcular estado basado en stock
    private String calculateStatus(Integer stock) {
        if (stock == null || stock <= 0) {
            return "OUT_OF_STOCK";
        } else if (stock < 10) {
            return "LOW_STOCK";
        } else {
            return "IN_STOCK";
        }
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
        this.status = calculateStatus(stock); // Recalcular status cuando cambie stock
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
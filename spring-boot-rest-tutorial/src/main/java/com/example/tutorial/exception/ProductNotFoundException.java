package com.example.tutorial.exception;

/**
 * Excepción lanzada cuando no se encuentra un producto
 */
public class ProductNotFoundException extends BaseException {

    public ProductNotFoundException(Long productId) {
        super("Producto no encontrado con ID: " + productId);
    }

    public ProductNotFoundException(String name) {
        super("Producto no encontrado con nombre: " + name);
    }
}
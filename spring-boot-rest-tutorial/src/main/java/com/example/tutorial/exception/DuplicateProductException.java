package com.example.tutorial.exception;

/**
 * Excepción lanzada cuando se intenta crear un producto que ya existe
 */
public class DuplicateProductException extends BaseException {

    public DuplicateProductException(String name) {
        super("Ya existe un producto con el nombre: " + name);
    }
}
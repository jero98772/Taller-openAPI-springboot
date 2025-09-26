package com.example.tutorial.exception;

/**
 * Excepción lanzada cuando se intenta realizar una operación inválida
 */
public class InvalidOperationException extends BaseException {

    public InvalidOperationException(String message) {
        super(message);
    }

    public InvalidOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
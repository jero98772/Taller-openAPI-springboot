package com.example.tutorial.dto;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

/**
 * Utilidad para convertir objetos Page de Spring a PagedResponse DTOs
 */
@Component
public class PagedResponseUtil {

    /**
     * Convierte un Page<T> a PagedResponse<R> aplicando un mapper
     * 
     * @param page Página de Spring Data
     * @param mapper Función para convertir de T a R
     * @param <T> Tipo de origen (entidad)
     * @param <R> Tipo de destino (DTO)
     * @return PagedResponse con datos convertidos y metadatos de paginación
     */
    public <T, R> PagedResponse<R> toPagedResponse(Page<T> page, Function<T, R> mapper) {
        List<R> data = page.getContent()
                .stream()
                .map(mapper)
                .toList();

        PageMetadata metadata = new PageMetadata(
                page.getNumber(),           // página actual (0-indexed)
                page.getSize(),             // tamaño de página
                page.getTotalElements(),    // total de elementos
                page.getTotalPages(),       // total de páginas
                page.isFirst(),             // es la primera página
                page.isLast(),              // es la última página
                page.hasPrevious(),         // tiene página anterior
                page.hasNext()              // tiene página siguiente
        );

        return new PagedResponse<>(data, metadata);
    }

    /**
     * Convierte un Page<T> a PagedResponse<T> (sin transformación)
     */
    public <T> PagedResponse<T> toPagedResponse(Page<T> page) {
        return toPagedResponse(page, Function.identity());
    }
}
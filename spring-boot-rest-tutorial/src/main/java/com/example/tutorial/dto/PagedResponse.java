package com.example.tutorial.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * DTO genérico para respuestas paginadas
 * 
 * Envuelve los datos junto con metadatos de paginación
 * @param <T> Tipo de los elementos en la lista de datos
 */
public class PagedResponse<T> {

    @JsonProperty("data")
    private List<T> data;

    @JsonProperty("pagination")
    private PageMetadata pagination;

    // Constructor vacío
    public PagedResponse() {
    }

    // Constructor con parámetros
    public PagedResponse(List<T> data, PageMetadata pagination) {
        this.data = data;
        this.pagination = pagination;
    }

    // Getters y Setters
    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data;
    }

    public PageMetadata getPagination() {
        return pagination;
    }

    public void setPagination(PageMetadata pagination) {
        this.pagination = pagination;
    }
}
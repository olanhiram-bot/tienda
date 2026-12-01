package com.acme.tienda.common;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException of(String recurso, Object id) {
        return new NotFoundException(recurso + " no encontrado: " + id);
    }
}

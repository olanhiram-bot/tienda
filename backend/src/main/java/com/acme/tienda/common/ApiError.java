package com.acme.tienda.common;

import java.util.List;

public record ApiError(
        int status,
        String error,
        String message,
        String path,
        List<FieldError> details
) {
    public record FieldError(String campo, String mensaje) {
    }
}

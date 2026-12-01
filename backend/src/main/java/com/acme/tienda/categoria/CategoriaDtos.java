package com.acme.tienda.categoria;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class CategoriaDtos {

    private CategoriaDtos() {
    }

    public record Request(
            @NotBlank @Size(max = 120) String nombre,
            @Size(max = 140) String slug
    ) {
    }

    public record Response(Long id, String nombre, String slug) {
        public static Response of(Categoria c) {
            return new Response(c.getId(), c.getNombre(), c.getSlug());
        }
    }
}

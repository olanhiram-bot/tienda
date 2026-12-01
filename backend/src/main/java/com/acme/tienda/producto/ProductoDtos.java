package com.acme.tienda.producto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public final class ProductoDtos {

    private ProductoDtos() {
    }

    public record Request(
            @NotBlank @Size(max = 200) String nombre,
            @Size(max = 4000) String descripcion,
            @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal precio,
            @NotNull @Min(0) Integer stock,
            Boolean activo,
            Long categoriaId
    ) {
    }

    public record Response(
            Long id,
            String nombre,
            String descripcion,
            BigDecimal precio,
            Integer stock,
            Boolean activo,
            Long categoriaId,
            String categoriaNombre,
            Instant creadoEn,
            Instant actualizadoEn
    ) {
        public static Response of(Producto p) {
            return new Response(
                    p.getId(),
                    p.getNombre(),
                    p.getDescripcion(),
                    p.getPrecio(),
                    p.getStock(),
                    p.getActivo(),
                    p.getCategoria() == null ? null : p.getCategoria().getId(),
                    p.getCategoria() == null ? null : p.getCategoria().getNombre(),
                    p.getCreadoEn(),
                    p.getActualizadoEn()
            );
        }
    }
}

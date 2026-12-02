package com.acme.tienda.producto;

import com.acme.tienda.categoria.Categoria;
import com.acme.tienda.categoria.CategoriaRepository;
import com.acme.tienda.common.NotFoundException;
import com.acme.tienda.common.PageResponse;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ProductoService {

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;

    public ProductoService(ProductoRepository productos, CategoriaRepository categorias) {
        this.productos = productos;
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductoDtos.Response> buscar(String q, Long categoriaId, Boolean activo,
                                                      Pageable pageable) {
        // Se arma el predicado solo con los filtros presentes: pasar parametros nulos a
        // Postgres rompe la inferencia de tipos (lower(bytea) no existe).
        Specification<Producto> spec = (root, query, cb) -> {
            List<Predicate> predicados = new ArrayList<>();
            if (q != null && !q.isBlank()) {
                predicados.add(cb.like(cb.lower(root.get("nombre")),
                        "%" + q.trim().toLowerCase(Locale.ROOT) + "%"));
            }
            if (categoriaId != null) {
                predicados.add(cb.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (activo != null) {
                predicados.add(cb.equal(root.get("activo"), activo));
            }
            return cb.and(predicados.toArray(Predicate[]::new));
        };

        return PageResponse.of(productos.findAll(spec, pageable), ProductoDtos.Response::of);
    }

    @Transactional(readOnly = true)
    public ProductoDtos.Response obtener(Long id) {
        return ProductoDtos.Response.of(buscar(id));
    }

    @Transactional
    public ProductoDtos.Response crear(ProductoDtos.Request req) {
        Producto producto = new Producto();
        aplicar(producto, req);
        return ProductoDtos.Response.of(productos.save(producto));
    }

    @Transactional
    public ProductoDtos.Response actualizar(Long id, ProductoDtos.Request req) {
        Producto producto = buscar(id);
        aplicar(producto, req);
        // El flush dispara @PreUpdate. Sin esto el DTO se mapea antes de que el
        // timestamp nuevo exista y la respuesta devuelve el valor anterior.
        return ProductoDtos.Response.of(productos.saveAndFlush(producto));
    }

    @Transactional
    public ProductoDtos.Response cambiarImagen(Long id, String imagenUrl) {
        Producto producto = buscar(id);
        producto.setImagenUrl(imagenUrl);
        return ProductoDtos.Response.of(productos.saveAndFlush(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        productos.delete(buscar(id));
    }

    private void aplicar(Producto producto, ProductoDtos.Request req) {
        producto.setNombre(req.nombre().trim());
        producto.setDescripcion(req.descripcion());
        producto.setPrecio(req.precio());
        producto.setStock(req.stock());
        producto.setActivo(req.activo() == null ? Boolean.TRUE : req.activo());
        producto.setImagenUrl(req.imagenUrl());
        producto.setCategoria(resolverCategoria(req.categoriaId()));
    }

    private Categoria resolverCategoria(Long categoriaId) {
        if (categoriaId == null) {
            return null;
        }
        return categorias.findById(categoriaId)
                .orElseThrow(() -> NotFoundException.of("Categoria", categoriaId));
    }

    private Producto buscar(Long id) {
        return productos.findById(id).orElseThrow(() -> NotFoundException.of("Producto", id));
    }
}

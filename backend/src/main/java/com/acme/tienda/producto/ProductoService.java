package com.acme.tienda.producto;

import com.acme.tienda.categoria.Categoria;
import com.acme.tienda.categoria.CategoriaRepository;
import com.acme.tienda.common.NotFoundException;
import com.acme.tienda.common.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        String filtro = (q == null || q.isBlank()) ? null : q.trim();
        Page<Producto> page = productos.buscar(filtro, categoriaId, activo, pageable);
        return PageResponse.of(page, ProductoDtos.Response::of);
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
        return ProductoDtos.Response.of(producto);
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

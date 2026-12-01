package com.acme.tienda.categoria;

import com.acme.tienda.common.ConflictException;
import com.acme.tienda.common.NotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class CategoriaService {

    private final CategoriaRepository repo;

    public CategoriaService(CategoriaRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<CategoriaDtos.Response> listar() {
        return repo.findAll(Sort.by("nombre")).stream().map(CategoriaDtos.Response::of).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaDtos.Response obtener(Long id) {
        return CategoriaDtos.Response.of(buscar(id));
    }

    @Transactional
    public CategoriaDtos.Response crear(CategoriaDtos.Request req) {
        String nombre = req.nombre().trim();
        if (repo.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe la categoria " + nombre);
        }
        Categoria categoria = new Categoria(nombre, slugUnico(req.slug(), nombre));
        return CategoriaDtos.Response.of(repo.save(categoria));
    }

    @Transactional
    public CategoriaDtos.Response actualizar(Long id, CategoriaDtos.Request req) {
        Categoria categoria = buscar(id);
        String nombre = req.nombre().trim();
        if (!nombre.equalsIgnoreCase(categoria.getNombre()) && repo.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe la categoria " + nombre);
        }
        categoria.setNombre(nombre);
        String slugPedido = req.slug() == null || req.slug().isBlank() ? nombre : req.slug();
        String slug = slugify(slugPedido);
        if (!slug.equals(categoria.getSlug())) {
            categoria.setSlug(slugUnico(slug, nombre));
        }
        return CategoriaDtos.Response.of(categoria);
    }

    @Transactional
    public void eliminar(Long id) {
        repo.delete(buscar(id));
    }

    Categoria buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> NotFoundException.of("Categoria", id));
    }

    private String slugUnico(String slugPropuesto, String fallback) {
        String base = slugify(slugPropuesto == null || slugPropuesto.isBlank() ? fallback : slugPropuesto);
        String slug = base;
        int i = 2;
        while (repo.existsBySlug(slug)) {
            slug = base + "-" + i++;
        }
        return slug;
    }

    static String slugify(String texto) {
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }
}

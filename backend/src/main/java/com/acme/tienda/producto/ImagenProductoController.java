package com.acme.tienda.producto;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/productos/{productoId}/imagen")
@Tag(name = "Productos", description = "Catalogo de productos")
public class ImagenProductoController {

    /** Solo formatos que un navegador muestra sin plugins. */
    private static final Map<String, String> EXTENSIONES = Map.of(
            MediaType.IMAGE_JPEG_VALUE, "jpg",
            MediaType.IMAGE_PNG_VALUE, "png",
            "image/webp", "webp"
    );
    private static final Set<String> PERMITIDOS = EXTENSIONES.keySet();
    private static final long MAX_BYTES = 2L * 1024 * 1024;

    private final ProductoService productos;
    private final Path directorio;

    public ImagenProductoController(ProductoService productos, Path directorioImagenes) {
        this.productos = productos;
        this.directorio = directorioImagenes;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductoDtos.Response> subir(@PathVariable Long productoId,
                                                       @RequestParam("archivo") MultipartFile archivo)
            throws IOException {

        String tipo = archivo.getContentType() == null ? "" : archivo.getContentType().toLowerCase(Locale.ROOT);
        if (!PERMITIDOS.contains(tipo)) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Formato no soportado. Usa JPEG, PNG o WebP.");
        }
        if (archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo esta vacio.");
        }
        if (archivo.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,
                    "La imagen supera los 2 MB.");
        }

        ProductoDtos.Response actual = productos.obtener(productoId);

        String nombre = "producto-%d-%d.%s".formatted(productoId, System.nanoTime(), EXTENSIONES.get(tipo));
        Path destino = directorio.resolve(nombre).normalize();
        if (!destino.startsWith(directorio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre de archivo invalido.");
        }
        archivo.transferTo(destino);

        borrarAnterior(actual.imagenUrl());

        return ResponseEntity.ok(productos.cambiarImagen(productoId, "/uploads/" + nombre));
    }

    private void borrarAnterior(String urlAnterior) {
        if (urlAnterior == null || !urlAnterior.startsWith("/uploads/")) {
            return;
        }
        Path anterior = directorio.resolve(urlAnterior.substring("/uploads/".length())).normalize();
        if (!anterior.startsWith(directorio)) {
            return;
        }
        try {
            Files.deleteIfExists(anterior);
        } catch (IOException ignorado) {
            // Un archivo viejo que no se puede borrar no debe romper la subida nueva.
        }
    }
}

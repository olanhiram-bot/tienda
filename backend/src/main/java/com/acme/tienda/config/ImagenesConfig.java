package com.acme.tienda.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Guarda las imagenes de producto en disco y las publica en /uploads/**.
 *
 * No usa la base de datos ni un servicio externo: un directorio configurable alcanza
 * para esta escala y el volumen de Docker lo hace persistente.
 */
@Configuration
public class ImagenesConfig implements WebMvcConfigurer {

    private final Path directorio;

    public ImagenesConfig(@Value("${app.imagenes.directorio:./uploads}") String directorio) {
        this.directorio = Path.of(directorio).toAbsolutePath().normalize();
    }

    @Bean
    Path directorioImagenes() throws IOException {
        Files.createDirectories(directorio);
        return directorio;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String ubicacion = directorio.toUri().toString();
        if (!ubicacion.endsWith("/")) {
            ubicacion = ubicacion + "/";
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(ubicacion);
    }
}

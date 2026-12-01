package com.acme.tienda.config;

import com.acme.tienda.categoria.Categoria;
import com.acme.tienda.categoria.CategoriaRepository;
import com.acme.tienda.producto.Producto;
import com.acme.tienda.producto.ProductoRepository;
import com.acme.tienda.usuario.Rol;
import com.acme.tienda.usuario.Usuario;
import com.acme.tienda.usuario.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;

/**
 * Datos de demo. Se desactiva con app.seed.enabled=false (o SEED_ENABLED=false).
 */
@Configuration
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    ApplicationRunner seed(UsuarioRepository usuarios,
                           CategoriaRepository categorias,
                           ProductoRepository productos,
                           PasswordEncoder passwordEncoder) {
        return args -> {
            if (usuarios.findByEmailIgnoreCase("admin@tienda.local").isEmpty()) {
                Usuario admin = new Usuario();
                admin.setEmail("admin@tienda.local");
                admin.setNombre("Admin Demo");
                admin.setPasswordHash(passwordEncoder.encode("admin1234"));
                admin.setRol(Rol.ADMIN);
                usuarios.save(admin);
                log.info("Usuario demo creado -> admin@tienda.local / admin1234");
            }

            if (categorias.count() == 0) {
                List<Categoria> guardadas = categorias.saveAll(List.of(
                        new Categoria("Auriculares", "auriculares"),
                        new Categoria("Teclados", "teclados"),
                        new Categoria("Monitores", "monitores")
                ));

                Producto p1 = new Producto();
                p1.setNombre("Auriculares Cerrados Studio");
                p1.setDescripcion("Monitoreo con aislamiento pasivo y cable desmontable.");
                p1.setPrecio(new BigDecimal("189900.00"));
                p1.setStock(12);
                p1.setCategoria(guardadas.get(0));

                Producto p2 = new Producto();
                p2.setNombre("Teclado Mecanico 75%");
                p2.setDescripcion("Switches lineales, hot-swap, layout compacto.");
                p2.setPrecio(new BigDecimal("145000.00"));
                p2.setStock(8);
                p2.setCategoria(guardadas.get(1));

                Producto p3 = new Producto();
                p3.setNombre("Monitor 27\" 1440p");
                p3.setDescripcion("IPS 165Hz, cobertura sRGB 99%.");
                p3.setPrecio(new BigDecimal("530000.00"));
                p3.setStock(5);
                p3.setCategoria(guardadas.get(2));

                productos.saveAll(List.of(p1, p2, p3));
                log.info("Catalogo demo creado: {} productos", productos.count());
            }
        };
    }
}

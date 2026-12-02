package com.acme.tienda.config;

import com.acme.tienda.usuario.Rol;
import com.acme.tienda.usuario.Usuario;
import com.acme.tienda.usuario.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

/**
 * Crea el primer ADMIN cuando el entorno define sus credenciales. Es idempotente: si
 * el email ya existe, no toca la cuenta.
 */
@Configuration
public class BootstrapAdmin {

    private static final Logger log = LoggerFactory.getLogger(BootstrapAdmin.class);

    @Bean
    ApplicationRunner bootstrapAdminRunner(BootstrapAdminProperties props,
                                           UsuarioRepository usuarios,
                                           PasswordEncoder passwordEncoder) {
        return args -> {
            if (!props.configurado()) {
                return;
            }

            String email = props.email().trim().toLowerCase(Locale.ROOT);
            if (usuarios.findByEmailIgnoreCase(email).isPresent()) {
                log.info("Usuario de bootstrap ya existe: {}", email);
                return;
            }

            Usuario admin = new Usuario();
            admin.setEmail(email);
            admin.setNombre("Administrador");
            admin.setPasswordHash(passwordEncoder.encode(props.password()));
            admin.setRol(Rol.ADMIN);
            usuarios.save(admin);

            log.info("Administrador de bootstrap creado: {}", email);
        };
    }
}

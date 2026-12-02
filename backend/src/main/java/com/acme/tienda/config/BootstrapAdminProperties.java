package com.acme.tienda.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Alta del primer administrador por entorno.
 *
 * Sin esto, un despliegue con el perfil `prod` queda sin ningun usuario que pueda
 * crear productos: el seeder de demo esta apagado y el registro publico solo crea
 * usuarios con rol USER.
 */
@ConfigurationProperties(prefix = "app.bootstrap.admin")
public record BootstrapAdminProperties(String email, String password) {

    public boolean configurado() {
        return email != null && !email.isBlank() && password != null && password.length() >= 8;
    }
}

package com.acme.tienda.config;

import com.acme.tienda.security.LoginRateLimitFilter;
import com.acme.tienda.security.LoginRateLimiter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
public class LoginRateLimitConfig {

    /**
     * Se registra como filtro de servlet con patrones de URL en lugar de meterlo en la
     * cadena de seguridad: asi corre antes y Spring Boot no lo duplica.
     */
    @Bean
    FilterRegistrationBean<LoginRateLimitFilter> loginRateLimitFilter(LoginRateLimiter limiter) {
        FilterRegistrationBean<LoginRateLimitFilter> registro =
                new FilterRegistrationBean<>(new LoginRateLimitFilter(limiter));
        registro.addUrlPatterns("/api/auth/login", "/api/auth/register");
        registro.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registro;
    }
}

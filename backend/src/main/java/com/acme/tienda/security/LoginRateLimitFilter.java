package com.acme.tienda.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Corta los intentos de login y registro de un cliente bloqueado, y registra el
 * resultado del intento cuando pasa.
 *
 * No es un bean a proposito: se registra con FilterRegistrationBean para que Spring
 * Boot no lo monte dos veces sobre toda la aplicacion.
 */
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private final LoginRateLimiter limiter;

    public LoginRateLimitFilter(LoginRateLimiter limiter) {
        this.limiter = limiter;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String cliente = request.getRemoteAddr();

        if (limiter.bloqueado(cliente)) {
            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(limiter.segundosRestantes(cliente)));
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("""
                    {"status":429,"error":"DEMASIADOS_INTENTOS","message":"Demasiados intentos fallidos. Espera antes de reintentar.","path":"%s"}"""
                    .formatted(request.getRequestURI()));
            return;
        }

        chain.doFilter(request, response);

        if (response.getStatus() == HttpServletResponse.SC_UNAUTHORIZED) {
            limiter.registrarFallo(cliente);
        } else if (response.getStatus() == HttpServletResponse.SC_OK) {
            limiter.resetear(cliente);
        }
    }
}

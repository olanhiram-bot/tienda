package com.acme.tienda.security;

import com.acme.tienda.config.LoginLimitProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limitador de intentos de login en memoria, por IP de cliente.
 *
 * Ventana deslizante de conteo: los fallos dentro de la ventana suman. Al llegar al
 * umbral, el cliente queda bloqueado durante un tiempo fijo. No es distribuido: si hay
 * mas de una instancia de la API, cada una lleva su propia cuenta.
 */
@Component
public class LoginRateLimiter {

    private static final int PURGA_CADA = 5_000;

    private record Estado(Instant primerFallo, int fallos, Instant bloqueadoHasta) {
    }

    private final Map<String, Estado> estados = new ConcurrentHashMap<>();
    private final LoginLimitProperties props;

    public LoginRateLimiter(LoginLimitProperties props) {
        this.props = props;
    }

    public boolean bloqueado(String cliente) {
        Estado estado = estados.get(cliente);
        if (estado == null || estado.bloqueadoHasta() == null) {
            return false;
        }
        if (Instant.now().isBefore(estado.bloqueadoHasta())) {
            return true;
        }
        estados.remove(cliente);
        return false;
    }

    /** Segundos que le quedan al cliente bloqueado. Siempre al menos 1. */
    public long segundosRestantes(String cliente) {
        Estado estado = estados.get(cliente);
        if (estado == null || estado.bloqueadoHasta() == null) {
            return 0;
        }
        long restante = Duration.between(Instant.now(), estado.bloqueadoHasta()).toSeconds();
        return Math.max(restante, 1);
    }

    public void registrarFallo(String cliente) {
        Instant ahora = Instant.now();
        estados.compute(cliente, (clave, estado) -> {
            boolean ventanaVencida = estado == null
                    || estado.primerFallo().plus(props.ventana()).isBefore(ahora);
            if (ventanaVencida) {
                return new Estado(ahora, 1, null);
            }
            int fallos = estado.fallos() + 1;
            Instant hasta = fallos >= props.intentos() ? ahora.plus(props.bloqueo()) : null;
            return new Estado(estado.primerFallo(), fallos, hasta);
        });
        purgarSiCrecio(ahora);
    }

    public void resetear(String cliente) {
        estados.remove(cliente);
    }

    private void purgarSiCrecio(Instant ahora) {
        if (estados.size() < PURGA_CADA) {
            return;
        }
        estados.entrySet().removeIf(entrada -> {
            Estado estado = entrada.getValue();
            boolean bloqueoVencido = estado.bloqueadoHasta() == null
                    || estado.bloqueadoHasta().isBefore(ahora);
            return bloqueoVencido && estado.primerFallo().plus(props.ventana()).isBefore(ahora);
        });
    }
}

package com.acme.tienda.auth;

import com.acme.tienda.common.ConflictException;
import com.acme.tienda.common.NotFoundException;
import com.acme.tienda.security.JwtService;
import com.acme.tienda.usuario.Rol;
import com.acme.tienda.usuario.Usuario;
import com.acme.tienda.usuario.UsuarioRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthDtos.AuthResponse registro(AuthDtos.RegistroRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Ya existe una cuenta con el email " + email);
        }

        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setNombre(req.nombre().trim());
        usuario.setPasswordHash(passwordEncoder.encode(req.password()));
        usuario.setRol(Rol.USER);

        return armarRespuesta(usuarios.save(usuario));
    }

    @Transactional(readOnly = true)
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new BadCredentialsException("Credenciales invalidas"));

        if (!passwordEncoder.matches(req.password(), usuario.getPasswordHash())) {
            throw new BadCredentialsException("Credenciales invalidas");
        }

        return armarRespuesta(usuario);
    }

    @Transactional(readOnly = true)
    public AuthDtos.Perfil perfil(String email) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> NotFoundException.of("Usuario", email));
        return new AuthDtos.Perfil(usuario.getId(), usuario.getEmail(), usuario.getNombre(), usuario.getRol());
    }

    private AuthDtos.AuthResponse armarRespuesta(Usuario usuario) {
        JwtService.TokenGenerado t = jwtService.emitir(usuario);
        AuthDtos.Perfil perfil = new AuthDtos.Perfil(
                usuario.getId(), usuario.getEmail(), usuario.getNombre(), usuario.getRol());
        return new AuthDtos.AuthResponse(t.token(), "Bearer", t.expiraEn().getEpochSecond(), perfil);
    }
}

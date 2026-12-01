package com.acme.tienda.security;

import com.acme.tienda.config.JwtProperties;
import com.acme.tienda.usuario.Usuario;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final JwtProperties props;

    public JwtService(JwtEncoder encoder, JwtProperties props) {
        this.encoder = encoder;
        this.props = props;
    }

    public record TokenGenerado(String token, Instant expiraEn) {
    }

    public TokenGenerado emitir(Usuario usuario) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(props.ttl());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(props.issuer())
                .issuedAt(ahora)
                .expiresAt(expira)
                .subject(usuario.getEmail())
                .claim("email", usuario.getEmail())
                .claim("nombre", usuario.getNombre())
                .claim("uid", usuario.getId())
                .claim("roles", List.of(usuario.getRol().name()))
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new TokenGenerado(token, expira);
    }
}

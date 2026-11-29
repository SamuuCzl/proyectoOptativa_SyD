package com.sydwear.tienda.service;

import com.sydwear.tienda.model.Usuario;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey clave;

    // Cogemos la clave JWT de las variables de entorno
    public JwtService() {

        String secreto = System.getenv("SYD_JWT_SECRET");

        if (secreto == null || secreto.isBlank()) {
            throw new IllegalStateException(
                    "Falta configurar SYD_JWT_SECRET");
        }

        clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto));
    }

    // Creamos un token para el usuario que inicia sesion
    public String generarToken(Usuario usuario) {

        Date ahora = new Date();
        Date caducidad = new Date(ahora.getTime() + 3600000);

        return Jwts.builder()
                .subject(usuario.getEmail())
                .issuedAt(ahora)
                .expiration(caducidad)
                .signWith(clave)
                .compact();
    }

    // Comprobamos el token y obtenemos su correo
    public String obtenerEmail(String token) {

        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
}

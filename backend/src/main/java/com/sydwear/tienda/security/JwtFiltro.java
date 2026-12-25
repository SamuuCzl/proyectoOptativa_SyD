package com.sydwear.tienda.security;

import com.sydwear.tienda.model.Usuario;
import com.sydwear.tienda.repository.UsuarioRepository;
import com.sydwear.tienda.service.JwtService;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class JwtFiltro extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtFiltro(JwtService jwtService,
                     UsuarioRepository usuarioRepository) {

        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String cabecera = request.getHeader("Authorization");

        // Si no hay token, Spring comprueba si la ruta es publica
        if (cabecera == null || !cabecera.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = cabecera.substring(7);

        try {

            String email = jwtService.obtenerEmail(token);

            Optional<Usuario> resultado =
                    usuarioRepository.findByEmailIgnoreCase(email);

            if (resultado.isEmpty()) {
                response.sendError(401, "Usuario no encontrado");
                return;
            }

            Usuario usuario = resultado.get();

            String rol = "ROLE_" + usuario.getRol().name();

            var permisos = List.of(
                    new SimpleGrantedAuthority(rol)
            );

            var autenticacion =
                    new UsernamePasswordAuthenticationToken(
                            usuario.getEmail(),
                            null,
                            permisos
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(autenticacion);

        } catch (JwtException | IllegalArgumentException error) {

            response.sendError(401, "Token incorrecto o caducado");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
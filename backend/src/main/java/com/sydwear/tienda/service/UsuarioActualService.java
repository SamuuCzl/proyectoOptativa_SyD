package com.sydwear.tienda.service;

import com.sydwear.tienda.model.Usuario;
import com.sydwear.tienda.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioActualService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioActualService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Buscamos el usuario autenticado en MariaDB
    public Long usuarioActual() {

        String email = emailUsuario();

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        return usuario.getId();
    }

    // Obtenemos el correo del usuario autenticado
    public String emailUsuario() {

        Authentication autenticacion = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (autenticacion == null ||
                !autenticacion.isAuthenticated() ||
                "anonymousUser".equals(autenticacion.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Usuario no autenticado");
        }

        return autenticacion.getName();
    }
}
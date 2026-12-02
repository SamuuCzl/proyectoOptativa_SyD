package com.sydwear.tienda.service;

import com.sydwear.tienda.model.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioActualService {

    private final CatalogoDatosService datos;

    public UsuarioActualService(CatalogoDatosService datos) {
        this.datos = datos;
    }

    // Buscamos el id del usuario que ha iniciado sesion
    public Long usuarioActual() {

        String email = emailUsuario();

        for (Usuario usuario : datos.getUsuarios()) {

            if (usuario.getEmail().equalsIgnoreCase(email)) {
                return usuario.getId();
            }
        }

        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Usuario no encontrado"
        );
    }

    // Cogemos el correo del usuario que ha iniciado sesion
    public String emailUsuario() {

        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();
    }
}

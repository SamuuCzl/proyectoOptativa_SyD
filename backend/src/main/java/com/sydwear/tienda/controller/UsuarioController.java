
package com.sydwear.tienda.controller;

import com.sydwear.tienda.dto.PerfilDto;
import com.sydwear.tienda.dto.RolDto;
import com.sydwear.tienda.dto.UsuarioDto;
import com.sydwear.tienda.service.UsuarioActualService;
import com.sydwear.tienda.service.UsuarioService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UsuarioController {

    private final UsuarioService servicio;
    private final UsuarioActualService usuarioActualService;

    public UsuarioController(UsuarioService servicio,
                             UsuarioActualService usuarioActualService) {
        this.servicio = servicio;
        this.usuarioActualService = usuarioActualService;
    }

    // Mostramos nuestro perfil
    @GetMapping("/api/usuarios/me")
    public ResponseEntity<UsuarioDto> miPerfil() {

        return ResponseEntity.ok(
                servicio.detalle(usuarioActualService.usuarioActual())
        );
    }

    // Modificamos nuestro perfil
    @PutMapping("/api/usuarios/me")
    public ResponseEntity<UsuarioDto> modificarPerfil(@RequestBody PerfilDto perfil) {

        return ResponseEntity.ok(
                servicio.modificarPerfil(usuarioActualService.usuarioActual(), perfil)
        );
    }

    // Mostramos todos los usuarios al administrador
    @GetMapping("/api/admin/usuarios")
    public ResponseEntity<List<UsuarioDto>> listarUsuarios() {

        return ResponseEntity.ok(servicio.listar());
    }

    // Cambiamos el rol de un usuario
    @PutMapping("/api/admin/usuarios/{id}/rol")
    public ResponseEntity<UsuarioDto> cambiarRol(
            @PathVariable Long id,
            @RequestBody RolDto rol) {

        return ResponseEntity.ok(servicio.cambiarRol(id, rol));
    }
}

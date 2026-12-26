package com.sydwear.tienda.service;

import com.sydwear.tienda.dto.LoginDto;
import com.sydwear.tienda.dto.PerfilDto;
import com.sydwear.tienda.dto.RegistroDto;
import com.sydwear.tienda.dto.RolDto;
import com.sydwear.tienda.dto.UsuarioDto;
import com.sydwear.tienda.model.Rol;
import com.sydwear.tienda.model.Usuario;
import com.sydwear.tienda.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    private UsuarioDto dto(Usuario usuario) {
        return new UsuarioDto(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getDireccionEnvio(),
                usuario.getRol(),
                usuario.getFechaAlta()
        );
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    @Transactional
    public UsuarioDto registrar(RegistroDto registro) {

        if (registro == null ||
                registro.getEmail() == null ||
                registro.getEmail().isBlank() ||
                registro.getNombre() == null ||
                registro.getNombre().isBlank() ||
                registro.getPassword() == null ||
                registro.getPassword().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Faltan datos obligatorios");
        }

        String email = registro.getEmail().trim().toLowerCase();

        if (usuarioRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "El email ya existe");
        }

        Usuario usuario = new Usuario();

        usuario.setEmail(email);
        usuario.setNombre(registro.getNombre());
        usuario.setDireccionEnvio(registro.getDireccionEnvio());
        usuario.setRol(Rol.CLIENTE);
        usuario.setFechaAlta(LocalDateTime.now());
        usuario.setPasswordHash(passwordEncoder.encode(registro.getPassword()));

        usuario = usuarioRepository.save(usuario);

        return dto(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario comprobarLogin(LoginDto login) {

        if (login == null ||
                login.getEmail() == null ||
                login.getPassword() == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }

        Usuario usuario = usuarioRepository
                .findByEmailIgnoreCase(login.getEmail().trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));

        if (!passwordEncoder.matches(
                login.getPassword(), usuario.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }

        return usuario;
    }

    @Transactional(readOnly = true)
    public UsuarioDto detalle(Long id) {
        return dto(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> listar() {

        List<UsuarioDto> lista = new ArrayList<>();

        for (Usuario usuario : usuarioRepository.findAll()) {
            lista.add(dto(usuario));
        }

        return lista;
    }

    @Transactional
    public UsuarioDto modificarPerfil(Long id, PerfilDto perfil) {

        Usuario usuario = buscar(id);

        if (perfil == null ||
                perfil.getNombre() == null ||
                perfil.getNombre().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }

        usuario.setNombre(perfil.getNombre());
        usuario.setDireccionEnvio(perfil.getDireccionEnvio());

        usuarioRepository.save(usuario);

        return dto(usuario);
    }

    @Transactional
    public UsuarioDto cambiarRol(Long id, RolDto datosRol) {

        Usuario usuario = buscar(id);

        if (datosRol == null || datosRol.getRol() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El rol es obligatorio");
        }

        usuario.setRol(datosRol.getRol());

        usuarioRepository.save(usuario);

        return dto(usuario);
    }
}
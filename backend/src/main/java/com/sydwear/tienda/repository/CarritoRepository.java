package com.sydwear.tienda.repository;

import com.sydwear.tienda.model.Carrito;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {

    @EntityGraph(attributePaths = {"lineas", "lineas.producto"})
    Optional<Carrito> findByUsuarioId(Long usuarioId);

}

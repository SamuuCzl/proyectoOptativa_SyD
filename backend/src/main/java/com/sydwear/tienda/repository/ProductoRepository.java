package com.sydwear.tienda.repository;

import com.sydwear.tienda.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Buscamos productos activos y filtramos por categoria
    @Query("""
            SELECT p FROM Producto p
            WHERE p.activo = true
            AND (:categoriaId IS NULL OR p.categoria.id = :categoriaId)
            """)
    List<Producto> buscarActivosPorCategoria(
            @Param("categoriaId") Long categoriaId
    );
}

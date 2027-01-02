package com.sydwear.tienda.repository;

import com.sydwear.tienda.model.EstadoPedido;
import com.sydwear.tienda.model.Pedido;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUsuarioEmailIgnoreCase(String email);

    // Numero de pedidos no cancelados
    @Query("""
            SELECT COUNT(p)
            FROM Pedido p
            WHERE p.estado <> :estado
            """)
    long contarPedidosValidos(@Param("estado") EstadoPedido estado);

    // Importe total de los pedidos no cancelados
    @Query("""
            SELECT SUM(p.total)
            FROM Pedido p
            WHERE p.estado <> :estado
            """)
    BigDecimal calcularTotalVentas(@Param("estado") EstadoPedido estado);

    // Numero de pedidos agrupados por estado
    @Query("""
            SELECT p.estado, COUNT(p)
            FROM Pedido p
            GROUP BY p.estado
            """)
    List<Object[]> contarPedidosPorEstado();

    // Ventas agrupadas por categoria
    @Query("""
            SELECT c.nombre, SUM(l.subtotal)
            FROM LineaPedido l
            JOIN l.pedido p
            JOIN l.producto producto
            JOIN producto.categoria c
            WHERE p.estado <> :estado
            GROUP BY c.nombre
            """)
    List<Object[]> calcularVentasPorCategoria(
            @Param("estado") EstadoPedido estado);

    // Productos agrupados por unidades vendidas
    @Query("""
            SELECT producto.id, l.nombreProducto,
                   SUM(l.cantidad), SUM(l.subtotal)
            FROM LineaPedido l
            JOIN l.pedido p
            JOIN l.producto producto
            WHERE p.estado <> :estado
            GROUP BY producto.id, l.nombreProducto
            ORDER BY SUM(l.cantidad) DESC
            """)
    List<Object[]> consultarProductosMasVendidos(
            @Param("estado") EstadoPedido estado);
}
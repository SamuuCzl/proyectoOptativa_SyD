package com.sydwear.tienda.service;

import com.sydwear.tienda.dto.EstadisticasDto;
import com.sydwear.tienda.dto.ProductoMasVendidoDto;
import com.sydwear.tienda.model.EstadoPedido;
import com.sydwear.tienda.model.LineaPedido;
import com.sydwear.tienda.model.Pedido;
import com.sydwear.tienda.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EstadisticasService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Transactional(readOnly = true)
    public EstadisticasDto obtenerEstadisticas() {

        List<Pedido> pedidos = pedidoRepository.findAll();

        EstadisticasDto estadisticas = new EstadisticasDto();

        BigDecimal totalVentas = BigDecimal.ZERO;
        long numeroPedidos = 0;

        Map<String, Long> pedidosPorEstado = new HashMap<>();
        Map<String, BigDecimal> ventasPorCategoria = new HashMap<>();
        Map<Long, ProductoMasVendidoDto> productosVendidos = new HashMap<>();

        for (Pedido pedido : pedidos) {

            String estado = pedido.getEstado().name();

            pedidosPorEstado.put(
                    estado,
                    pedidosPorEstado.getOrDefault(estado, 0L) + 1
            );

            if (pedido.getEstado() == EstadoPedido.CANCELADO) {
                continue;
            }

            numeroPedidos++;
            totalVentas = totalVentas.add(pedido.getTotal());

            for (LineaPedido linea : pedido.getLineas()) {

                String categoria = linea.getProducto()
                        .getCategoria().getNombre();

                BigDecimal ventasCategoria =
                        ventasPorCategoria.getOrDefault(
                                categoria, BigDecimal.ZERO);

                ventasPorCategoria.put(
                        categoria,
                        ventasCategoria.add(linea.getSubtotal())
                );

                Long productoId = linea.getProducto().getId();

                if (!productosVendidos.containsKey(productoId)) {

                    productosVendidos.put(
                            productoId,
                            new ProductoMasVendidoDto(
                                    productoId,
                                    linea.getNombreProducto(),
                                    0,
                                    BigDecimal.ZERO
                            )
                    );
                }

                ProductoMasVendidoDto producto =
                        productosVendidos.get(productoId);

                producto.setUnidadesVendidas(
                        producto.getUnidadesVendidas()
                                + linea.getCantidad()
                );

                producto.setTotalVentas(
                        producto.getTotalVentas().add(
                                linea.getSubtotal()
                        )
                );
            }
        }

        BigDecimal ticketMedio = BigDecimal.ZERO;

        if (numeroPedidos > 0) {
            ticketMedio = totalVentas.divide(
                    BigDecimal.valueOf(numeroPedidos),
                    2,
                    RoundingMode.HALF_UP
            );
        }

        List<ProductoMasVendidoDto> topProductos =
                new ArrayList<>(productosVendidos.values());

        topProductos.sort(
                (producto1, producto2) ->
                        Long.compare(
                                producto2.getUnidadesVendidas(),
                                producto1.getUnidadesVendidas()
                        )
        );

        if (topProductos.size() > 5) {
            topProductos = topProductos.subList(0, 5);
        }

        estadisticas.setTotalVentas(totalVentas);
        estadisticas.setNumeroPedidos(numeroPedidos);
        estadisticas.setTicketMedio(ticketMedio);
        estadisticas.setPedidosPorEstado(pedidosPorEstado);
        estadisticas.setVentasPorCategoria(ventasPorCategoria);
        estadisticas.setTopProductos(topProductos);

        return estadisticas;
    }
}
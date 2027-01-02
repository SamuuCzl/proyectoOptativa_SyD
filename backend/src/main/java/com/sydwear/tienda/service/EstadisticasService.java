package com.sydwear.tienda.service;

import com.sydwear.tienda.dto.EstadisticasDto;
import com.sydwear.tienda.dto.ProductoMasVendidoDto;
import com.sydwear.tienda.model.EstadoPedido;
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

        EstadisticasDto estadisticas = new EstadisticasDto();

        EstadoPedido cancelado = EstadoPedido.CANCELADO;

        // Total de ventas
        BigDecimal totalVentas =
                pedidoRepository.calcularTotalVentas(cancelado);

        if (totalVentas == null) {
            totalVentas = BigDecimal.ZERO;
        }

        // Numero de pedidos
        long numeroPedidos =
                pedidoRepository.contarPedidosValidos(cancelado);

        // Ticket medio
        BigDecimal ticketMedio = BigDecimal.ZERO;

        if (numeroPedidos > 0) {
            ticketMedio = totalVentas.divide(
                    BigDecimal.valueOf(numeroPedidos),
                    2,
                    RoundingMode.HALF_UP
            );
        }

        // Pedidos agrupados por estado
        Map<String, Long> pedidosPorEstado = new HashMap<>();

        List<Object[]> estados =
                pedidoRepository.contarPedidosPorEstado();

        for (Object[] fila : estados) {

            EstadoPedido estado = (EstadoPedido) fila[0];
            Long cantidad = (Long) fila[1];

            pedidosPorEstado.put(estado.name(), cantidad);
        }

        // Ventas agrupadas por categoria
        Map<String, BigDecimal> ventasPorCategoria = new HashMap<>();

        List<Object[]> categorias =
                pedidoRepository.calcularVentasPorCategoria(cancelado);

        for (Object[] fila : categorias) {

            String nombreCategoria = (String) fila[0];
            BigDecimal ventas = (BigDecimal) fila[1];

            ventasPorCategoria.put(nombreCategoria, ventas);
        }

        // Productos mas vendidos
        List<ProductoMasVendidoDto> topProductos = new ArrayList<>();

        List<Object[]> productos =
                pedidoRepository.consultarProductosMasVendidos(cancelado);

        for (Object[] fila : productos) {

            Long productoId = (Long) fila[0];
            String nombre = (String) fila[1];
            long unidadesVendidas = ((Number) fila[2]).longValue();
            BigDecimal ventas = (BigDecimal) fila[3];

            topProductos.add(new ProductoMasVendidoDto(
                    productoId,
                    nombre,
                    unidadesVendidas,
                    ventas
            ));

            if (topProductos.size() == 5) {
                break;
            }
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
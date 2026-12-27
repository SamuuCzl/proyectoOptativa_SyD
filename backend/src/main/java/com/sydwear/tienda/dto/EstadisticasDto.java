package com.sydwear.tienda.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class EstadisticasDto {

    private BigDecimal totalVentas;
    private long numeroPedidos;
    private BigDecimal ticketMedio;
    private Map<String, Long> pedidosPorEstado;
    private Map<String, BigDecimal> ventasPorCategoria;
    private List<ProductoMasVendidoDto> topProductos;

    public EstadisticasDto() {
    }

    public BigDecimal getTotalVentas() {
        return totalVentas;
    }

    public void setTotalVentas(BigDecimal totalVentas) {
        this.totalVentas = totalVentas;
    }

    public long getNumeroPedidos() {
        return numeroPedidos;
    }

    public void setNumeroPedidos(long numeroPedidos) {
        this.numeroPedidos = numeroPedidos;
    }

    public BigDecimal getTicketMedio() {
        return ticketMedio;
    }

    public void setTicketMedio(BigDecimal ticketMedio) {
        this.ticketMedio = ticketMedio;
    }

    public Map<String, Long> getPedidosPorEstado() {
        return pedidosPorEstado;
    }

    public void setPedidosPorEstado(Map<String, Long> pedidosPorEstado) {
        this.pedidosPorEstado = pedidosPorEstado;
    }

    public Map<String, BigDecimal> getVentasPorCategoria() {
        return ventasPorCategoria;
    }

    public void setVentasPorCategoria(
            Map<String, BigDecimal> ventasPorCategoria) {
        this.ventasPorCategoria = ventasPorCategoria;
    }

    public List<ProductoMasVendidoDto> getTopProductos() {
        return topProductos;
    }

    public void setTopProductos(
            List<ProductoMasVendidoDto> topProductos) {
        this.topProductos = topProductos;
    }
}
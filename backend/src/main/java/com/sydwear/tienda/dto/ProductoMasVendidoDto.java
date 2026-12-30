package com.sydwear.tienda.dto;

import java.math.BigDecimal;

public class ProductoMasVendidoDto {

    private Long productoId;
    private String nombre;
    private long unidadesVendidas;
    private BigDecimal totalVentas;

    public ProductoMasVendidoDto() {
    }

    public ProductoMasVendidoDto(Long productoId, String nombre,
                                 long unidadesVendidas,
                                 BigDecimal totalVentas) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.unidadesVendidas = unidadesVendidas;
        this.totalVentas = totalVentas;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public long getUnidadesVendidas() {
        return unidadesVendidas;
    }

    public void setUnidadesVendidas(long unidadesVendidas) {
        this.unidadesVendidas = unidadesVendidas;
    }

    public BigDecimal getTotalVentas() {
        return totalVentas;
    }

    public void setTotalVentas(BigDecimal totalVentas) {
        this.totalVentas = totalVentas;
    }
}
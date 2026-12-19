
package com.sydwear.tienda.service;

import com.sydwear.tienda.model.Producto;
import com.sydwear.tienda.model.Categoria;
import com.sydwear.tienda.dto.*;
import com.sydwear.tienda.exception.conflictoException;
import com.sydwear.tienda.exception.noEncontradoException;
import com.sydwear.tienda.exception.peticionIncorrectaException;
import com.sydwear.tienda.repository.ProductoRepository;
import com.sydwear.tienda.repository.CategoriaRepository;

import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    // Pasamos los datos del producto al DTO de resumen
    private ProductoResumenDto resumen(Producto producto) {

        return new ProductoResumenDto(
                producto.getId(),
                producto.getSku(),
                producto.getNombre(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getImagenUrl(),
                producto.getCategoria().getId(),
                producto.getTalla(),
                producto.getColor(),
                producto.getActivo(),
                producto.getDestacado()
        );
    }

    // Pasamos todos los datos del producto al DTO de detalle
    private ProductoDetalleDto detalleDto(Producto producto) {

        Categoria categoria = producto.getCategoria();

        CategoriaDto categoriaDto = new CategoriaDto(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion()
        );

        return new ProductoDetalleDto(
                producto.getId(),
                producto.getSku(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getImagenUrl(),
                producto.getActivo(),
                producto.getDestacado(),
                producto.getFechaAlta(),
                categoriaDto,
                producto.getTalla(),
                producto.getColor()
        );
    }

    // Buscamos el producto por su id
    private Producto buscar(Long id) {

        return productoRepository.findById(id)
                .orElseThrow(() ->
                        new noEncontradoException("Producto no encontrado"));
    }

    // Buscamos la categoria del producto
    private Categoria buscarCategoria(Long id) {

        return categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new peticionIncorrectaException("La categoria no existe"));
    }

    // Comprobamos los datos del producto
    private void validar(ProductoCrearDto entrada, Long id) {

        if (entrada == null) {
            throw new peticionIncorrectaException("Faltan datos del producto");
        }

        if (entrada.getSku() == null || entrada.getSku().isBlank()) {
            throw new peticionIncorrectaException("Introduce un SKU");
        }

        if (entrada.getNombre() == null || entrada.getNombre().isBlank()) {
            throw new peticionIncorrectaException("Introduce un nombre");
        }

        if (entrada.getPrecio() == null ||
                entrada.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {

            throw new peticionIncorrectaException("El precio debe ser mayor que 0");
        }

        if (entrada.getStock() == null || entrada.getStock() < 0) {
            throw new peticionIncorrectaException(
                    "El stock no puede ser negativo ni estar vacio");
        }

        if (entrada.getCategoriaId() == null) {
            throw new peticionIncorrectaException("Introduce una categoria");
        }

        if (entrada.getTalla() == null || entrada.getTalla().isBlank()) {
            throw new peticionIncorrectaException("Introduce una talla");
        }

        if (entrada.getColor() == null || entrada.getColor().isBlank()) {
            throw new peticionIncorrectaException("Introduce un color");
        }

        // Comprobamos que el SKU no este repetido
        for (Producto producto : productoRepository.findAll()) {

            if (producto.getSku().equalsIgnoreCase(entrada.getSku().trim())
                    && !producto.getId().equals(id)) {

                throw new conflictoException("Ya existe un producto con ese SKU");
            }
        }
    }

    // Mostramos un producto activo
    public ProductoDetalleDto detalle(Long id) {

        Producto producto = buscar(id);

        if (!producto.getActivo()) {
            throw new noEncontradoException("Producto no encontrado");
        }

        return detalleDto(producto);
    }

    // Mostramos los productos destacados
    public List<ProductoResumenDto> destacados() {

        List<ProductoResumenDto> lista = new ArrayList<>();

        for (Producto producto : productoRepository.findAll()) {

            if (producto.getActivo() && producto.getDestacado()) {
                lista.add(resumen(producto));
            }
        }

        return lista;
    }

    // El administrador puede ver todos los productos
    public List<ProductoDetalleDto> listarAdmin() {

        List<ProductoDetalleDto> lista = new ArrayList<>();

        for (Producto producto : productoRepository.findAll()) {
            lista.add(detalleDto(producto));
        }

        return lista;
    }

    // Creamos un producto nuevo
    public ProductoDetalleDto crear(ProductoCrearDto entrada) {

        validar(entrada, null);

        Categoria categoria = buscarCategoria(entrada.getCategoriaId());

        Producto producto = new Producto(
                null,
                entrada.getSku().trim().toUpperCase(Locale.ROOT),
                entrada.getNombre().trim(),
                entrada.getDescripcion(),
                entrada.getPrecio(),
                entrada.getStock(),
                entrada.getImagenUrl(),
                true,
                entrada.getDestacado(),
                LocalDateTime.now(),
                categoria,
                entrada.getTalla().trim(),
                entrada.getColor().trim()
        );

        productoRepository.save(producto);

        return detalleDto(producto);
    }

    // Modificamos un producto existente
    public ProductoDetalleDto modificar(Long id, ProductoCrearDto entrada) {

        Producto producto = buscar(id);

        validar(entrada, id);

        Categoria categoria = buscarCategoria(entrada.getCategoriaId());

        producto.setSku(entrada.getSku().trim().toUpperCase(Locale.ROOT));
        producto.setNombre(entrada.getNombre().trim());
        producto.setDescripcion(entrada.getDescripcion());
        producto.setPrecio(entrada.getPrecio());
        producto.setStock(entrada.getStock());
        producto.setImagenUrl(entrada.getImagenUrl());
        producto.setDestacado(entrada.getDestacado());
        producto.setCategoria(categoria);
        producto.setTalla(entrada.getTalla().trim());
        producto.setColor(entrada.getColor().trim());

        productoRepository.save(producto);

        return detalleDto(producto);
    }

    // Retiramos un producto sin borrarlo de MariaDB
    public void eliminar(Long id) {

        Producto producto = buscar(id);

        producto.setActivo(false);

        productoRepository.save(producto);
    }

    // Volvemos a activar un producto retirado
    public ProductoDetalleDto reactivar(Long id) {

        Producto producto = buscar(id);

        producto.setActivo(true);

        productoRepository.save(producto);

        return detalleDto(producto);
    }

    // Aumentamos o disminuimos el stock
    public ProductoDetalleDto modificarStock(Long id, StockDto entrada) {

        Producto producto = buscar(id);

        if (entrada == null || entrada.getCantidad() == null) {
            throw new peticionIncorrectaException("Introduce una cantidad");
        }

        long nuevoStock = (long) producto.getStock() + entrada.getCantidad();

        if (nuevoStock < 0) {
            throw new conflictoException("No hay suficiente stock");
        }

        if (nuevoStock > Integer.MAX_VALUE) {
            throw new conflictoException("Limite de stock superado");
        }

        producto.setStock((int) nuevoStock);

        productoRepository.save(producto);

        return detalleDto(producto);
    }

    // Quitamos las tildes y pasamos a minusculas
    private String normalizar(String texto) {

        if (texto == null) {
            return "";
        }

        texto = Normalizer.normalize(texto, Normalizer.Form.NFD);
        texto = texto.replaceAll("\\p{M}", "");

        return texto.toLowerCase(Locale.ROOT);
    }

    // Comprobamos que los filtros sean correctos
    private void validarFiltros(ProductoFiltroDto filtro) {

        if (filtro.getPrecioMin() != null &&
                filtro.getPrecioMin().compareTo(BigDecimal.ZERO) < 0) {

            throw new peticionIncorrectaException("Precio minimo incorrecto");
        }

        if (filtro.getPrecioMax() != null &&
                filtro.getPrecioMax().compareTo(BigDecimal.ZERO) < 0) {

            throw new peticionIncorrectaException("Precio maximo incorrecto");
        }

        if (filtro.getPrecioMin() != null && filtro.getPrecioMax() != null) {

            if (filtro.getPrecioMin().compareTo(filtro.getPrecioMax()) > 0) {

                throw new peticionIncorrectaException(
                        "El precio minimo supera al maximo");
            }
        }

        if (!"NOMBRE".equals(filtro.getOrden()) &&
                !"PRECIO".equals(filtro.getOrden()) &&
                !"NOVEDAD".equals(filtro.getOrden())) {

            throw new peticionIncorrectaException("Orden incorrecto");
        }

        if (!"ASC".equals(filtro.getDireccion()) &&
                !"DESC".equals(filtro.getDireccion())) {

            throw new peticionIncorrectaException("Direccion incorrecta");
        }
    }

    // Filtramos productos utilizando Streams
    public List<ProductoResumenDto> listar(ProductoFiltroDto filtro) {

        validarFiltros(filtro);

        Comparator<Producto> comparador =
                ordenar(filtro.getOrden(), filtro.getDireccion());

        return productoRepository.findAll().stream()

                // No mostramos productos retirados
                .filter(producto -> producto.getActivo())

                // Filtramos por categoria
                .filter(producto -> filtro.getCategoriaId() == null ||
                        producto.getCategoria().getId().equals(
                                filtro.getCategoriaId()))

                // Filtramos por nombre
                .filter(producto -> filtro.getQ() == null ||
                        normalizar(producto.getNombre()).contains(
                                normalizar(filtro.getQ())))

                // Precio minimo
                .filter(producto -> filtro.getPrecioMin() == null ||
                        producto.getPrecio().compareTo(
                                filtro.getPrecioMin()) >= 0)

                // Precio maximo
                .filter(producto -> filtro.getPrecioMax() == null ||
                        producto.getPrecio().compareTo(
                                filtro.getPrecioMax()) <= 0)

                // Productos disponibles
                .filter(producto ->
                        !Boolean.TRUE.equals(filtro.getSoloDisponibles()) ||
                                producto.getStock() > 0)

                // Filtramos por talla
                .filter(producto -> filtro.getTalla() == null ||
                        normalizar(producto.getTalla()).equals(
                                normalizar(filtro.getTalla())))

                // Filtramos por color
                .filter(producto -> filtro.getColor() == null ||
                        normalizar(producto.getColor()).equals(
                                normalizar(filtro.getColor())))

                // Ordenamos y convertimos a DTO
                .sorted(comparador)
                .map(this::resumen)
                .collect(Collectors.toList());
    }

    // Ordenamos segun el criterio elegido
    private Comparator<Producto> ordenar(String orden, String direccion) {

        Comparator<Producto> comparador;

        switch (orden) {

            case "NOMBRE":
                comparador = Comparator.comparing(
                        producto -> normalizar(producto.getNombre()));
                break;

            case "PRECIO":
                comparador = Comparator.comparing(Producto::getPrecio);
                break;

            case "NOVEDAD":
                comparador = Comparator.comparing(Producto::getFechaAlta);
                break;

            default:
                throw new peticionIncorrectaException("Orden incorrecto");
        }

        if ("DESC".equals(direccion)) {
            comparador = comparador.reversed();
        }

        return comparador;
    }

    // Mostramos los productos de una categoria
    public List<ProductoResumenDto> productosCategoria(Long id) {

        if (!categoriaRepository.existsById(id)) {
            throw new noEncontradoException("Categoria no encontrada");
        }

        ProductoFiltroDto filtro = new ProductoFiltroDto();

        filtro.setCategoriaId(id);

        return listar(filtro);
    }

    // Buscamos un producto por su SKU
    public ProductoDetalleDto buscarSku(String sku) {

        for (Producto producto : productoRepository.findAll()) {

            if (producto.getSku().equalsIgnoreCase(sku)
                    && producto.getActivo()) {

                return detalleDto(producto);
            }
        }

        throw new noEncontradoException("Producto no encontrado");
    }

    // Mostramos productos con poco stock
    public List<ProductoResumenDto> stockBajo(int umbral) {

        if (umbral < 0) {
            throw new peticionIncorrectaException("Umbral incorrecto");
        }

        List<ProductoResumenDto> lista = new ArrayList<>();

        for (Producto producto : productoRepository.findAll()) {

            if (producto.getStock() < umbral) {
                lista.add(resumen(producto));
            }
        }

        return lista;
    }
}
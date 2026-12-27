package com.sydwear.tienda.service;

import com.sydwear.tienda.model.Carrito;
import com.sydwear.tienda.model.LineaCarrito;
import com.sydwear.tienda.model.Producto;
import com.sydwear.tienda.model.Usuario;
import com.sydwear.tienda.repository.CarritoRepository;
import com.sydwear.tienda.repository.ProductoRepository;
import com.sydwear.tienda.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    @Value("${tienda.envio.coste:4.99}")
    private BigDecimal costeEnvio;

    @Value("${tienda.envio.gratis-desde:60.00}")
    private BigDecimal envioGratisDesde;

    @Value("${tienda.carrito.max-unidades-por-producto:10}")
    private int maxUnidades;

    public CarritoService(CarritoRepository carritoRepository,
                          ProductoRepository productoRepository,
                          UsuarioRepository usuarioRepository) {

        this.carritoRepository = carritoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private Usuario buscarUsuario(String email) {

        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private Producto buscarProducto(Long id) {

        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    @Transactional
    public Carrito obtenerCarrito(String email) {

        Usuario usuario = buscarUsuario(email);

        return carritoRepository.findByUsuarioId(usuario.getId())
                .orElseGet(() -> carritoRepository.save(
                        new Carrito(usuario, new ArrayList<>())
                ));
    }

    private void comprobarProducto(Producto producto, int cantidad) {

        if (cantidad <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cantidad incorrecta");
        }

        if (!producto.getActivo()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Producto retirado");
        }

        if (cantidad > maxUnidades) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Supera el maximo de unidades por producto");
        }

        if (cantidad > producto.getStock()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "No hay suficiente stock");
        }
    }

    @Transactional
    public Carrito agregar(String email, Long idProducto, int cantidad) {

        if (cantidad <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cantidad incorrecta");
        }

        Producto producto = buscarProducto(idProducto);
        Carrito carrito = obtenerCarrito(email);

        for (LineaCarrito linea : carrito.getLineas()) {

            if (linea.getProducto().getId().equals(idProducto)) {

                int nuevaCantidad = linea.getCantidad() + cantidad;

                comprobarProducto(producto, nuevaCantidad);

                linea.setCantidad(nuevaCantidad);

                return carritoRepository.save(carrito);
            }
        }

        comprobarProducto(producto, cantidad);

        LineaCarrito nuevaLinea = new LineaCarrito(producto, cantidad);
        nuevaLinea.setCarrito(carrito);

        carrito.getLineas().add(nuevaLinea);

        return carritoRepository.save(carrito);
    }

    @Transactional
    public Carrito modificar(String email, Long idProducto, int cantidad) {

        Carrito carrito = obtenerCarrito(email);

        for (LineaCarrito linea : carrito.getLineas()) {

            if (linea.getProducto().getId().equals(idProducto)) {

                comprobarProducto(linea.getProducto(), cantidad);

                linea.setCantidad(cantidad);

                return carritoRepository.save(carrito);
            }
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Producto no esta en el carrito");
    }

    @Transactional
    public Carrito eliminar(String email, Long idProducto) {

        Carrito carrito = obtenerCarrito(email);

        for (int i = 0; i < carrito.getLineas().size(); i++) {

            LineaCarrito linea = carrito.getLineas().get(i);

            if (linea.getProducto().getId().equals(idProducto)) {

                carrito.getLineas().remove(i);
                linea.setCarrito(null);

                return carritoRepository.save(carrito);
            }
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Producto no esta en el carrito");
    }

    @Transactional
    public Carrito vaciar(String email) {

        Carrito carrito = obtenerCarrito(email);

        for (LineaCarrito linea : carrito.getLineas()) {
            linea.setCarrito(null);
        }

        carrito.getLineas().clear();

        return carritoRepository.save(carrito);
    }

    @Transactional
    public BigDecimal total(String email) {

        Carrito carrito = obtenerCarrito(email);
        BigDecimal subtotal = BigDecimal.ZERO;

        for (LineaCarrito linea : carrito.getLineas()) {

            BigDecimal precioLinea = linea.getProducto().getPrecio()
                    .multiply(BigDecimal.valueOf(linea.getCantidad()));

            subtotal = subtotal.add(precioLinea);
        }

        return subtotal;
    }

    @Transactional
    public int numeroArticulos(String email) {

        Carrito carrito = obtenerCarrito(email);
        int cantidad = 0;

        for (LineaCarrito linea : carrito.getLineas()) {
            cantidad = cantidad + linea.getCantidad();
        }

        return cantidad;
    }

    public BigDecimal gastosEnvio(String email) {

        BigDecimal subtotal = total(email);

        if (subtotal.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        if (subtotal.compareTo(envioGratisDesde) >= 0) {
            return BigDecimal.ZERO;
        }

        return costeEnvio;
    }

    public BigDecimal faltaEnvioGratis(String email) {

        BigDecimal subtotal = total(email);

        if (subtotal.compareTo(envioGratisDesde) >= 0) {
            return BigDecimal.ZERO;
        }

        return envioGratisDesde.subtract(subtotal);
    }

    @Transactional
    public List<String> avisos(String email) {

        Carrito carrito = obtenerCarrito(email);
        List<String> avisos = new ArrayList<>();

        for (LineaCarrito linea : carrito.getLineas()) {

            Producto producto = linea.getProducto();

            if (!producto.getActivo()) {
                avisos.add("Producto retirado: " + producto.getNombre());
            }

            if (linea.getCantidad() > producto.getStock()) {
                avisos.add("Stock insuficiente: " + producto.getNombre());
            }

            if (linea.getCantidad() > maxUnidades) {
                avisos.add("Demasiadas unidades: " + producto.getNombre());
            }
        }

        return avisos;
    }
}

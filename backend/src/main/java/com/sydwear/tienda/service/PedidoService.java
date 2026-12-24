package com.sydwear.tienda.service;

import com.sydwear.tienda.model.Carrito;
import com.sydwear.tienda.model.EstadoPedido;
import com.sydwear.tienda.model.LineaCarrito;
import com.sydwear.tienda.model.LineaPedido;
import com.sydwear.tienda.model.Pedido;
import com.sydwear.tienda.model.Producto;
import com.sydwear.tienda.model.Usuario;

import com.sydwear.tienda.repository.PedidoRepository;
import com.sydwear.tienda.repository.ProductoRepository;
import com.sydwear.tienda.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CarritoService carritoService;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository,
                         CarritoService carritoService) {

        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.carritoService = carritoService;
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private Pedido buscarPedido(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }

    @Transactional
    public Pedido crear(String email) {

        Usuario usuario = buscarUsuario(email);
        Carrito carrito = carritoService.obtenerCarrito(email);

        if (carrito.getLineas().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El carrito esta vacio");
        }

        if (usuario.getDireccionEnvio() == null ||
                usuario.getDireccionEnvio().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Falta la direccion de envio");
        }

        List<String> avisos = carritoService.avisos(email);

        if (!avisos.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, String.join(", ", avisos));
        }

        for (LineaCarrito linea : carrito.getLineas()) {

            if (linea.getCantidad() <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Cantidad incorrecta");
            }

            Producto producto = linea.getProducto();

            if (!producto.getActivo()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Producto retirado: " + producto.getNombre());
            }

            if (linea.getCantidad() > producto.getStock()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente: " + producto.getNombre());
            }
        }

        BigDecimal subtotal = carritoService.total(email);
        BigDecimal gastosEnvio = carritoService.gastosEnvio(email);

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(EstadoPedido.PENDIENTE);
        pedido.setDireccionEnvio(usuario.getDireccionEnvio());
        pedido.setSubtotal(subtotal);
        pedido.setGastosEnvio(gastosEnvio);
        pedido.setTotal(subtotal.add(gastosEnvio));

        pedido = pedidoRepository.save(pedido);

        pedido.setCodigo("PED-" + pedido.getId());

        for (LineaCarrito linea : carrito.getLineas()) {

            Producto producto = linea.getProducto();
            int cantidad = linea.getCantidad();
            BigDecimal precio = producto.getPrecio();

            BigDecimal subtotalLinea = precio.multiply(
                    BigDecimal.valueOf(cantidad)
            );

            LineaPedido lineaPedido = new LineaPedido(
                    producto,
                    producto.getNombre(),
                    precio,
                    cantidad,
                    subtotalLinea
            );

            lineaPedido.setPedido(pedido);
            pedido.getLineas().add(lineaPedido);

            producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);
        }

        pedido = pedidoRepository.save(pedido);

        carritoService.vaciar(email);

        return pedido;
    }

    @Transactional(readOnly = true)
    public List<Pedido> misPedidos(String email) {
        return pedidoRepository.findByUsuarioEmailIgnoreCase(email);
    }

    @Transactional(readOnly = true)
    public List<Pedido> misPedidos(String email, EstadoPedido estado) {

        List<Pedido> resultado = new ArrayList<>();

        for (Pedido pedido : pedidoRepository.findByUsuarioEmailIgnoreCase(email)) {

            if (estado == null || pedido.getEstado() == estado) {
                resultado.add(pedido);
            }
        }

        return resultado;
    }

    @Transactional(readOnly = true)
    public Pedido miPedido(String email, Long id) {

        Pedido pedido = buscarPedido(id);

        if (!pedido.getUsuario().getEmail().equalsIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Pedido no encontrado");
        }

        return pedido;
    }

    @Transactional
    public Pedido cancelarMiPedido(String email, Long id) {

        Pedido pedido = miPedido(email, id);

        return cambiarEstado(pedido.getId(), EstadoPedido.CANCELADO);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Pedido> listar(EstadoPedido estado, LocalDate desde,
                               LocalDate hasta, String email) {

        List<Pedido> resultado = new ArrayList<>();

        for (Pedido pedido : pedidoRepository.findAll()) {

            if (estado != null && pedido.getEstado() != estado) {
                continue;
            }

            if (desde != null &&
                    pedido.getFecha().toLocalDate().isBefore(desde)) {
                continue;
            }

            if (hasta != null &&
                    pedido.getFecha().toLocalDate().isAfter(hasta)) {
                continue;
            }

            if (email != null && !email.isBlank() &&
                    !pedido.getUsuario().getEmail().equalsIgnoreCase(email)) {
                continue;
            }

            resultado.add(pedido);
        }

        return resultado;
    }

    @Transactional(readOnly = true)
    public Pedido detalleAdmin(Long id) {
        return buscarPedido(id);
    }

    @Transactional
    public Pedido cambiarEstado(Long id, EstadoPedido nuevoEstado) {

        Pedido pedido = buscarPedido(id);

        if (nuevoEstado == null ||
                !pedido.getEstado().puedeCambiarA(nuevoEstado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Cambio de estado no permitido");
        }

        if (nuevoEstado == EstadoPedido.CANCELADO) {

            for (LineaPedido linea : pedido.getLineas()) {

                Producto producto = linea.getProducto();

                producto.setStock(
                        producto.getStock() + linea.getCantidad()
                );

                productoRepository.save(producto);
            }
        }

        pedido.setEstado(nuevoEstado);

        return pedidoRepository.save(pedido);
    }
}

package com.sydwear.tienda.controller;

import com.sydwear.tienda.dto.EstadoPedidoDto;
import com.sydwear.tienda.dto.LineaPedidoDto;
import com.sydwear.tienda.dto.PedidoDto;

import com.sydwear.tienda.model.EstadoPedido;
import com.sydwear.tienda.model.LineaPedido;
import com.sydwear.tienda.model.Pedido;

import com.sydwear.tienda.service.PedidoService;
import com.sydwear.tienda.service.UsuarioActualService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
public class PedidoController {

    private final PedidoService servicio;
    private final UsuarioActualService usuarioActualService;

    public PedidoController(PedidoService servicio,
                            UsuarioActualService usuarioActualService) {
        this.servicio = servicio;
        this.usuarioActualService = usuarioActualService;
    }

    // Preparamos los datos del pedido para devolverlos
    private PedidoDto dto(Pedido pedido) {

        List<LineaPedidoDto> lineas = new ArrayList<>();

        for (LineaPedido linea : pedido.getLineas()) {

            lineas.add(new LineaPedidoDto(
                    linea.getProducto().getId(),
                    linea.getNombreProducto(),
                    linea.getPrecioUnitario(),
                    linea.getCantidad(),
                    linea.getSubtotal()
            ));
        }

        return new PedidoDto(
                pedido.getId(),
                pedido.getCodigo(),
                pedido.getFecha(),
                pedido.getEstado(),
                pedido.getDireccionEnvio(),
                pedido.getSubtotal(),
                pedido.getGastosEnvio(),
                pedido.getTotal(),
                lineas
        );
    }

    // Convertimos una lista de pedidos a DTO
    private List<PedidoDto> listaDto(List<Pedido> pedidos) {

        List<PedidoDto> resultado = new ArrayList<>();

        for (Pedido pedido : pedidos) {
            resultado.add(dto(pedido));
        }

        return resultado;
    }

    // Creamos un pedido con los productos del carrito
    @PostMapping("/api/pedidos")
    public ResponseEntity<PedidoDto> crear() {

        Pedido pedido = servicio.crear(usuarioActualService.emailUsuario());

        return ResponseEntity.status(HttpStatus.CREATED).body(dto(pedido));
    }

    // Consultamos nuestros pedidos y podemos filtrar por estado
    @GetMapping("/api/pedidos")
    public ResponseEntity<List<PedidoDto>> misPedidos(
            @RequestParam(required = false) EstadoPedido estado) {

        List<Pedido> pedidos = servicio.misPedidos(
                usuarioActualService.emailUsuario(), estado
        );

        return ResponseEntity.ok(listaDto(pedidos));
    }

    // Consultamos uno de nuestros pedidos
    @GetMapping("/api/pedidos/{id}")
    public ResponseEntity<PedidoDto> miPedido(@PathVariable Long id) {

        return ResponseEntity.ok(
                dto(servicio.miPedido(usuarioActualService.emailUsuario(), id))
        );
    }

    // Cancelamos uno de nuestros pedidos
    @PutMapping("/api/pedidos/{id}/cancelar")
    public ResponseEntity<PedidoDto> cancelarMiPedido(@PathVariable Long id) {

        return ResponseEntity.ok(
                dto(servicio.cancelarMiPedido(
                        usuarioActualService.emailUsuario(), id))
        );
    }

    // El administrador consulta los pedidos y puede filtrarlos
    @GetMapping("/api/admin/pedidos")
    public ResponseEntity<List<PedidoDto>> listarAdmin(
            @RequestParam(required = false) EstadoPedido estado,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String email) {

        List<Pedido> pedidos = servicio.listar(estado, desde, hasta, email);

        return ResponseEntity.ok(listaDto(pedidos));
    }

    // El administrador consulta un pedido
    @GetMapping("/api/admin/pedidos/{id}")
    public ResponseEntity<PedidoDto> detalleAdmin(@PathVariable Long id) {

        return ResponseEntity.ok(dto(servicio.detalleAdmin(id)));
    }

    // El administrador cambia el estado de un pedido
    @PutMapping("/api/admin/pedidos/{id}/estado")
    public ResponseEntity<PedidoDto> cambiarEstado(
            @PathVariable Long id,
            @RequestBody EstadoPedidoDto datos) {

        if (datos == null || datos.getEstado() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Falta el estado");
        }

        Pedido pedido = servicio.cambiarEstado(id, datos.getEstado());

        return ResponseEntity.ok(dto(pedido));
    }
}

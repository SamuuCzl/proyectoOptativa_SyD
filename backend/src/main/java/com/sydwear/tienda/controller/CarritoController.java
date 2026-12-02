package com.sydwear.tienda.controller;

import com.sydwear.tienda.dto.CarritoAgregarDto;
import com.sydwear.tienda.dto.CarritoCantidadDto;
import com.sydwear.tienda.dto.CarritoDto;
import com.sydwear.tienda.dto.LineaCarritoDto;

import com.sydwear.tienda.model.Carrito;
import com.sydwear.tienda.model.LineaCarrito;

import com.sydwear.tienda.service.CarritoService;
import com.sydwear.tienda.service.UsuarioActualService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final CarritoService servicio;
    private final UsuarioActualService usuarioActualService;

    public CarritoController(CarritoService servicio,
                             UsuarioActualService usuarioActualService) {
        this.servicio = servicio;
        this.usuarioActualService = usuarioActualService;
    }

    // Preparamos todos los datos del carrito
    private CarritoDto dto(Carrito carrito) {

        List<LineaCarritoDto> lineas = new ArrayList<>();

        for (LineaCarrito linea : carrito.getLineas()) {

            BigDecimal precio = linea.getProducto().getPrecio();

            BigDecimal subtotalLinea = precio.multiply(
                    BigDecimal.valueOf(linea.getCantidad())
            );

            lineas.add(new LineaCarritoDto(
                    linea.getProducto().getId(),
                    linea.getProducto().getNombre(),
                    linea.getCantidad(),
                    precio,
                    subtotalLinea
            ));
        }

        String email = carrito.getUsuario().getEmail();

        BigDecimal subtotal = servicio.total(email);
        BigDecimal gastosEnvio = servicio.gastosEnvio(email);
        BigDecimal total = subtotal.add(gastosEnvio);

        int numeroArticulos = servicio.numeroArticulos(email);

        BigDecimal faltaEnvioGratis = servicio.faltaEnvioGratis(email);

        List<String> avisos = servicio.avisos(email);

        return new CarritoDto(
                lineas,
                numeroArticulos,
                subtotal,
                gastosEnvio,
                total,
                faltaEnvioGratis,
                avisos
        );
    }

    // Mostramos nuestro carrito
    @GetMapping
    public ResponseEntity<CarritoDto> verCarrito() {

        Carrito carrito = servicio.obtenerCarrito(
                usuarioActualService.emailUsuario()
        );

        return ResponseEntity.ok(dto(carrito));
    }

    // Añadimos un producto al carrito
    @PostMapping("/lineas")
    public ResponseEntity<CarritoDto> agregar(
            @RequestBody CarritoAgregarDto datos) {

        if (datos == null || datos.getProductoId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Falta el producto");
        }

        Carrito carrito = servicio.agregar(
                usuarioActualService.emailUsuario(),
                datos.getProductoId(),
                datos.getCantidad()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(dto(carrito));
    }

    // Cambiamos la cantidad de un producto
    @PutMapping("/lineas/{id}")
    public ResponseEntity<CarritoDto> modificar(
            @PathVariable Long id,
            @RequestBody CarritoCantidadDto datos) {

        if (datos == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Falta la cantidad");
        }

        Carrito carrito = servicio.modificar(
                usuarioActualService.emailUsuario(),
                id,
                datos.getCantidad()
        );

        return ResponseEntity.ok(dto(carrito));
    }

    // Quitamos un producto del carrito
    @DeleteMapping("/lineas/{id}")
    public ResponseEntity<CarritoDto> eliminar(@PathVariable Long id) {

        Carrito carrito = servicio.eliminar(
                usuarioActualService.emailUsuario(), id
        );

        return ResponseEntity.ok(dto(carrito));
    }

    // Vaciamos el carrito completo
    @DeleteMapping
    public ResponseEntity<CarritoDto> vaciar() {

        Carrito carrito = servicio.vaciar(
                usuarioActualService.emailUsuario()
        );

        return ResponseEntity.ok(dto(carrito));
    }
}

package com.sydwear.tienda.controller;

import com.sydwear.tienda.dto.EstadisticasDto;
import com.sydwear.tienda.service.EstadisticasService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/estadisticas")
public class EstadisticasController {

    @Autowired
    private EstadisticasService estadisticasService;

    @GetMapping
    public ResponseEntity<EstadisticasDto> obtenerEstadisticas() {

        EstadisticasDto estadisticas =
                estadisticasService.obtenerEstadisticas();

        return ResponseEntity.ok(estadisticas);
    }
}
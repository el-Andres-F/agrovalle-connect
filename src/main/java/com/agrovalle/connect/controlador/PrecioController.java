package com.agrovalle.connect.controlador;

import com.agrovalle.connect.dto.PrecioPromedioResponse;
import com.agrovalle.connect.servicio.PrecioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Adaptador REST de la consulta pública de precios promedio HU-03. */
@RestController
@RequestMapping("/api/v1/precios")
public class PrecioController {

    private final PrecioService precioService;

    public PrecioController(PrecioService precioService) {
        this.precioService = precioService;
    }

    @GetMapping("/promedio")
    public PrecioPromedioResponse promedio(@RequestParam String producto) {
        return precioService.calcularPromedio(producto);
    }
}

package com.agrovalle.connect.dto;

import java.math.BigDecimal;
import java.util.List;

/** Safe order representation containing only the products and amount for one seller. */
public record PedidoVendedorResponse(
        String referencia,
        BigDecimal total,
        String estado,
        String comprador,
        List<Detalle> detalles) {

    public record Detalle(String nombreProducto, Integer cantidad) {
    }
}

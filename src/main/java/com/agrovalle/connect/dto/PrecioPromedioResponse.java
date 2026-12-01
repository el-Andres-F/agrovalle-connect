package com.agrovalle.connect.dto;

import java.math.BigDecimal;

/** Precio promedio de un producto calculado sobre las ofertas publicadas (HU-03). */
public record PrecioPromedioResponse(String producto, BigDecimal precioPromedio, int muestras, String moneda) {
}

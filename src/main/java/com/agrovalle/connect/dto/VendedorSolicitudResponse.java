package com.agrovalle.connect.dto;

public record VendedorSolicitudResponse(
        Long id,
        String nombre,
        String apellido,
        String correo,
        String telefono,
        String nombreTienda,
        String ubicacionTienda) {
}

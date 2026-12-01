package com.agrovalle.connect.dto;

/**
 * Cuerpo del registro.
 * PRODUCTOR usa nombre, ubicacion y cedula (HU-01).
 * COMPRADOR usa nombre, apellido, correo, telefono y contrasena (HU-06).
 * VENDEDOR usa nombre, apellido, correo, telefono, contrasena, ubicacion (ubicacion_tienda) y nombreTienda.
 */
public record RegistroRequest(
        TipoUsuario tipo,
        String nombre,
        String ubicacion,
        String cedula,
        String correo,
        String telefono,
        String contrasena,
        String apellido,
        String contacto,
        String nombreTienda) {
}

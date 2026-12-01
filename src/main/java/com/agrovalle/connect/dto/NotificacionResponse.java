package com.agrovalle.connect.dto;

/** Representación pública de una notificación de pedido. */
public record NotificacionResponse(String referenciaPedido, String mensaje, String fechaCreacion) {
}

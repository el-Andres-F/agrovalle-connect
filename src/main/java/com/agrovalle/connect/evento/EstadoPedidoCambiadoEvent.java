package com.agrovalle.connect.evento;

/** Evento de dominio Observer, HU-14: se publica cuando un pedido cambia de estado. */
public record EstadoPedidoCambiadoEvent(String referencia, Long compradorId, String estadoAnterior,
        String estadoNuevo) {
}

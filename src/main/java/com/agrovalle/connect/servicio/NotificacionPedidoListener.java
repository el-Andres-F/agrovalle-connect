package com.agrovalle.connect.servicio;

import com.agrovalle.connect.evento.EstadoPedidoCambiadoEvent;
import com.agrovalle.connect.modelo.Notificacion;
import com.agrovalle.connect.repositorio.NotificacionRepository;
import java.time.LocalDateTime;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Observer concreto: reacciona al cambio de estado de un pedido y registra la notificación (HU-14). */
@Component
public class NotificacionPedidoListener {

    private final NotificacionRepository notificacionRepository;

    public NotificacionPedidoListener(NotificacionRepository notificacionRepository) {
        this.notificacionRepository = notificacionRepository;
    }

    @EventListener
    public void alCambiarEstado(EstadoPedidoCambiadoEvent evento) {
        String mensaje = "Tu pedido " + evento.referencia() + " cambió de " + evento.estadoAnterior()
                + " a " + evento.estadoNuevo() + ".";
        notificacionRepository.save(
                new Notificacion(evento.compradorId(), evento.referencia(), mensaje, LocalDateTime.now()));
    }
}

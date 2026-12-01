package com.agrovalle.connect.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

import com.agrovalle.connect.evento.EstadoPedidoCambiadoEvent;
import com.agrovalle.connect.modelo.Notificacion;
import com.agrovalle.connect.repositorio.NotificacionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificacionPedidoListenerTest {

    @Mock
    private NotificacionRepository notificacionRepository;

    @InjectMocks
    private NotificacionPedidoListener listener;

    @Test
    void alCambiarEstadoGuardaUnaNotificacionParaElComprador() {
        listener.alCambiarEstado(new EstadoPedidoCambiadoEvent("AV-9", 4L, "PAGO_INICIADO", "LISTO_PARA_DESPACHO"));

        ArgumentCaptor<Notificacion> captor = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificacionRepository).save(captor.capture());
        assertEquals(4L, captor.getValue().getCompradorId());
        assertEquals("AV-9", captor.getValue().getReferenciaPedido());
        assertTrue(captor.getValue().getMensaje().contains("LISTO_PARA_DESPACHO"));
    }
}

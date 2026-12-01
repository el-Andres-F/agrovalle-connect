package com.agrovalle.connect.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agrovalle.connect.dto.PedidoResponse;
import com.agrovalle.connect.modelo.Comprador;
import com.agrovalle.connect.modelo.Pedido;
import com.agrovalle.connect.repositorio.PedidoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Test
    void listarPorCompradorConviertePedidosEnRespuestas() {
        Comprador comprador = org.mockito.Mockito.mock(Comprador.class);
        LocalDateTime fecha = LocalDateTime.of(2026, 11, 20, 10, 0);
        Pedido pedido = new Pedido("AV-1", comprador, BigDecimal.TEN, "PAGO_INICIADO", fecha, null);
        when(pedidoRepository.findByCompradorIdOrderByFechaCreacionDesc(7L)).thenReturn(List.of(pedido));

        List<PedidoResponse> respuestas = new PedidoService(pedidoRepository).listarPorComprador(7L);

        assertEquals(1, respuestas.size());
        PedidoResponse respuesta = respuestas.get(0);
        assertEquals("AV-1", respuesta.referencia());
        assertEquals(BigDecimal.TEN, respuesta.total());
        assertEquals("PAGO_INICIADO", respuesta.estado());
        assertEquals(fecha.toString(), respuesta.fechaCreacion());
        assertEquals("", respuesta.detalle());
        verify(pedidoRepository).findByCompradorIdOrderByFechaCreacionDesc(7L);
    }

    @Test
    void listarPorCompradorSinPedidosDevuelveListaVacia() {
        when(pedidoRepository.findByCompradorIdOrderByFechaCreacionDesc(7L)).thenReturn(List.of());

        List<PedidoResponse> respuestas = new PedidoService(pedidoRepository).listarPorComprador(7L);

        assertTrue(respuestas.isEmpty());
        verify(pedidoRepository).findByCompradorIdOrderByFechaCreacionDesc(7L);
    }
}

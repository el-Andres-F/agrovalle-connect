package com.agrovalle.connect.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agrovalle.connect.modelo.Comprador;
import com.agrovalle.connect.modelo.Pedido;
import com.agrovalle.connect.modelo.PedidoDetalle;
import com.agrovalle.connect.modelo.Producto;
import com.agrovalle.connect.repositorio.PedidoRepository;
import com.agrovalle.connect.repositorio.ProductoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PagoInventarioServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProductoRepository productoRepository;

    private PagoInventarioService pagoInventarioService;
    private Pedido pedido;
    private Producto producto;

    @BeforeEach
    void preparar() {
        pagoInventarioService = new PagoInventarioService(pedidoRepository, productoRepository);
        Comprador comprador = org.mockito.Mockito.mock(Comprador.class);
        when(comprador.getId()).thenReturn(15L);
        pedido = new Pedido("AV-1", comprador, new BigDecimal("2500.00"), "PAGO_INICIADO",
                LocalDateTime.now(), null);
        producto = new Producto();
        producto.setId(9L);
        producto.setNombre("Mango");
        producto.setCantidad(8);
        pedido.agregarDetalle(new PedidoDetalle(producto, 3, new BigDecimal("2500.00")));
        when(pedidoRepository.findByReferenciaForUpdate("AV-1")).thenReturn(Optional.of(pedido));
    }

    @Test
    void descuentaInventarioSoloAlConfirmarsePagoAprobado() {
        when(productoRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(producto));

        var respuesta = pagoInventarioService.aplicarConfirmacion(
                new TransaccionWompi("tx-1", "APPROVED", "AV-1", 250000, "COP"), 15L);

        assertEquals(5, producto.getCantidad());
        assertEquals("PAGADO", pedido.getEstado());
        assertEquals("Pago confirmado y existencias actualizadas.", respuesta.mensaje());
        verify(productoRepository).findByIdForUpdate(9L);
        verify(productoRepository).save(producto);
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void pagoPendienteNoDescuentaInventario() {
        var respuesta = pagoInventarioService.aplicarConfirmacion(
                new TransaccionWompi("tx-1", "PENDING", "AV-1", 250000, "COP"), 15L);

        assertEquals(8, producto.getCantidad());
        assertEquals("PAGO_INICIADO", pedido.getEstado());
        assertEquals("El pago sigue pendiente. No se descontaron unidades.", respuesta.mensaje());
        verify(productoRepository, never()).findByIdForUpdate(9L);
    }

    @Test
    void confirmacionRepetidaNoDescuentaDosVeces() {
        pedido.setEstado("PAGADO");

        pagoInventarioService.aplicarConfirmacion(
                new TransaccionWompi("tx-1", "APPROVED", "AV-1", 250000, "COP"), 15L);

        assertEquals(8, producto.getCantidad());
        verify(productoRepository, never()).findByIdForUpdate(9L);
    }

    @Test
    void pagoDeOtraCuentaNoPuedeActualizarPedido() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> pagoInventarioService.aplicarConfirmacion(
                        new TransaccionWompi("tx-1", "APPROVED", "AV-1", 250000, "COP"), 99L));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verify(productoRepository, never()).findByIdForUpdate(9L);
    }

    @Test
    void rechazaMontoQueNoCoincideConElPedido() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> pagoInventarioService.aplicarConfirmacion(
                        new TransaccionWompi("tx-1", "APPROVED", "AV-1", 100000, "COP"), 15L));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(productoRepository, never()).findByIdForUpdate(9L);
    }
}

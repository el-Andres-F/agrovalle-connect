package com.agrovalle.connect.controlador;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.agrovalle.connect.dto.SolicitudPagoPse;
import com.agrovalle.connect.servicio.PagoInventarioService;
import com.agrovalle.connect.servicio.PagoPseService;
import com.agrovalle.connect.servicio.TransaccionWompi;
import com.agrovalle.connect.servicio.WompiTransactionGateway;
import com.agrovalle.connect.repositorio.VendedorRepository;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PagoPseControllerTest {

    @Mock
    private PagoPseService pagoPseService;

    @Mock
    private WompiTransactionGateway wompiTransactionGateway;

    @Mock
    private PagoInventarioService pagoInventarioService;

    @Mock
    private VendedorRepository vendedorRepository;

    @InjectMocks
    private PagoPseController pagoPseController;

    @Test
    void vendedorAutenticadoPuedeSolicitarElPago() {
        HttpSession session = mock(HttpSession.class);
        SolicitudPagoPse solicitud = new SolicitudPagoPse(
                List.of(new SolicitudPagoPse.Item(5L, 1)), null);
        when(session.getAttribute("tipoUsuario")).thenReturn("VENDEDOR");
        when(session.getAttribute("usuarioId")).thenReturn(8L);

        pagoPseController.iniciarPago(solicitud, session);

        verify(pagoPseService).iniciarComoVendedor(solicitud, 8L);
    }

    @Test
    void adminNoPuedeComprarDesdeElCheckout() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("tipoUsuario")).thenReturn("ADMIN");

        assertThrows(ResponseStatusException.class,
                () -> pagoPseController.iniciarPago(new SolicitudPagoPse(List.of(), null), session));

        verifyNoInteractions(pagoPseService);
    }

    @Test
    void confirmaPagoConsultandoWompiAntesDeActualizarInventario() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("tipoUsuario")).thenReturn("COMPRADOR");
        when(session.getAttribute("usuarioId")).thenReturn(15L);
        TransaccionWompi transaccion = new TransaccionWompi("tx-1", "APPROVED", "AV-1", 250000, "COP");
        when(wompiTransactionGateway.consultar("tx-1")).thenReturn(transaccion);
        when(pagoInventarioService.aplicarConfirmacion(transaccion, 15L))
                .thenReturn(new com.agrovalle.connect.dto.ConfirmacionPagoResponse(
                        "AV-1", "PAGADO", "Pago confirmado y existencias actualizadas."));

        pagoPseController.confirmarPago(new com.agrovalle.connect.dto.ConfirmarPagoRequest("tx-1"), session);

        verify(wompiTransactionGateway).consultar("tx-1");
        verify(pagoInventarioService).aplicarConfirmacion(transaccion, 15L);
    }
}

package com.agrovalle.connect.controlador;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.agrovalle.connect.modelo.Comprador;
import com.agrovalle.connect.modelo.Vendedor;
import com.agrovalle.connect.repositorio.VendedorRepository;
import com.agrovalle.connect.servicio.PedidoService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    @Mock
    private PedidoService pedidoService;

    @Mock
    private VendedorRepository vendedorRepository;

    @InjectMocks
    private PedidoController pedidoController;

    @Test
    void vendedorConsultaElHistorialDeSuPerfilCompradorAsociado() {
        HttpSession session = mock(HttpSession.class);
        Comprador comprador = mock(Comprador.class);
        Vendedor vendedor = mock(Vendedor.class);
        when(session.getAttribute("tipoUsuario")).thenReturn("VENDEDOR");
        when(session.getAttribute("usuarioId")).thenReturn(8L);
        when(vendedorRepository.findByIdAndActivoTrue(8L)).thenReturn(Optional.of(vendedor));
        when(vendedor.getComprador()).thenReturn(comprador);
        when(comprador.getId()).thenReturn(21L);
        when(pedidoService.listarPorComprador(21L)).thenReturn(List.of());

        assertTrue(pedidoController.misPedidos(session).isEmpty());

        verify(pedidoService).listarPorComprador(21L);
    }

    @Test
    void vendedorSinComprasAunRecibeHistorialVacio() {
        HttpSession session = mock(HttpSession.class);
        Vendedor vendedor = mock(Vendedor.class);
        when(session.getAttribute("tipoUsuario")).thenReturn("VENDEDOR");
        when(session.getAttribute("usuarioId")).thenReturn(8L);
        when(vendedorRepository.findByIdAndActivoTrue(8L)).thenReturn(Optional.of(vendedor));

        assertTrue(pedidoController.misPedidos(session).isEmpty());

        verifyNoInteractions(pedidoService);
    }

    @Test
    void otrosRolesNoPuedenVerHistorialDeCompras() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("tipoUsuario")).thenReturn("ADMIN");

        org.junit.jupiter.api.Assertions.assertThrows(ResponseStatusException.class,
                () -> pedidoController.misPedidos(session));

        verifyNoInteractions(pedidoService, vendedorRepository);
    }
}

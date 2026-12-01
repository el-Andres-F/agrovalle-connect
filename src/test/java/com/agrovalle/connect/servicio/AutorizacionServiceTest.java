package com.agrovalle.connect.servicio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class AutorizacionServiceTest {

    private final AutorizacionService autorizacionService = new AutorizacionService();

    @Test
    void exigirVendedorPermiteAdministradorParaEntrarAlPanel() {
        HttpSession session = sessionConTipo("ADMIN");

        assertDoesNotThrow(() -> autorizacionService.exigirVendedor(session));
    }

    @Test
    void exigirVendedorOperativoNoPermiteAdministrador() {
        HttpSession session = sessionConTipo("ADMIN");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> autorizacionService.exigirVendedorOperativo(session));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    }

    @Test
    void exigirVendedorRechazaComprador() {
        HttpSession session = sessionConTipo("COMPRADOR");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> autorizacionService.exigirVendedor(session));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    }

    private HttpSession sessionConTipo(String tipo) {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("tipoUsuario")).thenReturn(tipo);
        return session;
    }
}

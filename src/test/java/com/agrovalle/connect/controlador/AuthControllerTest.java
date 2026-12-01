package com.agrovalle.connect.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.agrovalle.connect.dto.RegistroRequest;
import com.agrovalle.connect.dto.RegistroResponse;
import com.agrovalle.connect.dto.TipoUsuario;
import com.agrovalle.connect.servicio.AutenticacionService;
import com.agrovalle.connect.servicio.RegistroService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private RegistroService registroService;

    @Mock
    private AutenticacionService autenticacionService;

    @InjectMocks
    private AuthController authController;

    @Test
    void registroPublicoAceptaSolicitudDeVendedor() {
        RegistroRequest solicitud = new RegistroRequest(TipoUsuario.VENDEDOR, "Maria", "Palmira",
                null, "maria@example.com", "3001234567", "segura123", "Lopez", null, "Tienda Maria");

        var respuesta = authController.register(solicitud);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        verify(registroService).registrar(solicitud);
    }

    @Test
    void registroPublicoSigueBloqueandoCuentasAdmin() {
        RegistroRequest solicitud = new RegistroRequest(TipoUsuario.ADMIN, "Admin", null,
                null, null, null, null, null, null, null);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> authController.register(solicitud));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verifyNoInteractions(registroService);
    }
}

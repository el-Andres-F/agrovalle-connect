package com.agrovalle.connect.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.agrovalle.connect.servicio.AutorizacionService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.http.HttpStatus;

class VendedorPageControllerTest {

    private final VendedorPageController controller = new VendedorPageController(new AutorizacionService());

    @Test
    void administradorPuedeAbrirElPanelVendedor() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("tipoUsuario", "ADMIN");

        var respuesta = controller.panelVendedor(session);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
    }

    @Test
    void usuarioSinRolAutorizadoEsEnviadoAlInicioDeSesion() throws Exception {
        var respuesta = controller.panelVendedor(null);

        assertEquals(HttpStatus.SEE_OTHER, respuesta.getStatusCode());
        assertEquals("/vendedor/index.html?next=%2Fvendedor%2Fpanel.html",
                respuesta.getHeaders().getLocation().toString());
    }

    @Test
    void rutaAntiguaDeVendedorRedirigeAlAcceso() {
        assertEquals("redirect:/vendedor/index.html", controller.accesoVendedor());
    }
}

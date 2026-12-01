package com.agrovalle.connect.servicio;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AutorizacionService {

    public void exigirAdministrador(HttpSession session) {
        if (session == null || !"ADMIN".equals(session.getAttribute("tipoUsuario"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Se requiere una sesión de administrador.");
        }
    }

    public void exigirVendedor(HttpSession session) {
        String tipo = session == null ? null : (String) session.getAttribute("tipoUsuario");
        if (!"VENDEDOR".equals(tipo) && !"ADMIN".equals(tipo)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Se requiere una sesión de vendedor o administrador.");
        }
    }

    public void exigirVendedorOperativo(HttpSession session) {
        if (session == null || !"VENDEDOR".equals(session.getAttribute("tipoUsuario"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Las operaciones del panel requieren una sesión de vendedor.");
        }
    }

    public void exigirComprador(HttpSession session) {
        if (session == null || !"COMPRADOR".equals(session.getAttribute("tipoUsuario"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Se requiere una sesión de comprador.");
        }
    }
}

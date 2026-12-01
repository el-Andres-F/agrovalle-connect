package com.agrovalle.connect.controlador;

import com.agrovalle.connect.dto.PedidoResponse;
import com.agrovalle.connect.modelo.Vendedor;
import com.agrovalle.connect.repositorio.VendedorRepository;
import com.agrovalle.connect.servicio.PedidoService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {
    private final PedidoService pedidoService;

    private final VendedorRepository vendedorRepository;

    public PedidoController(PedidoService pedidoService, VendedorRepository vendedorRepository) {
        this.pedidoService = pedidoService;
        this.vendedorRepository = vendedorRepository;
    }

    @GetMapping("/mios")
    public List<PedidoResponse> misPedidos(HttpSession session) {
        if (session == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Inicia sesión como comprador o vendedor para consultar tus pedidos.");
        }
        String tipo = (String) session.getAttribute("tipoUsuario");
        Long compradorId;
        if ("VENDEDOR".equals(tipo)) {
            Long vendedorId = (Long) session.getAttribute("usuarioId");
            Vendedor vendedor = vendedorRepository.findByIdAndActivoTrue(vendedorId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                            "La cuenta de vendedor no está activa."));
            if (vendedor.getComprador() == null) {
                return List.of();
            }
            compradorId = vendedor.getComprador().getId();
        } else if ("COMPRADOR".equals(tipo)) {
            compradorId = (Long) session.getAttribute("usuarioId");
        } else {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Inicia sesión como comprador o vendedor para consultar tus pedidos.");
        }
        return pedidoService.listarPorComprador(compradorId);
    }
}

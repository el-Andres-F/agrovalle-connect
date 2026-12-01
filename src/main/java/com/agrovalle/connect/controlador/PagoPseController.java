package com.agrovalle.connect.controlador;

import com.agrovalle.connect.dto.PagoPseResponse;
import com.agrovalle.connect.dto.ConfirmarPagoRequest;
import com.agrovalle.connect.dto.ConfirmacionPagoResponse;
import com.agrovalle.connect.dto.SolicitudPagoPse;
import com.agrovalle.connect.modelo.Vendedor;
import com.agrovalle.connect.repositorio.VendedorRepository;
import com.agrovalle.connect.servicio.PagoInventarioService;
import com.agrovalle.connect.servicio.PagoPseService;
import com.agrovalle.connect.servicio.TransaccionWompi;
import com.agrovalle.connect.servicio.WompiTransactionGateway;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PagoPseController {

    private final PagoPseService pagoPseService;

    private final WompiTransactionGateway wompiTransactionGateway;

    private final PagoInventarioService pagoInventarioService;

    private final VendedorRepository vendedorRepository;

    public PagoPseController(PagoPseService pagoPseService,
            WompiTransactionGateway wompiTransactionGateway,
            PagoInventarioService pagoInventarioService,
            VendedorRepository vendedorRepository) {
        this.pagoPseService = pagoPseService;
        this.wompiTransactionGateway = wompiTransactionGateway;
        this.pagoInventarioService = pagoInventarioService;
        this.vendedorRepository = vendedorRepository;
    }

    @PostMapping("/api/v1/pagos/pse")
    public PagoPseResponse iniciarPago(@RequestBody SolicitudPagoPse solicitud, HttpSession session) {
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Inicia sesión como cliente para pagar.");
        }
        String tipo = (String) session.getAttribute("tipoUsuario");
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        if ("VENDEDOR".equals(tipo)) {
            return pagoPseService.iniciarComoVendedor(solicitud, usuarioId);
        }
        if ("COMPRADOR".equals(tipo)) {
            return pagoPseService.iniciar(solicitud, usuarioId);
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                "Inicia sesión como cliente o vendedor para pagar.");
    }

    @PostMapping("/api/v1/pagos/pse/confirmacion")
    public ConfirmacionPagoResponse confirmarPago(@RequestBody ConfirmarPagoRequest solicitud, HttpSession session) {
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Inicia sesión para confirmar el pago de tu pedido.");
        }
        if (solicitud == null || solicitud.transaccionId() == null || solicitud.transaccionId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El identificador de transacción es obligatorio.");
        }
        Long compradorId = resolverCompradorId(session);
        TransaccionWompi transaccion = wompiTransactionGateway.consultar(solicitud.transaccionId().trim());
        return pagoInventarioService.aplicarConfirmacion(transaccion, compradorId);
    }

    private Long resolverCompradorId(HttpSession session) {
        String tipo = (String) session.getAttribute("tipoUsuario");
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        if ("COMPRADOR".equals(tipo)) {
            return usuarioId;
        }
        if ("VENDEDOR".equals(tipo)) {
            Vendedor vendedor = vendedorRepository.findByIdAndActivoTrue(usuarioId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                            "La cuenta de vendedor no está activa."));
            if (vendedor.getComprador() == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se encontró el perfil de compra de esta cuenta.");
            }
            return vendedor.getComprador().getId();
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                "Inicia sesión como comprador o vendedor para confirmar el pago.");
    }
}

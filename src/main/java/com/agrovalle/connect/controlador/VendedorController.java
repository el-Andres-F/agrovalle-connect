package com.agrovalle.connect.controlador;

import com.agrovalle.connect.dto.ProductoRequest;
import com.agrovalle.connect.dto.PedidoVendedorResponse;
import com.agrovalle.connect.modelo.Producto;
import com.agrovalle.connect.servicio.AutorizacionService;
import com.agrovalle.connect.servicio.VendedorService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/vendedor")
public class VendedorController {

    private final VendedorService vendedorService;

    private final AutorizacionService autorizacionService;

    public VendedorController(VendedorService vendedorService, AutorizacionService autorizacionService) {
        this.vendedorService = vendedorService;
        this.autorizacionService = autorizacionService;
    }

    @GetMapping("/resumen")
    public VendedorService.ResumenVendedor resumen(HttpSession session) {
        autorizacionService.exigirVendedorOperativo(session);
        Long vendedorId = (Long) session.getAttribute("usuarioId");
        return vendedorService.resumen(vendedorId);
    }

    @GetMapping("/productos")
    public List<Producto> obtenerProductos(HttpSession session) {
        autorizacionService.exigirVendedorOperativo(session);
        Long vendedorId = (Long) session.getAttribute("usuarioId");
        return vendedorService.obtenerProductos(vendedorId);
    }

    @GetMapping("/pedidos")
    public List<PedidoVendedorResponse> obtenerPedidos(HttpSession session) {
        autorizacionService.exigirVendedorOperativo(session);
        Long vendedorId = (Long) session.getAttribute("usuarioId");
        return vendedorService.obtenerPedidos(vendedorId);
    }

    @PostMapping("/productos")
    public ResponseEntity<Producto> crearProducto(@Valid @RequestBody ProductoRequest solicitud,
            HttpSession session) {
        autorizacionService.exigirVendedorOperativo(session);
        Long vendedorId = (Long) session.getAttribute("usuarioId");
        Producto producto = vendedorService.crearProducto(vendedorId, solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(producto);
    }
}
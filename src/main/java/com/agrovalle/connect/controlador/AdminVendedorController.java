package com.agrovalle.connect.controlador;

import com.agrovalle.connect.dto.VendedorSolicitudResponse;
import com.agrovalle.connect.servicio.AdminVendedorService;
import com.agrovalle.connect.servicio.AutorizacionService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/vendedores")
public class AdminVendedorController {

    private final AdminVendedorService adminVendedorService;

    private final AutorizacionService autorizacionService;

    public AdminVendedorController(AdminVendedorService adminVendedorService,
            AutorizacionService autorizacionService) {
        this.adminVendedorService = adminVendedorService;
        this.autorizacionService = autorizacionService;
    }

    @GetMapping("/pendientes")
    public List<VendedorSolicitudResponse> listarPendientes(HttpSession session) {
        autorizacionService.exigirAdministrador(session);
        return adminVendedorService.listarPendientes();
    }

    @PostMapping("/{vendedorId}/aprobar")
    public VendedorSolicitudResponse aprobar(@PathVariable Long vendedorId, HttpSession session) {
        autorizacionService.exigirAdministrador(session);
        return adminVendedorService.aprobar(vendedorId);
    }

    @PostMapping("/{vendedorId}/rechazar")
    public ResponseEntity<Void> rechazar(@PathVariable Long vendedorId, HttpSession session) {
        autorizacionService.exigirAdministrador(session);
        adminVendedorService.rechazar(vendedorId);
        return ResponseEntity.noContent().build();
    }
}

package com.agrovalle.connect.controlador;

import com.agrovalle.connect.servicio.AutorizacionService;
import com.agrovalle.connect.servicio.ProductoImagenService;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
public class ProductoImagenController {

    private final ProductoImagenService productoImagenService;

    private final AutorizacionService autorizacionService;

    public ProductoImagenController(ProductoImagenService productoImagenService,
            AutorizacionService autorizacionService) {
        this.productoImagenService = productoImagenService;
        this.autorizacionService = autorizacionService;
    }

    @PostMapping(value = "/productos/{productoId}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> actualizarImagenAdmin(@PathVariable Long productoId,
            @RequestPart("imagen") MultipartFile imagen, HttpSession session) {
        autorizacionService.exigirAdministrador(session);
        productoImagenService.actualizarParaAdministrador(productoId, imagen);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/vendedor/productos/{productoId}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> actualizarImagenVendedor(@PathVariable Long productoId,
            @RequestPart("imagen") MultipartFile imagen, HttpSession session) {
        autorizacionService.exigirVendedorOperativo(session);
        Long vendedorId = (Long) session.getAttribute("usuarioId");
        productoImagenService.actualizarParaVendedor(productoId, vendedorId, imagen);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/productos/imagenes/{nombreArchivo}")
    public ResponseEntity<Resource> obtenerImagen(@PathVariable String nombreArchivo) {
        Resource imagen = productoImagenService.obtener(nombreArchivo);
        return ResponseEntity.ok()
                .contentType(productoImagenService.tipoContenido(nombreArchivo))
                .cacheControl(CacheControl.maxAge(java.time.Duration.ofDays(30)).cachePublic())
                .body(imagen);
    }
}

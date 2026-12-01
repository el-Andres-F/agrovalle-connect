package com.agrovalle.connect.controlador;

import com.agrovalle.connect.servicio.AutorizacionService;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class VendedorPageController {

    private final AutorizacionService autorizacionService;

    public VendedorPageController(AutorizacionService autorizacionService) {
        this.autorizacionService = autorizacionService;
    }

    @GetMapping("/vendedor/")
    public String accesoVendedor() {
        return "redirect:/vendedor/index.html";
    }

    @GetMapping(value = "/vendedor/panel.html", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<?> panelVendedor(HttpSession session) throws IOException {
        try {
            autorizacionService.exigirVendedor(session);
        } catch (ResponseStatusException exception) {
            return ResponseEntity.status(HttpStatus.SEE_OTHER)
                    .location(URI.create("/vendedor/index.html?next=%2Fvendedor%2Fpanel.html"))
                    .build();
        }
        String page = new ClassPathResource("static/vendedor/panel.html")
                .getContentAsString(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_HTML_VALUE)
                .body(page);
    }
}

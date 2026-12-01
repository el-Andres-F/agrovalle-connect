package com.agrovalle.connect.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agrovalle.connect.modelo.Vendedor;
import com.agrovalle.connect.repositorio.VendedorRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AdminVendedorServiceTest {

    @Mock
    private VendedorRepository vendedorRepository;

    @InjectMocks
    private AdminVendedorService adminVendedorService;

    @Test
    void aprobarActivaLaCuentaPendiente() {
        Vendedor vendedor = vendedorPendiente();
        when(vendedorRepository.findById(17L)).thenReturn(Optional.of(vendedor));
        when(vendedorRepository.save(vendedor)).thenReturn(vendedor);

        var respuesta = adminVendedorService.aprobar(17L);

        assertEquals(Boolean.TRUE, vendedor.getActivo());
        assertEquals("Tienda Maria", respuesta.nombreTienda());
        verify(vendedorRepository).save(vendedor);
    }

    @Test
    void aprobarCuentaInexistenteResponde404() {
        when(vendedorRepository.findById(17L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> adminVendedorService.aprobar(17L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void rechazarSolicitudPendienteLaElimina() {
        Vendedor vendedor = vendedorPendiente();
        when(vendedorRepository.findById(17L)).thenReturn(Optional.of(vendedor));

        adminVendedorService.rechazar(17L);

        verify(vendedorRepository).delete(vendedor);
    }

    @Test
    void rechazarCuentaYaAprobadaResponde409SinEliminarla() {
        Vendedor vendedor = vendedorPendiente();
        vendedor.setActivo(true);
        when(vendedorRepository.findById(17L)).thenReturn(Optional.of(vendedor));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> adminVendedorService.rechazar(17L));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(vendedorRepository, never()).delete(vendedor);
    }

    private Vendedor vendedorPendiente() {
        Vendedor vendedor = new Vendedor();
        vendedor.setId(17L);
        vendedor.setNombre("Maria");
        vendedor.setApellido("Lopez");
        vendedor.setCorreo("maria@example.com");
        vendedor.setTelefono("3001234567");
        vendedor.setNombreTienda("Tienda Maria");
        vendedor.setActivo(false);
        return vendedor;
    }
}

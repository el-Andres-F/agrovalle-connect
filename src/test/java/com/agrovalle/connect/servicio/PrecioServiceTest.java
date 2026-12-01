package com.agrovalle.connect.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.agrovalle.connect.dto.PrecioPromedioResponse;
import com.agrovalle.connect.modelo.Producto;
import com.agrovalle.connect.repositorio.ProductoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PrecioServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private PrecioService precioService;

    private Producto conPrecio(Double precio) {
        Producto producto = new Producto();
        producto.setNombre("Cafe");
        producto.setPrecio(precio);
        return producto;
    }

    @Test
    void calcularPromedioIgnoraPreciosNulosYRedondeaADosDecimales() {
        when(productoRepository.findByNombreIgnoreCase("Cafe"))
                .thenReturn(List.of(conPrecio(2_000.0), conPrecio(3_000.0), conPrecio(null)));

        PrecioPromedioResponse respuesta = precioService.calcularPromedio(" Cafe ");

        assertEquals(new BigDecimal("2500.00"), respuesta.precioPromedio());
        assertEquals(2, respuesta.muestras());
        assertEquals("COP", respuesta.moneda());
    }

    @Test
    void calcularPromedioSinOfertasResponde404() {
        when(productoRepository.findByNombreIgnoreCase("Yuca")).thenReturn(List.of());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> precioService.calcularPromedio("Yuca"));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void calcularPromedioSinNombreResponde400() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> precioService.calcularPromedio("  "));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }
}

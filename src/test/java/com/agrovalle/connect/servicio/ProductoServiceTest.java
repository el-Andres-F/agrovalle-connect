package com.agrovalle.connect.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agrovalle.connect.dto.ProductoRequest;
import com.agrovalle.connect.modelo.Producto;
import com.agrovalle.connect.modelo.Productor;
import com.agrovalle.connect.repositorio.ProductoRepository;
import com.agrovalle.connect.repositorio.ProductorRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private ProductorRepository productorRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void crearNormalizaCategoriaYUsaUbicacionDelProductorComoPredeterminada() {
        Productor productor = new Productor("Ana", "Palmira", "12345678");
        when(productorRepository.findById(3L)).thenReturn(Optional.of(productor));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ProductoRequest request = new ProductoRequest("Limon", "frutás", 5, null, 2_500.0, 3L, null);

        Producto producto = productoService.crear(request);

        assertEquals("FRUTAS", producto.getCategoria());
        assertEquals("Palmira", producto.getUbicacion());
        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    void listarFiltraCategoriaNormalizada() {
        when(productoRepository.findByCategoria("FRUTAS")).thenReturn(List.of());

        List<Producto> productos = productoService.listar("frutás");

        assertEquals(0, productos.size());
        verify(productoRepository).findByCategoria("FRUTAS");
    }

    @Test
    void crearConUbicacionExplicitaLaConserva() {
        Productor productor = new Productor("Ana", "Palmira", "12345678");
        when(productorRepository.findById(3L)).thenReturn(Optional.of(productor));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Producto producto = productoService.crear(
                new ProductoRequest("Limon", "frutas", 5, null, 2_500.0, 3L, "Tuluá"));

        assertEquals("Tuluá", producto.getUbicacion());
    }

    @Test
    void crearConProductorInexistenteFalla() {
        when(productorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> productoService.crear(
                new ProductoRequest("Limon", "frutas", 5, null, 2_500.0, 99L, null)));
    }

    @Test
    void listarSinCategoriaDevuelveCatalogoCompleto() {
        when(productoRepository.findAll()).thenReturn(List.of());

        assertEquals(0, productoService.listar(null).size());
        assertEquals(0, productoService.listar(" ").size());
        verify(productoRepository, org.mockito.Mockito.times(2)).findAll();
    }

    @Test
    void listarFiltraPorMunicipioSinImportarTildesNiMayusculas() {
        Productor productor = new Productor("Ana", "Tuluá", "12345678");
        Producto enTulua = new Producto("Limon", "FRUTAS", 5, null, 2_500.0, productor);
        enTulua.setUbicacion("Tuluá");
        Producto enPalmira = new Producto("Mango", "FRUTAS", 3, null, 3_000.0, productor);
        enPalmira.setUbicacion("Palmira");
        when(productoRepository.findAll()).thenReturn(List.of(enTulua, enPalmira));

        List<Producto> productos = productoService.listar(null, "tulua");

        assertEquals(1, productos.size());
        assertEquals("Limon", productos.get(0).getNombre());
    }

    @Test
    void listarSinMunicipioDevuelveElCatalogoSinFiltrar() {
        Productor productor = new Productor("Ana", "Buga", "12345678");
        Producto producto = new Producto("Yuca", "VERDURAS", 2, null, 1_000.0, productor);
        when(productoRepository.findAll()).thenReturn(List.of(producto));

        assertEquals(1, productoService.listar(null, " ").size());
        assertEquals(1, productoService.listar(null, null).size());
    }

    @Test
    void listarCombinaCategoriaYMunicipio() {
        Productor productor = new Productor("Ana", "Dagua", "12345678");
        Producto fruta = new Producto("Limon", "FRUTAS", 5, null, 2_500.0, productor);
        fruta.setUbicacion("Dagua");
        Producto otraUbicacion = new Producto("Mango", "FRUTAS", 3, null, 3_000.0, productor);
        otraUbicacion.setUbicacion("Jamundi");
        when(productoRepository.findByCategoria("FRUTAS")).thenReturn(List.of(fruta, otraUbicacion));

        List<Producto> productos = productoService.listar("frutas", "Dagua");

        assertEquals(1, productos.size());
        assertEquals("Dagua", productos.get(0).getUbicacion());
    }
}

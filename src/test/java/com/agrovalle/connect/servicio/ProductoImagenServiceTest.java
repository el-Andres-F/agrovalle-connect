package com.agrovalle.connect.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agrovalle.connect.modelo.Producto;
import com.agrovalle.connect.modelo.Vendedor;
import com.agrovalle.connect.repositorio.ProductoRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ProductoImagenServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @TempDir
    private Path directorioTemporal;

    private ProductoImagenService productoImagenService;

    @BeforeEach
    void setUp() {
        productoImagenService = new ProductoImagenService(productoRepository, directorioTemporal.toString());
    }

    @Test
    void guardaImagenValidaYLaAsociaAlProducto() throws Exception {
        Producto producto = productoVendedor(7L);
        when(productoRepository.findById(12L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(producto)).thenReturn(producto);
        MockMultipartFile imagen = new MockMultipartFile("imagen", "cafe.png", "image/png",
                new byte[] {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a, 0x00});

        Producto resultado = productoImagenService.actualizarParaVendedor(12L, 7L, imagen);

        assertTrue(resultado.getImagenUrl().matches(
                "/api/v1/productos/imagenes/[0-9a-f-]{36}\\.png"));
        String nombreArchivo = resultado.getImagenUrl().substring(resultado.getImagenUrl().lastIndexOf('/') + 1);
        assertTrue(Files.isRegularFile(directorioTemporal.resolve(nombreArchivo)));
        assertEquals("image/png", productoImagenService.tipoContenido(nombreArchivo).toString());
    }

    @Test
    void vendedorNoPuedeSubirImagenParaProductoAjeno() {
        when(productoRepository.findById(12L)).thenReturn(Optional.of(productoVendedor(8L)));
        MockMultipartFile imagen = new MockMultipartFile("imagen", "cafe.png", "image/png",
                new byte[] {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a});

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> productoImagenService.actualizarParaVendedor(12L, 7L, imagen));

        assertEquals(403, error.getStatusCode().value());
        verify(productoRepository, never()).save(org.mockito.ArgumentMatchers.any(Producto.class));
        try (var archivos = Files.list(directorioTemporal)) {
            assertEquals(0, archivos.count());
        } catch (java.io.IOException ioError) {
            throw new AssertionError(ioError);
        }
    }

    @Test
    void rechazaArchivosQueNoSeanImagenesAdmitidas() {
        when(productoRepository.findById(12L)).thenReturn(Optional.of(productoVendedor(7L)));
        MockMultipartFile archivo = new MockMultipartFile("imagen", "pagina.html", "text/html",
                "<html>no es una imagen</html>".getBytes(java.nio.charset.StandardCharsets.UTF_8));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> productoImagenService.actualizarParaVendedor(12L, 7L, archivo));

        assertEquals(400, error.getStatusCode().value());
        verify(productoRepository, never()).save(org.mockito.ArgumentMatchers.any(Producto.class));
    }

    private Producto productoVendedor(Long vendedorId) {
        Vendedor vendedor = new Vendedor();
        vendedor.setId(vendedorId);
        Producto producto = new Producto();
        producto.setId(12L);
        producto.setVendedor(vendedor);
        return producto;
    }
}

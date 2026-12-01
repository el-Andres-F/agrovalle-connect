package com.agrovalle.connect.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.agrovalle.connect.dto.PedidoVendedorResponse;
import com.agrovalle.connect.modelo.Comprador;
import com.agrovalle.connect.modelo.Pedido;
import com.agrovalle.connect.modelo.PedidoDetalle;
import com.agrovalle.connect.modelo.Producto;
import com.agrovalle.connect.modelo.Vendedor;
import com.agrovalle.connect.repositorio.PedidoRepository;
import com.agrovalle.connect.repositorio.ProductoRepository;
import com.agrovalle.connect.repositorio.VendedorRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VendedorServiceTest {

    @Mock
    private VendedorRepository vendedorRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private VendedorService vendedorService;

    @Test
    void resumenCalculaVentasYUnidadesSoloDeProductosDelVendedor() {
        Vendedor vendedor = vendedor(1L);
        Producto productoVendedor = producto(10L, "Café", vendedor);
        Producto productoAjeno = producto(20L, "Yuca", vendedor(2L));
        Pedido pedido = pedido(productoVendedor, 2, 10000, productoAjeno, 1, 5000);
        when(vendedorRepository.findById(1L)).thenReturn(Optional.of(vendedor));
        when(productoRepository.findByVendedorId(1L)).thenReturn(List.of(productoVendedor));
        when(pedidoRepository.findByProductoVendedorId(1L)).thenReturn(List.of(pedido));

        VendedorService.ResumenVendedor resumen = vendedorService.resumen(1L);

        assertEquals(20000.0, resumen.ventasMes());
        assertEquals(1, resumen.pedidosActivos());
        assertEquals(1, resumen.topProductos().size());
        assertEquals("Café", resumen.topProductos().get(0).nombre());
        assertEquals(2, resumen.topProductos().get(0).unidades());
    }

    @Test
    void obtenerPedidosDevuelveSoloDatosYSubtotalDelVendedor() {
        Vendedor vendedor = vendedor(1L);
        Producto productoVendedor = producto(10L, "Café", vendedor);
        Producto productoAjeno = producto(20L, "Yuca", vendedor(2L));
        Pedido pedido = pedido(productoVendedor, 2, 10000, productoAjeno, 1, 5000);
        when(pedidoRepository.findByProductoVendedorId(1L)).thenReturn(List.of(pedido));

        List<PedidoVendedorResponse> pedidos = vendedorService.obtenerPedidos(1L);

        assertEquals(1, pedidos.size());
        PedidoVendedorResponse respuesta = pedidos.get(0);
        assertEquals("AV-1", respuesta.referencia());
        assertEquals(new BigDecimal("20000"), respuesta.total());
        assertEquals("Compradora", respuesta.comprador());
        assertEquals(1, respuesta.detalles().size());
        assertEquals("Café", respuesta.detalles().get(0).nombreProducto());
        assertEquals(2, respuesta.detalles().get(0).cantidad());
    }

    private Vendedor vendedor(Long id) {
        Vendedor vendedor = new Vendedor();
        vendedor.setId(id);
        vendedor.setNombreTienda("Tienda " + id);
        return vendedor;
    }

    private Producto producto(Long id, String nombre, Vendedor vendedor) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre(nombre);
        producto.setPrecio(10000.0);
        producto.setCantidad(10);
        producto.setVendedor(vendedor);
        return producto;
    }

    private Pedido pedido(Producto productoPrincipal, int cantidadPrincipal, int precioPrincipal,
            Producto productoAjeno, int cantidadAjena, int precioAjeno) {
        Comprador comprador = new Comprador();
        comprador.setNombre("Compradora");
        Pedido pedido = new Pedido("AV-1", comprador, new BigDecimal("25000"), "PAGO_INICIADO",
                LocalDateTime.now(), null);
        pedido.agregarDetalle(new PedidoDetalle(productoPrincipal, cantidadPrincipal,
                BigDecimal.valueOf(precioPrincipal)));
        pedido.agregarDetalle(new PedidoDetalle(productoAjeno, cantidadAjena, BigDecimal.valueOf(precioAjeno)));
        return pedido;
    }
}

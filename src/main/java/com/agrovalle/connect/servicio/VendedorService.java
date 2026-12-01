package com.agrovalle.connect.servicio;

import com.agrovalle.connect.dto.PedidoVendedorResponse;
import com.agrovalle.connect.modelo.Pedido;
import com.agrovalle.connect.modelo.PedidoDetalle;
import com.agrovalle.connect.modelo.Producto;
import com.agrovalle.connect.modelo.Vendedor;
import com.agrovalle.connect.repositorio.PedidoRepository;
import com.agrovalle.connect.repositorio.ProductoRepository;
import com.agrovalle.connect.repositorio.VendedorRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business boundary for vendedor operations. */
@Service
public class VendedorService {

    private final VendedorRepository vendedorRepository;

    private final ProductoRepository productoRepository;

    private final PedidoRepository pedidoRepository;

    public VendedorService(VendedorRepository vendedorRepository,
            ProductoRepository productoRepository,
            PedidoRepository pedidoRepository) {
        this.vendedorRepository = vendedorRepository;
        this.productoRepository = productoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional(readOnly = true)
    public ResumenVendedor resumen(Long vendedorId) {
        Vendedor vendedor = vendedorRepository.findById(vendedorId)
                .orElseThrow(() -> new IllegalArgumentException("Vendedor no encontrado"));

        List<Producto> productos = productoRepository.findByVendedorId(vendedorId);

        // Get orders that contain products from this vendedor
        List<Pedido> pedidos = pedidoRepository.findByProductoVendedorId(vendedorId);

        // Calculate monthly sales
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime startOfMonth = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = currentMonth.atEndOfMonth().atTime(23, 59, 59);

        double ventasMes = pedidos.stream()
                .filter(p -> p.getFechaCreacion() != null
                        && !p.getFechaCreacion().isBefore(startOfMonth)
                        && !p.getFechaCreacion().isAfter(endOfMonth)
                        && !"CANCELADO".equals(p.getEstado()))
                .mapToDouble(p -> totalVendedor(p, vendedorId).doubleValue())
                .sum();

        int pedidosMes = (int) pedidos.stream()
                .filter(p -> p.getFechaCreacion() != null
                        && !p.getFechaCreacion().isBefore(startOfMonth)
                        && !p.getFechaCreacion().isAfter(endOfMonth)
                        && !"CANCELADO".equals(p.getEstado()))
                .count();

        int pedidosActivos = (int) pedidos.stream()
                .filter(p -> p.getEstado() != null
                        && !"ENTREGADO".equals(p.getEstado())
                        && !"CANCELADO".equals(p.getEstado()))
                .count();

        // Weekly sales (last 7 days)
        LocalDateTime weekStart = LocalDateTime.now().minusDays(6).withHour(0).withMinute(0).withSecond(0);
        Map<Integer, Double> ventasSemana = pedidos.stream()
                .filter(p -> p.getFechaCreacion() != null
                        && !p.getFechaCreacion().isBefore(weekStart)
                        && !"CANCELADO".equals(p.getEstado()))
                .collect(Collectors.groupingBy(
                        p -> p.getFechaCreacion().getDayOfWeek().getValue() % 7, // 0=Domingo, 1=Lunes...
                        Collectors.summingDouble(p -> totalVendedor(p, vendedorId).doubleValue())));

        double[] semanaArray = new double[7];
        for (int i = 0; i < 7; i++) {
            semanaArray[i] = ventasSemana.getOrDefault(i, 0.0);
        }

        Map<Long, Integer> unidadesVendidas = pedidos.stream()
                .filter(p -> !"CANCELADO".equals(p.getEstado()))
                .flatMap(p -> detallesDelVendedor(p, vendedorId).stream())
                .collect(Collectors.groupingBy(
                        detalle -> detalle.getProducto().getId(),
                        Collectors.summingInt(detalle -> detalle.getCantidad() != null ? detalle.getCantidad() : 0)));

        return new ResumenVendedor(
                vendedor.getNombreTienda(),
                vendedor.getUbicacionTienda(),
                ventasMes,
                pedidosMes,
                pedidosActivos,
                productos.size(),
                semanaArray,
                productos.stream()
                        .filter(producto -> unidadesVendidas.containsKey(producto.getId()))
                        .sorted((a, b) -> {
                            int porUnidades = Integer.compare(
                                    unidadesVendidas.get(b.getId()), unidadesVendidas.get(a.getId()));
                            return porUnidades != 0 ? porUnidades
                                    : String.valueOf(a.getNombre()).compareToIgnoreCase(String.valueOf(b.getNombre()));
                        })
                        .limit(5)
                        .map(p -> new ProductoResumen(p.getId(), p.getNombre(),
                                p.getPrecio() != null ? p.getPrecio() : 0,
                                unidadesVendidas.get(p.getId())))
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public List<Producto> obtenerProductos(Long vendedorId) {
        return productoRepository.findByVendedorId(vendedorId);
    }

    @Transactional(readOnly = true)
    public List<PedidoVendedorResponse> obtenerPedidos(Long vendedorId) {
        return pedidoRepository.findByProductoVendedorId(vendedorId).stream()
                .map(pedido -> {
                    List<PedidoDetalle> detalles = detallesDelVendedor(pedido, vendedorId);
                    List<PedidoVendedorResponse.Detalle> detallesResponse = detalles.stream()
                            .map(detalle -> new PedidoVendedorResponse.Detalle(
                                    detalle.getProducto().getNombre(), detalle.getCantidad()))
                            .toList();
                    String comprador = pedido.getComprador() != null ? pedido.getComprador().getNombre() : "Cliente";
                    return new PedidoVendedorResponse(
                            pedido.getReferencia(), totalVendedor(detalles), pedido.getEstado(), comprador,
                            detallesResponse);
                })
                .toList();
    }

    @Transactional
    public Producto crearProducto(Long vendedorId, com.agrovalle.connect.dto.ProductoRequest solicitud) {
        Vendedor vendedor = vendedorRepository.findById(vendedorId)
                .orElseThrow(() -> new IllegalArgumentException("Vendedor no encontrado"));

        Producto producto = new Producto();
        producto.setNombre(solicitud.nombre());
        producto.setCategoria(solicitud.categoria());
        producto.setCantidad(solicitud.cantidad());
        producto.setFechaCosecha(solicitud.fechaCosecha());
        producto.setPrecio(solicitud.precio());
        producto.setUbicacion(solicitud.ubicacion());
        producto.setVendedor(vendedor);
        return productoRepository.save(producto);
    }

    private List<PedidoDetalle> detallesDelVendedor(Pedido pedido, Long vendedorId) {
        return pedido.getDetalles().stream()
                .filter(detalle -> detalle.getProducto() != null
                        && detalle.getProducto().getVendedor() != null
                        && vendedorId.equals(detalle.getProducto().getVendedor().getId()))
                .toList();
    }

    private BigDecimal totalVendedor(Pedido pedido, Long vendedorId) {
        return totalVendedor(detallesDelVendedor(pedido, vendedorId));
    }

    private BigDecimal totalVendedor(List<PedidoDetalle> detalles) {
        return detalles.stream()
                .map(detalle -> detalle.getPrecioUnitario() == null || detalle.getCantidad() == null
                        ? BigDecimal.ZERO
                        : detalle.getPrecioUnitario().multiply(BigDecimal.valueOf(detalle.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public record ResumenVendedor(
            String nombreTienda,
            String ubicacionTienda,
            double ventasMes,
            int pedidosMes,
            int pedidosActivos,
            int totalProductos,
            double[] ventasSemana,
            List<ProductoResumen> topProductos) {
    }

    public record ProductoResumen(
            Long id,
            String nombre,
            double precio,
            int unidades) {
    }
}
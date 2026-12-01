package com.agrovalle.connect.servicio;

import com.agrovalle.connect.dto.ConfirmacionPagoResponse;
import com.agrovalle.connect.modelo.Pedido;
import com.agrovalle.connect.modelo.PedidoDetalle;
import com.agrovalle.connect.modelo.Producto;
import com.agrovalle.connect.repositorio.PedidoRepository;
import com.agrovalle.connect.repositorio.ProductoRepository;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PagoInventarioService {

    private final PedidoRepository pedidoRepository;

    private final ProductoRepository productoRepository;

    public PagoInventarioService(PedidoRepository pedidoRepository, ProductoRepository productoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional
    public ConfirmacionPagoResponse aplicarConfirmacion(TransaccionWompi transaccion, Long compradorId) {
        if (transaccion == null || transaccion.reference() == null || transaccion.status() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Wompi devolvió datos de pago incompletos.");
        }
        Pedido pedido = pedidoRepository.findByReferenciaForUpdate(transaccion.reference())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se encontró el pedido asociado al pago."));
        if (pedido.getComprador() == null || !compradorId.equals(pedido.getComprador().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "El pago no pertenece a la cuenta autenticada.");
        }
        long totalEsperado = pedido.getTotal().movePointRight(2).longValueExact();
        if (!"COP".equals(transaccion.currency()) || totalEsperado != transaccion.amountInCents()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El valor o la moneda de la transacción no coincide con el pedido.");
        }

        if ("APPROVED".equals(transaccion.status())) {
            return aprobarPedido(pedido);
        }
        if ("DECLINED".equals(transaccion.status()) || "VOIDED".equals(transaccion.status())
                || "ERROR".equals(transaccion.status())) {
            if (!"PAGADO".equals(pedido.getEstado())) {
                pedido.setEstado("PAGO_RECHAZADO");
                pedidoRepository.save(pedido);
            }
            return new ConfirmacionPagoResponse(pedido.getReferencia(), pedido.getEstado(),
                    "El pago no fue aprobado. No se descontaron unidades.");
        }
        return new ConfirmacionPagoResponse(pedido.getReferencia(), pedido.getEstado(),
                "El pago sigue pendiente. No se descontaron unidades.");
    }

    private ConfirmacionPagoResponse aprobarPedido(Pedido pedido) {
        if ("PAGADO".equals(pedido.getEstado())) {
            return new ConfirmacionPagoResponse(pedido.getReferencia(), pedido.getEstado(),
                    "El pago ya estaba confirmado; el inventario no se descontó nuevamente.");
        }
        if (!"PAGO_INICIADO".equals(pedido.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El pedido no está en un estado que permita confirmar el pago.");
        }

        Map<Long, Integer> cantidadesPorProducto = new TreeMap<>();
        for (PedidoDetalle detalle : pedido.getDetalles()) {
            cantidadesPorProducto.merge(detalle.getProducto().getId(), detalle.getCantidad(), Integer::sum);
        }
        for (Map.Entry<Long, Integer> item : cantidadesPorProducto.entrySet()) {
            Producto producto = productoRepository.findByIdForUpdate(item.getKey())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                            "Un producto del pedido ya no está disponible."));
            if (producto.getCantidad() == null || producto.getCantidad() < item.getValue()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "No hay existencias suficientes para completar el pedido pagado.");
            }
            producto.setCantidad(producto.getCantidad() - item.getValue());
            productoRepository.save(producto);
        }
        pedido.setEstado("PAGADO");
        pedidoRepository.save(pedido);
        return new ConfirmacionPagoResponse(pedido.getReferencia(), pedido.getEstado(),
                "Pago confirmado y existencias actualizadas.");
    }
}

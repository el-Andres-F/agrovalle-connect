package com.agrovalle.connect.servicio;

import com.agrovalle.connect.dto.PrecioPromedioResponse;
import com.agrovalle.connect.modelo.Producto;
import com.agrovalle.connect.repositorio.ProductoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Caso de uso de consulta de precios promedio sobre las ofertas publicadas HU-03 */
@Service
public class PrecioService {

    private final ProductoRepository productoRepository;

    public PrecioService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public PrecioPromedioResponse calcularPromedio(String nombreProducto) {
        if (nombreProducto == null || nombreProducto.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indica el producto a consultar.");
        }
        String nombre = nombreProducto.trim();
        List<BigDecimal> precios = productoRepository.findByNombreIgnoreCase(nombre).stream()
                .map(Producto::getPrecio)
                .filter(precio -> precio != null && precio >= 0)
                .map(BigDecimal::valueOf)
                .toList();
        if (precios.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No hay ofertas publicadas de " + nombre + ".");
        }
        BigDecimal suma = precios.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal promedio = suma.divide(BigDecimal.valueOf(precios.size()), 2, RoundingMode.HALF_UP);
        return new PrecioPromedioResponse(nombre, promedio, precios.size(), "COP");
    }
}

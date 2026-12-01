package com.agrovalle.connect.servicio;

import com.agrovalle.connect.dto.VendedorSolicitudResponse;
import com.agrovalle.connect.modelo.Vendedor;
import com.agrovalle.connect.repositorio.VendedorRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminVendedorService {

    private final VendedorRepository vendedorRepository;

    public AdminVendedorService(VendedorRepository vendedorRepository) {
        this.vendedorRepository = vendedorRepository;
    }

    @Transactional(readOnly = true)
    public List<VendedorSolicitudResponse> listarPendientes() {
        return vendedorRepository.findByActivoFalseOrderByIdAsc().stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Transactional
    public VendedorSolicitudResponse aprobar(Long vendedorId) {
        Vendedor vendedor = vendedorRepository.findById(vendedorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se encontró la solicitud de vendedor."));
        if (Boolean.TRUE.equals(vendedor.getActivo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La cuenta de vendedor ya está aprobada.");
        }
        vendedor.setActivo(true);
        return aRespuesta(vendedorRepository.save(vendedor));
    }

    @Transactional
    public void rechazar(Long vendedorId) {
        Vendedor vendedor = vendedorRepository.findById(vendedorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se encontró la solicitud de vendedor."));
        if (Boolean.TRUE.equals(vendedor.getActivo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede rechazar una cuenta de vendedor ya aprobada.");
        }
        vendedorRepository.delete(vendedor);
    }

    private VendedorSolicitudResponse aRespuesta(Vendedor vendedor) {
        return new VendedorSolicitudResponse(vendedor.getId(), vendedor.getNombre(), vendedor.getApellido(),
                vendedor.getCorreo(), vendedor.getTelefono(), vendedor.getNombreTienda(),
                vendedor.getUbicacionTienda());
    }
}

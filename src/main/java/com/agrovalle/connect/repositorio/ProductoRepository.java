package com.agrovalle.connect.repositorio;

import com.agrovalle.connect.modelo.Producto;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByCategoria(String categoria);

    List<Producto> findByNombreIgnoreCase(String nombre);

    List<Producto> findByProductorId(Long productorId);

    List<Producto> findByVendedorId(Long vendedorId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Producto p WHERE p.id = :productoId")
    Optional<Producto> findByIdForUpdate(@Param("productoId") Long productoId);
}

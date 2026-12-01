package com.agrovalle.connect.repositorio;

import com.agrovalle.connect.modelo.Pedido;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByCompradorIdOrderByFechaCreacionDesc(Long compradorId);

    List<Pedido> findAllByOrderByFechaCreacionDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Pedido p WHERE p.referencia = :referencia")
    Optional<Pedido> findByReferenciaForUpdate(@Param("referencia") String referencia);

    @Query("SELECT DISTINCT p FROM Pedido p JOIN p.detalles d JOIN d.producto pr WHERE pr.vendedor.id = :vendedorId")
    List<Pedido> findByProductoVendedorId(Long vendedorId);
}

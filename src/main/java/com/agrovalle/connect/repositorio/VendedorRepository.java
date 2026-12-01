package com.agrovalle.connect.repositorio;

import com.agrovalle.connect.modelo.Vendedor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

    Optional<Vendedor> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    boolean existsByCorreoAndIdNot(String correo, Long id);

    Optional<Vendedor> findByCorreoAndActivoTrue(String correo);

    Optional<Vendedor> findByIdAndActivoTrue(Long id);

    List<Vendedor> findByActivoFalseOrderByIdAsc();
}
package com.agrovalle.connect.repositorio;

import com.agrovalle.connect.modelo.Notificacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findByCompradorIdOrderByFechaCreacionDesc(Long compradorId);
}

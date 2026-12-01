package com.agrovalle.connect.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Notificación sobre un pedido dirigida a un comprador HU-14 */
@Entity
@Table(name = "notificaciones")
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "comprador_id", nullable = false)
    private Long compradorId;

    @Column(name = "referencia_pedido", nullable = false, length = 80)
    private String referenciaPedido;

    @Column(nullable = false, length = 255)
    private String mensaje;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    protected Notificacion() {
    }

    public Notificacion(Long compradorId, String referenciaPedido, String mensaje, LocalDateTime fechaCreacion) {
        this.compradorId = compradorId;
        this.referenciaPedido = referenciaPedido;
        this.mensaje = mensaje;
        this.fechaCreacion = fechaCreacion;
    }

    public Long getId() {
        return id;
    }

    public Long getCompradorId() {
        return compradorId;
    }

    public String getReferenciaPedido() {
        return referenciaPedido;
    }

    public String getMensaje() {
        return mensaje;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}

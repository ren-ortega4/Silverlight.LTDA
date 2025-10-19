package com.example.silverlight.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "AUDITORIA_CLIENTE")
public class AuditoriaCliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_NUEVOS")
    private Long idNuevos;

    @Column(name = "RUT_CLIENTE", nullable = false, length = 10)
    private String rutCliente;

    @Column(name = "ACCION", nullable = false, length = 50)
    private String accion;

    @Column(name = "DESCRIPCION", length = 200)
    private String descripcion;

    @Column(name = "FECHA")
    private LocalDateTime fecha;

    @Column(name = "USUARIO", length = 50)
    private String usuario;

    // Constructor personalizado para crear registros de auditoría
    public AuditoriaCliente(String rutCliente, String accion, String descripcion, String usuario) {
        this.rutCliente = rutCliente;
        this.accion = accion;
        this.descripcion = descripcion;
        this.usuario = usuario;
        this.fecha = LocalDateTime.now();
    }
}

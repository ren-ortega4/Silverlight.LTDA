package com.example.silverlight.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Modelo para la auditoría de comunas
 * Mapea la tabla AUDITORIA_COMUNA de Oracle
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "AUDITORIA_COMUNA")
public class AuditoriaComuna {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_AURDITORIA")
    private Long idAuditoria;
    
    @Column(name = "CODCOMUNA", precision = 2, scale = 0)
    private Integer codComuna;
    
    @Column(name = "DESCRIPCION", length = 30)
    private String descripcion;
    
    @Column(name = "CODCIUDAD", precision = 2, scale = 0)
    private Integer codCiudad;
    
    @Column(name = "USUARIO", length = 30)
    private String usuario;
    
    @Column(name = "FECHA")
    private LocalDateTime fecha;
    
    @Column(name = "DESCRIPCION_DATO", length = 50)
    private String descripcionDato;
}
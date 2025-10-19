package com.example.silverlight.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "COMUNA")
public class Comuna {
    @Id
    @Column(name = "CODCOMUNA")
    private Integer codComuna;

    @Column(name = "DESCRIPCION")
    private String descripcion;

    @Column(name = "CODCIUDAD")
    private Integer codCiudad;
    
    // Relación con Ciudad (no persistida en BD, solo para UI)
    @Transient
    private Ciudad ciudad;
}

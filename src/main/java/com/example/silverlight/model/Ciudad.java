package com.example.silverlight.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Modelo para representar una Ciudad
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "CIUDAD")
public class Ciudad {

    @Id
    @Column(name = "CODCIUDAD")
    private Integer codCiudad;

    @Column(name = "DESCRIPCION")
    private String descripcion;
    

}
package com.example.silverlight.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "CLIENTE")
public class Cliente {
    @Id
    @Column(name = "RUTCLIENTE")
    private String rutCliente;

    @Column(name = "NOMBRE")
    private String nombre;

    @Column(name = "DIRECCION")
    private String direccion;

    @Column(name = "TELEFONO")
    private Long telefono; 

    @Column(name = "ESTADO")
    private String estado;

    @Column(name = "MAIL")
    private String mail;

    @Column(name = "CREDITO")
    private Long credito; 

    @Column(name = "SALDO")
    private Long saldo; 

    @ManyToOne
    @JoinColumn(name = "CODCOMUNA", referencedColumnName = "CODCOMUNA")
    private Comuna comuna;
}

package com.example.silverlight.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComunaEstadoRecord {
    private Long codComuna;
    private String nombreComuna;
    private Integer cantidadClientes;
    private Integer cantidadEstadoA;
    private Integer cantidadEstadoB;
    private Long totalSaldo;
    private Long totalCredito;
    
    // Constructor adicional para facilitar la construcción
    public ComunaEstadoRecord(Long codComuna, String nombreComuna) {
        this.codComuna = codComuna;
        this.nombreComuna = nombreComuna;
        this.cantidadClientes = 0;
        this.cantidadEstadoA = 0;
        this.cantidadEstadoB = 0;
        this.totalSaldo = 0L;
        this.totalCredito = 0L;
    }
    
    // Métodos utilitarios
    public Double getPorcentajeEstadoA() {
        if (cantidadClientes == 0) return 0.0;
        return (cantidadEstadoA * 100.0) / cantidadClientes;
    }
    
    public Double getPorcentajeEstadoB() {
        if (cantidadClientes == 0) return 0.0;
        return (cantidadEstadoB * 100.0) / cantidadClientes;
    }
    
    public Long getPromedioSaldo() {
        if (cantidadClientes == 0) return 0L;
        return totalSaldo / cantidadClientes;
    }
    
    public Long getPromedioCredito() {
        if (cantidadClientes == 0) return 0L;
        return totalCredito / cantidadClientes;
    }
}
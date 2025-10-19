package com.example.silverlight.model;

import java.time.LocalDateTime;

/**
 * Modelo para la auditoría de ciudades
 */
public class AuditoriaCiudad {
    private Integer codCiudad;
    private String descripcion;
    private String usuario;
    private LocalDateTime fecha;
    private String descripcionDato;
    
    // Constructores
    public AuditoriaCiudad() {}
    
    public AuditoriaCiudad(Integer codCiudad, String descripcion, String usuario, 
                          LocalDateTime fecha, String descripcionDato) {
        this.codCiudad = codCiudad;
        this.descripcion = descripcion;
        this.usuario = usuario;
        this.fecha = fecha;
        this.descripcionDato = descripcionDato;
    }
    
    // Getters y Setters
    public Integer getCodCiudad() {
        return codCiudad;
    }
    
    public void setCodCiudad(Integer codCiudad) {
        this.codCiudad = codCiudad;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getUsuario() {
        return usuario;
    }
    
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
    
    public LocalDateTime getFecha() {
        return fecha;
    }
    
    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
    
    public String getDescripcionDato() {
        return descripcionDato;
    }
    
    public void setDescripcionDato(String descripcionDato) {
        this.descripcionDato = descripcionDato;
    }
}
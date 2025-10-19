package com.example.silverlight.model;

import java.time.LocalDateTime;

/**
 * Modelo para la auditoría de comunas
 */
public class AuditoriaComuna {
    private Long idAuditoria;
    private Integer codComuna;
    private String descripcion;
    private Integer codCiudad;
    private String usuario;
    private LocalDateTime fecha;
    private String descripcionDato;
    
    // Constructores
    public AuditoriaComuna() {}
    
    public AuditoriaComuna(Long idAuditoria, Integer codComuna, String descripcion, 
                          Integer codCiudad, String usuario, LocalDateTime fecha, String descripcionDato) {
        this.idAuditoria = idAuditoria;
        this.codComuna = codComuna;
        this.descripcion = descripcion;
        this.codCiudad = codCiudad;
        this.usuario = usuario;
        this.fecha = fecha;
        this.descripcionDato = descripcionDato;
    }
    
    // Getters y Setters
    public Long getIdAuditoria() {
        return idAuditoria;
    }
    
    public void setIdAuditoria(Long idAuditoria) {
        this.idAuditoria = idAuditoria;
    }
    
    public Integer getCodComuna() {
        return codComuna;
    }
    
    public void setCodComuna(Integer codComuna) {
        this.codComuna = codComuna;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public Integer getCodCiudad() {
        return codCiudad;
    }
    
    public void setCodCiudad(Integer codCiudad) {
        this.codCiudad = codCiudad;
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
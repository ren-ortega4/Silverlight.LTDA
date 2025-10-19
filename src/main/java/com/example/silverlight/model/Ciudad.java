package com.example.silverlight.model;

/**
 * Modelo para representar una Ciudad
 */
public class Ciudad {
    private Integer codCiudad;
    private String descripcion;
    
    // Constructores
    public Ciudad() {}
    
    public Ciudad(Integer codCiudad, String descripcion) {
        this.codCiudad = codCiudad;
        this.descripcion = descripcion;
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
    
    @Override
    public String toString() {
        return descripcion != null ? descripcion : "Sin descripción";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Ciudad ciudad = (Ciudad) obj;
        return codCiudad != null && codCiudad.equals(ciudad.codCiudad);
    }
    
    @Override
    public int hashCode() {
        return codCiudad != null ? codCiudad.hashCode() : 0;
    }
}
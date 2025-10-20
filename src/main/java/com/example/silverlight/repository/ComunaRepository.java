package com.example.silverlight.repository;

import com.example.silverlight.model.Comuna;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para gestionar las operaciones de la entidad Comuna
 */
@Repository
public interface ComunaRepository extends JpaRepository<Comuna, Integer> {
    
    /**
     * Obtiene todas las comunas ordenadas por descripción
     */
    @Query("SELECT c FROM Comuna c ORDER BY c.descripcion")
    List<Comuna> findAllOrderByDescripcion();
    
    /**
     * Busca una comuna por su código
     */
    @Query("SELECT c FROM Comuna c WHERE c.codComuna = :codComuna")
    Comuna findByCodComuna(Integer codComuna);
    
    /**
     * Busca comunas por descripción (like)
     */
    @Query("SELECT c FROM Comuna c WHERE UPPER(c.descripcion) LIKE UPPER(CONCAT('%', :descripcion, '%')) ORDER BY c.descripcion")
    List<Comuna> findByDescripcionContainingIgnoreCase(String descripcion);
}
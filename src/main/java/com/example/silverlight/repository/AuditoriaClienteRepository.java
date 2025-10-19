package com.example.silverlight.repository;

import com.example.silverlight.model.AuditoriaCliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditoriaClienteRepository extends JpaRepository<AuditoriaCliente, Long> {

    // Buscar auditorías por RUT de cliente
    List<AuditoriaCliente> findByRutClienteOrderByFechaDesc(String rutCliente);

    // Buscar auditorías por acción
    List<AuditoriaCliente> findByAccionOrderByFechaDesc(String accion);

    // Buscar auditorías por rango de fechas
    @Query("SELECT a FROM AuditoriaCliente a WHERE a.fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY a.fecha DESC")
    List<AuditoriaCliente> findByFechaBetween(@Param("fechaInicio") LocalDateTime fechaInicio, 
                                            @Param("fechaFin") LocalDateTime fechaFin);

    // Obtener últimas auditorías
    @Query("SELECT a FROM AuditoriaCliente a ORDER BY a.fecha DESC")
    List<AuditoriaCliente> findUltimasAuditorias();
}
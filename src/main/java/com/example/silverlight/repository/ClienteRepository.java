package com.example.silverlight.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.silverlight.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, String> {

    // Encontrar clientes por rut 
    Cliente findByRutCliente(String rutCliente);

    // Invocar Package PKG_CLIENTE_ZAPATOS usando @Query
    @Query(value = "{ call PKG_CLIENTE_ZAPATOS.mostrar_zapatos_cliente(:p_rut) }", nativeQuery = true)
    void invocarMostrarZapatosCliente(@Param("p_rut") String rutCliente);
}

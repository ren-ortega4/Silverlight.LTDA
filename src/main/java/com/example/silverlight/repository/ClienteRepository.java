package com.example.silverlight.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.silverlight.model.Cliente;
import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, String> {

    // Encontrar clientes por rut 
    Cliente findByRutCliente(String rutCliente);

    // Invocar Package PKG_CLIENTE_ZAPATOS usando @Query
    @Query(value = "{ call PKG_CLIENTE_ZAPATOS.mostrar_zapatos_cliente(:p_rut) }", nativeQuery = true)
    void invocarMostrarZapatosCliente(@Param("p_rut") String rutCliente);

    // Invocar Package PKG_NUEVO_CLIENTE para registrar un nuevo cliente
    @Query(value = "{ call PKG_NUEVO_CLIENTE.registrar_cliente(:p_rutcliente, :p_nombre, :p_direccion, :p_codcomuna, :p_telefono, :p_estado, :p_mail, :p_credito, :p_saldo) }", nativeQuery = true)
    void invocarRegistrarCliente(
        @Param("p_rutcliente") String rutCliente,
        @Param("p_nombre") String nombre,
        @Param("p_direccion") String direccion,
        @Param("p_codcomuna") Integer codComuna,
        @Param("p_telefono") Long telefono,
        @Param("p_estado") String estado,
        @Param("p_mail") String mail,
        @Param("p_credito") Long credito,
        @Param("p_saldo") Long saldo
    );
    
    // Invocar función PKG_NUEVO_CLIENTE para verificar si existe el cliente
    @Query(value = "SELECT PKG_NUEVO_CLIENTE.fn_cliente_existe(:p_rutcliente) FROM DUAL", nativeQuery = true)
    Integer verificarClienteExiste(@Param("p_rutcliente") String rutCliente);
    
    // Cargar todos los clientes con sus comunas
    @Query("SELECT c FROM Cliente c LEFT JOIN FETCH c.comuna ORDER BY c.nombre")
    List<Cliente> findAllWithComuna();

}

package com.example.silverlight.service;

import com.example.silverlight.model.AuditoriaCliente;
import com.example.silverlight.model.Cliente;
import com.example.silverlight.repository.AuditoriaClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NuevoClienteService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private AuditoriaClienteRepository auditoriaRepository;

    private SimpleJdbcCall registrarClienteCall;

    public NuevoClienteService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        // No inicializamos el SimpleJdbcCall aquí para evitar errores si el package no existe
    }

    @Transactional
    public Map<String, Object> registrarNuevoCliente(Cliente cliente) {
        Map<String, Object> resultado = new HashMap<>();
        
        try {
            // Usar directamente SQL por ahora hasta que el package esté creado
            System.out.println("📋 Registrando cliente usando SQL directo...");
            return registrarClienteConSQL(cliente);
            
        } catch (Exception e) {
            resultado.put("success", false);
            resultado.put("message", "Error inesperado: " + e.getMessage());
            resultado.put("error", "UNEXPECTED_ERROR");
            e.printStackTrace();
            return resultado;
        }
    }

    private Map<String, Object> registrarClienteConPackage(Cliente cliente) {
        Map<String, Object> resultado = new HashMap<>();
        
        // Verificar si el cliente ya existe usando la función del package
        boolean clienteExiste = verificarClienteExiste(cliente.getRutCliente());
        
        if (clienteExiste) {
            resultado.put("success", false);
            resultado.put("message", "El Cliente ya existe!!");
            resultado.put("error", "CLIENTE_EXISTENTE");
            return resultado;
        }

        // Llamar al procedure del package
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("P_RUTCLIENTE", cliente.getRutCliente());
        parametros.put("P_NOMBRE", cliente.getNombre());
        parametros.put("P_DIRECCION", cliente.getDireccion());
        parametros.put("P_CODCOMUNA", cliente.getComuna() != null ? cliente.getComuna().getCodComuna() : null);
        parametros.put("P_TELEFONO", cliente.getTelefono());
        parametros.put("P_ESTADO", cliente.getEstado());
        parametros.put("P_MAIL", cliente.getMail());
        parametros.put("P_CREDITO", cliente.getCredito());
        parametros.put("P_SALDO", cliente.getSaldo());

        registrarClienteCall.execute(parametros);

        resultado.put("success", true);
        resultado.put("message", "Cliente registrado exitosamente usando package PKG_NUEVO_CLIENTE");
        resultado.put("cliente", cliente);
        
        return resultado;
    }

    private Map<String, Object> registrarClienteConSQL(Cliente cliente) {
        Map<String, Object> resultado = new HashMap<>();
        
        try {
            // Verificar si el cliente ya existe usando SQL directo
            String sqlVerificar = "SELECT COUNT(*) FROM CLIENTE WHERE RUTCLIENTE = ?";
            Integer count = jdbcTemplate.queryForObject(sqlVerificar, Integer.class, cliente.getRutCliente());
            
            if (count != null && count > 0) {
                resultado.put("success", false);
                resultado.put("message", "El Cliente ya existe!!");
                resultado.put("error", "CLIENTE_EXISTENTE");
                return resultado;
            }

            // Insertar cliente usando SQL directo
            String sqlInsertar = """
                INSERT INTO CLIENTE(rutcliente, nombre, direccion, codcomuna, telefono, estado, mail, credito, saldo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

            int rowsAffected = jdbcTemplate.update(sqlInsertar,
                cliente.getRutCliente(),
                cliente.getNombre(),
                cliente.getDireccion(),
                cliente.getComuna() != null ? cliente.getComuna().getCodComuna() : null,
                cliente.getTelefono(),
                cliente.getEstado(),
                cliente.getMail(),
                cliente.getCredito(),
                cliente.getSaldo()
            );

            if (rowsAffected > 0) {
                // Crear registro de auditoría manual
                crearRegistroAuditoria(cliente.getRutCliente(), "REGISTRO", 
                    "Nuevo Cliente Registrado: " + cliente.getNombre(), "JAVA_APP");
                
                resultado.put("success", true);
                resultado.put("message", "Cliente registrado exitosamente usando SQL directo");
                resultado.put("cliente", cliente);
            } else {
                resultado.put("success", false);
                resultado.put("message", "No se pudo registrar el cliente");
                resultado.put("error", "INSERT_FAILED");
            }

        } catch (Exception e) {
            resultado.put("success", false);
            resultado.put("message", "Error en SQL directo: " + e.getMessage());
            resultado.put("error", "SQL_ERROR");
            e.printStackTrace();
        }
        
        return resultado;
    }

    private void crearRegistroAuditoria(String rutCliente, String accion, String descripcion, String usuario) {
        try {
            String sqlAuditoria = """
                INSERT INTO auditoria_cliente(rut_cliente, accion, descripcion, fecha, usuario)
                VALUES (?, ?, ?, SYSDATE, ?)
                """;
            
            jdbcTemplate.update(sqlAuditoria, rutCliente, accion, descripcion, usuario);
            System.out.println("✅ Registro de auditoría creado manualmente");
            
        } catch (Exception e) {
            System.out.println("⚠️ Error al crear registro de auditoría: " + e.getMessage());
            // No fallar todo el proceso por un error de auditoría
        }
    }

    public boolean verificarClienteExiste(String rutCliente) {
        try {
            SimpleJdbcCall funcionCall = new SimpleJdbcCall(jdbcTemplate)
                    .withSchemaName("C##RESPALDO")
                    .withCatalogName("PKG_NUEVO_CLIENTE")
                    .withFunctionName("FN_CLIENTE_EXISTE");

            Map<String, Object> parametros = new HashMap<>();
            parametros.put("P_RUTCLIENTE", rutCliente);

            Number resultado = funcionCall.executeFunction(Number.class, parametros);
            return resultado != null && resultado.intValue() > 0;

        } catch (Exception e) {
            // Fallback: verificar directamente en la tabla
            try {
                String sql = "SELECT COUNT(*) FROM CLIENTE WHERE RUTCLIENTE = ?";
                Integer count = jdbcTemplate.queryForObject(sql, Integer.class, rutCliente);
                return count != null && count > 0;
            } catch (Exception ex) {
                ex.printStackTrace();
                return false;
            }
        }
    }

    // Métodos para manejar auditoría
    public List<AuditoriaCliente> obtenerAuditoriasPorCliente(String rutCliente) {
        return auditoriaRepository.findByRutClienteOrderByFechaDesc(rutCliente);
    }

    public List<AuditoriaCliente> obtenerUltimasAuditorias() {
        return auditoriaRepository.findUltimasAuditorias();
    }

    public List<AuditoriaCliente> obtenerAuditoriasPorAccion(String accion) {
        return auditoriaRepository.findByAccionOrderByFechaDesc(accion);
    }
}
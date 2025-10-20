package com.example.silverlight.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.example.silverlight.model.Cliente;
import com.example.silverlight.model.Comuna;
import com.example.silverlight.model.AuditoriaCliente;
import com.example.silverlight.repository.ClienteRepository;
import com.example.silverlight.repository.ComunaRepository;
import com.example.silverlight.repository.AuditoriaClienteRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private ComunaRepository comunaRepository;
    
    @Autowired
    private AuditoriaClienteRepository auditoriaClienteRepository;
    
    @Autowired
    private PackageService packageService;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Cliente> obtenerClientes(){
        try {
            // Usar la consulta que carga explícitamente las comunas
            List<Cliente> clientes = clienteRepository.findAllWithComuna();
            System.out.println("✅ Cargados " + clientes.size() + " clientes con comunas desde la BD");
            return clientes;
        } catch (Exception e) {
            System.err.println("❌ Error al cargar clientes con comunas: " + e.getMessage());
            // Fallback al método original
            return clienteRepository.findAll();
        }
    } 

    public Cliente buscarPorRut(String rutCliente){
        return clienteRepository.findById(rutCliente).orElse(null);
    }
    
    /**
     * Invoca el package PKG_CLIENTE_ZAPATOS para mostrar zapatos del cliente
     * @param rutCliente RUT del cliente
     * @return Resultado del package
     */
    public Map<String, Object> mostrarZapatosCliente(String rutCliente) {
        return packageService.invocarMostrarZapatosCliente(rutCliente);
    }
    
    /**
     * Obtiene los zapatos de un cliente usando el package
     * @param rutCliente RUT del cliente
     * @return Lista de zapatos del cliente
     */
    public List<Map<String, Object>> obtenerZapatosCliente(String rutCliente) {
        return packageService.obtenerZapatosCliente(rutCliente);
    }
    
    /**
     * Invoca el package PKG_NUEVO_CLIENTE para insertar un nuevo cliente
     * @param rutCliente RUT del cliente
     * @param nombre Nombre del cliente
     * @param direccion Dirección del cliente
     * @param codComuna Código de comuna
     * @param telefono Teléfono del cliente
     * @param email Email del cliente
     * @param estado Estado del cliente (A/B)
     * @param credito Crédito inicial
     * @param saldo Saldo inicial
     * @return Resultado del package
     */
    public Map<String, Object> insertarNuevoCliente(String rutCliente, String nombre, String direccion, 
                                                   Integer codComuna, Long telefono, String email, String estado, 
                                                   Long credito, Long saldo) {
        // Convertir nombre, dirección y email a mayúsculas
        String nombreMayus = (nombre != null) ? nombre.toUpperCase().trim() : null;
        String direccionMayus = (direccion != null) ? direccion.toUpperCase().trim() : null;
        String emailMayus = (email != null) ? email.toUpperCase().trim() : null;
        
        return packageService.invocarNuevoCliente(rutCliente, nombreMayus, direccionMayus, codComuna, telefono, 
                                                emailMayus, estado, credito, saldo);
    }
    
    /**
     * Obtiene todas las comunas desde la base de datos
     * @return Lista de comunas ordenadas por descripción
     */
    public List<Comuna> obtenerComunas() {
        try {
            return comunaRepository.findAllOrderByDescripcion();
        } catch (Exception e) {
            System.err.println("❌ Error al obtener comunas: " + e.getMessage());
            return List.of(); // Retorna lista vacía en caso de error
        }
    }
    
    /**
     * Busca una comuna por su código
     * @param codComuna Código de la comuna
     * @return Comuna encontrada o null
     */
    public Comuna buscarComunaPorCodigo(Integer codComuna) {
        try {
            return comunaRepository.findByCodComuna(codComuna);
        } catch (Exception e) {
            System.err.println("❌ Error al buscar comuna: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Guarda o actualiza un cliente con datos convertidos a mayúsculas
     * @param cliente Cliente a guardar
     * @return Cliente guardado
     */
    public Cliente guardarCliente(Cliente cliente) {
        try {
            if (cliente != null) {
                // Convertir nombre, dirección y email a mayúsculas
                if (cliente.getNombre() != null) {
                    cliente.setNombre(cliente.getNombre().toUpperCase().trim());
                }
                if (cliente.getDireccion() != null) {
                    cliente.setDireccion(cliente.getDireccion().toUpperCase().trim());
                }
                if (cliente.getMail() != null) {
                    cliente.setMail(cliente.getMail().toUpperCase().trim());
                }
                return clienteRepository.save(cliente);
            }
            return null;
        } catch (Exception e) {
            System.err.println("❌ Error al guardar cliente: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Obtiene todas las auditorías de clientes
     * @return Lista de auditorías ordenadas por fecha descendente
     */
    public List<AuditoriaCliente> obtenerAuditorias() {
        try {
            System.out.println("🔍 Consultando todas las auditorías...");
            List<AuditoriaCliente> resultado = auditoriaClienteRepository.findUltimasAuditorias();
            
            // Debug: verificar qué datos se están obteniendo
            if (resultado != null && !resultado.isEmpty()) {
                System.out.println("📊 Auditorías encontradas: " + resultado.size());
                
                // Contar por tipo de acción
                Map<String, Long> conteoAcciones = resultado.stream()
                    .collect(java.util.stream.Collectors.groupingBy(
                        AuditoriaCliente::getAccion, 
                        java.util.stream.Collectors.counting()));
                
                System.out.println("📋 Distribución por acción:");
                conteoAcciones.forEach((accion, cantidad) -> 
                    System.out.println("   " + accion + ": " + cantidad));
                    
            } else {
                System.out.println("⚠️ No se encontraron auditorías en la BD");
            }
            
            return resultado;
        } catch (Exception e) {
            System.err.println("❌ Error al obtener auditorías: " + e.getMessage());
            e.printStackTrace();
            return List.of(); // Retorna lista vacía en caso de error
        }
    }
    
    /**
     * Obtiene auditorías filtradas por RUT de cliente
     * @param rutCliente RUT del cliente
     * @return Lista de auditorías del cliente específico
     */
    public List<AuditoriaCliente> obtenerAuditoriasPorRut(String rutCliente) {
        try {
            return auditoriaClienteRepository.findByRutClienteOrderByFechaDesc(rutCliente);
        } catch (Exception e) {
            System.err.println("❌ Error al obtener auditorías por RUT: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Obtiene auditorías filtradas por tipo de acción
     * @param accion Tipo de acción (REGISTRO, MODIFICACION, ELIMINACION)
     * @return Lista de auditorías del tipo especificado
     */
    public List<AuditoriaCliente> obtenerAuditoriasPorAccion(String accion) {
        try {
            System.out.println("🔍 Consultando auditorías por acción: " + accion);
            List<AuditoriaCliente> resultado = auditoriaClienteRepository.findByAccionOrderByFechaDesc(accion);
            System.out.println("📊 Encontradas " + resultado.size() + " auditorías para acción: " + accion);
            return resultado;
        } catch (Exception e) {
            System.err.println("❌ Error al obtener auditorías por acción: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    /**
     * Verifica directamente qué datos existen en la tabla de auditoría
     * @return Estadísticas de la tabla de auditoría
     */
    public Map<String, Object> verificarDatosAuditoria() {
        Map<String, Object> stats = new HashMap<>();
        try {
            // Consulta SQL directa para contar registros por acción
            String sql = """
                SELECT accion, COUNT(*) as cantidad 
                FROM auditoria_cliente 
                GROUP BY accion 
                ORDER BY accion
                """;
            
            List<Map<String, Object>> resultados = jdbcTemplate.queryForList(sql);
            stats.put("distribucion", resultados);
            
            // Total de registros
            String sqlTotal = "SELECT COUNT(*) FROM auditoria_cliente";
            Integer total = jdbcTemplate.queryForObject(sqlTotal, Integer.class);
            stats.put("total", total);
            
            System.out.println("🔍 Verificación directa de auditoría_cliente:");
            System.out.println("   Total registros: " + total);
            resultados.forEach(row -> 
                System.out.println("   " + row.get("ACCION") + ": " + row.get("CANTIDAD")));
                
        } catch (Exception e) {
            System.err.println("❌ Error en verificación directa: " + e.getMessage());
            stats.put("error", e.getMessage());
        }
        return stats;
    }
    
    /**
     * Elimina un cliente de la base de datos
     * @param rutCliente RUT del cliente a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public boolean eliminarCliente(String rutCliente) {
        try {
            System.out.println("🗑️ Intentando eliminar cliente con RUT: " + rutCliente);
            
            // Verificar si el cliente existe
            Cliente cliente = clienteRepository.findById(rutCliente).orElse(null);
            if (cliente == null) {
                System.out.println("⚠️ Cliente no encontrado: " + rutCliente);
                return false;
            }
            
            // Eliminar el cliente
            clienteRepository.deleteById(rutCliente);
            System.out.println("✅ Cliente eliminado correctamente: " + cliente.getNombre());
            
            return true;
            
        } catch (Exception e) {
            System.err.println("❌ Error al eliminar cliente: " + e.getMessage());
            
            // Verificar si es un error de restricción de clave foránea
            if (e.getMessage().contains("foreign key constraint") || 
                e.getMessage().contains("integrity constraint")) {
                System.err.println("🔒 El cliente tiene registros relacionados que impiden su eliminación");
                throw new RuntimeException("No se puede eliminar el cliente porque tiene registros relacionados " +
                                         "(zapatos, auditorías, etc.). Elimine primero los registros relacionados.", e);
            }
            
            throw new RuntimeException("Error al eliminar cliente: " + e.getMessage(), e);
        }
    }
    
    /**
     * Elimina un cliente verificando dependencias
     * @param cliente Cliente a eliminar
     * @return true si se eliminó, false si no se pudo
     */
    public boolean eliminarClienteConVerificacion(Cliente cliente) {
        try {
            return eliminarCliente(cliente.getRutCliente());
        } catch (Exception e) {
            System.err.println("❌ Error en eliminación con verificación: " + e.getMessage());
            throw e;
        }
    }
}

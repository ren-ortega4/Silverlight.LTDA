package com.example.silverlight.test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.silverlight.service.ClienteService;
import com.example.silverlight.service.PackageService;

import java.util.Map;
import java.util.List;

/**
 * Clase de ejemplo para probar la invocación de packages de Oracle
 * Esta clase se ejecuta automáticamente al iniciar la aplicación Spring Boot
 */
@Component
public class PackageTestRunner implements CommandLineRunner {

    @Autowired
    private ClienteService clienteService;
    
    @Autowired
    private PackageService packageService;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("🧪 INICIANDO PRUEBAS DE PACKAGES DE ORACLE");
        System.out.println("=".repeat(60));
        
        // Esperar un poco para que todo esté inicializado
        Thread.sleep(2000);
        
        try {
            // Probar conexión básica
            probarConexionBasica();
            
            // Probar invocación de package
            probarInvocacionPackage();
            
        } catch (Exception e) {
            System.out.println("❌ Error durante las pruebas: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("=".repeat(60));
        System.out.println("🏁 PRUEBAS COMPLETADAS");
        System.out.println("=".repeat(60) + "\n");
    }
    
    private void probarConexionBasica() {
        System.out.println("\n📋 Probando conexión básica a la base de datos...");
        
        try {
            var clientes = clienteService.obtenerClientes();
            System.out.println("✅ Conexión exitosa - Clientes encontrados: " + clientes.size());
            
            if (!clientes.isEmpty()) {
                var primerCliente = clientes.get(0);
                System.out.println("👤 Primer cliente: " + primerCliente.getRutCliente() + " - " + primerCliente.getNombre());
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error de conexión: " + e.getMessage());
        }
    }
    
    private void probarInvocacionPackage() {
        System.out.println("\n🔧 Probando invocación de package PKG_CLIENTE_ZAPATOS...");
        
        try {
            // Obtener un cliente para probar
            var clientes = clienteService.obtenerClientes();
            
            if (clientes.isEmpty()) {
                System.out.println("⚠️ No hay clientes para probar el package");
                return;
            }
            
            String rutPrueba = clientes.get(0).getRutCliente();
            System.out.println("🔍 Probando con RUT: " + rutPrueba);
            
            // Método 1: Verificar que el cliente existe
            try {
                System.out.println("\n📞 Método 1: Verificando existencia del cliente");
                String nombre = packageService.obtenerNombreCliente(rutPrueba);
                System.out.println("✅ Cliente encontrado: " + nombre);
            } catch (Exception e) {
                System.out.println("❌ Error método 1: " + e.getMessage());
            }
            
            // Método 2: Simular el package con SQL directo
            try {
                System.out.println("\n📞 Método 2: Simulación con SQL directo");
                Map<String, Object> resultado2 = packageService.simularMostrarZapatosCliente(rutPrueba);
                System.out.println("✅ Resultado simulación: " + resultado2);
            } catch (Exception e) {
                System.out.println("❌ Error método 2: " + e.getMessage());
            }
            
            // Método 3: SQL equivalente al package (recomendado)
            try {
                System.out.println("\n📞 Método 3: SQL equivalente al package");
                Map<String, Object> resultado3 = packageService.invocarPackageEquivalente(rutPrueba);
                System.out.println("✅ Resultado SQL equivalente: " + resultado3);
            } catch (Exception e) {
                System.out.println("❌ Error método 3: " + e.getMessage());
            }
            
            // Método 4: Invocar package real (con manejo mejorado de VARRAY)
            try {
                System.out.println("\n📞 Método 4: Invocación real del package (mejorada)");
                Map<String, Object> resultado4 = packageService.invocarMostrarZapatosCliente(rutPrueba);
                System.out.println("✅ Resultado package real: " + resultado4);
            } catch (Exception e) {
                System.out.println("❌ Error método 4: " + e.getMessage());
            }
            
            // Método 5: Usar a través del ClienteService
            try {
                System.out.println("\n📞 Método 5: A través de ClienteService");
                Map<String, Object> resultado5 = clienteService.mostrarZapatosCliente(rutPrueba);
                System.out.println("✅ Resultado ClienteService: " + resultado5);
            } catch (Exception e) {
                System.out.println("❌ Error método 5: " + e.getMessage());
            }
            
            // Método 6: Verificar estructura de la base de datos
            try {
                System.out.println("\n📞 Método 6: Verificando estructura de BD");
                verificarEstructuraBD();
            } catch (Exception e) {
                System.out.println("❌ Error método 6: " + e.getMessage());
            }
            
            // Método 7: Probar relación Cliente-Comuna
            try {
                System.out.println("\n📞 Método 7: Probando relación Cliente-Comuna");
                probarRelacionClienteComuna();
            } catch (Exception e) {
                System.out.println("❌ Error método 7: " + e.getMessage());
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error general al probar package: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Verifica la estructura de la base de datos relacionada con el package
     */
    private void verificarEstructuraBD() {
        try {
            // Verificar si existen las tablas necesarias
            System.out.println("🔍 Verificando tablas...");
            List<Map<String, Object>> tablas = packageService.ejecutarSqlNativo(
                "SELECT table_name FROM user_tables WHERE table_name IN ('CLIENTE', 'FACTURA', 'DETALLE_FACTURA', 'PRODUCTO')",
                Map.of()
            );
            System.out.println("📋 Tablas encontradas: " + tablas.size());
            tablas.forEach(tabla -> System.out.println("   - " + tabla.get("TABLE_NAME")));
            
            // Verificar package
            System.out.println("\n🔍 Verificando package...");
            List<Map<String, Object>> packages = packageService.ejecutarSqlNativo(
                "SELECT object_name, object_type, status FROM user_objects WHERE object_name = 'PKG_CLIENTE_ZAPATOS'",
                Map.of()
            );
            System.out.println("📦 Package encontrado: " + packages.size());
            packages.forEach(pkg -> System.out.println("   - " + pkg));
            
            // Verificar procedimientos
            System.out.println("\n🔍 Verificando procedimientos...");
            List<Map<String, Object>> procedures = packageService.ejecutarSqlNativo(
                "SELECT object_name, procedure_name FROM user_procedures WHERE object_name = 'PKG_CLIENTE_ZAPATOS'",
                Map.of()
            );
            System.out.println("🔧 Procedimientos encontrados: " + procedures.size());
            procedures.forEach(proc -> System.out.println("   - " + proc));
            
        } catch (Exception e) {
            System.out.println("❌ Error verificando estructura: " + e.getMessage());
        }
    }
    
    /**
     * Prueba la relación entre Cliente y Comuna
     */
    private void probarRelacionClienteComuna() {
        try {
            System.out.println("🔍 Probando relación Cliente-Comuna...");
            
            // Obtener clientes con información de comuna
            var clientes = clienteService.obtenerClientes();
            
            if (!clientes.isEmpty()) {
                var primerCliente = clientes.get(0);
                System.out.println("👤 Cliente: " + primerCliente.getNombre() + " (RUT: " + primerCliente.getRutCliente() + ")");
                
                // Probar acceso a la comuna
                var comuna = primerCliente.getComuna();
                if (comuna != null) {
                    System.out.println("🏘️ Comuna: " + comuna.getDescripcion() + " (Código: " + comuna.getCodComuna() + ")");
                    System.out.println("🏙️ Código Ciudad: " + comuna.getCodCiudad());
                    System.out.println("✅ La relación Cliente-Comuna funciona correctamente!");
                } else {
                    System.out.println("⚠️ El cliente no tiene comuna asignada o la relación no se cargó");
                }
                
                // Mostrar estadísticas de comunas
                long clientesConComuna = clientes.stream()
                    .filter(cliente -> cliente.getComuna() != null)
                    .count();
                
                System.out.println("📊 Estadísticas:");
                System.out.println("   - Total clientes: " + clientes.size());
                System.out.println("   - Clientes con comuna: " + clientesConComuna);
                System.out.println("   - Clientes sin comuna: " + (clientes.size() - clientesConComuna));
                
            } else {
                System.out.println("⚠️ No hay clientes para probar la relación");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error probando relación Cliente-Comuna: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
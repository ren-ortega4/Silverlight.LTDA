package com.example.silverlight.test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Clase para verificar si las tablas CIUDAD y COMUNA existen
 */
// @Component  // Comentado temporalmente para evitar ejecución automática
public class VerificadorTablas implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n🔍 VERIFICANDO TABLAS DE CIUDAD Y COMUNA...");
        
        try {
            // Verificar tabla CIUDAD
            verificarTablaCiudad();
            
            // Verificar tabla COMUNA
            verificarTablaComuna();
            
        } catch (Exception e) {
            System.err.println("❌ Error al verificar tablas: " + e.getMessage());
        }
        
        System.out.println("✅ VERIFICACIÓN COMPLETADA\n");
    }
    
    private void verificarTablaCiudad() {
        try {
            System.out.println("🔄 Verificando tabla CIUDAD...");
            
            // Verificar si la tabla existe
            String sqlExiste = """
                SELECT COUNT(*) FROM user_tables WHERE table_name = 'CIUDAD'
                """;
            Integer existe = jdbcTemplate.queryForObject(sqlExiste, Integer.class);
            
            if (existe != null && existe > 0) {
                System.out.println("✅ Tabla CIUDAD existe");
                
                // Contar registros
                String sqlCount = "SELECT COUNT(*) FROM ciudad";
                Integer count = jdbcTemplate.queryForObject(sqlCount, Integer.class);
                System.out.println("📊 Registros en CIUDAD: " + count);
                
                // Mostrar estructura
                String sqlEstructura = """
                    SELECT column_name, data_type, nullable 
                    FROM user_tab_columns 
                    WHERE table_name = 'CIUDAD' 
                    ORDER BY column_id
                    """;
                List<String> columnas = jdbcTemplate.query(sqlEstructura, (rs, rowNum) -> 
                    rs.getString("column_name") + " " + rs.getString("data_type") + 
                    " " + (rs.getString("nullable").equals("Y") ? "NULL" : "NOT NULL"));
                
                System.out.println("📋 Columnas de CIUDAD:");
                columnas.forEach(col -> System.out.println("   - " + col));
                
                // Mostrar algunos datos de ejemplo
                if (count != null && count > 0) {
                    String sqlEjemplos = "SELECT * FROM ciudad WHERE rownum <= 3";
                    List<String> ejemplos = jdbcTemplate.query(sqlEjemplos, (rs, rowNum) -> 
                        "ID: " + rs.getInt("codciudad") + ", Descripción: " + rs.getString("descripcion"));
                    
                    System.out.println("📝 Ejemplos de datos:");
                    ejemplos.forEach(ej -> System.out.println("   - " + ej));
                }
                
            } else {
                System.out.println("❌ Tabla CIUDAD NO EXISTE");
                System.out.println("💡 Debe crear la tabla CIUDAD con la estructura:");
                System.out.println("   CREATE TABLE ciudad (");
                System.out.println("       codciudad NUMBER PRIMARY KEY,");
                System.out.println("       descripcion VARCHAR2(100) NOT NULL");
                System.out.println("   );");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al verificar tabla CIUDAD: " + e.getMessage());
        }
    }
    
    private void verificarTablaComuna() {
        try {
            System.out.println("🔄 Verificando tabla COMUNA...");
            
            // Verificar si la tabla existe
            String sqlExiste = """
                SELECT COUNT(*) FROM user_tables WHERE table_name = 'COMUNA'
                """;
            Integer existe = jdbcTemplate.queryForObject(sqlExiste, Integer.class);
            
            if (existe != null && existe > 0) {
                System.out.println("✅ Tabla COMUNA existe");
                
                // Contar registros
                String sqlCount = "SELECT COUNT(*) FROM comuna";
                Integer count = jdbcTemplate.queryForObject(sqlCount, Integer.class);
                System.out.println("📊 Registros en COMUNA: " + count);
                
                // Mostrar estructura
                String sqlEstructura = """
                    SELECT column_name, data_type, nullable 
                    FROM user_tab_columns 
                    WHERE table_name = 'COMUNA' 
                    ORDER BY column_id
                    """;
                List<String> columnas = jdbcTemplate.query(sqlEstructura, (rs, rowNum) -> 
                    rs.getString("column_name") + " " + rs.getString("data_type") + 
                    " " + (rs.getString("nullable").equals("Y") ? "NULL" : "NOT NULL"));
                
                System.out.println("📋 Columnas de COMUNA:");
                columnas.forEach(col -> System.out.println("   - " + col));
                
                // Mostrar algunos datos de ejemplo
                if (count != null && count > 0) {
                    String sqlEjemplos = """
                        SELECT c.codcomuna, c.descripcion, c.codciudad, ci.descripcion as ciudad
                        FROM comuna c
                        LEFT JOIN ciudad ci ON c.codciudad = ci.codciudad
                        WHERE rownum <= 3
                        """;
                    List<String> ejemplos = jdbcTemplate.query(sqlEjemplos, (rs, rowNum) -> 
                        "ID: " + rs.getInt("codcomuna") + ", Comuna: " + rs.getString("descripcion") + 
                        ", Ciudad: " + rs.getString("ciudad"));
                    
                    System.out.println("📝 Ejemplos de datos:");
                    ejemplos.forEach(ej -> System.out.println("   - " + ej));
                }
                
            } else {
                System.out.println("❌ Tabla COMUNA NO EXISTE");
                System.out.println("💡 Debe crear la tabla COMUNA con la estructura:");
                System.out.println("   CREATE TABLE comuna (");
                System.out.println("       codcomuna NUMBER PRIMARY KEY,");
                System.out.println("       descripcion VARCHAR2(100) NOT NULL,");
                System.out.println("       codciudad NUMBER REFERENCES ciudad(codciudad)");
                System.out.println("   );");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al verificar tabla COMUNA: " + e.getMessage());
        }
    }
}
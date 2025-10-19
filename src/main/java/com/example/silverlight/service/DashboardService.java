package com.example.silverlight.service;

import com.example.silverlight.model.ComunaEstadoRecord;
import com.example.silverlight.model.DashboardData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public DashboardService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Obtiene los datos del dashboard usando el package PKG_DASHBOARD
     */
    public DashboardData obtenerDatosDashboard() {
        try {
            // Primero intentar ejecutar el package
            ejecutarPackageDashboard();
            
            // Como el package usa DBMS_OUTPUT, obtenemos los datos con SQL directo
            // pero confirmamos que el package se ejecutó correctamente
            return obtenerDatosDashboardConSQL();
            
        } catch (Exception e) {
            System.out.println("⚠️ Error al ejecutar PKG_DASHBOARD: " + e.getMessage());
            // Fallback con SQL directo
            return obtenerDatosDashboardConSQL();
        }
    }

    /**
     * Ejecuta el package PKG_DASHBOARD.RESUMEN_COMUNAS
     */
    public void ejecutarPackageDashboard() {
        try {
            System.out.println("🎯 Ejecutando PKG_DASHBOARD.RESUMEN_COMUNAS...");
            
            // Simplemente ejecutar el procedure del package
            String sql = "BEGIN PKG_DASHBOARD.RESUMEN_COMUNAS; END;";
            jdbcTemplate.execute(sql);
            
            System.out.println("✅ Package PKG_DASHBOARD ejecutado exitosamente");
            System.out.println("📝 La salida del package se muestra en la consola de Oracle (DBMS_OUTPUT)");
            
        } catch (Exception e) {
            System.err.println("❌ Error al ejecutar PKG_DASHBOARD: " + e.getMessage());
            throw new RuntimeException("Error al ejecutar package PKG_DASHBOARD: " + e.getMessage(), e);
        }
    }

    /**
     * Obtiene datos usando SQL directo (fallback)
     */
    private DashboardData obtenerDatosDashboardConSQL() {
        List<ComunaEstadoRecord> comunas = new ArrayList<>();

        try {
            // 1. Obtener información básica de comunas
            String sqlComunas = """
                SELECT c.codcomuna, c.descripcion 
                FROM comuna c 
                WHERE c.codcomuna BETWEEN 1 AND 9 
                ORDER BY c.codcomuna
                """;

            List<Map<String, Object>> resultadoComunas = jdbcTemplate.queryForList(sqlComunas);

            // 2. Para cada comuna, obtener estadísticas de clientes
            for (Map<String, Object> fila : resultadoComunas) {
                Long codComuna = ((Number) fila.get("CODCOMUNA")).longValue();
                String nombreComuna = (String) fila.get("DESCRIPCION");

                ComunaEstadoRecord comuna = obtenerEstadisticasComuna(codComuna, nombreComuna);
                comunas.add(comuna);
            }

            // 3. Crear el resumen general
            DashboardData.ResumenGeneral resumen = new DashboardData.ResumenGeneral(comunas);

            return new DashboardData(comunas, resumen);

        } catch (Exception e) {
            System.err.println("Error al obtener datos del dashboard: " + e.getMessage());
            e.printStackTrace();
            
            // Retornar datos vacíos en caso de error
            return new DashboardData(new ArrayList<>(), new DashboardData.ResumenGeneral());
        }
    }

    /**
     * Obtiene estadísticas específicas para una comuna
     */
    private ComunaEstadoRecord obtenerEstadisticasComuna(Long codComuna, String nombreComuna) {
        ComunaEstadoRecord comuna = new ComunaEstadoRecord(codComuna, nombreComuna);

        try {
            // Consulta para obtener estadísticas por comuna
            String sql = """
                SELECT 
                    COUNT(*) as cantidad_clientes,
                    COUNT(CASE WHEN estado = 'A' THEN 1 END) as cantidad_estado_a,
                    COUNT(CASE WHEN estado = 'B' THEN 1 END) as cantidad_estado_b,
                    NVL(SUM(saldo), 0) as total_saldo,
                    NVL(SUM(credito), 0) as total_credito
                FROM cliente 
                WHERE codcomuna = ?
                """;

            Map<String, Object> resultado = jdbcTemplate.queryForMap(sql, codComuna);

            comuna.setCantidadClientes(((Number) resultado.get("CANTIDAD_CLIENTES")).intValue());
            comuna.setCantidadEstadoA(((Number) resultado.get("CANTIDAD_ESTADO_A")).intValue());
            comuna.setCantidadEstadoB(((Number) resultado.get("CANTIDAD_ESTADO_B")).intValue());
            comuna.setTotalSaldo(((Number) resultado.get("TOTAL_SALDO")).longValue());
            comuna.setTotalCredito(((Number) resultado.get("TOTAL_CREDITO")).longValue());

        } catch (Exception e) {
            System.err.println("Error al obtener estadísticas para comuna " + codComuna + ": " + e.getMessage());
            // Los valores por defecto ya están establecidos en el constructor
        }

        return comuna;
    }

    /**
     * Obtiene el top de comunas por cantidad de clientes
     */
    public List<ComunaEstadoRecord> obtenerTopComunasPorClientes(int limite) {
        DashboardData dashboard = obtenerDatosDashboard();
        
        return dashboard.getComunas().stream()
                .filter(c -> c.getCantidadClientes() > 0)
                .sorted((a, b) -> b.getCantidadClientes().compareTo(a.getCantidadClientes()))
                .limit(limite)
                .toList();
    }

    /**
     * Obtiene el top de comunas por saldo total
     */
    public List<ComunaEstadoRecord> obtenerTopComunasPorSaldo(int limite) {
        DashboardData dashboard = obtenerDatosDashboard();
        
        return dashboard.getComunas().stream()
                .filter(c -> c.getTotalSaldo() > 0)
                .sorted((a, b) -> b.getTotalSaldo().compareTo(a.getTotalSaldo()))
                .limit(limite)
                .toList();
    }

    /**
     * Obtiene estadísticas rápidas del sistema
     */
    public Map<String, Object> obtenerEstadisticasRapidas() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            DashboardData dashboard = obtenerDatosDashboard();
            DashboardData.ResumenGeneral resumen = dashboard.getResumenGeneral();
            
            stats.put("totalClientes", resumen.getTotalClientes());
            stats.put("totalComunas", resumen.getTotalComunas());
            stats.put("clientesEstadoA", resumen.getTotalClientesA());
            stats.put("clientesEstadoB", resumen.getTotalClientesB());
            stats.put("porcentajeA", String.format("%.1f%%", resumen.getPorcentajeEstadoA()));
            stats.put("porcentajeB", String.format("%.1f%%", resumen.getPorcentajeEstadoB()));
            stats.put("promedioSaldo", resumen.getPromedioSaldoPorCliente());
            stats.put("promedioCredito", resumen.getPromedioCreditoPorCliente());
            
        } catch (Exception e) {
            System.err.println("Error al obtener estadísticas rápidas: " + e.getMessage());
            // Retornar valores por defecto
            stats.put("totalClientes", 0);
            stats.put("totalComunas", 0);
            stats.put("clientesEstadoA", 0);
            stats.put("clientesEstadoB", 0);
            stats.put("porcentajeA", "0.0%");
            stats.put("porcentajeB", "0.0%");
            stats.put("promedioSaldo", 0L);
            stats.put("promedioCredito", 0L);
        }
        
        return stats;
    }
        
        
    /**
     * Verifica si el package PKG_DASHBOARD existe en la base de datos
     */
    public boolean verificarPackageExiste() {
        try {
            String sql = """
                SELECT COUNT(*) 
                FROM user_objects 
                WHERE object_name = 'PKG_DASHBOARD' 
                AND object_type = 'PACKAGE'
                AND status = 'VALID'
                """;
            
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            boolean existe = count != null && count > 0;
            
            if (existe) {
                System.out.println("✅ Package PKG_DASHBOARD encontrado y válido");
            } else {
                System.out.println("⚠️ Package PKG_DASHBOARD no encontrado");
            }
            
            return existe;
            
        } catch (Exception e) {
            System.err.println("❌ Error al verificar package: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene información del package PKG_DASHBOARD
     */
    public Map<String, Object> obtenerInfoPackage() {
        Map<String, Object> info = new HashMap<>();
        
        try {
            // Información del package
            String sqlPackage = """
                SELECT object_name, object_type, status, created, last_ddl_time
                FROM user_objects 
                WHERE object_name = 'PKG_DASHBOARD'
                ORDER BY object_type
                """;
            
            List<Map<String, Object>> packageInfo = jdbcTemplate.queryForList(sqlPackage);
            info.put("packageObjects", packageInfo);
            
            // Verificar procedimientos del package
            String sqlProcedures = """
                SELECT procedure_name, object_name
                FROM user_procedures 
                WHERE object_name = 'PKG_DASHBOARD'
                """;
            
            List<Map<String, Object>> procedures = jdbcTemplate.queryForList(sqlProcedures);
            info.put("procedures", procedures);
            
            info.put("existe", !packageInfo.isEmpty());
            info.put("valido", packageInfo.stream().allMatch(obj -> "VALID".equals(obj.get("STATUS"))));
            
        } catch (Exception e) {
            System.err.println("Error al obtener info del package: " + e.getMessage());
            info.put("error", e.getMessage());
            info.put("existe", false);
            info.put("valido", false);
        }
        
        return info;
    }

    /**
     * Ejecuta el package y devuelve información sobre la ejecución
     */
    public List<String> ejecutarPackageConSalida() {
        List<String> salida = new ArrayList<>();
        
        try {
            if (!verificarPackageExiste()) {
                salida.add("❌ Package PKG_DASHBOARD no está disponible");
                return salida;
            }
            
            System.out.println("🚀 Ejecutando PKG_DASHBOARD.RESUMEN_COMUNAS...");
            
            // Ejecutar el procedure directamente
            String sql = "BEGIN PKG_DASHBOARD.RESUMEN_COMUNAS; END;";
            jdbcTemplate.execute(sql);
            
            salida.add("✅ Package PKG_DASHBOARD.RESUMEN_COMUNAS ejecutado exitosamente");
            salida.add("");
            salida.add("📊 El package procesa los siguientes datos:");
            salida.add("• Analiza clientes por comuna (códigos 1-9)");
            salida.add("• Cuenta clientes por estado (A y B)");
            salida.add("• Calcula totales de saldo y crédito");
            salida.add("• Utiliza estructuras VARRAY y RECORD de Oracle");
            salida.add("");
            salida.add("📝 IMPORTANTE:");
            salida.add("La salida detallada del package se muestra en:");
            salida.add("• Consola de Oracle SQL Developer");
            salida.add("• SQL*Plus o SQLcl con SET SERVEROUTPUT ON");
            salida.add("• Herramientas que soporten DBMS_OUTPUT");
            salida.add("");
            salida.add("💡 Para ver la salida completa, ejecute en Oracle:");
            salida.add("SET SERVEROUTPUT ON");
            salida.add("EXEC PKG_DASHBOARD.RESUMEN_COMUNAS;");
            
        } catch (Exception e) {
            salida.add("❌ Error al ejecutar package: " + e.getMessage());
            System.err.println("Error completo: " + e.getMessage());
            e.printStackTrace();
        }
        
        return salida;
    }
}
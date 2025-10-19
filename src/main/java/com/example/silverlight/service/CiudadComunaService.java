package com.example.silverlight.service;

import com.example.silverlight.model.Ciudad;
import com.example.silverlight.model.Comuna;
import com.example.silverlight.model.AuditoriaCiudad;
import com.example.silverlight.model.AuditoriaComuna;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Servicio para gestionar ciudades y comunas
 */
@Service
public class CiudadComunaService {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    // ============ OPERACIONES DE CIUDAD ============
    
    /**
     * Obtiene todas las ciudades
     */
    public List<Ciudad> obtenerCiudades() {
        String sql = "SELECT codciudad, descripcion FROM ciudad ORDER BY descripcion";
        return jdbcTemplate.query(sql, new CiudadRowMapper());
    }
    
    /**
     * Inserta una nueva ciudad
     */
    public void insertarCiudad(Ciudad ciudad) {
        String sql = "INSERT INTO ciudad (codciudad, descripcion) VALUES (?, ?)";
        jdbcTemplate.update(sql, ciudad.getCodCiudad(), ciudad.getDescripcion());
    }
    
    /**
     * Actualiza una ciudad existente
     */
    public void actualizarCiudad(Ciudad ciudad) {
        String sql = "UPDATE ciudad SET descripcion = ? WHERE codciudad = ?";
        jdbcTemplate.update(sql, ciudad.getDescripcion(), ciudad.getCodCiudad());
    }
    
    /**
     * Elimina una ciudad
     */
    public void eliminarCiudad(Integer codCiudad) {
        String sql = "DELETE FROM ciudad WHERE codciudad = ?";
        jdbcTemplate.update(sql, codCiudad);
    }
    
    /**
     * Obtiene el siguiente código de ciudad disponible
     */
    public Integer obtenerSiguienteCodigoCiudad() {
        String sql = "SELECT NVL(MAX(codciudad), 0) + 1 FROM ciudad";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }
    
    // ============ OPERACIONES DE COMUNA ============
    
    /**
     * Obtiene todas las comunas con información de ciudad
     */
    public List<Comuna> obtenerComunas() {
        String sql = """
            SELECT c.codcomuna, c.descripcion, c.codciudad, ci.descripcion as ciudad_descripcion
            FROM comuna c
            LEFT JOIN ciudad ci ON c.codciudad = ci.codciudad
            ORDER BY c.descripcion
            """;
        return jdbcTemplate.query(sql, new ComunaRowMapper());
    }
    
    /**
     * Obtiene comunas por ciudad
     */
    public List<Comuna> obtenerComunasPorCiudad(Integer codCiudad) {
        String sql = """
            SELECT c.codcomuna, c.descripcion, c.codciudad, ci.descripcion as ciudad_descripcion
            FROM comuna c
            LEFT JOIN ciudad ci ON c.codciudad = ci.codciudad
            WHERE c.codciudad = ?
            ORDER BY c.descripcion
            """;
        return jdbcTemplate.query(sql, new ComunaRowMapper(), codCiudad);
    }
    
    /**
     * Inserta una nueva comuna
     */
    public void insertarComuna(Comuna comuna) {
        String sql = "INSERT INTO comuna (codcomuna, descripcion, codciudad) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, comuna.getCodComuna(), comuna.getDescripcion(), comuna.getCodCiudad());
    }
    
    /**
     * Actualiza una comuna existente
     */
    public void actualizarComuna(Comuna comuna) {
        String sql = "UPDATE comuna SET descripcion = ?, codciudad = ? WHERE codcomuna = ?";
        jdbcTemplate.update(sql, comuna.getDescripcion(), comuna.getCodCiudad(), comuna.getCodComuna());
    }
    
    /**
     * Elimina una comuna
     */
    public void eliminarComuna(Integer codComuna) {
        String sql = "DELETE FROM comuna WHERE codcomuna = ?";
        jdbcTemplate.update(sql, codComuna);
    }
    
    /**
     * Obtiene el siguiente código de comuna disponible
     */
    public Integer obtenerSiguienteCodigoComuna() {
        String sql = "SELECT NVL(MAX(codcomuna), 0) + 1 FROM comuna";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }
    
    // ============ AUDITORÍAS ============
    
    /**
     * Obtiene auditorías de ciudades
     */
    public List<AuditoriaCiudad> obtenerAuditoriasCiudad() {
        String sql = """
            SELECT codciudad, descripcion, usuario, fecha, descripcion_dato
            FROM auditoria_ciudad
            ORDER BY fecha DESC
            """;
        return jdbcTemplate.query(sql, new AuditoriaCiudadRowMapper());
    }
    
    /**
     * Obtiene auditorías de comunas
     */
    public List<AuditoriaComuna> obtenerAuditoriasComuna() {
        String sql = """
            SELECT id_aurditoria, codcomuna, descripcion, codciudad, usuario, fecha, descripcion_dato
            FROM auditoria_comuna
            ORDER BY fecha DESC
            """;
        return jdbcTemplate.query(sql, new AuditoriaComunaRowMapper());
    }
    
    // ============ ROW MAPPERS ============
    
    private static class CiudadRowMapper implements RowMapper<Ciudad> {
        @Override
        public Ciudad mapRow(ResultSet rs, int rowNum) throws SQLException {
            Ciudad ciudad = new Ciudad();
            ciudad.setCodCiudad(rs.getInt("codciudad"));
            ciudad.setDescripcion(rs.getString("descripcion"));
            return ciudad;
        }
    }
    
    private static class ComunaRowMapper implements RowMapper<Comuna> {
        @Override
        public Comuna mapRow(ResultSet rs, int rowNum) throws SQLException {
            Comuna comuna = new Comuna();
            comuna.setCodComuna(rs.getInt("codcomuna"));
            comuna.setDescripcion(rs.getString("descripcion"));
            comuna.setCodCiudad(rs.getInt("codciudad"));
            
            // Crear objeto Ciudad si existe
            String ciudadDescripcion = rs.getString("ciudad_descripcion");
            if (ciudadDescripcion != null) {
                Ciudad ciudad = new Ciudad();
                ciudad.setCodCiudad(rs.getInt("codciudad"));
                ciudad.setDescripcion(ciudadDescripcion);
                comuna.setCiudad(ciudad);
            }
            
            return comuna;
        }
    }
    
    private static class AuditoriaCiudadRowMapper implements RowMapper<AuditoriaCiudad> {
        @Override
        public AuditoriaCiudad mapRow(ResultSet rs, int rowNum) throws SQLException {
            AuditoriaCiudad auditoria = new AuditoriaCiudad();
            auditoria.setCodCiudad(rs.getInt("codciudad"));
            auditoria.setDescripcion(rs.getString("descripcion"));
            auditoria.setUsuario(rs.getString("usuario"));
            auditoria.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
            auditoria.setDescripcionDato(rs.getString("descripcion_dato"));
            return auditoria;
        }
    }
    
    private static class AuditoriaComunaRowMapper implements RowMapper<AuditoriaComuna> {
        @Override
        public AuditoriaComuna mapRow(ResultSet rs, int rowNum) throws SQLException {
            AuditoriaComuna auditoria = new AuditoriaComuna();
            auditoria.setIdAuditoria(rs.getLong("id_aurditoria"));
            auditoria.setCodComuna(rs.getInt("codcomuna"));
            auditoria.setDescripcion(rs.getString("descripcion"));
            auditoria.setCodCiudad(rs.getInt("codciudad"));
            auditoria.setUsuario(rs.getString("usuario"));
            auditoria.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
            auditoria.setDescripcionDato(rs.getString("descripcion_dato"));
            return auditoria;
        }
    }
}
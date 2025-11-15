package com.quiz.dao;

import com.quiz.model.SecurityViolation;
import com.quiz.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des violations de sécurité
 * Responsable de toutes les opérations CRUD sur SecurityViolation
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
public class SecurityViolationDAO {
    
    private final DatabaseConnection dbConnection;
    
    public SecurityViolationDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Sauvegarde une violation de sécurité
     * 
     * @param violation La violation à sauvegarder
     * @return L'ID de la violation créée
     * @throws SQLException En cas d'erreur SQL
     */
    public Long saveViolation(SecurityViolation violation) throws SQLException {
        String sql = "INSERT INTO SecurityViolation (quizAttemptId, eventType, description) " +
                     "VALUES (?, ?, ?)";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            stmt.setLong(1, violation.getQuizAttemptId());
            stmt.setString(2, violation.getEventType());
            stmt.setString(3, violation.getDescription());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating violation failed, no rows affected.");
            }
            
            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                Long violationId = rs.getLong(1);
                violation.setId(violationId);
                return violationId;
            } else {
                throw new SQLException("Creating violation failed, no ID obtained.");
            }
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Compte le nombre de violations pour une tentative
     * 
     * @param attemptId L'ID de la tentative
     * @return Le nombre de violations
     * @throws SQLException En cas d'erreur SQL
     */
    public int countViolations(Long attemptId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM SecurityViolation WHERE quizAttemptId = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, attemptId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
            return 0;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Récupère toutes les violations d'une tentative
     * 
     * @param attemptId L'ID de la tentative
     * @return Liste des violations
     * @throws SQLException En cas d'erreur SQL
     */
    public List<SecurityViolation> findByAttemptId(Long attemptId) throws SQLException {
        String sql = "SELECT * FROM SecurityViolation WHERE quizAttemptId = ? ORDER BY timestamp";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<SecurityViolation> violations = new ArrayList<>();
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, attemptId);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                violations.add(mapResultSetToViolation(rs));
            }
            
            return violations;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Récupère une violation par son ID
     * 
     * @param violationId L'ID de la violation
     * @return La violation trouvée ou null
     * @throws SQLException En cas d'erreur SQL
     */
    public SecurityViolation findById(Long violationId) throws SQLException {
        String sql = "SELECT * FROM SecurityViolation WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, violationId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToViolation(rs);
            }
            
            return null;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Compte les violations par type pour une tentative
     * 
     * @param attemptId L'ID de la tentative
     * @param eventType Le type d'événement
     * @return Le nombre de violations de ce type
     * @throws SQLException En cas d'erreur SQL
     */
    public int countViolationsByType(Long attemptId, String eventType) throws SQLException {
        String sql = "SELECT COUNT(*) FROM SecurityViolation " +
                     "WHERE quizAttemptId = ? AND eventType = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, attemptId);
            stmt.setString(2, eventType);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
            return 0;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Supprime toutes les violations d'une tentative
     * 
     * @param attemptId L'ID de la tentative
     * @return Le nombre de violations supprimées
     * @throws SQLException En cas d'erreur SQL
     */
    public int deleteByAttemptId(Long attemptId) throws SQLException {
        String sql = "DELETE FROM SecurityViolation WHERE quizAttemptId = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, attemptId);
            
            return stmt.executeUpdate();
            
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Map un ResultSet vers un objet SecurityViolation
     */
    private SecurityViolation mapResultSetToViolation(ResultSet rs) throws SQLException {
        SecurityViolation violation = new SecurityViolation();
        
        violation.setId(rs.getLong("id"));
        violation.setQuizAttemptId(rs.getLong("quizAttemptId"));
        violation.setEventType(rs.getString("eventType"));
        violation.setTimestamp(rs.getTimestamp("timestamp"));
        violation.setDescription(rs.getString("description"));
        
        return violation;
    }
}
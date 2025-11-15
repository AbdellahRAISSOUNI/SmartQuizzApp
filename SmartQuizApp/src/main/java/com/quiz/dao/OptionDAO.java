package com.quiz.dao;

import com.quiz.model.Option;
import com.quiz.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des options de réponse
 */
public class OptionDAO {
    
    private final DatabaseConnection dbConnection;
    
    public OptionDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    // Overloaded method to use an existing transaction
    public Long create(Option option, Connection conn) throws SQLException {
        String sql = "INSERT INTO `Option` (questionId, text, isCorrect, `order`) " +
                     "VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, option.getQuestionId());
            stmt.setString(2, option.getText());
            stmt.setBoolean(3, option.isCorrect());
            stmt.setInt(4, option.getOrder());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    option.setId(rs.getLong(1));
                    return option.getId();
                }
            }
        }
        return null;
    }

    /**
     * Crée une nouvelle option
     */
    public Long create(Option option) throws SQLException {
        String sql = "INSERT INTO `Option` (questionId, text, isCorrect, `order`) " +
                     "VALUES (?, ?, ?, ?)";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setLong(1, option.getQuestionId());
            stmt.setString(2, option.getText());
            stmt.setBoolean(3, option.isCorrect());
            stmt.setInt(4, option.getOrder());
            
            stmt.executeUpdate();
            
            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return null;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Crée plusieurs options en batch
     */
    public List<Long> createBatch(List<Option> options) throws SQLException {
        List<Long> ids = new ArrayList<>();
        for (Option option : options) {
            Long id = create(option);
            if (id != null) {
                ids.add(id);
            }
        }
        return ids;
    }
    
    // Overloaded method to use an existing transaction
    public List<Option> findByQuestionId(Long questionId, Connection conn) throws SQLException {
        String sql = "SELECT * FROM `Option` WHERE questionId = ? ORDER BY `order`";
        
        List<Option> options = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, questionId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    options.add(mapResultSetToOption(rs));
                }
            }
        }
        return options;
    }
    
    /**
     * Récupère toutes les options d'une question
     */
    public List<Option> findByQuestionId(Long questionId) throws SQLException {
        String sql = "SELECT * FROM `Option` WHERE questionId = ? ORDER BY `order`";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Option> options = new ArrayList<>();
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, questionId);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                options.add(mapResultSetToOption(rs));
            }
            
            return options;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Récupère une option par son ID
     */
    public Option findById(Long id) throws SQLException {
        String sql = "SELECT * FROM `Option` WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, id);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToOption(rs);
            }
            return null;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    // Overloaded method to use an existing transaction
    public void update(Option option, Connection conn) throws SQLException {
        String sql = "UPDATE `Option` SET text = ?, isCorrect = ?, `order` = ? WHERE id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, option.getText());
            stmt.setBoolean(2, option.isCorrect());
            stmt.setInt(3, option.getOrder());
            stmt.setLong(4, option.getId());
            
            stmt.executeUpdate();
        }
    }
    
    /**
     * Met à jour une option
     */
    public void update(Option option) throws SQLException {
        String sql = "UPDATE `Option` SET text = ?, isCorrect = ? WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, option.getText());
            stmt.setBoolean(2, option.isCorrect());
            stmt.setLong(3, option.getId());
            
            stmt.executeUpdate();
            
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    // Overloaded method to use an existing transaction
    public void delete(Long id, Connection conn) throws SQLException {
        String sql = "DELETE FROM `Option` WHERE id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    /**
     * Supprime une option
     */
    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM `Option` WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, id);
            
            stmt.executeUpdate();
            
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    // Overloaded method to use an existing transaction
    public void deleteByQuestionId(Long questionId, Connection conn) throws SQLException {
        String sql = "DELETE FROM `Option` WHERE questionId = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, questionId);
            stmt.executeUpdate();
        }
    }

    /**
     * Supprime toutes les options d'une question
     */
    public void deleteByQuestionId(Long questionId) throws SQLException {
        String sql = "DELETE FROM `Option` WHERE questionId = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, questionId);
            
            stmt.executeUpdate();
            
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    private Option mapResultSetToOption(ResultSet rs) throws SQLException {
        Option option = new Option();
        option.setId(rs.getLong("id"));
        option.setQuestionId(rs.getLong("questionId"));
        option.setText(rs.getString("text"));
        option.setCorrect(rs.getBoolean("isCorrect"));
        option.setOrder(rs.getInt("order"));
        return option;
    }
}
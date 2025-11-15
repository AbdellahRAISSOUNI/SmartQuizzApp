package com.quiz.dao;

import java.sql.SQLException;

import com.quiz.model.QuizShareToken;

/**
 * DAO pour les tokens de partage de quiz (à créer si n'existe pas)
 */
public class QuizShareTokenDAO {
    
    private final com.quiz.util.DatabaseConnection dbConnection;
    
    public QuizShareTokenDAO() {
        this.dbConnection = com.quiz.util.DatabaseConnection.getInstance();
    }
    
    public QuizShareToken findByToken(String token) throws SQLException {
        String sql = "SELECT * FROM QuizShareToken WHERE token = ?";
        
        java.sql.Connection conn = null;
        java.sql.PreparedStatement stmt = null;
        java.sql.ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, token);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                QuizShareToken shareToken = new QuizShareToken();
                shareToken.setId(rs.getLong("id"));
                shareToken.setQuizId(rs.getLong("quizId"));
                shareToken.setToken(rs.getString("token"));
                shareToken.setExpiryDate(rs.getTimestamp("expiryDate"));
                shareToken.setCreatedAt(rs.getTimestamp("createdAt"));
                return shareToken;
            }
            
            return null;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Crée un nouveau token de partage
     */
    public Long create(QuizShareToken token) throws SQLException {
        String sql = "INSERT INTO QuizShareToken (quizId, token, expiryDate) VALUES (?, ?, ?)";
        
        java.sql.Connection conn = null;
        java.sql.PreparedStatement stmt = null;
        java.sql.ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
            stmt.setLong(1, token.getQuizId());
            stmt.setString(2, token.getToken());
            stmt.setTimestamp(3, token.getExpiryDate());
            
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
     * Récupère tous les tokens actifs pour un quiz
     */
    public java.util.List<QuizShareToken> findByQuizId(Long quizId) throws SQLException {
        String sql = "SELECT * FROM QuizShareToken WHERE quizId = ? ORDER BY createdAt DESC";
        
        java.sql.Connection conn = null;
        java.sql.PreparedStatement stmt = null;
        java.sql.ResultSet rs = null;
        java.util.List<QuizShareToken> tokens = new java.util.ArrayList<>();
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, quizId);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                QuizShareToken token = new QuizShareToken();
                token.setId(rs.getLong("id"));
                token.setQuizId(rs.getLong("quizId"));
                token.setToken(rs.getString("token"));
                token.setExpiryDate(rs.getTimestamp("expiryDate"));
                token.setCreatedAt(rs.getTimestamp("createdAt"));
                tokens.add(token);
            }
            
            return tokens;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
}
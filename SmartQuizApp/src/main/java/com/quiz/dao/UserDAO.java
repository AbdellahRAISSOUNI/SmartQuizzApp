// ==================== 4. UserDAO.java (méthode findByEmail) ====================
package com.quiz.dao;

import com.quiz.model.Student;
import com.quiz.model.User;
import com.quiz.model.UserRole;
import com.quiz.util.DatabaseConnection;

import java.sql.*;

/**
 * DAO pour la gestion des utilisateurs
 */
public class UserDAO {
    
    private final DatabaseConnection dbConnection;
    
    public UserDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Trouve un utilisateur par son email
     */
    public User findByEmail(String email) throws SQLException {
        final String sql =
            "SELECT u.*, ur.roleName " +
            "FROM User u " +
            "JOIN UserRole ur ON u.roleId = ur.id " +
            "WHERE u.email = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs); // voir méthode corrigée ci-dessous
                }
            }
        }
        return null;
    }

    
    /**
     * Trouve un utilisateur par son ID
     */
    public User findById(Long id) throws SQLException {
        String sql = "SELECT * FROM User WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, id);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
            return null;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Crée un nouvel utilisateur
     */
    public Long create(User user) throws SQLException {
    	String sql = "INSERT INTO User (username, email, password, firstName, lastName, roleId) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPassword()); // hash hex
            stmt.setString(4, user.getFirstName());
            stmt.setString(5, user.getLastName());
            stmt.setInt(6, user.getRole().getId()); // <-- IMPORTANT
            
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
     * Map ResultSet vers User
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        int roleId = rs.getInt("roleId");           // colonne entière dans table User
        UserRole role = UserRole.fromId(roleId);    // ton enum

        User user = new Student();;

        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password")); // hash hex 64 chars
        user.setFirstName(rs.getString("firstName"));
        user.setLastName(rs.getString("lastName"));
        user.setRole(role);
        user.setCreatedAt(rs.getTimestamp("createdAt"));
        // si tu as updatedAt/twoFactorEnabled, mappe-les aussi
        return user;
    }


}
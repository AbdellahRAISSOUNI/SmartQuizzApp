package com.quiz.dao;

import com.quiz.model.Student;
import com.quiz.model.UserRole;
import com.quiz.util.DatabaseConnection;

import java.sql.*;

/**
 * DAO pour la gestion des étudiants
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
public class StudentDAO {
    
    private final DatabaseConnection dbConnection;
    
    public StudentDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Crée un nouvel étudiant
     * 
     * @param student L'étudiant à créer
     * @return L'ID de l'utilisateur créé
     * @throws SQLException En cas d'erreur
     */
    public Long createStudent(Student student) throws SQLException {
        Connection conn = null;
        PreparedStatement userStmt = null;
        PreparedStatement studentStmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            conn.setAutoCommit(false);
            
            // Insérer d'abord dans la table User
            String userSql = "INSERT INTO User (username, email, password, firstName, lastName, roleId) " +
                           "VALUES (?, ?, ?, ?, ?, ?)";
            userStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
            
            userStmt.setString(1, student.getUsername());
            userStmt.setString(2, student.getEmail());
            userStmt.setString(3, student.getPassword());
            userStmt.setString(4, student.getFirstName());
            userStmt.setString(5, student.getLastName());
            userStmt.setInt(6, UserRole.STUDENT.getId());
            
            int affectedRows = userStmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating user failed, no rows affected.");
            }
            
            // Récupérer l'ID généré
            rs = userStmt.getGeneratedKeys();
            Long userId;
            if (rs.next()) {
                userId = rs.getLong(1);
                student.setId(userId);
            } else {
                throw new SQLException("Creating user failed, no ID obtained.");
            }
            
            // Insérer dans la table Student
            String studentSql = "INSERT INTO Student (userId, studentId, level) VALUES (?, ?, ?)";
            studentStmt = conn.prepareStatement(studentSql);
            
            studentStmt.setLong(1, userId);
            studentStmt.setString(2, student.getStudentId());
            studentStmt.setString(3, student.getLevel());
            
            studentStmt.executeUpdate();
            
            conn.commit();
            return userId;
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (rs != null) rs.close();
            if (studentStmt != null) studentStmt.close();
            if (userStmt != null) userStmt.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
    
    /**
     * Trouve un étudiant par son ID utilisateur
     * 
     * @param userId L'ID de l'utilisateur
     * @return L'étudiant ou null
     * @throws SQLException En cas d'erreur
     */
    public Student findById(Long userId) throws SQLException {
        String sql = "SELECT u.*, s.studentId, s.level " +
                     "FROM User u " +
                     "INNER JOIN Student s ON u.id = s.userId " +
                     "WHERE u.id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, userId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToStudent(rs);
            }
            
            return null;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Trouve un étudiant par son email
     * 
     * @param email L'email de l'étudiant
     * @return L'étudiant ou null
     * @throws SQLException En cas d'erreur
     */
    public Student findByEmail(String email) throws SQLException {
        String sql = "SELECT u.*, s.studentId, s.level " +
                     "FROM User u " +
                     "INNER JOIN Student s ON u.id = s.userId " +
                     "WHERE u.email = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToStudent(rs);
            }
            
            return null;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Liste tous les étudiants de la plateforme
     */
    public ResultSet listAllRaw(Connection conn) throws SQLException {
        String sql = "SELECT u.*, s.studentId, s.level " +
                     "FROM User u " +
                     "INNER JOIN Student s ON u.id = s.userId " +
                     "ORDER BY u.createdAt DESC";
        PreparedStatement stmt = conn.prepareStatement(sql);
        return stmt.executeQuery();
    }
    
    /**
     * Liste tous les étudiants (version pratique qui gère la connexion)
     */
    public java.util.List<Student> listAll() throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        java.util.List<Student> students = new java.util.ArrayList<>();
        try {
            conn = dbConnection.getConnection();
            String sql = "SELECT u.*, s.studentId, s.level " +
                         "FROM User u " +
                         "INNER JOIN Student s ON u.id = s.userId " +
                         "ORDER BY u.createdAt DESC";
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
            return students;
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Met à jour un étudiant (tables User et Student)
     */
    public void updateStudent(Student student) throws SQLException {
        Connection conn = null;
        PreparedStatement userStmt = null;
        PreparedStatement studentStmt = null;
        try {
            conn = dbConnection.getConnection();
            conn.setAutoCommit(false);
            String userSql = "UPDATE User SET username = ?, email = ?, firstName = ?, lastName = ? " +
                            "WHERE id = ?";
            userStmt = conn.prepareStatement(userSql);
            userStmt.setString(1, student.getUsername());
            userStmt.setString(2, student.getEmail());
            userStmt.setString(3, student.getFirstName());
            userStmt.setString(4, student.getLastName());
            userStmt.setLong(5, student.getId());
            userStmt.executeUpdate();

            String studentSql = "UPDATE Student SET studentId = ?, level = ? WHERE userId = ?";
            studentStmt = conn.prepareStatement(studentSql);
            studentStmt.setString(1, student.getStudentId());
            studentStmt.setString(2, student.getLevel());
            studentStmt.setLong(3, student.getId());
            studentStmt.executeUpdate();

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (studentStmt != null) studentStmt.close();
            if (userStmt != null) userStmt.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
    
    /**
     * Supprime un étudiant (supprime d'abord Student puis User)
     */
    public void deleteByUserId(Long userId) throws SQLException {
        Connection conn = null;
        PreparedStatement delStudent = null;
        PreparedStatement delUser = null;
        try {
            conn = dbConnection.getConnection();
            conn.setAutoCommit(false);
            delStudent = conn.prepareStatement("DELETE FROM Student WHERE userId = ?");
            delStudent.setLong(1, userId);
            delStudent.executeUpdate();
            delUser = conn.prepareStatement("DELETE FROM User WHERE id = ?");
            delUser.setLong(1, userId);
            delUser.executeUpdate();
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (delUser != null) delUser.close();
            if (delStudent != null) delStudent.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
    
    /**
     * Map un ResultSet vers un objet Student
     */
    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        Student student = new Student();
        
        student.setId(rs.getLong("id"));
        student.setUsername(rs.getString("username"));
        student.setEmail(rs.getString("email"));
        student.setPassword(rs.getString("password"));
        student.setFirstName(rs.getString("firstName"));
        student.setLastName(rs.getString("lastName"));
        student.setRole(UserRole.STUDENT);
        student.setStudentId(rs.getString("studentId"));
        student.setLevel(rs.getString("level"));
        student.setCreatedAt(rs.getTimestamp("createdAt"));
        student.setUpdatedAt(rs.getTimestamp("updatedAt"));
        
        return student;
    }
}
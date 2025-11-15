package com.quiz.dao;

import com.quiz.model.*;
import com.quiz.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Import pour QuizStatistics
import com.quiz.model.QuizStatistics;

/**
 * DAO pour la gestion des tentatives de quiz
 * Responsable de toutes les opérations CRUD sur QuizAttempt
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
public class QuizAttemptDAO {
    
    private final DatabaseConnection dbConnection;
    
    public QuizAttemptDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Crée une nouvelle tentative de quiz
     * 
     * @param attempt La tentative à créer
     * @return L'ID de la tentative créée
     * @throws SQLException En cas d'erreur SQL
     */
    public Long createAttempt(QuizAttempt attempt) throws SQLException {
        String sql = "INSERT INTO QuizAttempt (quizId, studentId, startTime, score, maxScore, attemptStatusId) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            stmt.setLong(1, attempt.getQuizId());
            stmt.setLong(2, attempt.getStudentId());
            stmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            stmt.setInt(4, attempt.getScore());
            stmt.setInt(5, attempt.getMaxScore());
            stmt.setInt(6, attempt.getAttemptStatus().getId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating attempt failed, no rows affected.");
            }
            
            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                Long attemptId = rs.getLong(1);
                attempt.setId(attemptId);
                return attemptId;
            } else {
                throw new SQLException("Creating attempt failed, no ID obtained.");
            }
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Récupère une tentative par son ID
     * 
     * @param attemptId L'ID de la tentative
     * @return La tentative trouvée ou null
     * @throws SQLException En cas d'erreur SQL
     */
    public QuizAttempt findById(Long attemptId) throws SQLException {
        String sql = "SELECT qa.*, ats.statusName " +
                     "FROM QuizAttempt qa " +
                     "JOIN AttemptStatus ats ON qa.attemptStatusId = ats.id " +
                     "WHERE qa.id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, attemptId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToAttempt(rs);
            }
            
            return null;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Met à jour une tentative existante
     * 
     * @param attempt La tentative à mettre à jour
     * @return true si la mise à jour a réussi
     * @throws SQLException En cas d'erreur SQL
     */
    public boolean updateAttempt(QuizAttempt attempt) throws SQLException {
        String sql = "UPDATE QuizAttempt SET endTime = ?, score = ?, attemptStatusId = ? " +
                     "WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            
            stmt.setTimestamp(1, attempt.getEndTime());
            stmt.setInt(2, attempt.getScore());
            stmt.setInt(3, attempt.getAttemptStatus().getId());
            stmt.setLong(4, attempt.getId());
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
            
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Récupère toutes les tentatives d'un quiz
     * 
     * @param quizId L'ID du quiz
     * @return Liste des tentatives
     * @throws SQLException En cas d'erreur SQL
     */
    public List<QuizAttempt> findByQuizId(Long quizId) throws SQLException {
        String sql = "SELECT qa.*, ats.statusName " +
                     "FROM QuizAttempt qa " +
                     "JOIN AttemptStatus ats ON qa.attemptStatusId = ats.id " +
                     "WHERE qa.quizId = ? " +
                     "ORDER BY qa.startTime DESC";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<QuizAttempt> attempts = new ArrayList<>();
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, quizId);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                attempts.add(mapResultSetToAttempt(rs));
            }
            
            return attempts;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Récupère toutes les tentatives d'un étudiant
     * 
     * @param studentId L'ID de l'étudiant
     * @return Liste des tentatives
     * @throws SQLException En cas d'erreur SQL
     */
    public List<QuizAttempt> findByStudentId(Long studentId) throws SQLException {
        String sql = "SELECT qa.*, ats.statusName " +
                     "FROM QuizAttempt qa " +
                     "JOIN AttemptStatus ats ON qa.attemptStatusId = ats.id " +
                     "WHERE qa.studentId = ? " +
                     "ORDER BY qa.startTime DESC";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<QuizAttempt> attempts = new ArrayList<>();
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, studentId);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                attempts.add(mapResultSetToAttempt(rs));
            }
            
            return attempts;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Compte le nombre de violations de sécurité pour une tentative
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
     * Termine automatiquement une tentative (expiration ou violation)
     * 
     * @param attemptId L'ID de la tentative
     * @param status Le nouveau statut (EXPIRED ou TERMINATED)
     * @return true si la mise à jour a réussi
     * @throws SQLException En cas d'erreur SQL
     */
    public boolean terminateAttempt(Long attemptId, AttemptStatus status) throws SQLException {
        String sql = "UPDATE QuizAttempt SET endTime = ?, attemptStatusId = ? WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            
            stmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            stmt.setInt(2, status.getId());
            stmt.setLong(3, attemptId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
            
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Map un ResultSet vers un objet QuizAttempt
     */
    private QuizAttempt mapResultSetToAttempt(ResultSet rs) throws SQLException {
        QuizAttempt attempt = new QuizAttempt();
        
        attempt.setId(rs.getLong("id"));
        attempt.setQuizId(rs.getLong("quizId"));
        attempt.setStudentId(rs.getLong("studentId"));
        attempt.setStartTime(rs.getTimestamp("startTime"));
        attempt.setEndTime(rs.getTimestamp("endTime"));
        attempt.setScore(rs.getInt("score"));
        attempt.setMaxScore(rs.getInt("maxScore"));
        
        String statusName = rs.getString("statusName");
        attempt.setAttemptStatus(AttemptStatus.fromName(statusName));
        
        attempt.setCreatedAt(rs.getTimestamp("createdAt"));
        attempt.setUpdatedAt(rs.getTimestamp("updatedAt"));
        
        return attempt;
    }
    
    /**
     * Calcule les statistiques pour un quiz
     * 
     * @param quizId L'ID du quiz
     * @return Les statistiques du quiz
     * @throws SQLException En cas d'erreur SQL
     */
    public QuizStatistics calculateStatistics(Long quizId) throws SQLException {
        QuizStatistics stats = new QuizStatistics(quizId);
        
        // Récupérer toutes les tentatives pour ce quiz
        List<QuizAttempt> allAttempts = findByQuizId(quizId);
        
        stats.setTotalAttempts(allAttempts.size());
        
        // Filtrer les tentatives complétées
        List<QuizAttempt> completedAttempts = new ArrayList<>();
        for (QuizAttempt attempt : allAttempts) {
            if (attempt.getAttemptStatus().isFinished()) {
                completedAttempts.add(attempt);
            }
        }
        
        stats.setCompletedAttempts(completedAttempts.size());
        
        // Calculer la moyenne et le taux de réussite
        if (!completedAttempts.isEmpty()) {
            double sumScore = 0.0;
            int passedCount = 0;
            
            for (QuizAttempt attempt : completedAttempts) {
                double percentage = attempt.getPercentage();
                sumScore += percentage;
                
                if (percentage >= 50.0) {
                    passedCount++;
                }
            }
            
            stats.setAverageScore(sumScore / completedAttempts.size());
            stats.setSuccessRate((passedCount * 100.0) / completedAttempts.size());
            stats.setPassedAttempts(passedCount);
        }
        
        return stats;
    }
}
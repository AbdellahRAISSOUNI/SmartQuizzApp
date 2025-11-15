package com.quiz.dao;

import com.quiz.model.StudentAnswer;
import com.quiz.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des réponses des étudiants
 */
public class StudentAnswerDAO {
    
    private final DatabaseConnection dbConnection;
    
    public StudentAnswerDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Crée une nouvelle réponse d'étudiant
     */
    public Long create(StudentAnswer answer) throws SQLException {
        String sql = "INSERT INTO StudentAnswer (quizAttemptId, questionId, selectedOptionId, isCorrect, answeredAt) " +
                     "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setLong(1, answer.getQuizAttemptId());
            stmt.setLong(2, answer.getQuestionId());
            
            if (answer.getSelectedOptionId() != null) {
                stmt.setLong(3, answer.getSelectedOptionId());
            } else {
                stmt.setNull(3, Types.BIGINT);
            }
            
            if (answer.getIsCorrect() != null) {
                stmt.setBoolean(4, answer.getIsCorrect());
            } else {
                stmt.setNull(4, Types.BOOLEAN);
            }
            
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
     * Récupère une réponse d'étudiant par son ID
     */
    public StudentAnswer findById(Long id) throws SQLException {
        String sql = "SELECT * FROM StudentAnswer WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, id);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToStudentAnswer(rs);
            }
            
            return null;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Récupère toutes les réponses d'une tentative de quiz
     */
    public List<StudentAnswer> findByQuizAttemptId(Long quizAttemptId) throws SQLException {
        String sql = "SELECT * FROM StudentAnswer WHERE quizAttemptId = ? ORDER BY answeredAt";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<StudentAnswer> answers = new ArrayList<>();
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, quizAttemptId);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                answers.add(mapResultSetToStudentAnswer(rs));
            }
            
            return answers;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Récupère toutes les réponses d'un étudiant pour un quiz
     */
    public List<StudentAnswer> findByStudentAndQuiz(Long studentId, Long quizId) throws SQLException {
        String sql = "SELECT sa.* FROM StudentAnswer sa " +
                     "JOIN QuizAttempt qa ON sa.quizAttemptId = qa.id " +
                     "WHERE qa.studentId = ? AND qa.quizId = ? " +
                     "ORDER BY sa.answeredAt";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<StudentAnswer> answers = new ArrayList<>();
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, studentId);
            stmt.setLong(2, quizId);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                answers.add(mapResultSetToStudentAnswer(rs));
            }
            
            return answers;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Récupère la réponse d'un étudiant pour une question spécifique
     */
    public StudentAnswer findByQuizAttemptAndQuestion(Long quizAttemptId, Long questionId) throws SQLException {
        String sql = "SELECT * FROM StudentAnswer WHERE quizAttemptId = ? AND questionId = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, quizAttemptId);
            stmt.setLong(2, questionId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToStudentAnswer(rs);
            }
            
            return null;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Met à jour une réponse d'étudiant
     */
    public void update(StudentAnswer answer) throws SQLException {
        String sql = "UPDATE StudentAnswer SET selectedOptionId = ?, isCorrect = ? WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            
            if (answer.getSelectedOptionId() != null) {
                stmt.setLong(1, answer.getSelectedOptionId());
            } else {
                stmt.setNull(1, Types.BIGINT);
            }
            
            if (answer.getIsCorrect() != null) {
                stmt.setBoolean(2, answer.getIsCorrect());
            } else {
                stmt.setNull(2, Types.BOOLEAN);
            }
            
            stmt.setLong(3, answer.getId());
            
            stmt.executeUpdate();
            
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Supprime une réponse d'étudiant
     */
    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM StudentAnswer WHERE id = ?";
        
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
    
    /**
     * Compte le nombre de réponses correctes pour une tentative
     */
    public int countCorrectAnswers(Long quizAttemptId) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM StudentAnswer WHERE quizAttemptId = ? AND isCorrect = TRUE";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, quizAttemptId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
            return 0;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    
    /**
     * Save the student Answer
     */
    public void saveAnswer(StudentAnswer answer) throws SQLException {
        // Vérifier si la réponse existe déjà
        StudentAnswer existing = findByQuizAttemptAndQuestion(
            answer.getQuizAttemptId(), 
            answer.getQuestionId()
        );
        
        if (existing != null) {
            // UPDATE
            answer.setId(existing.getId());
            update(answer);
        } else {
            // INSERT
            Long id = create(answer);
            answer.setId(id);
        }
    }
    
    /**
     * Compte le nombre total de réponses pour une tentative
     */
    public int countTotalAnswers(Long quizAttemptId) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM StudentAnswer WHERE quizAttemptId = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, quizAttemptId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
            return 0;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Récupère le pourcentage de réponses correctes pour une tentative
     */
    public double getCorrectPercentage(Long quizAttemptId) throws SQLException {
        int total = countTotalAnswers(quizAttemptId);
        if (total == 0) return 0.0;
        
        int correct = countCorrectAnswers(quizAttemptId);
        return (correct * 100.0) / total;
    }
    
    private StudentAnswer mapResultSetToStudentAnswer(ResultSet rs) throws SQLException {
        StudentAnswer answer = new StudentAnswer();
        answer.setId(rs.getLong("id"));
        answer.setQuizAttemptId(rs.getLong("quizAttemptId"));
        answer.setQuestionId(rs.getLong("questionId"));
        
        Long selectedOptionId = rs.getLong("selectedOptionId");
        answer.setSelectedOptionId(rs.wasNull() ? null : selectedOptionId);
        
        Boolean isCorrect = rs.getObject("isCorrect") != null ? rs.getBoolean("isCorrect") : null;
        answer.setIsCorrect(isCorrect);
        
        answer.setAnsweredAt(rs.getTimestamp("answeredAt"));
        
        return answer;
    }
}
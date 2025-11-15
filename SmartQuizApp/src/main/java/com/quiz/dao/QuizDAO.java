package com.quiz.dao;

import com.quiz.model.*;
import com.quiz.util.DatabaseConnection;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

/**
 * DAO pour la gestion des Quiz
 */
public class QuizDAO {
    
    private final DatabaseConnection dbConnection;
    
    public QuizDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Crée un nouveau quiz
     */
    public Long create(Quiz quiz) throws SQLException {
        String sql = "INSERT INTO Quiz (title, description, difficultyLevelId, timeLimit, quizTypeId, isActive, ownerId) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, quiz.getTitle());
            stmt.setString(2, quiz.getDescription());
            stmt.setInt(3, quiz.getDifficultyLevel().getId());
            stmt.setInt(4, quiz.getTimeLimit() != null ? quiz.getTimeLimit() : 0);
            stmt.setInt(5, quiz.getQuizType().getId());
            stmt.setBoolean(6, quiz.isActive());
            stmt.setLong(7, quiz.getOwnerId());
            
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
    
    // Overloaded method to use an existing transaction
    public Quiz findById(Long quizId, Connection conn) throws SQLException {
        String sql = "SELECT q.*, dl.levelName, qt.typeName " +
                     "FROM Quiz q " +
                     "JOIN DifficultyLevel dl ON q.difficultyLevelId = dl.id " +
                     "JOIN QuizType qt ON q.quizTypeId = qt.id " +
                     "WHERE q.id = ?";
        
        Quiz quiz = null;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, quizId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    quiz = mapResultSetToQuiz(rs);
                    // Load questions within the same transaction
                    QuestionDAO questionDAO = new QuestionDAO();
                    List<Question> questions = questionDAO.findByQuizId(quizId, conn);
                    quiz.setQuestions(questions);
                }
            }
        }
        return quiz;
    }

    /**
     * Récupère un quiz par son ID avec toutes ses questions
     */
    public Quiz findById(Long quizId) throws SQLException {
        String sql = "SELECT q.*, dl.levelName, qt.typeName " +
                     "FROM Quiz q " +
                     "JOIN DifficultyLevel dl ON q.difficultyLevelId = dl.id " +
                     "JOIN QuizType qt ON q.quizTypeId = qt.id " +
                     "WHERE q.id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, quizId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                Quiz quiz = mapResultSetToQuiz(rs);
                
                // Charger les questions
                QuestionDAO questionDAO = new QuestionDAO();
                List<Question> questions = questionDAO.findByQuizId(quizId);
                quiz.setQuestions(questions);
                
                return quiz;
            }
            
            return null;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Récupère tous les quiz créés par un professeur
     */
    public List<Quiz> findByOwnerId(Long ownerId) throws SQLException {
        String sql = "SELECT q.*, dl.levelName, qt.typeName " +
                     "FROM Quiz q " +
                     "JOIN DifficultyLevel dl ON q.difficultyLevelId = dl.id " +
                     "JOIN QuizType qt ON q.quizTypeId = qt.id " +
                     "WHERE q.ownerId = ? " +
                     "ORDER BY q.createdAt DESC";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Quiz> quizzes = new ArrayList<>();
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, ownerId);
            
            rs = stmt.executeQuery();
            
            QuestionDAO questionDAO = new QuestionDAO();
            
            while (rs.next()) {
                Quiz quiz = mapResultSetToQuiz(rs);
                
                // Charger les questions pour chaque quiz
                List<Question> questions = questionDAO.findByQuizId(quiz.getId());
                quiz.setQuestions(questions);
                
                quizzes.add(quiz);
            }
            
            return quizzes;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Récupère tous les quiz de type TRAINING
     */
    public List<Quiz> findTrainingQuizzes() throws SQLException {
        String sql = "SELECT q.*, dl.levelName, qt.typeName " +
                     "FROM Quiz q " +
                     "JOIN DifficultyLevel dl ON q.difficultyLevelId = dl.id " +
                     "JOIN QuizType qt ON q.quizTypeId = qt.id " +
                     "WHERE qt.typeName = 'TRAINING' AND q.isActive = TRUE " +
                     "ORDER BY q.createdAt DESC";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Quiz> quizzes = new ArrayList<>();
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                quizzes.add(mapResultSetToQuiz(rs));
            }
            
            return quizzes;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    // Overloaded method to use an existing transaction
    public void update(Quiz quiz, Connection conn) throws SQLException {
        String sql = "UPDATE Quiz SET title = ?, description = ?, difficultyLevelId = ?, " +
                     "timeLimit = ?, isActive = ? WHERE id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, quiz.getTitle());
            stmt.setString(2, quiz.getDescription());
            stmt.setInt(3, quiz.getDifficultyLevel().getId());
            stmt.setInt(4, quiz.getTimeLimit() != null ? quiz.getTimeLimit() : 0);
            stmt.setBoolean(5, quiz.isActive());
            stmt.setLong(6, quiz.getId());
            
            stmt.executeUpdate();
        }
    }
    
    /**
     * Met à jour un quiz
     */
    public void update(Quiz quiz) throws SQLException {
        String sql = "UPDATE Quiz SET title = ?, description = ?, difficultyLevelId = ?, " +
                     "timeLimit = ?, isActive = ? WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, quiz.getTitle());
            stmt.setString(2, quiz.getDescription());
            stmt.setInt(3, quiz.getDifficultyLevel().getId());
            stmt.setInt(4, quiz.getTimeLimit() != null ? quiz.getTimeLimit() : 0);
            stmt.setBoolean(5, quiz.isActive());
            stmt.setLong(6, quiz.getId());
            
            stmt.executeUpdate();
            
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    /**
     * Supprime un quiz (utilise une transaction existante)
     */
    public void delete(Long quizId, Connection conn) throws SQLException {
        String sql = "DELETE FROM Quiz WHERE id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, quizId);
            stmt.executeUpdate();
        }
    }
    
    /**
     * Supprime un quiz
     */
    public void delete(Long quizId) throws SQLException {
        String sql = "DELETE FROM Quiz WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, quizId);
            
            stmt.executeUpdate();
            
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
        
    
    private Quiz mapResultSetToQuiz(ResultSet rs) throws SQLException {
        Quiz quiz = new Quiz();
        quiz.setId(rs.getLong("id"));
        quiz.setTitle(rs.getString("title"));
        quiz.setDescription(rs.getString("description"));
        quiz.setDifficultyLevel(DifficultyLevel.fromName(rs.getString("levelName")));
        quiz.setTimeLimit(rs.getInt("timeLimit"));
        quiz.setQuizType(QuizType.fromName(rs.getString("typeName")));
        quiz.setActive(rs.getBoolean("isActive"));
        quiz.setOwnerId(rs.getLong("ownerId"));
        quiz.setCreatedAt(rs.getTimestamp("createdAt"));
        quiz.setUpdatedAt(rs.getTimestamp("updatedAt"));
        return quiz;
    }
}
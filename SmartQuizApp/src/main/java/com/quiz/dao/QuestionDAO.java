package com.quiz.dao;

import com.quiz.model.*;
import com.quiz.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des Questions
 */
public class QuestionDAO {
    
    private final DatabaseConnection dbConnection;
    
    public QuestionDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    // Overloaded method to use an existing transaction
    public List<Question> findByQuizId(Long quizId, Connection conn) throws SQLException {
        String sql = "SELECT q.*, qt.typeName " +
                     "FROM Question q " +
                     "JOIN QuestionType qt ON q.questionTypeId = qt.id " +
                     "WHERE q.quizId = ? " +
                     "ORDER BY q.`order`";
        
        List<Question> questions = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, quizId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Question question = mapResultSetToQuestion(rs);
                    // Options should also be fetched within the same transaction
                    OptionDAO optionDAO = new OptionDAO();
                    question.setOptions(optionDAO.findByQuestionId(question.getId(), conn));
                    questions.add(question);
                }
            }
        }
        return questions;
    }

    /**
     * Récupère toutes les questions d'un quiz avec leurs options
     */
    public List<Question> findByQuizId(Long quizId) throws SQLException {
        try (Connection conn = dbConnection.getConnection()) {
            return findByQuizId(quizId, conn);
        }
    }
    
    // Overloaded method to use an existing transaction
    public Long create(Question question, Connection conn) throws SQLException {
        String sql = "INSERT INTO Question (quizId, text, questionTypeId, points, `order`) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, question.getQuizId());
            stmt.setString(2, question.getText());
            stmt.setInt(3, question.getQuestionType().getId());
            stmt.setInt(4, question.getPoints());
            stmt.setInt(5, question.getOrder());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    question.setId(rs.getLong(1));
                    return question.getId();
                }
            }
        }
        return null;
    }

    /**
     * Crée une nouvelle question
     */
    public Long create(Question question) throws SQLException {
        String sql = "INSERT INTO Question (quizId, text, questionTypeId, points, `order`) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setLong(1, question.getQuizId());
            stmt.setString(2, question.getText());
            stmt.setInt(3, question.getQuestionType().getId());
            stmt.setInt(4, question.getPoints());
            stmt.setInt(5, question.getOrder());
            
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
     * Récupère une question par son ID
     */
    public Question findById(Long questionId) throws SQLException {
        String sql = "SELECT q.*, qt.typeName " +
                     "FROM Question q " +
                     "JOIN QuestionType qt ON q.questionTypeId = qt.id " +
                     "WHERE q.id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, questionId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                Question question = mapResultSetToQuestion(rs);
                List<Option> options = findOptionsByQuestionId(question.getId());
                question.setOptions(options);
                return question;
            }
            return null;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }    
    
    /**
     * Récupère les options d'une question
     */
    public List<Option> findOptionsByQuestionId(Long questionId) throws SQLException {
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
     * Vérifie si une option est correcte
     */
    public boolean isOptionCorrect(Long questionId, Long optionId) throws SQLException {
        String sql = "SELECT isCorrect FROM `Option` WHERE id = ? AND questionId = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, optionId);
            stmt.setLong(2, questionId);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getBoolean("isCorrect");
            }
            
            return false;
            
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
   
    // Overloaded method to use an existing transaction
    public void update(Question question, Connection conn) throws SQLException {
        String sql = "UPDATE Question SET text = ?, questionTypeId = ?, points = ?, `order` = ? WHERE id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, question.getText());
            stmt.setInt(2, question.getQuestionType().getId());
            stmt.setInt(3, question.getPoints());
            stmt.setInt(4, question.getOrder());
            stmt.setLong(5, question.getId());
            
            stmt.executeUpdate();
        }
    }

    /**
     * Met à jour une question
     */
    public void update(Question question) throws SQLException {
        String sql = "UPDATE Question SET text = ?, questionTypeId = ?, points = ? WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = dbConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, question.getText());
            stmt.setInt(2, question.getQuestionType().getId());
            stmt.setInt(3, question.getPoints());
            stmt.setLong(4, question.getId());
            
            stmt.executeUpdate();
            
        } finally {
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    }
    
    // Overloaded method to use an existing transaction
    public void delete(Long questionId, Connection conn) throws SQLException {
        String sql = "DELETE FROM Question WHERE id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, questionId);
            stmt.executeUpdate();
        }
    }

    /**
     * Supprime une question
     */
    public void delete(Long questionId) throws SQLException {
        String sql = "DELETE FROM Question WHERE id = ?";
        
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
    
    private Question mapResultSetToQuestion(ResultSet rs) throws SQLException {
        Question question = new Question();
        question.setId(rs.getLong("id"));
        question.setQuizId(rs.getLong("quizId"));
        question.setText(rs.getString("text"));
        question.setQuestionType(QuestionType.fromName(rs.getString("typeName")));
        question.setPoints(rs.getInt("points"));
        question.setOrder(rs.getInt("order"));
        question.setCreatedAt(rs.getTimestamp("createdAt"));
        question.setUpdatedAt(rs.getTimestamp("updatedAt"));
        return question;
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
package com.quiz.dao;

import com.quiz.model.QuestionBankItem;
import com.quiz.model.QuestionBankOption;
import com.quiz.model.QuestionType;
import com.quiz.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour gérer la banque de questions
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
public class QuestionBankDAO {
    
    /**
     * Créer une question dans la banque
     */
    public Long create(QuestionBankItem question) throws SQLException {
        String sql = "INSERT INTO QuestionBank (ownerId, text, questionTypeId, points) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, question.getOwnerId());
            stmt.setString(2, question.getText());
            stmt.setInt(3, question.getQuestionType().getId());
            stmt.setInt(4, question.getPoints());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Long questionId = rs.getLong(1);
                    question.setId(questionId);
                    
                    // Créer les options
                    QuestionBankOptionDAO optionDAO = new QuestionBankOptionDAO();
                    for (QuestionBankOption option : question.getOptions()) {
                        option.setQuestionBankId(questionId);
                        optionDAO.create(option);
                    }
                    
                    return questionId;
                }
            }
        }
        
        throw new SQLException("Erreur lors de la création de la question dans la banque");
    }
    
    /**
     * Créer une question avec options dans une transaction
     */
    public Long create(QuestionBankItem question, Connection conn) throws SQLException {
        String sql = "INSERT INTO QuestionBank (ownerId, text, questionTypeId, points) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, question.getOwnerId());
            stmt.setString(2, question.getText());
            stmt.setInt(3, question.getQuestionType().getId());
            stmt.setInt(4, question.getPoints());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Long questionId = rs.getLong(1);
                    question.setId(questionId);
                    
                    // Créer les options
                    QuestionBankOptionDAO optionDAO = new QuestionBankOptionDAO();
                    for (QuestionBankOption option : question.getOptions()) {
                        option.setQuestionBankId(questionId);
                        optionDAO.create(option, conn);
                    }
                    
                    return questionId;
                }
            }
        }
        
        throw new SQLException("Erreur lors de la création de la question dans la banque");
    }
    
    /**
     * Trouver une question par ID
     */
    public QuestionBankItem findById(Long id) throws SQLException {
        String sql = "SELECT qb.*, qt.typeName FROM QuestionBank qb " +
                     "JOIN QuestionType qt ON qb.questionTypeId = qt.id " +
                     "WHERE qb.id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    QuestionBankItem question = mapResultSetToQuestion(rs);
                    
                    // Charger les options
                    QuestionBankOptionDAO optionDAO = new QuestionBankOptionDAO();
                    question.setOptions(optionDAO.findByQuestionBankId(id));
                    
                    return question;
                }
            }
        }
        
        return null;
    }
    
    /**
     * Trouver toutes les questions d'un professeur
     */
    public List<QuestionBankItem> findByOwnerId(Long ownerId) throws SQLException {
        String sql = "SELECT qb.*, qt.typeName FROM QuestionBank qb " +
                     "JOIN QuestionType qt ON qb.questionTypeId = qt.id " +
                     "WHERE qb.ownerId = ? " +
                     "ORDER BY qb.createdAt DESC";
        
        List<QuestionBankItem> questions = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, ownerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    QuestionBankItem question = mapResultSetToQuestion(rs);
                    
                    // Charger les options
                    QuestionBankOptionDAO optionDAO = new QuestionBankOptionDAO();
                    question.setOptions(optionDAO.findByQuestionBankId(question.getId()));
                    
                    questions.add(question);
                }
            }
        }
        
        return questions;
    }
    
    /**
     * Supprimer une question de la banque
     */
    public void delete(Long id) throws SQLException {
        // Les options seront supprimées automatiquement via CASCADE
        String sql = "DELETE FROM QuestionBank WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }
    
    /**
     * Mapper ResultSet vers QuestionBankItem
     */
    private QuestionBankItem mapResultSetToQuestion(ResultSet rs) throws SQLException {
        QuestionBankItem question = new QuestionBankItem();
        question.setId(rs.getLong("id"));
        question.setOwnerId(rs.getLong("ownerId"));
        question.setText(rs.getString("text"));
        question.setPoints(rs.getInt("points"));
        question.setCreatedAt(rs.getTimestamp("createdAt"));
        question.setUpdatedAt(rs.getTimestamp("updatedAt"));
        
        // Mapper le type de question
        QuestionType questionType = QuestionType.fromName(rs.getString("typeName"));
        question.setQuestionType(questionType);
        
        return question;
    }
}


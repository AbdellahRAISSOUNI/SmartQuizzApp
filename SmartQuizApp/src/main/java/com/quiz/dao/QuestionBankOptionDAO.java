package com.quiz.dao;

import com.quiz.model.QuestionBankOption;
import com.quiz.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour gérer les options de la banque de questions
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
public class QuestionBankOptionDAO {
    
    /**
     * Créer une option
     */
    public Long create(QuestionBankOption option) throws SQLException {
        String sql = "INSERT INTO QuestionBankOption (questionBankId, text, isCorrect, `order`) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, option.getQuestionBankId());
            stmt.setString(2, option.getText());
            stmt.setBoolean(3, option.getIsCorrect());
            stmt.setInt(4, option.getOrder());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Long optionId = rs.getLong(1);
                    option.setId(optionId);
                    return optionId;
                }
            }
        }
        
        throw new SQLException("Erreur lors de la création de l'option");
    }
    
    /**
     * Créer une option dans une transaction
     */
    public Long create(QuestionBankOption option, Connection conn) throws SQLException {
        String sql = "INSERT INTO QuestionBankOption (questionBankId, text, isCorrect, `order`) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, option.getQuestionBankId());
            stmt.setString(2, option.getText());
            stmt.setBoolean(3, option.getIsCorrect());
            stmt.setInt(4, option.getOrder());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Long optionId = rs.getLong(1);
                    option.setId(optionId);
                    return optionId;
                }
            }
        }
        
        throw new SQLException("Erreur lors de la création de l'option");
    }
    
    /**
     * Trouver toutes les options d'une question
     */
    public List<QuestionBankOption> findByQuestionBankId(Long questionBankId) throws SQLException {
        String sql = "SELECT * FROM QuestionBankOption WHERE questionBankId = ? ORDER BY `order`";
        
        List<QuestionBankOption> options = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, questionBankId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    QuestionBankOption option = mapResultSetToOption(rs);
                    options.add(option);
                }
            }
        }
        
        return options;
    }
    
    /**
     * Supprimer toutes les options d'une question
     */
    public void deleteByQuestionBankId(Long questionBankId) throws SQLException {
        String sql = "DELETE FROM QuestionBankOption WHERE questionBankId = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, questionBankId);
            stmt.executeUpdate();
        }
    }
    
    /**
     * Mapper ResultSet vers QuestionBankOption
     */
    private QuestionBankOption mapResultSetToOption(ResultSet rs) throws SQLException {
        QuestionBankOption option = new QuestionBankOption();
        option.setId(rs.getLong("id"));
        option.setQuestionBankId(rs.getLong("questionBankId"));
        option.setText(rs.getString("text"));
        option.setIsCorrect(rs.getBoolean("isCorrect"));
        option.setOrder(rs.getInt("order"));
        return option;
    }
}







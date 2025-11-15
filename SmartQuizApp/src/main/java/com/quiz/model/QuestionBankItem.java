package com.quiz.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle pour une question dans la banque de questions
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
public class QuestionBankItem {
    private Long id;
    private Long ownerId;
    private String text;
    private QuestionType questionType;
    private Integer points;
    private List<QuestionBankOption> options;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    public QuestionBankItem() {
        this.options = new ArrayList<>();
        this.points = 1;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getOwnerId() {
        return ownerId;
    }
    
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    public QuestionType getQuestionType() {
        return questionType;
    }
    
    public void setQuestionType(QuestionType questionType) {
        this.questionType = questionType;
    }
    
    public Integer getPoints() {
        return points;
    }
    
    public void setPoints(Integer points) {
        this.points = points;
    }
    
    public List<QuestionBankOption> getOptions() {
        return options;
    }
    
    public void setOptions(List<QuestionBankOption> options) {
        this.options = options;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    public Timestamp getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}







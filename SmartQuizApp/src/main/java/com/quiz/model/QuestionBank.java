package com.quiz.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle pour la banque de questions (questions réutilisables)
 */
public class QuestionBank {
    private Long id;
    private Long ownerId;
    private String text;
    private QuestionType questionType;
    private Integer points;
    private DifficultyLevel difficultyLevel;
    private String tags;
    private Boolean isPublic;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    // Relations
    private List<QuestionBankOption> options;
    
    public QuestionBank() {
        this.options = new ArrayList<>();
        this.points = 1;
        this.isPublic = false;
    }
    
    // Getters et Setters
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
    
    public DifficultyLevel getDifficultyLevel() {
        return difficultyLevel;
    }
    
    public void setDifficultyLevel(DifficultyLevel difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }
    
    public String getTags() {
        return tags;
    }
    
    public void setTags(String tags) {
        this.tags = tags;
    }
    
    public Boolean getIsPublic() {
        return isPublic;
    }
    
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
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
    
    public List<QuestionBankOption> getOptions() {
        return options;
    }
    
    public void setOptions(List<QuestionBankOption> options) {
        this.options = options;
    }
}


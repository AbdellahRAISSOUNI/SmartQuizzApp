package com.quiz.model;

/**
 * Modèle pour une option de réponse dans la banque de questions
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
public class QuestionBankOption {
    private Long id;
    private Long questionBankId;
    private String text;
    private Boolean isCorrect;
    private Integer order;
    
    public QuestionBankOption() {
        this.isCorrect = false;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getQuestionBankId() {
        return questionBankId;
    }
    
    public void setQuestionBankId(Long questionBankId) {
        this.questionBankId = questionBankId;
    }
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    public Boolean getIsCorrect() {
        return isCorrect;
    }
    
    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }
    
    public Integer getOrder() {
        return order;
    }
    
    public void setOrder(Integer order) {
        this.order = order;
    }
}

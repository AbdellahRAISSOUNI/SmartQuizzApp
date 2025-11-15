package com.quiz.model;

public class AnswerFeedback {
    private Long questionId;
    private Long selectedOptionId;
    private Long correctOptionId;
    private boolean isCorrect;
    private String explanation;
    
    // Constructeurs
    public AnswerFeedback() {}
    
    // Getters et Setters
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    
    public Long getSelectedOptionId() { return selectedOptionId; }
    public void setSelectedOptionId(Long id) { this.selectedOptionId = id; }
    
    public Long getCorrectOptionId() { return correctOptionId; }
    public void setCorrectOptionId(Long id) { this.correctOptionId = id; }
    
    public boolean isCorrect() { return isCorrect; }
    public void setCorrect(boolean correct) { isCorrect = correct; }
    
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
}
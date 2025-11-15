package com.quiz.model;

public class Option {
    private Long id;
    private Long questionId;
    private String text;
    private boolean isCorrect;
    private Integer order;

    public Option() {}

    public Option(Long questionId, String text, boolean isCorrect, Integer order) {
        this.questionId = questionId;
        this.text = text;
        this.isCorrect = isCorrect;
        this.order = order;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public void setCorrect(boolean correct) {
        isCorrect = correct;
    }

    public Integer getOrder() {
        return order;
    }

    public void setOrder(Integer order) {
        this.order = order;
    }

    @Override
    public String toString() {
        return "Option{" +
                "id=" + id +
                ", text='" + text + '\'' +
                ", isCorrect=" + isCorrect +
                '}';
    }
}
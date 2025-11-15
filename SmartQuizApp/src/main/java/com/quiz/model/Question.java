package com.quiz.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;


public class Question {
    private Long id;
    private Long quizId;
    private String text;
    private QuestionType questionType;
    private Integer points;
    private Integer order;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    // Relations
    private List<Option> options;

    public Question() {
        this.options = new ArrayList<>();
        this.points = 1;
    }

    public Question(Long quizId, String text, QuestionType questionType, Integer points, Integer order) {
        this();
        this.quizId = quizId;
        this.text = text;
        this.questionType = questionType;
        this.points = points;
        this.order = order;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuizId() {
        return quizId;
    }

    public void setQuizId(Long quizId) {
        this.quizId = quizId;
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

    public Integer getOrder() {
        return order;
    }

    public void setOrder(Integer order) {
        this.order = order;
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

    public List<Option> getOptions() {
        return options;
    }

    public void setOptions(List<Option> options) {
        this.options = options;
    }

    public void addOption(Option option) {
        this.options.add(option);
    }

    public List<Option> getCorrectOptions() {
        return options.stream()
                .filter(Option::isCorrect)
                .toList();
    }

    @Override
    public String toString() {
        return "Question{" +
                "id=" + id +
                ", text='" + text + '\'' +
                ", questionType=" + questionType +
                ", points=" + points +
                ", optionsCount=" + options.size() +
                '}';
    }
}
package com.quiz.model;

import java.sql.Timestamp;

public class QuizShareToken {
    private Long id;
    private Long quizId;
    private String token;
    private Timestamp expiryDate;
    private Timestamp createdAt;

    public QuizShareToken() {}

    public QuizShareToken(Long quizId, String token, Timestamp expiryDate) {
        this.quizId = quizId;
        this.token = token;
        this.expiryDate = expiryDate;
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

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Timestamp getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Timestamp expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isExpired() {
        if (expiryDate == null) return false; // Permanent link
        return expiryDate.before(new Timestamp(System.currentTimeMillis()));
    }

    @Override
    public String toString() {
        return "QuizShareToken{" +
                "id=" + id +
                ", quizId=" + quizId +
                ", token='" + token + '\'' +
                ", expiryDate=" + expiryDate +
                '}';
    }
}
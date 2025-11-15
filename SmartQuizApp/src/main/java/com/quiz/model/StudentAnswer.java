package com.quiz.model;

import java.sql.Timestamp;

public class StudentAnswer {
    private Long id;
    private Long quizAttemptId;
    private Long questionId;
    private Long selectedOptionId;
    private Boolean isCorrect;
    private Timestamp answeredAt;

    public StudentAnswer() {}

    public StudentAnswer(Long quizAttemptId, Long questionId, Long selectedOptionId, Boolean isCorrect) {
        this.quizAttemptId = quizAttemptId;
        this.questionId = questionId;
        this.selectedOptionId = selectedOptionId;
        this.isCorrect = isCorrect;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuizAttemptId() {
        return quizAttemptId;
    }

    public void setQuizAttemptId(Long quizAttemptId) {
        this.quizAttemptId = quizAttemptId;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public Long getSelectedOptionId() {
        return selectedOptionId;
    }

    public void setSelectedOptionId(Long selectedOptionId) {
        this.selectedOptionId = selectedOptionId;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public Timestamp getAnsweredAt() {
        return answeredAt;
    }

    public void setAnsweredAt(Timestamp answeredAt) {
        this.answeredAt = answeredAt;
    }

    @Override
    public String toString() {
        return "StudentAnswer{" +
                "id=" + id +
                ", questionId=" + questionId +
                ", selectedOptionId=" + selectedOptionId +
                ", isCorrect=" + isCorrect +
                '}';
    }
}
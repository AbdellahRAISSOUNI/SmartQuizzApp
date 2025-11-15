package com.quiz.model;

import java.sql.Timestamp;

public class SecurityViolation {
    private Long id;
    private Long quizAttemptId;
    private String eventType;
    private Timestamp timestamp;
    private String description;

    public SecurityViolation() {}

    public SecurityViolation(Long quizAttemptId, String eventType, String description) {
        this.quizAttemptId = quizAttemptId;
        this.eventType = eventType;
        this.description = description;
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

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "SecurityViolation{" +
                "id=" + id +
                ", eventType='" + eventType + '\'' +
                ", timestamp=" + timestamp +
                ", description='" + description + '\'' +
                '}';
    }
}
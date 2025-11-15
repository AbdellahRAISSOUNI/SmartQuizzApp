package com.quiz.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class QuizAttempt {
    private Long id;
    private Long quizId;
    private Long studentId;
    private Timestamp startTime;
    private Timestamp endTime;
    private Integer score;
    private Integer maxScore;
    private AttemptStatus attemptStatus;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    // Relations
    private List<StudentAnswer> studentAnswers;
    private List<SecurityViolation> violations;

    public QuizAttempt() {
        this.studentAnswers = new ArrayList<>();
        this.violations = new ArrayList<>();
        this.score = 0;
        this.maxScore = 0;
        this.attemptStatus = AttemptStatus.IN_PROGRESS;
    }

    public QuizAttempt(Long quizId, Long studentId, Integer maxScore) {
        this();
        this.quizId = quizId;
        this.studentId = studentId;
        this.maxScore = maxScore;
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

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Timestamp getStartTime() {
        return startTime;
    }

    public void setStartTime(Timestamp startTime) {
        this.startTime = startTime;
    }

    public Timestamp getEndTime() {
        return endTime;
    }

    public void setEndTime(Timestamp endTime) {
        this.endTime = endTime;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(Integer maxScore) {
        this.maxScore = maxScore;
    }

    public AttemptStatus getAttemptStatus() {
        return attemptStatus;
    }

    public void setAttemptStatus(AttemptStatus attemptStatus) {
        this.attemptStatus = attemptStatus;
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

    public List<StudentAnswer> getStudentAnswers() {
        return studentAnswers;
    }

    public void setStudentAnswers(List<StudentAnswer> studentAnswers) {
        this.studentAnswers = studentAnswers;
    }

    public List<SecurityViolation> getViolations() {
        return violations;
    }

    public void setViolations(List<SecurityViolation> violations) {
        this.violations = violations;
    }

    public void addViolation(SecurityViolation violation) {
        this.violations.add(violation);
    }

    public int getViolationCount() {
        return violations.size();
    }

    public double getPercentage() {
        if (maxScore == 0) return 0.0;
        return (score * 100.0) / maxScore;
    }

    public long getDurationInMinutes() {
        if (startTime == null || endTime == null) return 0;
        return (endTime.getTime() - startTime.getTime()) / (1000 * 60);
    }

    @Override
    public String toString() {
        return "QuizAttempt{" +
                "id=" + id +
                ", quizId=" + quizId +
                ", studentId=" + studentId +
                ", score=" + score +
                ", maxScore=" + maxScore +
                ", status=" + attemptStatus +
                ", violations=" + getViolationCount() +
                '}';
    }
}
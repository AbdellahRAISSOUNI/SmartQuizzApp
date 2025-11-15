package com.quiz.model;

/**
 * Classe pour stocker les statistiques d'un quiz
 */
public class QuizStatistics {
    
    private Long quizId;
    private int totalAttempts;
    private int completedAttempts;
    private double averageScore;
    private double successRate;
    private int passedAttempts; // Réussis (≥50%)
    
    public QuizStatistics() {
        this.totalAttempts = 0;
        this.completedAttempts = 0;
        this.averageScore = 0.0;
        this.successRate = 0.0;
        this.passedAttempts = 0;
    }
    
    public QuizStatistics(Long quizId) {
        this();
        this.quizId = quizId;
    }
    
    // Getters and Setters
    public Long getQuizId() {
        return quizId;
    }
    
    public void setQuizId(Long quizId) {
        this.quizId = quizId;
    }
    
    public int getTotalAttempts() {
        return totalAttempts;
    }
    
    public void setTotalAttempts(int totalAttempts) {
        this.totalAttempts = totalAttempts;
    }
    
    public int getCompletedAttempts() {
        return completedAttempts;
    }
    
    public void setCompletedAttempts(int completedAttempts) {
        this.completedAttempts = completedAttempts;
    }
    
    public double getAverageScore() {
        return averageScore;
    }
    
    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }
    
    public double getSuccessRate() {
        return successRate;
    }
    
    public void setSuccessRate(double successRate) {
        this.successRate = successRate;
    }
    
    public int getPassedAttempts() {
        return passedAttempts;
    }
    
    public void setPassedAttempts(int passedAttempts) {
        this.passedAttempts = passedAttempts;
    }
    
    /**
     * Formate le score moyen en pourcentage
     */
    public String getAverageScoreFormatted() {
        return String.format("%.0f%%", averageScore);
    }
    
    /**
     * Formate le taux de réussite
     */
    public String getSuccessRateFormatted() {
        return String.format("%.0f%%", successRate);
    }
}


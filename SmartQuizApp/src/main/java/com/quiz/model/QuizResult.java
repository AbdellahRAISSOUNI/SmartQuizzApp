package com.quiz.model;


/**
 * Classe pour encapsuler les résultats complets d'un quiz
 * Utilisée pour transférer toutes les données nécessaires à l'affichage des résultats
 */

import java.util.List;


public class QuizResult {
    private QuizAttempt attempt;
    private Quiz quiz;
    private List<StudentAnswer> answers;
    private List<Question> questions;
    private List<SecurityViolation> violations;
    private double percentage;
    private long durationMinutes;
    private int correctAnswers;
    private int totalQuestions;
    
    // Getters et Setters
    public QuizAttempt getAttempt() { return attempt; }
    public void setAttempt(QuizAttempt attempt) { this.attempt = attempt; }
    
    public Quiz getQuiz() { return quiz; }
    public void setQuiz(Quiz quiz) { this.quiz = quiz; }
    
    public List<StudentAnswer> getAnswers() { return answers; }
    public void setAnswers(List<StudentAnswer> answers) { this.answers = answers; }
    
    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }
    
    public List<SecurityViolation> getViolations() { return violations; }
    public void setViolations(List<SecurityViolation> violations) { this.violations = violations; }
    
    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }
    
    public long getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(long durationMinutes) { this.durationMinutes = durationMinutes; }
    
    public int getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }
    
    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }
    
    /**
     * Vérifie si l'étudiant a réussi le quiz (≥ 50%)
     * 
     * @return true si réussi, false sinon
     */
    public boolean isPassed() {
        return percentage >= 50.0;
    }
    
    /**
     * Retourne la réponse de l'étudiant pour une question donnée
     * Utile pour afficher les résultats dans la JSP
     * 
     * @param questionId L'ID de la question
     * @return La réponse de l'étudiant ou null si non répondu
     */
    public StudentAnswer getAnswerForQuestion(Long questionId) {
        return answers.stream()
            .filter(answer -> answer.getQuestionId().equals(questionId))
            .findFirst()
            .orElse(null);
    }
}
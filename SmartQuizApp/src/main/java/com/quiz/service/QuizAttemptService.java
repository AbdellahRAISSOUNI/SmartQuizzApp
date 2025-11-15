package com.quiz.service;

import com.quiz.dao.*;
import com.quiz.model.*;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * Service pour la gestion complète des tentatives de quiz
 * Contient toute la logique métier pour:
 * - Initialiser une tentative
 * - Sauvegarder les réponses
 * - Calculer le score
 * - Finaliser/Expirer/Terminer une tentative
 * - Récupérer les résultats
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
public class QuizAttemptService {
    
    private final QuizAttemptDAO attemptDAO;
    private final StudentAnswerDAO answerDAO;
    private final QuizDAO quizDAO;
    private final QuestionDAO questionDAO;
    private final SecurityViolationDAO violationDAO;
    
    public QuizAttemptService() {
        this.attemptDAO = new QuizAttemptDAO();
        this.answerDAO = new StudentAnswerDAO();
        this.quizDAO = new QuizDAO();
        this.questionDAO = new QuestionDAO();
        this.violationDAO = new SecurityViolationDAO();
    }
    
    /**
     * Initialise une nouvelle tentative de quiz
     * 
     * @param quizId L'ID du quiz
     * @param studentId L'ID de l'étudiant
     * @return La tentative créée avec son ID
     * @throws SQLException En cas d'erreur
     * @throws IllegalArgumentException Si le quiz n'existe pas
     */
    public QuizAttempt initializeAttempt(Long quizId, Long studentId) throws SQLException {
        // Récupérer le quiz pour avoir le score maximum
        Quiz quiz = quizDAO.findById(quizId);
        if (quiz == null) {
            throw new IllegalArgumentException("Quiz not found with ID: " + quizId);
        }
        
        // Vérifier que le quiz est actif
        if (!quiz.isActive()) {
            throw new IllegalStateException("Quiz is not active");
        }
        
        // Calculer le score maximum
        int maxScore = quiz.getTotalPoints();
        
        // Créer la tentative
        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuizId(quizId);
        attempt.setStudentId(studentId);
        attempt.setScore(0);
        attempt.setMaxScore(maxScore);
        attempt.setAttemptStatus(AttemptStatus.IN_PROGRESS);
        attempt.setStartTime(new Timestamp(System.currentTimeMillis()));
        
        // Sauvegarder en base
        Long attemptId = attemptDAO.createAttempt(attempt);
        attempt.setId(attemptId);
        
        System.out.println("✅ Attempt initialized: ID=" + attemptId + 
                         ", MaxScore=" + maxScore + ", Student=" + studentId);
        
        return attempt;
    }
    
    /**
     * Sauvegarde une réponse d'étudiant
     * 
     * @param attemptId L'ID de la tentative
     * @param questionId L'ID de la question
     * @param selectedOptionId L'ID de l'option sélectionnée
     * @return L'objet StudentAnswer créé
     * @throws SQLException En cas d'erreur
     * @throws IllegalArgumentException Si la tentative n'existe pas
     * @throws IllegalStateException Si la tentative n'est pas en cours
     */
    public StudentAnswer saveAnswer(Long attemptId, Long questionId, Long selectedOptionId) 
            throws SQLException {
        
        // Vérifier que la tentative existe et est en cours
        QuizAttempt attempt = attemptDAO.findById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found with ID: " + attemptId);
        }
        
        if (!attempt.getAttemptStatus().isInProgress()) {
            throw new IllegalStateException("Attempt is not in progress. Status: " + 
                                           attempt.getAttemptStatus().getName());
        }
        
        // Vérifier si l'option est correcte
        boolean isCorrect = questionDAO.isOptionCorrect(questionId, selectedOptionId);
        
        // Créer la réponse
        StudentAnswer answer = new StudentAnswer();
        answer.setQuizAttemptId(attemptId);
        answer.setQuestionId(questionId);
        answer.setSelectedOptionId(selectedOptionId);
        answer.setIsCorrect(isCorrect);
        answer.setAnsweredAt(new Timestamp(System.currentTimeMillis()));
        
        // Sauvegarder (ON DUPLICATE KEY UPDATE géré par le DAO)
        answerDAO.saveAnswer(answer);
        
        System.out.println("💾 Answer saved: Question=" + questionId + 
                         ", Option=" + selectedOptionId + 
                         ", Correct=" + isCorrect);
        
        return answer;
    }
    
    /**
     * Sauvegarde plusieurs réponses en une fois (soumission finale)
     * 
     * @param attemptId L'ID de la tentative
     * @param answers Liste des réponses (questionId -> optionId)
     * @throws SQLException En cas d'erreur
     */
    public void saveMultipleAnswers(Long attemptId, List<StudentAnswer> answers) 
            throws SQLException {
        for (StudentAnswer answer : answers) {
            answer.setQuizAttemptId(attemptId);
            
            // Vérifier si la réponse est correcte
            boolean isCorrect = questionDAO.isOptionCorrect(
                answer.getQuestionId(), 
                answer.getSelectedOptionId()
            );
            answer.setIsCorrect(isCorrect);
            
            answerDAO.saveAnswer(answer);
        }
        
        System.out.println("💾 Multiple answers saved: " + answers.size() + " answers");
    }
    
    /**
     * Calcule le score final d'une tentative
     * Compare les réponses de l'étudiant avec les bonnes réponses
     * 
     * @param attemptId L'ID de la tentative
     * @return Le score calculé
     * @throws SQLException En cas d'erreur
     * @throws IllegalArgumentException Si la tentative n'existe pas
     */
    public int calculateScore(Long attemptId) throws SQLException {
        // Récupérer la tentative
        QuizAttempt attempt = attemptDAO.findById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found with ID: " + attemptId);
        }
        
        // Récupérer toutes les réponses de la tentative
        List<StudentAnswer> answers = answerDAO.findByQuizAttemptId(attemptId);
        
        // Récupérer toutes les questions du quiz
        List<Question> questions = questionDAO.findByQuizId(attempt.getQuizId());
        
        int totalScore = 0;
        
        // Calculer le score pour chaque question
        for (Question question : questions) {
            // Trouver la réponse de l'étudiant pour cette question
            StudentAnswer studentAnswer = answers.stream()
                .filter(a -> a.getQuestionId().equals(question.getId()))
                .findFirst()
                .orElse(null);
            
            // Si l'étudiant a répondu et que la réponse est correcte
            if (studentAnswer != null && studentAnswer.getIsCorrect()) {
                totalScore += question.getPoints();
            }
        }
        
        System.out.println("📊 Score calculated: " + totalScore + "/" + attempt.getMaxScore());
        
        return totalScore;
    }
    
    /**
     * Finalise une tentative (calcul du score et mise à jour du statut)
     * Appelé quand l'étudiant soumet normalement le quiz
     * 
     * @param attemptId L'ID de la tentative
     * @return La tentative mise à jour avec le score
     * @throws SQLException En cas d'erreur
     * @throws IllegalArgumentException Si la tentative n'existe pas
     * @throws IllegalStateException Si la tentative n'est pas en cours
     */
    public QuizAttempt finalizeAttempt(Long attemptId) throws SQLException {
        // Récupérer la tentative
        QuizAttempt attempt = attemptDAO.findById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found with ID: " + attemptId);
        }
        
        // Vérifier que la tentative est en cours
        if (!attempt.getAttemptStatus().isInProgress()) {
            throw new IllegalStateException("Attempt is not in progress. Status: " + 
                                           attempt.getAttemptStatus().getName());
        }
        
        // Calculer le score
        int score = calculateScore(attemptId);
        
        // Mettre à jour la tentative
        attempt.setScore(score);
        attempt.setEndTime(new Timestamp(System.currentTimeMillis()));
        attempt.setAttemptStatus(AttemptStatus.COMPLETED);
        
        // Sauvegarder
        boolean updated = attemptDAO.updateAttempt(attempt);
        
        if (!updated) {
            throw new SQLException("Failed to update attempt");
        }
        
        System.out.println("✅ Attempt finalized: Score=" + score + 
                         ", Percentage=" + attempt.getPercentage() + "%");
        
        return attempt;
    }
    
    /**
     * Récupère les résultats détaillés d'une tentative
     * 
     * @param attemptId L'ID de la tentative
     * @return Un objet QuizResult avec tous les détails
     * @throws SQLException En cas d'erreur
     * @throws IllegalArgumentException Si la tentative n'existe pas
     */
    public QuizResult getAttemptResults(Long attemptId) throws SQLException {
        QuizAttempt attempt = attemptDAO.findById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found with ID: " + attemptId);
        }
        
        Quiz quiz = quizDAO.findById(attempt.getQuizId());
        List<StudentAnswer> answers = answerDAO.findByQuizAttemptId(attemptId);
        List<Question> questions = questionDAO.findByQuizId(attempt.getQuizId());
        List<SecurityViolation> violations = violationDAO.findByAttemptId(attemptId);
        
        // Créer l'objet résultat
        QuizResult result = new QuizResult();
        result.setAttempt(attempt);
        result.setQuiz(quiz);
        result.setAnswers(answers);
        result.setQuestions(questions);
        result.setViolations(violations);
        result.setPercentage(attempt.getPercentage());
        result.setDurationMinutes(attempt.getDurationInMinutes());
        
        // Calculer le nombre de réponses correctes
        long correctCount = answers.stream()
            .filter(StudentAnswer::getIsCorrect)
            .count();
        result.setCorrectAnswers((int) correctCount);
        result.setTotalQuestions(questions.size());
        
        return result;
    }
    
    /**
     * Termine une tentative en cas d'expiration du temps
     * 
     * @param attemptId L'ID de la tentative
     * @return La tentative mise à jour
     * @throws SQLException En cas d'erreur
     */
    public QuizAttempt expireAttempt(Long attemptId) throws SQLException {
        QuizAttempt attempt = attemptDAO.findById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found with ID: " + attemptId);
        }
        
        // Calculer le score avec les réponses déjà données
        int score = calculateScore(attemptId);
        
        attempt.setScore(score);
        attempt.setEndTime(new Timestamp(System.currentTimeMillis()));
        attempt.setAttemptStatus(AttemptStatus.EXPIRED);
        
        attemptDAO.updateAttempt(attempt);
        
        System.out.println("⏱️ Attempt expired: Score=" + score);
        
        return attempt;
    }
    
    /**
     * Termine une tentative en cas de violations de sécurité
     * 
     * @param attemptId L'ID de la tentative
     * @return La tentative mise à jour
     * @throws SQLException En cas d'erreur
     */
    public QuizAttempt terminateAttempt(Long attemptId) throws SQLException {
        QuizAttempt attempt = attemptDAO.findById(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found with ID: " + attemptId);
        }
        
        // Calculer le score avec les réponses déjà données
        int score = calculateScore(attemptId);
        
        attempt.setScore(score);
        attempt.setEndTime(new Timestamp(System.currentTimeMillis()));
        attempt.setAttemptStatus(AttemptStatus.TERMINATED);
        
        attemptDAO.updateAttempt(attempt);
        
        int violations = violationDAO.countViolations(attemptId);
        System.out.println("⚠️ Attempt terminated: Score=" + score + 
                         ", Violations=" + violations);
        
        return attempt;
    }
    
    /**
     * Récupère une tentative par son ID
     * 
     * @param attemptId L'ID de la tentative
     * @return La tentative trouvée
     * @throws SQLException En cas d'erreur
     */
    public QuizAttempt getAttempt(Long attemptId) throws SQLException {
        return attemptDAO.findById(attemptId);
    }
    
    /**
     * Récupère toutes les tentatives d'un étudiant
     * 
     * @param studentId L'ID de l'étudiant
     * @return Liste des tentatives
     * @throws SQLException En cas d'erreur
     */
    public List<QuizAttempt> getStudentAttempts(Long studentId) throws SQLException {
        return attemptDAO.findByStudentId(studentId);
    }
    
    /**
     * Récupère toutes les tentatives d'un quiz
     * 
     * @param quizId L'ID du quiz
     * @return Liste des tentatives
     * @throws SQLException En cas d'erreur
     */
    public List<QuizAttempt> getQuizAttempts(Long quizId) throws SQLException {
        return attemptDAO.findByQuizId(quizId);
    }
    
    /**
     * Compte le nombre de violations pour une tentative
     * 
     * @param attemptId L'ID de la tentative
     * @return Le nombre de violations
     * @throws SQLException En cas d'erreur
     */
    public int getViolationCount(Long attemptId) throws SQLException {
        return violationDAO.countViolations(attemptId);
    }
}

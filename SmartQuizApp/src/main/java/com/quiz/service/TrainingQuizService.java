package com.quiz.service;

import com.quiz.model.*;
import com.quiz.dao.*;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.*;

/**
 * Service pour la gestion des quiz de mode entraînement
 * Responsable de:
 * - Upload et traitement des PDF
 * - Génération de quiz via l'API Gemini
 * - Évaluation des réponses
 * - Génération de feedback
 */
public class TrainingQuizService {
    
    private static final Logger logger = LoggerFactory.getLogger(TrainingQuizService.class);
    private final QuizDAO quizDAO;
    private final QuestionDAO questionDAO;
    private final OptionDAO optionDAO;
    private final StudentAnswerDAO studentAnswerDAO;
    private final QuizAttemptDAO quizAttemptDAO;
    private final GeminiApiService geminiAPIService;
    private final PDFProcessingService pdfService;
    private final Gson gson;
    
    public TrainingQuizService() {
        this.quizDAO = new QuizDAO();
        this.questionDAO = new QuestionDAO();
        this.optionDAO = new OptionDAO();
        this.studentAnswerDAO = new StudentAnswerDAO();
        this.quizAttemptDAO = new QuizAttemptDAO();
        this.geminiAPIService = new GeminiApiService();
        this.pdfService = new PDFProcessingService();
        this.gson = new Gson();
    }
    
    /**
     * Crée un quiz d'entraînement à partir d'un PDF
     * @param pdfContent Le contenu du PDF
     * @param pdfFileName Le nom du fichier
     * @param studentId L'ID de l'étudiant
     * @param numberOfQuestions Le nombre de questions à générer
     * @param questionType Le type de questions (QCM ou QCU)
     * @param difficultyLevel Le niveau de difficulté
     * @return L'ID du quiz créé
     */
    public Long generateTrainingQuizFromPDF(byte[] pdfContent, String pdfFileName, 
                                            Long studentId, int numberOfQuestions,
                                            QuestionType questionType, DifficultyLevel difficultyLevel) 
            throws SQLException, Exception {
        
        logger.info("Génération d'un quiz d'entraînement à partir du PDF: {}", pdfFileName);
        
        // Extraire le texte du PDF
        String pdfText = pdfService.extractTextFromPDF(pdfContent);
        logger.info("Texte extrait du PDF, longueur: {} caractères", pdfText.length());
        
        // Générer les questions via Gemini API
        String quizJSON = geminiAPIService.generateQuiz(pdfText, numberOfQuestions, 
                                                         questionType, difficultyLevel);
        
        logger.info("Quiz généré par Gemini API");
        
        // Créer le quiz en base de données
        Quiz quiz = new Quiz();
        quiz.setTitle("Quiz Entraînement - " + pdfFileName.replaceAll("\\.pdf$", ""));
        quiz.setDescription("Quiz généré automatiquement à partir du PDF: " + pdfFileName);
        quiz.setDifficultyLevel(difficultyLevel);
        quiz.setTimeLimit(numberOfQuestions * 2); // 2 minutes par question
        quiz.setQuizType(QuizType.TRAINING);
        quiz.setOwnerId(studentId);
        quiz.setActive(true);
        
        Long quizId = quizDAO.create(quiz);
        logger.info("Quiz créé avec l'ID: {}", quizId);
        
        // Parser et insérer les questions et options
        parseAndInsertQuestions(quizJSON, quizId, questionType);
        
        return quizId;
    }
    
    /**
     * Parse le JSON généré par Gemini et insère les questions/options en BD
     */
    private void parseAndInsertQuestions(String quizJSON, Long quizId, QuestionType questionType) 
            throws SQLException {
        
        try {
            JsonObject jsonObject = gson.fromJson(quizJSON, JsonObject.class);
            JsonArray questionsArray = jsonObject.getAsJsonArray("questions");
            
            int questionOrder = 1;
            for (int i = 0; i < questionsArray.size(); i++) {
                JsonObject qObj = questionsArray.get(i).getAsJsonObject();
                
                // Créer la question
                Question question = new Question();
                question.setQuizId(quizId);
                question.setText(qObj.get("text").getAsString());
                question.setQuestionType(questionType);
                question.setPoints(1);
                question.setOrder(questionOrder++);
                
                Long questionId = questionDAO.create(question);
                
                // Créer les options
                JsonArray optionsArray = qObj.getAsJsonArray("options");
                int optionOrder = 1;
                for (int j = 0; j < optionsArray.size(); j++) {
                    JsonObject optObj = optionsArray.get(j).getAsJsonObject();
                    
                    Option option = new Option();
                    option.setQuestionId(questionId);
                    option.setText(optObj.get("text").getAsString());
                    option.setCorrect(optObj.get("isCorrect").getAsBoolean());
                    option.setOrder(optionOrder++);
                    
                    optionDAO.create(option);
                }
                
                logger.info("Question {} insérée avec {} options", questionId, optionsArray.size());
            }
            
        } catch (Exception e) {
            logger.error("Erreur lors du parsing du JSON Gemini", e);
            throw new SQLException("Erreur lors de l'insertion des questions", e);
        }
    }
    
    /**
     * Démarre une tentative de quiz d'entraînement
     * @param quizId L'ID du quiz
     * @param studentId L'ID de l'étudiant
     * @return L'ID de la tentative créée
     */
    public Long startTrainingAttempt(Long quizId, Long studentId) throws SQLException {
        Quiz quiz = quizDAO.findById(quizId);
        
        if (quiz == null) {
            throw new SQLException("Quiz non trouvé: " + quizId);
        }
        
        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuizId(quizId);
        attempt.setStudentId(studentId);
        attempt.setMaxScore(quiz.getTotalPoints());
        attempt.setAttemptStatus(AttemptStatus.IN_PROGRESS);
        
        Long attemptId = quizAttemptDAO.createAttempt(attempt);
        logger.info("Tentative d'entraînement créée: {} pour le quiz: {}", attemptId, quizId);
        
        return attemptId;
    }
    
    /**
     * Enregistre la réponse d'un étudiant
     * @param attemptId L'ID de la tentative
     * @param questionId L'ID de la question
     * @param selectedOptionId L'ID de l'option sélectionnée
     */
    public void recordAnswer(Long attemptId, Long questionId, Long selectedOptionId) throws SQLException {
        StudentAnswer answer = new StudentAnswer();
        answer.setQuizAttemptId(attemptId);
        answer.setQuestionId(questionId);
        answer.setSelectedOptionId(selectedOptionId);
        // isCorrect sera calculé lors de l'évaluation
        answer.setIsCorrect(null);
        
        studentAnswerDAO.create(answer);
        logger.info("Réponse enregistrée pour la question: {}", questionId);
    }
    
    /**
     * Évalue les réponses d'un étudiant pour une tentative
     * @param attemptId L'ID de la tentative
     * @return L'objet QuizAttempt avec le score calculé
     */
    public QuizAttempt evaluateAttempt(Long attemptId) throws SQLException {
        QuizAttempt attempt = quizAttemptDAO.findById(attemptId);
        
        if (attempt == null) {
            throw new SQLException("Tentative non trouvée: " + attemptId);
        }
        
        // Récupérer toutes les réponses de l'étudiant
        List<StudentAnswer> answers = studentAnswerDAO.findByQuizAttemptId(attemptId);
        
        // Récupérer le quiz
        Quiz quiz = quizDAO.findById(attempt.getQuizId());
        int totalScore = 0;
        
        // Évaluer chaque réponse
        for (StudentAnswer answer : answers) {
            Question question = questionDAO.findById(answer.getQuestionId());
            boolean isCorrect = false;
            
            if (answer.getSelectedOptionId() != null) {
                isCorrect = questionDAO.isOptionCorrect(answer.getQuestionId(), 
                                                        answer.getSelectedOptionId());
            }
            
            answer.setIsCorrect(isCorrect);
            studentAnswerDAO.update(answer);
            
            if (isCorrect) {
                totalScore += question.getPoints();
            }
        }
        
        // Mettre à jour le score de la tentative
        attempt.setScore(totalScore);
        attempt.setAttemptStatus(AttemptStatus.COMPLETED);
        attempt.setEndTime(new Timestamp(System.currentTimeMillis()));
        quizAttemptDAO.updateAttempt(attempt);
        
        logger.info("Tentative {} évaluée: score = {}/{}", attemptId, totalScore, attempt.getMaxScore());
        
        return attempt;
    }
    
    /**
     * Génère le feedback détaillé pour une tentative
     * @param attemptId L'ID de la tentative
     * @return Une map contenant le feedback détaillé
     */
    public Map<String, Object> generateDetailedFeedback(Long attemptId) throws SQLException {
        QuizAttempt attempt = quizAttemptDAO.findById(attemptId);
        
        if (attempt == null) {
            throw new SQLException("Tentative non trouvée: " + attemptId);
        }
        
        Quiz quiz = quizDAO.findById(attempt.getQuizId());
        List<StudentAnswer> answers = studentAnswerDAO.findByQuizAttemptId(attemptId);
        
        Map<String, Object> feedback = new LinkedHashMap<>();
        List<Map<String, Object>> questionFeedbacks = new ArrayList<>();
        
        // Calculer les statistiques générales
        int correctCount = 0;
        long duration = attempt.getDurationInMinutes();
        
        for (StudentAnswer answer : answers) {
            Question question = questionDAO.findById(answer.getQuestionId());
            Option correctOption = question.getCorrectOptions().isEmpty() ? null : question.getCorrectOptions().get(0);
            
            Map<String, Object> qFeedback = new LinkedHashMap<>();
            qFeedback.put("questionId", answer.getQuestionId());
            qFeedback.put("text", question.getText());
            qFeedback.put("points", question.getPoints());
            
            Option selectedOption = null;
            if (answer.getSelectedOptionId() != null) {
                selectedOption = optionDAO.findById(answer.getSelectedOptionId());
            }
            
            qFeedback.put("studentAnswer", selectedOption != null ? selectedOption.getText() : "Pas de réponse");
            qFeedback.put("correctAnswer", correctOption != null ? correctOption.getText() : "N/A");
            qFeedback.put("isCorrect", answer.getIsCorrect() != null && answer.getIsCorrect());
            qFeedback.put("explanation", generateExplanation(question, selectedOption, correctOption));
            
            questionFeedbacks.add(qFeedback);
            
            if (answer.getIsCorrect() != null && answer.getIsCorrect()) {
                correctCount++;
            }
        }
        
        // Compléter le feedback global
        feedback.put("attemptId", attemptId);
        feedback.put("quizTitle", quiz.getTitle());
        feedback.put("score", attempt.getScore());
        feedback.put("maxScore", attempt.getMaxScore());
        feedback.put("percentage", attempt.getPercentage());
        feedback.put("totalQuestions", answers.size());
        feedback.put("correctAnswers", correctCount);
        feedback.put("durationMinutes", duration);
        feedback.put("status", attempt.getAttemptStatus().getName());
        feedback.put("questionFeedbacks", questionFeedbacks);
        
        // Ajouter un message de performance
        feedback.put("performanceMessage", generatePerformanceMessage(attempt.getPercentage()));
        
        logger.info("Feedback généré pour la tentative: {}", attemptId);
        
        return feedback;
    }
    
    /**
     * Génère une explication pour une question
     */
    private String generateExplanation(Question question, Option selected, Option correct) {
        StringBuilder explanation = new StringBuilder();
        explanation.append("La bonne réponse est: ").append(correct.getText());
        
        if (selected != null && !selected.getId().equals(correct.getId())) {
            explanation.append(". Vous avez sélectionné: ").append(selected.getText());
        }
        
        return explanation.toString();
    }
    
    /**
     * Génère un message de performance basé sur le pourcentage
     */
    private String generatePerformanceMessage(double percentage) {
        if (percentage >= 90) {
            return "Excellent! Vous avez une très bonne maîtrise du sujet.";
        } else if (percentage >= 75) {
            return "Très bien! Vous avez une bonne compréhension du sujet.";
        } else if (percentage >= 60) {
            return "Bon travail! Continuez à vous entraîner pour améliorer votre score.";
        } else if (percentage >= 50) {
            return "Vous progressez. Concentrez-vous sur les domaines où vous avez des difficultés.";
        } else {
            return "Il y a des domaines à améliorer. Étudiez davantage le contenu et réessayez.";
        }
    }
    
    /**
     * Récupère tous les quiz d'entraînement
     * @return Liste des quiz d'entraînement
     */
    public List<Quiz> getAllTrainingQuizzes() throws SQLException {
        return quizDAO.findTrainingQuizzes();
    }
    
    /**
     * Récupère les quiz d'entraînement d'un étudiant
     * @param studentId L'ID de l'étudiant
     * @return Liste des quiz créés par l'étudiant
     */
    public List<Quiz> getStudentTrainingQuizzes(Long studentId) throws SQLException {
        return quizDAO.findByOwnerId(studentId);
    }
}
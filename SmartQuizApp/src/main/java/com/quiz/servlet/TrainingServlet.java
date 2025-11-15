package com.quiz.servlet;

import com.quiz.model.*;
import com.quiz.service.TrainingQuizService;
import com.quiz.util.JWTUtil;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.sql.SQLException;
import java.util.*;

/**
 * Servlet pour gérer le mode entraînement
 * Endpoints:
 * - POST /api/training/generate - Générer un quiz à partir d'un PDF
 * - POST /api/training/start - Démarrer une tentative
 * - POST /api/training/answer - Enregistrer une réponse
 * - POST /api/training/submit - Soumettre la tentative et évaluer
 * - GET /api/training/feedback - Récupérer le feedback
 * - GET /api/training/quizzes - Lister les quiz d'entraînement
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/api/training/*")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 10 * 1024 * 1024,
    maxRequestSize = 15 * 1024 * 1024
)
public class TrainingServlet extends HttpServlet {
    
    private static final Logger logger = LoggerFactory.getLogger(TrainingServlet.class);
    private TrainingQuizService trainingService;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        super.init();
        this.trainingService = new TrainingQuizService();
        this.gson = new Gson();
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        String pathInfo = req.getPathInfo();
        resp.setHeader("Content-Type", "application/json");
        
        try {
            // Vérifier l'authentification
            String token = extractToken(req);
            if (token == null || !JWTUtil.validateToken(token)) {
                sendErrorResponse(resp, HttpServletResponse.SC_UNAUTHORIZED, 
                                 "Token manquant ou invalide");
                return;
            }
            
            Long studentId = JWTUtil.getUserIdFromToken(token);
            
            if (pathInfo.equals("/generate")) {
                handleGenerateQuiz(req, resp, studentId);
            } else if (pathInfo.equals("/start")) {
                handleStartAttempt(req, resp, studentId);
            } else if (pathInfo.equals("/answer")) {
                handleRecordAnswer(req, resp);
            } else if (pathInfo.equals("/submit")) {
                handleSubmitAttempt(req, resp);
            } else {
                sendErrorResponse(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint non trouvé");
            }
            
        } catch (SQLException e) {
            logger.error("Erreur base de données", e);
            sendErrorResponse(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                            "Erreur base de données: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Erreur serveur", e);
            sendErrorResponse(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                            "Erreur serveur: " + e.getMessage());
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        String pathInfo = req.getPathInfo();
        resp.setHeader("Content-Type", "application/json");
        
        try {
            String token = extractToken(req);
            if (token == null || !JWTUtil.validateToken(token)) {
                sendErrorResponse(resp, HttpServletResponse.SC_UNAUTHORIZED, 
                                 "Token manquant ou invalide");
                return;
            }
            
            Long studentId = JWTUtil.getUserIdFromToken(token);
            
            if (pathInfo.equals("/feedback")) {
                handleGetFeedback(req, resp);
            } else if (pathInfo.equals("/quizzes")) {
                handleListQuizzes(req, resp, studentId);
            } else {
                sendErrorResponse(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint non trouvé");
            }
            
        } catch (SQLException e) {
            logger.error("Erreur base de données", e);
            sendErrorResponse(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                            "Erreur base de données: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Erreur serveur", e);
            sendErrorResponse(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                            "Erreur serveur: " + e.getMessage());
        }
    }
    
    /**
     * Gère la génération d'un quiz à partir d'un PDF
     */
    private void handleGenerateQuiz(HttpServletRequest req, HttpServletResponse resp, Long studentId) 
            throws ServletException, IOException, SQLException, Exception {
        
        // Récupérer le fichier PDF
        Part filePart = req.getPart("file");
        if (filePart == null || filePart.getSize() == 0) {
            sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, "Aucun fichier fourni");
            return;
        }
        
        // Vérifier le type de fichier
        String contentType = filePart.getContentType();
        if (!contentType.equals("application/pdf")) {
            sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, 
                            "Le fichier doit être un PDF");
            return;
        }
        
        // Récupérer les paramètres
        int numberOfQuestions = Integer.parseInt(req.getParameter("numberOfQuestions"));
        QuestionType questionType = QuestionType.fromName(req.getParameter("questionType"));
        DifficultyLevel difficultyLevel = DifficultyLevel.fromName(req.getParameter("difficultyLevel"));
        
        // Valider les paramètres
        if (numberOfQuestions < 1 || numberOfQuestions > 50) {
            sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, 
                            "Le nombre de questions doit être entre 1 et 50");
            return;
        }
        
        // Lire le contenu du fichier
        byte[] fileContent = filePart.getInputStream().readAllBytes();
        String fileName = filePart.getSubmittedFileName();
        
        logger.info("Génération d'un quiz pour l'étudiant: {} avec le fichier: {}", 
                   studentId, fileName);
        
        // Générer le quiz
        Long quizId = trainingService.generateTrainingQuizFromPDF(fileContent, fileName, 
                                                                   studentId, numberOfQuestions,
                                                                   questionType, difficultyLevel);
        
        // Répondre avec succès
        JsonObject response = new JsonObject();
        response.addProperty("success", true);
        response.addProperty("message", "Quiz généré avec succès");
        response.addProperty("quizId", quizId);
        
        resp.getWriter().write(gson.toJson(response));
        logger.info("Quiz généré avec succès: {}", quizId);
    }
    
    /**
     * Gère le démarrage d'une tentative
     */
    private void handleStartAttempt(HttpServletRequest req, HttpServletResponse resp, Long studentId) 
            throws IOException, SQLException {
        
        JsonObject requestBody = gson.fromJson(
            new String(req.getInputStream().readAllBytes()), JsonObject.class);
        
        Long quizId = requestBody.get("quizId").getAsLong();
        
        logger.info("Démarrage d'une tentative pour l'étudiant: {} et le quiz: {}", 
                   studentId, quizId);
        
        Long attemptId = trainingService.startTrainingAttempt(quizId, studentId);
        
        JsonObject response = new JsonObject();
        response.addProperty("success", true);
        response.addProperty("message", "Tentative démarrée");
        response.addProperty("attemptId", attemptId);
        
        resp.getWriter().write(gson.toJson(response));
    }
    
    /**
     * Gère l'enregistrement d'une réponse
     */
    private void handleRecordAnswer(HttpServletRequest req, HttpServletResponse resp) 
            throws IOException, SQLException {
        
        JsonObject requestBody = gson.fromJson(
            new String(req.getInputStream().readAllBytes()), JsonObject.class);
        
        Long attemptId = requestBody.get("attemptId").getAsLong();
        Long questionId = requestBody.get("questionId").getAsLong();
        Long selectedOptionId = requestBody.get("selectedOptionId").getAsLong();
        
        logger.info("Enregistrement d'une réponse pour la question: {}", questionId);
        
        trainingService.recordAnswer(attemptId, questionId, selectedOptionId);
        
        JsonObject response = new JsonObject();
        response.addProperty("success", true);
        response.addProperty("message", "Réponse enregistrée");
        
        resp.getWriter().write(gson.toJson(response));
    }
    
    /**
     * Gère la soumission d'une tentative
     */
    private void handleSubmitAttempt(HttpServletRequest req, HttpServletResponse resp) 
            throws IOException, SQLException {
        
        JsonObject requestBody = gson.fromJson(
            new String(req.getInputStream().readAllBytes()), JsonObject.class);
        
        Long attemptId = requestBody.get("attemptId").getAsLong();
        
        logger.info("Soumission de la tentative: {}", attemptId);
        
        // Évaluer la tentative
        QuizAttempt attempt = trainingService.evaluateAttempt(attemptId);
        
        // Générer le feedback
        Map<String, Object> feedback = trainingService.generateDetailedFeedback(attemptId);
        
        JsonObject response = new JsonObject();
        response.addProperty("success", true);
        response.addProperty("message", "Tentative évaluée avec succès");
        response.addProperty("score", attempt.getScore());
        response.addProperty("maxScore", attempt.getMaxScore());
        response.addProperty("percentage", attempt.getPercentage());
        response.add("feedback", gson.toJsonTree(feedback));
        
        resp.getWriter().write(gson.toJson(response));
    }
    
    /**
     * Gère la récupération du feedback
     */
    private void handleGetFeedback(HttpServletRequest req, HttpServletResponse resp) 
            throws IOException, SQLException {
        
        Long attemptId = Long.parseLong(req.getParameter("attemptId"));
        
        logger.info("Récupération du feedback pour la tentative: {}", attemptId);
        
        Map<String, Object> feedback = trainingService.generateDetailedFeedback(attemptId);
        
        JsonObject response = new JsonObject();
        response.addProperty("success", true);
        response.add("feedback", gson.toJsonTree(feedback));
        
        resp.getWriter().write(gson.toJson(response));
    }
    
    /**
     * Gère la liste des quiz d'entraînement
     */
    private void handleListQuizzes(HttpServletRequest req, HttpServletResponse resp, Long studentId) 
            throws IOException, SQLException {
        
        String filter = req.getParameter("filter");
        List<Quiz> quizzes;
        
        if ("personal".equals(filter)) {
            logger.info("Récupération des quiz personnels de l'étudiant: {}", studentId);
            quizzes = trainingService.getStudentTrainingQuizzes(studentId);
        } else {
            logger.info("Récupération de tous les quiz d'entraînement");
            quizzes = trainingService.getAllTrainingQuizzes();
        }
        
        List<Map<String, Object>> quizData = new ArrayList<>();
        for (Quiz quiz : quizzes) {
            Map<String, Object> qData = new LinkedHashMap<>();
            qData.put("id", quiz.getId());
            qData.put("title", quiz.getTitle());
            qData.put("description", quiz.getDescription());
            qData.put("difficulty", quiz.getDifficultyLevel().getName());
            qData.put("questionsCount", quiz.getQuestions().size());
            qData.put("totalPoints", quiz.getTotalPoints());
            qData.put("createdAt", quiz.getCreatedAt());
            quizData.add(qData);
        }
        
        JsonObject response = new JsonObject();
        response.addProperty("success", true);
        response.add("quizzes", gson.toJsonTree(quizData));
        
        resp.getWriter().write(gson.toJson(response));
    }
    
    /**
     * Extrait le token JWT du header
     */
    private String extractToken(HttpServletRequest req) {
        String authHeader = req.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
    
    /**
     * Envoie une réponse d'erreur en JSON
     */
    private void sendErrorResponse(HttpServletResponse resp, int status, String message) 
            throws IOException {
        resp.setStatus(status);
        JsonObject error = new JsonObject();
        error.addProperty("success", false);
        error.addProperty("error", message);
        resp.getWriter().write(gson.toJson(error));
    }
}
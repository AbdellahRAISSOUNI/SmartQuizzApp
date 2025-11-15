package com.quiz.servlet;

import com.google.gson.Gson;
import com.quiz.model.*;
import com.quiz.service.QuizAttemptService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur pour gérer les tentatives de quiz
 * 
 * Endpoints:
 * - POST /quiz-attempt/start : Démarrer une tentative
 * - POST /quiz-attempt/save-answer : Sauvegarder une réponse
 * - POST /quiz-attempt/submit : Soumettre le quiz complet
 * - GET /quiz-attempt/results : Récupérer les résultats
 * - GET /quiz-attempt/ : Liste des endpoints disponibles (pour test)
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/quiz-attempt/*")
public class QuizAttemptServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizAttemptService attemptService;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        this.attemptService = new QuizAttemptService();
        this.gson = new Gson();
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        
        // Handle root path or null pathInfo
        if (pathInfo == null || pathInfo.equals("/")) {
            sendApiInfo(response);
            return;
        }
        
        try {
            switch (pathInfo) {
                case "/start":
                    startAttempt(request, response);
                    break;
                case "/save-answer":
                    saveAnswer(request, response);
                    break;
                case "/submit":
                    submitQuiz(request, response);
                    break;
                case "/expire":
                    expireAttempt(request, response);
                    break;
                case "/terminate":
                    terminateAttempt(request, response);
                    break;
                default:
                    sendErrorResponse(response, 404, "Endpoint not found: " + pathInfo);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(response, 500, "Internal server error: " + e.getMessage());
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String pathInfo = request.getPathInfo();
        
        // Handle root path - show available endpoints
        if (pathInfo == null || pathInfo.equals("/")) {
            sendApiInfo(response);
            return;
        }
        
        try {
            if (pathInfo.equals("/results")) {
                getResults(request, response);
            } else if (pathInfo.equals("/test")) {
                testEndpoint(request, response);
            } else {
                sendErrorResponse(response, 404, "Endpoint not found: " + pathInfo);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(response, 500, "Internal server error: " + e.getMessage());
        }
    }
    
    /**
     * Affiche les endpoints disponibles (pour documentation/test)
     */
    private void sendApiInfo(HttpServletResponse response) throws IOException {
        Map<String, Object> apiInfo = new HashMap<>();
        apiInfo.put("service", "Quiz Attempt API");
        apiInfo.put("version", "1.0");
        apiInfo.put("status", "running");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("POST /quiz-attempt/start", "Démarrer une tentative de quiz");
        endpoints.put("POST /quiz-attempt/save-answer", "Sauvegarder une réponse");
        endpoints.put("POST /quiz-attempt/submit", "Soumettre le quiz complet");
        endpoints.put("POST /quiz-attempt/expire", "Expirer une tentative (timeout)");
        endpoints.put("POST /quiz-attempt/terminate", "Terminer une tentative (violations)");
        endpoints.put("GET /quiz-attempt/results?attemptId=X", "Récupérer les résultats");
        endpoints.put("GET /quiz-attempt/test", "Tester la connexion");
        
        apiInfo.put("endpoints", endpoints);
        
        sendJsonResponse(response, 200, apiInfo);
    }
    
    /**
     * Endpoint de test pour vérifier que le servlet fonctionne
     */
    private void testEndpoint(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Map<String, Object> testResponse = new HashMap<>();
        testResponse.put("success", true);
        testResponse.put("message", "Quiz Attempt Servlet is working!");
        testResponse.put("timestamp", System.currentTimeMillis());
        
        sendJsonResponse(response, 200, testResponse);
    }
    
    /**
     * Démarre une nouvelle tentative de quiz
     * POST /quiz-attempt/start
     * Body: { "quizId": 1, "studentId": 2 }
     */
    private void startAttempt(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        try {
            // Lire les paramètres
            Map<String, Object> params = parseJsonRequest(request);
            Long quizId = getLongParam(params, "quizId");
            Long studentId = getLongParam(params, "studentId");
            
            if (quizId == null || studentId == null) {
                sendErrorResponse(response, 400, "Missing quizId or studentId");
                return;
            }
            
            // Initialiser la tentative
            QuizAttempt attempt = attemptService.initializeAttempt(quizId, studentId);
            
            // Sauvegarder l'ID de la tentative en session
            HttpSession session = request.getSession();
            session.setAttribute("currentAttemptId", attempt.getId());
            session.setAttribute("attemptStartTime", System.currentTimeMillis());
            
            // Réponse JSON
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", true);
            responseData.put("attemptId", attempt.getId());
            responseData.put("maxScore", attempt.getMaxScore());
            responseData.put("message", "Attempt started successfully");
            
            sendJsonResponse(response, 200, responseData);
            
        } catch (SQLException e) {
            e.printStackTrace();
            sendErrorResponse(response, 500, "Database error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            sendErrorResponse(response, 404, e.getMessage());
        }
    }
    
    /**
     * Sauvegarde une réponse individuelle
     * POST /quiz-attempt/save-answer
     * Body: { "attemptId": 1, "questionId": 5, "optionId": 12 }
     */
    private void saveAnswer(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        try {
            Map<String, Object> params = parseJsonRequest(request);
            Long attemptId = getLongParam(params, "attemptId");
            Long questionId = getLongParam(params, "questionId");
            Long optionId = getLongParam(params, "optionId");
            
            if (attemptId == null || questionId == null || optionId == null) {
                sendErrorResponse(response, 400, "Missing required parameters");
                return;
            }
            
            // Vérifier que la tentative est en cours
            QuizAttempt attempt = attemptService.getAttempt(attemptId);
            if (attempt == null) {
                sendErrorResponse(response, 404, "Attempt not found");
                return;
            }
            
            if (!attempt.getAttemptStatus().isInProgress()) {
                sendErrorResponse(response, 400, "Attempt is not in progress");
                return;
            }
            
            // Sauvegarder la réponse
            StudentAnswer answer = attemptService.saveAnswer(attemptId, questionId, optionId);
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", true);
            responseData.put("answerId", answer.getId());
            responseData.put("isCorrect", answer.getIsCorrect());
            responseData.put("message", "Answer saved successfully");
            
            sendJsonResponse(response, 200, responseData);
            
        } catch (SQLException e) {
            e.printStackTrace();
            sendErrorResponse(response, 500, "Database error: " + e.getMessage());
        }
    }
    
    /**
     * Soumet le quiz complet et calcule le score
     * POST /quiz-attempt/submit
     * Body: { "attemptId": 1 }
     */
    private void submitQuiz(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        try {
            Map<String, Object> params = parseJsonRequest(request);
            Long attemptId = getLongParam(params, "attemptId");
            
            if (attemptId == null) {
                sendErrorResponse(response, 400, "Missing attemptId");
                return;
            }
            
            // Finaliser la tentative
            QuizAttempt attempt = attemptService.finalizeAttempt(attemptId);
            
            // Récupérer les résultats détaillés
            QuizResult result = attemptService.getAttemptResults(attemptId);
            
            // Nettoyer la session
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.removeAttribute("currentAttemptId");
                session.removeAttribute("attemptStartTime");
            }
            
            // Préparer la réponse
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", true);
            responseData.put("score", attempt.getScore());
            responseData.put("maxScore", attempt.getMaxScore());
            responseData.put("percentage", result.getPercentage());
            responseData.put("passed", result.isPassed());
            responseData.put("duration", result.getDurationMinutes());
            responseData.put("status", attempt.getAttemptStatus().getName());
            responseData.put("message", "Quiz submitted successfully");
            
            sendJsonResponse(response, 200, responseData);
            
        } catch (SQLException e) {
            e.printStackTrace();
            sendErrorResponse(response, 500, "Database error: " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            sendErrorResponse(response, 400, e.getMessage());
        }
    }
    
    /**
     * Expire automatiquement une tentative (temps écoulé)
     * POST /quiz-attempt/expire
     * Body: { "attemptId": 1 }
     */
    private void expireAttempt(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        try {
            Map<String, Object> params = parseJsonRequest(request);
            Long attemptId = getLongParam(params, "attemptId");
            
            if (attemptId == null) {
                sendErrorResponse(response, 400, "Missing attemptId");
                return;
            }
            
            QuizAttempt attempt = attemptService.expireAttempt(attemptId);
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", true);
            responseData.put("score", attempt.getScore());
            responseData.put("maxScore", attempt.getMaxScore());
            responseData.put("status", "EXPIRED");
            responseData.put("message", "Quiz expired due to timeout");
            
            sendJsonResponse(response, 200, responseData);
            
        } catch (SQLException e) {
            sendErrorResponse(response, 500, "Database error: " + e.getMessage());
        }
    }
    
    /**
     * Termine une tentative pour violation de sécurité
     * POST /quiz-attempt/terminate
     * Body: { "attemptId": 1 }
     */
    private void terminateAttempt(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        try {
            Map<String, Object> params = parseJsonRequest(request);
            Long attemptId = getLongParam(params, "attemptId");
            
            if (attemptId == null) {
                sendErrorResponse(response, 400, "Missing attemptId");
                return;
            }
            
            QuizAttempt attempt = attemptService.terminateAttempt(attemptId);
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", true);
            responseData.put("score", attempt.getScore());
            responseData.put("maxScore", attempt.getMaxScore());
            responseData.put("status", "TERMINATED");
            responseData.put("message", "Quiz terminated due to security violations");
            
            sendJsonResponse(response, 200, responseData);
            
        } catch (SQLException e) {
            sendErrorResponse(response, 500, "Database error: " + e.getMessage());
        }
    }
    
    /**
     * Récupère les résultats détaillés d'une tentative
     * GET /quiz-attempt/results?attemptId=1
     */
    private void getResults(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        try {
            String attemptIdStr = request.getParameter("attemptId");
            if (attemptIdStr == null) {
                sendErrorResponse(response, 400, "Missing attemptId parameter");
                return;
            }
            
            Long attemptId = Long.parseLong(attemptIdStr);
            QuizResult result = attemptService.getAttemptResults(attemptId);
            
            // Préparer les données de réponse
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", true);
            responseData.put("attempt", result.getAttempt());
            responseData.put("quiz", result.getQuiz());
            responseData.put("percentage", result.getPercentage());
            responseData.put("duration", result.getDurationMinutes());
            responseData.put("passed", result.isPassed());
            responseData.put("totalQuestions", result.getQuestions().size());
            responseData.put("correctAnswers", 
                result.getAnswers().stream().filter(StudentAnswer::getIsCorrect).count());
            
            sendJsonResponse(response, 200, responseData);
            
        } catch (NumberFormatException e) {
            sendErrorResponse(response, 400, "Invalid attemptId format");
        } catch (SQLException e) {
            sendErrorResponse(response, 500, "Database error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            sendErrorResponse(response, 404, e.getMessage());
        }
    }
    
    // ========== Méthodes Utilitaires ==========
    
    private Map<String, Object> parseJsonRequest(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = request.getReader().readLine()) != null) {
            sb.append(line);
        }
        
        String json = sb.toString();
        if (json.isEmpty()) {
            return new HashMap<>();
        }
        
        return gson.fromJson(json, Map.class);
    }
    
    private Long getLongParam(Map<String, Object> params, String key) {
        Object value = params.get(key);
        if (value == null) return null;
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private void sendJsonResponse(HttpServletResponse response, int status, Object data) 
            throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(status);
        response.getWriter().write(gson.toJson(data));
    }
    
    private void sendErrorResponse(HttpServletResponse response, int status, String message) 
            throws IOException {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", message);
        error.put("status", status);
        sendJsonResponse(response, status, error);
    }
}
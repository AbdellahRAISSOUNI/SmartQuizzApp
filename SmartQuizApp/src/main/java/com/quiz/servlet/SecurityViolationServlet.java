package com.quiz.servlet;

import com.google.gson.Gson;
import com.quiz.dao.SecurityViolationDAO;
import com.quiz.model.SecurityEventType;
import com.quiz.model.SecurityViolation;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Servlet pour gérer les violations de sécurité durant un quiz
 * 
 * Endpoint:
 * POST /security-violation/report
 * 
 * Request Body:
 * {
 *   "attemptId": 123,
 *   "eventType": "TAB_CHANGE"
 * }
 * 
 * Response:
 * {
 *   "success": true,
 *   "violationCount": 2,
 *   "maxViolations": 3,
 *   "shouldTerminate": false
 * }
 * 
 * Ce servlet:
 * 1. Reçoit les rapports de violation depuis le JavaScript côté client
 * 2. Enregistre chaque violation en base de données
 * 3. Compte le nombre total de violations
 * 4. Indique si le quiz doit être terminé (≥ 3 violations)
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/security-violation/report")
public class SecurityViolationServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private static final int MAX_VIOLATIONS = 3;
    
    private SecurityViolationDAO violationDAO;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        this.violationDAO = new SecurityViolationDAO();
        this.gson = new Gson();
        System.out.println("✅ SecurityViolationServlet initialized");
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            // Lire le body JSON
            Map<String, Object> params = parseJsonRequest(request);
            
            Long attemptId = getLongParam(params, "attemptId");
            String eventType = (String) params.get("eventType");
            
            if (attemptId == null || eventType == null || eventType.isEmpty()) {
                sendErrorResponse(response, "Missing required parameters: attemptId and eventType");
                return;
            }
            
            System.out.println("⚠️ Security violation reported: Attempt=" + attemptId + 
                             ", Type=" + eventType);
            
            // Créer l'objet violation
            SecurityViolation violation = new SecurityViolation();
            violation.setQuizAttemptId(attemptId);
            violation.setEventType(eventType);
            
            // Ajouter une description selon le type d'événement
            try {
                SecurityEventType eventTypeEnum = SecurityEventType.fromCode(eventType);
                violation.setDescription(eventTypeEnum.getDescription());
            } catch (IllegalArgumentException e) {
                // Si le type n'est pas reconnu, utiliser une description par défaut
                violation.setDescription("Unknown security event: " + eventType);
            }
            
            // Sauvegarder la violation en base
            Long violationId = violationDAO.saveViolation(violation);
            
            // Compter le nombre total de violations pour cette tentative
            int totalViolations = violationDAO.countViolations(attemptId);
            
            // Déterminer si le quiz doit être terminé
            boolean shouldTerminate = totalViolations >= MAX_VIOLATIONS;
            
            System.out.println("📊 Violation saved: ID=" + violationId + 
                             ", Total=" + totalViolations + 
                             ", ShouldTerminate=" + shouldTerminate);
            
            // Préparer la réponse JSON
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", true);
            responseData.put("violationId", violationId);
            responseData.put("violationCount", totalViolations);
            responseData.put("maxViolations", MAX_VIOLATIONS);
            responseData.put("shouldTerminate", shouldTerminate);
            responseData.put("message", "Violation recorded");
            
            if (shouldTerminate) {
                responseData.put("terminationReason", 
                    "Maximum violations reached (" + totalViolations + "/" + MAX_VIOLATIONS + ")");
            }
            
            sendJsonResponse(response, responseData);
            
        } catch (SQLException e) {
            e.printStackTrace();
            sendErrorResponse(response, "Database error: " + e.getMessage());
            
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(response, "Unexpected error: " + e.getMessage());
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        // Endpoint pour récupérer les violations d'une tentative
        String attemptIdStr = request.getParameter("attemptId");
        
        if (attemptIdStr == null || attemptIdStr.isEmpty()) {
            sendErrorResponse(response, "Missing attemptId parameter");
            return;
        }
        
        try {
            Long attemptId = Long.parseLong(attemptIdStr);
            
            // Récupérer toutes les violations
            var violations = violationDAO.findByAttemptId(attemptId);
            int count = violationDAO.countViolations(attemptId);
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("success", true);
            responseData.put("attemptId", attemptId);
            responseData.put("violations", violations);
            responseData.put("totalCount", count);
            
            sendJsonResponse(response, responseData);
            
        } catch (NumberFormatException e) {
            sendErrorResponse(response, "Invalid attemptId format");
        } catch (SQLException e) {
            e.printStackTrace();
            sendErrorResponse(response, "Database error: " + e.getMessage());
        }
    }
    
    // ========== Méthodes Utilitaires ==========
    
    /**
     * Parse le body JSON d'une requête HTTP
     */
    private Map<String, Object> parseJsonRequest(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = request.getReader().readLine()) != null) {
            sb.append(line);
        }
        
        String jsonString = sb.toString();
        
        @SuppressWarnings("unchecked")
        Map<String, Object> map = gson.fromJson(jsonString, Map.class);
        return map;
    }
    
    /**
     * Extrait un paramètre Long depuis une Map
     */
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
    
    /**
     * Envoie une réponse JSON
     */
    private void sendJsonResponse(HttpServletResponse response, Object data) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write(gson.toJson(data));
    }
    
    /**
     * Envoie une réponse d'erreur JSON
     */
    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", message);
        
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.getWriter().write(gson.toJson(error));
    }
}
package com.quiz.servlet;

import com.quiz.dao.*;
import com.quiz.model.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Servlet pour générer et gérer les liens de partage de quiz
 * 
 * URL: POST /professor/share-quiz
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/share-quiz")
public class ShareQuizServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuizShareTokenDAO tokenDAO;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.tokenDAO = new QuizShareTokenDAO();
        System.out.println("✅ ShareQuizServlet initialized");
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        
        // Vérifier si le professeur est connecté
        if (session == null || session.getAttribute("professorId") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Non autorisé");
            return;
        }
        
        Long professorId = (Long) session.getAttribute("professorId");
        
        try {
            // Récupérer les paramètres
            String quizIdStr = request.getParameter("quizId");
            String expiryDaysStr = request.getParameter("expiryDays");
            
            if (quizIdStr == null || quizIdStr.isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID du quiz manquant");
                return;
            }
            
            Long quizId = Long.parseLong(quizIdStr);
            
            // Vérifier que le quiz appartient au professeur
            Quiz quiz = quizDAO.findById(quizId);
            if (quiz == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Quiz introuvable");
                return;
            }
            
            if (!quiz.getOwnerId().equals(professorId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Vous n'êtes pas autorisé");
                return;
            }
            
            // Calculer la date d'expiration
            Timestamp expiryDate = null;
            if (expiryDaysStr != null && !expiryDaysStr.trim().isEmpty()) {
                try {
                    int expiryDays = Integer.parseInt(expiryDaysStr.trim());
                    if (expiryDays > 0) {
                        LocalDateTime expiry = LocalDateTime.now().plus(expiryDays, ChronoUnit.DAYS);
                        expiryDate = Timestamp.valueOf(expiry);
                    }
                    // Si expiryDays = 0 ou négatif, le lien est permanent (expiryDate reste null)
                } catch (NumberFormatException e) {
                    // Si la valeur n'est pas un nombre valide, le lien est permanent
                    expiryDate = null;
                }
            }
            
            // Générer un token unique
            String token = UUID.randomUUID().toString().replace("-", "");
            
            // Créer le token de partage
            QuizShareToken shareToken = new QuizShareToken();
            shareToken.setQuizId(quizId);
            shareToken.setToken(token);
            shareToken.setExpiryDate(expiryDate);
            
            Long tokenId = tokenDAO.create(shareToken);
            System.out.println("✅ Share token created with ID: " + tokenId);
            
            // Construire l'URL de partage
            String baseUrl = request.getScheme() + "://" + request.getServerName() + 
                           ":" + request.getServerPort() + request.getContextPath();
            String shareUrl = baseUrl + "/join-quiz?token=" + token;
            
            // Retourner la réponse JSON
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("shareUrl", shareUrl);
            result.put("token", token);
            result.put("expiryDate", expiryDate != null ? expiryDate.toString() : "Jamais");
            
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(new com.google.gson.Gson().toJson(result));
            
        } catch (NumberFormatException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de quiz invalide");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                "Erreur de base de données: " + e.getMessage());
        }
    }
}


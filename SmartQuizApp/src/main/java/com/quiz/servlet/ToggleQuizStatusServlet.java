package com.quiz.servlet;

import com.quiz.dao.QuizDAO;
import com.quiz.model.Quiz;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet pour activer/désactiver un quiz
 * 
 * URL: POST /professor/toggle-quiz-status
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/toggle-quiz-status")
public class ToggleQuizStatusServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        System.out.println("✅ ToggleQuizStatusServlet initialized");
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
            // Récupérer l'ID du quiz
            String quizIdParam = request.getParameter("quizId");
            if (quizIdParam == null || quizIdParam.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID du quiz manquant");
                return;
            }
            
            Long quizId = Long.parseLong(quizIdParam);
            
            // Récupérer le quiz
            Quiz quiz = quizDAO.findById(quizId);
            if (quiz == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Quiz introuvable");
                return;
            }
            
            // Vérifier que le quiz appartient au professeur
            if (!quiz.getOwnerId().equals(professorId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Vous n'êtes pas autorisé");
                return;
            }
            
            // Toggle le statut
            boolean newStatus = !quiz.isActive();
            quiz.setActive(newStatus);
            quizDAO.update(quiz);
            
            System.out.println("✅ Quiz " + quizId + " status toggled to: " + (newStatus ? "ACTIVE" : "INACTIVE"));
            
            // Message de succès
            session.setAttribute("successMessage", 
                "Le quiz \"" + quiz.getTitle() + "\" a été " + (newStatus ? "activé" : "désactivé") + " avec succès.");
            
            // Retourner une réponse JSON pour AJAX ou rediriger
            String redirectUrl = request.getParameter("redirectUrl");
            if (redirectUrl != null && !redirectUrl.trim().isEmpty()) {
                response.sendRedirect(redirectUrl);
            } else {
                response.sendRedirect(request.getContextPath() + "/professor/quiz/" + quizId);
            }
            
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de quiz invalide");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                "Erreur de base de données: " + e.getMessage());
        }
    }
}







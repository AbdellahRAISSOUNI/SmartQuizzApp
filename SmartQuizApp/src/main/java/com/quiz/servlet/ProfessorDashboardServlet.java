package com.quiz.servlet;

import com.quiz.dao.QuizDAO;
import com.quiz.dao.QuizAttemptDAO;
import com.quiz.dao.QuestionDAO;
import com.quiz.model.Quiz;
import com.quiz.model.QuizAttempt;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet pour afficher le dashboard du professeur
 * 
 * URL: GET /professor/dashboard
 * 
 * Affiche:
 * - Liste des quiz créés
 * - Statistiques des quiz
 * - Actions rapides
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/dashboard")
public class ProfessorDashboardServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuizAttemptDAO attemptDAO;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.attemptDAO = new QuizAttemptDAO();
        System.out.println("✅ ProfessorDashboardServlet initialized");
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        
        // Vérifier si le professeur est connecté
        if (session == null || session.getAttribute("professorId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        Long professorId = (Long) session.getAttribute("professorId");
        String professorName = (String) session.getAttribute("professorName");
        if (professorName == null || professorName.trim().isEmpty()) {
            professorName = "Professeur"; // Default value
        }
        
        try {
            // Récupérer tous les quiz du professeur
            List<Quiz> quizzes = quizDAO.findByOwnerId(professorId);
            
            // Calculer les statistiques
            int totalQuizzes = quizzes.size();
            int totalAttempts = 0;
            int totalQuestions = 0;
            
            for (Quiz quiz : quizzes) {
                // Compter les tentatives pour ce quiz
                List<QuizAttempt> attempts = attemptDAO.findByQuizId(quiz.getId());
                totalAttempts += attempts.size();
                totalQuestions += quiz.getQuestions().size();
            }
            
            // Préparer les attributs pour la JSP
            request.setAttribute("professorName", professorName);
            request.setAttribute("quizzes", quizzes);
            request.setAttribute("totalQuizzes", totalQuizzes);
            request.setAttribute("totalAttempts", totalAttempts);
            request.setAttribute("totalQuestions", totalQuestions);
            
            // Forward vers la JSP
            request.getRequestDispatcher("/views/professor/dashboard.jsp")
                   .forward(request, response);
            
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Erreur lors du chargement du dashboard: " + e.getMessage());
        }
    }
}

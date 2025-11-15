package com.quiz.servlet;

import com.quiz.dao.QuizAttemptDAO;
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
 * Servlet pour afficher le dashboard de l'étudiant
 * 
 * URL: GET /student/dashboard
 * 
 * Affiche:
 * - Liste des quiz passés
 * - Scores et résultats
 * - Statistiques
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/student/dashboard")
public class StudentDashboardServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizAttemptDAO attemptDAO;
    
    @Override
    public void init() throws ServletException {
        this.attemptDAO = new QuizAttemptDAO();
        System.out.println("✅ StudentDashboardServlet initialized");
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        
        // Vérifier si l'étudiant est connecté
        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        Long studentId = (Long) session.getAttribute("studentId");
        String studentName = (String) session.getAttribute("studentName");
        
        try {
            // Récupérer toutes les tentatives de l'étudiant
            List<QuizAttempt> attempts = attemptDAO.findByStudentId(studentId);
            
            // Calculer les statistiques
            int totalQuizzes = attempts.size();
            int completedQuizzes = (int) attempts.stream()
                .filter(a -> a.getAttemptStatus().isCompleted())
                .count();
            
            double averageScore = attempts.stream()
                .filter(a -> a.getAttemptStatus().isFinished())
                .mapToDouble(QuizAttempt::getPercentage)
                .average()
                .orElse(0.0);
            
            int passedQuizzes = (int) attempts.stream()
                .filter(a -> a.getAttemptStatus().isFinished() && a.getPercentage() >= 50.0)
                .count();
            
            // Préparer les attributs pour la JSP
            request.setAttribute("studentName", studentName);
            request.setAttribute("attempts", attempts);
            request.setAttribute("totalQuizzes", totalQuizzes);
            request.setAttribute("completedQuizzes", completedQuizzes);
            request.setAttribute("averageScore", averageScore);
            request.setAttribute("passedQuizzes", passedQuizzes);
            
            // Forward vers la JSP
            request.getRequestDispatcher("/views/student/student-dashboard.jsp")
                   .forward(request, response);
            
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Erreur lors du chargement du dashboard: " + e.getMessage());
        }
    }
}